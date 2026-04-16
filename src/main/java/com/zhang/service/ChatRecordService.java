package com.zhang.service;

import com.zhang.bean.ChatRecord;
import com.zhang.utils.ChatTypeEnum;

import java.util.List;

public interface ChatRecordService {

    /**
     * 保存用户和ai的聊天记录
     * @param userName 用户名
     * @param message 消息内容
     * @param chatType 聊天类型
     */
    public void saveRecord(String userName, String message, ChatTypeEnum chatType);

    /**
     * 获取指定用户的聊天记录
     * @param userName 用户名
     * @return 聊天记录列表
     */
    public List<ChatRecord> getChatRecord(String userName);

}
