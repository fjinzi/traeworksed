# 秒杀商品管理功能 - 测试方案与运行指南

## 一、环境准备

### 1.1 软件要求
- **Java**: JDK 17+
- **MySQL**: 8.0.32+
- **Redis**: 6.2.12+
- **Node.js**: 16+
- **Maven**: 3.8+

### 1.2 配置信息
| 中间件 | 地址 | 端口 | 用户名/密码 |
|--------|------|------|------------|
| MySQL | localhost | 3306 | root/123456 |
| Redis | 192.168.124.132 | 6379 | 无 |

---

## 二、数据库初始化

### 2.1 执行SQL脚本
位置: `src/main/resources/sql/seckill_product.sql`

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS seckill DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE seckill;

-- 创建秒杀商品表
CREATE TABLE IF NOT EXISTS seckill_product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(255) NOT NULL COMMENT '商品名称',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '商品价格',
    start_time DATETIME NOT NULL COMMENT '秒杀开始时间',
    end_time DATETIME NOT NULL COMMENT '秒杀结束时间',
    version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志(0:未删除,1:已删除)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入初始测试数据
INSERT INTO seckill_product (name, stock, price, start_time, end_time, version) VALUES
('iPhone 15 Pro', 100, 5999.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 0),
('华为Mate 60 Pro', 50, 6999.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 0),
('小米14 Pro', 200, 3999.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 0);
```

---

## 三、项目启动

### 3.1 后端启动
```bash
# 进入项目根目录
cd traeworksed

# 编译打包
mvn clean package -DskipTests

# 启动应用
java -jar target/seckill-system-1.0-SNAPSHOT.jar
```

后端服务默认端口: `8080`

### 3.2 前端启动
```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端访问地址: `http://localhost:5173`

---

## 四、正向测试方案

### 4.1 新增商品测试

**测试目标**: 验证新增秒杀商品功能正常，数据持久化到MySQL并同步到Redis

**测试步骤**:
1. 访问 `http://localhost:5173/admin` 进入商品管理页面
2. 点击"新增商品"按钮
3. 填写表单信息:
   - 商品名称: `测试商品001`
   - 价格: `99.99`
   - 库存: `100`
   - 开始时间: `当前时间`
   - 结束时间: `当前时间+7天`
4. 点击"确定"提交

**预期结果**:
- ✅ 页面提示"新增成功"
- ✅ 商品列表显示新增的商品
- ✅ MySQL数据库 `seckill_product` 表中有新增记录
- ✅ Redis中存在对应商品缓存 (`seckill:product:{id}` 和 `seckill:stock:{id}`)

**验证命令** (Redis):
```bash
# 连接Redis
redis-cli -h 192.168.124.132 -p 6379

# 查看商品信息
get seckill:product:{新增商品ID}

# 查看库存
get seckill:stock:{新增商品ID}
```

---

### 4.2 查询商品列表测试

**测试目标**: 验证商品列表分页查询功能正常

**测试步骤**:
1. 在商品管理页面，点击"刷新"按钮
2. 查看列表显示
3. 测试分页功能（如果数据多）

**预期结果**:
- ✅ 页面正确显示所有商品信息
- ✅ 分页信息正确（总条数、当前页码）
- ✅ 商品字段（名称、价格、库存、时间等）显示正确

---

### 4.3 编辑商品测试

**测试目标**: 验证商品编辑功能正常，更新后的数据同步到Redis

**测试步骤**:
1. 在商品列表中找到一条记录，点击"编辑"按钮
2. 修改商品信息（如将库存改为 `200`）
3. 点击"确定"提交

**预期结果**:
- ✅ 页面提示"编辑成功"
- ✅ 列表中该商品信息已更新
- ✅ MySQL数据库中对应记录已更新
- ✅ Redis中缓存数据已更新

---

### 4.4 同步到Redis测试

**测试目标**: 验证商品数据同步到Redis功能正常

**测试步骤**:
1. 在商品列表中点击某商品的"同步"按钮
2. 或点击"同步所有到Redis"按钮

**预期结果**:
- ✅ 页面提示"同步成功"
- ✅ Redis中可查询到最新的商品数据

---

### 4.5 删除商品测试

**测试目标**: 验证商品删除（逻辑删除）功能正常，同时清除Redis缓存

**测试步骤**:
1. 在商品列表中找到一条测试记录，点击"删除"按钮
2. 在确认弹窗中点击"确定"

**预期结果**:
- ✅ 页面提示"删除成功"
- ✅ 该商品从列表中消失
- ✅ MySQL数据库中 `is_deleted` 字段变为 `1`
- ✅ Redis中对应缓存已清除

---

### 4.6 秒杀功能测试

**测试目标**: 验证秒杀功能正常

**测试步骤**:
1. 访问首页 `http://localhost:5173`
2. 点击任意商品的"立即秒杀"按钮

**预期结果**:
- ✅ 秒杀成功时提示"恭喜！秒杀成功！"
- ✅ 商品库存减少1
- ✅ 同一用户不能重复秒杀同一商品

---

## 五、反向测试方案

### 5.1 必填字段校验测试

**测试目标**: 验证新增/编辑商品时必填字段校验

**测试步骤**:
1. 点击"新增商品"
2. 不填写商品名称，直接提交
3. 不填写价格，直接提交
4. 不填写库存，直接提交
5. 不选择时间，直接提交

**预期结果**:
- ✅ 表单阻止提交
- ✅ 浏览器提示"请填写此字段"
- ✅ 数据未插入到数据库

---

### 5.2 无效数据测试

**测试目标**: 验证无效数据的处理逻辑

**测试步骤**:
1. 新增商品时价格输入负数（如 `-100`）
2. 库存输入负数（如 `-50`）
3. 结束时间早于开始时间

**预期结果**:
- ✅ 负数应被拒绝或存储为0
- ✅ 时间逻辑错误应被处理或提示
- ✅ 系统不会崩溃

---

### 5.3 删除不存在的商品测试

**测试目标**: 验证删除不存在商品时的错误处理

**测试步骤**:
1. 使用API工具调用删除接口，传入一个不存在的ID:
   ```bash
   curl -X DELETE http://localhost:8080/api/admin/products/999999
   ```

**预期结果**:
- ✅ 返回 `{"success":false,"message":"删除商品失败，商品不存在"}`
- ✅ HTTP状态码应为 `400 Bad Request`

---

### 5.4 查询不存在的商品测试

**测试目标**: 验证查询不存在商品时的处理

**测试步骤**:
1. 调用查询接口获取一个不存在的商品:
   ```bash
   curl http://localhost:8080/api/admin/products/999999
   ```

**预期结果**:
- ✅ 返回 `{"success":false,"message":"商品不存在"}`
- ✅ HTTP状态码应为 `400 Bad Request`

---

### 5.5 Redis连接异常测试

**测试目标**: 验证Redis连接异常时系统的容错能力

**测试步骤**:
1. 停止Redis服务
2. 尝试新增商品
3. 重启Redis服务

**预期结果**:
- ✅ 数据库操作不受影响（数据持久化成功）
- ✅ Redis同步失败时给出友好提示
- ✅ Redis恢复后可手动同步数据

---

### 5.6 并发秒杀测试

**测试目标**: 验证高并发场景下秒杀功能的正确性（库存不超卖）

**测试步骤**:
1. 初始化一个商品，库存设为100
2. 使用工具模拟200并发请求:
   ```bash
   # 使用ab测试工具（需要安装）
   ab -n 200 -c 50 http://localhost:8080/api/seckill/1
   ```

**预期结果**:
- ✅ 最终库存不会小于0
- ✅ 成功秒杀的数量不会超过初始库存
- ✅ 分布式锁正常工作，没有超卖

---

## 六、API接口文档

### 后台管理接口 (`/api/admin/products`)

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/` | 新增商品 |
| PUT | `/{id}` | 更新商品 |
| DELETE | `/{id}` | 删除商品（逻辑删除） |
| GET | `/{id}` | 查询单个商品 |
| GET | `/` | 分页查询商品列表 |
| GET | `/all` | 查询所有商品 |
| POST | `/{id}/sync` | 同步单个商品到Redis |
| POST | `/sync-all` | 同步所有商品到Redis |

### 秒杀接口 (`/api/seckill`)

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/{productId}` | 执行秒杀 |
| POST | `/init/{productId}` | 初始化商品缓存 |
| GET | `/stock/{productId}` | 查询库存 |
| GET | `/products` | 获取秒杀商品列表 |

---

## 七、故障排查

### 7.1 后端启动失败
- 检查MySQL是否启动，连接配置是否正确
- 检查Redis连接配置和服务状态
- 查看端口8080是否被占用

### 7.2 前端无法访问后端
- 确认后端服务已启动
- 检查前端 `vite.config.ts` 中的代理配置
- 查看浏览器控制台的错误信息

### 7.3 Redis同步失败
- 检查Redis服务是否正常运行
- 确认Redis连接配置（host、port、password）
- 查看应用日志中的具体错误信息

### 7.4 数据库操作失败
- 检查MySQL服务状态和连接配置
- 确认数据库和表已正确创建
- 查看应用日志中的SQL错误信息
