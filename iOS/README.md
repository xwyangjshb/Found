# Found iOS 版本

这是 Found 应用的 iOS 版本，使用 SwiftUI 和 Core Data 构建。

## 功能特性

### 核心功能
- 📱 物品管理：添加、编辑、删除物品
- 📸 相机拍照：支持拍照和从相册选择图片
- 🔍 搜索功能：按名称、描述、位置搜索物品
- 📍 位置管理：为物品分配位置
- ❤️ 收藏功能：标记重要物品
- 📦 归档功能：整理不常用物品

### 技术特性
- SwiftUI 现代化界面
- Core Data 本地数据存储
- 相机和相册集成
- 响应式设计，支持 iPhone 和 iPad
- 暗色模式支持

## 系统要求

- iOS 17.0 或更高版本
- Xcode 15.0 或更高版本
- Swift 5.9 或更高版本

## 项目结构

```
Found/
├── FoundApp.swift          # 应用入口
├── ContentView.swift       # 主界面
├── Persistence.swift       # Core Data 管理
├── DataModel.xcdatamodeld/ # 数据模型
├── Views/                  # 视图文件
│   ├── HomeView.swift      # 首页
│   ├── ItemDetailView.swift # 物品详情
│   ├── AddItemView.swift   # 添加物品
│   └── SearchView.swift    # 搜索页面
├── Utils/                  # 工具类
│   └── ImagePicker.swift   # 相机选择器
└── Assets.xcassets/        # 资源文件
```

## 数据模型

### Item（物品）
- id: UUID
- name: String
- description: String?
- imagePath: String?
- createdAt: Date
- updatedAt: Date
- isFavorite: Bool
- isArchived: Bool
- location: Location?
- tags: [Tag]

### Location（位置）
- id: UUID
- name: String
- description: String?
- items: [Item]

### Tag（标签）
- id: UUID
- name: String
- color: String?
- icon: String?
- category: String?
- items: [Item]

## 安装和运行

1. 确保已安装 Xcode 15.0 或更高版本
2. 打开 `Found.xcodeproj` 文件
3. 选择目标设备或模拟器
4. 点击运行按钮或按 Cmd+R

## 权限说明

应用需要以下权限：
- **相机权限**：用于拍摄物品照片
- **相册权限**：用于从相册选择图片

## 与 Android 版本的对应关系

| Android 组件 | iOS 对应组件 | 说明 |
|-------------|-------------|------|
| Room Database | Core Data | 本地数据存储 |
| Jetpack Compose | SwiftUI | 声明式 UI 框架 |
| ViewModel | ObservableObject | 数据绑定和状态管理 |
| CameraX | UIImagePickerController | 相机功能 |
| Navigation Component | NavigationView | 页面导航 |

## 开发说明

### 添加新功能
1. 在相应的 Views 目录下创建新的 SwiftUI 视图
2. 如需数据模型更改，修改 DataModel.xcdatamodeld
3. 更新 Persistence.swift 中的相关逻辑

### 调试技巧
- 使用 Xcode 的 Core Data 调试工具查看数据
- 利用 SwiftUI 预览功能快速调试界面
- 使用模拟器测试不同设备尺寸

## 已知问题

- 图片存储在应用沙盒中，卸载应用会丢失图片
- 暂不支持云同步功能
- 标签功能尚未完全实现

## 后续计划

- [ ] 完善标签系统
- [ ] 添加数据导入导出功能
- [ ] 支持 iCloud 同步
- [ ] 添加小组件支持
- [ ] 优化性能和内存使用

## 许可证

本项目采用 MIT 许可证。