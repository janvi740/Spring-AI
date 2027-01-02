package com.example.Customer_Support_Reply_Assistant.controller;

import com.example.Customer_Support_Reply_Assistant.dto.SupportRequest;
import com.example.Customer_Support_Reply_Assistant.dto.SupportResponse;
import com.example.Customer_Support_Reply_Assistant.service.ChatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/support")
public class SupportController {

    private final ChatService chatService;

    public SupportController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/reply")
    public SupportResponse generateReply(@RequestBody SupportRequest request,
                                         @RequestParam(defaultValue = "primary") String provider) {
        return chatService.generateReply(request.customerName(),
                request.complaint(),
                request.tone(),
                provider
        );
    }

    @PostMapping(value = "/reply/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamReply(@RequestBody SupportRequest request,
                                    @RequestParam(defaultValue = "primary") String provider){
        return chatService.streamReply(request.customerName(),
                request.complaint(),
                request.tone(),
                provider
        );
    }
}
