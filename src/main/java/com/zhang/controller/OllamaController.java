package com.zhang.controller;


import com.zhang.bean.ChatEntity;
import com.zhang.service.ChatRecordService;
import com.zhang.service.OllamaService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.ArrayList;
import java.util.List;

@CrossOrigin
@Slf4j
@RestController
@RequestMapping("/ollama")
public class OllamaController {

	@Resource
	private OllamaService ollamaService;

	@Resource
	private ChatRecordService chatRecordService;

	/**
	 * 同步调用 - 等待完整响应后返回
	 */
	@GetMapping("/ai/chat")
	public String aiollamaChat(@RequestParam String msg) {
		return ollamaService.aiollamaChat(msg);
	}

	/**
	 * 流式接口：直接返回Flux<String>，Spring Boot 3.x自动处理UTF-8编码
	 */
	@GetMapping(value = "/ai/stream", produces = "text/event-stream;charset=UTF-8")
	public Flux<String> aiollamaChatStream(@RequestParam String msg) {
		return ollamaService.aiollamaChatStream(msg);
	}
	@PostMapping(value = "/doctor/stream", produces = "text/event-stream;charset=UTF-8")
	public void aiollamaDoctorStream(@RequestBody ChatEntity chatEntity) {
		log.info("chatEntity: {}", chatEntity);
		String userName = chatEntity.getCurrentUserName();
		String message = chatEntity.getMessage();
		ollamaService.doDoctorStream(userName, message);
	}

	/**
	 * 获取指定用户的聊天记录
	 */

	@GetMapping("/getRecords")
	public Object aiOllamaDoctorStream(@RequestParam String who) {
		return chatRecordService.getChatRecord(who);
	}


}
