# PHẦN 1 — PHÂN TÍCH HỆ THỐNG

## 0. Nguồn tài liệu đã đọc

Trước khi phân tích, đây là toàn bộ nguồn đã đối chiếu:

| # | Nguồn | Nội dung | Vai trò |
|---|-------|----------|---------|
| 1 | `Thiet ke he thong helpdesk.txt` | Tài liệu thiết kế nghiệp vụ gốc: 9 BF + 4 SF, mapping sang Java EE Bean | Nguồn nghiệp vụ ban đầu |
| 2 | Tài liệu Actor/Use Case (UC-01 → UC-20) | Actor, Use Case chi tiết, luồng giao diện (4 chính + 11 phụ) | Nguồn Use Case chi tiết hơn |
| 3 | `Ticket_System_Figma_File.zip` | Prototype React/Vite/Tailwind/shadcn **có thật, chạy được**, mock toàn bộ dữ liệu trong bộ nhớ trình duyệt, 21 màn hình | Nguồn **ground truth** về hành vi UI, trạng thái, quy tắc nghiệp vụ đã hiện thực |
| 4 | `use-case-summary.md`, `ticket-system-figma.md` (đính kèm trong file Figma) | Nhật ký các lần yêu cầu chỉnh sửa prototype (TASK 1-9…) | Giải thích *tại sao* prototype có hành vi như vậy |

**Quan trọng:** Không có source code backend nào được cung cấp trong lần trao đổi này (chỉ có prototype frontend). Toàn bộ backend Java EE trong gói này được sinh mới hoàn toàn (greenfield), không phải refactor từ code cũ.

Dự án đã được xác nhận là hệ thống helpdesk cho nền tảng game của **Garena** (ghi rõ trong `ticket-system-figma.md`), nên package gốc dùng `com.garena.helpdesk` thay vì tên chung chung.

---

## 1. Mục tiêu hệ thống

GameDesk là hệ thống quản lý ticket hỗ trợ kỹ thuật cho game thủ, có 3 mục tiêu cốt lõi:

1. **Người chơi (User)** gửi được yêu cầu hỗ trợ (lỗi kỹ thuật, tài khoản, hoàn tiền...), theo dõi tiến trình, trao đổi trực tiếp với nhân viên, và đánh giá chất lượng phục vụ sau khi đóng ticket.
2. **Nhân viên hỗ trợ (Staff)** xử lý ticket được điều phối tự động, tránh việc 2 người cùng nhận 1 ticket, dùng mẫu trả lời dựng sẵn để tăng tốc độ phản hồi, và gộp các ticket trùng lặp khi có sự cố diện rộng (ví dụ sập server).
3. **Quản trị viên (Admin)** giám sát toàn bộ hệ thống qua dashboard, cấu hình SLA, quản lý tài khoản/phân quyền, và chặn các định danh (IP/HWID/Email) có dấu hiệu gian lận.

Về mặt học thuật, đồ án còn có mục tiêu thứ 4: **minh họa đúng và đủ các loại EJB Bean** (Stateless, Stateful/Singleton, Message-Driven) đúng với nội dung học phần Lập trình ứng dụng Java EE — đây là lý do kiến trúc chọn EJB đầy đủ thay vì rút gọn về REST-only.

---

## 2. Actor / Use Case / Chức năng / Quy trình nghiệp vụ

### 2.1 Actor (4 vai trò)

| Actor | Mô tả | Vai trò trong hệ thống (Role enum) |
|-------|-------|--------------------------------------|
| **User** | Game thủ đã xác thực tài khoản | `Role.USER` |
| **Staff** | Nhân viên CSKH | `Role.STAFF` |
| **Admin** | Quản trị hệ thống | `Role.ADMIN` |
| **System** | Tác vụ nền tự động (routing, SLA daemon, refund engine) | `Role.SYSTEM` (dùng để đánh dấu hành động tự động trong audit log — actor_id = NULL, actor_name_snapshot = "System (...)")|

### 2.2 Danh sách Use Case (UC-01 → UC-20, đầy đủ theo tài liệu Actor/UC)

| UC | Tên | Actor | Trạng thái backend trong gói này |
|----|-----|-------|-----------------------------------|
| UC-01 | Đăng ký tài khoản | User | ✅ `AuthServlet /register` + email xác minh |
| UC-02 | Đăng nhập | User | ✅ `AuthServlet /login`, session-based |
| UC-03 | Tạo ticket mới | User | ✅ `TicketServlet POST /api/tickets` |
| UC-04 | Theo dõi ticket | User | ✅ `TicketServlet GET /api/tickets/{id}` |
| UC-05 | Khôi phục tài khoản (quên mật khẩu, OTP) | User | ✅ `AuthServlet /forgot-password /verify-otp /reset-password` |
| UC-06 | Đánh giá dịch vụ | User | ✅ `RatingServlet` |
| UC-07 | Yêu cầu hoàn tiền | User | ✅ tích hợp trong `TicketServlet` (refundRequested) + `RefundEngineService` |
| UC-08 | Mở lại ticket | User | ✅ `TicketServlet POST /{id}/reopen` |
| UC-09 | Xem queue ticket | Staff | ✅ `TicketServlet GET ?queue=1` |
| UC-10 | Nhận ticket (khóa) | Staff | ✅ `TicketServlet POST /{id}/receive` → `TicketLockService` (Singleton Bean) |
| UC-11 | Cập nhật trạng thái + Audit Log | Staff | ✅ `TicketServlet POST /{id}/status` → `AuditService` |
| UC-12 | Gửi phản hồi bằng Canned Response | Staff | ✅ `CannedResponseServlet` + `CannedResponseService.applyMacros()` |
| UC-13 | Escalate ticket (thủ công) | Staff | ✅ `TicketServlet POST /{id}/escalate` |
| UC-14 | Merge ticket trùng lặp | Staff | ✅ `MergeServlet` → `MergeService` |
| UC-15 | Tra cứu lịch sử User | Staff/Admin | ✅ `UserServlet GET /history?email=` |
| UC-16 | Xem Analytics Dashboard | Admin | ✅ `DashboardServlet` → `DashboardService` |
| UC-17 | Cấu hình SLA | Admin | ✅ `SlaConfigServlet` |
| UC-18 | Override trạng thái ticket | Admin | ✅ `TicketServlet POST /{id}/override` (bắt buộc lý do) |
| UC-19 | Xem lịch sử thay đổi ticket | Admin | ✅ nằm trong `TicketDetailDTO.history` (dùng chung `ticket_history`) |
| UC-20 | Xuất báo cáo | Admin | ✅ `ExportServlet` (CSV, có thể nâng cấp `.xlsx` bằng Apache POI) |

**20/20 Use Case trong tài liệu Actor/UC đều có Servlet + Service tương ứng.** Ngoài ra gói này bổ sung thêm 2 use case *ẩn* (có trong prototype/UI nhưng không được đặt mã UC chính thức — xem mục 5):

| UC bổ sung | Tên | Backend |
|---|---|---|
| UC-21 (đề xuất) | Trao đổi tin nhắn 2 chiều trên ticket | ✅ `TicketServlet POST /{id}/messages` + bảng `ticket_messages` |
| UC-22 (đề xuất) | Tra cứu Thư viện FAQ tự phục vụ | ✅ `FaqServlet` + bảng `faq_articles` |
| UC-23 (đề xuất) | Quản lý Blacklist + Filter | ✅ `BlacklistServlet` + `TicketBlacklistFilter` |

### 2.3 9 Business Feature + 4 System Feature (tài liệu 1)

Đã map 1-1 sang Service/Servlet — xem bảng đầy đủ tại `docs/09_API_LIST.md`. Tóm tắt:

| Mã | Tên | EJB Bean áp dụng | Class chính |
|----|-----|-------------------|--------------|
| | Đăng nhập/Đăng ký | Stateless | `AuthServiceImpl` |
| | Gửi ticket | Stateless | `TicketServiceImpl.createTicket` |
| | Tự động hoàn tiền | **Stateless** (đúng như tài liệu ghi) | `RefundEngineServiceImpl` |
| | Xem ticket đã gửi | Stateless | `TicketServiceImpl.myTickets` |
| | Thông báo | Stateless | `NotificationServiceImpl` |
| | Đánh giá dịch vụ | Stateless | `RatingServiceImpl` |
| | Auto-routing | **Message-Driven Bean** | `TicketRoutingMDB` + `TicketRoutingServiceImpl` |
| | Lock + SLA Escalation | **Singleton** (`@Lock(WRITE)`) + **Singleton `@Schedule`** | `TicketLockServiceImpl`, `SlaEscalationServiceImpl` |
| | Canned Response + thông báo | Stateless | `CannedResponseServiceImpl` |
| | Dashboard | Stateless + Cache | `DashboardServiceImpl` |
| | Bulk Merge | Stateless | `MergeServiceImpl` |
| | Blacklist CRUD | Stateless | `BlacklistServiceImpl` |
| | Filter | `jakarta.servlet.Filter` | `TicketBlacklistFilter` |

> Ghi chú: tài liệu gốc đề xuất dùng **Stateful Session Bean** cho "Account Recovery multi-step". Trong bản hiện thực, luồng UC-05 (quên mật khẩu) được đơn giản hóa thành 3 bước **không trạng thái** (forgot → verify-otp → reset, mỗi bước tự chứa đủ thông tin qua OTP/token) thay vì giữ Stateful Bean xuyên suốt phiên làm việc. Xem lý do tại mục 7 (Lỗi thiết kế / quyết định thay đổi).

### 2.4 Quy trình nghiệp vụ tổng thể (End-to-End)

```
User tạo ticket
   │
   ▼
TicketBlacklistFilter chặn theo IP nếu nằm trong Blacklist ──→ 403
   │ sạch
   ▼
TicketService.createTicket() lưu Ticket (status=NEW) + tính sla_deadline theo SlaConfig (UC-17)
   │
 ├──→ Nếu refundRequested=true: RefundEngineService.evaluate ( đồng bộ)
   │
   ▼
Gửi JMS message → TicketRoutingMDB ( BẤT ĐỒNG BỘ) → gán Staff ít việc nhất
   │
   ▼
SlaEscalationService (Singleton @Schedule mỗi 5 phút) quét ticket quá hạn → tự leo thang
   │
   ▼
Staff mở Queue (UC-09) → Nhận ticket → TicketLockService khóa 15 phút (UC-10)
   │
   ▼
Staff trao đổi qua ticket_messages, dùng Canned Response (UC-12) → đổi status
   │
   ▼
User nhận Notification → xác nhận RESOLVED → đánh giá (UC-06) → CLOSED
   │
   ▼
Dashboard Admin tổng hợp số liệu real-time (cache 5 phút)
```

---

## 3. Luồng hoạt động từng chức năng

Chi tiết luồng của cả 20 UC + 9 BF + 4 SF được trình bày trực tiếp trong Javadoc phía trên mỗi Service/Servlet tương ứng trong source code (ví dụ `TicketServiceImpl`, `RefundEngineServiceImpl`, `TicketLockServiceImpl`...), để nhóm luôn thấy quy tắc nghiệp vụ ngay tại nơi code hiện thực nó, tránh lệch pha giữa tài liệu và code theo thời gian. `docs/09_API_LIST.md` liệt kê input/output từng endpoint tương ứng.

---

## 4. Chức năng đã hoàn thành

**Trước khi vào gói này:** 0% có backend thật. Prototype Figma là ứng dụng React thuần client-side, toàn bộ dữ liệu (ticket, user, rating...) là mảng JavaScript trong bộ nhớ, mất khi tải lại trang — không có API, không có database, không có xác thực thật. Đây là điều **cần nói rõ với giảng viên**: phần "đã hoàn thành" trước đây chỉ là UI/UX prototype, không phải backend.

**Trong gói này (mới sinh ra):**

| Tầng | Trạng thái |
|------|------------|
| Entity (JPA) | ✅ 20/20 bảng |
| DAO | ✅ 20/20 entity (12 DAO có query riêng, 6 entity đơn giản dùng `GenericJpaDao`, 2 entity token dùng DAO riêng) |
| Service | ✅ 18 service bao phủ toàn bộ BF/SF/UC |
| Controller (Servlet) | ✅ 15 servlet |
| Filter/Listener | ✅ 3 filter, 1 listener |
| DTO/Mapper | ✅ 18 DTO, 6 mapper |
| Database script | ✅ đầy đủ DDL + sample data + view + procedure + trigger |
| JSP UI | ✅ **20/20 màn hình có logic AJAX hoạt động thật**, gọi đúng các API đã liệt kê trong `docs/09_API_LIST.md`. Giao diện dùng Bootstrap mặc định, nhóm có thể tự trau chuốt CSS chi tiết theo đúng màu sắc/bố cục của Figma prototype nếu muốn đẹp hơn cho buổi bảo vệ — phần logic/dữ liệu đã đầy đủ |

## 5. Chức năng còn thiếu trong tài liệu gốc (đã bổ sung trong gói này)

Đây là phần **quan trọng nhất** cần nhóm lưu ý khi báo cáo, vì đây là các khoảng trống thật sự giữa tài liệu thiết kế và sản phẩm (prototype + yêu cầu) đã được phát hiện qua đối chiếu:

1. **Trao đổi tin nhắn (Ticket conversation thread).** Actor description ghi rõ User "Trao đổi với nhân viên hỗ trợ", UC-04 nhắc "toàn bộ lịch sử trao đổi", giao diện Staff Workspace có "khung trò chuyện" — nhưng **không có BF/SF nào, không có bảng dữ liệu nào** cho việc này trong tài liệu 1. Đã bổ sung bảng `ticket_messages` + `TicketService.sendMessage()`.
2. **Lịch sử/Audit Log riêng biệt.** UC-11 (ghi audit khi đổi trạng thái), UC-18 (Override), UC-19 (xem lịch sử) đều cần một bảng log, nhưng tài liệu 1 không định nghĩa bảng nào cho việc này. Đã bổ sung `ticket_history` dùng chung cho mọi hành động (kể cả hành động hệ thống không gắn với ticket cụ thể, ví dụ đổi cấu hình SLA).
3. **Thư viện FAQ tự phục vụ.** Giao diện phụ 3 của luồng User ("Trang Thư viện câu hỏi") và màn hình `user-knowledge-base` trong prototype có thật, nhưng không có bảng dữ liệu hay BF/SF nào tương ứng. Đã bổ sung bảng `faq_articles` + `FaqService`.
4. **Cấu hình SLA (UC-17).** nhắc "quá 30 phút" như một hằng số cố định, nhưng UC-17 lại yêu cầu Admin **cấu hình được** thời gian phản hồi theo từng mức ưu tiên — hai điều này mâu thuẫn nếu SLA bị hard-code. Đã bổ sung bảng `sla_configs` để 30 phút (hay bất kỳ con số nào) trở thành dữ liệu cấu hình được, không phải hằng số trong code.
5. **Khôi phục mật khẩu (UC-05).** Không tồn tại trong tài liệu 1 (chỉ có ở tài liệu Actor/UC). Đã bổ sung `email_verification_tokens`, `password_reset_tokens`, luồng OTP 3 bước.
6. **Đính kèm file/ảnh khi tạo ticket.** có nhắc "đính kèm ảnh/log" nhưng không có bảng lưu file. Đã bổ sung `ticket_attachments`.
7. **Bảng danh mục game/loại ticket.** Tài liệu 1 dùng `gameId`, `type` như chuỗi tự do, không có bảng danh mục — khiến (routing theo type) không thể cấu hình được nếu không hard-code chuỗi so khớp trong code. Đã bổ sung `games`, `ticket_categories` (có cột `target_queue` để tra cứu thay vì if-else).
8. **Sổ ghi ví (Wallet ledger).** chỉ nhắc "cộng ví" nhưng không có cách nào đối soát từng lần cộng/trừ. Đã bổ sung `wallet_transactions`.

## 6. Chức năng trùng lặp / không nhất quán giữa các tài liệu

Sau khi đối chiếu kỹ, **không có chức năng nghiệp vụ nào thực sự bị trùng lặp/thừa** — bộ tính năng nhìn chung mạch lạc. Tuy nhiên có **trùng lặp trong cách đặt mã số**, dễ gây nhầm lẫn khi 3 tài liệu dùng 3 hệ mã khác nhau cho cùng 1 chức năng:

| Chức năng | Mã trong tài liệu 1 | Mã trong tài liệu Actor/UC (danh sách cuối) | Use Case tương ứng |
|---|---|---|---|
| Dashboard Admin | | | UC-16 |
| Bulk Merge | | | UC-14 |
| Nhận ticket | (gộp trong ) | F9 | UC-10 |
| Xử lý + thông báo | (gộp trong ) | F10 | — |
| Canned Response | (gộp trong ) | | UC-12 |

**Phát hiện đáng chú ý:** trong danh sách tổng hợp cuối tài liệu Actor/UC (khối "USER / STAFF / ADMIN" liệt kê →), ** (Blacklist) và (Filter) hoàn toàn biến mất** — không có mã BF/SF nào cho chúng, và cũng không có UC-01→UC-20 nào mô tả nghiệp vụ blacklist. Nghĩa là tài liệu Actor/UC (được viết sau, chi tiết hơn) đã **thu hẹp phạm vi** so với tài liệu 1 ở đúng 2 tính năng này. Vì đây là 2 tính năng rẻ để cài đặt (CRUD đơn giản + 1 điều kiện WHERE) và có giá trị chống spam/gian lận thật, gói này **giữ lại** thay vì bỏ, đồng thời bổ sung UC-23 (đề xuất) để lấp khoảng trống Use Case.

**Khuyến nghị cho nhóm:** khi nộp báo cáo, nên dùng **một hệ mã số duy nhất** — khuyến nghị dùng UC-01 → UC-23 (đã mở rộng) làm chuẩn vì đây là hệ mã chi tiết nhất, dễ trace sang test case nhất.

## 7. Lỗi thiết kế / mâu thuẫn phát hiện được và quyết định xử lý

| # | Vấn đề | Vị trí | Quyết định trong gói này | Vì sao |
|---|--------|--------|-----------------------------|--------|
| 1 | Tài liệu 1 mục 1 ghi công nghệ là **Spring Boot 3.x + Java EE**, nhưng mục 6 lại mô tả toàn bộ kiến trúc bằng **EJB Bean** (Stateless/Stateful/Singleton/MDB) — Spring Boot và EJB là 2 mô hình quản lý bean khác nhau, không dùng chung theo kiểu "vừa Spring vừa EJB" trong 1 ứng dụng cỡ đồ án. | Mục 1 vs Mục 6, 7 | Chọn **thuần Java EE 8 / EJB**, bỏ Spring Boot hoàn toàn | Đề bài yêu cầu chạy trên NetBeans + GlassFish, và toàn bộ phần "lý do kỹ thuật" trong tài liệu 1 (mục 6) chỉ có ý nghĩa nếu dùng EJB thật (Spring không có khái niệm Stateless/Singleton/MDB bean theo đúng nghĩa Java EE) |
| 2 | Tài liệu 1 đề xuất **React 18 + Redis + JMS(ActiveMQ)** như hạ tầng độc lập — không khớp với 1 ứng dụng WAR triển khai trên GlassFish theo kiểu JSP/Servlet truyền thống mà đề bài yêu cầu. | Mục 1, mục 9 | Đổi frontend sang **JSP + JSTL + Bootstrap + AJAX** (gọi Servlet trả JSON); bỏ Redis độc lập (dùng `CacheService` in-memory, có thể thay bằng Redis sau nếu muốn); dùng **JMS tích hợp sẵn trong GlassFish** (`jmsra` resource adapter) thay vì cài ActiveMQ rời | Đúng yêu cầu đề bài (NetBeans/GlassFish/JSP/Servlet), giảm số hệ thống ngoài phải cài đặt/vận hành trong thời gian làm đồ án |
| 3 | Quy tắc tự động hoàn tiền trong tài liệu 1 là **"mua < 14 ngày VÀ chơi < 2 giờ"**, nhưng prototype thực tế (đã xác nhận trong `ticket-system-figma.md`, TASK 8) hiện thực quy tắc **"số tiền ≤ 500.000đ thì tự duyệt"** — đây là 2 chính sách hoàn toàn khác nhau. | Tài liệu 1 mục 3 vs prototype `evaluateRefund` | Chọn **ngưỡng 500.000đ** làm quy tắc chính thức (đã ghi rõ trong memory dự án là quyết định trước đó), vì đây là quy tắc đã được xác nhận và hiện thực trong sản phẩm thật | Prototype là nguồn "ground truth" khi tài liệu và sản phẩm mâu thuẫn; ngưỡng tiền cũng dễ demo, dễ giải thích trước hội đồng hơn công thức 2 điều kiện |
| 4 | Cơ chế khóa ticket ghi "Singleton Bean **in-memory, không cần DB**" — nhưng nếu không có gì trong DB, các màn hình khác (ví dụ danh sách hàng đợi của Staff khác) không có cách nào biết ticket đang bị khóa để hiển thị. | Tài liệu 1 mục 9 | Dùng **hybrid**: `ConcurrentHashMap` trong Singleton Bean là nguồn quyết định tranh chấp (đúng lý do kỹ thuật gốc — thread-safe, không cần round-trip DB), đồng thời đồng bộ `locked_by`/`locked_until` xuống bảng `tickets` chỉ để hiển thị | Giữ đúng lý do kỹ thuật gốc (tránh race condition) nhưng vá lỗ hổng hiển thị mà tài liệu gốc không lường tới |
| 5 | `IncidentTicket(..., childTicketIds[])` — lưu **mảng ID** trong 1 cột là vi phạm 1NF (First Normal Form), không phải thiết kế quan hệ chu�ẩn. | Tài liệu 1 mục 5 | Thay bằng khóa ngoại tự tham chiếu `tickets.merged_into_ticket_id` (mỗi ticket con trỏ thẳng về ticket cha) | Đúng chuẩn 1NF, truy vấn "các ticket con của 1 master" chỉ là 1 câu `WHERE merged_into_ticket_id = ?` thay vì phải parse mảng |
| 6 | đề xuất **Stateful Session Bean** cho khôi phục tài khoản nhiều bước — nhưng Stateful Bean gắn với 1 phiên EJB cụ thể, không phù hợp khi luồng thực tế đi qua nhiều lần load trang khác nhau (email → click link → nhập OTP ở máy/trình duyệt khác) như UC-05 mô tả. | Tài liệu 1 mục 6 | Đổi sang **OTP + token stateless** (bảng `password_reset_tokens`), không dùng Stateful Bean | Stateful Bean yêu cầu client giữ đúng 1 EJB reference xuyên suốt — không khả thi với luồng "mở email ở thiết bị khác" |
| 7 | Trùng lặp mã số BF/SF/UC giữa 2 tài liệu (xem mục 6) | — | Chuẩn hóa theo UC-01→UC-23 | Xem mục 6 |
| 8 | Thiếu bảng cho 8 khoảng trống nêu ở mục 5 | — | Bổ sung 8 bảng | Xem mục 5 |
| 9 | Không có cơ chế nào tự động hạ `current_workload` của Staff khi ticket đóng — nếu chỉ tăng lúc gán mà không giảm lúc đóng, chỉ số "cân bằng tải" sẽ sai dần theo thời gian. | Phát sinh khi thiết kế Service | `TicketService.updateStatus` tự giảm `currentWorkload` khi ticket chuyển RESOLVED/CLOSED | Đảm bảo luôn điều phối đúng theo tải thực tế |

---

*Xem tiếp: `02_KIEN_TRUC_BACKEND.md`, `03_CONG_NGHE.md`, `04_THIET_KE_DATABASE.md`.*
