# Quick Server

一个基于 Spring Boot 的轻量级服务端项目，旨在快速搭建基础服务。

## 技术栈

- Java 21
- Spring Boot 3.5.5
- Maven 3.x

## 环境配置

1. 安装 JDK 21
2. 配置环境变量 JAVA_HOME 指向 JDK 21 安装目录
3. 将 JDK 的 bin 目录添加到 PATH 环境变量中

## 构建项目

```bash
mvn clean install
```

## 运行项目

```bash
mvn spring-boot:run
```

## 智谱AI集成

项目已集成智谱AI的GLM-4.5-Flash模型，提供以下功能：

1. 普通聊天接口: `POST /api/chat/message`
2. 流式聊天接口: `POST /api/chat/stream` (支持SSE)

### 配置

在 `src/main/resources/application.properties` 文件中配置您的智谱AI API密钥：

```properties
zhipu.ai.api-key=YOUR_API_KEY
zhipu.ai.model=glm-4.5-flash
```

支持的模型包括：
- glm-4.5-flash (默认)
- glm-4.5
- glm-4
- glm-3-turbo

### 使用说明

确保您已经：
1. 在智谱AI平台获取了API Key
2. 将API Key配置在[application.properties](file://E:\zhangsso\coding\quick-server\target\classes\application.properties)文件中
3. 正确配置了Java 21环境

## 部署

```bash
java -jar quick-server-0.0.1-SNAPSHOT.jar
```