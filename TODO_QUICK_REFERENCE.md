# Todo List API 快速参考

## API 端点一览

### 创建待办
```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{"title":"标题","description":"描述"}'
```

### 获取列表
```bash
# 全部待办
curl http://localhost:8080/api/todos

# 分页查询
curl http://localhost:8080/api/todos?page=0&size=10

# 筛选未完成
curl http://localhost:8080/api/todos?completed=false

# 按更新时间排序
curl http://localhost:8080/api/todos?sortBy=updatedTime
```

### 获取详情
```bash
curl http://localhost:8080/api/todos/1
```

### 更新待办
```bash
curl -X PUT http://localhost:8080/api/todos/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"新标题","description":"新描述"}'
```

### 切换完成状态
```bash
curl -X PATCH http://localhost:8080/api/todos/1/toggle
```

### 删除待办
```bash
curl -X DELETE http://localhost:8080/api/todos/1
```

## 响应格式

### 成功响应
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "id": 1,
    "title": "待办标题",
    "description": "待办描述",
    "completed": false,
    "createdTime": "2024-10-27T10:30:00",
    "updatedTime": "2024-10-27T10:30:00"
  }
}
```

### 错误响应
```json
{
  "success": false,
  "message": "错误信息",
  "errorCode": "TODO_NOT_FOUND",
  "timestamp": "2024-10-27T10:30:00",
  "path": "/api/todos/999"
}
```

## 验证规则

| 字段 | 规则 |
|------|------|
| title | 必填，1-100字符 |
| description | 可选，最大500字符 |
| page | ≥ 0 |
| size | 1-100 |

## 错误代码

| 代码 | 状态码 | 说明 |
|------|--------|------|
| TODO_NOT_FOUND | 404 | 待办不存在 |
| INVALID_TODO | 400 | 数据验证失败 |
| INVALID_ARGUMENT | 400 | 参数错误 |

## 运行测试

```bash
# 运行API测试脚本
chmod +x test-todo-api.sh
./test-todo-api.sh

# 运行单元测试
mvn test
```
