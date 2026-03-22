#!/bin/bash
# API测试脚本 - 秒杀商品管理功能
# 使用方法: bash test_api.sh

BASE_URL="http://localhost:8080/api/admin/products"
echo "=== 秒杀商品管理API测试 ==="
echo ""

# 1. 新增商品测试
echo "1. 测试新增商品..."
PRODUCT_ID=$(curl -s -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "API测试商品",
    "stock": 100,
    "price": 99.99,
    "startTime": "2024-01-01T00:00:00",
    "endTime": "2024-12-31T23:59:59"
  }' | grep -o '"success":true')

if [ -n "$PRODUCT_ID" ]; then
  echo "   ✅ 新增商品成功"
else
  echo "   ❌ 新增商品失败"
fi

# 2. 查询商品列表
echo ""
echo "2. 测试查询商品列表..."
RESULT=$(curl -s "$BASE_URL?pageNum=1&pageSize=10")
if echo "$RESULT" | grep -q '"success":true'; then
  echo "   ✅ 查询商品列表成功"
  COUNT=$(echo "$RESULT" | grep -o '"data":\[' | wc -l)
  echo "   ℹ️ 返回结果包含商品数据"
else
  echo "   ❌ 查询商品列表失败"
fi

# 3. 查询所有商品
echo ""
echo "3. 测试查询所有商品..."
RESULT=$(curl -s "$BASE_URL/all")
if echo "$RESULT" | grep -q '"success":true'; then
  echo "   ✅ 查询所有商品成功"
else
  echo "   ❌ 查询所有商品失败"
fi

echo ""
echo "=== API测试完成 ==="
echo ""
echo "提示: 请确保后端服务已启动在 http://localhost:8080"
echo "前端访问地址: http://localhost:5173"
