package com.apipulse.backend.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.apipulse.backend.dto.CopilotResponse;
import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.FunctionDeclaration;
import com.google.genai.types.FunctionResponse;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.Part;
import com.google.genai.types.Schema;
import com.google.genai.types.Tool;
import com.google.genai.types.Type;

@Service
public class CopilotService {

        private final Client geminiClient;
        private final AnalyticsService analyticsService;

        public CopilotService(
                        Client geminiClient,
                        AnalyticsService analyticsService) {

                this.geminiClient = geminiClient;
                this.analyticsService = analyticsService;
        }

        public CopilotResponse analyze() {

                String userPrompt = "Which services are currently failing?";

                GenerateContentConfig config = GenerateContentConfig.builder()
                                .tools(List.of(createAnalyticsTools()))
                                .build();

                // Step 1: Ask Gemini to answer the user's question.
                // Gemini may decide that it needs one of our tools.
                var response = geminiClient.models.generateContent(
                                "gemini-3.5-flash-lite",
                                userPrompt,
                                config);

                // Step 2: Extract the function call selected by Gemini.
                var functionCall = response.candidates()
                                .get()
                                .get(0)
                                .content()
                                .get()
                                .parts()
                                .get()
                                .get(0)
                                .functionCall()
                                .get();

                String functionName = functionCall.name().get();

                Map<String, Object> args = functionCall.args().orElse(Map.of());

                // Step 3: Execute the requested tool inside our application.
                Object toolResult = executeTool(functionName, args);

                System.out.println("Tool called: " + functionName);
                System.out.println("Tool result: " + toolResult);

                // Step 4: Build the response that tells Gemini
                // what the tool returned.
                Content toolResponseContent = Content.builder()
                                .role("user")
                                .parts(
                                                List.of(
                                                                Part.builder()
                                                                                .functionResponse(
                                                                                                FunctionResponse.builder()
                                                                                                                .name(functionName)
                                                                                                                .response(
                                                                                                                                Map.of(
                                                                                                                                                "result",
                                                                                                                                                toolResult))
                                                                                                                .build())
                                                                                .build()))
                                .build();

                // Step 5: Send the complete conversation back to Gemini:
                // user question -> Gemini function call -> tool result.
                List<Content> conversation = List.of(

                                Content.builder()
                                                .role("user")
                                                .parts(
                                                                List.of(
                                                                                Part.builder()
                                                                                                .text(userPrompt)
                                                                                                .build()))
                                                .build(),

                                response.candidates()
                                                .get()
                                                .get(0)
                                                .content()
                                                .get(),

                                toolResponseContent);

                // Step 6: Gemini now uses the actual tool result
                // to generate the final natural-language answer.
                var finalResponse = geminiClient.models.generateContent(
                                "gemini-3.5-flash-lite",
                                conversation,
                                null);

                return new CopilotResponse(
                                finalResponse.text(),
                                "INFO",
                                "Gemini successfully generated this response.");
        }

        private Tool createAnalyticsTools() {

                FunctionDeclaration serviceAnalyticsTool = FunctionDeclaration.builder()
                                .name("getServiceAnalytics")
                                .description(
                                                "Gets analytics for a specific API service.")
                                .parameters(
                                                Schema.builder()
                                                                .type(Type.Known.OBJECT)
                                                                .properties(
                                                                                Map.of(
                                                                                                "serviceName",
                                                                                                Schema.builder()
                                                                                                                .type(Type.Known.STRING)
                                                                                                                .description(
                                                                                                                                "Name of the API service.")
                                                                                                                .build()))
                                                                .required(
                                                                                List.of("serviceName"))
                                                                .build())
                                .build();

                FunctionDeclaration failingServicesTool = FunctionDeclaration.builder()
                                .name("getFailingServices")
                                .description(
                                                "Gets all services with failed requests, sorted by error rate.")
                                .build();

                return Tool.builder()
                                .functionDeclarations(
                                                List.of(
                                                                serviceAnalyticsTool,
                                                                failingServicesTool))
                                .build();
        }

        private Object executeTool(
                        String functionName,
                        Map<String, Object> args) {

                if ("getServiceAnalytics".equals(functionName)) {

                        String serviceName = (String) args.get("serviceName");

                        return analyticsService
                                        .getServiceAnalytics(serviceName);
                }

                if ("getFailingServices".equals(functionName)) {

                        return analyticsService
                                        .getFailingServices();
                }

                throw new IllegalArgumentException(
                                "Unknown tool: " + functionName);
        }
}