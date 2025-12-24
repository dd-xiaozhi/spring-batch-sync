package com.aoaojiao.batch.lock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ConcurrencyMode 枚举测试
 */
@DisplayName("ConcurrencyMode 测试")
class ConcurrencyModeTest {

    @Test
    @DisplayName("应包含三种并发模式")
    void shouldHaveThreeModes() {
        assertEquals(3, ConcurrencyMode.values().length);
    }

    @Test
    @DisplayName("ALLOW_MULTIPLE 应存在")
    void allowMultipleShouldExist() {
        assertNotNull(ConcurrencyMode.ALLOW_MULTIPLE);
        assertEquals("ALLOW_MULTIPLE", ConcurrencyMode.ALLOW_MULTIPLE.name());
    }

    @Test
    @DisplayName("SINGLE_INSTANCE_REJECT 应存在")
    void singleInstanceRejectShouldExist() {
        assertNotNull(ConcurrencyMode.SINGLE_INSTANCE_REJECT);
        assertEquals("SINGLE_INSTANCE_REJECT", ConcurrencyMode.SINGLE_INSTANCE_REJECT.name());
    }

    @Test
    @DisplayName("SINGLE_INSTANCE_WAIT 应存在")
    void singleInstanceWaitShouldExist() {
        assertNotNull(ConcurrencyMode.SINGLE_INSTANCE_WAIT);
        assertEquals("SINGLE_INSTANCE_WAIT", ConcurrencyMode.SINGLE_INSTANCE_WAIT.name());
    }

    @Test
    @DisplayName("valueOf 应正确解析")
    void valueOfShouldWork() {
        assertEquals(ConcurrencyMode.ALLOW_MULTIPLE, ConcurrencyMode.valueOf("ALLOW_MULTIPLE"));
        assertEquals(ConcurrencyMode.SINGLE_INSTANCE_REJECT, ConcurrencyMode.valueOf("SINGLE_INSTANCE_REJECT"));
        assertEquals(ConcurrencyMode.SINGLE_INSTANCE_WAIT, ConcurrencyMode.valueOf("SINGLE_INSTANCE_WAIT"));
    }
}
