# Citation Tree Backend

一个基于 Spring Boot 3 的后端脚手架项目，提供完整的用户认证、权限管理、文件上传等基础功能，可作为快速开发的后端模板。

## 📋 项目简介

本项目是一个论文引用树应用的后端服务，采用 Spring Boot 3.2.0 构建，集成了 MyBatis-Plus、Sa-Token、Redis 等主流技术栈，提供了完整的用户认证、权限管理、文件管理等基础功能模块。

## 🛠️ 技术栈

### 核心框架
- **Spring Boot** 3.2.0 - 主框架
- **Java** 17 - 开发语言
- **Maven** - 项目构建工具

### 数据持久化
- **MyBatis-Plus** 3.5.7 - ORM 框架
- **MySQL** - 关系型数据库
- **Redis** - 缓存和会话存储

### 安全认证
- **Sa-Token** 1.38.0 - 权限认证框架
- **Spring Security Crypto** - 密码加密

### 其他组件
- **Lombok** - 简化 Java 代码
- **SpringDoc OpenAPI** 2.3.0 - API 文档（Swagger）
- **Apache PDFBox** 3.0.1 - PDF 文件解析
- **Spring Boot Validation** - 参数校验

## 📁 项目结构

```
src/main/java/com/atlush/
├── CitationTreeApplication.java    # 主启动类
├── common/                          # 通用类
│   ├── Constants.java              # 系统常量
│   ├── Result.java                 # 统一响应结果
│   └── ResultCode.java             # 响应码枚举
├── config/                          # 配置类
│   ├── FileConfig.java             # 文件配置
│   ├── MyBatisPlusConfig.java      # MyBatis-Plus 配置
│   ├── MyBatisPlusMetaObjectHandler.java  # 自动填充处理器
│   ├── PasswordEncoderConfig.java  # 密码加密配置
│   ├── SaTokenConfigure.java       # Sa-Token 配置
│   └── StpInterfaceImpl.java       # 权限接口实现
├── controller/                      # 控制器层
│   ├── AuthController.java         # 认证控制器
│   └── PaperController.java        # 论文控制器
├── entity/                          # 实体类
│   ├── dto/                        # 数据传输对象
│   │   ├── LoginDTO.java
│   │   └── RegisterDTO.java
│   ├── vo/                         # 视图对象
│   │   ├── CitationTreeNodeVO.java
│   │   ├── LoginVO.java
│   │   ├── PaperUploadVO.java
│   │   └── UserInfoVO.java
│   ├── Citation.java               # 引用实体
│   ├── Paper.java                  # 论文实体
│   ├── Permission.java             # 权限实体
│   ├── Role.java                   # 角色实体
│   ├── RolePermission.java         # 角色权限关联
│   ├── User.java                   # 用户实体
│   └── UserRole.java               # 用户角色关联
├── exception/                       # 异常处理
│   ├── BusinessException.java      # 业务异常
│   ├── GlobalExceptionHandler.java # 全局异常处理器
│   └── UnauthorizedException.java  # 未授权异常
├── mapper/                          # 数据访问层
│   ├── CitationMapper.java
│   ├── PaperMapper.java
│   ├── PermissionMapper.java
│   ├── RoleMapper.java
│   ├── RolePermissionMapper.java
│   ├── UserMapper.java
│   └── UserRoleMapper.java
├── service/                         # 业务逻辑层
│   ├── impl/                       # 实现类
│   │   ├── AuthServiceImpl.java
│   │   ├── CitationServiceImpl.java
│   │   └── PaperServiceImpl.java
│   ├── AuthService.java
│   ├── CitationService.java
│   ├── PaperService.java
│   └── PdfParseService.java
└── util/                            # 工具类
    └── FileUtil.java                # 文件工具类
```

## 🔧 环境要求

- **JDK** 17 或更高版本
- **Maven** 3.6 或更高版本
- **MySQL** 5.7 或更高版本（推荐 8.0+）
- **Redis** 5.0 或更高版本

## 🚀 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd citation-tree
```

### 2. 数据库配置

创建 MySQL 数据库：

```sql
CREATE DATABASE citation_tree_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 配置文件

修改 `src/main/resources/application.yml` 中的配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/citation_tree_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: your_username
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password  # 如果有密码
```

### 4. 运行项目

#### 方式一：使用 Maven

```bash
mvn spring-boot:run
```

#### 方式二：使用 IDE

直接运行 `CitationTreeApplication.java` 的 `main` 方法

#### 方式三：打包运行

```bash
mvn clean package
java -jar target/citation-tree-1.0-SNAPSHOT.jar
```

### 5. 访问应用

- **应用地址**: http://localhost:8080/api
- **Swagger 文档**: http://localhost:8080/api/swagger-ui.html
- **API 文档**: http://localhost:8080/api/api-docs

## ⚙️ 配置说明

### 应用配置

主要配置项位于 `application.yml`：

#### 数据库配置
```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/citation_tree_db
    username: root
    password: root
```

#### Redis 配置
```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      password: 
      database: 0
```

#### Sa-Token 配置
```yaml
sa-token:
  token-name: satoken
  timeout: 2592000  # token 有效期（30天）
  active-timeout: 1800  # 自动续期时间（30分钟）
  is-concurrent: true  # 允许同一账号并发登录
  is-share: true  # 多人登录共用 token
```

#### 文件上传配置
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 100MB
      max-request-size: 100MB

app:
  file:
    upload-path: data/papers  # 文件上传路径（相对项目根目录）
```

### MyBatis-Plus 配置

- 自动驼峰命名转换
- 逻辑删除支持（0-未删除，1-已删除）
- 主键自增策略
- SQL 日志输出（开发环境）

## 📚 API 文档

项目集成了 SpringDoc OpenAPI，启动后可通过以下地址访问：

- **Swagger UI**: http://localhost:8080/api/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api/api-docs

## 🔐 认证说明

### Token 使用

1. **登录获取 Token**
   - 调用 `/api/auth/login` 接口
   - 返回的 Token 需要在后续请求中携带

2. **请求头携带 Token**
   ```
   satoken: <your-token>
   ```

3. **Token 自动续期**
   - 用户在有效期内有操作，Token 会自动延长
   - 30 分钟无操作则过期

### 权限控制

- 使用 Sa-Token 进行权限验证
- 默认拦截所有接口，排除登录、注册、Swagger 等公开接口
- 可在 `SaTokenConfigure` 中配置拦截规则

## 📦 核心功能

### 1. 用户认证
- 用户注册
- 用户登录
- Token 管理
- 自动续期

### 2. 权限管理
- 基于角色的权限控制（RBAC）
- 用户-角色-权限三级关联
- 灵活的权限验证

### 3. 文件管理
- 文件上传
- 文件存储
- PDF 解析

### 4. 统一响应
- 统一的 API 响应格式
- 标准化的错误处理
- 全局异常捕获

## 🛡️ 异常处理

项目实现了全局异常处理机制：

- `GlobalExceptionHandler` - 统一异常处理
- `BusinessException` - 业务异常
- `UnauthorizedException` - 未授权异常

所有异常都会返回统一的 `Result` 格式。

## 📝 开发规范

### 代码规范
- 使用 Lombok 简化代码
- 统一使用 `Result<T>` 作为 API 响应
- 实体类使用 MyBatis-Plus 注解
- 遵循 RESTful API 设计规范

### 包结构规范
- `controller` - 控制器层，处理 HTTP 请求
- `service` - 业务逻辑层
- `mapper` - 数据访问层
- `entity` - 实体类
  - `dto` - 数据传输对象（请求参数）
  - `vo` - 视图对象（响应数据）
- `config` - 配置类
- `common` - 通用类
- `exception` - 异常类
- `util` - 工具类

### 数据库规范
- 使用逻辑删除（`deleted` 字段）
- 自动填充创建时间、更新时间
- 主键使用自增策略

## 🔄 作为脚手架使用

### 快速开始新项目

1. **克隆或复制本项目**
   ```bash
   git clone <repository-url> your-project-name
   cd your-project-name
   ```

2. **修改项目信息**
   - 修改 `pom.xml` 中的 `groupId`、`artifactId`、`name`、`description`
   - 修改 `application.yml` 中的数据库配置
   - 修改包名（如需要）

3. **清理业务代码**
   - 根据新项目需求，删除或修改 `entity`、`service`、`controller` 中的业务代码
   - 保留基础框架代码（认证、权限、异常处理等）

4. **配置数据库**
   - 创建新的数据库
   - 根据实体类创建对应的数据表

5. **开始开发**
   - 按照项目结构添加新的业务模块
   - 参考现有代码风格进行开发

## 🐛 常见问题

### 1. 数据库连接失败
- 检查 MySQL 服务是否启动
- 确认数据库用户名、密码是否正确
- 检查数据库 URL 配置

### 2. Redis 连接失败
- 检查 Redis 服务是否启动
- 确认 Redis 配置是否正确
- 如果不需要 Redis，可以移除相关依赖（但 Sa-Token 需要 Redis 支持）

### 3. Token 验证失败
- 确认请求头中是否携带 `satoken`
- 检查 Token 是否过期
- 查看 Sa-Token 配置是否正确

### 4. 文件上传失败
- 检查 `data/papers` 目录是否存在
- 确认文件大小是否超过限制（默认 100MB）
- 检查文件路径配置

## 📄 许可证

本项目采用 MIT 许可证。

## 👥 贡献

欢迎提交 Issue 和 Pull Request！

## 📧 联系方式

如有问题或建议，请通过 Issue 联系。

---

**注意**: 本项目作为后端脚手架，请根据实际业务需求进行修改和扩展。
