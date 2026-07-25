# PHẦN 14 (bổ sung) — HƯỚNG DẪN TRIỂN KHAI TỪNG BƯỚC

Làm đúng thứ tự dưới đây. Mỗi bước có "Kết quả cần thấy" — nếu không thấy đúng kết quả đó, đừng sang bước tiếp theo, xem mục Khắc phục sự cố ở cuối.

---

## GIAI ĐOẠN A — Cài phần mềm nền tảng (làm 1 lần trên mỗi máy)

| # | Thao tác | Kết quả cần thấy |
|---|---|---|
| A1 | Cài JDK 21 | Gõ `java -version` ra `21.x.x` |
| A2 | Cài NetBeans 30+ (bản đầu tiên chạy trên nền JDK 21 và tích hợp GlassFish 8.0.x — xem `03_CONG_NGHE.md`) | Mở được NetBeans, menu có `Services` tab bên trái |
| A3 | Cài GlassFish Server 8.0+ (tải từ trang GlassFish, hoặc qua NetBeans: `Tools → Servers → Add Server`) | GlassFish hiện trong `Services → Servers`, bấm phải chọn `Start` chạy được, icon chuyển xanh |
| A4 | Cài **SQL Server 2019/2022 Express** + **SQL Server Management Studio (SSMS)** | Mở được SSMS, kết nối vào `localhost` bằng SQL Server Authentication (user `sa`) |
| A5 | Tải **Microsoft JDBC Driver for SQL Server** (`mssql-jdbc-13.4.0.jre11.jar`, tải tại [learn.microsoft.com/sql/connect/jdbc](https://learn.microsoft.com/sql/connect/jdbc/download-microsoft-jdbc-driver-for-sql-server)) | Có file `.jar` sẵn trong máy |
| A6 | Copy file `.jar` ở A5 vào `<thư mục cài GlassFish>/glassfish/domains/domain1/lib/ext/`, rồi khởi động lại GlassFish (`Services → GlassFish → Restart`) | GlassFish khởi động lại không có dòng lỗi đỏ trong log |
| A7 (chỉ cần nếu dùng XA — mặc định trong `glassfish-resources.xml`) | Bật **MS DTC**: mở `dcomcnfg.exe` → `Component Services → Computers → My Computer → Distributed Transaction Coordinator → Local DTC` → chuột phải `Properties → Security` → tick `Network DTC Access` + `Allow Remote Clients` + `Allow Inbound/Outbound` + `No Authentication Required` → `OK` (khởi động lại dịch vụ MSDTC khi được hỏi). Sau đó chạy 1 lần script `xp_sqljdbc_xa_install` đi kèm bộ cài driver (thư mục `xa` trong file `.zip` tải ở A5) trên SQL Server bằng SSMS | Deploy không còn báo lỗi liên quan `XA control connection`. Nếu không muốn làm bước này, đổi sang cấu hình không-XA đã ghi chú sẵn trong `glassfish-resources.xml` |

---

## GIAI ĐOẠN B — Chuẩn bị cơ sở dữ liệu

| # | Thao tác | Kết quả cần thấy |
|---|---|---|
| B1 | Giải nén `GameDesk-Helpdesk-JavaEE.zip` | Thấy đúng cấu trúc thư mục như trong `docs/07_CAU_TRUC_NETBEANS.md` |
| B2 | Mở `database/schema.sql` trong SSMS (`File → Open → File...`) rồi bấm `Execute` (F5) — hoặc dùng dòng lệnh: `sqlcmd -S localhost -U sa -P <mật khẩu> -i database/schema.sql` | Không có dòng `Msg ... Level 16` (lỗi) nào hiện ra trong tab `Messages` |
| B3 | Kiểm tra trong SSMS: mở New Query, chạy `USE garena_helpdesk; SELECT COUNT(*) FROM users;` | Trả về số ≥ 4 |
| B4 | Kiểm tra thêm: `SELECT COUNT(*) FROM sys.tables;` | Đếm đủ 20 bảng |

---

## GIAI ĐOẠN C — Mở project và build thử trong NetBeans

| # | Thao tác | Kết quả cần thấy |
|---|---|---|
| C1 | `File → Open Project` → chọn thư mục `GameDesk-Helpdesk-JavaEE` | Project hiện trong Projects pane, có icon Maven |
| C2 | `Tools → Plugins → Available Plugins` → gõ "Lombok" → tick chọn → `Install` → khởi động lại NetBeans | Sau khi mở lại, các file trong `entity/`, `dto/` **hết gạch đỏ** ở dòng dùng getter/setter |
| C3 | Bấm phải Project → `Clean and Build` | Panel `Output` hiện `BUILD SUCCESS` |

> Nếu C3 báo lỗi: đọc **dòng lỗi đầu tiên** trong Output (các lỗi sau thường là hệ quả của lỗi đầu). Đây gần như chắc chắn là lỗi cú pháp nhỏ (thiếu dấu `;`, sai tên biến) vì code chưa được build thử trong môi trường tạo ra nó — xem `docs/08_CHUYEN_DOI_SOURCE.md` mục 2.5.

---

## GIAI ĐOẠN D — Gắn Server và cấu hình kết nối

| # | Thao tác | Kết quả cần thấy |
|---|---|---|
| D1 | Bấm phải Project → `Properties → Run` → mục `Server` chọn GlassFish 8.0+ | Ô Server không còn để trống |
| D2 | Mở `src/main/webapp/WEB-INF/glassfish-resources.xml`, sửa 2 dòng `user` / `password` cho khớp SQL Server máy bạn | File lưu lại, không đổi gì khác |
| D3 (tuỳ chọn, nếu D-mặc-định không tự chạy) | Mở GlassFish Admin Console tại `http://localhost:4848` → `Resources → JDBC → JDBC Resources` | Thấy `jdbc/GarenaHelpdesk` ở trạng thái Enabled (nếu chưa có, xem hướng dẫn tạo tay tại `docs/08_...md` mục 2.2) |
| D4 (tuỳ chọn) | `Resources → JMS Resources → Destination Resources` | Thấy `jms/TicketQueue` (nếu chưa có, xem `docs/08_...md` mục 2.1) |

---

## GIAI ĐOẠN E — Deploy và kiểm tra

| # | Thao tác | Kết quả cần thấy |
|---|---|---|
| E1 | Bấm phải Project → `Run` (hoặc `Deploy`) | NetBeans build WAR, log hiện `Deployment succeeded`, trình duyệt tự mở |
| E2 | Nếu trình duyệt không tự mở, vào tay `http://localhost:8080/gamedesk-helpdesk/login` | Thấy trang đăng nhập (nền trắng, form email/mật khẩu, danh sách 3 tài khoản demo ở dưới) |
| E3 | Đăng nhập bằng `admin@garena-helpdesk.vn` / `Admin@123` | Chuyển tới `/admin-dashboard`, thấy 4 thẻ số liệu (có thể là 0 nếu chưa test tạo ticket) |
| E4 | Đăng nhập bằng `staff@garena-helpdesk.vn` / `Staff@123` (dùng tab ẩn danh hoặc trình duyệt khác) | Chuyển tới `/staff-queue`, thấy bảng ticket (có sẵn dữ liệu mẫu) |
| E5 | Đăng nhập bằng `user@garena-helpdesk.vn` / `User@123` | Chuyển tới `/user-dashboard`, thấy ticket mẫu `TK-...` |

---

## GIAI ĐOẠN F — Test luồng nghiệp vụ chính (nên làm trước ngày bảo vệ)

| # | Thao tác | Kết quả cần thấy |
|---|---|---|
| F1 | Ở tài khoản User: bấm "Tạo ticket" → điền form → Gửi | Thấy thông báo "Đã gửi ticket TK-..." rồi tự chuyển về dashboard |
| F2 | Chuyển sang tài khoản Staff: mở `/staff-queue` | Ticket vừa tạo xuất hiện trong hàng đợi trong vòng vài giây (xác nhận /JMS hoạt động — nếu không thấy, xem D4) |
| F3 | Staff bấm vào ticket đó (mở `/staff-workspace?id=...`) | Trang tự động "nhận" ticket, banner xanh hiện "Bạn đã nhận ticket này" |
| F4 | **Test khóa ticket :** mở thêm 1 trình duyệt khác, đăng nhập `staff2@garena-helpdesk.vn` (cùng mật khẩu `Staff@123`), mở cùng `staff-workspace?id=...` | Banner chuyển màu vàng "đang được khóa bởi Nhân Viên Hỗ Trợ" |
| F5 | Staff 1 đổi trạng thái ticket sang `RESOLVED` | Bên tài khoản User, mở lại ticket đó, thấy nút "Xác nhận đã giải quyết" xuất hiện |
| F6 | User bấm xác nhận + chọn 5 sao | Ticket chuyển `CLOSED`, quay lại Dashboard Admin thấy số liệu cập nhật |
| F7 | Admin mở `/admin-settings`, đổi giờ SLA mức HIGH từ 4 → 2, bấm Lưu | Alert "Đã lưu cấu hình SLA cho mức HIGH" |
| F8 | Admin mở `/admin-audit` | Thấy đầy đủ các dòng log vừa test ở F1-F7 |
| F9 | **Test chat/notification realtime (2 máy khác nhau, hoặc 2 trình duyệt khác nhau trên cùng máy để mô phỏng):** Máy A đăng nhập User, mở `/user-ticket-detail?id=...` cho 1 ticket đã có Staff nhận. Máy B đăng nhập Staff (đúng người đã nhận ticket đó), mở `/staff-workspace?id=...` cùng ticket. Máy B gõ tin nhắn vào ô chat, bấm Gửi | Máy A hiện tin nhắn mới trong khung "Trao đổi" **trong vòng dưới 1 giây, không cần F5**. Badge "Thông báo" trên sidebar Máy A tự tăng số ngay lập tức. Mở tab DevTools → Network → WS trên cả 2 máy để thấy kết nối `ws://.../ws/chat/{id}` và `ws://.../ws/notify` ở trạng thái `101 Switching Protocols` (nếu không thấy, xem mục Khắc phục sự cố bên dưới) |

Nếu cả 9 bước trên đều ra đúng kết quả, hệ thống đã chạy đúng theo thiết kế — sẵn sàng để trau chuốt giao diện và chuẩn bị slide bảo vệ.

---

## KHẮC PHỤC SỰ CỐ THƯỜNG GẶP

| Triệu chứng | Nguyên nhân khả dĩ | Cách sửa |
|---|---|---|
| `Login failed for user 'sa'` trong log GlassFish | Sai user/password trong `glassfish-resources.xml`, hoặc SQL Server chưa bật "SQL Server and Windows Authentication mode" | Sửa lại đúng mật khẩu SQL Server của bạn (bước D2); nếu SQL Server đang ở chế độ chỉ Windows Authentication, đổi sang Mixed Mode trong SSMS (`Server Properties → Security`) rồi restart dịch vụ SQL Server |
| `ClassNotFoundException: com.microsoft.sqlserver.jdbc.SQLServerXADataSource` | Chưa copy driver JDBC vào GlassFish | Làm lại bước A6, nhớ **restart GlassFish** sau khi copy |
| `Failed to create the XA control connection` hoặc log nhắc tới `MSDTC` khi deploy | Chưa bật MS DTC / chưa cài `xp_sqljdbc_xa_install` trên SQL Server | Làm lại bước A7. Nếu vẫn không được (máy công ty/trường có thể khoá quyền cấu hình DTC), đổi `glassfish-resources.xml` sang khối "PHƯƠNG ÁN ĐƠN GIẢN HƠN" đã comment sẵn trong file (không cần XA/MSDTC) |
| Trang `/login` báo 404 | Context root không khớp — kiểm tra `finalName` trong `pom.xml` phải là `gamedesk-helpdesk` | Kiểm tra lại URL đúng `http://localhost:8080/gamedesk-helpdesk/login` (không phải `/GameDesk-Helpdesk-JavaEE/login`) |
| Ticket tạo xong không tự động xuất hiện ở hàng đợi Staff | JMS resource `jms/TicketQueue` chưa được tạo | Xem D4; nếu vẫn chưa kịp cấu hình JMS, đổi tạm sang gọi đồng bộ như hướng dẫn ở `docs/08_...md` mục 2.1 |
| NetBeans báo đỏ "cannot find symbol" ở các file `entity`, `dto` dù Build vẫn thành công | Chưa cài plugin Lombok cho NetBeans | Làm lại bước C2 |
| Email xác minh / OTP không thấy gửi tới hộp thư | `EMAIL_DEV_MODE = true` (mặc định) — hệ thống chỉ ghi log, không gửi thật | Mở log GlassFish, tìm dòng `[DEV_MODE EMAIL]` để lấy token/OTP thủ công khi test |
| `mvn clean compile` báo lỗi cú pháp | Code chưa build thử trong môi trường sinh ra nó (xem `docs/08_...md` mục 2.5) | Đọc dòng lỗi đầu tiên, sửa, build lại — thường chỉ 1-2 lỗi nhỏ |
| Chat/notification không realtime, phải F5 mới thấy (F9 không đạt) | (1) Trình duyệt/proxy công ty chặn giao thức WebSocket; (2) chưa đăng nhập lại sau khi deploy bản mới nên chưa có session cookie khi mở kết nối WS | Mở DevTools → Network → lọc `WS`, kiểm tra request tới `/ws/notify` có trả `101 Switching Protocols` không. Nếu trả `403`/đóng ngay: đăng xuất rồi đăng nhập lại (WS cần session cookie có sẵn TRƯỚC khi kết nối). Nếu không thấy request WS nào cả: kiểm tra Console có lỗi JS chặn `js/sidebar.js` không |
| Log GlassFish báo `WELD-001408` hoặc CDI không tìm thấy bean `ChatSocketRegistry`/`NotificationSocketRegistry` | Thiếu `WEB-INF/beans.xml` hoặc build cũ chưa đóng gói file này vào WAR | Kiểm tra `target/<war>/WEB-INF/beans.xml` có tồn tại sau khi build; nếu thiếu, `Clean and Build` lại toàn bộ project (bước C3) |
