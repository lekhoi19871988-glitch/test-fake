# Mock Location Tester

Ứng dụng Android test nội bộ dùng để kiểm tra cơ chế nhận biết mock location/fake GPS một cách hợp pháp.

## Mục tiêu

- Lấy vị trí hiện tại bằng `FusedLocationProviderClient`.
- Hiển thị latitude, longitude, accuracy, altitude, speed, bearing, provider, timestamp.
- Gắn cờ `isMock=true/false` bằng API Android chính thống.
- Lưu log local trong app sandbox.
- Export log JSON bằng Android share sheet.
- Không bypass, không hook, không can thiệp app khác, không upload server.

## Cơ chế phát hiện mock location

```kotlin
fun isMockLocation(location: Location): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        location.isMock
    } else {
        @Suppress("DEPRECATION")
        location.isFromMockProvider
    }
}
```

App cũng so sánh thêm với `LocationCompat.isMock(location)` từ AndroidX Core.

## Cách chạy

1. Mở thư mục này bằng Android Studio.
2. Sync Gradle.
3. Chọn thiết bị test hoặc Android Emulator.
4. Run app.
5. Cấp quyền Location.
6. Bấm `Get Current Location` hoặc `Start Watch Location`.

## Lưu ý an toàn

Ứng dụng này chỉ phục vụ test hợp pháp. Không dùng để qua mặt app công việc, chấm công, check-in, DMS/SFA, ngân hàng, game hoặc hệ thống có điều khoản cấm fake GPS.
