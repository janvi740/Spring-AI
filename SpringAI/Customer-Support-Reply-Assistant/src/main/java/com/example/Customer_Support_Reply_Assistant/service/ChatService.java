package com.example.Customer_Support_Reply_Assistant.service;
import com.example.Customer_Support_Reply_Assistant.dto.SupportResponse;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import lombok.extern.slf4j.Slf4j;
import java.util.Map;

@Slf4j
@Service
public class ChatService {

    private final ChatClient groqPrimaryChatClient;
    private final ChatClient groqSecondaryChatClient;

    @Value("classpath:/prompts/support-system.st")
    private Resource resource;

    public ChatService(
            @Qualifier("groqPrimaryChatClient") ChatClient groqPrimaryChatClient,
            @Qualifier("groqSecondaryChatClient") ChatClient groqSecondaryChatClient
    ) {
        this.groqPrimaryChatClient = groqPrimaryChatClient;
        this.groqSecondaryChatClient = groqSecondaryChatClient;
    }

//    public SupportResponse generateReply(String customerName, String complaint, String tone, String provider){
//
//        ChatClient selectedClient = getChatClient(provider);
//
//        SystemPromptTemplate systemPromptTemplate = SystemPromptTemplate.builder()
//                        .resource(resource)
//                        .build();
//
//        Prompt systemPrompt = systemPromptTemplate.create(
//                Map.of(
//                        "customerName", customerName,
//                        "tone", tone
//                )
//        );
//
//        ChatResponse response = selectedClient
//                .prompt(systemPrompt)
//                .user(complaint)
//                .call()
//                .chatResponse();
//
//        String reply = response.getResult()
//                .getOutput()
//                .getText();
//
//        // Extract model name
//        String model = response.getMetadata().getModel();
//
//        // Extract token usage
//        var usage = response.getMetadata().getUsage();
//
//        Integer inputTokens = usage.getPromptTokens();
//
//        Integer outputTokens = usage.getCompletionTokens();
//
//        // Extract finish reason
//        String finishReason = response.getResult()
//                .getMetadata()
//                .getFinishReason();
//
//        return new SupportResponse(
//                reply,
//                model,
//                inputTokens,
//                outputTokens,
//                finishReason
//        );
//    }


    public SupportResponse generateReply(String customerName, String complaint, String tone, String provider) {
        ChatClient selectedClient = getChatClient(provider);

        return generateReplyWithFallback(
                selectedClient,
                customerName,
                complaint,
                tone,
                provider
        );
    }

    private SupportResponse generateReplyWithFallback(ChatClient selectedClient, String customerName, String complaint, String tone, String provider){

        try {
            return generateReplyUsingClient(
                    selectedClient,
                    customerName,
                    complaint,
                    tone
            );

        } catch (Exception e) {
            log.warn("Provider {} failed.", provider, e);

            if (provider.equalsIgnoreCase("secondary")) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Customer support service is temporarily unavailable."
                );
            }

            log.info("Trying secondary model as fallback.");

            try {
                return generateReplyUsingClient(
                        groqSecondaryChatClient,
                        customerName,
                        complaint,
                        tone
                );

            } catch (Exception fallbackException) {
                log.error("Both primary and secondary models failed.", fallbackException);

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Customer support service is temporarily unavailable."
                );
            }
        }
    }

    private SupportResponse generateReplyUsingClient(
            ChatClient client,
            String customerName,
            String complaint,
            String tone
    ) {
        SystemPromptTemplate systemPromptTemplate =
                SystemPromptTemplate.builder()
                        .resource(resource)
                        .build();

        Prompt systemPrompt = systemPromptTemplate.create(
                Map.of(
                        "customerName", customerName,
                        "tone", tone
                )
        );

        ChatResponse response = client
                .prompt(systemPrompt)
                .user(complaint)
                .call()
                .chatResponse();

        String reply = response.getResult()
                .getOutput()
                .getText();

        String model = response.getMetadata().getModel();

        var usage = response.getMetadata().getUsage();

        Integer inputTokens = usage.getPromptTokens();
        Integer outputTokens = usage.getCompletionTokens();

        String finishReason = response.getResult()
                .getMetadata()
                .getFinishReason();

        return new SupportResponse(
                reply,
                model,
                inputTokens,
                outputTokens,
                finishReason
        );
    }



    public Flux<String> streamReply(String customerName, String complaint, String tone, String provider){

        ChatClient selectedClient = getChatClient(provider);

        SystemPromptTemplate systemPromptTemplate = SystemPromptTemplate.builder()
                .resource(resource)
                .build();

        Prompt systemPrompt = systemPromptTemplate.create(
                Map.of(
                        "customerName", customerName,
                        "tone", tone
                )
        );

        return selectedClient
                .prompt(systemPrompt)
                .user(complaint)
                .stream()
                .content();
    }

    private ChatClient getChatClient(String provider) {

        return switch (provider.toLowerCase()) {
            case "primary" -> groqPrimaryChatClient;
            case "secondary" -> groqSecondaryChatClient;
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid provider. Use 'primary' or 'secondary'."
            );
        };
    }
}
