package com.americanworx.toolsworx_backend.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.util.Optional;

@Component
public class WebSocketEventLogger {
    private static final Logger logger = LoggerFactory.getLogger(WebSocketEventLogger.class);

    @EventListener
    public void handleSessionConnected(SessionConnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = accessor.getSessionId();
        String destination = Optional.ofNullable(accessor.getDestination()).orElse("unknown");
        logger.info("WebSocket CONNECT session={} destination={}", sessionId, destination);
    }

    @EventListener
    public void handleSessionDisconnected(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = accessor.getSessionId();
        String reason = Optional.ofNullable(event.getCloseStatus()).map(Object::toString).orElse("clean");
        logger.info("WebSocket DISCONNECT session={} reason={}", sessionId, reason);
    }

    @EventListener
    public void handleSessionSubscribed(SessionSubscribeEvent event) {
        SimpMessageHeaderAccessor accessor = SimpMessageHeaderAccessor.wrap(event.getMessage());
        String sessionId = accessor.getSessionId();
        String destination = Optional.ofNullable(accessor.getDestination()).orElse("unknown");
        logger.info("WebSocket SUBSCRIBE session={} destination={}", sessionId, destination);
    }
}
