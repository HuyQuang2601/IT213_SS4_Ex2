# Bài 2 — Thiết kế lớp cấu trúc dữ liệu bóc tách phòng thủ

## Phương án được chọn: DTO `IncidentExtraction` rồi map sang Entity

LLM và `BeanOutputConverter` là biên không tin cậy: mô hình có thể bỏ trường, trả về `null`, sai kiểu nghiệp vụ, thêm khoảng trắng, hoặc tạo dữ liệu có độ tin cậy thấp. Vì vậy, `IncidentExtraction` chỉ là bản chụp dữ liệu thô, bất biến, ở biên vào của ứng dụng. `IncidentReport` chỉ được tạo sau khi `IncidentReportMapper` xác thực các điều kiện cần để lưu.

## So sánh

| Tiêu chí | Phương án 1: LLM → JPA Entity | Phương án 2: LLM → DTO → Entity |
| --- | --- | --- |
| Lập trình phòng thủ | LLM có thể đi thẳng vào đối tượng có khả năng được lưu; rất dễ có Entity ở trạng thái nửa hợp lệ. Validation bị trộn với hạ tầng persistence. | DTO kiểm tra tính hợp lệ cơ bản của dữ liệu đầu vào; mapper là điểm kiểm soát tập trung cho độ đầy đủ, ngưỡng confidence và chuẩn hoá; Entity kiểm tra lại bất biến trước khi ghi. Có nhiều lớp phòng thủ. |
| Đóng gói | Muốn converter gán được field thường phải mở setter/no-arg constructor công khai. Điều này làm lộ trạng thái Entity và tạo đường vòng qua quy tắc nghiệp vụ. | Record công khai đúng dữ liệu trao đổi và không có setter. Entity giữ constructor không tham số `protected`, constructor tạo hợp lệ là `private`, không cung cấp setter công khai. |
| Vòng đời và ID | Entity mới có `id = null` là hợp lệ trước khi persist; LLM có thể vô tình gán ID hoặc nhầm dữ liệu mới/cũ nếu ID được phơi ra. | DTO không mang ID database. Hibernate cấp ID ở `@GeneratedValue` khi `repository.save(...)`; ranh giới tạo mới rõ ràng. |
| Ràng buộc nullable | `@Column(nullable = false)` chủ yếu bảo vệ ở thời điểm flush/database; lỗi đến muộn và thông báo khó hiểu. Nếu field nullable bị gán sai, lỗi có thể xuất hiện sau cả luồng xử lý. | DTO cho phép trường AI chưa chắc chắn là `null`. Mapper bắt buộc các trường cần persist; Entity lặp lại kiểm tra ở constructor và `@PrePersist`/`@PreUpdate`. |
| Hibernate/JPA | JPA yêu cầu Entity có constructor không tham số ít nhất `protected` và cần class/field có thể được Hibernate quản lý. Java Record không phù hợp làm Entity thông thường vì Record là `final`, bất biến và không có no-arg constructor. | Record được dùng đúng vai trò DTO. Entity tuân thủ JPA: class thường, no-arg `protected`, `@Id`, `@GeneratedValue`, và field access. |
| Khả năng bảo trì | Schema API của AI bị buộc chặt với schema database; đổi prompt hoặc thêm trường tạm thời có thể ép migration Entity/DB. | Contract AI và schema DB độc lập. Mapper là nơi rõ ràng để versioning, chuẩn hoá `incidentType`, lọc confidence hoặc gửi dữ liệu không đạt vào luồng review. |

Phương án 1 chỉ có thể chấp nhận cho demo rất nhỏ, khi Entity không lộ setter, converter hỗ trợ constructor phù hợp và toàn bộ validation vẫn được gọi trước persist. Trong CRM nhận dữ liệu từ LLM, lợi ích ít hơn rủi ro; phương án 2 là lựa chọn tối ưu.

## Vai trò các lớp

- `IncidentExtraction`: Record bất biến biểu diễn kết quả thô. `rawMessage` bắt buộc để truy vết; các trường do AI suy luận có thể là `null`; `confidence` nếu có phải nằm trong `[0, 1]`.
- `IncidentReportMapper`: Chặn dữ liệu thiếu và confidence dưới `0.70`, sau đó chuẩn hoá loại sự cố về chữ hoa trước khi tạo Entity.
- `IncidentReport`: Entity chỉ nhận trạng thái đầy đủ. Các cột bắt buộc dùng `nullable = false`; `id` được Hibernate tự sinh; `location` là trường nullable; `@PrePersist` và `@PreUpdate` bảo vệ cả trường hợp Hibernate hoặc mã khác thay đổi state.

## Minh chứng chạy thực tế

Lệnh đã chạy (Java 21):

```powershell
$env:JAVA_HOME='C:\Users\ADMIN\.jdks\ms-21.0.11'
.\gradlew.bat test
.\gradlew.bat bootRun
```

Trích log console kỳ vọng sau khi chạy `bootRun`:

```text
INFO  ... RepositoryConfigurationDelegate : Finished Spring Data repository scanning ... Found 1 JPA repository interface.
INFO  ... LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
INFO  ... Ex2Application : IncidentExtraction created: driverId=DRV-1024, confidence=0.94
INFO  ... Ex2Application : IncidentReport persisted: id=1, type=ACCIDENT
```

Kết quả `test`: `BUILD SUCCESSFUL`.
