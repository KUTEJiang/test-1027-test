package com.photo.system.service;

import com.photo.system.dto.TodoListResponse;
import com.photo.system.dto.TodoRequest;
import com.photo.system.dto.TodoResponse;
import com.photo.system.entity.Todo;
import com.photo.system.exception.InvalidTodoException;
import com.photo.system.exception.TodoNotFoundException;
import com.photo.system.storage.TodoStorage;
import com.photo.system.validator.TodoValidator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TodoService 测试类
 */
@SpringBootTest
class TodoServiceTest {
    
    @Autowired
    private TodoService todoService;
    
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
    void testCreateTodo_Success() {
        // 准备数据
        TodoRequest request = new TodoRequest();
        request.setTitle("测试待办");
        request.setDescription("这是一个测试待办");
        
        // 执行
        TodoResponse response = todoService.createTodo(request);
        
        // 验证
        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("测试待办", response.getTitle());
        assertEquals("这是一个测试待办", response.getDescription());
        assertFalse(response.getCompleted());
        assertNotNull(response.getCreatedTime());
        assertNotNull(response.getUpdatedTime());
    }
    
    @Test
    void testCreateTodo_EmptyTitle_ThrowsException() {
        // 准备数据
        TodoRequest request = new TodoRequest();
        request.setTitle("");
        
        // 执行并验证
        assertThrows(InvalidTodoException.class, () -> {
            todoService.createTodo(request);
        });
    }
    
    @Test
    void testCreateTodo_TitleTooLong_ThrowsException() {
        // 准备数据
        TodoRequest request = new TodoRequest();
        request.setTitle("a".repeat(101));
        
        // 执行并验证
        assertThrows(InvalidTodoException.class, () -> {
            todoService.createTodo(request);
        });
    }
    
    @Test
    void testGetTodoById_Success() {
        // 准备数据
        TodoRequest createRequest = new TodoRequest();
        createRequest.setTitle("测试待办");
        TodoResponse created = todoService.createTodo(createRequest);
        
        // 执行
        TodoResponse response = todoService.getTodoById(created.getId());
        
        // 验证
        assertNotNull(response);
        assertEquals(created.getId(), response.getId());
        assertEquals("测试待办", response.getTitle());
    }
    
    @Test
    void testGetTodoById_NotFound_ThrowsException() {
        // 执行并验证
        assertThrows(TodoNotFoundException.class, () -> {
            todoService.getTodoById(999L);
        });
    }
    
    @Test
    void testGetTodoList_Success() {
        // 准备数据 - 创建3个待办
        for (int i = 1; i <= 3; i++) {
            TodoRequest request = new TodoRequest();
            request.setTitle("待办 " + i);
            todoService.createTodo(request);
        }
        
        // 执行
        TodoListResponse response = todoService.getTodoList(0, 10, null, null);
        
        // 验证
        assertNotNull(response);
        assertEquals(3, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
        assertEquals(0, response.getCurrentPage());
        assertEquals(10, response.getPageSize());
        assertEquals(3, response.getContent().size());
    }
    
    @Test
    void testGetTodoList_WithPagination() {
        // 准备数据 - 创建5个待办
        for (int i = 1; i <= 5; i++) {
            TodoRequest request = new TodoRequest();
            request.setTitle("待办 " + i);
            todoService.createTodo(request);
        }
        
        // 执行 - 第1页，每页2条
        TodoListResponse page1 = todoService.getTodoList(0, 2, null, null);
        
        // 验证第1页
        assertEquals(5, page1.getTotalElements());
        assertEquals(3, page1.getTotalPages());
        assertEquals(2, page1.getContent().size());
        
        // 执行 - 第2页
        TodoListResponse page2 = todoService.getTodoList(1, 2, null, null);
        
        // 验证第2页
        assertEquals(2, page2.getContent().size());
    }
    
    @Test
    void testGetTodoList_FilterByCompleted() {
        // 准备数据
        TodoRequest request1 = new TodoRequest();
        request1.setTitle("未完成待办");
        TodoResponse todo1 = todoService.createTodo(request1);
        
        TodoRequest request2 = new TodoRequest();
        request2.setTitle("已完成待办");
        TodoResponse todo2 = todoService.createTodo(request2);
        
        // 切换第二个待办为已完成
        todoService.toggleTodoStatus(todo2.getId());
        
        // 执行 - 查询未完成
        TodoListResponse uncompleted = todoService.getTodoList(0, 10, false, null);
        assertEquals(1, uncompleted.getTotalElements());
        assertEquals("未完成待办", uncompleted.getContent().get(0).getTitle());
        
        // 执行 - 查询已完成
        TodoListResponse completed = todoService.getTodoList(0, 10, true, null);
        assertEquals(1, completed.getTotalElements());
        assertEquals("已完成待办", completed.getContent().get(0).getTitle());
    }
    
    @Test
    void testUpdateTodo_Success() {
        // 准备数据
        TodoRequest createRequest = new TodoRequest();
        createRequest.setTitle("原标题");
        createRequest.setDescription("原描述");
        TodoResponse created = todoService.createTodo(createRequest);
        
        // 执行更新
        TodoRequest updateRequest = new TodoRequest();
        updateRequest.setTitle("新标题");
        updateRequest.setDescription("新描述");
        TodoResponse updated = todoService.updateTodo(created.getId(), updateRequest);
        
        // 验证
        assertEquals(created.getId(), updated.getId());
        assertEquals("新标题", updated.getTitle());
        assertEquals("新描述", updated.getDescription());
    }
    
    @Test
    void testUpdateTodo_NotFound_ThrowsException() {
        TodoRequest request = new TodoRequest();
        request.setTitle("新标题");
        
        assertThrows(TodoNotFoundException.class, () -> {
            todoService.updateTodo(999L, request);
        });
    }
    
    @Test
    void testDeleteTodo_Success() {
        // 准备数据
        TodoRequest request = new TodoRequest();
        request.setTitle("待删除");
        TodoResponse created = todoService.createTodo(request);
        
        // 执行删除
        todoService.deleteTodo(created.getId());
        
        // 验证 - 应该找不到了
        assertThrows(TodoNotFoundException.class, () -> {
            todoService.getTodoById(created.getId());
        });
    }
    
    @Test
    void testDeleteTodo_NotFound_ThrowsException() {
        assertThrows(TodoNotFoundException.class, () -> {
            todoService.deleteTodo(999L);
        });
    }
    
    @Test
    void testToggleTodoStatus_Success() {
        // 准备数据
        TodoRequest request = new TodoRequest();
        request.setTitle("测试切换");
        TodoResponse created = todoService.createTodo(request);
        
        // 验证初始状态
        assertFalse(created.getCompleted());
        
        // 第一次切换 - 变为已完成
        TodoResponse toggled1 = todoService.toggleTodoStatus(created.getId());
        assertTrue(toggled1.getCompleted());
        
        // 第二次切换 - 变回未完成
        TodoResponse toggled2 = todoService.toggleTodoStatus(created.getId());
        assertFalse(toggled2.getCompleted());
    }
    
    @Test
    void testToggleTodoStatus_NotFound_ThrowsException() {
        assertThrows(TodoNotFoundException.class, () -> {
            todoService.toggleTodoStatus(999L);
        });
    }
}
