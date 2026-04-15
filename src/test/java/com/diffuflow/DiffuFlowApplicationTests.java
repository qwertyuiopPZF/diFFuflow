package com.diffuflow;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("需要本机或 Testcontainers 提供 Redis 后再启用")
class DiffuFlowApplicationTests {

    @Test
    void contextLoads() {
        // 占位：集成测试请在 CI 中接入 Redis 后去掉 @Disabled
    }
}
