# JavaFX 桌面学籍管理系统

一个基于 JavaFX + MySQL 的桌面端学籍管理系统，采用现代化 UI 设计，支持学生信息管理、班级管理、学院管理、Excel 导入导出、操作日志记录等功能。

## 功能特性

### 1. 账号权限模块
- 用户注册与登录
- 密码 MD5 加密存储
- 登录状态会话管理
- 退出登录功能

### 2. 首页仪表盘
- 统计数据看板（总学生数、总班级数、总学院数、今日新增）
- 快速搜索（按学号查询）
- 最近操作日志展示
- 批量操作入口（导入/导出 Excel）

### 3. 学生管理
- 分页展示学生列表（支持 20/50/100 条每页）
- 多条件搜索（学号、姓名、学院、班级、性别）
- 新增/编辑/删除学生信息
- 学号、身份证号唯一性校验
- Excel 批量导入（支持数据预览和异常提示）
- Excel 批量导出（按筛选条件导出）

### 4. 班级管理
- 班级列表展示（含人数、男女比例统计）
- 新增/编辑/删除班级
- 按学院、年级筛选
- 删除保护（有学生的班级禁止删除）

### 5. 学院管理
- 学院列表展示（含班级数、学生数统计）
- 新增/编辑/删除学院
- 删除保护（有班级的学院禁止删除）

### 6. 操作日志
- 完整记录所有数据变更操作
- 按操作类型筛选
- 分页浏览历史记录

## 技术栈

### 前端桌面 UI
- **JavaFX 17.0.2 LTS** - 桌面 UI 框架
- **FXML** - 界面布局文件
- **CSS** - 样式美化

### 后端数据层
- **MySQL 8.0** - 关系型数据库
- **JDBC** - 数据库连接
- **HikariCP 5.0.1** - 数据库连接池

### 辅助工具
- **Apache POI 5.2.3** - Excel 读写
- **FastJSON2 2.0.32** - JSON 解析
- **Logback 1.4.8 + SLF4J 2.0.7** - 日志框架
- **JUnit 4.13.2** - 单元测试

### 构建工具
- **Gradle 7.x** - 项目构建与依赖管理

## 环境要求

- JDK 17 或更高版本
- MySQL 8.0 或更高版本
- Gradle 7.x（可选，使用 Gradle Wrapper 可跳过）

## 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/whydhlmms/student-manage-system.git
cd student-manage-system
```

### 2. 配置数据库

#### 创建数据库

```sql
CREATE DATABASE student_manage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### 执行建表脚本

```bash
mysql -u root -p student_manage < sql/schema.sql
```

#### 导入初始化数据

```bash
mysql -u root -p student_manage < sql/data.sql
```

### 3. 修改数据库配置

编辑 `src/main/java/com/student/util/DBUtil.java` 文件，修改数据库连接信息：

```java
private static final String URL = "jdbc:mysql://localhost:3306/student_manage?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
private static final String USERNAME = "root";
private static final String PASSWORD = "your_password";
```

### 4. 运行项目

#### 使用 Gradle 运行

```bash
./gradlew run
```

#### 使用 IDE 运行

1. 用 IntelliJ IDEA 打开项目
2. 等待 Gradle 依赖下载完成
3. 找到 `Main.java` 类，右键运行

### 5. 默认账号

- **账号**：admin
- **密码**：admin123

## 项目结构

```
student-manage-system/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── student/
│       │           ├── Main.java              # 主入口类
│       │           ├── model/                 # 实体类层
│       │           │   ├── Admin.java
│       │           │   ├── College.java
│       │           │   ├── ClassInfo.java
│       │           │   ├── Student.java
│       │           │   └── OperationLog.java
│       │           ├── dao/                   # 数据访问层
│       │           │   ├── AdminDao.java
│       │           │   ├── CollegeDao.java
│       │           │   ├── ClassInfoDao.java
│       │           │   ├── StudentDao.java
│       │           │   └── OperationLogDao.java
│       │           ├── service/               # 业务逻辑层
│       │           │   ├── AdminService.java
│       │           │   ├── CollegeService.java
│       │           │   ├── ClassInfoService.java
│       │           │   ├── StudentService.java
│       │           │   └── OperationLogService.java
│       │           ├── controller/            # 控制层
│       │           │   ├── LoginController.java
│       │           │   ├── RegisterController.java
│       │           │   ├── MainController.java
│       │           │   ├── DashboardController.java
│       │           │   ├── StudentController.java
│       │           │   ├── ClassController.java
│       │           │   ├── CollegeController.java
│       │           │   └── LogController.java
│       │           └── util/                  # 工具类
│       │               ├── DBUtil.java
│       │               ├── ExcelUtil.java
│       │               ├── AlertUtil.java
│       │               ├── MD5Util.java
│       │               ├── StageManager.java
│       │               └── SessionManager.java
│       └── resources/
│           ├── fxml/                          # FXML 页面文件
│           │   ├── login.fxml
│           │   ├── register.fxml
│           │   ├── main.fxml
│           │   ├── dashboard.fxml
│           │   ├── student.fxml
│           │   ├── class.fxml
│           │   ├── college.fxml
│           │   └── log.fxml
│           ├── css/                           # 样式文件
│           │   └── style.css
│           └── images/                        # 图片资源
│               ├── logo.png
│               └── avatar.png
├── sql/                                       # SQL 脚本
│   ├── schema.sql                             # 建表脚本
│   └── data.sql                               # 初始化数据
├── build.gradle                               # Gradle 配置
└── README.md
```

## 数据库设计

### 数据表

1. **admin** - 管理员账号表
2. **college** - 学院表
3. **class_info** - 班级表
4. **student** - 学生表
5. **operation_log** - 操作日志表

### 学号命名规则

8 位学号 = 入学年份(4位) + 专业代码(2位) + 学生序号(2位)

专业代码对照表：
- 01 - 计算机科学与技术
- 02 - 软件工程
- 03 - 网络空间安全
- 04 - 汉语言文学
- 05 - 数学与应用数学
- 06 - 英语
- 07 - 工商管理

示例：
- `20240101` - 2024级计算机科学与技术专业第1号
- `20240215` - 2024级软件工程专业第15号

## UI 设计

- 设计风格：现代简约、扁平化、卡片式
- 主色调：#1890ff（蓝色）
- 参考风格：React Beats / Ant Design
- 窗口大小：1280×800（最小），支持最大化
- 布局：左侧导航栏 + 顶部标题栏 + 右侧主内容区

## 打包部署

### 打包为可执行 JAR

```bash
./gradlew jar
```

### 使用 jpackage 打包为 Windows exe

```bash
./gradlew jpackage
```

## 常见问题

### 1. 数据库连接失败

请检查：
- MySQL 服务是否启动
- 数据库地址、端口、用户名、密码是否正确
- 数据库 `student_manage` 是否已创建

### 2. JavaFX 运行报错

请确保：
- JDK 版本为 17 或更高
- Gradle 已正确配置 JavaFX 插件
- 使用 `./gradlew run` 命令运行

### 3. Excel 导入失败

请检查：
- Excel 文件格式是否正确（.xlsx 或 .xls）
- 表头是否与模板一致
- 学号、身份证号是否有重复

## 更新日志

### v1.0.0
- 初始版本发布
- 实现学生管理、班级管理、学院管理核心功能
- 支持 Excel 导入导出
- 支持操作日志记录
- 现代化 UI 设计

## 许可证

MIT License
