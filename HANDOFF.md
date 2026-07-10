# 乐奇 HUD 水平仪交接说明

## 当前版本

- 版本：0.3.0（versionCode 4）
- 包名：`com.leqi.glasses.devcheck`
- 目标设备：Rokid RG-glasses
- 设备系统：Android 12 / API 32 / arm64-v8a
- 编译与目标 API：36

## 已完成功能

- 480×640 黑底绿色全屏 HUD。
- −90° 到 +90° 的动态俯仰刻度。
- 动态横滚刻度、固定飞机符号和 Pitch / Roll 数字读数。
- 顶部相对 Yaw 动态刻度带和数字读数。
- 轻触屏幕、镜腿触控或确认键同时归零 Yaw、Pitch、Roll。
- 姿态零点持久化保存。
- 姿态平滑、`LEVEL` 状态和姿态超限提示。

## 代码结构

- `MainActivity.java`：全屏生命周期、按键归零、传感器启停。
- `AttitudeSensor.java`：读取 `TYPE_GAME_ROTATION_VECTOR`，完成坐标转换和平滑。
- `HudView.java`：姿态归零、动态刻度计算和全部 HUD 绘制。

## 构建和安装

```sh
./gradlew clean assembleDebug lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell input keyevent 224
adb shell am start -n com.leqi.glasses.devcheck/.MainActivity
```

## 验证标准

- 应用在眼镜上保持前台，无 `FATAL EXCEPTION`。
- `dumpsys sensorservice` 显示 `Game Rotation Vector` 为 active。
- 低头时俯仰刻度向下，抬头时向上。
- 左右歪头时地平线反向旋转。
- 转头时顶部 Yaw 刻度带滑动，轻触后读数回到约 0°。
- 俯仰超过原来的 ±30° 后，仍能继续看到直到 ±90° 的刻度。

## 已知限制

- Yaw 不使用磁力计，是归零后的相对偏航，长时间运行会有缓慢漂移。
- 当前姿态来自眼镜本体，代表头部姿态，不代表飞机、汽车或无人机本体姿态。
- 眼镜未佩戴时会因电源/接近策略休眠，调试时可用 `adb shell input keyevent 224` 唤醒。
- 速度、高度和真实载具航向需要手机、GPS 或外部遥测数据源。

## 建议的下一步

1. 让佩戴者实测 Yaw 左右滑动方向和 ±90° 俯仰极限显示。
2. 增加 HUD 设置页，允许调整平滑度、警戒角和刻度密度。
3. 设计手机伴侣应用和蓝牙/Wi-Fi 数据协议。
4. 接入导航、速度、高度或载具遥测数据。
