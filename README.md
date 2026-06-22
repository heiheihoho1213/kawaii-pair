# 萌趣连连看 (Kawaii Match-2 Puzzle with Gravity)

一款采用现代 Jetpack Compose 技术编写、界面精致炫彩的全新卡通连连看手游！游戏将经典的连连看玩法与创新的物理重力机制完美结合，包含“蜡笔小新”、“樱桃小丸子”、“吉伊卡哇”等超高人气萌宠伙伴。游戏提供 50 关富有挑战性的渐进式关卡、3 种难度梯度、限时变幻重力玩法，还配备了角色图鉴册及轻快的声音反馈，带给玩家极致治愈的游戏享受。

---

## 🎨 核心功能介绍

### 1. 经典与冲刺双战斗模式

### 2. 多重力方向动态变换 (Gravity Mechanic)
* 引入新颖的物理消除重力机制。每次消除方块后，全盘方块会根据本关重力配置（如**重力下落**、**浮力升空**、**向左倾斜**、**向右聚拢**或**原处不动**）实时位移并填补空缺，让连连看从平面解谜升级为动态三维空间决策。

### 3. 多功能消除道具与死锁智能检测
* **提示搜索道具:** 自动在复杂棋盘中寻找并高亮推荐可连结组合。
* **全盘随机洗牌:** 打乱棋盘并瞬间重组，解脱当前困局。
* **智能死锁检测:** 如果系统检测到盘面上再无任何可以相连的方块对，会自动触发死锁状态，为您启动无限期免费洗牌，维护连贯快乐的游戏流。

### 4. 萌趣伙伴图鉴册 (Character Companion Index)
* 收录了游戏中出场的所有萌系动漫明星：小新、樱桃、吉伊、哈奇、小白等等。
* 每款角色的经典口头禅和背景介绍一目了然，通关之余可随时翻阅、放松身心！

---

## 🛠️ 技术架构与亮点

1. **Jetpack Compose + Material Design 3:** 
   * UI 完全采用原生响应式库编写。摒弃了陈重的 XML，利用 `Layout` 动态计算各分辨率下完美的适配比例。
   * **几何平衡美学风格 (Geometric Balance UI Style):** 面向现代审美，运用大圆角、微立体悬浮投影、粗边框骨架设计和奶油暖灰配色（Cosmic Slate & Geo Theme），营造出高对比、轻盈温暖、易扫读的绝佳视觉体验。
2. **轻量级状态管理 MVI (ViewModel + StateFlow):**
   * 单一数据源（SSOT）维持关卡状态、卡片连线逻辑、连通路径（折线拐点最多2次检测算法）、定时器以及消除计分反馈。
3. **Room Database 级持久化:**
   * 本地高吞吐量存储引擎：记录用户最佳通关成绩、解锁关卡状态以及最高得分（High Scores），支持进度重置。

---

## 🚀 本地开发与开发期运行

由于本项目是标准的 Android Gradle 结构，请按以下步骤在本地 IDE（建议使用最新版 **Android Studio**）中运行开发：

### 系统依赖准备
* **JDK:** Java 17+ (推荐 JDK 17)
* **Android SDK:** API Level 34+
* **Gradle Wrapper Version:** 8.0 或更高

### 常用构建命令
在项目根目录下通过命令行终端运行 Gradle 指令：

```bash
# 1. 编译并验证项目语法 (AI Studio 极速推荐)
gradle compileDebugJavaWithJavac compileDebugKotlin

# 2. 编译并输出测试用 Debug APK 进行物理机安装
gradle :app:assembleDebug
# 编译完成后生成的 APK 位于: app/build/outputs/apk/debug/app-debug.apk

# 3. 运行项目单元测试与本地测试
gradle :app:testDebugUnitTest
```

---

## 📦 如何打包应用 (Production Packaging)

为了生成能够安装至用户手机及提交到应用市场的正式版包文件，您必须使用带有 **签名 (Signing Certificate)** 保护的构建选项。

### 第一步：生成正式签名 (Sign Key)
未签名的发布包在大多数 Android 设备上由于系统的完整性验证会报错。请使用 `keytool` 工具来生成专属的 `.jks` 密钥库。请打开命令行运行：

```bash
keytool -genkey -v -keystore my-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias my-key-alias
```
*在生成过程中，需要设定口令密码，并记录您设定的：`密钥库密码 (Keystore Password)`、`别名 (Key Alias)` 和 `别名密码 (Alias Password)`。*

### 第二步：在 Gradle 中配置签名
为了安全，建议从环境变量或根目录下的私密配置文件引出签名。请编辑工程配置或在 `app/build.gradle.kts` 中添加以下签名配置：

```kotlin
android {
    // ... 其他基础设置保持原样 ...
    
    signingConfigs {
        create("release") {
            storeFile = file("../my-release-key.jks") // 配置您的密钥库存放位置
            storePassword = System.getenv("RELEASE_STORE_PASSWORD") ?: "您的密码"
            keyAlias = System.getenv("RELEASE_KEY_ALIAS") ?: "my-key-alias"
            keyPassword = System.getenv("RELEASE_KEY_PASSWORD") ?: "您的别名密码"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true // 开启 R8 代码混淆和无用资源缩减，极大压缩体积
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release") // 注入正式版签名
        }
    }
}
```

### 第三步：正式开始构建

在命令行运行根据平台需要选择输出包：
* **生成正式版通用独立安装包 (APK):**
  适用于临时分发给玩家内测或直接挂在官网提供侧载下载。
  ```bash
  gradle :app:assembleRelease
  # 生成路径：app/build/outputs/apk/release/app-release.apk
  ```
* **生成正式版应用束 (AAB - Android App Bundle):**
  **发布到 Google Play 的标配格式。** 谷歌会自动根据不同物理机机型和语言下发精简版子 APK。
  ```bash
  gradle :app:bundleRelease
  # 生成路径：app/build/outputs/bundle/release/app-release.aab
  ```

---

## 🌐 怎样向全球应用市场发布 (Release Guide)

一旦拿到签过名的 APK 或 AAB，即可向各平台或手机厂应用商店提交审查上架。以下是发布到各大主流商店的基本资料准备和提交流程。

### 📋 必备通用审核合规材料册
1. **隐私政策页 URL (Privacy Policy):** 
   * 所有应用商店均强制要求。你需要将您的《隐私政策》部署到公共服务器并在后台填写该地址。本应用不需要任何敏感物理权限（没有位置/通讯录/相机），仅需在政策中声明：**纯本地游戏，不收集任何用户隐私数据**。
2. **应用海报、截图视觉资产:**
   * **手机横展/竖展真机截图:** 需要 3-5 张，展示关卡棋盘面、欢呼胜利、图鉴册的精彩一幕（规格长宽不低于 1080P，16:9 或 9:16，无模拟器边框）。
   * **高分辨率图标 (Hi-res Icon):** 512 x 512，PNG 格式（必须去背景角，商店会自动处理圆角）。
   * **置顶宣传图 (Feature Graphic):** 1024 x 500 宽屏视觉宣发图（Google Play 特殊要求）。

---

### 一、发布至海外 Google Play Store (谷歌市场)
1. **注册开发者账号:**
   * 注册并验证公司或个人的 Google 账号，付费 25 美元注册成立 Google Play 开发者。
2. **创建应用:**
   * 进入 [Google Play Console 控制台](https://play.google.com/console/)，点击 **Create App**。
   * 选择应用类型（游戏 Game、免费 Free）。
3. **完成信息填写清单 (DashBoard-Dashboard Task List):**
   * 必须通过谷歌严苛的核心多项问卷：包括“内容评级(IARC 评级)”、“受众群体(针对儿童还是所有玩家)”、“数据生命周期安全”等。
4. **上传应用束并测试运行:**
   * 首先建议在“内部测试”或“封闭式测试 (Closed Testing)”上传您的 AAB 文件。
   * **注意:** 2023 年起注册的全新个人账号需要维持至少 20 名常驻测试人员进行为期 14 天的连续活跃测试，方可申请面向公开的“生产环境 (Production)”上架。
5. **发布到生产版审核:**
   * 确认并创建正式发布版，添加新变化记录。一律提交人工审核，通常需要 24 小时 - 5 天，初审通过后即可全球开放下载！

---

### 二、发布至国内主流安卓市场 (华米OV/腾讯应用宝)
国内上架需遵守对应的法律合规审计，主打格式通常是 **签名 APK**。

1. **注册/激活开发者联盟账号:**
   * **四大主流渠道:** 华为开发者联盟、OPPO、VIVO、小米开放平台、腾讯应用宝客户端。
   * 需要准备本人真实姓名注册、上传身份证照片进行实名验证，或企业法人营业执照。
2. **必须要准备的合规性材料:**
   * **《计算机软件著作权登记证书》(软著/软著登记号):** 为防止抄袭模仿，国内各手机厂目前均需提供本游戏由国家版权局认证颁发的软著证明方可上架。
   * **ICP 备案 (如有官网联运):** 游戏的官网需要登记有工信部合规备案号。
   * **游戏版号 (如开展付费充值):** 如果你需要在游戏内增加现金商城、钻石直接转账等内购，必须经过国家新闻出版署审批并获得版号（目前本游戏纯免费单机，多半可以申请为“休闲免版号单机绿色首发”）。
3. **防沉迷与实名认证合规集成:**
   * 如果属于企业级商业发售，国内必须集成中宣部防沉迷系统，并在首页加入“网络游戏适龄提示”（如“适龄 8+”）。
4. **包体审计上传:**
   * 登录各手机厂商开发者控制台，上传您的 `my-release.apk`，通过自带的机器毒软扫描后，便会进入人工内容与软著核实审核。通常在 3 个工作日内即可正式落地国内商城。

