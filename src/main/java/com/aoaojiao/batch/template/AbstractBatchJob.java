package com.aoaojiao.batch.template;

import com.aoaojiao.batch.lock.ConcurrencyMode;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;

import java.util.TimeZone;

/**
 * 抽象批处理任务模板类
 * 继承此类只需实现具体的业务逻辑方法即可
 */
public interface AbstractBatchJob<I, O> {
    
    /**
     * 获取任务名称，用于注册Job
     */
    String getJobName();
    
    /**
     * 获取步骤名称
     */
    default String getStepName() {
        return getJobName() + "Step";
    }
    
    /**
     * 读取数据的具体实现
     */
    ItemReader<I> createItemReader();
    
    /**
     * 处理数据的具体实现
     */
    ItemProcessor<I, O> createItemProcessor();
    
    /**
     * 写入数据的具体实现
     */
    ItemWriter<O> createItemWriter();
    
    /**
     * 获取chunk大小，默认为10
     */
    default int getChunkSize() {
        return 10;
    }
    
    /**
     * 是否允许重启，默认为true
     */
    default boolean isRestartable() {
        return true;
    }
    
    /**
     * 获取任务描述
     */
    default String getJobDescription() {
        return "Batch job: " + getJobName();
    }
    
    /**
     * 是否启用定时任务，默认为false
     * 子类重写此方法返回true来启用定时任务
     */
    default boolean isScheduleEnabled() {
        return false;
    }
    
    /**
     * 获取定时任务的Cron表达式
     * 只有当isScheduleEnabled()返回true时才会被调用
     * 默认不启动定时任务
     */
    default String getScheduleCron() {
        return null;
    }
    
    /**
     * 获取定时任务的时区，默认为系统时区
     */
    default String getScheduleZone() {
        return TimeZone.getDefault().getID();
    }
    
    /**
     * 定时任务执行前的回调方法
     * 可以在这里进行一些预处理操作
     */
    default void beforeScheduledExecution() {
        // 默认空实现，子类可以重写
    }
    
    /**
     * 定时任务执行后的回调方法
     * 可以在这里进行一些后处理操作
     */
    default void afterScheduledExecution(boolean success, String message) {
        // 默认空实现，子类可以重写
    }
    
    // ==================== 并发控制配置 ====================
    
    /**
     * 获取任务的并发模式
     * 默认允许多个实例同时执行
     * 
     * @return 并发模式
     */
    default ConcurrencyMode getConcurrencyMode() {
        return ConcurrencyMode.ALLOW_MULTIPLE;
    }
    
    /**
     * 获取任务锁的超时时间（毫秒）
     * 只在 SINGLE_INSTANCE_REJECT 或 SINGLE_INSTANCE_WAIT 模式下有效
     * 默认为 1 小时
     * 
     * @return 锁超时时间（毫秒）
     */
    default long getLockTimeoutMs() {
        return 3600000L; // 1 hour
    }
    
    /**
     * 获取等待锁的超时时间（毫秒）
     * 只在 SINGLE_INSTANCE_WAIT 模式下有效
     * 默认为 30 秒
     * 
     * @return 等待超时时间（毫秒）
     */
    default long getWaitTimeoutMs() {
        return 30000L; // 30 seconds
    }
}