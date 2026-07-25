# PHẦN 8 — CHUYỂN ĐỔI SOURCE & GHI CHÚ TRIỂN KHAI

## 1. Về việc "chuyển đổi source"

Không có source code backend nào được cung cấp để refactor. Nguồn duy nhất là:

* Prototype React/Vite/Tailwind/shadcn (chỉ có frontend, dữ liệu mock trong bộ nhớ trình duyệt — không có API, không có DB thật).
* 2 tài liệu Word/Markdown mô tả nghiệp vụ.

Vì vậy toàn bộ backend trong gói này là **sinh mới hoàn toàn (greenfield)**, không phải "di chuyển file / đổi package / refactor". Điều thực sự tương đương với yêu cầu "chuyển đổi" ở đây là: **dịch logic đã được validate trong prototype React sang Java EE**, đảm bảo hành vi nghiệp vụ giữ nguyên. Bảng dưới đây map từng phần logic JavaScript sang Java tương ứng để nhóm đối chiếu khi cần:

| Logic trong prototype (`App.tsx`) | Chuyển thành (Java EE) |
|---|---|
| `evaluateRefund(amount)` — hàm JS thuần | `RefundEngineServiceImpl.evaluate()` — EJB Stateless, có transaction thật |
| `useState<Ticket[]>` (mảng trong RAM) | Bảng `tickets` (SQL Server) + `TicketDao` |
| `STAFF_LIST` (mảng cứng 4 tên) | Bảng `users WHERE role='STAFF'` — động, Admin có thể thêm/xóa qua `UserServlet` |
| `AuditEntry[]` (mảng JS) | Bảng `ticket_history` + `AuditService` |
| `ChatMessage[]` trong từng ticket | Bảng `ticket_messages` |
| `DEMO_ACCOUNTS` (đăng nhập giả, so sánh chuỗi thô) | `AuthServiceImpl.login()` — BCrypt thật, kiểm tra `status` tài khoản |
| `CANNED_RESPONSES` (mảng cứng, placeholder `{tenNguoiDung}`...) | Bảng `canned_responses` + `CannedResponseServiceImpl.applyMacros()` — giữ nguyên cú pháp placeholder |
| `EscalationModal` (L1/L2/L3, chỉ cập nhật state) | `TicketService.escalate` (thủ công, UC-13) **+** `SlaEscalationServiceImpl` (tự động) — prototype chỉ có nhánh thủ công, backend bổ sung thêm nhánh tự động đúng như tài liệu 1 mô tả nhưng prototype chưa làm |
| Không có cơ chế khóa ticket nào trong prototype | `TicketLockServiceImpl` (Singleton Bean) — **tính năng mới, không có trong prototype**, thêm vào vì tài liệu 1 yêu cầu và đây là nội dung học phần cần minh họa |
| `SLA_CONFIG = {high:4, medium:8, low:24}` (hằng số JS) | Bảng `sla_configs`, sửa được qua UI (UC-17) |

## 2. Ghi chú triển khai quan trọng (đọc trước khi deploy)

### 2.1 Cấu hình JMS (bắt buộc cho )

`glassfish-resources.xml` đã khai báo sẵn `jms/TicketQueue` — khi deploy WAR, GlassFish tự đọc file này và tạo resource. Nếu deploy thủ công qua Admin Console thay vì để GlassFish tự đọc `glassfish-resources.xml`, cần tạo tay:

1. **JMS Connection Factory**: `Resources → JMS Resources → Connection Factories → New` → JNDI Name = `jms/TicketQueueFactory`.
2. **JMS Destination Resource**: `Resources → JMS Resources → Destination Resources → New` → JNDI Name = `jms/TicketQueue`, Physical Destination = `TicketQueue`, Resource Type = `jakarta.jms.Queue`.

**Nếu nhóm không kịp cấu hình JMS trước buổi demo:** `TicketRoutingServiceImpl.assignBestStaff()` là 1 EJB Stateless độc lập, có thể gọi **trực tiếp, đồng bộ** từ `TicketServiceImpl.createTicket()` thay vì qua `jmsContext.createProducer().send(...)` — chỉ cần đổi 1 dòng, toàn bộ phần còn lại của hệ thống không bị ảnh hưởng. Đây là lý do logic gán Staff được tách hẳn ra `TicketRoutingService` thay vì viết thẳng trong `TicketRoutingMDB`.

### 2.2 Cấu hình JDBC Pool (bắt buộc)

Sửa `user`/`password` trong `glassfish-resources.xml` (mục `jdbc-connection-pool`) khớp với SQL Server cài trên máy. Cần cài `mssql-jdbc` (Microsoft JDBC Driver for SQL Server, ví dụ `mssql-jdbc-13.4.0.jre11.jar`) vào thư mục `glassfish/domains/domain1/lib/ext/` của GlassFish (driver JDBC **không** đóng gói theo GlassFish mặc định). Nếu dùng `res-type="javax.sql.XADataSource"` (mặc định trong file cấu hình, để Ticket + thông báo JMS cùng nằm 1 giao dịch), cần bật thêm MS DTC — xem `12_HUONG_DAN_TRIEN_KHAI_TUNG_BUOC.md` mục A7.

### 2.3 Email (không bắt buộc để demo)

`AppConfig.EMAIL_DEV_MODE = true` mặc định — email xác minh/OTP chỉ log ra server log (`GlassFish → View Log`), không gửi thật. Khi demo, nhóm có thể copy token/OTP từ log để test luồng UC-01/UC-05 mà không cần cấu hình SMTP. Khi nào muốn gửi thật: đổi `EMAIL_DEV_MODE = false` + điền `SMTP_USERNAME`/`SMTP_APP_PASSWORD` (dùng [App Password](https://myaccount.google.com/apppasswords) của Gmail, không dùng mật khẩu tài khoản chính).

### 2.4 Lombok

Cần cài plugin **"Lombok Support for NetBeans"** (`Tools → Plugins → Available Plugins`) để NetBeans hiển thị đúng getter/setter khi code (nếu không cài, NetBeans sẽ gạch đỏ báo "cannot find symbol" dù Maven build vẫn thành công bình thường — vì Lombok hoạt động ở bước annotation processing lúc biên dịch, không phụ thuộc IDE).

### 2.5 Không thể build-test trong môi trường soạn tài liệu này

Bộ code trong gói này được viết trực tiếp, có rà soát chéo import nội bộ (155 file Java, 100% import nội bộ hợp lệ) và rà soát mỗi interface Service/DAO có đúng 1 lớp cài đặt — nhưng **chưa chạy được `mvn compile` thật** (môi trường soạn tài liệu không có quyền truy cập Maven Central). Việc đầu tiên nhóm nên làm sau khi mở project là chạy `mvn clean compile` (hoặc `Clean and Build` trong NetBeans) và sửa các lỗi cú pháp nhỏ nếu có trước khi deploy lên GlassFish.
