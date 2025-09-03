package top.quick.config;

import ai.z.openapi.ZhipuAiClient;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIClientConfiguration {
    @Resource
    private ApplicationConfig applicationConfig;

    @Bean
    public ZhipuAiClient  zhipuAiClient(){
        return  ZhipuAiClient.builder()
                .apiKey(applicationConfig.getZhipuApiKey())
                .build();
    }
}
