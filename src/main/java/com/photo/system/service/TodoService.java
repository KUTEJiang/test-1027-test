package com.photo.system.service;

import com.photo.system.dto.TodoListResponse;
import com.photo.system.dto.TodoRequest;
import com.photo.system.dto.TodoResponse;
import com.photo.system.entity.Todo;
import com.photo.system.exception.TodoNotFoundException;
import com.photo.system.storage.TodoStorage;
import com.photo.system.validator.TodoValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Todo 服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TodoService {
    
    private final TodoStorage todoStorage;
    private final TodoValidator todoValidator;
    
    @Value("${todo.default-page-size:10}")
    private int defaultPageSize;
    
    @Value("${todo.max-page-size:100}")
    private int maxPageSize;
    
    /**
     * 创建待办事项
     */
    public TodoResponse createTodo(TodoRequest request) {
        log.info("创建待办事项: {}", request.getTitle());
        
        // 验证请求
        todoValidator.validateCreateRequest(request);
        
        // 创建待办实体
        Todo todo = new Todo();
        todo.setTitle(request.getTitle().trim());
        todo.setDescription(request.getDescription());
        todo.setCompleted(false);
        todo.setCreatedTime(LocalDateTime.now());
        todo.setUpdatedTime(LocalDateTime.now());
        
        // 保存
        Todo savedTodo = todoStorage.save(todo);
        
        log.info("待办事项创建成功，ID: {}", savedTodo.getId());
        return convertToResponse(savedTodo);
    }
    
    /**
     * 获取待办事项详情
     */
    public TodoResponse getTodoById(Long id) {
        log.debug("查询待办事项详情，ID: {}", id);
        
        Todo todo = todoStorage.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        
        return convertToResponse(todo);
    }
    
    /**
     * 获取待办事项列表
     */
    public TodoListResponse getTodoList(Integer page, Integer size, Boolean completed, String sortBy) {
        // 设置默认值
        int pageNum = (page != null) ? page : 0;
        int pageSize = (size != null) ? size : defaultPageSize;
        
        // 验证分页参数
        todoValidator.validatePageParams(pageNum, pageSize, maxPageSize);
        
        log.debug("查询待办列表，page: {}, size: {}, completed: {}, sortBy: {}", 
                pageNum, pageSize, completed, sortBy);
        
        // 获取数据
        List<Todo> todos;
        if (completed != null) {
            todos = todoStorage.findByCompleted(completed);
        } else {
            todos = todoStorage.findAll();
        }
        
        // 排序
        todos = sortTodos(todos, sortBy);
        
        // 分页
        long totalElements = todos.size();
        int totalPages = (int) Math.ceil((double) totalElements / pageSize);
        int fromIndex = pageNum * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, todos.size());
        
        List<Todo> pagedTodos = (fromIndex < todos.size()) 
                ? todos.subList(fromIndex, toIndex) 
                : List.of();
        
        // 转换为响应
        List<TodoResponse> responses = pagedTodos.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        TodoListResponse listResponse = new TodoListResponse();
        listResponse.setContent(responses);
        listResponse.setTotalElements(totalElements);
        listResponse.setTotalPages(totalPages);
        listResponse.setCurrentPage(pageNum);
        listResponse.setPageSize(pageSize);
        
        return listResponse;
    }
    
    /**
     * 更新待办事项
     */
    public TodoResponse updateTodo(Long id, TodoRequest request) {
        log.info("更新待办事项，ID: {}", id);
        
        // 验证请求
        todoValidator.validateUpdateRequest(request);
        
        // 查找待办
        Todo todo = todoStorage.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        
        // 更新字段
        if (request.getTitle() != null && !request.getTitle().trim().isEmpty()) {
            todo.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            todo.setDescription(request.getDescription());
        }
        if (request.getCompleted() != null) {
            todo.setCompleted(request.getCompleted());
        }
        todo.setUpdatedTime(LocalDateTime.now());
        
        // 保存
        Todo updatedTodo = todoStorage.save(todo);
        
        log.info("待办事项更新成功，ID: {}", id);
        return convertToResponse(updatedTodo);
    }
    
    /**
     * 删除待办事项
     */
    public void deleteTodo(Long id) {
        log.info("删除待办事项，ID: {}", id);
        
        // 检查是否存在
        if (!todoStorage.existsById(id)) {
            throw new TodoNotFoundException(id);
        }
        
        todoStorage.deleteById(id);
        log.info("待办事项删除成功，ID: {}", id);
    }
    
    /**
     * 切换待办完成状态
     */
    public TodoResponse toggleTodoStatus(Long id) {
        log.info("切换待办状态，ID: {}", id);
        
        // 查找待办
        Todo todo = todoStorage.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        
        // 切换状态
        todo.setCompleted(!todo.getCompleted());
        todo.setUpdatedTime(LocalDateTime.now());
        
        // 保存
        Todo updatedTodo = todoStorage.save(todo);
        
        log.info("待办状态切换成功，ID: {}, 新状态: {}", id, updatedTodo.getCompleted());
        return convertToResponse(updatedTodo);
    }
    
    /**
     * 排序待办列表
     */
    private List<Todo> sortTodos(List<Todo> todos, String sortBy) {
        if (sortBy == null || sortBy.isEmpty()) {
            sortBy = "createdTime";
        }
        
        Comparator<Todo> comparator;
        switch (sortBy) {
            case "updatedTime":
                comparator = Comparator.comparing(Todo::getUpdatedTime).reversed();
                break;
            case "title":
                comparator = Comparator.comparing(Todo::getTitle);
                break;
            case "completed":
                comparator = Comparator.comparing(Todo::getCompleted);
                break;
            default:
                comparator = Comparator.comparing(Todo::getCreatedTime).reversed();
        }
        
        return todos.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }
    
    /**
     * 转换为响应对象
     */
    private TodoResponse convertToResponse(Todo todo) {
        TodoResponse response = new TodoResponse();
        response.setId(todo.getId());
        response.setTitle(todo.getTitle());
        response.setDescription(todo.getDescription());
        response.setCompleted(todo.getCompleted());
        response.setCreatedTime(todo.getCreatedTime().toString());
        response.setUpdatedTime(todo.getUpdatedTime().toString());
        return response;
    }
}
