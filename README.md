# 照片上传下载系统

## 项目介绍

照片上传下载系统是一个基于Spring Boot 3.x开发的文件管理系统,提供完整的照片文件上传、下载、预览、删除等核心功能。系统采用本地文件系统存储,具有完善的安全防护机制和异常处理能力。

### 核心特性

- ✅ **单文件上传**: 支持单个照片文件上传
- ✅ **批量上传**: 支持一次性上传多个照片文件
- ✅ **文件下载**: 支持文件下载,自动设置正确的Content-Type
- ✅ **在线预览**: 支持图片在线预览
- ✅ **文件列表**: 分页查询已上传的文件列表
- ✅ **文件删除**: 支持删除已上传的文件
- ✅ **文件验证**: 
  - 文件类型验证(仅支持jpg、jpeg、png、gif、bmp、webp)
  - 文件大小限制(默认10MB)
  - 文件魔数验证,防止文件类型伪装
  - 文件名安全检查,防止路径遍历攻击
- ✅ **安全防护**:
  - XSS防护
  - 路径遍历攻击防护
  - 文件类型伪装检测
  - 存储空间检查
- ✅ **按日期分组存储**: 文件按年/月/日目录结构存储,便于管理
- ✅ **完善的异常处理**: 统一的错误响应格式
- ✅ **详细的日志记录**: 支持请求追踪和问题排查

## 技术栈

| 技术 | 版本 | 说明 |
|-----|------|------|
| Java | 17 | 编程语言 |
| Spring Boot | 3.2.0 | 应用框架 |
| Maven | 3.8+ | 构建工具 |
| Lombok | - | 简化Java代码 |
| Apache Tika | 2.9.1 | 文件类型检测 |
| Apache Commons IO | 2.15.1 | 文件操作工具 |
| JUnit 5 | - | 单元测试 |
| Mockito | - | Mock测试框架 |

## 环境要求

- JDK 17 或更高版本
- Maven 3.8 或更高版本
- 操作系统: Windows/Linux/MacOS
- 磁盘空间: 至少10GB(用于存储文件)

## 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd test-1027-test
```

### 2. 配置文件

编辑 `src/main/resources/application.yml` 配置文件:

```yaml
server:
  port: 8080  # 服务端口

file:
  upload:
    path: ./uploads  # 文件存储路径
    max-size: 10485760  # 最大文件大小(10MB)
    allowed-types: jpg,jpeg,png,gif,bmp,webp  # 允许的文件类型
```

### 3. 构建项目

```bash
mvn clean package
```

### 4. 运行应用

**方式一: 使用Maven运行**

```bash
mvn spring-boot:run
```

**方式二: 使用JAR包运行**

```bash
java -jar target/photo-upload-system.jar
```

**方式三: 指定环境运行**

```bash
# 开发环境
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 生产环境
java -jar target/photo-upload-system.jar --spring.profiles.active=prod
```

### 5. 验证部署

访问健康检查接口:

```bash
curl http://localhost:8080/api/photos/health
```

预期响应:

```json
{
  "success": true,
  "message": "服务运行正常",
  "data": "OK"
}
```

## API文档

### 接口概览

| 接口 | 方法 | 路径 | 说明 |
|-----|------|------|------|
| 单文件上传 | POST | /api/photos/upload | 上传单个照片 |
| 批量上传 | POST | /api/photos/upload/batch | 批量上传照片 |
| 文件下载 | GET | /api/photos/{filename} | 下载照片 |
| 文件预览 | GET | /api/photos/preview/{filename} | 预览照片 |
| 文件列表 | GET | /api/photos | 获取照片列表 |
| 文件删除 | DELETE | /api/photos/{filename} | 删除照片 |
| 健康检查 | GET | /api/photos/health | 服务健康检查 |

### 1. 单文件上传

**请求**

```bash
curl -X POST http://localhost:8080/api/photos/upload \
  -F "file=@/path/to/photo.jpg"
```

**响应**

```json
{
  "success": true,
  "message": "文件上传成功",
  "data": {
    "fileName": "photo.jpg",
    "storedFileName": "2024/01/15/a1b2c3d4-e5f6-4789-a012-b3c4d5e6f789_20240115103000.jpg",
    "fileSize": 1048576,
    "uploadTime": "2024-01-15 10:30:00",
    "downloadUrl": "/api/photos/2024/01/15/a1b2c3d4-e5f6-4789-a012-b3c4d5e6f789_20240115103000.jpg",
    "previewUrl": "/api/photos/preview/2024/01/15/a1b2c3d4-e5f6-4789-a012-b3c4d5e6f789_20240115103000.jpg"
  }
}
```

### 2. 批量上传

**请求**

```bash
curl -X POST http://localhost:8080/api/photos/upload/batch \
  -F "files=@/path/to/photo1.jpg" \
  -F "files=@/path/to/photo2.jpg"
```

**响应**

```json
{
  "success": true,
  "message": "文件批量上传成功",
  "data": [
    {
      "fileName": "photo1.jpg",
      "storedFileName": "2024/01/15/uuid1_timestamp.jpg",
      "fileSize": 1048576,
      "uploadTime": "2024-01-15 10:30:00",
      "downloadUrl": "/api/photos/2024/01/15/uuid1_timestamp.jpg",
      "previewUrl": "/api/photos/preview/2024/01/15/uuid1_timestamp.jpg"
    },
    {
      "fileName": "photo2.jpg",
      "storedFileName": "2024/01/15/uuid2_timestamp.jpg",
      "fileSize": 2097152,
      "uploadTime": "2024-01-15 10:30:01",
      "downloadUrl": "/api/photos/2024/01/15/uuid2_timestamp.jpg",
      "previewUrl": "/api/photos/preview/2024/01/15/uuid2_timestamp.jpg"
    }
  ]
}
```

### 3. 文件下载

**请求**

```bash
curl -O http://localhost:8080/api/photos/2024/01/15/uuid_timestamp.jpg
```

**响应**: 文件二进制流

### 4. 文件预览

**请求**

```bash
# 浏览器访问
http://localhost:8080/api/photos/preview/2024/01/15/uuid_timestamp.jpg
```

### 5. 文件列表

**请求**

```bash
curl "http://localhost:8080/api/photos?page=1&size=20"
```

**响应**

```json
{
  "success": true,
  "message": "查询成功",
  "data": {
    "files": [
      {
        "fileName": "2024/01/15/uuid_timestamp.jpg",
        "fileSize": 1048576,
        "uploadTime": "2024-01-15 10:30:00",
        "downloadUrl": "/api/photos/2024/01/15/uuid_timestamp.jpg",
        "previewUrl": "/api/photos/preview/2024/01/15/uuid_timestamp.jpg"
      }
    ],
    "total": 100,
    "page": 1,
    "size": 20
  }
}
```

### 6. 文件删除

**请求**

```bash
curl -X DELETE http://localhost:8080/api/photos/2024/01/15/uuid_timestamp.jpg
```

**响应**

```json
{
  "success": true,
  "message": "文件删除成功"
}
```

### 错误响应格式

所有错误响应遵循统一格式:

```json
{
  "success": false,
  "message": "错误提示信息",
  "errorCode": "ERROR_CODE",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/photos/upload"
}
```

### 错误代码说明

| 错误代码 | HTTP状态码 | 说明 |
|---------|-----------|------|
| FILE_EMPTY | 400 | 文件为空 |
| FILE_TOO_LARGE | 413 | 文件过大 |
| INVALID_FILE_TYPE | 400 | 不支持的文件类型 |
| INVALID_FILE_NAME | 400 | 非法文件名 |
| FILE_TYPE_MISMATCH | 400 | 文件类型伪装 |
| FILE_NOT_FOUND | 404 | 文件不存在 |
| STORAGE_ERROR | 500 | 存储失败 |
| STORAGE_FULL | 507 | 存储空间不足 |

## 配置说明

### 核心配置项

| 配置项 | 默认值 | 说明 |
|-------|-------|------|
| server.port | 8080 | 服务端口 |
| file.upload.path | ./uploads | 文件存储路径 |
| file.upload.max-size | 10485760 | 最大文件大小(字节) |
| file.upload.allowed-types | jpg,jpeg,png,gif,bmp,webp | 允许的文件类型 |
| file.security.check-magic-number | true | 是否启用魔数验证 |
| file.security.enable-referer-check | false | 是否启用防盗链 |

### 多环境配置

- `application.yml`: 主配置文件
- `application-dev.yml`: 开发环境配置
- `application-prod.yml`: 生产环境配置

## 测试

### 运行单元测试

```bash
mvn test
```

### 运行集成测试

```bash
mvn verify
```

### 测试覆盖率

```bash
mvn clean test jacoco:report
```

## 项目结构

```
photo-upload-system/
├── src/
│   ├── main/
│   │   ├── java/com/photo/system/
│   │   │   ├── controller/          # 控制层
│   │   │   │   └── PhotoController.java
│   │   │   ├── service/              # 业务层
│   │   │   │   ├── PhotoService.java
│   │   │   │   └── FileStorageService.java
│   │   │   ├── validator/            # 验证器
│   │   │   │   └── FileValidator.java
│   │   │   ├── util/                 # 工具类
│   │   │   │   ├── FileNameGenerator.java
│   │   │   │   └── FileTypeDetector.java
│   │   │   ├── config/               # 配置类
│   │   │   │   └── FileStorageConfig.java
│   │   │   ├── dto/                  # 数据传输对象
│   │   │   │   ├── UploadResponse.java
│   │   │   │   ├── ApiResponse.java
│   │   │   │   └── FileListResponse.java
│   │   │   ├── exception/            # 异常处理
│   │   │   │   ├── FileStorageException.java
│   │   │   │   ├── InvalidFileException.java
│   │   │   │   ├── FileNotFoundException.java
│   │   │   │   ├── StorageFullException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   └── PhotoApplication.java # 启动类
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       └── application-prod.yml
│   └── test/                         # 测试代码
│       └── java/com/photo/system/
│           ├── controller/
│           │   └── PhotoControllerTest.java
│           └── service/
│               ├── PhotoServiceTest.java
│               └── FileStorageServiceTest.java
├── uploads/                          # 文件上传目录
├── pom.xml                           # Maven配置
├── README.md                         # 项目文档
└── project_run.json                  # 运行配置
```

## 常见问题

### 1. 文件上传失败,提示"文件过大"

**原因**: 文件大小超过配置的限制

**解决方法**: 修改 `application.yml` 中的配置:

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 20MB  # 增加到20MB
      max-request-size: 100MB  # 增加请求大小限制
```

### 2. 启动时提示"无法创建上传目录"

**原因**: 没有目录写权限或路径不存在

**解决方法**: 
- 检查配置的路径是否正确
- 确保应用有足够的文件系统权限
- 手动创建目录: `mkdir -p ./uploads`

### 3. 文件类型验证失败

**原因**: 文件扩展名与实际类型不符

**解决方法**: 
- 确保上传真实的图片文件
- 不要修改文件扩展名
- 如需关闭魔数检查,设置: `file.security.check-magic-number: false`

### 4. 下载文件时出现404

**原因**: 文件路径包含特殊字符或文件不存在

**解决方法**:
- 使用文件列表API获取正确的文件名
- 检查文件是否真实存在于存储目录
- 确保文件名中的路径分隔符正确(使用`/`)

## 性能优化建议

### 生产环境配置

1. **使用绝对路径存储文件**

```yaml
file:
  upload:
    path: /data/uploads  # 使用绝对路径
```

2. **启用JVM优化参数**

```bash
java -Xms512m -Xmx2g -XX:+UseG1GC \
  -jar target/photo-upload-system.jar
```

3. **配置Nginx反向代理**

```nginx
location /api/photos/ {
    proxy_pass http://localhost:8080;
    client_max_body_size 20M;
    proxy_request_buffering off;
}
```

## 扩展功能

系统预留了以下扩展点,可根据需求实现:

- [ ] 云存储支持(阿里云OSS、AWS S3)
- [ ] 图片压缩和缩略图生成
- [ ] 用户认证和权限管理
- [ ] 文件分享功能
- [ ] 图片水印
- [ ] 断点续传支持
- [ ] 文件加密存储

## 许可证

MIT License

## 联系方式

如有问题或建议,请提交Issue或Pull Request。
