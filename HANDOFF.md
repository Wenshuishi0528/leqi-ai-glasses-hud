# 水平仪HUD 交接说明

## 当前版本

- 版本：1.0.0（versionCode 6）
- 包名：`com.leqi.glasses.devcheck`
- 目标设备：Rokid RG-glasses
- 设备系统：Android 12 / API 32 / arm64-v8a
- 编译与目标 API：36

## 已完成功能

- 480×640 黑底绿色全屏 HUD。
- −90° 到 +90° 的动态俯仰刻度。
- 动态横滚刻度、固定飞机符号和 Pitch / Roll 数字读数。
- 顶部相对 Yaw 动态刻度带和数字读数。
- Pitch 和 Roll 自动以大地重力方向为参考。
- 轻触屏幕、镜腿触控或确认键只归零 Yaw。
- Yaw 零点持久化保存。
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
- 轻触前后 Pitch 和 Roll 不因用户零点而跳变。
- 俯仰超过原来的 ±30° 后，仍能继续看到直到 ±90° 的刻度。

## 已知限制

- 眼镜没有可用于绝对航向的地磁仪；Yaw 只能依靠陀螺仪融合结果显示归零后的相对偏航，长时间运行会有缓慢漂移，需要轻触侧面或按确认键手动归零。
- Pitch 和 Roll 依赖重力融合；持续线性加速度可能造成短时水平误差。
- 当前姿态来自眼镜本体，代表头部姿态，不代表飞机、汽车或无人机本体姿态。
- 眼镜未佩戴时会因电源/接近策略休眠，调试时可用 `adb shell input keyevent 224` 唤醒。
- 速度、高度和真实载具航向需要手机、GPS 或外部遥测数据源。

## 建议的下一步

1. 让佩戴者实测自动大地水平在不同佩戴姿态下的固定偏差。
2. 增加设备级安装偏差校正，不改变日常自动大地水平逻辑。
3. 设计 iOS 伴侣应用和 BLE 数据协议。
4. 接入速度、高度、升降率或载具遥测数据。
