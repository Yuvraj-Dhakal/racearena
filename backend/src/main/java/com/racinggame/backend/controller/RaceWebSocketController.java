package com.racinggame.backend.controller;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class RaceWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    public RaceWebSocketController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/race/{roomCode}/position")
    public void updatePosition(
            @DestinationVariable String roomCode,
            @Payload PositionUpdate update) {

        if (update == null || update.playerId() == null
                || !valid(update.x()) || !valid(update.y())
                || !valid(update.angle()) || !valid(update.speed())) {
            return;
        }

        messagingTemplate.convertAndSend(
                "/topic/race/" + roomCode.toUpperCase(),
                update
        );
    }

    private boolean valid(double value) {
        return Double.isFinite(value);
    }

    public record PositionUpdate(
            Long playerId,
            double x,
            double y,
            double angle,
            double speed
    ) {}
}
