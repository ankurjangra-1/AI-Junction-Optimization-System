package com.aijunction.optimization.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

import com.corundumstudio.socketio.Configuration;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.protocol.JacksonJsonSupport;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

@org.springframework.context.annotation.Configuration
public class SocketIoConfig {

    @Bean(destroyMethod = "stop")
    @ConditionalOnProperty(name = "app.socket-io.enabled", havingValue = "true", matchIfMissing = true)
    SocketIOServer socketIOServer(
            @Value("${app.socket-io.host}") String host,
            @Value("${app.socket-io.port}") int port,
            ObjectMapper objectMapper) {
        Configuration configuration = new Configuration();
        configuration.setHostname(host);
        configuration.setPort(port);
        configuration.setOrigin("*");
        ObjectMapper socketObjectMapper = objectMapper.copy().disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        configuration.setJsonSupport(new JacksonJsonSupport() {
            {
                init(socketObjectMapper);
            }
        });
        return new SocketIOServer(configuration);
    }

    @Bean
    SocketIoLifecycle socketIoLifecycle(ObjectProvider<SocketIOServer> socketServerProvider) {
        return new SocketIoLifecycle(socketServerProvider);
    }
}
