package com.maweshi.controller;

import com.maweshi.dto.AiQuestionRequest;
import com.maweshi.dto.AiQuestionResponse;
import com.maweshi.security.UserPrincipal;
import com.maweshi.service.AiAssistantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Tag(name = "AI Assistant", description = "Livestock and farm AI assistant APIs")
public class AiAssistantController {

    private final AiAssistantService aiAssistantService;

    @Operation(
            summary = "Ask the AI assistant",
            description = """
                    Ask livestock and farm management questions in Urdu, Roman Urdu, or simple English.
                    Optionally pass farmId and/or animalId to include farm or animal context in the answer.
                    """,
            responses = @ApiResponse(
                    responseCode = "200",
                    description = "AI answer with disclaimer",
                    content = @Content(schema = @Schema(implementation = AiQuestionResponse.class))
            )
    )
    @PostMapping("/questions")
    public ResponseEntity<AiQuestionResponse> ask(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AiQuestionRequest.class),
                            examples = {
                                    @ExampleObject(
                                            name = "1. General question",
                                            summary = "General Urdu question without farm/animal context",
                                            value = """
                                                    {
                                                      "question": "Meri gai doodh kam de rahi hai kya karun?",
                                                      "language": "ur"
                                                    }
                                                    """
                                    ),
                                    @ExampleObject(
                                            name = "2. Animal-specific question",
                                            summary = "Question with animal context (seed: Gulabo cow CW-001)",
                                            value = """
                                                    {
                                                      "question": "Meri is gai ki sehat aur doodh production ke liye kya mashwara hai?",
                                                      "farmId": "a2000000-0000-4000-8000-000000000001",
                                                      "animalId": "a3000000-0000-4000-8000-000000000001",
                                                      "language": "ur"
                                                    }
                                                    """
                                    ),
                                    @ExampleObject(
                                            name = "3. Vaccination reminder question",
                                            summary = "Farm-level vaccination reminder using seed vaccination data",
                                            value = """
                                                    {
                                                      "question": "Meray farm ki gai aur bhains ke liye agle vaccination kab due hain?",
                                                      "farmId": "a2000000-0000-4000-8000-000000000001",
                                                      "language": "ur"
                                                    }
                                                    """
                                    )
                            }
                    )
            )
            AiQuestionRequest request
    ) {
        return ResponseEntity.ok(aiAssistantService.ask(principal.getId(), request));
    }
}
