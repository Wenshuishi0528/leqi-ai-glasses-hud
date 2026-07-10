# 乐奇 AI 眼镜开发

这是已为连接的 Rokid RG-glasses 准备好的 HUD 水平仪项目。它读取眼镜的融合姿态传感器，在镜片上显示人工地平线、俯仰梯、横滚刻度和数字角度。

## 当前环境

- 设备：Rokid RG-glasses
- 系统：Android 12（API 32），arm64-v8a
- 设备最低版本：Android API 32；编译与目标版本：API 36
- 构建使用 Build Tools 36.0.0（另已安装 32.0.0 以兼容旧项目）
- 项目包名：`com.leqi.glasses.devcheck`

## 使用方法

- Pitch 和 Roll 启动后自动以大地重力方向为参考，不需要手动水平归零。
- 轻触镜腿触控区、屏幕或确认键时，只归零顶部相对 Yaw。
- 中央飞机符号保持固定，地平线会随俯仰和横滚移动。
- 俯仰刻度范围为 −90° 到 +90°，画面显示当前姿态附近的刻度。
- 顶部偏航刻度带显示归零后的相对 Yaw 角度；中央指针固定，刻度随转头滑动。
- 低头时俯仰刻度向下移动，抬头时向上移动。
- 俯仰和横滚都在 ±1° 内时显示 `LEVEL`。
- 俯仰达到 ±25° 或横滚达到 ±30° 时显示超限提示。
- 当前版本测量的是眼镜和头部姿态，不是载具本身姿态。

## 在 Android Studio 中打开

打开本目录即可。Android Studio 会读取 `local.properties` 中的本机 SDK 位置。

## 命令行构建与安装

```sh
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.leqi.glasses.devcheck/.MainActivity
```

如果 `adb devices` 没有显示设备，请重新连接眼镜的 USB 数据线并确认眼镜上的 USB 调试授权。

应用不请求相机、麦克风、定位或网络权限。顶部 Yaw 是基于陀螺仪融合结果的相对偏航，不是磁北航向，长时间运行可能产生缓慢漂移，重新轻触归零即可。Pitch 和 Roll 是自动大地水平，但车辆加速、急转弯或其他持续加速度可能造成短时误差。
