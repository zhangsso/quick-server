package top.quick.ai.model;

import java.util.List;

public interface ChatModel {
    /**
     * 发送聊天消息并获取回复
     * @param messages 聊天消息历史
     * @return 模型回复
     */
    String chat(List<Message> messages);
    
    /**
     * 流式发送聊天消息并获取回复
     * @param messages 聊天消息历史
     * @param callback 回调函数处理流式响应
     */
    void streamChat(List<Message> messages, StreamCallback callback);
    
    /**
     * 消息类
     */
    class Message {
        private String role;
        private String content;
        
        public Message() {}
        
        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
        
        public String getRole() {
            return role;
        }
        
        public void setRole(String role) {
            this.role = role;
        }
        
        public String getContent() {
            return content;
        }
        
        public void setContent(String content) {
            this.content = content;
        }
    }
    
    /**
     * 流式响应回调接口
     */
    interface StreamCallback {
        void onMessage(String partialMessage);
        void onComplete();
        void onError(Exception e);
    }
}