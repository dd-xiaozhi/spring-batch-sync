package com.aoaojiao.batch.factory;

import com.aoaojiao.batch.template.AbstractBatchJob;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import jakarta.annotation.Resource;

import java.util.HashMap;
import java.util.Map;

/**
 * 批处理任务工厂类
 * 负责根据AbstractBatchJob创建对应的Job实例
 */
@Configuration
public class BatchJobFactory {

    @Resource
    private JobRepository jobRepository;
    
    @Resource
    private PlatformTransactionManager transactionManager;
    
    @Resource
    private ApplicationContext applicationContext;
    
    @Resource
    private JobRegistry jobRegistry;

    /**
     * 创建所有批处理任务的Job Bean
     */
    @Bean
    public Map<String, Job> batchJobs() {
        Map<String, Job> jobs = new HashMap<>();
        
        // 获取所有继承AbstractBatchJob的bean
        Map<String, AbstractBatchJob> batchJobBeans = applicationContext.getBeansOfType(AbstractBatchJob.class);
        
        for (Map.Entry<String, AbstractBatchJob> entry : batchJobBeans.entrySet()) {
            AbstractBatchJob<?, ?> batchJob = entry.getValue();
            Job job = createJob(batchJob);
            jobs.put(batchJob.getJobName(), job);
            
            // 手动注册到JobRegistry
            try {
                jobRegistry.register(new org.springframework.batch.core.configuration.support.ReferenceJobFactory(job));
                System.out.println("已注册批处理任务到JobRegistry: " + batchJob.getJobName());
            } catch (Exception e) {
                System.err.println("注册任务到JobRegistry失败: " + batchJob.getJobName() + " - " + e.getMessage());
            }
            
            System.out.println("已注册批处理任务: " + batchJob.getJobName());
        }
        
        return jobs;
    }

    /**
     * 根据AbstractBatchJob创建Job实例
     */
    @SuppressWarnings("unchecked")
    private <I, O> Job createJob(AbstractBatchJob<I, O> batchJob) {
        // 创建Step
        Step step = new StepBuilder(batchJob.getStepName(), jobRepository)
                .<I, O>chunk(batchJob.getChunkSize(), transactionManager)
                .reader(batchJob.createItemReader())
                .processor(batchJob.createItemProcessor())
                .writer(batchJob.createItemWriter())
                .build();
        
        // 创建Job
        return new JobBuilder(batchJob.getJobName(), jobRepository)
                .start(step)
                .build();
    }
}