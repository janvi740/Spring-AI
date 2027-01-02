package com.example.Customer_Support_Reply_Assistant.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    @Bean("groqPrimaryChatClient")
    public ChatClient groqPrimaryChatClient(ChatModel chatModel){

        return ChatClient.builder(chatModel)
                .defaultOptions(
                        OpenAiChatOptions.builder()
//                                .model("openai/gpt-oss-120b")
                                  .model("invalid-model")
                )
                .build();
    }

    @Bean("groqSecondaryChatClient")
    public ChatClient groqSecondaryChatClient(ChatModel chatModel) {

        return ChatClient.builder(chatModel)
                .defaultOptions(
                        OpenAiChatOptions.builder()
                                .model("openai/gpt-oss-20b")
                )
                .build();
    }
}
