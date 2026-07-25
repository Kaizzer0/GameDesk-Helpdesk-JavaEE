# PHẦN 7 — CẤU TRÚC THƯ MỤC NETBEANS

```
GameDesk-Helpdesk-JavaEE/
├── pom.xml                                 # Maven project (NetBeans mở trực tiếp qua "Open Project")
├── database/
│   └── schema.sql                          # Chạy 1 lần trên SQL Server trước khi deploy
├── docs/                                   # Toàn bộ tài liệu Phần 1-13
├── src/main/java/com/garena/helpdesk/
│   ├── entity/         # 20 @Entity JPA + 9 enum — ánh xạ 1-1 với bảng CSDL
│   ├── dto/             # Data Transfer Object — dữ liệu ra/vào API, KHÔNG bao giờ để lộ Entity trực tiếp
│   ├── mapper/           # Chuyển đổi Entity <-> DTO (thủ công, tĩnh — không dùng MapStruct để giảm phụ thuộc)
│   ├── dao/               # Interface DAO (BaseDao + 12 DAO nghiệp vụ)
│   │   └── impl/           # Cài đặt DAO bằng JPA EntityManager, đánh dấu @Stateless
│   ├── service/            # Interface Service — nơi Servlet "nhìn vào" để biết có thể làm gì
│   │   └── impl/             # Cài đặt Service — TOÀN BỘ business rule nằm ở đây (EJB Bean)
│   ├── controller/            # Servlet (BaseServlet dùng chung) — tầng mỏng, chỉ điều phối HTTP <-> Service
│ ├── filter/ # jakarta.servlet.Filter — auth, RBAC, blacklist
│ ├── listener/ # ServletContextListener (seed dữ liệu) + MessageDrivenBean
│   ├── config/                    # Hằng số cấu hình toàn hệ thống (AppConfig)
│   ├── util/                       # Lớp tiện ích thuần túy (PasswordUtil, TokenUtil, JsonUtil...)
│   ├── validator/                   # Kích hoạt Bean Validation cho DTO
│   └── exception/                    # Cây exception nghiệp vụ (AppException + các lớp con theo HTTP status)
├── src/main/resources/META-INF/
│   └── persistence.xml                # Khai báo Persistence Unit "helpdeskPU" + 20 entity
└── src/main/webapp/
    ├── WEB-INF/
    │   ├── web.xml                     # Session timeout, welcome-file, error-page
    │   ├── glassfish-resources.xml      # JDBC pool + JMS Queue (đọc bởi GlassFish khi deploy)
    │   └── jsp/                          # 22 trang JSP có route qua PageServlet — KHÔNG thể truy cập
    │       │                              # trực tiếp qua URL (bảo mật chuẩn Servlet spec)
    │       └── common/sidebar.jsp        # Khung menu trái dùng chung cho User/Staff/Admin,
    │                                       # được include (<%@ include %>) ở đầu <body> mỗi trang
    ├── css/style.css                    # Bao gồm layout .app-shell / .sidebar dùng chung
    └── js/sidebar.js                    # JS dùng chung: tự dựng menu theo vai trò (gọi
                                           # /api/auth/me), đếm thông báo chưa đọc, đăng xuất
```

## Vai trò từng thư mục — vì sao tách như vậy

* **entity vs dto — tại sao tách?** Nếu trả thẳng `User` entity qua JSON, `passwordHash` sẽ vô tình lộ ra ngoài (JSON-B sẽ serialize mọi field có getter). `UserDTO` chỉ chứa đúng field an toàn để hiển thị. Đây không phải là "làm cho có" — đây là lỗ hổng bảo mật thật nếu bỏ qua bước này.
* **dao vs dao.impl** — interface đứng trước, để tầng Service chỉ phụ thuộc vào interface (`@EJB private TicketDao ticketDao`), không phụ thuộc cài đặt cụ thể — đúng nguyên tắc Dependency Inversion, và cho phép viết mock giả lập khi viết unit test sau này.
* **service vs service.impl** — tương tự dao, đồng thời đây là ranh giới rõ ràng nhất giữa "hợp đồng nghiệp vụ" (interface, ít thay đổi) và "cách hiện thực" (impl, có thể thay đổi nhiều lần khi tối ưu).
* **controller mỏng** — mọi Servlet chỉ làm 3 việc: đọc request → gọi đúng 1 method Service → ghi JSON response. Không có Servlet nào chứa câu lệnh SQL hay tính toán nghiệp vụ.
* **filter chạy trước controller** — theo đúng thứ tự khai báo `urlPatterns`, `AuthenticationFilter` chặn truy cập chưa đăng nhập, `RoleAuthorizationFilter` chặn sai vai trò, `TicketBlacklistFilter` chặn IP xấu — tất cả xảy ra **trước khi** Servlet/Service nào được gọi tới, tiết kiệm tài nguyên.
* **listener** chứa 2 loại rất khác nhau nhưng đều là "lắng nghe sự kiện": `AppContextListener` lắng nghe sự kiện khởi động ứng dụng (deploy), `TicketRoutingMDB` lắng nghe sự kiện JMS message — gộp chung 1 thư mục vì cùng bản chất "reactive/event-driven", tách khỏi `controller` (vốn lắng nghe HTTP request).
* **WEB-INF/jsp thay vì webapp/jsp trực tiếp** — bất kỳ file nào ngoài `WEB-INF` đều truy cập được thẳng qua URL, kể cả khi người dùng chưa đăng nhập; đặt JSP trong `WEB-INF` buộc mọi truy cập phải đi qua `PageServlet` (hoặc Servlet khác) trước, nơi có thể kiểm tra session/quyền hạn trước khi `forward()` sang JSP.

## Cách mở project trong NetBeans

1. `File → Open Project` → chọn thư mục `GameDesk-Helpdesk-JavaEE` (NetBeans tự nhận diện `pom.xml`).
2. Chuột phải vào project → `Properties → Run` → chọn Server = GlassFish 8.0+ đã cài sẵn trong NetBeans.
3. Cài `Lombok Support for NetBeans` qua `Tools → Plugins` (xem `pom.xml` — Lombok cần plugin để IDE hiển thị đúng getter/setter, nhưng Maven build vẫn đúng dù không có plugin).
4. Chạy `database/schema.sql` trên SQL Server Management Studio - SSMS (hoặc `sqlcmd -S localhost -U sa -P <mật khẩu> -i database/schema.sql`).
5. Sửa `WEB-INF/glassfish-resources.xml` cho khớp user/password SQL Server của máy bạn.
6. Chuột phải project → `Deploy`.
