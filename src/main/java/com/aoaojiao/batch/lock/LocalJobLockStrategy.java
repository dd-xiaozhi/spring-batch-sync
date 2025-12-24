package com.aoaojiao.batch.lock;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 本地任务锁策略实现
 * 基于 ConcurrentHashMap 实现，仅适用于单机环境
 * 
 * 分布式环境下请实现 {@link JobLockStrategy} 接口，使用 Redis 等分布式锁
 */
@Component
public class LocalJobLockStrategy implements JobLockStrategy {
    
    private final ConcurrentHashMap<String, LockInfo> locks = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    
    @Override
    public boolean tryLock(String jobName, String executionId, long timeoutMs) {
        LockInfo newLock = new LockInfo(executionId, System.currentTimeMillis(), timeoutMs);
        
        LockInfo existingLock = locks.putIfAbsent(jobName, newLock);
        
        if (existingLock == null) {
            // 成功获取锁，设置超时自动释放
            scheduleUnlock(jobName, executionId, timeoutMs);
            return true;
        }
        
        // 检查现有锁是否已过期
        if (existingLock.isExpired()) {
            // 尝试替换过期的锁
            if (locks.replace(jobName, existingLock, newLock)) {
                scheduleUnlock(jobName, executionId, timeoutMs);
                return true;
            }
        }
        
        return false;
    }
    
    @Override
    public boolean unlock(String jobName, String executionId) {
        LockInfo lockInfo = locks.get(jobName);
        
        if (lockInfo != null && lockInfo.getExecutionId().equals(executionId)) {
            return locks.remove(jobName, lockInfo);
        }
        
        return false;
    }
    
    @Override
    public boolean isLocked(String jobName) {
        LockInfo lockInfo = locks.get(jobName);
        
        if (lockInfo == null) {
            return false;
        }
        
        // 检查是否过期
        if (lockInfo.isExpired()) {
            locks.remove(jobName, lockInfo);
            return false;
        }
        
        return true;
    }
    
    @Override
    public String getLockHolder(String jobName) {
        LockInfo lockInfo = locks.get(jobName);
        
        if (lockInfo != null && !lockInfo.isExpired()) {
            return lockInfo.getExecutionId();
        }
        
        return null;
    }
    
    @Override
    public boolean forceUnlock(String jobName) {
        return locks.remove(jobName) != null;
    }
    
    private void scheduleUnlock(String jobName, String executionId, long timeoutMs) {
        scheduler.schedule(() -> {
            unlock(jobName, executionId);
        }, timeoutMs, TimeUnit.MILLISECONDS);
    }
    
    /**
     * 锁信息
     */
    private static class LockInfo {
        private final String executionId;
        private final long lockTime;
        private final long timeoutMs;
        
        public LockInfo(String executionId, long lockTime, long timeoutMs) {
            this.executionId = executionId;
            this.lockTime = lockTime;
            this.timeoutMs = timeoutMs;
        }
        
        public String getExecutionId() {
            return executionId;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() - lockTime > timeoutMs;
        }
    }
}
