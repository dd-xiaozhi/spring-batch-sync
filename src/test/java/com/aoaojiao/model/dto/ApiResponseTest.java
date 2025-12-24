package com.aoaojiao.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ApiResponse 单元测试
 */
@DisplayName("ApiResponse 测试")
class ApiResponseTest {

    @Nested
    @DisplayName("构造函数测试")
    class ConstructorTest {

        @Test
        @DisplayName("无参构造函数应创建空对象")
        void shouldCreateEmptyObject() {
            ApiResponse<String> response = new ApiResponse<>();
            assertFalse(response.isSuccess());
            assertNull(response.getMessage());
            assertNull(response.getData());
        }

        @Test
        @DisplayName("两参数构造函数应正确设置值")
        void shouldSetSuccessAndMessage() {
            ApiResponse<String> response = new ApiResponse<>(true, "成功");
            assertTrue(response.isSuccess());
            assertEquals("成功", response.getMessage());
            assertNull(response.getData());
        }

        @Test
        @DisplayName("三参数构造函数应正确设置所有值")
        void shouldSetAllValues() {
            ApiResponse<String> response = new ApiResponse<>(true, "成功", "数据");
            assertTrue(response.isSuccess());
            assertEquals("成功", response.getMessage());
            assertEquals("数据", response.getData());
        }
    }

    @Nested
    @DisplayName("静态工厂方法测试")
    class StaticFactoryMethodTest {

        @Test
        @DisplayName("success(message)应创建成功响应")
        void successWithMessageShouldCreateSuccessResponse() {
            ApiResponse<String> response = ApiResponse.success("操作成功");
            assertTrue(response.isSuccess());
            assertEquals("操作成功", response.getMessage());
            assertNull(response.getData());
        }

        @Test
        @DisplayName("success(message, data)应创建带数据的成功响应")
        void successWithMessageAndDataShouldCreateSuccessResponse() {
            ApiResponse<String> response = ApiResponse.success("操作成功", "测试数据");
            assertTrue(response.isSuccess());
            assertEquals("操作成功", response.getMessage());
            assertEquals("测试数据", response.getData());
        }

        @Test
        @DisplayName("success(data)应创建默认消息的成功响应")
        void successWithDataShouldCreateSuccessResponse() {
            // 使用非String类型来测试 success(T data) 方法
            ApiResponse<Integer> response = ApiResponse.success(123);
            assertTrue(response.isSuccess());
            assertEquals("操作成功", response.getMessage());
            assertEquals(123, response.getData());
        }

        @Test
        @DisplayName("failure(message)应创建失败响应")
        void failureWithMessageShouldCreateFailureResponse() {
            ApiResponse<String> response = ApiResponse.failure("操作失败");
            assertFalse(response.isSuccess());
            assertEquals("操作失败", response.getMessage());
            assertNull(response.getData());
        }

        @Test
        @DisplayName("failure(message, errorCode)应创建带错误码的失败响应")
        void failureWithErrorCodeShouldCreateFailureResponse() {
            ApiResponse<String> response = ApiResponse.failure("操作失败", "ERR001");
            assertFalse(response.isSuccess());
            assertEquals("操作失败", response.getMessage());
            assertEquals("ERR001", response.getErrorCode());
        }

        @Test
        @DisplayName("rejected(message)应创建任务被拒绝响应")
        void rejectedShouldCreateRejectedResponse() {
            ApiResponse<String> response = ApiResponse.rejected("任务正在执行中");
            assertFalse(response.isSuccess());
            assertEquals("任务正在执行中", response.getMessage());
            assertEquals("JOB_REJECTED", response.getErrorCode());
        }
    }

    @Nested
    @DisplayName("Getter/Setter测试")
    class GetterSetterTest {

        @Test
        @DisplayName("setSuccess应正确设置值")
        void setSuccessShouldWork() {
            ApiResponse<String> response = new ApiResponse<>();
            response.setSuccess(true);
            assertTrue(response.isSuccess());
        }

        @Test
        @DisplayName("setMessage应正确设置值")
        void setMessageShouldWork() {
            ApiResponse<String> response = new ApiResponse<>();
            response.setMessage("测试消息");
            assertEquals("测试消息", response.getMessage());
        }

        @Test
        @DisplayName("setData应正确设置值")
        void setDataShouldWork() {
            ApiResponse<String> response = new ApiResponse<>();
            response.setData("测试数据");
            assertEquals("测试数据", response.getData());
        }

        @Test
        @DisplayName("setErrorCode应正确设置值")
        void setErrorCodeShouldWork() {
            ApiResponse<String> response = new ApiResponse<>();
            response.setErrorCode("ERR001");
            assertEquals("ERR001", response.getErrorCode());
        }
    }

    @Nested
    @DisplayName("泛型测试")
    class GenericTest {

        @Test
        @DisplayName("应支持不同类型的数据")
        void shouldSupportDifferentTypes() {
            ApiResponse<Integer> intResponse = ApiResponse.success("成功", 123);
            assertEquals(123, intResponse.getData());

            ApiResponse<Double> doubleResponse = ApiResponse.success("成功", 3.14);
            assertEquals(3.14, doubleResponse.getData());
        }
    }
}
