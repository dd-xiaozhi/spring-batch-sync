package com.aoaojiao.batch.lock;

/**
 * 任务锁策略接口
 * 用于控制任务的并发执行
 * 
 * 默认提供单机实现 {@link LocalJobLockStrategy}
 * 分布式环境下可以实现此接口，使用 Redis 等分布式锁
 */
public interface JobLockStrategy {
    
    /**
     * 尝试获取任务锁
     * 
     * @param jobName 任务名称
     * @param executionId 执行ID（用于标识当前执行实例）
     * @param timeoutMs 锁超时时间（毫秒），超时后自动释放
     * @return 是否成功获取锁
     */
    boolean tryLock(String jobName, String executionId, long timeoutMs);
    
    /**
     * 释放任务锁
     * 
     * @param jobName 任务名称
     * @param executionId 执行ID
     * @return 是否成功释放锁
     */
    boolean unlock(String jobName, String executionId);
    
    /**
     * 检查任务是否被锁定
     * 
     * @param jobName 任务名称
     * @return 是否被锁定
     */
    boolean isLocked(String jobName);
    
    /**
     * 获取当前持有锁的执行ID
     * 
     * @param jobName 任务名称
     * @return 执行ID，如果没有锁则返回null
     */
    String getLockHolder(String jobName);
    
    /**
     * 强制释放锁（管理员操作）
     * 
     * @param jobName 任务名称
     * @return 是否成功释放
     */
    boolean forceUnlock(String jobName);
}
