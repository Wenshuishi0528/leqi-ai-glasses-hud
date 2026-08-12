# 水平仪HUD / Level HUD

![水平仪HUD 真机画面 / Level HUD on Rokid Glasses](release-assets/leqi-hud-level-actual.png)

## 中文简介

水平仪HUD 是为 Rokid Glasses 设计的人工地平线工具。它读取眼镜的融合姿态传感器，实时显示俯仰、横滚和相对偏航，并提供 -90° 到 +90° 俯仰梯、横滚刻度、固定飞机符号、`LEVEL` 状态和姿态超限提示。

由于眼镜没有可用于绝对航向的地磁仪，Yaw 只能依靠陀螺仪融合结果计算相对偏航，不是磁北航向，并且可能随时间漂移。使用者需要轻触眼镜侧面触控区、屏幕或按确认键，手动将 Yaw 重新归零。

当前显示的是眼镜和头部姿态，不代表飞机、汽车、无人机或其他载具本体姿态。

## English description

Level HUD is an artificial-horizon display for Rokid Glasses. It reads the glasses' fused orientation sensor to show pitch, roll, and relative yaw in real time, with a -90° to +90° pitch ladder, bank scale, fixed aircraft symbol, `LEVEL` state, and attitude-limit warnings.

Because the glasses do not include a magnetometer suitable for absolute heading, yaw is calculated as relative motion from the fused gyroscope signal. It is not a magnetic-north heading and may drift over time. Tap the glasses' side touch area, tap the screen, or press the confirm key to reset yaw manually.

The displayed attitude represents the glasses and the wearer's head, not an aircraft, car, drone, or other vehicle.

## 功能 / Features

- 480x640 黑底绿色全屏 HUD / 480x640 full-screen green-on-black HUD.
- 自动大地水平 Pitch 和 Roll / Gravity-referenced pitch and roll.
- 动态相对 Yaw 刻度带 / Dynamic relative-yaw tape.
- 手动 Yaw 归零并持久化 / Manual, persistent yaw reset.
- `LEVEL` 状态和姿态超限提示 / Level state and attitude-limit warnings.
- 不申请相机、麦克风、定位或网络权限 / No camera, microphone, location, or network permission.

## 设备与构建 / Device and build

- 目标设备 / Target: Rokid RG-glasses
- 系统 / OS: Android 12 (API 32), arm64-v8a
- 包名 / Package: `com.leqi.glasses.devcheck`
- 版本 / Version: 1.0.0 (`versionCode 6`)

```sh
./gradlew clean assembleDebug lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.leqi.glasses.devcheck/.MainActivity
```

## 许可与隐私 / License and privacy

- © 2026 [wenshuishi0528](https://github.com/Wenshuishi0528)。本项目采用 [知识共享署名 4.0 国际许可协议（CC BY 4.0）](LICENSE)。转载、修改或再发布时，须保留适当署名、附上许可证链接并注明是否作出修改；第三方依赖仍适用其各自的许可证。
- © 2026 [wenshuishi0528](https://github.com/Wenshuishi0528). This project is licensed under the [Creative Commons Attribution 4.0 International License](LICENSE) (CC BY 4.0). Reuse must provide appropriate attribution, link to the license, and indicate whether changes were made. Third-party dependencies retain their own licenses.
- [隐私政策 / Privacy policy](PRIVACY.md)
- 本项目不收集、存储或上传个人数据 / This project does not collect, store, or upload personal data.
