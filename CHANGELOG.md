# 更新记录 / Changelog

本文件汇总 GitHub 官方发行记录（日期为北京时间）；各版本的安装包、校验文件和原始说明以 [官方 Releases](https://github.com/monetcarlos2026/MonetSU/releases) 及 [Gitee 发行页](https://gitee.com/monetcarlos/monetsu/releases) 为准

This changelog summarizes official GitHub releases in China Standard Time (UTC+8). For the original release notes and artifacts, follow each release link.

**更新与反馈**：原则上不频繁更新，仅在收到用户反馈的问题、合理建议，或确有必要的安全维护时发布新版本。反馈请注明应用版本、设备型号及系统版本、复现条件和步骤，尽量附带截图、录屏或 Log；分享前请移除配对码、密钥、令牌及个人信息。已处理的公开 Issue 在对应条目中注明编号及提交者

**Maintenance and feedback:** Releases are generally driven by user-reported issues, suggestions or necessary security maintenance, rather than a fixed frequent schedule. Please include app/device/OS versions, reproduction conditions and steps, and screenshots, recordings or logs if available. Remove credentials and personal data before sharing. Resolved public issues are identified by issue number and reporter in the corresponding changelog item.

## 未发布 / Unreleased

尚无新的正式发行记录 / No new official release recorded.

## [56.27.0102](https://github.com/monetcarlos2026/MonetSU/releases/tag/v56.27.0102) — 2026-12-29

### 启动恢复、兼容性与授权

- 修复软重启后系统 Binder 失效导致残留服务阻塞再次启动的问题（[#13](https://github.com/monetcarlos2026/MonetSU/issues/13)，反馈者 [@Xiaoxi1185](https://github.com/Xiaoxi1185)）；手动恢复仅针对已核验的同一服务实例，保留原授权及主动停止规则
- 优化重启后的配对密钥持久化、端口发现及已授权连接恢复，临时网络或密钥读取失败不覆盖原有凭据，不自动授予权限
- 增加华为/荣耀传统 TCP 启动入口，适配没有原生无线调试菜单但支持已开启本机 TCP ADB 的设备；首次由系统 RSA 授权确认，拒绝免认证连接，不自动开放端口
- 增加可选无障碍辅助配对，默认关闭；仅在用户主动发起的一次性系统配对会话读取本机六位配对码，保留手动配对，详见 [启动恢复说明](docs/startup-recovery.md)
- 修复独立闪退日志页状态栏遮挡标题的问题，保留独立诊断进程与底部固定操作
- Dhizuku 兼容授权新增「始终允许」，由用户明确选择，且可在设备所有者页单独撤销；维持原有系统角色、调用身份及功能范围检查
- 修复终端快捷命令横向滑动回弹和点击填入命令的问题；填入不自动执行，运行仍需用户操作
- 根据用户反馈，在所有语言中调整性别个性化为男性、女性和不设置（不属于性别选项），旧的其他选项按未设置处理
- 延续 54.27.0102 的设备渲染规则、Android 12 起的最低支持范围及原签名发行策略

验证：52 项 JVM、7 项 Python 及原生 C++ 回归测试通过，Android Debug 和 Release 构建成功，Lint 无未过滤错误，保留 878 项历史翻译基线；华为/荣耀首次 RSA 授权、软重启及受影响设备上的完整运行仍需各机型真机复测

Startup and authorization recovery: retire stale framework Binder processes safely, preserve ADB keys across transient failures, support explicitly authorized local legacy TCP on compatible Huawei/HONOR devices, and optionally assist user-initiated wireless pairing (off by default). Fix diagnostic window insets and terminal example scrolling; add explicit per-app persistent Dhizuku consent with revocation. Based on user feedback, gender personalization now provides male, female and not set in all languages; removed legacy values resolve to not set. Actual OEM behavior requires real-device verification.

## [54.27.0102](https://github.com/monetcarlos2026/MonetSU/releases/tag/v54.27.0102) — 2026-12-29

### 安全、兼容与个性化

- 修复独立 ADB 激活在 Android 12/13 的路径 API 兼容问题，保留原有应用签名检查及授权逻辑
- 更新 ADB 证书生成所用加密依赖，保留已有 ADB 密钥、证书身份和配对数据
- 正常玻璃模式保留 vivo/iQOO 专用修复，红米 Note 与努比亚恢复通用正常渲染规则；所有机型仍保留手动兼容模式与通用异常检测
- 简体中文界面的首次设置及性别个性化仅提供女性、男性、未设置选项，其他语言不变，不删除已保存偏好
- 增加证书签名及旧密钥读取的回归测试；保留 Android 12 起的最低支持范围、targetSdk 37 与原签名的发行策略

- Address legacy Android path API compatibility and update cryptographic dependencies without changing the ADB key storage or authorization model. Keep vivo/iQOO-specific optics in normal mode; use the general normal renderer on Redmi Note and Nubia. Compatibility mode remains available on all devices. Simplified Chinese setup and gender personalization show female, male and not set only; other locales and previously stored preferences remain unchanged.

## [54.27.0101](https://github.com/monetcarlos2026/MonetSU/releases/tag/v54.27.0101) — 2026-12-29

### 启动稳定性与诊断

- 修复部分设备打开 MonetSU 后立即闪退：用户日志中的 42 次崩溃均为状态通知前台服务未及时转入前台所致，与液态玻璃渲染无关
- 将常驻服务状态改为普通状态通知，避免前台服务启动超时；默认关闭，用户可在设置中主动启用；通知显示最近确认的状态，管理器运行时随连接变化刷新
- 无线调试局域网权限按需申请，TCP 状态和电池优化查询移至设置及实际操作阶段；读取异常不阻塞首页，服务守护需主动开启
- 桌面长按的崩溃日志入口使用独立诊断进程与原生界面，不依赖液态玻璃或 ADB 初始化，支持查看、刷新、导出和手动分享本应用的崩溃记录
- 保持 targetSdk 37、minSdk 31、原有签名与授权安全检查，不改动正常模式及兼容模式的玻璃效果

验证：14 项 JVM 单元测试通过；原签名 APK 在 Android 17/API 37 模拟器撤销通知权限后连续三次冷启动正常，桌面长按崩溃日志入口正常。受影响真机仍需用户复测

## [54.26.1230](https://github.com/monetcarlos2026/MonetSU/releases/tag/v54.26.1230) — 2026-12-29

> **已知问题 / Known issue**：部分设备打开本版本会立即闪退，用户提供的日志确认异常为 `ForegroundServiceDidNotStartInTimeException`（状态通知服务 ServiceStatusNotification），并非液态玻璃渲染故障。建议升级至 [54.27.0101](https://github.com/monetcarlos2026/MonetSU/releases/tag/v54.27.0101)，无需卸载或清除数据
>
> On affected devices this version may exit immediately because the status notification foreground service fails to enter the foreground in time. Upgrade to 54.27.0101

### 液态玻璃与更新交互

- 采用 44.26.1224 超级莫奈的经典底栏按压折射：上下边缘柔和细线随透镜形变，兼容模式统一应用于所有设备
- vivo/iQOO、努比亚及 Redmi Note 系列正常模式使用该底栏按压效果，保留其他正常模式组件；易发生合成异常的机型保持图标、文字独立清晰绘制并连续染色
- 恢复上述设备白色滑块的轻柔阴影，不重新启用容易产生灰块的反向裁切阴影
- 检测到新版本后，下载更新、打开发布页和关闭操作固定在弹窗底部，更新日志独立滚动
- 保留启动崩溃自动兼容恢复、滑块防误触全屏返回等上一版本改进

验证：12 项 JVM 单元测试通过；原签名迭代测试包已覆盖安装到 vivo X300（Android 17）和小米 18 Pro（Android 17），由用户检查实际界面；努比亚、Redmi Note 及更多 vivo/iQOO 机型的 GPU 表现仍需真机验证，Redmi Note 10 Pro 原闪退原因待实际日志确认

## [52.26.1230](https://github.com/monetcarlos2026/MonetSU/releases/tag/v52.26.1230) — 2026-12-28

### 液态玻璃正常模式与启动恢复

- 扩大 vivo/iQOO 的稳定光学路径：不再仅依赖单一机型组合；正常模式仍保留液态玻璃、控件形态和跟手动画
- 针对正向按钮矩形灰块、弹窗灰边和底栏黑块，调整圆角裁切、外部阴影、单层折射与混色；受影响品牌使用 SDR 高光合成，保留相关设置，其他设备不受此规则影响
- 启动阶段确认发生 Java 或原生进程崩溃时，下次启动自动切换玻璃兼容模式；正常退出、系统回收或用户强停不触发。可在外观设置恢复自动检测
- 将滑块调整区域及其他可拖动控件排除于全屏返回手势，避免拖动时误返回

验证：9 项实际 JVM 单元测试通过；Android 17 模拟器模拟 vivo/iQOO 判定条件，正常模式首页、外观弹窗、双向滑块拖动及模拟启动崩溃后的兼容恢复已验证。正式签名版的 Android 12/API 31 和 Android 17/API 37 模拟器启动均通过；模拟强制停止后重开不会误切兼容模式。真实 vivo/iQOO GPU 渲染尚须受影响设备确认，红米 Note 10 Pro 闪退原因待日志定位

## [52.26.1229](https://github.com/monetcarlos2026/MonetSU/releases/tag/v52.26.1229) — 2026-12-28

### ADB 兼容冻结

- 使用 ADB 时，部分设备不允许直接停用系统应用。确认风险后，如果常规冻结未生效，MonetSU 会尝试暂停应用并强制停止
- 在「已冻结」列表中单独标记兼容冻结的应用。部分后台服务仍可能被唤醒，刷新列表后可查看状态
- 恢复时核对应用身份和暂停标记，保留应用原有的停止状态，避免解除其他工具设置的暂停

### Root 冻结与失败提示

- 完整 Root 模式新增系统应用冻结和恢复的备用方式。开启「降权启动」后仍按 Shell 权限运行
- 批量操作失败时，逐项显示应用名称、包名和失败原因。系统关键组件仍受保护
- 新增提示适配全部 12 种界面语言

### 安装说明

沿用原签名，可直接覆盖安装。更新后请重新启动 MonetSU 服务，让新的冻结逻辑生效。操作系统应用前请备份重要数据

APK SHA-256

`02c1b0296a25a3a732388d2ba9dcb4a5bb4a581b36fdba9e6cc90d7f0cbc21fd`

[本次构建源码](https://github.com/monetcarlos2026/MonetSU/tree/b7f02bee9c24036fef81a5e753ba862d27f9ce2f) · [下载源码 ZIP](https://github.com/monetcarlos2026/MonetSU/archive/b7f02bee9c24036fef81a5e753ba862d27f9ce2f.zip)

## [52.26.1228](https://github.com/monetcarlos2026/MonetSU/releases/tag/v52.26.1228) — 2026-12-28

### 开关与回弹

- 修复关闭开关时白色滑块贴住左侧、遮住轨道边缘的问题。正常模式和兼容模式都保留按压放大和松手回弹
- 优化不同屏幕密度和从右向左布局下的滑块定位，让开关两端的留白更均匀

### 按钮外观

- 将此前在部分 vivo 设备上使用的玻璃按钮效果扩展到其他设备的正常模式，统一按钮高光、边缘和阴影。兼容模式保留经典外观
- 弹窗的「关闭」按钮统一使用高亮色背景和白色文字，背景跟随自定义高亮色

### 安装与校验

沿用原签名，可直接覆盖安装，无需卸载。兼容插件版本保持不变

APK SHA-256

`fe3c753c716ac0c32873f2cc68952cabe5fcc1cb6229aff7d8e168670fb105b3`

[本次构建源码](https://github.com/monetcarlos2026/MonetSU/tree/d52a5d132496403594f209e35f4bc396be32f49f) · [下载源码 ZIP](https://github.com/monetcarlos2026/MonetSU/archive/d52a5d132496403594f209e35f4bc396be32f49f.zip)

## [50.26.1228](https://github.com/monetcarlos2026/MonetSU/releases/tag/v50.26.1228) — 2026-12-28

### 液态玻璃与 HDR

- 优化部分 vivo 设备在正常模式下的玻璃渲染，减少底栏、按钮和滑块按压时发黑、闪烁及边缘出现灰块的问题
- 调整底栏滑块的折射范围，拖动时上下边缘一起变形。开关、滑条和分段控件也改进了按压放大、松手回弹和阴影，减少边缘裁切
- 修复部分设备在正常模式下调节「液态玻璃」浓度看不到变化的问题
- 修复开启 HDR 后按钮圆角漏光，以及顶栏上下高光亮度接近 0% 时的跳变

### 搜索与切页

- 设置页按需加载可见分组，减少从首页切换到设置时的卡顿
- 将无障碍管理器、暂停 USB 调试和暂停开发者选项的搜索框固定在顶栏，避免键盘弹出时整页上移、搜索框被截断或结果区留白。关闭搜索后回到原来的浏览位置

### 冻结系统应用

- 部分原先无法冻结的系统应用现可在阅读并同意风险提示后，再次确认冻结。授权仅对本次列出的应用有效
- 保留对默认桌面、输入法及关键系统组件的保护。执行前会重新核对应用身份和保护状态
- 冻结系统应用可能导致功能异常甚至无法启动，请先备份重要数据

### 安装与校验

使用原签名，可直接覆盖安装。若升级后仍在使用旧版服务，请按原启动方式重启 MonetSU 服务。兼容插件版本保持不变

APK SHA-256

`194de0e4a97ee70d9c7b790124ad75199ce30a3d36af7d99b32326502070d650`

[本次构建源码](https://github.com/monetcarlos2026/MonetSU/tree/cedee134d41e29b7eccd60e1a0a7f3c265cec976) · [下载源码 ZIP](https://github.com/monetcarlos2026/MonetSU/archive/cedee134d41e29b7eccd60e1a0a7f3c265cec976.zip)

## [48.26.1228](https://github.com/monetcarlos2026/MonetSU/releases/tag/v48.26.1228) — 2026-12-28

### 液态玻璃与显示兼容

- 更新液态玻璃界面，优化搜索框展开动画、按钮按压时的跟手反光和滑条拖动效果
- 固定顶栏，内容滚动到顶栏和底栏下方时逐渐模糊。弹窗统一居中，长内容可独立滚动，底部操作按钮保持可见。优化弹窗和 ADB 插件详情的打开动画
- 首次安装或更新后，「个性化设置」会根据检测结果预选显示模式。手动选择后会记住偏好，也可在「设置 → 外观」恢复启动时自动检测
- 如果按压底栏、滑块时闪黑，或弹窗和按钮出现灰边，可在「设置 → 外观」开启「玻璃兼容模式」。兼容模式沿用 46.26.1227 的经典外观，保留液态玻璃折射效果

### 外观与 HDR

- 支持应用内字体加粗，说明文字统一为 14sp。界面高亮色与滑条、开关颜色可分开设置
- 新增独立的「HDR 设置」页面，可分别调节按钮、顶栏、顶栏上下高光、底栏和白色滑块亮度。调节底栏亮度时会临时显示预览
- HDR 滑块和 HDR 选项背景默认开启，保留已有设置。实际效果取决于设备和系统支持

### 手势与导航

- 「手势设置」集中管理摇一摇指南和预测性返回。页内右滑始终可用。在支持返回进度的 Android 14 及以上设备上，从左右边缘滑动都能预览上一页，取消手势后保留列表位置
- 预测性返回开关默认关闭，使用 MonetSU 动画。开启后，从子页面返回时使用系统动画
- 「始终展开底栏」移入「底栏显示」，可与底栏页面一起设置

### 应用管理与调试

- 首页新增「调试状态」，可查看 USB 调试、无线调试、外部 ADB 连接、MonetSU 服务连接、启动方式及端口。系统未提供的信息显示为「无法确认」
- 修复部分设备重装后无法读取应用列表的问题。优化授权开关动画和系统权限详情转场，应用列表加载提示改为居中显示
- 完善 12 种界面语言，在「关于 MonetSU」中增加 Gitee 仓库入口。兼容插件版本保持不变

### 安装与校验

已安装 48.26.1228 的用户可直接下载本页 APK 覆盖安装，无需卸载。同版本不会重复提示更新。若应用列表仍为空，请按原启动方式重启 MonetSU 服务

APK SHA-256

`9b237947c254edeceb788a59ba31fb33d568f355b462be412a2102ca90358bba`

[本次构建源码](https://github.com/monetcarlos2026/MonetSU/tree/2b434ef99145cf9ac728eb1c18599a256e051c93) · [下载源码 ZIP](https://github.com/monetcarlos2026/MonetSU/archive/2b434ef99145cf9ac728eb1c18599a256e051c93.zip)

## [46.26.1227](https://github.com/monetcarlos2026/MonetSU/releases/tag/v46.26.1227) — 2026-12-27

- 优化无线调试与离线启动流程，修复停止服务后再次启动可能失败的问题
- 完善已授权本机 ADB TCP 连接检测、开机启动和进程守护设置
- 增加厂商自启动引导、电池优化豁免及启动时保持屏幕常亮选项
- 增加 Android 17 本地网络访问权限请求，优化权限状态提示
- 修复身份验证异常时可能无法正常进入应用的问题
- 增加插件访问模式、自定义权限及操作确认设置
- 重做系统日志页面，支持搜索、筛选、录制、快照和日志导出
- 首页新增 Wi-Fi 热点共享状态检测及系统热点设置入口
- 增加华为非纯血鸿蒙兼容启动引导，需已有 ADB 授权
- 完善主流品牌自启动引导，适配更多设备并提供手动设置入口
- 设置页新增快速搜索，统一应用内搜索栏风格
- 优化弹窗布局，固定标题与底部操作按钮，内容独立滚动
- 新增日语、韩语、维吾尔语和印地语，完善全部 12 种界面语言

离线启动需先完成一次授权启动；设备重启、系统策略限制或授权撤销后可能需要重新授权。热点共享能力和开机启动效果因系统及厂商 ROM 而异，请以设备实际状态为准

## [44.26.1224](https://github.com/monetcarlos2026/MonetSU/releases/tag/v44.26.1224) — 2026-12-24

- 修复弹窗显示及退出动画中四角短暂出现矩形暗边的问题，保留原有圆角和尺寸

- 增加设备所有者解除入口、状态验证与卸载引导
- 优化 Root 启动授权检测，默认开启服务停止通知和常驻服务状态
- 增加无障碍管理器搜索、服务状态监控及开机恢复选项；在系统允许的情况下支持已授权 ADB 和 Root 操作
- 增加调试设置、恢复时刷新状态和已适配应用的独立 ADB 激活选项
- 优化兼容插件安装与授权诊断、列表按压反馈和液态玻璃底栏折射
- 优化本次开机内已准备好的离线启动方式，增加可选 TCP 模式、固定及随机端口设置
- 完善八种语言资源，更新版本号

TCP 模式默认关闭，必须通过已有密钥认证才能使用；部分 ROM 或独立工具建立的端口不能复用，验证失败时不会接管端口。非 TLS 监听可能暴露于网络，建议优先使用原离线启动方式

## [42.26.1224](https://github.com/monetcarlos2026/MonetSU/releases/tag/v42.26.1224) — 2026-12-23

- 修复覆盖更新后残留的旧服务导致启动超时的问题
- 修复部分设备的弹窗背景透字，为授权弹窗和应用内弹窗补充模糊与纯色回退
- 设置新增高亮色自定义、摇一摇查看当前页面指南和系统身份验证
- 新增可选的常驻服务状态通知，服务启动或停止时均可显示
- 应用防火墙和应用系统权限支持查看并筛选系统应用
- 新增 Dhizuku 兼容组件，在 Android 所有者模式下可为经确认的应用提供隐藏、暂停和恢复功能
- 自动化页支持复制服务操作、广播配置及 Shell / Termux 命令
- 新增系统工具，集中提供电池设置、受支持应用的激活、旧版 APK 安装和重启到 Recovery

原作者 MonetCarlos · [官方源码与版本标签](https://github.com/monetcarlos2026/MonetSU/tree/v42.26.1224)

## [40.26.1224](https://github.com/monetcarlos2026/MonetSU/releases/tag/v40.26.1224) — 2026-12-23

- 统一应用授权、冻结应用、应用防火墙和应用系统权限的液态玻璃搜索框，支持清空搜索
- 左上角返回按钮支持 HDR 高光，「HDR 选项背景」默认开启，保留用户已保存的设置
- 首页显示服务 PID 和 UID，并从首次安装起统计使用天数
- 应用列表增加加载反馈，分段栏支持滑动切换
- 改善弹窗描边、输入框对比度和运行日志排版，日志顶部增加滚动渐变
- 设置增加备份与恢复入口，支持 ZIP 导入和导出
- 补充无线调试配对指南、藏语界面和 Scene Next 1 独立 ADB 兼容

[官方源码与版本标签](https://github.com/monetcarlos2026/MonetSU/tree/v40.26.1224)

## [28.0.0](https://github.com/monetcarlos2026/MonetSU/releases/tag/v28.0.0) — 2026-12-22

- 新增 ADB 插件和终端页面，可在底栏切换。支持批量导入 ZIP、查看作者和版本、预览代码，以及手动启动、停止和卸载插件
- 新增冻结应用，可按应用类型与冻结状态筛选，支持批量冻结和恢复。冻结前需要确认，刷新按钮与应用授权页统一
- 新增 Shizuku 兼容插件和授权诊断。独立 ADB 服务运行中的应用会显示在「已授权」筛选中
- 优化首次无线配对后的连接及重启后的服务恢复，掉线自动恢复默认开启
- 新增底栏显示设置、清除缓存及缓存大小。首页显示设备厂商、使用天数和完整的 Shizuku API 版本，使用天数从首次打开的第 1 天起算
- 改进桌面长按快捷入口、自定义图标添加流程和二级页面返回按钮的玻璃与 HDR 样式，补齐七种语言文案

- 首页签名安全状态使用绿色，第三方签名状态使用橙色

## [27.1.4](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.1.4) — 2026-12-22

- 设置页新增「ADB 命令激活」，支持按包名启动已适配应用的独立 ADB 服务
- 应用授权页的「尝试授权」会先检查兼容授权，再尝试独立 ADB 启动。已适配 Scene 和黑阈，并支持一份已实机验证的 Scene 9.4.18 Alpha 测试版
- 运行独立 ADB 服务的应用会显示在默认的「支持授权」列表。长按后可选择停止服务或保持运行
- 新增界面文案已适配现有七种语言

## [27.1.2](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.1.2) — 2026-12-21

- 应用授权页默认显示兼容应用，也可查看全部应用或系统应用。应用范围合并为一行，授权状态筛选移至统计旁
- 未识别为兼容的应用新增「尝试授权」。点击后重新检查兼容性，无法授权时说明原因
- 长按兼容应用可管理授权。接入 MonetSU 与 Shizuku 接口的应用可共用一次 MonetSU 授权
- 实时运行日志页的返回按钮与其他二级页面统一
- 新增界面文案已适配现有七种语言

## [27.1.0](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.1.0) — 2026-12-21

- 修复 UserService 启动时应用和进程信息缺失的问题，改善 GKD 等应用通过 Shizuku 接口绑定服务的兼容性
- 已在 Android 17 模拟器上验证 Shizuku SDK 客户端授权、绑定回调和 Shell 运行身份

## [27.0.8](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.0.8) — 2026-12-21

- 修复 GitHub 和 Gitee 更新检测，接口限流时可通过官方发行页继续查找更新
- 按服务端返回的重试时间暂停接口请求，避免重复触发限流
- 检测到可下载更新后，可直接下载 APK 或打开对应发行页
- 能区分已是最新版本与新版 APK 暂不可下载，并适配七种界面语言

## [27.0.7](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.0.7) — 2026-12-21

- 应用授权页支持状态筛选、临时授权标记和批量撤销，刷新旁的按钮进入多选
- 改善设置弹窗与返回手势，新增 HDR 高光和选项背景开关
- 新增应用图标样式，相册图片可用作桌面快捷方式
- 新增日志级别筛选、保留期限和开机启动模式，修复开启开机广播后系统未注册接收器的问题
- 设置可选 Root 启动后降权、ADB 服务恢复及从最近任务隐藏
- 无线调试支持自动发现和手动填写系统提供的安全连接端口
- 支持在 GitHub 与 Gitee 间切换更新渠道，可手动检查或关闭自动检查
- 更新七种界面语言

[Gitee 发行版](https://gitee.com/monetcarlos/monetsu/releases/tag/v27.0.7)

## [27.0.5](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.0.5) — 2026-12-21

- 新增离线启动。通过无线调试成功启动一次后，本次开机期间即使断开 Wi-Fi，也可以在首页点「离线启动」重新启动服务。手机重启或更新 MonetSU 后，请再用无线调试启动一次
- 改进开机自动启动。无线方式会在首次解锁后等待连接 Wi-Fi。可在设置中开启掉线自动恢复，服务意外停止后会有限次重试
- 启动、配对和恢复诊断可离线查看和导出
- 为闪退日志、运行日志等二级页面加入滑入过渡和跟手返回。修复弹窗从左右边缘快速滑动返回时闪回的问题，并为滚动区域加上渐变模糊过渡
- 新功能、提示和启动诊断已适配简体中文、繁體中文、English、Türkçe、العربية、Bahasa Indonesia 和 Русский

支持 Android 12 及以上版本，可覆盖安装同一签名的旧版本。升级后请重新启动服务。如使用电脑启动，请从新版应用重新复制启动命令

## [27.0.2](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.0.2) — 2026-12-21

- 为超级莫奈新增独立的 MonetSU 连接，支持 MonetSU 和 Shizuku 同时运行，并分别管理授权
- 保留现有 Shizuku API 客户端的连接兼容性。未接入独立连接的第三方客户端建议只运行一个服务

超级莫奈 2.2.44 已支持这项功能。MonetSU 适用于 Android 12 及以上，可覆盖安装同一签名的旧版。升级后请重新启动服务。使用电脑启动时，请从新版应用重新复制启动命令

## [27.0.0](https://github.com/monetcarlos2026/MonetSU/releases/tag/v27.0.0) — 2026-12-21

- 服务启动后，首页的无线调试卡收为「启动方式」。在此入口可打开无线配对、重新启动、电脑 ADB 和 Root 启动
- 首页在服务启动前后均显示应用版本、Android 版本、运行模式、Shizuku 兼容 API 和签名状态。第三方签名版本会显示安全提示
- 实时运行日志和闪退日志支持清除及导出 TXT，闪退日志也支持分享
- 应用授权页简化了「服务未启动」提示
- 已检查简体中文、繁體中文、English、Türkçe、العربية、Bahasa Indonesia 和 Русский 七种界面的新增文案

下载 `MonetSU-27.0.0.apk` 安装。可用同页的 `MonetSU-27.0.0.sha256` 核对文件完整性
