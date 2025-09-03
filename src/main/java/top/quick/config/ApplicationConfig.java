package top.quick.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class ApplicationConfig {
    @Value("${zhipu.ai.api-key:}")
    private String zhipuApiKey;

    @Value("${zhipu.ai.model:#{T(ai.z.openapi.core.Constants).ModelChatGLM4_5_Flash}}")
    private String zhipuModel;

}