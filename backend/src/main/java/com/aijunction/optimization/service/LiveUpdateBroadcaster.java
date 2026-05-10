package com.aijunction.optimization.service;

import java.util.Map;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.aijunction.optimization.config.SocketIoLifecycle;
import com.aijunction.optimization.dto.JunctionSnapshotDto;
import com.corundumstudio.socketio.SocketIOServer;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LiveUpdateBroadcaster {

    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectProvider<SocketIOServer> socketIOServerProvider;
    private final SocketIoLifecycle socketIoLifecycle;
    private final ObjectMapper objectMapper;

    public void broadcast(JunctionSnapshotDto snapshot) {
        messagingTemplate.convertAndSend("/topic/junction", snapshot);
        SocketIOServer socketIOServer = socketIOServerProvider.getIfAvailable();
        if (socketIOServer != null) {
            Map<String, Object> socketPayload = objectMapper.convertValue(snapshot, new TypeReference<>() {
            });
            socketIOServer.getBroadcastOperations().sendEvent("junction:update", socketPayload);
        }
    }

    public boolean isSocketServerRunning() {
        return socketIoLifecycle.isRunning();
    }
}
