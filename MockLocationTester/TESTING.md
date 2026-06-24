# TESTING.md

## Checklist test bắt buộc

| Test case | Kỳ vọng |
|---|---|
| Chưa cấp quyền location | App báo cần cấp quyền hoặc không lấy được vị trí |
| Cấp quyền location | App lấy được vị trí |
| GPS tắt | App báo GPS Off hoặc không lấy được vị trí |
| Không dùng mock location | `isMock=false` nếu thiết bị/location không bị Android đánh dấu mock |
| Dùng mock location trong Developer Options | `isMock=true` |
| Start Watch | Log nhiều bản ghi theo interval khoảng 3–5 giây |
| Stop Watch | Dừng cập nhật vị trí |
| Export Logs | Xuất file JSON qua Android share sheet |
| Clear Logs | Xóa log local và danh sách log trên UI |

## Test hợp pháp trên Android Emulator

1. Mở Android Studio Emulator.
2. Mở Extended Controls.
3. Vào tab Location.
4. Chọn một điểm hoặc route test.
5. Mở app Mock Location Tester.
6. Bấm `Get Current Location` hoặc `Start Watch Location`.
7. Kiểm tra các trường: latitude, longitude, accuracy, provider, timestamp, isMock.

## Test hợp pháp trên máy Android thật

1. Dùng máy test riêng.
2. Bật Developer Options.
3. Chọn mock location app trong `Select mock location app`.
4. Chỉ dùng tài khoản test/dữ liệu test.
5. Không dùng cho app công việc, KPI, chấm công, check-in thật.
6. Mở Mock Location Tester và xác nhận `isMock=true`.

## Không được dùng app này cho

- Qua mặt app công việc.
- Qua mặt chấm công/check-in/DMS/SFA.
- Che giấu mock location.
- Hook GPS hoặc can thiệp hệ thống.
- Sửa request/API của app khác.
- Upload dữ liệu thật.
