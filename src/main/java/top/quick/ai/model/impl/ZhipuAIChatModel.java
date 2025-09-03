package top.quick.ai.model.impl;

import ai.z.openapi.ZhipuAiClient;
import ai.z.openapi.service.model.ChatCompletionCreateParams;
import ai.z.openapi.service.model.ChatCompletionResponse;
import ai.z.openapi.service.model.ChatMessage;
import ai.z.openapi.service.model.Delta;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import top.quick.ai.model.ChatModel;
import top.quick.config.ApplicationConfig;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ZhipuAIChatModel implements ChatModel {

    @Resource
    private ZhipuAiClient client;
    @Resource
    private ApplicationConfig applicationConfig;


    @Override
    public String chat(List<Message> messages) {
        try {
            // 转换消息格式
            List<ChatMessage> chatMessages = messages.stream()
                    .map(msg -> ChatMessage.builder()
                            .role(msg.getRole())
                            .content(msg.getContent())
                            .build())
                    .collect(Collectors.toList());

            // 创建请求
            ChatCompletionCreateParams request = ChatCompletionCreateParams.builder()
                    .model(applicationConfig.getZhipuModel())
                    .messages(chatMessages)
                    .stream(false)
                    .temperature(0.6f)
                    .maxTokens(1024)
                    .build();

            // 发送请求并获取响应
            ChatCompletionResponse response = client.chat().createChatCompletion(request);

            // 返回回复内容
            if (response != null && response.isSuccess() &&
                    response.getData() != null &&
                    response.getData().getChoices() != null &&
                    !response.getData().getChoices().isEmpty()) {
                Object content = response.getData().getChoices().get(0).getMessage().getContent();
                return content != null ? content.toString() : "";
            }

            return "Error: " + (response != null ? response.getMsg() : "Empty response");
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @Override
    public void streamChat(List<Message> messages, StreamCallback callback) {
        try {
            // 转换消息格式
            List<ChatMessage> chatMessages = messages.stream()
                    .map(msg -> ChatMessage.builder()
                            .role(msg.getRole())
                            .content(msg.getContent())
                            .build())
                    .collect(Collectors.toList());

            // 创建流式请求
            ChatCompletionCreateParams request = ChatCompletionCreateParams.builder()
                    .model(applicationConfig.getZhipuModel())
                    .messages(chatMessages)
                    .stream(true) // 启用流式输出
                    .temperature(0.6f)
                    .maxTokens(1024)
                    .build();

            // 发送流式请求
            ChatCompletionResponse response = client.chat().createChatCompletion(request);

            if (response.isSuccess() && response.getFlowable() != null) {
                response.getFlowable().subscribe(
                        data -> {
                            // 处理流式数据块
                            if (data.getChoices() != null && !data.getChoices().isEmpty()) {
                                Delta delta = data.getChoices().get(0).getDelta();
                                if (delta != null && delta.getContent() != null) {
                                    callback.onMessage(delta.getContent().toString());
                                }
                            }
                        },
                        error -> callback.onError(new Exception("Stream error: " + error.getMessage())),
                        () -> callback.onComplete()
                );
            } else {
                callback.onError(new Exception("Failed to create stream: " + (response != null ? response.getMsg() : "Unknown error")));
            }
        } catch (Exception e) {
            callback.onError(e);
        }
    }
}