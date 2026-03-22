# 秒杀商品管理功能测试方案

## 一、测试环境

### 1.1 硬件环境
- 服务器：本地开发机
- 内存：建议 4GB 以上

### 1.2 软件环境
- Java 17
- MySQL 8.0.32 (localhost:3306)
- Redis 6.2.12 (192.168.124.132:6379)
- Node.js 18+

### 1.3 测试数据
- MySQL 数据库: `seckill`
- MySQL 用户名: `root`
- MySQL 密码: `123456`

---

## 二、正向测试方案

### 2.1 数据库初始化测试

#### 测试步骤：
1. 执行数据库脚本创建表结构
2. 验证表结构是否正确创建

```bash
# 登录 MySQL
mysql -h localhost -P 3306 -u root -p123456

# 执行脚本
source src/main/resources/db/schema.sql
source src/main/resources/db/data.sql
```

#### 预期结果：
- `seckill_product` 表创建成功
- `seckill_order` 表创建成功
- 测试数据插入成功

#### 验证命令：
```sql
USE seckill;
SHOW TABLES;
SELECT * FROM seckill_product;
```

---

### 2.2 后端接口测试

#### 2.2.1 启动后端服务
```bash
mvn spring-boot:run
```

#### 2.2.2 测试商品列表查询接口
```bash
curl -X GET http://localhost:8080/api/admin/product/list
```

**预期结果：**
```json
{
  "success": true,
  "data": [...],
  "total": 5
}
```

#### 2.2.3 测试添加商品接口
```bash
curl -X POST http://localhost:8080/api/admin/product \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试商品",
    "description": "这是一个测试商品",
    "price": 99.99,
    "originalPrice": 199.99,
    "stock": 100,
    "startTime": "2026-03-22T10:00:00",
    "endTime": "2026-03-23T10:00:00",
    "status": 1
  }'
```

**预期结果：**
```json
{
  "success": true,
  "message": "商品添加成功",
  "data": {
    "id": 6,
    "name": "测试商品",
    ...
  }
}
```

#### 2.2.4 测试更新商品接口
```bash
curl -X PUT http://localhost:8080/api/admin/product/6 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试商品-已更新",
    "price": 89.99,
    "stock": 150
  }'
```

**预期结果：**
```json
{
  "success": true,
  "message": "商品更新成功"
}
```

#### 2.2.5 测试同步到 Redis 接口
```bash
curl -X POST http://localhost:8080/api/admin/product/sync/6
```

**预期结果：**
```json
{
  "success": true,
  "message": "商品同步到Redis成功"
}
```

#### 2.2.6 验证 Redis 数据
```bash
redis-cli -h 192.168.124.132 -p 6379
GET seckill:product:6
GET seckill:stock:6
```

---

### 2.3 前端功能测试

#### 2.3.1 启动前端服务
```bash
cd frontend
npm run dev
```

#### 2.3.2 测试管理页面
1. 访问 http://localhost:5173/admin
2. 验证商品列表显示正常
3. 点击"添加商品"按钮，填写表单并提交
4. 验证商品添加成功并显示在列表中
5. 点击"编辑"按钮，修改商品信息
6. 验证商品更新成功
7. 点击"同步"按钮，验证同步功能
8. 点击"删除"按钮，验证删除功能

#### 2.3.3 测试秒杀页面
1. 访问 http://localhost:5173/
2. 验证活动商品显示正常
3. 点击"立即秒杀"按钮
4. 验证秒杀功能正常

---

## 三、反向测试方案

### 3.1 参数校验测试

#### 3.1.1 商品名称为空
```bash
curl -X POST http://localhost:8080/api/admin/product \
  -H "Content-Type: application/json" \
  -d '{
    "name": "",
    "price": 99.99,
    "stock": 100,
    "startTime": "2026-03-22T10:00:00",
    "endTime": "2026-03-23T10:00:00"
  }'
```

**预期结果：**
```json
{
  "success": false,
  "message": "商品名称不能为空"
}
```

#### 3.1.2 价格为负数
```bash
curl -X POST http://localhost:8080/api/admin/product \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试商品",
    "price": -10,
    "stock": 100,
    "startTime": "2026-03-22T10:00:00",
    "endTime": "2026-03-23T10:00:00"
  }'
```

**预期结果：**
```json
{
  "success": false,
  "message": "秒杀价格必须大于0"
}
```

#### 3.1.3 库存为负数
```bash
curl -X POST http://localhost:8080/api/admin/product \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试商品",
    "price": 99.99,
    "stock": -1,
    "startTime": "2026-03-22T10:00:00",
    "endTime": "2026-03-23T10:00:00"
  }'
```

**预期结果：**
```json
{
  "success": false,
  "message": "库存不能为负数"
}
```

#### 3.1.4 开始时间晚于结束时间
```bash
curl -X POST http://localhost:8080/api/admin/product \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试商品",
    "price": 99.99,
    "stock": 100,
    "startTime": "2026-03-23T10:00:00",
    "endTime": "2026-03-22T10:00:00"
  }'
```

**预期结果：**
```json
{
  "success": false,
  "message": "开始时间不能晚于结束时间"
}
```

---

### 3.2 并发测试

#### 3.2.1 并发添加商品测试
使用 JMeter 或编写脚本进行并发测试：

```bash
# 创建测试脚本 test_concurrent.sh
#!/bin/bash
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/admin/product \
    -H "Content-Type: application/json" \
    -d "{\"name\":\"并发测试商品$i\",\"price\":99.99,\"stock\":100,\"startTime\":\"2026-03-22T10:00:00\",\"endTime\":\"2026-03-23T10:00:00\"}" &
done
wait
```

**预期结果：**
- 所有请求都能正常处理
- 数据库中数据一致
- 无重复数据

---

### 3.3 异常情况测试

#### 3.3.1 更新不存在的商品
```bash
curl -X PUT http://localhost:8080/api/admin/product/99999 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "不存在的商品"
  }'
```

**预期结果：**
```json
{
  "success": false,
  "message": "商品更新失败，可能商品不存在或已被修改"
}
```

#### 3.3.2 删除不存在的商品
```bash
curl -X DELETE http://localhost:8080/api/admin/product/99999
```

**预期结果：**
```json
{
  "success": false,
  "message": "商品删除失败，可能商品不存在"
}
```

#### 3.3.3 数据库连接失败
停止 MySQL 服务，测试接口返回：

**预期结果：**
- 接口返回 500 错误
- 错误信息包含数据库连接失败提示

---

### 3.4 Redis 异常测试

#### 3.4.1 Redis 不可用测试
停止 Redis 服务，执行同步操作：

```bash
curl -X POST http://localhost:8080/api/admin/product/sync/1
```

**预期结果：**
- 接口返回错误信息
- 数据库操作不受影响

---

## 四、性能测试

### 4.1 接口响应时间测试

使用 curl 测试接口响应时间：

```bash
# 测试商品列表接口响应时间
curl -w "@curl-format.txt" -o /dev/null -s http://localhost:8080/api/admin/product/list
```

curl-format.txt 内容：
```
time_namelookup:  %{time_namelookup}\n
time_connect:  %{time_connect}\n
time_appconnect:  %{time_appconnect}\n
time_pretransfer:  %{time_pretransfer}\n
time_redirect:  %{time_redirect}\n
time_starttransfer:  %{time_starttransfer}\n\n
time_total:  %{time_total}\n
```

**预期结果：**
- 列表查询接口响应时间 < 200ms
- 添加商品接口响应时间 < 500ms
- 更新商品接口响应时间 < 500ms

---

## 五、测试报告模板

| 测试项 | 测试内容 | 预期结果 | 实际结果 | 状态 |
|--------|----------|----------|----------|------|
| 数据库初始化 | 执行 schema.sql | 表创建成功 | - | - |
| 数据库初始化 | 执行 data.sql | 数据插入成功 | - | - |
| 接口测试 | 查询商品列表 | 返回商品列表 | - | - |
| 接口测试 | 添加商品 | 商品添加成功 | - | - |
| 接口测试 | 更新商品 | 商品更新成功 | - | - |
| 接口测试 | 删除商品 | 商品删除成功 | - | - |
| 接口测试 | 同步到 Redis | 同步成功 | - | - |
| 参数校验 | 商品名称为空 | 返回错误提示 | - | - |
| 参数校验 | 价格为负数 | 返回错误提示 | - | - |
| 参数校验 | 库存为负数 | 返回错误提示 | - | - |
| 参数校验 | 时间顺序错误 | 返回错误提示 | - | - |
| 前端测试 | 管理页面显示 | 正常显示 | - | - |
| 前端测试 | 添加商品功能 | 功能正常 | - | - |
| 前端测试 | 编辑商品功能 | 功能正常 | - | - |
| 前端测试 | 删除商品功能 | 功能正常 | - | - |
