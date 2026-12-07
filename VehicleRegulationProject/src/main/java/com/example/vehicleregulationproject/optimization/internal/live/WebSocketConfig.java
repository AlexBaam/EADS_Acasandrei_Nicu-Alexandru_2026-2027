package com.example.vehicleregulationproject.optimization.internal.live;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Lab 7 Advanced – Spring WebSocket with STOMP.
 *
 * WebSocket = one long-lived, two-way TCP connection between browser and server, so the server can
 * PUSH data (no polling of GET /jobs/{id} every second).
 * STOMP = a small text protocol on top of it with frames like CONNECT, SUBSCRIBE, MESSAGE. It gives
 * us "destinations" (like topics): a client subscribes to /topic/optimization/jobs and receives
 * every message the server sends there.
 *
 *   browser ──CONNECT ws://host/ws──▶ VROS
 *   browser ──SUBSCRIBE /topic/optimization/jobs──▶ simple in-memory broker
 *   VROS (JobUpdatesBroadcaster) ──convertAndSend("/topic/optimization/jobs", update)──▶ every subscriber
 *
 * The simple broker lives inside this JVM. With several VROS instances you would switch to a
 * broker relay (RabbitMQ/ActiveMQ with STOMP) – each instance here already reads ALL progress
 * events (see OptimizationProgressListener), so each can serve its own connected browsers.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");                 // server -> clients
        registry.setApplicationDestinationPrefixes("/app");    // clients -> server (@MessageMapping, unused for now)
    }
}
