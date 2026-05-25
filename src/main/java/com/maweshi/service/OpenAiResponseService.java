package com.maweshi.service;

import com.maweshi.config.AiProperties;
import com.openai.client.OpenAIClient;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OpenAiResponseService {

    private final OpenAIClient openAIClient;
    private final AiProperties aiProperties;

    /**
     * Creates a response using the OpenAI Responses API.
     */
    public Response createResponse(String input) {
        ResponseCreateParams.Builder paramsBuilder = ResponseCreateParams.builder()
                .input(input)
                .model(aiProperties.getModel());

        if (aiProperties.getMaxTokens() != null) {
            paramsBuilder.maxOutputTokens(aiProperties.getMaxTokens());
        }

        return openAIClient.responses().create(paramsBuilder.build());
    }

    /**
     * Convenience helper to extract aggregated output text from a Responses API result.
     */
    public String extractOutputText(Response response) {
        return response.output().stream()
                .flatMap(item -> item.message().stream())
                .flatMap(message -> message.content().stream())
                .flatMap(content -> content.outputText().stream())
                .map(outputText -> outputText.text())
                .reduce("", String::concat);
    }
}
