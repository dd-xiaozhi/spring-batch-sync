package com.aoaojiao.batch.lock;

/**
 * 任务并发模式枚举
 */
public enum ConcurrencyMode {
    
    /**
     * 允许多个实例同时执行（默认）
     */
    ALLOW_MULTIPLE,
    
    /**
     * 只允许一个实例执行，后续请求会被拒绝
     */
    SINGLE_INSTANCE_REJECT,
    
    /**
     * 只允许一个实例执行，后续请求会等待（排队）
     * 注意：此模式可能导致请求超时，谨慎使用
     */
    SINGLE_INSTANCE_WAIT
}
