package com.photo.system.storage;

import com.photo.system.entity.Todo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Todo 内存存储
 */
@Slf4j
@Component
public class TodoStorage {
    
    /**
     * 存储待办事项的 Map
     */
    private final ConcurrentHashMap<Long, Todo> todoMap = new ConcurrentHashMap<>();
    
    /**
     * ID 生成器
     */
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    /**
     * 保存待办事项
     */
    public Todo save(Todo todo) {
        if (todo.getId() == null) {
            todo.setId(idGenerator.getAndIncrement());
        }
        todoMap.put(todo.getId(), todo);
        log.debug("保存待办事项: {}", todo.getId());
        return todo;
    }
    
    /**
     * 根据 ID 查找待办事项
     */
    public Optional<Todo> findById(Long id) {
        return Optional.ofNullable(todoMap.get(id));
    }
    
    /**
     * 查找所有待办事项
     */
    public List<Todo> findAll() {
        return new ArrayList<>(todoMap.values());
    }
    
    /**
     * 根据完成状态查找待办事项
     */
    public List<Todo> findByCompleted(Boolean completed) {
        return todoMap.values().stream()
                .filter(todo -> todo.getCompleted().equals(completed))
                .collect(Collectors.toList());
    }
    
    /**
     * 删除待办事项
     */
    public void deleteById(Long id) {
        todoMap.remove(id);
        log.debug("删除待办事项: {}", id);
    }
    
    /**
     * 检查待办事项是否存在
     */
    public boolean existsById(Long id) {
        return todoMap.containsKey(id);
    }
    
    /**
     * 统计待办事项总数
     */
    public long count() {
        return todoMap.size();
    }
    
    /**
     * 统计指定完成状态的待办事项数量
     */
    public long countByCompleted(Boolean completed) {
        return todoMap.values().stream()
                .filter(todo -> todo.getCompleted().equals(completed))
                .count();
    }
    
    /**
     * 清空所有待办事项（用于测试）
     */
    public void clear() {
        todoMap.clear();
        log.debug("清空所有待办事项");
    }
}
