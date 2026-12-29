# 启动恢复与传统 TCP 兼容 / Startup recovery and legacy TCP compatibility

## 启动恢复

系统软重启可能使旧进程的系统 Binder 失效。MonetSU 服务及离线启动助手监听系统服务死亡，主动退出自身进程，旧文件锁由系统释放。手动启动在确认没有可用 Binder 且启动器明确标识同一安装实例后，可限一次安全恢复；身份不符或平台不支持安全 PID 描述符时停止，不无条件清理进程或锁文件

正常硬重启后不保留原进程。已授权无线调试复用原有加密保存的 ADB 密钥，重新发现可用端口；临时 Keystore 或网络错误不应清除配对记录。自启动遵循原有用户设置、系统解锁及授权条件。系统撤销授权时，用户应重新发起配对，不绕过系统授权

## 华为 / 荣耀传统 TCP

适用于仍支持 Android 应用及 ADB 的设备。当开发者选项缺少原生无线调试入口时：

1. 在可信网络环境，通过系统提供的入口或已确认 USB 调试授权的电脑，先开启传统 ADB TCP 监听（常见端口为 5555）
2. 打开 MonetSU 的启动方式 / 华为兼容启动 / 传统 TCP 启动，输入现有端口并选择接入
3. 首次授权时解锁设备，在 Android 系统 RSA 调试确认框选择允许；拒绝或系统未显示授权框时无法继续
4. 验证授权连接后手动启动服务；如希望重启后重连，可按需选择「已授权 TCP 自启」。仅重连系统仍保留的已授权端口，不自动开启新监听

传统 ADB TCP 不是 TLS 无线调试，也不会授予 Root；系统监听可能对局域网开放，不能在不可信网络使用。MonetSU 的客户端仅连接本机地址并要求有效 RSA 认证和 Shell UID，不接入免认证服务。部分 ROM 禁止传统 TCP 或不显示授权框，需使用已授权电脑 ADB 或合法 Root 启动方式。纯血鸿蒙不支持 Android ADB 的设备不适用

## English

The server and offline helper retire themselves if critical framework Binder services die. After a manual start times out, recovery is limited to a verified same-installation process and an exact PID descriptor. It fails closed on identity mismatch or missing kernel support. No lock files are blindly deleted. A hard reboot requires a new service process; configured automatic startup reuses the existing encrypted ADB identity and rediscovers the current endpoint. Temporary errors do not replace saved keys.

For Huawei/HONOR devices without a wireless debugging settings page, select the separate legacy TCP startup path for an already enabled local listener (usually port 5555). If inactive, use the system's own supported setting or authorized USB ADB. First-time enrollment requires explicit Android RSA consent while unlocked; then a fresh authenticated connection verifies the saved key. Optionally select authenticated TCP startup on boot to reconnect only when the system keeps the listener available. Non-TLS ADB can be visible to the local network; use a trusted network and never enable an unauthenticated listener. This is not a Root escalation, and devices without Android ADB cannot use this path.

## 可选无障碍辅助配对 / Optional accessibility pairing assistance

默认关闭。已主动授予 MonetSU 无障碍权限的用户，可在无障碍模式设置中开启辅助配对，然后在无线调试配对教程内明确发起辅助配对，手动打开 Android 系统配对码弹窗。仅在 60 秒有效窗口内匹配系统签名、指定控件及本机配对端口后使用配对码，不自动点击系统授权，不保存或上传配对码；无法识别的界面继续支持手动输入。该能力涉及访问系统设置窗口内容，须按实际平台政策审核，不代表应用已获得分发平台批准

Off by default. Users who have enabled MonetSU accessibility may opt in under Accessibility mode and explicitly initiate help in the pairing tutorial, then manually open the Android pairing-code dialog. A one-shot, 60-second session checks the trusted Settings identity, expected fields, and matching local pairing port; it does not automatically approve system permissions or retain/upload the code. Unsupported OEM dialogs use the manual path. This accessibility capability requires accurate distribution-platform disclosure and review.
