package com.aoaojiao.batch.lock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * LocalJobLockStrategy 单元测试
 */
@DisplayName("LocalJobLockStrategy 测试")
class LocalJobLockStrategyTest {

    private LocalJobLockStrategy lockStrategy;

    @BeforeEach
    void setUp() {
        lockStrategy = new LocalJobLockStrategy();
    }

    @Nested
    @DisplayName("tryLock 测试")
    class TryLockTest {

        @Test
        @DisplayName("首次获取锁应成功")
        void shouldAcquireLockSuccessfully() {
            boolean result = lockStrategy.tryLock("testJob", "exec-1", 60000);
            assertTrue(result);
        }

        @Test
        @DisplayName("同一任务重复获取锁应失败")
        void shouldFailWhenLockAlreadyHeld() {
            lockStrategy.tryLock("testJob", "exec-1", 60000);
            boolean result = lockStrategy.tryLock("testJob", "exec-2", 60000);
            assertFalse(result);
        }

        @Test
        @DisplayName("不同任务可以同时获取锁")
        void shouldAllowDifferentJobsToAcquireLocks() {
            boolean result1 = lockStrategy.tryLock("job1", "exec-1", 60000);
            boolean result2 = lockStrategy.tryLock("job2", "exec-2", 60000);
            assertTrue(result1);
            assertTrue(result2);
        }

        @Test
        @DisplayName("锁过期后应能重新获取")
        void shouldAllowReacquireAfterExpiry() throws InterruptedException {
            lockStrategy.tryLock("testJob", "exec-1", 100); // 100ms超时
            Thread.sleep(150); // 等待锁过期
            boolean result = lockStrategy.tryLock("testJob", "exec-2", 60000);
            assertTrue(result);
        }
    }

    @Nested
    @DisplayName("unlock 测试")
    class UnlockTest {

        @Test
        @DisplayName("持有者释放锁应成功")
        void shouldUnlockSuccessfully() {
            lockStrategy.tryLock("testJob", "exec-1", 60000);
            boolean result = lockStrategy.unlock("testJob", "exec-1");
            assertTrue(result);
        }

        @Test
        @DisplayName("非持有者释放锁应失败")
        void shouldFailWhenNotHolder() {
            lockStrategy.tryLock("testJob", "exec-1", 60000);
            boolean result = lockStrategy.unlock("testJob", "exec-2");
            assertFalse(result);
        }

        @Test
        @DisplayName("释放不存在的锁应失败")
        void shouldFailWhenLockNotExists() {
            boolean result = lockStrategy.unlock("nonExistentJob", "exec-1");
            assertFalse(result);
        }

        @Test
        @DisplayName("释放锁后应能重新获取")
        void shouldAllowReacquireAfterUnlock() {
            lockStrategy.tryLock("testJob", "exec-1", 60000);
            lockStrategy.unlock("testJob", "exec-1");
            boolean result = lockStrategy.tryLock("testJob", "exec-2", 60000);
            assertTrue(result);
        }
    }

    @Nested
    @DisplayName("isLocked 测试")
    class IsLockedTest {

        @Test
        @DisplayName("有锁时应返回true")
        void shouldReturnTrueWhenLocked() {
            lockStrategy.tryLock("testJob", "exec-1", 60000);
            assertTrue(lockStrategy.isLocked("testJob"));
        }

        @Test
        @DisplayName("无锁时应返回false")
        void shouldReturnFalseWhenNotLocked() {
            assertFalse(lockStrategy.isLocked("testJob"));
        }

        @Test
        @DisplayName("锁过期后应返回false")
        void shouldReturnFalseWhenExpired() throws InterruptedException {
            lockStrategy.tryLock("testJob", "exec-1", 100);
            Thread.sleep(150);
            assertFalse(lockStrategy.isLocked("testJob"));
        }
    }

    @Nested
    @DisplayName("getLockHolder 测试")
    class GetLockHolderTest {

        @Test
        @DisplayName("有锁时应返回持有者ID")
        void shouldReturnHolderWhenLocked() {
            lockStrategy.tryLock("testJob", "exec-1", 60000);
            assertEquals("exec-1", lockStrategy.getLockHolder("testJob"));
        }

        @Test
        @DisplayName("无锁时应返回null")
        void shouldReturnNullWhenNotLocked() {
            assertNull(lockStrategy.getLockHolder("testJob"));
        }

        @Test
        @DisplayName("锁过期后应返回null")
        void shouldReturnNullWhenExpired() throws InterruptedException {
            lockStrategy.tryLock("testJob", "exec-1", 100);
            Thread.sleep(150);
            assertNull(lockStrategy.getLockHolder("testJob"));
        }
    }

    @Nested
    @DisplayName("forceUnlock 测试")
    class ForceUnlockTest {

        @Test
        @DisplayName("强制释放存在的锁应成功")
        void shouldForceUnlockSuccessfully() {
            lockStrategy.tryLock("testJob", "exec-1", 60000);
            boolean result = lockStrategy.forceUnlock("testJob");
            assertTrue(result);
            assertFalse(lockStrategy.isLocked("testJob"));
        }

        @Test
        @DisplayName("强制释放不存在的锁应返回false")
        void shouldReturnFalseWhenLockNotExists() {
            boolean result = lockStrategy.forceUnlock("nonExistentJob");
            assertFalse(result);
        }
    }
}
