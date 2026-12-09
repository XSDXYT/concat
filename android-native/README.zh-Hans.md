# 映剪 Android 构建说明

本版本基于 [Concat v0.2.13](https://github.com/jub0t/Concat/releases/tag/v0.2.13) 的提交 `0fab8e2f1faf861491b720300485034ef6e87ff5`。安卓界面使用默认英语资源与简体中文资源。电脑版的简体中文词库用于参考常用术语。原生引擎返回的诊断信息及部分特效、滤镜和模型名称可能仍显示英文。

## 从源码构建

准备 JDK 17 或 21、Android SDK 35、Build Tools 35.0.0、NDK 28.2.13676358 及 Rust 工具链。上游移动构建工作流供参考。 [工作流](../docs/upstream-workflows/mobile.yml)

从仓库根目录运行以下命令。前两个脚本准备 FFmpeg 和其他原生依赖。

~~~sh
src/scripts/ffmpeg-mobile.sh aarch64-linux-android
src/scripts/android-libs.sh aarch64-linux-android
cd android-native
./build-rust.sh release aarch64-linux-android
./gradlew :app:assembleRelease
~~~

## 使用已编译的上游 ARM64 引擎

发布包复用了同版本的官方 ARM64 原生库。可从 [官方 APK](https://github.com/jub0t/Concat/releases/download/v0.2.13/Concat-0.2.13-android-arm64.apk) 提取 `libconcat_mobile.so` 和 `libc++_shared.so`。原 APK 的 SHA-256 为 `bf5019dcd9fe585f87b5a8519281df66db6c88a9ec8ece69d21f3ffcfe2a8cf4`。

从仓库根目录运行以下命令。将 `official` 改为已下载 APK 的绝对路径。

~~~sh
official=/path/to/Concat-0.2.13-android-arm64.apk
printf '%s  %s\n' bf5019dcd9fe585f87b5a8519281df66db6c88a9ec8ece69d21f3ffcfe2a8cf4 "$official" | sha256sum -c
native_libs=android-native/app/src/main/jniLibs/arm64-v8a
mkdir -p "$native_libs"
for lib in libconcat_mobile.so libc++_shared.so; do
    unzip -p "$official" "lib/arm64-v8a/$lib" > "$native_libs/$lib"
done
(
    cd android-native/uniffi-bindgen
    cargo run -- generate --library ../app/src/main/jniLibs/arm64-v8a/libconcat_mobile.so \
        --language kotlin --no-format --out-dir ../app/src/main/java
)
cd android-native
./gradlew :app:assembleRelease
~~~

Gradle 生成的 APK 位于 `app/build/outputs/apk/release/`。通过 GitHub 分发的 APK 使用独立的发行签名。同一包名的后续版本需要使用相同的签名密钥才能覆盖安装。
