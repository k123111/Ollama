package com.zhang.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

@Data
@TableName("chat_record")
public class ChatRecord {
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    
    @TableField("content")
    private String content;
    
    @TableField("chat_type")
    private String chatType;
    
    @TableField("chat_time")
    private LocalDateTime chatTime;
    
    @TableField("family_member")
    private String familyMember;
}
