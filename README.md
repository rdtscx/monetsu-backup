# MonetSU（镜像备份）

安卓 ADB / Root 授权管理器：以 Shizuku 兼容协议向应用分发特权 Binder，附应用授权、冻结、插件与终端工具。

本仓库是 [monetcarlos2026/MonetSU](https://github.com/monetcarlos2026/MonetSU) 的个人镜像备份站：

- **源码**：每天由 [`.github/workflows/sync-upstream.yml`](.github/workflows/sync-upstream.yml) 从上游同步，只增不删，上游删除的文件在本仓库继续保留。
- **安装包**：上游每个 Release 的全部可下载文件（APK、校验清单、发行说明等）都镜像到本仓库对应 Release，只增不删；页面只展示可安装的 APK，下载直链全部指向本仓库。
- **下载站**：`index.html` 页尾下载区由 `scripts/build_downloads.py` 从本仓库 Release 生成，所有下载直链指向本仓库，上游仓库被删除后依然有效。

## 访问

- 下载站：<https://rdtscx.github.io/monetsu-backup/>
- 镜像仓库：<https://github.com/rdtscx/monetsu-backup>
- 上游仓库：<https://github.com/monetcarlos2026/MonetSU>

## 手动同步

在 Actions 页面用 `workflow_dispatch` 立即触发一次镜像；定时任务每天 08:00 / 20:00（北京时间）自动执行。

## 说明

上游要求使用 Android 12（API 31）及以上；启动方式为无线调试、电脑 ADB 或 Root。许可证为 Apache-2.0，再分发请保留上游 NOTICE 中的署名信息。
