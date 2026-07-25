# GameDesk — Garena IT Helpdesk Ticket Management System

Backend Jakarta EE 11 (namespace `jakarta.*`) hoàn chỉnh cho đồ án Lập trình ứng dụng, chạy trên NetBeans + GlassFish 8.0+ (JDK 21) + SQL Server 2019/2022.

## Bắt đầu nhanh

1. Đọc `docs/11_KET_QUA_TONG_HOP.md` trước tiên — đây là bản tóm tắt toàn bộ 13 phần theo đúng yêu cầu đề bài, có liên kết đến từng tài liệu chi tiết.
2. Chạy `database/schema.sql` trên SQL Server (qua SSMS hoặc `sqlcmd`).
3. Mở project trong NetBeans (`File → Open Project`, chọn thư mục này).
4. Sửa `src/main/webapp/WEB-INF/glassfish-resources.xml` cho khớp user/password SQL Server.
5. Deploy lên GlassFish 8.0+.
6. Đăng nhập tại `http://localhost:8080/gamedesk-helpdesk/login` bằng tài khoản demo (xem `docs/04_THIET_KE_DATABASE.md`).

## Mục lục tài liệu (`docs/`)

| File | Nội dung |
|---|---|
| `01_PHAN_TICH_HE_THONG.md` | Actor, Use Case, chức năng đã có/thiếu/trùng, lỗi thiết kế |
| `02_KIEN_TRUC_BACKEND.md` | Kiến trúc phân tầng + lý do lựa chọn |
| `03_CONG_NGHE.md` | Toàn bộ công nghệ sử dụng + lý do |
| `04_THIET_KE_DATABASE.md` | 20 bảng, cột, khóa, quan hệ |
| `05_ERD.md` | Sơ đồ ERD (Mermaid) |
| `06_UML_DIAGRAMS.md` | Package/Component/Class/Sequence/Deployment Diagram |
| `07_CAU_TRUC_NETBEANS.md` | Cấu trúc thư mục project |
| `08_CHUYEN_DOI_SOURCE.md` | Ghi chú triển khai (JMS, JDBC, Email, Lombok) |
| `09_API_LIST.md` | Toàn bộ API REST-JSON |
| `10_CHECKLIST_DOI_CHIEU.md` | Đối chiếu UC ↔ Backend ↔ Database |
| `11_KET_QUA_TONG_HOP.md` | Tóm tắt tổng hợp 14 mục — đọc file này trước |
| `12_HUONG_DAN_TRIEN_KHAI_TUNG_BUOC.md` | **Làm theo file này khi bắt đầu cài đặt thật** — từng bước cụ thể kèm kết quả cần thấy |

## Giới hạn cần biết

* Code chưa được `mvn compile` thật trong môi trường soạn thảo (không có mạng tới Maven Central) — đã rà soát chéo import/interface-impl thủ công, nhưng nhóm vẫn nên build thử đầu tiên.
* Cả 21 trang JSP (có route qua `PageServlet`) đều đã gọi API thật (không còn khung rỗng), dùng chung 1 layout menu-trái/nội-dung-phải cho cả User/Staff/Admin (`common/sidebar.jsp` + `js/sidebar.js`) — nhóm có thể tự trau chuốt thêm màu sắc/typography cho khớp Figma prototype nếu muốn đẹp hơn khi bảo vệ.
* Xem `08_CHUYEN_DOI_SOURCE.md` để biết cách chạy hệ thống ngay cả khi chưa kịp cấu hình JMS/SMTP thật.
