package com.zhang.controller;

import com.zhang.utils.SSEMsgType;
import com.zhang.utils.SseUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.HashMap;
import java.util.Map;

/**
 * SSE 服务端控制器
 * 基于 SseEmitter 实现
 */
@RestController
@RequestMapping("/sse")
public class SseController {

    /**
     * 创建 SSE 连接
     * 访问: http://localhost:8080/sse/connect?userId=client_1001
     */
    @GetMapping(value = "/connect")
    public SseEmitter connect(@RequestParam(required = false) String userId) {
        if (userId == null || userId.isEmpty()) {
            userId = "anonymous_" + System.currentTimeMillis();
        }
        return SseUtils.connect(userId);
    }

    /**
     * 发送单条消息
     * 访问: http://localhost:8080/sse/sendMessage?userId=client_1001&message=你好
     */
    @GetMapping("/sendMessage")
    public String sendMessage(@RequestParam(required = false) String userId, 
                              @RequestParam(required = false) String message) {
        if (userId == null || message == null) {
            return "参数缺失：请提供 userId 和 message";
        }
        SseUtils.sendMessage(userId, message, SSEMsgType.MESSAGE);
        return "OK";
    }

    /**
     * 发送单条消息给所有用户
     * 访问: http://localhost:8080/sse/sendMessageAll?message=你好
     */
    @GetMapping("/sendMessageAll")
    public String sendMessageAll(@RequestParam(required = false) String message) {
        SseUtils.sendMessageToAllUsers(message);
        return "OK";
    }

    /**
     * add事件流式输出
     * 访问: http://localhost:8080/sse/sendMessageAdd?userId=client_1001&message=你好
     */
    @GetMapping("/sendMessageAdd")
    public String sendMessageAdd(@RequestParam(required = false) String userId,
                                 @RequestParam(required = false) String message) throws Exception{

        for (int i = 0; i < 10; i++) {
            Thread.sleep(200);
            SseUtils.sendMessage(userId, message + "-" + i, SSEMsgType.ADD);
        }
        return "OK";
    }

    /**
     * 停止服务
     * 访问: http://localhost:8080/sse/stop?userId=client_1001
     */
    @GetMapping("stop")
    public Object stopServer(@RequestParam(required = false) String userId) {
        SseUtils.stopServer(userId);
        return "OK";
    }

    /**
     * 获取当前连接的用户列表
     * 访问: http://localhost:8080/sse/getConnectedUsers
     */
    @GetMapping("/getOnlineCounts")
    public Object getOnlineCounts() {
        return SseUtils.getOnlineCounts();
    }

    /**
     * 向指定用户推送消息
     * 访问: POST http://localhost:8080/sse/push
     * Body: {"userId": "client_1001", "message": "你好"}
     */
    @PostMapping("/push")
    public Map<String, Object> pushToClient(@RequestBody Map<String, String> request) {
        String userId = request.get("userId");
        String message = request.get("message");

        if (userId == null || message == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "userId 和 message 不能为空");
            return error;
        }

        // 使用 SseUtils 发送消息，默认类型为 MESSAGE
        SseUtils.sendMessage(userId, message, SSEMsgType.MESSAGE);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "消息已推送");
        return result;
    }

    /**
     * 关闭指定用户的 SSE 连接
     * 访问: POST http://localhost:8080/sse/close
     * Body: {"userId": "client_1001"}
     */
    @PostMapping("/close")
    public Map<String, Object> closeConnection(@RequestBody Map<String, String> request) {
        String userId = request.get("userId");

        if (userId == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "userId 不能为空");
            return error;
        }

        SseUtils.closeSSE(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "连接已关闭");
        return result;
    }
}
