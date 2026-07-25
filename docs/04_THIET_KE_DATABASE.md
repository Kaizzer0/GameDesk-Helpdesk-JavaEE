# PHẦN 4 — THIẾT KẾ CƠ SỞ DỮ LIỆU

Script đầy đủ: `database/schema.sql` (chạy 1 lần, tạo xong toàn bộ 20 bảng + 2 view + 2 procedure + 2 trigger + dữ liệu mẫu).

Tài khoản demo sau khi chạy script (mật khẩu đã bcrypt sẵn trong `INSERT`):

| Email | Mật khẩu | Vai trò |
|---|---|---|
| admin@garena-helpdesk.vn | Admin@123 | ADMIN |
| staff@garena-helpdesk.vn | Staff@123 | STAFF |
| user@garena-helpdesk.vn | User@123 | USER |

> `AppContextListener.java` cũng có thể tự seed 3 tài khoản này nếu bảng `users` rỗng khi GlassFish khởi động — chỉ cần chạy **một trong hai cách** (SQL script HOẶC để listener tự seed), không cần cả hai; nếu chạy SQL script trước, listener sẽ tự phát hiện đã có dữ liệu và bỏ qua.

## 1. Danh sách 20 bảng và lý do tồn tại

| # | Bảng | Lý do cần có |
|---|------|--------------|
| 1 | `users` | Bảng gốc cho 3 actor User/Staff/Admin + cột `current_workload` phục vụ |
| 2 | `email_verification_tokens` | UC-01: xác minh email sau đăng ký |
| 3 | `password_reset_tokens` | UC-05: OTP khôi phục mật khẩu |
| 4 | `games` | Chuẩn hóa danh mục game (tài liệu gốc thiếu, dùng `gameId` mà không có bảng gốc) |
| 5 | `ticket_categories` | Chuẩn hóa `type` của ticket + điều khiển routing (`target_queue`) cho , thay vì if-else hard-code |
| 6 | `tickets` | Bảng trung tâm — mọi nghiệp vụ xoay quanh đây |
| 7 | `ticket_attachments` | đính kèm ảnh/log |
| 8 | `ticket_messages` | **Bổ sung** — trao đổi 2 chiều User ↔ Staff (xem `01_PHAN_TICH_HE_THONG.md` mục 5.1) |
| 9 | `ticket_history` | **Bổ sung** — audit log dùng chung cho UC-11/UC-18/UC-19 |
| 10 | `notifications` | |
| 11 | `ratings` | |
| 12 | `canned_responses` | — mẫu trả lời + Dynamic Macro |
| 13 | `purchases` | cần dữ liệu lịch sử mua để tham chiếu (mở rộng sau nếu muốn kết hợp thêm điều kiện ngoài ngưỡng tiền) |
| 14 | `wallets` | — ví người dùng, dùng mẫu **shared primary key** với `users` |
| 15 | `wallet_transactions` | **Bổ sung** — sổ ghi từng lần cộng/trừ ví, phục vụ đối soát |
| 16 | `refund_requests` | Tách riêng khỏi `tickets` để không "phình" bảng ticket với các cột chỉ dành cho hoàn tiền |
| 17 | `blacklists` | |
| 18 | `incident_tickets` | — đánh dấu ticket nào là "master" của 1 vụ gộp |
| 19 | `sla_configs` | **Bổ sung** — UC-17, làm cho ngưỡng SLA trở thành dữ liệu cấu hình được |
| 20 | `faq_articles` | **Bổ sung** — Thư viện FAQ tự phục vụ |

## 2. Chi tiết cột, khóa, ràng buộc (tóm tắt — xem đầy đủ trong `schema.sql`)

### 2.1 `users`
| Cột | Kiểu | Ràng buộc |
|---|---|---|
| id | BIGINT | PK, IDENTITY(1,1) |
| email | NVARCHAR(150) | UNIQUE, NOT NULL |
| password_hash | NVARCHAR(100) | NOT NULL (BCrypt) |
| full_name | NVARCHAR(100) | NOT NULL |
| role | NVARCHAR(20) | NOT NULL, CHECK IN (USER,STAFF,ADMIN,SYSTEM) — SQL Server không có kiểu ENUM riêng như MySQL |
| status | NVARCHAR(30) | NOT NULL, CHECK IN (PENDING_VERIFICATION,ACTIVE,LOCKED,BANNED) |
| current_workload | INT | NOT NULL DEFAULT 0 — đồng bộ bởi tầng Service, KHÔNG cho sửa tay qua API |
| created_at, updated_at | DATETIME2 | |

### 2.2 `tickets` (bảng trung tâm)
| Cột | Kiểu | Ràng buộc |
|---|---|---|
| id | BIGINT | PK |
| ticket_code | NVARCHAR(30) | UNIQUE — dạng `TK-YYYYMMDD-NNN` |
| user_id | BIGINT | FK → users(id) |
| game_id | BIGINT | FK → games(id) |
| category_id | BIGINT | FK → ticket_categories(id) |
| staff_id | BIGINT NULL | FK → users(id) |
| priority | NVARCHAR(10) | CHECK IN (LOW,MEDIUM,HIGH) |
| escalation_level | TINYINT | DEFAULT 1, giá trị 1-3 |
| status | NVARCHAR(20) | CHECK IN (NEW,OPEN,PENDING,RESOLVED,CLOSED,MERGED) |
| sla_deadline | DATETIME2 | tính từ `sla_configs.response_hours` lúc tạo ticket |
| locked_by | BIGINT NULL | FK → users(id) — đồng bộ từ Singleton Bean |
| locked_until | DATETIME2 NULL | |
| merged_into_ticket_id | BIGINT NULL | **FK tự tham chiếu** → tickets(id) — thay thế mảng `childTicketIds[]` (vi phạm 1NF) trong tài liệu gốc |
| refund_requested | BIT | (MySQL trước đây dùng TINYINT(1), SQL Server có kiểu BIT chuyên cho boolean) |

Index: `idx_ticket_user`, `idx_ticket_staff`, `idx_ticket_status`, `idx_ticket_priority_status` (composite — phục vụ truy vấn Dashboard lọc đồng thời theo priority+status), `idx_ticket_game` (thêm qua ALTER, minh họa migration).

### 2.3 Các bảng còn lại

Xem đầy đủ cột/kiểu/ràng buộc trực tiếp trong `database/schema.sql` — mỗi `CREATE TABLE` đều có comment giải thích lý do các cột đặc biệt (ví dụ `actor_name_snapshot` trong `ticket_history` dùng để giữ tên hiển thị ngay cả khi actor là "System" không có row `User`).

## 3. Quan hệ (Relationship)

| Quan hệ | Loại | Ghi chú |
|---|---|---|
| users 1 — 1 wallets | 1-1 | **Shared Primary Key** — `wallets.user_id` vừa là PK vừa là FK, không sinh `id` riêng (đúng pattern JPA `@MapsId`) |
| users 1 — N tickets (User) | 1-N | 1 User có nhiều ticket |
| users 1 — N tickets (Staff) | 1-N | 1 Staff xử lý nhiều ticket (FK `staff_id` nullable) |
| tickets 1 — N ticket_messages | 1-N | |
| tickets 1 — N ticket_attachments | 1-N | |
| tickets 1 — N ticket_history | 1-N (nullable) | `ticket_id` có thể NULL cho sự kiện hệ thống không gắn ticket |
| tickets 1 — 1 ratings | 1-1 | `UNIQUE(ticket_id)` — 1 ticket chỉ đánh giá 1 lần |
| tickets 1 — 1 refund_requests | 1-1 | `UNIQUE(ticket_id)` |
| tickets 1 — 1 incident_tickets (chiều master) | 1-1 | `UNIQUE(master_ticket_id)` |
| tickets N — 1 tickets (self, merged_into_ticket_id) | N-1 tự tham chiếu | Nhiều ticket con trỏ về 1 ticket cha |
| games 1 — N tickets, purchases | 1-N | |
| ticket_categories 1 — N tickets | 1-N | |
| wallets 1 — N wallet_transactions | 1-N | |
| **Không có quan hệ N-N nào trong toàn bộ schema** | | Thiết kế nghiệp vụ không phát sinh nhu cầu bảng trung gian N-N — mọi liên kết nhiều-nhiều tiềm ẩn (ví dụ "1 Incident có nhiều ticket con") đều được giải quyết bằng khóa ngoại 1-N (`merged_into_ticket_id`) thay vì bảng nối, vì mỗi ticket con chỉ có thể thuộc về đúng 1 Incident cha tại một thời điểm |

## 4. View / Procedure / Trigger

| Đối tượng | Mục đích |
|---|---|
| `v_ticket_full` | Gộp sẵn thông tin ticket + user + staff + game + category + rating, dùng cho báo cáo/dashboard mà không cần JOIN lại nhiều lần |
| `v_staff_workload` | Tính nhanh workload + điểm trung bình từng Staff |
| `sp_release_expired_locks()` | Dọn các khóa ticket quá hạn (bổ trợ cho Singleton Bean, phòng trường hợp Staff tắt trình duyệt đột ngột) |
| `sp_staff_summary(staff_id)` | Thống kê nhanh 1 Staff — tiện khi debug/đối chiếu với API Dashboard |
| `trg_tickets_after_update` | Tự set `updated_at = SYSDATETIME()` — bảo hiểm ở tầng DB cho `@PreUpdate` bên JPA. T-SQL không có trigger kiểu BEFORE như MySQL, nên dùng AFTER UPDATE ghi đè lại cột ngay sau khi update xong |
| `trg_users_after_delete` | Chặn xóa Staff còn ticket chưa xử lý xong (dùng `ROLLBACK TRANSACTION` thay cho `SIGNAL SQLSTATE` của MySQL) — bảo vệ toàn vẹn dữ liệu ở tầng DB, bổ sung cho kiểm tra ở tầng Service |

## 5. Ghi chú quan trọng

Cột `tickets.internal_note` được thêm bằng lệnh `ALTER TABLE` **chỉ để minh họa cú pháp migration** theo đúng yêu cầu Phần 10 của đề bài — entity `Ticket.java` **chưa map** cột này. Nếu nhóm muốn dùng tính năng "ghi chú nội bộ Staff" thật, cần tự thêm field `internalNote` vào `Ticket.java` + expose qua API. Việc để trống có chủ đích, tránh gói giao nộp có API "ma" không ai gọi tới mà không ai biết vì sao nó tồn tại.
