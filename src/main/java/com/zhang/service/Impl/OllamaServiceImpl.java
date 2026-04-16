package com.zhang.service.Impl;


import com.zhang.service.OllamaService;
import com.zhang.utils.ChatTypeEnum;
import com.zhang.utils.SSEMsgType;
import com.zhang.utils.SseUtils;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class OllamaServiceImpl implements OllamaService {

	private final ChatClient chatClient;

	@Resource
	private ChatRecordServiceImpl chatRecordService;

	// 推荐方式：注入 Builder 并构建
	public OllamaServiceImpl(ChatClient.Builder chatClientBuilder) {
		this.chatClient = chatClientBuilder.build();
	}

	@Override
	public String aiollamaChat(String msg) {
		return chatClient.prompt()
				.user(msg)
				.call()
				.content();
	}

	@Override
	public Flux<String> aiollamaChatStream(String msg) {
		return chatClient.prompt()
				.user(msg)
				.stream()
				.content()
				.doOnNext(content -> System.out.print(content));
	}

	@Override
	public void doDoctorStream(String userName, String message) {

		//保存用户发送的记录
		chatRecordService.saveRecord(userName, message, ChatTypeEnum.USER);

		// 使用 StringBuilder 收集完整的 AI 回答
		StringBuilder fullResponse = new StringBuilder();

		chatClient.prompt()
				.user(message)
				.stream()
				.content()
				.doOnNext(content -> {
					// 累积完整回答
					fullResponse.append(content);
					// 实时推送给客户端
					SseUtils.sendMessage(userName, content, SSEMsgType.ADD);
				})
				.doOnComplete(() -> {
					// 流式响应完成，保存完整的 AI 回答
					String completeAnswer = fullResponse.toString();
					chatRecordService.saveRecord(userName, completeAnswer, ChatTypeEnum.BOT);
					// 发送结束标记
					SseUtils.sendMessage(userName, "over", SSEMsgType.FINISH);
				})
				.doOnError(error -> {
					SseUtils.sendMessage(userName, "回答出错: " + error.getMessage(), SSEMsgType.ADD);
					SseUtils.sendMessage(userName, "over", SSEMsgType.FINISH);
				})
				.subscribe();
	}

}
