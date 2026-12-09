package com.jiankun.aicode.config;

import dev.langchain4j.http.client.HttpClientBuilder;
import dev.langchain4j.http.client.jdk.JdkHttpClientBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * langchain4j HTTP 传输层配置
 * <p>
 * 背景：langchain4j-open-ai-spring-boot-starter 的 AutoConfig 用
 * {@code @Qualifier("openAiChatModelHttpClientBuilder")} 精确指定了模型 bean 要用的 HttpClientBuilder，
 * 而它自己的实现是 SpringRestClient；SpringRestClient 内部又通过 Spring Boot 的 ClientHttpRequestFactories
 * 自动探测具体实现。classpath 上存在 httpclient5 时（由 Selenium / webdrivermanager 带入，截图功能必需），
 * 会选中 HttpComponentsClientHttpRequestFactory，该客户端请求 api.deepseek.com 只会拿到
 * "HTTP 200 + 一个字节 {" 的残缺响应，进而抛出 JsonEOFException。
 * <p>
 * 这里用同样的限定符提供 JDK HttpClient 实现，并标记 @Primary 压过 AutoConfig 的默认实现，
 * 从而让所有模型都走 JDK HttpClient，同时不影响 Selenium 使用 httpclient5。
 *
 * @author lijiankun
 */
@Configuration
public class HttpTransportConfig {

    /**
     * 同步 ChatModel 使用的传输层（对应 AutoConfig 的 openAiChatModelHttpClientBuilder）
     *
     * @return JDK HttpClient 构建器
     */
    @Bean
    @Primary
    @Qualifier("openAiChatModelHttpClientBuilder")
    public HttpClientBuilder chatHttpClientBuilder() {
        return new JdkHttpClientBuilder();
    }

    /**
     * 流式 StreamingChatModel 使用的传输层（对应 AutoConfig 的 openAiStreamingChatModelHttpClientBuilder）
     *
     * @return JDK HttpClient 构建器
     */
    @Bean
    @Primary
    @Qualifier("openAiStreamingChatModelHttpClientBuilder")
    public HttpClientBuilder streamingChatHttpClientBuilder() {
        return new JdkHttpClientBuilder();
    }
}
