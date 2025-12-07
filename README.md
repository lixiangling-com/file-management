# 文件管理系统

一个基于Spring Boot的文件管理系统，支持用户注册登录、存储桶管理和文件上传下载功能。

## 功能特性

1. 用户注册与登录（使用邮箱和密码，注册需要邮箱验证码验证）
2. 存储桶管理（创建、列出存储桶）
3. 文件管理（上传、下载、删除、列出文件）
4. 基于角色的访问控制（RBAC）
5. 安全的密码存储（SHA-256加密）

## 技术栈

- 后端框架：Spring Boot
- 数据库：MySQL
- 权限认证：Sa-Token
- ORM框架：MyBatis Plus
- 构建工具：Maven

## 项目结构

```
com.li.file_management_system
├── common          // 通用类（返回结果、错误码等）
├── config          // 配置类
├── controller      // 控制器层（处理HTTP请求，参数校验，权限验证）
├── exception       // 异常处理相关
├── mapper          // 数据访问层（MyBatis Mapper接口）
├── model           // 数据模型
│   ├── dto         // 数据传输对象（请求参数）
│   ├── entity      // 实体类
│   └── vo          // 视图对象（返回数据）
├── service         // 业务逻辑层（处理核心业务逻辑）
│   └── impl        // 业务逻辑实现
└── util            // 工具类
```

## 快速开始

### 环境要求

- JDK 8 或更高版本
- MySQL 5.7 或更高版本
- Maven 3.6 或更高版本

### 配置步骤

1. 克隆项目到本地
2. 创建MySQL数据库，例如命名为 `file_management`
3. 修改 [application.yml](file:///E:/file_management_system/src/main/resources/application.yml) 文件中的数据库配置：
   ```yaml
   spring:
     datasource:
       driver-class-name: com.mysql.cj.jdbc.Driver
       url: jdbc:mysql://localhost:3306/file_management?serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8
       username: your_username
       password: your_password
   ```
4. 配置文件存储路径：
   ```yaml
   file:
     root: /your/file/storage/path/
   ```
5. 配置邮箱信息（在EmailSender.java中修改）：
   ```java
   String from = "your_email@example.com";
   String password = "your_email_password_or_app_specific_password";
   ```

### 构建和运行

1. 使用Maven构建项目：
   ```
   mvn clean install
   ```

2. 运行项目：
   ```
   mvn spring-boot:run
   ```

   或者打包后运行：
   ```
   mvn package
   java -jar target/file_management_system-0.0.1-SNAPSHOT.jar
   ```

## API接口

详细API接口文档请参考 [API文档.json](file:///E:/file_management_system/API文档.json) 文件。

### 用户相关接口

- `POST /api/user/send-register-code` - 发送注册验证码
- `POST /api/user/verify-and-register` - 验证验证码并注册
- `POST /api/user/login` - 用户登录

### 存储桶相关接口

- `POST /api/bucket/create` - 创建存储桶
- `GET /api/bucket/list` - 获取存储桶列表

### 文件相关接口

- `POST /api/file/upload` - 上传文件
- `GET /api/file/list` - 列出文件
- `GET /api/file/download/{fileId}` - 下载文件
- `DELETE /api/file/delete/{fileId}` - 删除文件

## 数据库设计

系统包含三个主要的数据表：

1. 用户表（user）：存储用户信息
2. 存储桶表（bucket）：存储用户的存储桶信息
3. 文件表（file）：存储文件元数据信息

## 安全性

1. 密码使用SHA-256算法加盐哈希存储
2. 用户注册需要邮箱验证码验证
3. 使用Sa-Token框架进行JWT Token认证
4. 所有接口均需验证用户身份
5. 用户只能访问自己拥有的存储桶和文件

## 许可证

MIT License