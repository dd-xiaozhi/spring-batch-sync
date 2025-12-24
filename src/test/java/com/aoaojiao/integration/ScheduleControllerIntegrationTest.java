package com.aoaojiao.integration;

import com.aoaojiao.BatchApplication;
import com.aoaojiao.model.dto.ApiResponse;
import com.aoaojiao.model.dto.ScheduleStatsResponse;
import com.aoaojiao.model.entity.ScheduleJobInfo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ScheduleController 集成测试
 * 测试定时任务管理相关的 HTTP 接口
 */
@SpringBootTest(classes = BatchApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("ScheduleController 集成测试")
class ScheduleControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /schedule/jobs - 获取所有定时任务配置")
    void shouldGetAllScheduledJobs() throws Exception {
        MvcResult result = mockMvc.perform(get("/schedule/jobs")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("获取定时任务配置成功"))
                .andExpect(jsonPath("$.data").exists())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        ApiResponse<Map<String, ScheduleJobInfo>> response = objectMapper.readValue(content,
                new TypeReference<ApiResponse<Map<String, ScheduleJobInfo>>>() {});

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        // 应该包含测试用的 testBatchJob
        assertTrue(response.getData().containsKey("testBatchJob"));
        
        ScheduleJobInfo jobInfo = response.getData().get("testBatchJob");
        assertEquals("testBatchJob", jobInfo.getJobName());
        assertTrue(jobInfo.getScheduleEnabled());
        assertEquals("0 0 0 * * ?", jobInfo.getCronExpression());
        assertEquals("Asia/Shanghai", jobInfo.getTimeZone());
    }

    @Test
    @DisplayName("GET /schedule/enabled - 获取启用的定时任务")
    void shouldGetEnabledScheduledJobs() throws Exception {
        MvcResult result = mockMvc.perform(get("/schedule/enabled")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("获取启用的定时任务成功"))
                .andReturn();

        String content = result.getResponse().getContentAsString();
        ApiResponse<Map<String, ScheduleJobInfo>> response = objectMapper.readValue(content,
                new TypeReference<ApiResponse<Map<String, ScheduleJobInfo>>>() {});

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        
        // 所有返回的任务都应该是启用状态
        for (ScheduleJobInfo jobInfo : response.getData().values()) {
            assertTrue(jobInfo.getScheduleEnabled());
            assertNotNull(jobInfo.getCronExpression());
            assertNotNull(jobInfo.getTimeZone());
        }
    }

    @Test
    @DisplayName("GET /schedule/job/{jobName} - 获取指定任务的定时配置")
    void shouldGetJobScheduleInfo() throws Exception {
        mockMvc.perform(get("/schedule/job/testBatchJob")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("获取任务定时配置成功"))
                .andExpect(jsonPath("$.data.jobName").value("testBatchJob"))
                .andExpect(jsonPath("$.data.scheduleEnabled").value(true))
                .andExpect(jsonPath("$.data.cronExpression").value("0 0 0 * * ?"))
                .andExpect(jsonPath("$.data.timeZone").value("Asia/Shanghai"))
                .andExpect(jsonPath("$.data.description").value("测试用批处理任务"));
    }

    @Test
    @DisplayName("GET /schedule/job/{jobName} - 获取不存在的任务应返回失败")
    void shouldReturnFailureForNonExistentJob() throws Exception {
        mockMvc.perform(get("/schedule/job/nonExistentJob")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("任务不存在: nonExistentJob"));
    }

    @Test
    @DisplayName("GET /schedule/stats - 获取定时任务统计信息")
    void shouldGetScheduleStats() throws Exception {
        MvcResult result = mockMvc.perform(get("/schedule/stats")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("获取定时任务统计成功"))
                .andExpect(jsonPath("$.data.totalJobs").exists())
                .andExpect(jsonPath("$.data.scheduledJobs").exists())
                .andExpect(jsonPath("$.data.unscheduledJobs").exists())
                .andExpect(jsonPath("$.data.currentTime").exists())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        ApiResponse<ScheduleStatsResponse> response = objectMapper.readValue(content,
                new TypeReference<ApiResponse<ScheduleStatsResponse>>() {});

        assertTrue(response.isSuccess());
        ScheduleStatsResponse stats = response.getData();
        
        // 验证统计数据的一致性
        assertTrue(stats.getTotalJobs() >= 1); // 至少有 testBatchJob
        assertTrue(stats.getScheduledJobs() >= 1); // testBatchJob 是启用的
        assertEquals(stats.getTotalJobs() - stats.getScheduledJobs(), stats.getUnscheduledJobs());
        assertNotNull(stats.getCurrentTime());
    }

    @Test
    @DisplayName("POST /schedule/refresh - 刷新定时任务信息")
    void shouldRefreshScheduleInfo() throws Exception {
        mockMvc.perform(post("/schedule/refresh")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("定时任务信息已刷新，请查看控制台输出"));
    }

    @Test
    @DisplayName("GET /schedule/job/{jobName} - 空任务名称应返回失败")
    void shouldReturnFailureForEmptyJobName() throws Exception {
        mockMvc.perform(get("/schedule/job/ ")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("任务名称不能为空"));
    }
}
