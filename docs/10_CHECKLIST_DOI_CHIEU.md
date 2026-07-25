# PHẦN 12 — CHECK PROJECT (Đối chiếu chéo)

## 1. 100% Use Case → có Backend

| UC | Servlet/Endpoint | Service | Bảng dữ liệu chính | Đạt |
|---|---|---|---|---|
| UC-01 | `AuthServlet /register /verify-email` | AuthService | users, email_verification_tokens | ✅ |
| UC-02 | `AuthServlet /login` | AuthService | users | ✅ |
| UC-03 | `TicketServlet POST /` | TicketService | tickets, ticket_attachments | ✅ |
| UC-04 | `TicketServlet GET /{id}`, `?mine=1` | TicketService | tickets, ticket_messages, ticket_history | ✅ |
| UC-05 | `AuthServlet /forgot-password /verify-otp /reset-password` | AuthService | password_reset_tokens | ✅ |
| UC-06 | `RatingServlet` | RatingService | ratings | ✅ |
| UC-07 | `TicketServlet POST /` (refundRequested) | RefundEngineService | refund_requests, wallet_transactions | ✅ |
| UC-08 | `TicketServlet POST /{id}/reopen` | TicketService | tickets, ticket_history | ✅ |
| UC-09 | `TicketServlet GET ?queue=1` | TicketService | tickets | ✅ |
| UC-10 | `TicketServlet POST /{id}/receive` | TicketLockService | tickets | ✅ |
| UC-11 | `TicketServlet POST /{id}/status` | TicketService, AuditService | ticket_history | ✅ |
| UC-12 | `CannedResponseServlet` | CannedResponseService | canned_responses | ✅ |
| UC-13 | `TicketServlet POST /{id}/escalate` | TicketService | tickets, ticket_history | ✅ |
| UC-14 | `MergeServlet` | MergeService | incident_tickets, tickets | ✅ |
| UC-15 | `UserServlet GET /history` | UserService | tickets | ✅ |
| UC-16 | `DashboardServlet` | DashboardService | tickets, ratings, users (aggregation) | ✅ |
| UC-17 | `SlaConfigServlet` | SlaConfigService | sla_configs | ✅ |
| UC-18 | `TicketServlet POST /{id}/override` | TicketService | tickets, ticket_history | ✅ |
| UC-19 | (nằm trong `TicketDetailDTO.history`) | TicketService | ticket_history | ✅ |
| UC-20 | `ExportServlet` | ExportService | tickets (query trực tiếp) | ✅ |
| UC-21 (bổ sung) | `TicketServlet POST /{id}/messages` | TicketService | ticket_messages | ✅ |
| UC-22 (bổ sung) | `FaqServlet` | FaqService | faq_articles | ✅ |
| UC-23 (bổ sung) | `BlacklistServlet`, `TicketBlacklistFilter` | BlacklistService | blacklists | ✅ |

**23/23 Use Case (20 gốc + 3 bổ sung) đều có Servlet + Service + bảng dữ liệu tương ứng.**

## 2. 100% Backend (Service) → có Database

Toàn bộ 18 Service đều thao tác qua DAO/EntityManager xuống SQL Server — không có Service nào chỉ trả dữ liệu giả/hard-code (kể cả `FaqService`, `BlacklistService` đều đọc/ghi bảng thật). Danh sách 20 bảng ↔ Service sử dụng: xem `04_THIET_KE_DATABASE.md` mục 1.

## 3. 100% Database → phục vụ Use Case

| Bảng | Được dùng bởi UC nào |
|---|---|
| users | UC-01, 02, 09, 10, 15, và mọi UC cần xác thực |
| email_verification_tokens | UC-01 |
| password_reset_tokens | UC-05 |
| games | UC-03 (chọn game khi tạo ticket) |
| ticket_categories | UC-03, (routing) |
| tickets | Hầu hết mọi UC |
| ticket_attachments | UC-03 |
| ticket_messages | UC-04, UC-21 (bổ sung) |
| ticket_history | UC-11, UC-13, UC-18, UC-19 |
| notifications | (nền tảng cho mọi thông báo trong các UC khác) |
| ratings | UC-06 |
| canned_responses | UC-12 |
| purchases | (dữ liệu tham chiếu mở rộng cho Refund Engine) |
| wallets | UC-07 |
| wallet_transactions | UC-07 |
| refund_requests | UC-07 |
| blacklists | UC-23 (bổ sung) |
| incident_tickets | UC-14 |
| sla_configs | UC-17 |
| faq_articles | UC-22 (bổ sung) |

**Không có bảng "mồ côi" nào (bảng tồn tại nhưng không Use Case nào dùng tới).** Ngoại lệ đã ghi chú rõ: cột `tickets.internal_note` (thêm qua `ALTER TABLE` để minh họa migration) hiện chưa được entity/API nào sử dụng — xem `04_THIET_KE_DATABASE.md` mục 5.

## 4. Rà soát kỹ thuật đã thực hiện trên toàn bộ code

* Đối chiếu **155 file Java**: 100% câu lệnh `import com.garena.helpdesk.*` trỏ đến đúng 1 file tồn tại trong project (không có import "ma").
* Đối chiếu **34 interface DAO/Service**: mỗi interface có đúng 1 lớp `implements` (trừ `BaseDao` — được cài đặt gián tiếp qua `AbstractJpaDao`, đúng như thiết kế generic).
* **Chưa** chạy được `mvn compile` thật trong môi trường soạn thảo (không có quyền truy cập Maven Central) — xem hướng dẫn build đầu tiên tại `08_CHUYEN_DOI_SOURCE.md` mục 2.5.
