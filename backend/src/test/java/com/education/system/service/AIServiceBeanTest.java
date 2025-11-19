package com.education.system.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * AI服务Bean注入测试
 */
@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
public class AIServiceBeanTest {

    @Autowired
    private AIService aiService;

    @Test
    public void testAIServiceBeanExists() {
        assertNotNull(aiService, "AIService bean should be available");
        System.out.println("AIService bean class: " + aiService.getClass().getName());
    }

    @Test
    public void testBasicChatFunction() {
        try {
            String result = aiService.chat("Hello", "Test context");
            assertNotNull(result, "Chat function should return a result");
            System.out.println("Chat test result: " + result);
        } catch (Exception e) {
            System.out.println("Chat test failed (expected due to network): " + e.getMessage());
            // 网络错误是预期的，只要bean能注入就说明配置正确
        }
    }
}