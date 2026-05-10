package com.aijunction.optimization.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.SmartLifecycle;

import com.corundumstudio.socketio.SocketIOServer;

public class SocketIoLifecycle implements SmartLifecycle {

    private final ObjectProvider<SocketIOServer> socketServerProvider;
    private boolean running;

    public SocketIoLifecycle(ObjectProvider<SocketIOServer> socketServerProvider) {
        this.socketServerProvider = socketServerProvider;
    }

    @Override
    public void start() {
        SocketIOServer server = socketServerProvider.getIfAvailable();
        if (server != null && !running) {
            server.start();
            running = true;
        }
    }

    @Override
    public void stop() {
        SocketIOServer server = socketServerProvider.getIfAvailable();
        if (server != null && running) {
            server.stop();
            running = false;
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}
