# PHẦN 3 — DANH SÁCH CÔNG NGHỆ

> **Môi trường tham chiếu của bảng này: JDK 21 + GlassFish 8.0+ (Jakarta EE 11).** Đây là runtime hiện tại của nhóm. Bản đề bài gốc yêu cầu Java EE 8 / GlassFish 5.1 (`javax.*`) — GlassFish 5.1 đã ngừng phát triển và chỉ chạy trên JDK 8-11, nên toàn bộ ngăn xếp đã được nâng cấp lên bản LTS hiện hành. Source code trong gói này **đã dùng đúng namespace `jakarta.*`** (đã rà soát: 0 file còn `javax.*`), nên không cần sửa code khi đổi bảng này — chỉ có tài liệu trước đây ghi sai phiên bản.

| Thành phần | Lựa chọn | Vì sao |
|---|---|---|
| **IDE** | Apache NetBeans 30+ | Là bản NetBeans đầu tiên chạy trên nền JDK 21 và có tích hợp chính thức plugin GlassFish 8.0.x (`Tools → Servers → Add Server`); NetBeans cũ hơn không nhận diện được GlassFish 8 |
| **Ngôn ngữ** | Java 21 (LTS) | GlassFish 8.0 **yêu cầu tối thiểu JDK 21** để khởi động (không còn hỗ trợ JDK 11/17 như GlassFish 7.x) — đây là điều kiện bắt buộc, không phải tùy chọn |
| **Framework chính** | **Jakarta EE 11 (namespace `jakarta.*`)** | GlassFish 8.0 là **Compatible Implementation của Jakarta EE 11**. Từ Jakarta EE 9 trở đi, toàn bộ API đã đổi hẳn từ `javax.*` sang `jakarta.*` — dùng `javax.*` trên GlassFish 8 sẽ không biên dịch được vì các thư viện `javax.*` cũ không còn tồn tại trong classpath server |
| **Web layer** | Servlet 6.1, Jakarta Pages (JSP) 4.0, JSTL 3.0 | Có sẵn trong Jakarta EE 11 Full Profile, không cần thêm dependency |
| **Persistence** | Jakarta Persistence (JPA) 3.2 (EclipseLink — implementation mặc định của GlassFish) | GlassFish 8 dùng EclipseLink làm JPA provider mặc định, không cần cấu hình thêm |
| **Bean quản lý nghiệp vụ** | Jakarta Enterprise Beans / EJB (Stateless, Singleton, Message-Driven) | Xem lý do chi tiết ở `02_KIEN_TRUC_BACKEND.md` mục 2. Jakarta EE 11 có prune một số API EJB cũ đã lỗi thời, nhưng 3 loại bean cơ bản (Stateless/Singleton/MDB) dùng trong đồ án này vẫn được hỗ trợ đầy đủ trong Full Profile |
| **CDI** | CDI 4.1 (dùng cho `@Inject JMSContext`) | Jakarta EE 11 tích hợp sẵn Weld; ở đây dùng CDI tối thiểu (chỉ để inject `JMSContext`), phần còn lại cố tình dùng `@EJB` thay vì `@Inject` toàn bộ để bám sát đúng thuật ngữ "EJB Bean" mà đề bài/học phần nhấn mạnh |
| **Messaging** | Jakarta Messaging (JMS) 3.1, resource adapter `jmsra` có sẵn trong GlassFish | Không cần cài ActiveMQ rời — GlassFish có JMS provider tích hợp, chỉ cần khai báo `admin-object-resource` trong `glassfish-resources.xml` |
| **JSON** | JSON-B (Yasson, có sẵn trong Jakarta EE 11) | Thay vì thêm Gson/Jackson — giảm 1 dependency ngoài, converts POJO ↔ JSON tự nhiên qua `JsonUtil` |
| **Validation** | Jakarta Bean Validation 3.1 (`jakarta.validation`) | Annotation `@NotBlank/@Email/@Size` trực tiếp trên DTO, kích hoạt thủ công qua `RequestValidator` vì Servlet thuần (không như JAX-RS) không tự validate |
| **Database** | **Microsoft SQL Server 2019/2022 (Express)** | Đã chuyển từ MySQL 8.x sang theo yêu cầu mới của nhóm — miễn phí (bản Express), tích hợp tốt với công cụ Windows quen thuộc (SSMS). Hỗ trợ `CHECK constraint`, `DATETIME2` chính xác cao, và JDBC driver chính thức từ Microsoft (`mssql-jdbc`) |
| **Application Server** | **Eclipse GlassFish 8.0.x** | Runtime hiện tại của nhóm; là Compatible Implementation cho Jakarta EE 11, yêu cầu tối thiểu JDK 21 |
| **Build tool** | Maven | NetBeans hỗ trợ Maven native (không cần plugin thêm như Ant); `pom.xml` khai báo rõ mọi dependency (`jakarta.jakartaee-api:11.0.0`, compiler release 21), dễ đồng bộ giữa các máy của nhóm |
| **Password hashing** | jBCrypt 0.4 | Thư viện nhỏ (~50KB), không kéo theo dependency nặng, đủ chuẩn bảo mật cho đồ án |
| **Gửi email** | Jakarta Mail (`com.sun.mail:jakarta.mail`) | Dùng cho xác minh email (UC-01) và OTP (UC-05); có `EMAIL_DEV_MODE` để tắt gửi thật khi demo (tránh phụ thuộc SMTP khi bảo vệ đồ án) |
| **Frontend** | Bootstrap 5 (CDN) + JavaScript thuần (Fetch API) | Đúng yêu cầu đề bài; dùng CDN để khỏi cần build step (Webpack/Vite) — giảm rủi ro lỗi môi trường khi nhiều máy khác nhau |
| **Giao tiếp Client-Server** | AJAX (Fetch API) gọi Servlet trả JSON | JSP chỉ lo layout tĩnh ban đầu; các thao tác động (tạo ticket, nhận ticket, xem dashboard...) gọi thẳng REST-JSON endpoint, không reload trang — trải nghiệm gần với SPA nhưng vẫn giữ kiến trúc MVC truyền thống |
| **REST API** | Có, nhưng hiện thực bằng Servlet JSON thuần (không dùng JAX-RS/Jersey) | Đơn giản hóa: không cần thêm khái niệm `@Path/@GET/@Produces` của JAX-RS bên cạnh Servlet — giảm số framework phải học trong 1 đồ án. Nếu nhóm muốn, có thể chuyển sang JAX-RS sau vì Service layer đã tách biệt hoàn toàn khỏi Servlet |

## Vì sao KHÔNG dùng (và khác biệt so với tài liệu gốc)

| Công nghệ trong tài liệu gốc | Quyết định | Lý do |
|---|---|---|
| Spring Boot 3.x | ❌ Bỏ | Xung đột với yêu cầu EJB/GlassFish — xem `01_PHAN_TICH_HE_THONG.md` mục 7 #1 |
| React 18 (SPA rời) | ❌ Bỏ, thay bằng JSP+AJAX | Không khớp mô hình triển khai WAR trên GlassFish theo đề bài — xem mục 7 #2 |
| Redis | ⚠️ Không bắt buộc | Thay bằng `CacheService` in-memory (interface tách biệt, đổi sang Redis chỉ cần viết thêm 1 class `RedisCacheServiceImpl`, không sửa code gọi nó). Vì Duc đã quen thuộc với TTL Redis, đây là điểm cộng có thể làm thêm nếu còn thời gian, không phải yêu cầu bắt buộc để hệ thống chạy đúng |
| ActiveMQ rời | ❌ Bỏ, dùng JMS tích hợp GlassFish | Giảm 1 hệ thống phải cài đặt/vận hành riêng |
| JWT (Access + Refresh token) | ❌ Bỏ, dùng HttpSession | Xem `02_KIEN_TRUC_BACKEND.md` mục 2 |
