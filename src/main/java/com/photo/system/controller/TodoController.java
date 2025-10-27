package com.photo.system.controller;

import com.photo.system.dto.ApiResponse;
import com.photo.system.dto.TodoListResponse;
import com.photo.system.dto.TodoRequest;
import com.photo.system.dto.TodoResponse;
import com.photo.system.service.TodoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Todo 控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
public class TodoController {
    
    private final TodoService todoService;
    
    /**
     * 创建待办事项
     */
    @PostMapping
    public ResponseEntity<ApiResponse<TodoResponse>> createTodo(@RequestBody TodoRequest request) {
        log.info("收到创建待办请求: {}", request.getTitle());
        
        TodoResponse response = todoService.createTodo(request);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("待办事项创建成功", response));
    }
    
    /**
     * 获取待办事项列表
     */
    @GetMapping
    public ResponseEntity<ApiResponse<TodoListResponse>> getTodoList(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) String sortBy) {
        
        log.info("收到查询待办列表请求，page: {}, size: {}, completed: {}, sortBy: {}", 
                page, size, completed, sortBy);
        
        TodoListResponse response = todoService.getTodoList(page, size, completed, sortBy);
        
        return ResponseEntity.ok(ApiResponse.success("查询成功", response));
    }
    
    /**
     * 获取待办事项详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TodoResponse>> getTodoById(@PathVariable Long id) {
        log.info("收到查询待办详情请求，ID: {}", id);
        
        TodoResponse response = todoService.getTodoById(id);
        
        return ResponseEntity.ok(ApiResponse.success("查询成功", response));
    }
    
    /**
     * 更新待办事项
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TodoResponse>> updateTodo(
            @PathVariable Long id,
            @RequestBody TodoRequest request) {
        
        log.info("收到更新待办请求，ID: {}", id);
        
        TodoResponse response = todoService.updateTodo(id, request);
        
        return ResponseEntity.ok(ApiResponse.success("待办事项更新成功", response));
    }
    
    /**
     * 删除待办事项
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTodo(@PathVariable Long id) {
        log.info("收到删除待办请求，ID: {}", id);
        
        todoService.deleteTodo(id);
        
        return ResponseEntity.ok(ApiResponse.success("待办事项删除成功"));
    }
    
    /**
     * 切换待办完成状态
     */
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<TodoResponse>> toggleTodoStatus(@PathVariable Long id) {
        log.info("收到切换待办状态请求，ID: {}", id);
        
        TodoResponse response = todoService.toggleTodoStatus(id);
        
        return ResponseEntity.ok(ApiResponse.success("待办状态切换成功", response));
    }
}
