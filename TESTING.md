# 构建与测试指南 / Testing

[English](#english) · [贡献指南](CONTRIBUTING.md) · [架构说明](ARCHITECTURE.md)

测试只应在拥有或明确取得合法授权的设备、模拟器和测试环境进行。测试高权限操作前备份数据，优先使用可恢复的测试环境，不在生产设备上验证会破坏数据或系统功能的操作

## 本地构建

按 [README](README.md#构建) 安装 JDK 21、Android SDK 36 和 37.0、Build Tools 36.0.0、NDK 29.0.14206865、CMake 3.31.6，使用仓库的 Gradle Wrapper

```sh
./gradlew --no-daemon :manager:assembleDebug
./gradlew --no-daemon :manager:testDebugUnitTest :server:testDebugUnitTest :api:testDebugUnitTest :server-shared:testDebugUnitTest
```

调试包用于测试，不作为发行包。需要验证正式构建时，单独执行 `./gradlew :manager:assembleRelease`，不得在公开 CI 或非正式环境提供官方签名凭据。没有测试源码的任务可能显示 NO-SOURCE；不能把该结果视作实际功能验证

独立 Lint：`./gradlew :manager:lintDebug :shell:lintDebug :server:lintDebug :server-shared:lintDebug`。新增本机 JVM 客户端授权回归测试使用模拟 Binder 和配置，不调用高权限命令；真实系统权限路径仍需在授权设备验证。实际结果记录见 [兼容性测试记录](docs/compatibility-matrix.md)，供应链检查见 [发行验证](docs/release-verification.md)

## 回归测试矩阵

| 范围 | 建议覆盖 |
| --- | --- |
| Android 与设备 | Android 12/API 31 最低支持版本、近期稳定版及 API 37；实际可用的 Xiaomi、vivo、Honor 等设备或模拟器，注明具体环境 |
| 启动与恢复 | 电脑 ADB、已授权无线调试、Root（有现成合法 Root 才测试）、降权、断线、离线重启、手动停止及失败提示 |
| 授权与接口 | 允许、拒绝、一次性授权、撤销、重启时的状态、Binder 断开及重连、Shizuku 与 Dhizuku 兼容；确认无授权时不能执行受限制操作 |
| 应用管理 | 对专用测试应用验证冻结/恢复、失败原因、操作确认与原状态恢复；不要选择关键系统组件作为普通测试目标 |
| UI 和多语言 | 深浅色、玻璃正常/兼容模式、HDR 支持情况、底栏拖动/按压、滑块、搜索、弹窗固定操作按钮、12 种语言、RTL 和字体放大 |
| 安装与更新 | 新装及使用同一合法签名覆盖更新，检查设置和授权保留、启动正常；兼容插件包名冲突和签名验证 |
| 安全与隐私 | 检查最小权限、拒绝/撤销路径、日志脱敏、默认设置、签名校验，安全问题私下提交 |

## 记录测试结果

每次 PR 记录实际版本/提交、构建类型、设备和系统版本、测试步骤、期望与实测、失败原因和未覆盖场景。区分模拟器与实机，未测品牌、系统和 Root 路径应注明未验证。成功编译不代表功能、安全或兼容性已全部通过

GitHub Actions 的自动检查只负责指定源码构建与可运行的测试任务，不使用正式签名、不发布 APK。真机渲染、系统策略以及授权行为仍需独立验证

---

## English

Use only devices and environments you own or are expressly authorized to test. Back up important data; favor isolated, recoverable test devices and do not exercise destructive operations on production devices.

Build with the repository Gradle Wrapper, JDK 21, Android SDK 36/37.0, Build Tools 36.0.0, NDK 29.0.14206865 and CMake 3.31.6:

```sh
./gradlew --no-daemon :manager:assembleDebug
./gradlew --no-daemon :manager:testDebugUnitTest :server:testDebugUnitTest :api:testDebugUnitTest :server-shared:testDebugUnitTest
```

Build release separately if needed. Debug builds are not official releases; do not supply official release credentials to public CI. A Gradle NO-SOURCE result means no tests ran, not functional verification.

Run Android Lint separately with `./gradlew :manager:lintDebug :shell:lintDebug :server:lintDebug :server-shared:lintDebug`. The client registry regression tests use fake Binder clients and in-memory configuration, not real privileged device calls. See the [compatibility test record](docs/compatibility-matrix.md) and [release verification guide](docs/release-verification.md).

Test the minimum Android API 31 and newer/API 37 environments, startup and recovery using authorized identities, allow/deny/revoke and Binder disconnect, supported compatibility modes, reversible operations on disposable test apps, light/dark and Glass fallback, RTL and text scaling in all locales, installation/update behavior and signing. Record the actual version, device or emulator, Android version, build variant, steps, observed results, and untested areas.

CI checks source builds and available automated tests without official credentials or publication. Physical-device rendering, OEM policies and privileged behavior require separate validation; a successful build is not a guarantee of runtime correctness or security.

## Localization Lint debt / 本地化检查说明

The Android Lint baseline records the remaining pre-existing missing-translation findings in inherited partial locale resources (including Android’s Indonesian id/in alias split). It does not suppress permission, API, security, quantity or other code findings. Existing partial translations are retained rather than removed or replaced with English placeholders. The 12 languages declared in `monetsu_locales.xml` are independently checked by `scripts/test_supported_locales.py` on CI; additions must cover those languages. New findings fail Lint. Reduce the baseline as inherited translations are completed; do not automatically refresh it. A green check does not imply complete translation into all inherited languages or independent security certification.

Android Lint 基线仅记录已有的上游非完整语言翻译告警（含印尼语 id/in 别名差异），保留现有部分翻译，不关闭权限、API、安全、复数等检查。CI 对正式支持的 12 种语言另行执行完整性回归检查；新增问题仍会导致检查失败。欢迎逐步补齐旧翻译并缩减基线，不自动扩大基线范围。检查通过不代表所有继承语言均已翻译或通过独立安全认证


## 启动、授权及独立诊断回归 / Startup, authorization and standalone diagnostics regression

以下是新增改动应覆盖的测试场景，不代表所有系统已实测通过

- Root/ADB：在授权测试设备验证软重启后系统 Binder 死亡、旧服务和离线助手退出、保持已启用的自启策略；手动重启只允许对明确识别的同安装实例进行一次恢复，不影响其他进程。验证正常连接、未授权、拒绝、进程已替换及系统不支持安全 PID 描述符时的失败路径
- TLS：比较重启前后的 ADB 公钥指纹（不得记录私钥）、端口变化、系统尚未解锁、临时 Keystore 失败、主动撤销后手动配对；临时失败不能覆盖旧密钥或清除配对记录
- 传统 TCP：在支持 Android ADB 的华为/荣耀设备，验证本机现有监听、系统 RSA 授权允许/拒绝、无认证监听拒绝、无端口提示、重新启动后的重连；不得自动开放端口，测试仅用可信网络
- 独立闪退日志：验证状态栏、横屏刘海、导航栏与固定按钮，不依赖主应用玻璃渲染
- Dhizuku：验证明确长期授权、仅本次允许、拒绝、撤销、应用重装/签名变化、用户未解锁及所有者身份丢失；仅使用测试应用，不扩展兼容 API 权限范围

These are required regression cases, not claims of completed device testing: framework soft restart, exact-process recovery and refusal paths; TLS key stability across unlock/reboot and transient failures; explicit local TCP RSA approval, refusal and remembered-port reconnection; standalone diagnostics system insets; and Dhizuku one-time/persistent consent, revocation and package identity changes. Verify applicable OEM behaviors on authorized real devices and record untested cases.

New product strings are translated into all 12 declared languages and independently checked by `scripts/test_supported_locales.py`. A narrowly scoped `tools:ignore="MissingTranslation"` on newly introduced default strings permits fallback only for inherited partial, undeclared locales without increasing historical baseline entries. Other Lint issues remain enforced; the declared-locale check still fails on missing translations.

- 无障碍辅助配对：默认关闭，用户明确开启并主动发起后仅验证可信系统设置界面的本机配对码；测试窗口来源、端口不匹配、过期、重复、锁屏和禁用状态，手动输入仍可用，不采集其他窗口内容或自动点击系统权限确认

Accessibility pairing assistance: test disabled-by-default, explicit one-shot initiation, trusted Settings identity, matching local port, expiry, lock, cancellation, and manual fallback. No capture outside the scoped session and no automatic permission confirmation.
