package com.diffuflow.notify;

import java.util.Map;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/** 通过 WebSocket(STOMP) 向用户主题推送进度与结果。 */
@Component
public class ProgressNotifier {

    private final SimpMessagingTemplate messaging;

    public ProgressNotifier(SimpMessagingTemplate messaging) {
        this.messaging = messaging;
    }

    public void publish(String userId, Map<String, Object> payload) {
        messaging.convertAndSend("/topic/user." + userId, payload);
    }
}
