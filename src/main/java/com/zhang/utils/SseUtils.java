package com.zhang.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * SSE (Server-Sent Events) 服务端工具类
 * 用于管理SSE连接、推送消息和连接生命周期
 */
public class SseUtils {

    private static final Logger log = LoggerFactory.getLogger(SseUtils.class);

    /**
     * 使用map对象，关联用户id和sse的服务连接
     */
    private static Map<String, SseEmitter> sseClients = new ConcurrentHashMap<>();

    /**
     * 统计在线用户数
     */
    private static final AtomicInteger onlineCounts = new AtomicInteger(0);

    /**
     * 创建SSE连接
     * @param userId 用户ID
     * @return SseEmitter实例
     */
    public static SseEmitter connect(String userId) {
        // 设置超时时间，0代表永不过期；默认30秒，超时未完成任务则会抛出异常
        SseEmitter sseEmitter = new SseEmitter(0L);

        // 注册SSE的回调方法
        sseEmitter.onCompletion(completionCallback(userId));
        sseEmitter.onError(errorCallback(userId));
        sseEmitter.onTimeout(timeoutCallback(userId));

        sseClients.put(userId, sseEmitter);
        log.info("当前创建新的SSE连接，用户ID为：{}", userId);

        onlineCounts.getAndIncrement();

        return sseEmitter;
    }

    /**
     * 移除SSE连接
     * @param userId 用户ID
     */
    private static void removeConnection(String userId) {
        sseClients.remove(userId);
        log.info("已移除SSE连接，用户ID为：{}", userId);
        onlineCounts.getAndDecrement();
    }

    /**
     * 获取当前在线用户数
     * @return 在线用户数
     */
    public static int getOnlineCounts() {
        return onlineCounts.intValue();
    }

    /**
     * SSE连接完成时调用
     * @param userId 用户ID
     * @return Runnable回调
     */
    private static Runnable completionCallback(String userId) {
        return () -> {
            log.info("SSE连接完成并结束，用户ID为：{}", userId);
            removeConnection(userId);
        };
    }

    /**
     * SSE连接超时的时候进行调用
     * @param userId 用户ID
     * @return Runnable
     */
    private static Runnable timeoutCallback(String userId) {
        return () -> {
            log.info("SSE连接超时，用户ID为：{}", userId);
            removeConnection(userId);
        };
    }

    /**
     * SSE连接发生错误时调用
     * @param userId 用户ID
     * @return Consumer回调
     */
    private static Consumer<Throwable> errorCallback(String userId) {
        return throwable -> {
            log.info("SSE连接发生错误，用户ID为：{}", userId);
            removeConnection(userId);
        };
    }

    /**
     * 发送单条消息
     * @param userId 用户ID
     * @param message 推送的数据
     */
    public static void sendMessage(String userId, String message, SSEMsgType msgType) {
        if(CollectionUtils.isEmpty(sseClients)){
            return;
        }
        if(sseClients.containsKey(userId)){
            SseEmitter sseEmitter = sseClients.get(userId);
            sendEmitterMessage(sseEmitter, userId, message, msgType);
        }
    }
    /**
     * 使用SseEmitter推送消息
     * @param userId 用户ID
     * @param message 推送的数据
     */

    public static void sendEmitterMessage(SseEmitter sseEmitter,
                                   String userId,
                                   String message,
                                   SSEMsgType msgType) {
        try {
            SseEmitter.SseEventBuilder msg = SseEmitter.event()
                    .id(userId)
                    .data(message)
                    .name(msgType.type);
            sseEmitter.send(msg);
        } catch (IOException e) {
            log.error("SSE连接发生错误，用户ID为：{}", userId);
            removeConnection(userId);
        }
    }

    public static void stopServer(String userId) {
        if (CollectionUtils.isEmpty(sseClients)) {
            return;
        }

        SseEmitter sseEmitter = sseClients.get(userId);
        if (sseEmitter != null) {
            // complete 表示执行完毕，断开连接
            sseEmitter.complete();
            removeConnection(userId);
            log.info("连接关闭成功，被关闭的用户为 {}", userId);
        } else {
            log.warn("当前连接无需关闭，请不要重复操作");
        }
    }

    /**
     * 批量发送消息
     * @param message 推送的数据
     */
    public static void sendMessageToAllUsers(String message) {
        if (CollectionUtils.isEmpty(sseClients)) {
            return;
        }

        sseClients.forEach((userId, sseEmitter) -> {
            sendEmitterMessage(sseEmitter, userId, message, SSEMsgType.MESSAGE);
        });
    }

    /**
     * 关闭指定用户的SSE连接
     * @param userId 用户ID
     */
    public static void closeSSE(String userId) {
        SseEmitter emitter = sseClients.get(userId);
        if (emitter != null) {
            emitter.complete();
        }
    }
}
