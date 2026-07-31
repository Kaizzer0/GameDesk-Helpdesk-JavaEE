# PHẦN 11 — DANH SÁCH API

Mọi response đều bọc trong `ApiResponse<T>`: `{ "success": boolean, "message": string|null, "data": T|null }`.
Xác thực bằng session cookie (`JSESSIONID`) — không cần header `Authorization`.

## Auth (`AuthServlet` — `/api/auth/*`)

| Method | URL | Input (JSON body / query) | Output | UC/BF |
|---|---|---|---|---|
| POST | `/api/auth/register` | `{email, password, fullName}` | `UserDTO` | UC-01 |
| POST | `/api/auth/verify-email?token=` | — | — | UC-01 |
| POST | `/api/auth/login` | `{email, password}` | `UserDTO` (tạo session) | UC-02 |
| POST | `/api/auth/logout` | — | — | — |
| GET | `/api/auth/me` | — | `UserDTO` hoặc 401 | — |
| POST | `/api/auth/forgot-password?email=` | — | — | UC-05 |
| POST | `/api/auth/verify-otp` | `{email, otp}` | `resetToken: string` | UC-05 |
| POST | `/api/auth/reset-password` | `{resetToken, newPassword}` | — | UC-05 |

## Ticket (`TicketServlet` — `/api/tickets/*`)

| Method | URL | Input | Output | UC/BF |
|---|---|---|---|---|
| GET | `/api/tickets?mine=1` | — | `List<TicketListItemDTO>` | UC-04 |
| GET | `/api/tickets?queue=1&status=&priority=` | — | `List<TicketListItemDTO>` (của Staff đang đăng nhập) | UC-09 |
| GET | `/api/tickets?status=PENDING_ASSIGNMENT` | — | `List<TicketListItemDTO>` (danh sách chờ phân công) | — |
| GET | `/api/tickets?status=&priority=&keyword=&page=` | — | `List<TicketListItemDTO>` (tìm kiếm toàn cục) | — |
| GET | `/api/tickets/{id}` | — | `TicketDetailDTO` | UC-04 |
| POST | `/api/tickets` | `TicketCreateRequest` | `TicketDetailDTO` (Lưu ý: status=PENDING_ASSIGNMENT, không tự động gán) | UC-03, UC-07 (nếu refundRequested) |
| POST | `/api/tickets/{id}/assign` | `{staffId}` | — | Quản trị viên thủ công phân công vé |
| POST | `/api/tickets/{id}/receive` | — | — | UC-10 |
| POST | `/api/tickets/{id}/release` | — | — | |
| POST | `/api/tickets/{id}/status` | `{status, reason}` | — | UC-11 |
| POST | `/api/tickets/{id}/reopen` | `{reason}` | — | UC-08 |
| POST | `/api/tickets/{id}/messages` | `{message}` | — | (bổ sung, xem `01_...` mục 5.1) |
| POST | `/api/tickets/{id}/escalate` | `{level, reason}` | — | UC-13 |
| POST | `/api/tickets/{id}/override` | `{status, reason}` | — | UC-18 |

## Notification (`NotificationServlet` — `/api/notifications/*`)

| Method | URL | Input | Output | UC/BF |
|---|---|---|---|---|
| GET | `/api/notifications?page=` | — | `{items: List<NotificationDTO>, unreadCount}` | |
| POST | `/api/notifications/{id}/read` | — | — | |
| POST | `/api/notifications/read-all` | — | — | |

## Rating (`RatingServlet` — `/api/ratings/*`)

| Method | URL | Input | Output | UC/BF |
|---|---|---|---|---|
| POST | `/api/ratings/{ticketId}` | `{score, comment}` | — | UC-06 |

## Canned Response (`CannedResponseServlet` — `/api/canned-responses/*`)

| Method | URL | Input | Output | UC/BF |
|---|---|---|---|---|
| GET | `/api/canned-responses?keyword=` | — | `List<CannedResponseDTO>` | UC-12 |
| POST | `/api/canned-responses` | `{shortcut, title, bodyTemplate}` | `CannedResponseDTO` | UC-12 |

## Blacklist (`BlacklistServlet` — `/api/blacklist/*`, chỉ Admin)

| Method | URL | Input | Output | UC/BF |
|---|---|---|---|---|
| GET | `/api/blacklist` | — | `List<BlacklistDTO>` | |
| POST | `/api/blacklist` | `{identifier, type, reason, expiresAt}` | `BlacklistDTO` | |
| DELETE | `/api/blacklist/{id}` | — | — | |

## Merge (`MergeServlet` — chỉ Staff/Admin)

| Method | URL | Input | Output | UC/BF |
|---|---|---|---|---|
| POST | `/api/merge` | `{masterTicketId, childTicketIds[], resolution}` | — | UC-14 |

## Dashboard (`DashboardServlet` — chỉ Staff/Admin)

| Method | URL | Input | Output | UC/BF |
|---|---|---|---|---|
| GET | `/api/dashboard/stats` | — | `DashboardStatsDTO` | UC-16 |

## FAQ (`FaqServlet` — công khai)

| Method | URL | Input | Output | UC/BF |
|---|---|---|---|---|
| GET | `/api/faq?keyword=&category=` | — | `List<FaqDTO>` | (bổ sung) |
| GET | `/api/faq/{id}` | — | `FaqDTO` (tăng view_count) | (bổ sung) |

## User / Account (`UserServlet` — `/api/users/*`)

| Method | URL | Input | Output | UC/BF |
|---|---|---|---|---|
| GET | `/api/users?role=STAFF` | — | `List<UserDTO>` | Quản lý tài khoản |
| GET | `/api/users/history?email=` | — | `List<TicketListItemDTO>` | UC-15 |
| POST | `/api/users/{id}/status` (Admin) | `{status}` | — | Quản lý tài khoản |
| POST | `/api/users/{id}/role` (Admin) | `{role}` | — | Quản lý tài khoản |

## SLA Config (`SlaConfigServlet` — chỉ Admin ghi)

| Method | URL | Input | Output | UC/BF |
|---|---|---|---|---|
| GET | `/api/sla-config` | — | `List<SlaConfig>` | UC-17 |
| POST | `/api/sla-config` | `{priority, responseHours}` | — | UC-17 |

## Export (`ExportServlet` — chỉ Admin)

| Method | URL | Input | Output | UC/BF |
|---|---|---|---|---|
| GET | `/api/export/tickets?from=YYYY-MM-DD&to=YYYY-MM-DD` | — | file `.csv` (tải xuống) | UC-20 |

## Catalog (`CatalogServlet` — dữ liệu tra cứu cho dropdown)

| Method | URL | Input | Output | UC/BF |
|---|---|---|---|---|
| GET | `/api/games` | — | `List<Game>` | UC-03 |
| GET | `/api/ticket-categories` | — | `List<TicketCategory>` | UC-03 |

## Audit toàn hệ thống (`AuditServlet` — chỉ Admin)

| Method | URL | Input | Output | UC/BF |
|---|---|---|---|---|
| GET | `/api/audit?keyword=&page=` | — | `List<HistoryDTO>` | UC-19 (phạm vi toàn hệ thống, khác với lịch sử riêng từng ticket) |

## Trang JSP (`PageServlet` — không phải API, trả HTML)

`/login`, `/register`, `/forgot-password`, `/verify-otp`, `/reset-password`, `/verify-email`,
`/user-dashboard`, `/user-create-ticket`, `/user-ticket-detail`, `/user-knowledge-base`,
`/staff-queue`, `/staff-workspace`, `/staff-merge`, `/staff-history`,
`/admin-dashboard`, `/admin-settings`, `/admin-accounts`, `/admin-audit`

## WebSocket realtime (`com.garena.helpdesk.websocket` — thêm sau bản audit đầu, không dùng REST)

Yêu cầu client đã đăng nhập (có session cookie JSESSIONID) trước khi mở kết nối — xem
`HttpSessionConfigurator`. Không authorization qua header, hoàn toàn dựa vào HttpSession có sẵn.

| Endpoint | Chiều | Payload đẩy về client | UC/BF |
|---|---|---|---|
| `ws(s)://host/ctx/ws/chat/{ticketId}` | Server → Client | `{"type":"message","data": MessageDTO}` mỗi khi có ai gửi tin nhắn mới trên ticket này (`TicketServiceImpl.sendMessage`) | BF9/BF10, UC10/UC11 |
| `ws(s)://host/ctx/ws/notify` | Server → Client | `{"type":"notification","data": NotificationDTO,"unreadCount": n}` mỗi khi `NotificationService.notifyUser(...)` được gọi (assign, đổi trạng thái, escalate, merge, refund tự động...) | BF5, BF7, BF8 |

Luồng nghiệp vụ thật (lưu DB, khoá ticket, ghi audit) vẫn đi qua REST như cũ; 2 kênh trên chỉ
dùng để **đẩy (push)** dữ liệu đã lưu thành công ra các client đang mở, thay thế polling 30 giây.

