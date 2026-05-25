package com.maweshi.promocode;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.maweshi.dto.AuthResponse;
import com.maweshi.dto.LoginRequest;
import com.maweshi.dto.PromoCodeCreateRequest;
import com.maweshi.dto.PromoCodeRedeemRequest;
import com.maweshi.dto.PromoCodeRedeemResponse;
import com.maweshi.dto.SubscriptionCurrentResponse;
import com.maweshi.entity.PromoCode;
import com.maweshi.entity.Role;
import com.maweshi.entity.SubscriptionPlan;
import com.maweshi.exception.BadRequestException;
import com.maweshi.exception.ConflictException;
import com.maweshi.repository.UserRepository;
import com.maweshi.service.PromoCodeService;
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

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PromoCodeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PromoCodeService promoCodeService;

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubscriptionTestFixtures fixtures;

    @MockitoBean
    private OpenAIClient openAIClient;

    @MockitoBean
    private com.cloudinary.Cloudinary cloudinary;

    @Test
    void userCanRedeemValidPromoCode() {
        TestUserContext user = fixtures.createUserWithFarm(SubscriptionPlan.FREE);
        fixtures.saveValidPromoCode("VALIDPROMO");

        PromoCodeRedeemResponse response = promoCodeService.redeem(
                user.userId(),
                PromoCodeRedeemRequest.builder().code("validpromo").build()
        );

        assertThat(response.getMessage()).isEqualTo("Promo code applied successfully");
        assertThat(response.getSubscriptionPlan()).isEqualTo(SubscriptionPlan.PREMIUM);
    }

    @Test
    void userBecomesPremiumAfterRedeemingCode() {
        TestUserContext user = fixtures.createUserWithFarm(SubscriptionPlan.FREE);
        fixtures.saveValidPromoCode("PREMIUMGIFT");

        promoCodeService.redeem(
                user.userId(),
                PromoCodeRedeemRequest.builder().code("PREMIUMGIFT").build()
        );

        SubscriptionCurrentResponse subscription = subscriptionService.getCurrentSubscription(user.userId());
        assertThat(subscription.getSubscriptionPlan()).isEqualTo(SubscriptionPlan.PREMIUM);
        assertThat(userRepository.findById(user.userId()))
                .isPresent()
                .get()
                .extracting("subscriptionPlan")
                .isEqualTo(SubscriptionPlan.PREMIUM);
    }

    @Test
    void userCannotRedeemExpiredPromoCode() {
        TestUserContext user = fixtures.createUserWithFarm(SubscriptionPlan.FREE);
        Instant now = Instant.now();
        fixtures.savePromoCode("EXPIRED", now.minusSeconds(7200), now.minusSeconds(3600), 100, true);

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> promoCodeService.redeem(
                        user.userId(),
                        PromoCodeRedeemRequest.builder().code("EXPIRED").build()
                )
        );

        assertThat(exception.getMessage()).isEqualTo("Promo code has expired");
    }

    @Test
    void userCannotRedeemInactivePromoCode() {
        TestUserContext user = fixtures.createUserWithFarm(SubscriptionPlan.FREE);
        Instant now = Instant.now();
        fixtures.savePromoCode("INACTIVE", now.minusSeconds(60), now.plusSeconds(3600), 100, false);

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> promoCodeService.redeem(
                        user.userId(),
                        PromoCodeRedeemRequest.builder().code("INACTIVE").build()
                )
        );

        assertThat(exception.getMessage()).isEqualTo("Promo code is not active");
    }

    @Test
    void userCannotRedeemSamePromoCodeTwice() {
        TestUserContext user = fixtures.createUserWithFarm(SubscriptionPlan.FREE);
        fixtures.saveValidPromoCode("ONCEONLY");
        PromoCodeRedeemRequest request = PromoCodeRedeemRequest.builder().code("ONCEONLY").build();

        promoCodeService.redeem(user.userId(), request);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> promoCodeService.redeem(user.userId(), request)
        );

        assertThat(exception.getMessage()).isEqualTo("You have already redeemed this promo code");
    }

    @Test
    void promoCodeCannotBeUsedAfterMaxUsesIsReached() {
        TestUserContext firstUser = fixtures.createUserWithFarm(SubscriptionPlan.FREE);
        TestUserContext secondUser = fixtures.createUserWithFarm(SubscriptionPlan.FREE);
        fixtures.savePromoCode(
                "MAXONE",
                Instant.now().minusSeconds(60),
                Instant.now().plusSeconds(3600),
                1,
                true
        );

        promoCodeService.redeem(
                firstUser.userId(),
                PromoCodeRedeemRequest.builder().code("MAXONE").build()
        );

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> promoCodeService.redeem(
                        secondUser.userId(),
                        PromoCodeRedeemRequest.builder().code("MAXONE").build()
                )
        );

        assertThat(exception.getMessage()).isEqualTo("Promo code has reached maximum uses");
    }

    @Test
    void onlyAdminCanCreatePromoCodes() throws Exception {
        TestUserContext user = fixtures.createUserWithFarm(SubscriptionPlan.FREE);
        TestUserContext admin = fixtures.createUserWithFarm(Role.ADMIN, SubscriptionPlan.PREMIUM);

        PromoCodeCreateRequest createRequest = PromoCodeCreateRequest.builder()
                .code("ADMINONLY")
                .description("Admin created promo")
                .planToGrant(SubscriptionPlan.PREMIUM)
                .validFrom(Instant.now().minusSeconds(60))
                .validUntil(Instant.now().plusSeconds(3600))
                .maxUses(50)
                .active(true)
                .build();

        mockMvc.perform(post("/api/admin/promo-codes/create")
                        .header("Authorization", "Bearer " + loginAndGetToken(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/promo-codes/create")
                        .header("Authorization", "Bearer " + loginAndGetToken(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated());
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
