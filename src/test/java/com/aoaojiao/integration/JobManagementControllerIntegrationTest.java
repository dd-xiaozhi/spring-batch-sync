package com.aoaojiao.integration;

import com.aoaojiao.BatchApplication;
import com.aoaojiao.model.dto.ApiResponse;
import com.aoaojiao.model.dto.JobExecutionResponse;
import com.aoaojiao.model.dto.JobStatusResponse;
import com.aoaojiao.model.dto.RunningJobsResponse;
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

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * JobManagementController 集成测试
 * 测试任务管理相关的 HTTP 接口
 */
@SpringBootTest(classes = BatchApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("JobManagementController 集成测试")
class JobManagementControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /job/jobs - 获取所有已注册的任务")
    void shouldGetAllJobs() throws Exception {
        MvcResult result = mockMvc.perform(get("/job/jobs")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("获取任务列表成功"))
                .andExpect(jsonPath("$.data").exists())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        ApiResponse<Map<String, String>> response = objectMapper.readValue(content,
                new TypeReference<ApiResponse<Map<String, String>>>() {});

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        // 应该包含测试用的 testBatchJob
        assertTrue(response.getData().containsKey("testBatchJob"));
    }

    @Test
    @DisplayName("POST /job/start/{jobName} - 启动任务")
    void shouldStartJob() throws Exception {
        MvcResult result = mockMvc.perform(post("/job/start/testBatchJob")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("任务启动成功"))
                .andExpect(jsonPath("$.data.executionId").exists())
                .andExpect(jsonPath("$.data.status").exists())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        ApiResponse<JobExecutionResponse> response = objectMapper.readValue(content,
                new TypeReference<ApiResponse<JobExecutionResponse>>() {});

        assertTrue(response.isSuccess());
        assertNotNull(response.getData().getExecutionId());
        assertNotNull(response.getData().getStatus());
    }

    @Test
    @DisplayName("POST /job/start/{jobName} - 启动任务并传递自定义参数")
    void shouldStartJobWithParameters() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("customParam", "customValue");
        params.put("anotherParam", "anotherValue");

        MvcResult result = mockMvc.perform(post("/job/start/testBatchJob")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(params)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("任务启动成功"))
                .andReturn();

        String content = result.getResponse().getContentAsString();
        ApiResponse<JobExecutionResponse> response = objectMapper.readValue(content,
                new TypeReference<ApiResponse<JobExecutionResponse>>() {});

        assertTrue(response.isSuccess());
        assertNotNull(response.getData().getExecutionId());
    }

    @Test
    @DisplayName("POST /job/start/{jobName} - 启动不存在的任务应返回失败")
    void shouldReturnFailureForNonExistentJob() throws Exception {
        mockMvc.perform(post("/job/start/nonExistentJob")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("任务 nonExistentJob 不存在"));
    }

    @Test
    @DisplayName("GET /job/status/{jobName} - 获取任务状态")
    void shouldGetJobStatus() throws Exception {
        // 先启动一个任务
        mockMvc.perform(post("/job/start/testBatchJob")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // 等待任务完成
        Thread.sleep(500);

        // 获取任务状态 - 使用 jsonPath 验证，避免反序列化内部类问题
        mockMvc.perform(get("/job/status/testBatchJob")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.jobName").value("testBatchJob"))
                .andExpect(jsonPath("$.data.isRunning").exists())
                .andExpect(jsonPath("$.data.runningCount").exists())
                .andExpect(jsonPath("$.data.recentExecutions").isArray());
    }

    @Test
    @DisplayName("GET /job/status/{jobName} - 获取不存在任务的状态应返回失败")
    void shouldReturnFailureForNonExistentJobStatus() throws Exception {
        mockMvc.perform(get("/job/status/nonExistentJob")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("任务 nonExistentJob 不存在"));
    }

    @Test
    @DisplayName("GET /job/running - 获取正在运行的任务")
    void shouldGetRunningJobs() throws Exception {
        MvcResult result = mockMvc.perform(get("/job/running")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("获取正在运行的任务成功"))
                .andExpect(jsonPath("$.data.runningJobs").exists())
                .andExpect(jsonPath("$.data.totalRunningJobs").exists())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        ApiResponse<RunningJobsResponse> response = objectMapper.readValue(content,
                new TypeReference<ApiResponse<RunningJobsResponse>>() {});

        assertTrue(response.isSuccess());
        assertNotNull(response.getData().getRunningJobs());
        assertNotNull(response.getData().getTotalRunningJobs());
    }

    @Test
    @DisplayName("GET /job/history/{jobName} - 获取任务执行历史")
    void shouldGetJobHistory() throws Exception {
        // 先启动一个任务确保有历史记录
        mockMvc.perform(post("/job/start/testBatchJob")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // 等待任务完成
        Thread.sleep(500);

        // 获取执行历史 - 使用 jsonPath 验证，避免反序列化内部类问题
        mockMvc.perform(get("/job/history/testBatchJob")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.jobName").value("testBatchJob"))
                .andExpect(jsonPath("$.data.recentExecutions").isArray())
                .andExpect(jsonPath("$.data.recentExecutions[0].executionId").exists())
                .andExpect(jsonPath("$.data.recentExecutions[0].status").exists());
    }

    @Test
    @DisplayName("POST /job/stop/{jobName} - 停止没有运行实例的任务")
    void shouldReturnFailureWhenNoRunningInstances() throws Exception {
        // 等待确保没有运行中的任务
        Thread.sleep(1000);

        mockMvc.perform(post("/job/stop/testBatchJob")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("任务 testBatchJob 当前没有正在运行的实例"));
    }

    @Test
    @DisplayName("POST /job/stop/execution/{executionId} - 停止不存在的执行")
    void shouldReturnFailureForNonExistentExecution() throws Exception {
        mockMvc.perform(post("/job/stop/execution/999999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("执行ID 999999 不存在"));
    }

    @Test
    @DisplayName("POST /job/stop/all - 停止所有任务")
    void shouldStopAllJobs() throws Exception {
        mockMvc.perform(post("/job/stop/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("批量停止任务完成"))
                .andExpect(jsonPath("$.data.stoppedJobs").exists())
                .andExpect(jsonPath("$.data.errors").exists());
    }

    @Test
    @DisplayName("POST /job/restart/{jobName} - 重启任务")
    void shouldRestartJob() throws Exception {
        MvcResult result = mockMvc.perform(post("/job/restart/testBatchJob")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.newExecutionId").exists())
                .andExpect(jsonPath("$.data.status").exists())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("newExecutionId"));
    }

    @Test
    @DisplayName("完整工作流测试 - 启动、查询状态、获取历史")
    void shouldCompleteFullWorkflow() throws Exception {
        // 1. 获取所有任务
        mockMvc.perform(get("/job/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 2. 启动任务
        MvcResult startResult = mockMvc.perform(post("/job/start/testBatchJob")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();

        String startContent = startResult.getResponse().getContentAsString();
        ApiResponse<JobExecutionResponse> startResponse = objectMapper.readValue(startContent,
                new TypeReference<ApiResponse<JobExecutionResponse>>() {});
        Long executionId = startResponse.getData().getExecutionId();
        assertNotNull(executionId);

        // 3. 等待任务完成
        Thread.sleep(500);

        // 4. 查询任务状态
        mockMvc.perform(get("/job/status/testBatchJob"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.jobName").value("testBatchJob"));

        // 5. 获取执行历史
        mockMvc.perform(get("/job/history/testBatchJob"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.recentExecutions").exists());

        // 6. 获取正在运行的任务
        mockMvc.perform(get("/job/running"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
