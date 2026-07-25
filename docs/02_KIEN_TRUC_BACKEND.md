# PHẦN 2 — KIẾN TRÚC BACKEND

## 1. Mô hình phân tầng

```
┌─────────────────────────────────────────────────────────────┐
│  PRESENTATION LAYER                                          │
│  JSP + JSTL + Bootstrap 5 (render trang) + AJAX (fetch API)  │
└───────────────────────────┬───────────────────────────────────┘
                             │ HTTP (session cookie JSESSIONID)
┌───────────────────────────▼───────────────────────────────────┐
│  FILTER LAYER                                                 │
│  AuthenticationFilter → RoleAuthorizationFilter →              │
│ TicketBlacklistFilter │
└───────────────────────────┬───────────────────────────────────┘
┌───────────────────────────▼───────────────────────────────────┐
│  CONTROLLER LAYER (Servlet)                                   │
│  AuthServlet, TicketServlet, NotificationServlet,              │
│  RatingServlet, CannedResponseServlet, BlacklistServlet,       │
│  DashboardServlet, FaqServlet, MergeServlet, ExportServlet,    │
│  UserServlet, SlaConfigServlet, PageServlet (JSP routing)      │
│  → chỉ lo: đọc request, gọi Service, đóng gói JSON response    │
└───────────────────────────┬───────────────────────────────────┘
┌───────────────────────────▼───────────────────────────────────┐
│  SERVICE LAYER (EJB)                                           │
│  Stateless: Auth, Ticket, Notification, Rating, Canned,        │
│             Blacklist, Merge, Dashboard, Faq, Export,           │
│ RefundEngine , TicketRouting ( logic) │
│ Singleton: TicketLockService ( lock), SlaEscalationService │
│ ( daemon, @Schedule), InMemoryCacheService │
│ MDB: TicketRoutingMDB ( lắng nghe JMS) │
│  → toàn bộ business rule, transaction, ghi audit log nằm ở đây  │
└───────────────────────────┬───────────────────────────────────┘
┌───────────────────────────▼───────────────────────────────────┐
│  DAO LAYER (EJB Stateless)                                     │
│  BaseDao<T,ID> → AbstractJpaDao → 12 DAO nghiệp vụ riêng        │
│  + GenericJpaDao cho 6 entity chỉ cần CRUD thuần                │
└───────────────────────────┬───────────────────────────────────┘
┌───────────────────────────▼───────────────────────────────────┐
│  JPA ENTITY LAYER                                               │
│  20 @Entity, jakarta.persistence, EntityManager (JTA)            │
└───────────────────────────┬───────────────────────────────────┘
┌───────────────────────────▼───────────────────────────────────┐
│  DATABASE (SQL Server 2019+)                                    │
└───────────────────────────────────────────────────────────────┘
```

Ngoài trục dọc này còn có 2 luồng riêng chạy song song:

* **JMS Queue** (`jms/TicketQueue`) — TicketService gửi message sau khi lưu ticket, `TicketRoutingMDB` xử lý bất đồng bộ .
* **EJB Timer Service** (`@Schedule`) — `SlaEscalationServiceImpl` tự chạy mỗi 5 phút, không cần request nào kích hoạt ( SLA Daemon).

## 2. Vì sao chọn mô hình này

* **Servlet mỏng, Service dày (thin controller / fat service).** Servlet không chứa business rule — dễ viết unit test cho Service mà không cần khởi động Servlet container, và nhiều Servlet có thể dùng lại 1 Service (ví dụ AJAX và JSP form cùng gọi `TicketService`).
* **DAO tách khỏi Service.** Cho phép đổi cách truy vấn (ví dụ thêm cache, đổi sang Criteria API) mà không đụng vào business rule; đúng nguyên tắc Single Responsibility mà tài liệu gốc đã áp dụng đúng cho .
* **EJB thay vì Spring.** Đề bài chạy trên NetBeans + GlassFish — GlassFish 8.0+ là runtime chuẩn Jakarta EE 11, có sẵn EJB Container, JTA, JMS, Timer Service **miễn phí, không cần thêm dependency nào**. Dùng Spring trên GlassFish tuy khả thi về mặt kỹ thuật nhưng làm mất đi toàn bộ giá trị học thuật của một đồ án "Lập trình ứng dụng Java EE" (không còn gì để phân biệt Stateless/Stateful/Singleton/MDB nữa).
* **JSP/Servlet thay vì SPA (React).** Đề bài liệt kê rõ Servlet, JSP, JSTL, Bootstrap, AJAX — đây là kiến trúc MVC nhiều trang (multi-page), phù hợp để nhóm 3 người demo và bảo vệ đồ án theo đúng khung chương trình học, thay vì phải vận hành thêm 1 build pipeline Vite/React riêng biệt cùng lúc.
* **Session-based Authentication (HttpSession) thay vì JWT.** Vì kiến trúc là JSP/Servlet server-side, không phải SPA gọi REST API độc lập, nên không có nhu cầu thực sự cho JWT (JWT giải quyết vấn đề "server không giữ trạng thái" — nhưng ở đây server render trang, vốn đã cần trạng thái phiên). Dùng session giảm độ phức tạp: không cần xử lý refresh token, không cần lo XSS đánh cắp JWT lưu localStorage.

## 3. Nguyên tắc xử lý transaction

Toàn bộ Service Bean dùng **Container-Managed Transaction (CMT)** mặc định của EJB (`TransactionAttributeType.REQUIRED`) — không cần khai báo `@TransactionAttribute` tường minh trừ khi cần hành vi khác (ví dụ `RefundEngineServiceImpl` chạy trong 1 transaction để đảm bảo "cộng ví" và "đổi trạng thái ticket" cùng thành công hoặc cùng thất bại). GlassFish tự rollback nếu có `RuntimeException` không bị bắt — đây là lý do toàn bộ exception nghiệp vụ (`AppException` và các lớp con) đều là `RuntimeException`, không phải checked exception.

## 4. Luồng bất đồng bộ không chặn phản hồi HTTP

Khi User bấm "Gửi ticket", quy trình đồng bộ (trả response ngay) chỉ gồm: validate → lưu ticket → lưu audit log → gửi 1 JMS message. Việc **tìm Staff phù hợp và gán ticket** xảy ra sau đó, trong `TicketRoutingMDB`, không nằm trong request-response ban đầu — đúng yêu cầu "không làm chậm UI khi submit ticket" trong tài liệu gốc.

Tương tự, việc quét SLA vi phạm chạy độc lập theo `@Schedule`, không phụ thuộc có request nào đang chạy hay không — kể cả khi không ai đang dùng hệ thống, Admin vẫn nhận được thông báo leo thang đúng giờ.
