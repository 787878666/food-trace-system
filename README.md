# 食品溯源管理系统（food-trace-system）

一个基于 **Spring Boot + MyBatis-Plus + Vue3 + Element Plus** 的食品溯源管理平台，覆盖食品流通全链条（养殖 → 屠宰 → 批发 → 零售），为每个批次生成唯一溯源码，支持企业登记流通信息、审核员审批、消费者扫码查询完整溯源链路。

## 功能概览

**多角色权限**
- 超级管理员（`super_auditor`）：企业管理、终审、系统管理
- 审核员（`auditor`）：企业/批次业务的初审、复审
- 企业用户（`enterprise`）：登记流通信息、管理批次和上下游关系
- 消费者（`user`）：通过溯源码查询完整溯源信息

**核心模块**
- 用户登录 / 注册 / 权限校验（后端拦截器 + 前端路由守卫）
- 仪表盘统计
- 节点企业与供应链管理（申请、审批、上下游关系）
- 产品批次管理（新增、修改申请、审批）
- 溯源标识码管理与流转记录登记
- 工作流审批：待初审、待终审、我的申请、审批进度、按类型批量审批
- 溯源码链式查询：输入溯源码查看从养殖到零售的全流程记录

## 技术栈

**后端 `food-trace`**
- JDK 11
- Spring Boot 2.7.18
- MyBatis-Plus 3.5.3.1
- MySQL 8.0（mysql-connector-j 8.3.0）
- Druid、FastJSON
- HikariCP 数据源

**前端 `food-trace-admin`**
- Vue 3.4 + Vue Router 4.3
- Element Plus 2.7 + @element-plus/icons-vue
- Axios 1.7
- ECharts 5.5
- Vite 5.4

## 数据库

1. 数据库名：`food_sys`（utf8mb4）
2. 一键初始化：在 MySQL 8.0 中执行 `food-trace/src/main/resources/sql/init.sql`，会创建 11 张表并写入演示数据。
3. 连接配置位于 `food-trace/src/main/resources/application.yml`，默认 `127.0.0.1:3306`、用户 `root`、密码为空；如本机不同请修改 `spring.datasource.password`。
4. 表结构与字段说明见 `docs/数据库配置.txt`。

## 运行方式

**后端（端口 8088）**
```bash
# 在项目根目录
mvn clean package -DskipTests
java -jar food-trace/target/food-trace-*.jar
# 或直接运行 com.food.trace.FoodTraceApplication
```

**前端（端口 3000，代理 /api 到 8088）**
```bash
cd food-trace-admin
npm install
npm run dev
```

浏览器访问 `http://localhost:3000`。

## 演示账号

密码均为 `123456`：

| 用户名 | 真实姓名 | 角色 | 说明 |
|---|---|---|---|
| andy / kongka | 安迪 / 孔卡 | super_auditor | 超级管理员 |
| bao / guang / tao | 鲍审批 / 广审批 / 陶审批 | auditor | 审核员 |
| zhang | 张大山 | enterprise | 企业用户（阳光养殖场） |
| zhao | 赵有才 | enterprise | 企业用户（民生屠宰厂） |
| wang | 王富贵 | enterprise | 企业用户（兴盛批发市场） |
| li | 李小花 | enterprise | 企业用户（便民生鲜超市） |
| demo_user | 用户甲 | user | 消费者查询 |

完整演示账号见 `food-trace/src/main/resources/sql/init.sql`。

## 目录结构

```
food-trace-system/
├── pom.xml                        # Maven 父工程（聚合 food-trace）
├── docs/
│   ├── 期末项目文档.txt           # 项目文档（概述/架构/数据库/接口/部署）
│   └── 数据库配置.txt             # food_sys 表结构说明与用户角色
├── food-trace/                    # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/food/trace/
│       │   ├── common/            # 统一返回 R、分页、全局异常
│       │   ├── config/            # MyBatis-Plus、拦截器、字段自动填充
│       │   ├── controller/        # 仪表盘、企业、批次、供应链、溯源码、记录、用户、工作流
│       │   ├── domain/            # entity / dto / vo
│       │   ├── mapper/            # MyBatis-Plus Mapper
│       │   └── service/ + impl/   # 业务服务
│       └── resources/
│           ├── application.yml
│           └── sql/init.sql       # 建库建表 + 演示数据
└── food-trace-admin/              # Vue3 管理前端
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── api/                   # axios 封装与各模块接口
        ├── router/
        └── views/                 # login / dashboard / enterprise / trace / workflow / user
```

## 说明

- 前端通过 Vite 代理将 `/api` 转发到 `http://localhost:8088`。
- 当前登录鉴权为简化实现（前端把用户 id 放在 Authorization 头中），适合课程项目演示。
- `food-trace/resources/druid.properties` 为遗留配置文件，密码已置空，实际使用的是 `application.yml`。