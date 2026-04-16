package com.zhang.utils;

public enum ChatTypeEnum {

    USER("user","用户回复的类型"),
    BOT("bot","AI回复的类型");

    public final String type;
    public final String value;

    ChatTypeEnum(String type, String value) {
        this.type = type;
        this.value = value;
    }
}
