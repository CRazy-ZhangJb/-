# 寒衣补助申请系统

## 项目概述

寒衣补助申请系统是一个面向学校的资助管理系统，主要用于管理困难学生的寒衣补助申请、审核、衣服选择等流程。

### 技术栈

**前端：**
- React 18
- TypeScript
- Ant Design 5
- Less
- Axios

**后端：**
- Java 8+
- Spring Boot 2.7
- MyBatis-Plus
- MySQL 8.0
- JWT认证

---

## 系统功能

### 管理员端
1. **批次管理** - 创建/编辑/删除批次，设置申请截止时间，支持延长
2. **申请管理** - 查看所有申请，支持按批次/学院/状态筛选
3. **三级审核** - 辅导员→学院→学校，支持批量操作
4. **衣服管理** - 管理款式/尺码，上传款式图片
5. **统计报表** - 申请统计、款式/尺码统计、学院统计

### 学生端
1. **申请补助** - 查看批次，提交申请，老生必填理由
2. **选择衣服** - 查看款式，选择尺码，支持修改

---

## 环境要求

- JDK 1.8+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0+

---

## 快速开始

### 1. 数据库配置

```sql
-- 执行SQL脚本
source backend/src/main/resources/schema.sql
```

### 2. 后端启动

```bash
cd backend
mvn clean package
java -jar target/cold-clothes-subsidy-1.0.0.jar
```

或在IDE中直接运行 `ColdClothesApplication.java`

**访问地址：** http://localhost:8080/api
**接口文档：** http://localhost:8080/api/doc.html

### 3. 前端启动

```bash
cd frontend
npm install
npm start
```

**访问地址：** http://localhost:3000

---

## 测试账号

### 管理员账号
| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 系统管理员 |
| school01 | 123456 | 学校管理员 |
| college01 | 123456 | 学院管理员 |
| counselor01 | 123456 | 辅导员 |

### 学生账号
| 学号 | 密码 | 姓名 |
|------|------|------|
| 2020001 | 123456 | 张三 |
| 2020002 | 234567 | 李四 |
| 2021001 | 345678 | 王五 |
| 2024001 | 456789 | 赵六 |

> 学生默认密码为身份证后六位

---

## 项目结构

```
cold-clothes-subsidy/
├── backend/                    # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/coldclothes/
│   │   │   │   ├── controller/    # 控制器
│   │   │   │   ├── service/       # 服务层
│   │   │   │   ├── mapper/        # 数据访问层
│   │   │   │   ├── entity/        # 实体类
│   │   │   │   ├── dto/           # 数据传输对象
│   │   │   │   ├── vo/            # 视图对象
│   │   │   │   ├── config/        # 配置类
│   │   │   │   └── utils/         # 工具类
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── schema.sql
│   │   └── pom.xml
│   └── pom.xml
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── components/         # 组件
│   │   ├── layouts/            # 布局
│   │   ├── pages/              # 页面
│   │   ├── services/           # API服务
│   │   ├── styles/             # 样式
│   │   ├── types/              # 类型定义
│   │   └── utils/              # 工具函数
│   ├── public/
│   └── package.json
└── docs/                       # 文档
    └── API-接口文档.md
```

---

## 核心业务流程

### 审核流程
```
学生申请 → 辅导员审核 → 提交到学院 → 学院审核 → 学校审核 → 最终结果
```

### 衣服选择流程
```
学校审核通过 → 通知学生 → 学生选择款式尺码 → 截止时间 → 统计报表
```

---

## 接口文档

详见 `docs/API-接口文档.md`

---

## 注意事项

1. 白名单功能：只有在白名单中的用户才能访问系统
2. 学生申请：必须是困难认定库中的学生才能申请
3. 申请理由：老生必须填写，新生可不填
4. 性别限制：男生只能选择男生款式，女生只能选择女生款式
5. 时间控制：申请/登记截止后不可操作，管理员可延长

---

## 联系方式

如有问题，请联系系统管理员。