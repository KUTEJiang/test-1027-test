package com.photo.system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.photo.system.dto.TodoRequest;
import com.photo.system.storage.TodoStorage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * TodoController 测试类
 */
@SpringBootTest
@AutoConfigureMockMvc
class TodoControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private TodoStorage todoStorage;
    
    @BeforeEach
    void setUp() {
        todoStorage.clear();
    }
    
    @AfterEach
    void tearDown() {
        todoStorage.clear();
    }
    
    @Test
    void testCreateTodo_Success() throws Exception {
        TodoRequest request = new TodoRequest();
        request.setTitle("测试待办");
        request.setDescription("这是描述");
        
        mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("待办事项创建成功"))
                .andExpect(jsonPath("$.data.title").value("测试待办"))
                .andExpect(jsonPath("$.data.description").value("这是描述"))
                .andExpect(jsonPath("$.data.completed").value(false))
                .andExpect(jsonPath("$.data.id").exists());
    }
    
    @Test
    void testCreateTodo_EmptyTitle_BadRequest() throws Exception {
        TodoRequest request = new TodoRequest();
        request.setTitle("");
        
        mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }
    
    @Test
    void testGetTodoById_Success() throws Exception {
        // 先创建一个待办
        TodoRequest createRequest = new TodoRequest();
        createRequest.setTitle("测试待办");
        
        MvcResult createResult = mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        
        String responseContent = createResult.getResponse().getContentAsString();
        Long todoId = objectMapper.readTree(responseContent).get("data").get("id").asLong();
        
        // 查询
        mockMvc.perform(get("/api/todos/" + todoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(todoId))
                .andExpect(jsonPath("$.data.title").value("测试待办"));
    }
    
    @Test
    void testGetTodoById_NotFound() throws Exception {
        mockMvc.perform(get("/api/todos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("TODO_NOT_FOUND"));
    }
    
    @Test
    void testGetTodoList_Success() throws Exception {
        // 创建几个待办
        for (int i = 1; i <= 3; i++) {
            TodoRequest request = new TodoRequest();
            request.setTitle("待办 " + i);
            mockMvc.perform(post("/api/todos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }
        
        // 查询列表
        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalElements").value(3))
                .andExpect(jsonPath("$.data.content", hasSize(3)));
    }
    
    @Test
    void testGetTodoList_WithPagination() throws Exception {
        // 创建5个待办
        for (int i = 1; i <= 5; i++) {
            TodoRequest request = new TodoRequest();
            request.setTitle("待办 " + i);
            mockMvc.perform(post("/api/todos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }
        
        // 查询第1页，每页2条
        mockMvc.perform(get("/api/todos")
                .param("page", "0")
                .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(5))
                .andExpect(jsonPath("$.data.totalPages").value(3))
                .andExpect(jsonPath("$.data.currentPage").value(0))
                .andExpect(jsonPath("$.data.pageSize").value(2))
                .andExpect(jsonPath("$.data.content", hasSize(2)));
    }
    
    @Test
    void testUpdateTodo_Success() throws Exception {
        // 创建待办
        TodoRequest createRequest = new TodoRequest();
        createRequest.setTitle("原标题");
        
        MvcResult createResult = mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        
        String responseContent = createResult.getResponse().getContentAsString();
        Long todoId = objectMapper.readTree(responseContent).get("data").get("id").asLong();
        
        // 更新
        TodoRequest updateRequest = new TodoRequest();
        updateRequest.setTitle("新标题");
        updateRequest.setDescription("新描述");
        
        mockMvc.perform(put("/api/todos/" + todoId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("新标题"))
                .andExpect(jsonPath("$.data.description").value("新描述"));
    }
    
    @Test
    void testUpdateTodo_NotFound() throws Exception {
        TodoRequest request = new TodoRequest();
        request.setTitle("新标题");
        
        mockMvc.perform(put("/api/todos/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
    
    @Test
    void testDeleteTodo_Success() throws Exception {
        // 创建待办
        TodoRequest createRequest = new TodoRequest();
        createRequest.setTitle("待删除");
        
        MvcResult createResult = mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        
        String responseContent = createResult.getResponse().getContentAsString();
        Long todoId = objectMapper.readTree(responseContent).get("data").get("id").asLong();
        
        // 删除
        mockMvc.perform(delete("/api/todos/" + todoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        
        // 验证已删除
        mockMvc.perform(get("/api/todos/" + todoId))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void testDeleteTodo_NotFound() throws Exception {
        mockMvc.perform(delete("/api/todos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
    
    @Test
    void testToggleTodoStatus_Success() throws Exception {
        // 创建待办
        TodoRequest createRequest = new TodoRequest();
        createRequest.setTitle("测试切换");
        
        MvcResult createResult = mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        
        String responseContent = createResult.getResponse().getContentAsString();
        Long todoId = objectMapper.readTree(responseContent).get("data").get("id").asLong();
        
        // 第一次切换
        mockMvc.perform(patch("/api/todos/" + todoId + "/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.completed").value(true));
        
        // 第二次切换
        mockMvc.perform(patch("/api/todos/" + todoId + "/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.completed").value(false));
    }
    
    @Test
    void testToggleTodoStatus_NotFound() throws Exception {
        mockMvc.perform(patch("/api/todos/999/toggle"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
}
