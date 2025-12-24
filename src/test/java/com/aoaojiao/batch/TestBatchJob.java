package com.aoaojiao.batch;

import com.aoaojiao.batch.template.AbstractBatchJob;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 测试用的批处理任务
 */
@Component
public class TestBatchJob implements AbstractBatchJob<String, String> {

    private static final List<String> TEST_DATA = Arrays.asList("item1", "item2", "item3");

    @Override
    public String getJobName() {
        return "testBatchJob";
    }

    @Override
    public String getJobDescription() {
        return "测试用批处理任务";
    }

    @Override
    public ItemReader<String> createItemReader() {
        return new ListItemReader<>(TEST_DATA);
    }

    @Override
    public ItemProcessor<String, String> createItemProcessor() {
        return item -> "processed_" + item;
    }

    @Override
    public ItemWriter<String> createItemWriter() {
        return items -> {
            for (String item : items) {
                System.out.println("Writing: " + item);
            }
        };
    }

    @Override
    public int getChunkSize() {
        return 2;
    }

    @Override
    public boolean isScheduleEnabled() {
        return true;
    }

    @Override
    public String getScheduleCron() {
        return "0 0 0 * * ?"; // 每天凌晨执行
    }

    @Override
    public String getScheduleZone() {
        return "Asia/Shanghai";
    }
}
