package com.chat.controller;

import com.chat.model.ChatMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Objects;

@Slf4j
@Controller
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Serve the chat UI page.
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    /**
     * Handles messages sent to /app/chat.sendMessage
     * Broadcasts to all subscribers of /topic/public
     */
    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(@Payload ChatMessage chatMessage) {
        log.info("Message from [{}]: {}", chatMessage.getSender(), chatMessage.getContent());
        return chatMessage;
    }

    /**
     * Handles user joining — /app/chat.addUser
     * Stores username in WebSocket session and broadcasts JOIN event.
     */
    @MessageMapping("/chat.addUser")
    @SendTo("/topic/public")
    public ChatMessage addUser(
            @Payload ChatMessage chatMessage,
            SimpMessageHeaderAccessor headerAccessor) {

        // Store username in WebSocket session attributes
        Objects.requireNonNull(headerAccessor.getSessionAttributes())
               .put("username", chatMessage.getSender());

        log.info("User joined: {}", chatMessage.getSender());

        return ChatMessage.builder()
                .type(ChatMessage.MessageType.JOIN)
                .sender(chatMessage.getSender())
                .content(chatMessage.getSender() + " joined the chat!")
                .build();
    }

    /**
     * Handles WebSocket disconnect events — broadcasts LEAVE notification.
     */
    @org.springframework.context.event.EventListener
    public void handleWebSocketDisconnectListener(
            org.springframework.web.socket.messaging.SessionDisconnectEvent event) {

        SimpMessageHeaderAccessor headerAccessor =
                SimpMessageHeaderAccessor.wrap(event.getMessage());

        String username = (String) Objects.requireNonNull(
                headerAccessor.getSessionAttributes()).get("username");

        if (username != null) {
            log.info("User disconnected: {}", username);

            ChatMessage leaveMessage = ChatMessage.builder()
                    .type(ChatMessage.MessageType.LEAVE)
                    .sender(username)
                    .content(username + " left the chat.")
                    .build();

            messagingTemplate.convertAndSend("/topic/public", leaveMessage);
        }
    }
}
