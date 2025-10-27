#!/bin/bash

# Todo API 测试脚本

BASE_URL="http://localhost:8080/api/todos"

echo "====== Todo API 测试 ======"
echo ""

# 测试1: 创建待办
echo "1. 测试创建待办"
TODO_1=$(curl -s -X POST "${BASE_URL}" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "完成项目文档",
    "description": "编写Todo模块的设计文档和API文档"
  }')
echo "响应: ${TODO_1}"
TODO_1_ID=$(echo ${TODO_1} | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
echo "创建的待办ID: ${TODO_1_ID}"
echo ""

# 测试2: 创建第二个待办
echo "2. 创建第二个待办"
TODO_2=$(curl -s -X POST "${BASE_URL}" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "测试API接口",
    "description": "测试所有Todo相关的API接口"
  }')
echo "响应: ${TODO_2}"
TODO_2_ID=$(echo ${TODO_2} | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
echo ""

# 测试3: 获取待办列表
echo "3. 获取待办列表"
curl -s -X GET "${BASE_URL}?page=0&size=10" | jq '.'
echo ""

# 测试4: 获取待办详情
echo "4. 获取待办详情 (ID: ${TODO_1_ID})"
curl -s -X GET "${BASE_URL}/${TODO_1_ID}" | jq '.'
echo ""

# 测试5: 更新待办
echo "5. 更新待办 (ID: ${TODO_1_ID})"
curl -s -X PUT "${BASE_URL}/${TODO_1_ID}" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "完成项目文档（已更新）",
    "description": "编写Todo模块的设计文档、API文档和用户手册"
  }' | jq '.'
echo ""

# 测试6: 切换完成状态
echo "6. 切换待办状态 (ID: ${TODO_1_ID})"
curl -s -X PATCH "${BASE_URL}/${TODO_1_ID}/toggle" | jq '.'
echo ""

# 测试7: 按完成状态筛选
echo "7. 查询已完成的待办"
curl -s -X GET "${BASE_URL}?completed=true" | jq '.'
echo ""

echo "8. 查询未完成的待办"
curl -s -X GET "${BASE_URL}?completed=false" | jq '.'
echo ""

# 测试8: 删除待办
echo "9. 删除待办 (ID: ${TODO_2_ID})"
curl -s -X DELETE "${BASE_URL}/${TODO_2_ID}" | jq '.'
echo ""

# 测试9: 验证删除
echo "10. 验证待办已删除 (应返回404)"
curl -s -X GET "${BASE_URL}/${TODO_2_ID}" | jq '.'
echo ""

# 测试10: 测试错误情况 - 空标题
echo "11. 测试空标题 (应返回400错误)"
curl -s -X POST "${BASE_URL}" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "",
    "description": "测试验证"
  }' | jq '.'
echo ""

# 测试11: 测试错误情况 - 标题过长
echo "12. 测试标题过长 (应返回400错误)"
LONG_TITLE=$(python3 -c "print('a' * 101)")
curl -s -X POST "${BASE_URL}" \
  -H "Content-Type: application/json" \
  -d "{
    \"title\": \"${LONG_TITLE}\",
    \"description\": \"测试验证\"
  }" | jq '.'
echo ""

# 测试12: 测试不存在的ID
echo "13. 测试不存在的待办ID (应返回404错误)"
curl -s -X GET "${BASE_URL}/999999" | jq '.'
echo ""

echo "====== 测试完成 ======"
