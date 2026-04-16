package com.zhang.service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

/**
 * SSE (Server-Sent Events) 服务端接口
 * 提供流式消息推送功能
 */
public interface SseService {

    /**
     * 发送简单文本消息流
     * @param message 消息内容
     * @return 流式响应
     */
    Flux<String> sendSimpleMessage(String message);

    /**
     * 发送带事件名称的消息流
     * @param eventName 事件名称
     * @param message 消息内容
     * @return 流式响应
     */
    Flux<String> sendNamedEvent(String eventName, String message);

    /**
     * 发送带ID的消息流
     * @param id 消息ID
     * @param message 消息内容
     * @return 流式响应
     */
    Flux<String> sendIdMessage(String id, String message);

    /**
     * 模拟实时数据推送（如股票价格、传感器数据等）
     * @param dataType 数据类型
     * @return 流式数据
     */
    Flux<String> pushRealTimeData(String dataType);

    /**
     * 获取 Sinks 实例，用于手动控制消息推送
     * @param clientId 客户端ID
     * @return Sinks.Many<String>
     */
    Sinks.Many<String> getClientSink(String clientId);

    /**
     * 断开客户端连接
     * @param clientId 客户端ID
     */
    void disconnectClient(String clientId);
}
