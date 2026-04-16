package com.zhang.service.Impl;

import com.zhang.service.SseService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SSE 服务端实现类
 * 使用 Project Reactor 实现响应式流
 */
@Service
public class SseServiceImpl implements SseService {

    // 存储客户端连接，支持多个客户端同时连接
    private final Map<String, Sinks.Many<String>> clientSinks = new ConcurrentHashMap<>();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Flux<String> sendSimpleMessage(String message) {
        return Flux.just(message.split(""))
                .delayElements(Duration.ofMillis(100))
                .map(text -> "data:" + text + "\n\n");
    }

    @Override
    public Flux<String> sendNamedEvent(String eventName, String message) {
        return Flux.just(message)
                .map(text -> String.format("event:%s\ndata:%s\n\n", eventName, text));
    }

    @Override
    public Flux<String> sendIdMessage(String id, String message) {
        return Flux.just(message)
                .map(text -> String.format("id:%s\ndata:%s\n\n", id, text));
    }

    @Override
    public Flux<String> pushRealTimeData(String dataType) {
        return Flux.interval(Duration.ofSeconds(1))
                .take(30) // 30秒后自动结束
                .map(sequence -> {
                    String timestamp = LocalDateTime.now().format(formatter);
                    double value = Math.random() * 100;
                    return String.format("data:{\"type\":\"%s\",\"value\":%.2f,\"time\":\"%s\",\"seq\":%d}\n\n",
                            dataType, value, timestamp, sequence);
                });
    }

    @Override
    public Sinks.Many<String> getClientSink(String clientId) {
        return clientSinks.computeIfAbsent(clientId, id -> {
            System.out.println("客户端连接: " + id + " [" + LocalDateTime.now().format(formatter) + "]");
            // 创建支持多播的 Sink
            return Sinks.many().multicast().onBackpressureBuffer();
        });
    }

    @Override
    public void disconnectClient(String clientId) {
        Sinks.Many<String> sink = clientSinks.remove(clientId);
        if (sink != null) {
            sink.tryEmitComplete();
            System.out.println("客户端断开: " + clientId + " [" + LocalDateTime.now().format(formatter) + "]");
        }
    }

    /**
     * 向指定客户端推送消息
     * @param clientId 客户端ID
     * @param message 消息内容
     */
    public void pushToClient(String clientId, String message) {
        Sinks.Many<String> sink = clientSinks.get(clientId);
        if (sink != null) {
            String formattedMessage = String.format("data:%s\n\n", message);
            Sinks.EmitResult result = sink.tryEmitNext(formattedMessage);
            if (result.isFailure()) {
                System.err.println("消息发送失败: " + result);
                disconnectClient(clientId);
            }
        }
    }

    /**
     * 向所有客户端广播消息
     * @param message 消息内容
     */
    public void broadcastToAll(String message) {
        String formattedMessage = String.format("data:%s\n\n", message);
        clientSinks.forEach((clientId, sink) -> {
            Sinks.EmitResult result = sink.tryEmitNext(formattedMessage);
            if (result.isFailure()) {
                System.err.println("广播消息失败到 " + clientId + ": " + result);
                disconnectClient(clientId);
            }
        });
    }

    /**
     * 获取在线客户端数量
     * @return 在线客户端数量
     */
    public int getOnlineClientCount() {
        return clientSinks.size();
    }
}
