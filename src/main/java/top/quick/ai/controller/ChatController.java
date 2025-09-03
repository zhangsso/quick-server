package top.quick.ai.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;
import top.quick.ai.model.ChatModel;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    
    private final ChatModel chatModel;
    
    @Autowired
    public ChatController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }
    
    /**
     * 普通聊天接口
     */
    @PostMapping("/message")
    public ResponseEntity<String> chat(@RequestBody List<ChatModel.Message> messages) {
        try {
            String response = chatModel.chat(messages);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error processing request: " + e.getMessage());
        }
    }
    
    /**
     * 流式聊天接口，支持SSE
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseBodyEmitter streamChat(@RequestBody List<ChatModel.Message> messages) {
        ResponseBodyEmitter emitter = new ResponseBodyEmitter();
        
        try {
            chatModel.streamChat(messages, new ChatModel.StreamCallback() {
                @Override
                public void onMessage(String partialMessage) {
                    try {
                        emitter.send(partialMessage);
                    } catch (IOException e) {
                        emitter.completeWithError(e);
                    }
                }
                
                @Override
                public void onComplete() {
                    emitter.complete();
                }
                
                @Override
                public void onError(Exception e) {
                    emitter.completeWithError(e);
                }
            });
        } catch (Exception e) {
            emitter.completeWithError(e);
        }
        
        return emitter;
    }
}