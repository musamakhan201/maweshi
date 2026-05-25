package com.maweshi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiQuestionRequest {

    @NotBlank
    @Size(max = 2000)
    @Schema(
            example = "Meri gai doodh kam de rahi hai kya karun?",
            description = "Livestock or farm management question"
    )
    private String question;

    @Schema(
            example = "a2000000-0000-4000-8000-000000000001",
            description = "Optional farm ID for farm summary context (dev seed: Green Valley Farm)"
    )
    private UUID farmId;

    @Schema(
            example = "a3000000-0000-4000-8000-000000000001",
            description = "Optional animal ID for animal context (dev seed: Gulabo cow CW-001)"
    )
    private UUID animalId;

    @Builder.Default
    @Size(max = 10)
    @Schema(example = "ur", description = "Response language: ur, en, or roman")
    private String language = "ur";
}
