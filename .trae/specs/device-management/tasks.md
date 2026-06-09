# 设备管理应用 - 实施计划（分解与优先级任务列表）

## [x] Task 1: 添加依赖库与项目配置
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 在 `libs.versions.toml` 中添加 Room、Coil、Navigation Compose 等依赖
  - 在 `build.gradle.kts` (app) 中应用 Room 插件、配置 ksp
  - 更新 compileOptions 为 Java 17（Room 需要）
  - 添加拍照和文件访问权限到 AndroidManifest
- **Acceptance Criteria Addressed**: [AC-11]
- **Test Requirements**:
  - `programmatic` TR-1.1: 项目可以正常编译通过
  - `programmatic` TR-1.2: 所有依赖库正确引入
- **Notes**: 使用 Kotlin Symbol Processing (KSP) 处理 Room 注解

## [x] Task 2: 创建设备数据实体 (Entity)
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 创建 `Device` 数据类，包含所有必要字段
  - 字段：id (主键自增), name, code, purchaseDate, scrapYears, user, inDate, outDate, imagePath, remark
  - 使用 Room 注解标记实体、主键、列名
  - 添加日期类型转换器
- **Acceptance Criteria Addressed**: [AC-3, AC-11]
- **Test Requirements**:
  - `programmatic` TR-2.1: Device 实体类包含所有必需字段
  - `programmatic` TR-2.2: Room 注解正确配置
- **Notes**: 日期使用 Long 类型存储时间戳

## [x] Task 3: 创建 Room 数据库与 DAO
- **Priority**: P0
- **Depends On**: Task 2
- **Description**: 
  - 创建 `DeviceDao` 接口，定义增删改查方法
  - 创建 `AppDatabase` 抽象类，继承 RoomDatabase
  - 创建 Database 单例管理类
  - 包含查询所有设备、根据 ID 查询、插入、更新、删除等方法
- **Acceptance Criteria Addressed**: [AC-1, AC-2, AC-3, AC-4, AC-5, AC-11]
- **Test Requirements**:
  - `programmatic` TR-3.1: DAO 包含完整的 CRUD 方法
  - `programmatic` TR-3.2: 数据库单例可正常获取
  - `programmatic` TR-3.3: 可以插入和查询设备数据
- **Notes**: 使用协程挂起函数处理数据库操作

## [x] Task 4: 创建 Repository 层
- **Priority**: P0
- **Depends On**: Task 3
- **Description**: 
  - 创建 `DeviceRepository` 类
  - 封装 DAO 操作，提供业务逻辑接口
  - 提供识别码生成和唯一性校验逻辑
- **Acceptance Criteria Addressed**: [AC-3]
- **Test Requirements**:
  - `programmatic` TR-4.1: Repository 封装了所有数据库操作
  - `programmatic` TR-4.2: 识别码生成方法返回 TSG + 8 位随机字符
  - `programmatic` TR-4.3: 识别码唯一性校验正常工作
- **Notes**: 识别码生成使用大写字母和数字组合

## [x] Task 5: 创建识别码生成工具类
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 创建 `CodeGenerator` 工具类
  - 实现生成 TSG 前缀 + 8 位随机字母数字的方法
  - 随机字符包含大写字母 A-Z 和数字 0-9
- **Acceptance Criteria Addressed**: [AC-3]
- **Test Requirements**:
  - `programmatic` TR-5.1: 生成的识别码以 "TSG" 开头
  - `programmatic` TR-5.2: 识别码总长度为 11 位（3 前缀 + 8 随机）
  - `programmatic` TR-5.3: 随机部分只包含大写字母和数字
- **Notes**: 可编写单元测试验证生成逻辑

## [x] Task 6: 创建 ViewModel 层
- **Priority**: P0
- **Depends On**: Task 4
- **Description**: 
  - 创建 `DeviceListViewModel`，管理设备列表数据
  - 创建 `DeviceDetailViewModel`，管理设备详情数据
  - 创建 `DeviceEditViewModel`，管理新增/编辑表单数据
  - 使用 StateFlow 管理 UI 状态
- **Acceptance Criteria Addressed**: [AC-1, AC-2, AC-4, AC-5, AC-6, AC-10]
- **Test Requirements**:
  - `programmatic` TR-6.1: ViewModel 正确加载和管理设备数据
  - `programmatic` TR-6.2: 表单数据校验逻辑正确
  - `programmatic` TR-6.3: ViewModel 生命周期正确
- **Notes**: 使用 viewModelScope 管理协程

## [x] Task 7: 配置应用导航
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 配置 Navigation Compose
  - 定义路由：设备列表、设备详情、新增设备、编辑设备
  - 创建 NavHost 和导航控制器
  - 实现页面间参数传递（设备 ID）
- **Acceptance Criteria Addressed**: [AC-1, AC-2, AC-4, AC-5, AC-6]
- **Test Requirements**:
  - `programmatic` TR-7.1: 可以从列表导航到详情页
  - `programmatic` TR-7.2: 可以从列表导航到新增页
  - `programmatic` TR-7.3: 可以从详情页导航到编辑页
  - `programmatic` TR-7.4: 页面间可以正常回退
- **Notes**: 使用 sealed class 定义路由

## [x] Task 8: 创建设备列表页面
- **Priority**: P0
- **Depends On**: Task 6, Task 7
- **Description**: 
  - 使用 LazyColumn 实现设备列表
  - 每个列表项显示：设备名称、识别码、使用人、状态标签
  - 添加浮动操作按钮（FAB）用于新增设备
  - 空状态提示
  - 下拉刷新
- **Acceptance Criteria Addressed**: [AC-1, AC-10, AC-12]
- **Test Requirements**:
  - `programmatic` TR-8.1: 列表正确显示设备数据
  - `programmatic` TR-8.2: 点击列表项可以进入详情页
  - `programmatic` TR-8.3: 点击 FAB 可以进入新增页
  - `human-judgement` TR-8.4: 列表 UI 符合 Material 3 设计规范
- **Notes**: 使用 Coil 加载列表缩略图（可选）

## [x] Task 9: 创建设备详情页面
- **Priority**: P0
- **Depends On**: Task 6, Task 7
- **Description**: 
  - 显示设备的所有字段信息
  - 显示设备图片（可点击放大查看）
  - 识别码可点击复制到剪贴板
  - 添加编辑和删除操作按钮
  - 删除操作带确认对话框
- **Acceptance Criteria Addressed**: [AC-5, AC-6, AC-7, AC-12]
- **Test Requirements**:
  - `programmatic` TR-9.1: 详情页正确显示所有字段
  - `programmatic` TR-9.2: 点击识别码可以复制到剪贴板
  - `programmatic` TR-9.3: 点击编辑按钮可以进入编辑页
  - `programmatic` TR-9.4: 点击删除按钮弹出确认对话框
  - `human-judgement` TR-9.5: 详情页 UI 符合 Material 3 设计规范
- **Notes**: 识别码复制后显示 Toast 提示

## [x] Task 10: 创建新增/编辑设备页面
- **Priority**: P0
- **Depends On**: Task 6, Task 7
- **Description**: 
  - 表单包含所有字段：设备名称、识别码（只读，自动生成）、购入日期、报废年限、使用人、入库日期、出库日期、图片、备注
  - 日期选择器组件
  - 表单校验：设备名称必填，报废年限不超过 20 年
  - 保存按钮
- **Acceptance Criteria Addressed**: [AC-2, AC-3, AC-4, AC-9, AC-10, AC-12]
- **Test Requirements**:
  - `programmatic` TR-10.1: 表单包含所有必需字段
  - `programmatic` TR-10.2: 设备名称为空时不能保存
  - `programmatic` TR-10.3: 报废年限超过 20 年时显示错误
  - `programmatic` TR-10.4: 新增时自动生成识别码
  - `programmatic` TR-10.5: 编辑时加载已有数据
  - `human-judgement` TR-10.6: 表单 UI 符合 Material 3 设计规范
- **Notes**: 识别码字段只读，新增时自动生成

## [x] Task 11: 实现图片选择功能
- **Priority**: P1
- **Depends On**: Task 10
- **Description**: 
  - 实现拍照功能（调用系统相机）
  - 实现从相册选择图片功能
  - 将图片保存到应用私有目录
  - 在表单中显示图片预览
  - 支持删除已选图片
- **Acceptance Criteria Addressed**: [AC-8]
- **Test Requirements**:
  - `programmatic` TR-11.1: 可以调用系统相机拍照
  - `programmatic` TR-11.2: 可以从相册选择图片
  - `programmatic` TR-11.3: 图片保存到应用私有目录
  - `programmatic` TR-11.4: 页面显示图片预览
  - `human-judgement` TR-11.5: 图片选择交互流畅
- **Notes**: 使用 FileProvider 共享图片文件

## [x] Task 12: 实现图片详情查看
- **Priority**: P1
- **Depends On**: Task 9
- **Description**: 
  - 在详情页点击图片可以全屏查看
  - 支持双指缩放
  - 支持滑动关闭
- **Acceptance Criteria Addressed**: [AC-6]
- **Test Requirements**:
  - `programmatic` TR-12.1: 点击图片可以全屏查看
  - `human-judgement` TR-12.2: 图片查看交互流畅自然
- **Notes**: 可以使用 Coil 的 ZoomableImage 或自定义实现

## [x] Task 13: 更新应用图标和名称
- **Priority**: P2
- **Depends On**: None
- **Description**: 
  - 更新应用名称为"设备管理"
  - 更新应用图标（可选，使用默认图标也可）
- **Acceptance Criteria Addressed**: [AC-12]
- **Test Requirements**:
  - `programmatic` TR-13.1: 应用名称正确显示
  - `human-judgement` TR-13.2: 应用图标美观
- **Notes**: 更新 strings.xml 中的 app_name

## [x] Task 14: 应用主题与样式优化
- **Priority**: P2
- **Depends On**: Task 8, Task 9, Task 10
- **Description**: 
  - 完善 Material 3 主题配置
  - 统一颜色、字体、间距
  - 添加深色模式支持
  - 优化响应式布局
- **Acceptance Criteria Addressed**: [AC-12]
- **Test Requirements**:
  - `human-judgement` TR-14.1: 界面美观，符合 Material 3 设计
  - `human-judgement` TR-14.2: 深色模式显示正常
- **Notes**: 可以使用动态取色

## [x] Task 15: 单元测试与集成测试
- **Priority**: P2
- **Depends On**: Task 4, Task 5
- **Description**: 
  - 为识别码生成器编写单元测试
  - 为 Room DAO 编写仪器测试
  - 为 ViewModel 编写单元测试
- **Acceptance Criteria Addressed**: [AC-3, AC-11]
- **Test Requirements**:
  - `programmatic` TR-15.1: 单元测试覆盖率 > 60%
  - `programmatic` TR-15.2: 所有测试通过
- **Notes**: 使用 JUnit 和 MockK
