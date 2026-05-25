package com.maweshi.subscription;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.maweshi.dto.AnimalRequest;
import com.maweshi.dto.AuthResponse;
import com.maweshi.dto.LoginRequest;
import com.maweshi.dto.SubscriptionCurrentResponse;
import com.maweshi.entity.AnimalStatus;
import com.maweshi.entity.SubscriptionPlan;
import com.maweshi.exception.ForbiddenException;
import com.maweshi.service.AnimalService;
import com.maweshi.service.SubscriptionService;
import com.maweshi.support.SubscriptionTestFixtures;
import com.maweshi.support.SubscriptionTestFixtures.TestUserContext;
import com.openai.client.OpenAIClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SubscriptionLimitIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AnimalService animalService;

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private SubscriptionTestFixtures fixtures;

    @MockitoBean
    private OpenAIClient openAIClient;

    @MockitoBean
    private com.cloudinary.Cloudinary cloudinary;

    @Test
    void freeUserCanCreateAnimalWhenActiveAnimalCountIsLessThanTen() {
        TestUserContext context = fixtures.createUserWithFarm(SubscriptionPlan.FREE);

        for (int i = 1; i <= 9; i++) {
            animalService.create(
                    context.userId(),
                    context.farmId(),
                    fixtures.activeAnimalRequest("FREE-00" + i)
            );
        }

        assertDoesNotThrow(() -> animalService.create(
                context.userId(),
                context.farmId(),
                fixtures.activeAnimalRequest("FREE-010")
        ));

        SubscriptionCurrentResponse subscription = subscriptionService.getCurrentSubscription(context.userId());
        assertThat(subscription.getActiveAnimalsUsed()).isEqualTo(10);
        assertThat(subscription.getActiveAnimalsRemaining()).isZero();
    }

    @Test
    void freeUserCannotCreateEleventhActiveAnimal() {
        TestUserContext context = fixtures.createUserWithFarm(SubscriptionPlan.FREE);

        for (int i = 1; i <= 10; i++) {
            animalService.create(
                    context.userId(),
                    context.farmId(),
                    fixtures.activeAnimalRequest("LIMIT-0" + i)
            );
        }

        AnimalRequest eleventhAnimal = fixtures.activeAnimalRequest("LIMIT-011");
        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> animalService.create(context.userId(), context.farmId(), eleventhAnimal)
        );

        assertThat(exception.getMessage()).isEqualTo(SubscriptionService.FREE_ANIMAL_LIMIT_MESSAGE);
    }

    @Test
    void premiumUserCanCreateMoreThanTenAnimals() {
        TestUserContext context = fixtures.createUserWithFarm(SubscriptionPlan.PREMIUM);

        for (int i = 1; i <= 11; i++) {
            String tagNumber = "PREM-" + String.format("%03d", i);
            animalService.create(context.userId(), context.farmId(), fixtures.activeAnimalRequest(tagNumber));
        }

        SubscriptionCurrentResponse subscription = subscriptionService.getCurrentSubscription(context.userId());
        assertThat(subscription.getSubscriptionPlan()).isEqualTo(SubscriptionPlan.PREMIUM);
        assertThat(subscription.getActiveAnimalsUsed()).isEqualTo(11);
        assertThat(subscription.getAnimalLimit()).isNull();
        assertThat(subscription.getActiveAnimalsRemaining()).isNull();
    }

    @Test
    void inactiveSoldAndDeceasedAnimalsDoNotCountTowardFreeLimit() {
        TestUserContext context = fixtures.createUserWithFarm(SubscriptionPlan.FREE);

        animalService.create(
                context.userId(),
                context.farmId(),
                fixtures.animalRequestWithStatus("ACTIVE-001", AnimalStatus.ACTIVE)
        );
        animalService.create(
                context.userId(),
                context.farmId(),
                fixtures.animalRequestWithStatus("SOLD-001", AnimalStatus.SOLD)
        );
        animalService.create(
                context.userId(),
                context.farmId(),
                fixtures.animalRequestWithStatus("DEAD-001", AnimalStatus.DECEASED)
        );
        animalService.create(
                context.userId(),
                context.farmId(),
                fixtures.animalRequestWithStatus("MOVED-001", AnimalStatus.TRANSFERRED)
        );

        for (int i = 2; i <= 10; i++) {
            animalService.create(
                    context.userId(),
                    context.farmId(),
                    fixtures.animalRequestWithStatus("ACTIVE-0" + i, AnimalStatus.ACTIVE)
            );
        }

        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> animalService.create(
                        context.userId(),
                        context.farmId(),
                        fixtures.animalRequestWithStatus("ACTIVE-011", AnimalStatus.ACTIVE)
                )
        );

        assertThat(exception.getMessage()).isEqualTo(SubscriptionService.FREE_ANIMAL_LIMIT_MESSAGE);

        SubscriptionCurrentResponse subscription = subscriptionService.getCurrentSubscription(context.userId());
        assertThat(subscription.getActiveAnimalsUsed()).isEqualTo(10);
        assertThat(subscription.getActiveAnimalsRemaining()).isZero();
    }

    @Test
    void subscriptionCurrentApiReturnsCorrectUsedAndRemainingAnimals() throws Exception {
        TestUserContext context = fixtures.createUserWithFarm(SubscriptionPlan.FREE);

        for (int i = 1; i <= 3; i++) {
            animalService.create(
                    context.userId(),
                    context.farmId(),
                    fixtures.activeAnimalRequest("API-00" + i)
            );
        }

        String token = loginAndGetToken(context);

        MvcResult result = mockMvc.perform(get("/api/subscription/current")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        SubscriptionCurrentResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                SubscriptionCurrentResponse.class
        );

        assertThat(response.getSubscriptionPlan()).isEqualTo(SubscriptionPlan.FREE);
        assertThat(response.getAnimalLimit()).isEqualTo(10);
        assertThat(response.getActiveAnimalsUsed()).isEqualTo(3);
        assertThat(response.getActiveAnimalsRemaining()).isEqualTo(7);
    }

    private String loginAndGetToken(TestUserContext context) throws Exception {
        LoginRequest loginRequest = LoginRequest.builder()
                .email(context.email())
                .password(context.password())
                .build();

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse authResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                AuthResponse.class
        );

        return authResponse.getToken();
    }
}
