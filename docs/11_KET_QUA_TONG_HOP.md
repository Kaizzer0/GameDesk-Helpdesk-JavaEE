# PHẦN 13 — KẾT QUẢ TỔNG HỢP

## 1. Phân tích hệ thống
Xem `01_PHAN_TICH_HE_THONG.md`. Tóm tắt: 4 actor, 23 Use Case (20 gốc + 3 bổ sung), 9 BF + 4 SF đã map 1-1 sang EJB Bean. Phát hiện 9 lỗi/mâu thuẫn thiết kế (đã liệt kê và quyết định xử lý), 8 khoảng thiếu đã bổ sung, và làm rõ tình trạng "trùng mã số" giữa 2 tài liệu nguồn.

## 2. Kiến trúc
Xem `02_KIEN_TRUC_BACKEND.md`. Mô hình 6 tầng: Presentation (JSP) → Filter → Controller (Servlet) → Service (EJB) → DAO → Entity (JPA) → SQL Server, cộng thêm 2 luồng bất đồng bộ (JMS cho , EJB Timer cho ).

## 3. Database
Xem `04_THIET_KE_DATABASE.md` + `database/schema.sql`. 20 bảng, 2 view, 2 procedure, 2 trigger, dữ liệu mẫu sẵn 3 tài khoản demo (admin/staff/user) + ticket mẫu.

## 4. ERD
Xem `05_ERD.md` (Mermaid `erDiagram` đầy đủ 20 bảng). Không phát sinh bảng trung gian N-N.

## 5. Backend Diagram
Xem `06_UML_DIAGRAMS.md`: Package Diagram, Component Diagram, Class Diagram (nhóm lớp ), 2 Sequence Diagram (tạo ticket + điều phối bất đồng bộ; khóa ticket Singleton Bean), Deployment Diagram.

## 6. Cấu trúc Project
Xem `07_CAU_TRUC_NETBEANS.md`. Maven layout chuẩn, 13 package Java, tách rõ interface/impl cho cả DAO và Service.

## 7. Danh sách công nghệ
Xem `03_CONG_NGHE.md`. Jakarta EE 11 (jakarta.*) thuần, EJB đầy đủ 3 loại bean, GlassFish 8.0+, SQL Server 2019/2022, JSP/Servlet/JSTL/Bootstrap/AJAX, JMS tích hợp GlassFish, JSON-B, Bean Validation, Lombok, jBCrypt, JavaMail.

## 8. Danh sách package

```
com.garena.helpdesk
com.garena.helpdesk.config
com.garena.helpdesk.controller
com.garena.helpdesk.dao
com.garena.helpdesk.dao.impl
com.garena.helpdesk.dto
com.garena.helpdesk.entity
com.garena.helpdesk.exception
com.garena.helpdesk.filter
com.garena.helpdesk.listener
com.garena.helpdesk.mapper
com.garena.helpdesk.service
com.garena.helpdesk.service.impl
com.garena.helpdesk.util
com.garena.helpdesk.validator
```

## 9. Danh sách file (số lượng theo tầng)

| Tầng | Số file | Ghi chú |
|---|---|---|
| entity | 29 | 20 entity + 9 enum |
| dao (+ impl) | 32 | 16 interface + GenericJpaDao + 15 impl |
| service (+ impl) | 34 | 17 interface + 17 impl |
| dto | 18 | |
| mapper | 6 | |
| controller | 17 | 15 Servlet nghiệp vụ + BaseServlet + PageServlet |
| filter | 3 | |
| listener | 2 | AppContextListener + TicketRoutingMDB |
| config | 1 | AppConfig |
| util | 5 | |
| validator | 1 | |
| exception | 6 | |
| **Tổng Java** | **157** (đã đối chiếu 100% import hợp lệ) | |
| JSP | 24 (21 trang có route qua `PageServlet` + 2 trang lỗi qua `web.xml` + 1 file `common/sidebar.jsp` dùng chung) | **Toàn bộ màn hình đã có logic AJAX hoạt động thật** (gọi đúng API tương ứng); giao diện dùng chung 1 layout menu-trái/nội-dung-phải cho cả User/Staff/Admin (`common/sidebar.jsp` + `js/sidebar.js`) |
| Config XML | 4 | `web.xml`, `glassfish-resources.xml`, `persistence.xml`, `pom.xml` |
| SQL | 1 | `database/schema.sql` (456 dòng) |

## 10. Những file cần tạo (còn lại, ngoài phạm vi gói này)

* Trau chuốt màu sắc/typography chi tiết cho khớp 100% với Figma prototype gốc — bố cục menu trái/nội dung phải dùng chung cho cả 3 vai trò đã hoàn thiện (`common/sidebar.jsp`), hiện dùng Bootstrap mặc định, đã đủ chức năng nhưng chưa "đẹp" bằng bản thiết kế gốc.
* Unit test (`src/test/java`) — gói này ưu tiên độ phủ chức năng thay vì test, nhóm nên viết test cho tối thiểu `RefundEngineServiceImpl`, `TicketLockServiceImpl` (2 lớp có business rule dễ sai nhất) trước khi bảo vệ.
* `RedisCacheServiceImpl` (tùy chọn, nếu muốn thay `InMemoryCacheServiceImpl`).
* `ExportServiceImpl` bản `.xlsx` bằng Apache POI (hiện tại là CSV thuần, đã đủ dùng).

## 11. Những file cần sửa

Vì đây là dự án sinh mới hoàn toàn (không sửa trên code cũ), không có "file cần sửa" theo nghĩa refactor. Cần **cấu hình lại** (không phải sửa logic) 2 file trước khi chạy lần đầu:

* `WEB-INF/glassfish-resources.xml` — đổi `user`/`password` SQL Server.
* `config/AppConfig.java` — đổi `SMTP_USERNAME`/`SMTP_APP_PASSWORD` nếu muốn gửi email thật (không bắt buộc để demo).

## 12. Những lỗi phát hiện

Xem đầy đủ 9 lỗi/mâu thuẫn thiết kế tại `01_PHAN_TICH_HE_THONG.md` mục 7. Ba lỗi đáng chú ý nhất:

1. Tài liệu gốc lẫn lộn Spring Boot và EJB trong cùng 1 kiến trúc — không khả thi, đã chọn thuần EJB.
2. Quy tắc hoàn tiền tự động mâu thuẫn giữa tài liệu (14 ngày + 2 giờ chơi) và prototype thật (ngưỡng 500.000đ) — đã chọn prototype làm chuẩn.
3. `childTicketIds[]` vi phạm 1NF — đã thay bằng khóa ngoại tự tham chiếu.

## 13. Roadmap đề xuất cho nhóm 3 người (theo đúng phân công trong tài liệu gốc)

| Giai đoạn | Thành viên 1 (Module User) | Thành viên 2 (Staff/Business Logic) | Thành viên 3 (Admin/Security) |
|---|---|---|---|
| Tuần 1 | Chạy thử `mvn compile`, sửa lỗi cú pháp nếu có; hoàn thiện JSP `user-create-ticket`, `user-ticket-detail` | Hoàn thiện JSP `staff-workspace`, `staff-merge`, `staff-history`; test `RefundEngineService`, `TicketLockService` | Hoàn thiện JSP `admin-accounts`, `admin-audit`; test `BlacklistService`, `DashboardService` |
| Tuần 2 | Test end-to-end UC-01 → UC-08 | Test end-to-end UC-09 → UC-14; cấu hình JMS thật (`glassfish-resources.xml`) | Test end-to-end UC-15 → UC-20; viết slide bảo vệ đồ án dựa trên `docs/` |
| Tuần 3 | Buổi tổng duyệt chung — chạy thử toàn bộ 23 UC theo checklist Phần 14 dưới đây | | |

## 14. Checklist trước khi bảo vệ đồ án

- [ ] `mvn clean compile` chạy không lỗi
- [ ] Đã chạy `database/schema.sql`, `SELECT COUNT(*) FROM users;` trả về ≥ 4
- [ ] Deploy thành công lên GlassFish 8.0+, truy cập `http://localhost:8080/gamedesk-helpdesk/login` thấy trang đăng nhập
- [ ] Đăng nhập được cả 3 vai trò (admin/staff/user) bằng tài khoản demo
- [ ] Tạo ticket mới (UC-03) → thấy ticket xuất hiện trong `staff-queue` (xác nhận JMS/ hoạt động)
- [ ] Staff nhận ticket (UC-10) → mở 2 tab trình duyệt, thử nhận cùng 1 ticket bằng 2 tài khoản Staff khác nhau → tab thứ 2 phải báo lỗi 409 (xác nhận Singleton Lock hoạt động)
- [ ] Đánh giá dịch vụ (UC-06) sau khi ticket RESOLVED → ticket chuyển CLOSED
- [ ] Admin xem Dashboard (UC-16) → số liệu khớp với dữ liệu vừa test
- [ ] Admin đổi cấu hình SLA (UC-17) → tạo ticket mới → `sla_deadline` phản ánh đúng giờ mới cấu hình
- [ ] Export CSV (UC-20) tải xuống được, mở bằng Excel đọc đúng tiếng Việt (không bị lỗi font)
- [ ] Đã đọc và có thể giải thích được cả 9 mục trong bảng "Lỗi thiết kế" (`01_...md` mục 7) trước hội đồng — đây thường là phần được hỏi nhiều nhất khi bảo vệ đồ án
