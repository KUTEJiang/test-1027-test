#!/bin/bash

# 照片上传下载系统 API 测试脚本

BASE_URL="http://localhost:8080"
API_PREFIX="/api/photos"

echo "=========================================="
echo "照片上传下载系统 API 测试"
echo "=========================================="
echo ""

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 测试1: 健康检查
echo -e "${YELLOW}[测试1] 健康检查${NC}"
curl -s "${BASE_URL}${API_PREFIX}/health" | jq '.'
echo ""
echo ""

# 测试2: 创建测试图片
echo -e "${YELLOW}[测试2] 创建测试图片${NC}"
# 创建一个简单的测试图片(1x1 PNG)
echo "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==" | base64 -d > test-photo.png
if [ -f test-photo.png ]; then
    echo -e "${GREEN}✓ 测试图片创建成功${NC}"
else
    echo -e "${RED}✗ 测试图片创建失败${NC}"
fi
echo ""

# 测试3: 单文件上传
echo -e "${YELLOW}[测试3] 单文件上传${NC}"
UPLOAD_RESPONSE=$(curl -s -X POST "${BASE_URL}${API_PREFIX}/upload" \
  -F "file=@test-photo.png")
echo "$UPLOAD_RESPONSE" | jq '.'

# 提取文件名
STORED_FILENAME=$(echo "$UPLOAD_RESPONSE" | jq -r '.data.storedFileName')
echo -e "上传的文件名: ${GREEN}${STORED_FILENAME}${NC}"
echo ""

# 测试4: 文件列表
echo -e "${YELLOW}[测试4] 获取文件列表${NC}"
curl -s "${BASE_URL}${API_PREFIX}?page=1&size=10" | jq '.'
echo ""
echo ""

# 测试5: 文件预览
if [ ! -z "$STORED_FILENAME" ]; then
    echo -e "${YELLOW}[测试5] 文件预览${NC}"
    echo "预览URL: ${BASE_URL}${API_PREFIX}/preview/${STORED_FILENAME}"
    echo "请在浏览器中打开上述URL查看预览效果"
    echo ""
fi

# 测试6: 文件下载
if [ ! -z "$STORED_FILENAME" ]; then
    echo -e "${YELLOW}[测试6] 文件下载${NC}"
    curl -s -o downloaded-photo.png "${BASE_URL}${API_PREFIX}/${STORED_FILENAME}"
    if [ -f downloaded-photo.png ]; then
        echo -e "${GREEN}✓ 文件下载成功${NC}"
        ls -lh downloaded-photo.png
    else
        echo -e "${RED}✗ 文件下载失败${NC}"
    fi
    echo ""
fi

# 测试7: 批量上传
echo -e "${YELLOW}[测试7] 批量上传${NC}"
# 创建第二个测试图片
cp test-photo.png test-photo2.png
curl -s -X POST "${BASE_URL}${API_PREFIX}/upload/batch" \
  -F "files=@test-photo.png" \
  -F "files=@test-photo2.png" | jq '.'
echo ""
echo ""

# 测试8: 文件删除
if [ ! -z "$STORED_FILENAME" ]; then
    echo -e "${YELLOW}[测试8] 文件删除${NC}"
    curl -s -X DELETE "${BASE_URL}${API_PREFIX}/${STORED_FILENAME}" | jq '.'
    echo ""
fi

# 清理测试文件
echo -e "${YELLOW}清理测试文件...${NC}"
rm -f test-photo.png test-photo2.png downloaded-photo.png
echo -e "${GREEN}✓ 清理完成${NC}"
echo ""

echo "=========================================="
echo "测试完成!"
echo "=========================================="
