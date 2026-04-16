package com.zhang.utils;

/**
 * SSE 消息类型枚举
 */
public enum SSEMsgType {
    /**
     * 普通消息
     */
    MESSAGE("message"),

    /**
     * 系统通知
     */
    SYSTEM("system"),

    /**
     * 添加事件
     */
    ADD("add"),

    /**
     * 结束事件
     */
    FINISH("finish"),
    /**
     * 错误消息
     */
    ERROR("error"),

    /**
     * 自定义事件
     */
    CUSTOM("custom");

    public final String type;

    SSEMsgType(String type) {
        this.type = type;
    }
}
