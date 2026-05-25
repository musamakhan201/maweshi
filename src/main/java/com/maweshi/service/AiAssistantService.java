package com.maweshi.service;

import com.maweshi.config.AiProperties;
import com.maweshi.dto.AiQuestionRequest;
import com.maweshi.dto.AiQuestionResponse;
import com.maweshi.dto.FarmDashboardResponse;
import com.maweshi.entity.Animal;
import com.maweshi.entity.AnimalExpense;
import com.maweshi.entity.AnimalWeightRecord;
import com.maweshi.entity.Farm;
import com.maweshi.entity.PregnancyRecord;
import com.maweshi.entity.VaccinationRecord;
import com.maweshi.exception.BadRequestException;
import com.maweshi.exception.ForbiddenException;
import com.maweshi.repository.AnimalExpenseRepository;
import com.maweshi.repository.AnimalRepository;
import com.maweshi.repository.AnimalWeightRecordRepository;
import com.maweshi.repository.FarmRepository;
import com.maweshi.repository.PregnancyRecordRepository;
import com.maweshi.repository.VaccinationRecordRepository;
import com.openai.client.OpenAIClient;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AiAssistantService {

    private static final int MAX_CONTEXT_RECORDS = 25;

    private static final String SYSTEM_INSTRUCTIONS = """
            You are Maweshi, an AI assistant for livestock and farm management in Pakistan.
            Rules:
            - Only answer questions about livestock, farms, animal health, breeding, vaccination, feeding, expenses, and farm operations.
            - If the user asks about unrelated topics, politely decline and redirect them to farm or livestock questions.
            - Do not provide definitive medical diagnoses; encourage consulting a qualified veterinarian for serious health issues.
            - Be practical, concise, and helpful for small-scale farmers.
            - When farm or animal context is provided, use it to give specific, relevant advice.
            """;

    private static final String DISCLAIMER =
            "یہ مشورہ صرف عمومی رہنمائی کے لیے ہے۔ بیماری یا ایمرجنسی کی صورت میں قریبی ویٹرنری ڈاکٹر سے رابطہ کریں۔";

    private final OpenAIClient openAIClient;
    private final AiProperties aiProperties;
    private final FarmRepository farmRepository;
    private final AnimalRepository animalRepository;
    private final AnimalWeightRecordRepository weightRecordRepository;
    private final VaccinationRecordRepository vaccinationRecordRepository;
    private final PregnancyRecordRepository pregnancyRecordRepository;
    private final AnimalExpenseRepository expenseRepository;
    private final FarmDashboardService farmDashboardService;
    private final AiUsageLimitService aiUsageLimitService;

    public AiQuestionResponse ask(UUID ownerId, AiQuestionRequest request) {
        aiUsageLimitService.consumeQuestion(ownerId);

        String instructions = buildInstructions(request.getLanguage());
        String input = buildInputWithContext(ownerId, request);

        ResponseCreateParams.Builder paramsBuilder = ResponseCreateParams.builder()
                .instructions(instructions)
                .input(input)
                .model(aiProperties.getModel());

        if (aiProperties.getMaxTokens() != null) {
            paramsBuilder.maxOutputTokens(aiProperties.getMaxTokens());
        }

        Response response = openAIClient.responses().create(paramsBuilder.build());

        return AiQuestionResponse.builder()
                .answer(extractOutputText(response))
                .disclaimer(DISCLAIMER)
                .timestamp(Instant.now())
                .build();
    }

    private String buildInstructions(String language) {
        return SYSTEM_INSTRUCTIONS + "\nLanguage:\n" + resolveLanguageInstruction(language);
    }

    private String resolveLanguageInstruction(String language) {
        String normalized = StringUtils.hasText(language) ? language.trim().toLowerCase() : "ur";

        return switch (normalized) {
            case "en", "english" -> "- Respond in simple, clear English.";
            case "roman", "ur-roman", "roman-ur", "roman urdu" ->
                    "- Respond in Roman Urdu using easy everyday words.";
            case "ur", "urdu" ->
                    """
                    - Respond entirely in Urdu script (اردو).
                    - Use simple, farmer-friendly vocabulary.
                    - Keep the answer practical and easy to understand for rural farmers.
                    - Do not respond in English except for unavoidable technical terms.
                    """;
            default -> throw new BadRequestException("Unsupported language: " + language + ". Use ur, en, or roman.");
        };
    }

    private String buildInputWithContext(UUID ownerId, AiQuestionRequest request) {
        StringBuilder input = new StringBuilder();

        String context = loadContext(ownerId, request);
        if (StringUtils.hasText(context)) {
            input.append("Context:\n").append(context).append("\n\n");
        }

        input.append("Question:\n").append(request.getQuestion().trim());
        return input.toString();
    }

    @Transactional(readOnly = true)
    protected String loadContext(UUID ownerId, AiQuestionRequest request) {
        return buildContext(ownerId, request);
    }

    private String buildContext(UUID ownerId, AiQuestionRequest request) {
        StringBuilder context = new StringBuilder();

        if (request.getFarmId() != null) {
            appendFarmSummaryContext(context, ownerId, request.getFarmId());
        }

        if (request.getAnimalId() != null) {
            Animal animal = resolveAnimal(ownerId, request);
            appendAnimalContext(context, ownerId, animal);
        }

        return context.toString().trim();
    }

    private void appendFarmSummaryContext(StringBuilder context, UUID ownerId, UUID farmId) {
        Farm farm = farmRepository.findByIdAndOwnerId(farmId, ownerId)
                .orElseThrow(() -> new ForbiddenException("Farm not found or access denied"));
        FarmDashboardResponse summary = farmDashboardService.getFarmSummary(ownerId, farmId);

        context.append("=== Farm Summary ===\n");
        context.append("Name: ").append(farm.getName()).append('\n');
        context.append("Type: ").append(farm.getFarmType()).append('\n');
        context.append("Location: ").append(farm.getLocation()).append('\n');
        context.append("Owner contact: ").append(farm.getOwnerName())
                .append(" (").append(farm.getPhoneNumber()).append(")\n");

        if (StringUtils.hasText(farm.getDescription())) {
            context.append("Description: ").append(farm.getDescription()).append('\n');
        }

        context.append("Total animals: ").append(summary.getTotalAnimals()).append('\n');
        context.append("Pregnant animals: ").append(summary.getPregnantAnimals()).append('\n');
        context.append("Total expenses: ").append(formatAmount(summary.getTotalExpenses())).append('\n');
        context.append("Estimated farm value: ").append(formatAmount(summary.getEstimatedFarmValue())).append('\n');

        appendUpcomingVaccinations(context, summary);
        appendRecentTimeline(context, summary);
        context.append('\n');
    }

    private void appendUpcomingVaccinations(StringBuilder context, FarmDashboardResponse summary) {
        if (summary.getUpcomingVaccinations() == null || summary.getUpcomingVaccinations().isEmpty()) {
            context.append("Upcoming vaccinations (30 days): none\n");
            return;
        }

        context.append("Upcoming vaccinations (30 days):\n");
        summary.getUpcomingVaccinations().stream()
                .limit(MAX_CONTEXT_RECORDS)
                .forEach(vaccination -> context.append("- ")
                        .append(vaccination.getVaccineName())
                        .append(" for animal tag ")
                        .append(defaultText(vaccination.getAnimalTagNumber()))
                        .append(", due ")
                        .append(vaccination.getNextDueDate())
                        .append(", status ")
                        .append(vaccination.getStatus())
                        .append('\n'));
    }

    private void appendRecentTimeline(StringBuilder context, FarmDashboardResponse summary) {
        if (summary.getRecentTimelineEvents() == null || summary.getRecentTimelineEvents().isEmpty()) {
            context.append("Recent farm events: none\n");
            return;
        }

        context.append("Recent farm events:\n");
        summary.getRecentTimelineEvents().stream()
                .limit(MAX_CONTEXT_RECORDS)
                .forEach(event -> context.append("- ")
                        .append(event.getEventDate())
                        .append(": ")
                        .append(event.getTitle())
                        .append(" [")
                        .append(event.getEventType())
                        .append(", tag ")
                        .append(defaultText(event.getAnimalTagNumber()))
                        .append(']')
                        .append('\n'));
    }

    private void appendAnimalContext(StringBuilder context, UUID ownerId, Animal animal) {
        UUID farmId = animal.getFarm().getId();
        UUID animalId = animal.getId();

        context.append("=== Animal Details ===\n");
        context.append("Name: ").append(StringUtils.hasText(animal.getName()) ? animal.getName() : "Unnamed").append('\n');
        context.append("Tag number: ").append(animal.getTagNumber()).append('\n');
        context.append("Type: ").append(animal.getAnimalType()).append('\n');
        context.append("Breed: ").append(defaultText(animal.getBreed())).append('\n');
        context.append("Gender: ").append(animal.getGender()).append('\n');
        context.append("Status: ").append(animal.getStatus()).append('\n');
        context.append("Pregnant: ").append(animal.isPregnant()).append('\n');

        if (animal.getDateOfBirth() != null) {
            context.append("Date of birth: ").append(animal.getDateOfBirth()).append('\n');
        }
        if (animal.getPurchaseDate() != null) {
            context.append("Purchase date: ").append(animal.getPurchaseDate()).append('\n');
        }
        if (animal.getPurchasePrice() != null) {
            context.append("Purchase price: ").append(formatAmount(animal.getPurchasePrice())).append('\n');
        }
        if (animal.getCurrentEstimatedValue() != null) {
            context.append("Estimated value: ").append(formatAmount(animal.getCurrentEstimatedValue())).append('\n');
        }
        if (animal.getWeight() != null) {
            context.append("Current weight: ").append(animal.getWeight()).append(" kg\n");
        }
        if (animal.getHeight() != null) {
            context.append("Height: ").append(animal.getHeight()).append(" cm\n");
        }
        if (animal.getLength() != null) {
            context.append("Length: ").append(animal.getLength()).append(" cm\n");
        }
        if (StringUtils.hasText(animal.getColor())) {
            context.append("Color: ").append(animal.getColor()).append('\n');
        }

        appendWeightRecords(context, ownerId, animalId, farmId);
        appendVaccinationRecords(context, ownerId, animalId, farmId);
        appendPregnancyRecords(context, ownerId, animalId, farmId);
        appendExpenseRecords(context, ownerId, animalId, farmId);
        context.append('\n');
    }

    private void appendWeightRecords(StringBuilder context, UUID ownerId, UUID animalId, UUID farmId) {
        List<AnimalWeightRecord> records = weightRecordRepository.findHistoryByAnimalIdAndOwnerId(
                animalId, farmId, ownerId);

        context.append("\nWeight records");
        appendRecordCount(context, records.size());
        context.append('\n');

        if (records.isEmpty()) {
            context.append("- none\n");
            return;
        }

        int startIndex = Math.max(0, records.size() - MAX_CONTEXT_RECORDS);
        records.subList(startIndex, records.size()).forEach(record -> {
            context.append("- ")
                    .append(record.getRecordedDate())
                    .append(": ")
                    .append(record.getWeight())
                    .append(" kg");
            if (StringUtils.hasText(record.getNotes())) {
                context.append(" (").append(record.getNotes()).append(')');
            }
            context.append('\n');
        });
    }

    private void appendVaccinationRecords(StringBuilder context, UUID ownerId, UUID animalId, UUID farmId) {
        List<VaccinationRecord> records = vaccinationRecordRepository.findByAnimalIdAndOwnerId(
                animalId, farmId, ownerId);

        context.append("\nVaccination records");
        appendRecordCount(context, records.size());
        context.append('\n');

        if (records.isEmpty()) {
            context.append("- none\n");
            return;
        }

        records.stream()
                .limit(MAX_CONTEXT_RECORDS)
                .forEach(record -> {
                    context.append("- ")
                            .append(record.getVaccinationDate())
                            .append(": ")
                            .append(record.getVaccineName())
                            .append(", status ")
                            .append(record.getStatus());
                    if (record.getNextDueDate() != null) {
                        context.append(", next due ")
                                .append(record.getNextDueDate());
                    }
                    if (StringUtils.hasText(record.getDoctorName())) {
                        context.append(", doctor ")
                                .append(record.getDoctorName());
                    }
                    if (StringUtils.hasText(record.getNotes())) {
                        context.append(" (").append(record.getNotes()).append(')');
                    }
                    context.append('\n');
                });
    }

    private void appendPregnancyRecords(StringBuilder context, UUID ownerId, UUID animalId, UUID farmId) {
        List<PregnancyRecord> records = pregnancyRecordRepository.findByAnimalIdAndOwnerId(
                animalId, farmId, ownerId);

        context.append("\nPregnancy records");
        appendRecordCount(context, records.size());
        context.append('\n');

        if (records.isEmpty()) {
            context.append("- none\n");
            return;
        }

        records.stream()
                .limit(MAX_CONTEXT_RECORDS)
                .forEach(record -> {
                    context.append("- Started ")
                            .append(record.getPregnancyDate())
                            .append(", expected delivery ")
                            .append(record.getExpectedDeliveryDate())
                            .append(", status ")
                            .append(record.getStatus());
                    if (record.getActualDeliveryDate() != null) {
                        context.append(", actual delivery ")
                                .append(record.getActualDeliveryDate());
                    }
                    if (StringUtils.hasText(record.getNotes())) {
                        context.append(" (").append(record.getNotes()).append(')');
                    }
                    context.append('\n');
                });
    }

    private void appendExpenseRecords(StringBuilder context, UUID ownerId, UUID animalId, UUID farmId) {
        List<AnimalExpense> records = expenseRepository.findByAnimalIdAndOwnerId(animalId, farmId, ownerId);
        BigDecimal totalExpenses = expenseRepository.sumAmountByAnimalIdAndOwnerId(animalId, farmId, ownerId);

        context.append("\nExpenses (total: ")
                .append(formatAmount(totalExpenses))
                .append(')');
        appendRecordCount(context, records.size());
        context.append('\n');

        if (records.isEmpty()) {
            context.append("- none\n");
            return;
        }

        records.stream()
                .limit(MAX_CONTEXT_RECORDS)
                .forEach(record -> context.append("- ")
                        .append(record.getExpenseDate())
                        .append(": ")
                        .append(record.getExpenseType())
                        .append(' ')
                        .append(formatAmount(record.getAmount()))
                        .append(" - ")
                        .append(record.getDescription())
                        .append('\n'));
    }

    private void appendRecordCount(StringBuilder context, int totalCount) {
        if (totalCount > MAX_CONTEXT_RECORDS) {
            context.append(" (showing latest ")
                    .append(MAX_CONTEXT_RECORDS)
                    .append(" of ")
                    .append(totalCount)
                    .append(')');
        }
    }

    private Animal resolveAnimal(UUID ownerId, AiQuestionRequest request) {
        if (request.getFarmId() != null) {
            return animalRepository.findByIdAndFarmIdAndOwnerId(
                            request.getAnimalId(),
                            request.getFarmId(),
                            ownerId)
                    .orElseThrow(() -> new ForbiddenException("Animal not found or access denied"));
        }

        return animalRepository.findByIdAndOwnerId(request.getAnimalId(), ownerId)
                .orElseThrow(() -> new ForbiddenException("Animal not found or access denied"));
    }

    private String defaultText(String value) {
        return StringUtils.hasText(value) ? value : "unknown";
    }

    private String formatAmount(BigDecimal amount) {
        return amount == null ? "0" : amount.toPlainString();
    }

    private String extractOutputText(Response response) {
        return response.output().stream()
                .flatMap(item -> item.message().stream())
                .flatMap(message -> message.content().stream())
                .flatMap(content -> content.outputText().stream())
                .map(outputText -> outputText.text())
                .reduce("", String::concat);
    }
}
