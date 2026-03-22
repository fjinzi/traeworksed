# 秒杀系统运行指南

## 一、环境要求

### 1.1 必需软件
- **Java 17** - 后端运行环境
- **Maven 3.8+** - 项目构建工具
- **MySQL 8.0.32** - 数据库 (localhost:3306)
- **Redis 6.2.12** - 缓存服务器 (192.168.124.132:6379)
- **Node.js 18+** - 前端运行环境

### 1.2 配置信息
```
MySQL:
  - 地址: localhost:3306
  - 数据库: seckill
  - 用户名: root
  - 密码: 123456

Redis:
  - 地址: 192.168.124.132:6379
  - 数据库: 0
```

---

## 二、项目结构

```
seckill-system/
├── src/main/java/com/seckill/    # 后端源码
│   ├── config/                   # 配置类
│   ├── controller/               # 控制器
│   ├── entity/                   # 实体类
│   ├── mapper/                   # MyBatis-Plus Mapper
│   ├── service/                  # 服务层
│   └── SeckillApplication.java   # 启动类
├── src/main/resources/
│   ├── db/                       # 数据库脚本
│   │   ├── schema.sql            # 表结构
│   │   └── data.sql              # 初始数据
│   └── application.yml           # 配置文件
├── frontend/                     # 前端项目
│   ├── src/
│   │   ├── views/                # 页面组件
│   │   ├── router/               # 路由配置
│   │   └── App.vue               # 根组件
│   └── package.json
├── docs/                         # 文档
│   ├── TEST_PLAN.md              # 测试方案
│   └── RUN_GUIDE.md              # 运行指南
└── pom.xml                       # Maven配置
```

---

## 三、快速启动

### 3.1 数据库初始化

```bash
# 1. 登录 MySQL
mysql -h localhost -P 3306 -u root -p123456

# 2. 执行数据库脚本
source src/main/resources/db/schema.sql
source src/main/resources/db/data.sql

# 3. 验证数据
USE seckill;
SELECT * FROM seckill_product;
```

### 3.2 启动后端服务

```bash
# 方式1: 使用 Maven 插件启动
mvn spring-boot:run

# 方式2: 先编译再启动
mvn clean package -DskipTests
java -jar target/seckill-system-1.0-SNAPSHOT.jar
```

后端服务启动后，访问 http://localhost:8080

### 3.3 启动前端服务

```bash
cd frontend

# 安装依赖
npm install

# 开发模式启动
npm run dev

# 生产构建
npm run build
```

前端服务启动后，访问 http://localhost:5173

---

## 四、功能说明

### 4.1 秒杀页面 (http://localhost:5173/)
- 展示当前活动中的秒杀商品
- 支持商品秒杀功能
- 显示商品库存和价格信息

### 4.2 管理页面 (http://localhost:5173/admin)
- **商品列表**: 查看所有秒杀商品
- **添加商品**: 创建新的秒杀商品
- **编辑商品**: 修改商品信息
- **删除商品**: 删除秒杀商品
- **同步到 Redis**: 将商品数据同步到缓存

### 4.3 后端 API 接口

#### 商品管理接口
```
GET    /api/admin/product/list       # 获取商品列表
GET    /api/admin/product/active     # 获取活动商品
GET    /api/admin/product/{id}       # 获取商品详情
POST   /api/admin/product            # 添加商品
PUT    /api/admin/product/{id}       # 更新商品
DELETE /api/admin/product/{id}       # 删除商品
POST   /api/admin/product/sync/{id}  # 同步单个商品到 Redis
POST   /api/admin/product/sync-all   # 同步所有商品到 Redis
```

#### 秒杀接口
```
POST   /api/seckill/{productId}      # 执行秒杀
POST   /api/seckill/init/{productId} # 初始化商品缓存
GET    /api/seckill/stock/{productId}# 查询库存
DELETE /api/seckill/cache/{productId}# 清除缓存
GET    /api/seckill/products         # 获取商品列表(旧)
```

---

## 五、测试验证

### 5.1 后端接口测试

```bash
# 测试商品列表
curl http://localhost:8080/api/admin/product/list

# 测试添加商品
curl -X POST http://localhost:8080/api/admin/product \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试商品",
    "description": "测试描述",
    "price": 99.99,
    "originalPrice": 199.99,
    "stock": 100,
    "startTime": "2026-03-22T10:00:00",
    "endTime": "2026-03-23T10:00:00",
    "status": 1
  }'

# 测试同步到 Redis
curl -X POST http://localhost:8080/api/admin/product/sync/1
```

### 5.2 Redis 验证

```bash
# 连接 Redis
redis-cli -h 192.168.124.132 -p 6379

# 查看商品数据
GET seckill:product:1
GET seckill:stock:1

# 查看所有键
KEYS seckill:*
```

---

## 六、常见问题

### 6.1 数据库连接失败
**问题**: 启动时报数据库连接错误
**解决**:
1. 检查 MySQL 服务是否启动
2. 检查数据库配置是否正确
3. 检查 seckill 数据库是否存在

### 6.2 Redis 连接失败
**问题**: 无法连接到 Redis
**解决**:
1. 检查 Redis 服务是否启动
2. 检查 Redis 地址和端口配置
3. 检查网络连接是否正常

### 6.3 前端跨域问题
**问题**: 前端请求后端接口报跨域错误
**解决**:
- 后端已配置 CORS，检查后端服务是否正常启动
- 检查前端代理配置是否正确

### 6.4 端口占用
**问题**: 端口被占用
**解决**:
```bash
# 查找占用 8080 端口的进程
netstat -ano | findstr :8080

# 结束进程
taskkill /PID <进程ID> /F
```

---

## 七、技术栈

### 7.1 后端技术
- **Java 17** - 编程语言
- **Spring Boot 3.2.0** - 应用框架
- **MyBatis-Plus 3.5.5** - ORM 框架
- **Redisson 3.23.5** - Redis 客户端和分布式锁
- **MySQL 8.0** - 关系型数据库
- **Redis 6.2.12** - 缓存数据库

### 7.2 前端技术
- **Vue 3** - 前端框架
- **TypeScript** - 类型安全
- **Vue Router** - 路由管理
- **Vite** - 构建工具

---

## 八、联系方式

如有问题，请查看项目文档或联系开发团队。
