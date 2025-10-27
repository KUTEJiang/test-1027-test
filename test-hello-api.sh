#!/bin/bash

# Hello World API 测试脚本
# 用于验证 /api/hello 接口功能

echo "======================================"
echo "Hello World API 测试脚本"
echo "======================================"
echo ""

# 检查服务是否运行
echo "1. 测试 /api/hello 接口..."
response=$(curl -s -w "\n%{http_code}" http://localhost:8080/api/hello)
http_code=$(echo "$response" | tail -n 1)
body=$(echo "$response" | head -n -1)

if [ "$http_code" = "200" ]; then
    echo "✓ 状态码: 200 OK"
else
    echo "✗ 状态码错误: $http_code (期望: 200)"
fi

echo ""
echo "2. 验证响应格式..."
echo "$body" | jq . 2>/dev/null
if [ $? -eq 0 ]; then
    echo "✓ JSON格式正确"
else
    echo "✗ JSON格式错误"
fi

echo ""
echo "3. 验证响应字段..."
code=$(echo "$body" | jq -r '.code' 2>/dev/null)
message=$(echo "$body" | jq -r '.message' 2>/dev/null)
timestamp=$(echo "$body" | jq -r '.timestamp' 2>/dev/null)

if [ "$code" = "200" ]; then
    echo "✓ code字段: $code"
else
    echo "✗ code字段错误: $code (期望: 200)"
fi

if [ "$message" = "Hello World" ]; then
    echo "✓ message字段: $message"
else
    echo "✗ message字段错误: $message (期望: Hello World)"
fi

if [ -n "$timestamp" ] && [ "$timestamp" != "null" ]; then
    echo "✓ timestamp字段: $timestamp"
else
    echo "✗ timestamp字段缺失或为null"
fi

echo ""
echo "4. 测试响应时间..."
start_time=$(date +%s%3N)
curl -s http://localhost:8080/api/hello > /dev/null
end_time=$(date +%s%3N)
response_time=$((end_time - start_time))
echo "响应时间: ${response_time}ms"

if [ $response_time -lt 100 ]; then
    echo "✓ 响应时间 < 100ms"
else
    echo "⚠ 响应时间较长但可接受: ${response_time}ms"
fi

echo ""
echo "======================================"
echo "测试完成"
echo "======================================"
