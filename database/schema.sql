-- =====================================================================================
-- GAMEDESK / GARENA HELPDESK - DATABASE SCRIPT (Microsoft SQL Server 2019/2022)
-- Da chuyen doi tu ban goc MySQL 8.x sang T-SQL. Chay TOAN BO file nay 1 lan (qua SQL Server
-- Management Studio hoac sqlcmd) de tao xong schema + du lieu mau.
-- persistence.xml dat schema-generation=none, nghia la KHONG de JPA tu sinh bang - ban phai
-- chay file nay truoc khi khoi dong GlassFish.
--
-- CACH CHAY:
--   - SSMS: mo file nay trong New Query, bam Execute (F5). Cac dong "GO" la dau ngan batch cua
--     SSMS/sqlcmd, KHONG phai tu khoa T-SQL - can chay qua cong cu ho tro GO, khong duoc goi
--     nguyen file nay qua 1 lenh JDBC executeUpdate() don le.
--   - sqlcmd: sqlcmd -S localhost -U sa -P <mat_khau> -i schema.sql
--
-- Kieu du lieu: dung NVARCHAR/NVARCHAR(MAX) (Unicode) cho toan bo cot van ban de dam bao luu
-- dung tieng Viet co dau neu sau nay bo sung, khong phu thuoc collation cua server.
-- =====================================================================================

IF DB_ID(N'garena_helpdesk') IS NOT NULL
BEGIN
    ALTER DATABASE garena_helpdesk SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE garena_helpdesk;
END
GO

CREATE DATABASE garena_helpdesk;
GO

USE garena_helpdesk;
GO

-- =====================================================================================
-- 1) BANG DU LIEU (CREATE TABLE) - thu tu tao theo dung phu thuoc khoa ngoai
-- =====================================================================================

CREATE TABLE users (
    id                BIGINT IDENTITY(1,1) PRIMARY KEY,
    email             NVARCHAR(150)  NOT NULL,
    password_hash     NVARCHAR(100)  NOT NULL,
    full_name         NVARCHAR(100)  NOT NULL,
    role              NVARCHAR(20)   NOT NULL DEFAULT 'USER',
    status            NVARCHAR(30)   NOT NULL DEFAULT 'PENDING_VERIFICATION',
    avatar_url        NVARCHAR(255),
    current_workload  INT NOT NULL DEFAULT 0,
    created_at        DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updated_at        DATETIME2 NULL,
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('USER','STAFF','ADMIN','SYSTEM')),
    CONSTRAINT ck_users_status CHECK (status IN ('PENDING_VERIFICATION','ACTIVE','LOCKED','BANNED'))
);
GO

CREATE TABLE email_verification_tokens (
    id           BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id      BIGINT NOT NULL,
    token        NVARCHAR(100) NOT NULL,
    expires_at   DATETIME2 NOT NULL,
    verified_at  DATETIME2 NULL,
    created_at   DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uk_evt_token UNIQUE (token),
    CONSTRAINT fk_evt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
GO

CREATE TABLE password_reset_tokens (
    id           BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id      BIGINT NOT NULL,
    otp_code     NVARCHAR(10) NOT NULL,
    token        NVARCHAR(100) NOT NULL,
    expires_at   DATETIME2 NOT NULL,
    used_at      DATETIME2 NULL,
    created_at   DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uk_prt_token UNIQUE (token),
    CONSTRAINT fk_prt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
GO

CREATE TABLE games (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    name        NVARCHAR(100) NOT NULL,
    genre       NVARCHAR(50),
    color_hex   NVARCHAR(7),
    created_at  DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);
GO

CREATE TABLE ticket_categories (
    id               BIGINT IDENTITY(1,1) PRIMARY KEY,
    code             NVARCHAR(50)  NOT NULL,
    name             NVARCHAR(100) NOT NULL,
    default_priority NVARCHAR(10) NOT NULL,
    target_queue     NVARCHAR(20) NOT NULL,
    created_at       DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uk_category_code UNIQUE (code),
    CONSTRAINT ck_category_priority CHECK (default_priority IN ('LOW','MEDIUM','HIGH')),
    CONSTRAINT ck_category_queue CHECK (target_queue IN ('BILLING','SECURITY','TECH','GENERAL'))
);
GO

CREATE TABLE tickets (
    id                    BIGINT IDENTITY(1,1) PRIMARY KEY,
    ticket_code           NVARCHAR(30)  NOT NULL,
    user_id               BIGINT NOT NULL,
    game_id               BIGINT NOT NULL,
    category_id           BIGINT NOT NULL,
    staff_id              BIGINT NULL,
    title                 NVARCHAR(200) NOT NULL,
    description           NVARCHAR(MAX) NOT NULL,
    priority              NVARCHAR(10) NOT NULL,
    escalation_level      TINYINT NOT NULL DEFAULT 1,
    status                NVARCHAR(20) NOT NULL DEFAULT 'PENDING_ASSIGNMENT',
    sla_deadline          DATETIME2 NOT NULL,
    locked_by             BIGINT NULL,
    locked_until          DATETIME2 NULL,
    merged_into_ticket_id BIGINT NULL,
    refund_requested      BIT NOT NULL DEFAULT 0,
    created_at            DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updated_at            DATETIME2 NULL,
    resolved_at           DATETIME2 NULL,
    closed_at             DATETIME2 NULL,
    CONSTRAINT uk_ticket_code UNIQUE (ticket_code),
    CONSTRAINT ck_ticket_priority CHECK (priority IN ('LOW','MEDIUM','HIGH')),
    CONSTRAINT ck_ticket_status CHECK (status IN ('PENDING_ASSIGNMENT','NEW','OPEN','PENDING','RESOLVED','CLOSED','MERGED')),
    CONSTRAINT fk_ticket_user     FOREIGN KEY (user_id)     REFERENCES users(id),
    CONSTRAINT fk_ticket_game     FOREIGN KEY (game_id)     REFERENCES games(id),
    CONSTRAINT fk_ticket_category FOREIGN KEY (category_id) REFERENCES ticket_categories(id),
    CONSTRAINT fk_ticket_staff    FOREIGN KEY (staff_id)    REFERENCES users(id),
    CONSTRAINT fk_ticket_lockedby FOREIGN KEY (locked_by)   REFERENCES users(id),
    CONSTRAINT fk_ticket_merged   FOREIGN KEY (merged_into_ticket_id) REFERENCES tickets(id)
);
GO

CREATE INDEX idx_ticket_user            ON tickets(user_id);
CREATE INDEX idx_ticket_staff           ON tickets(staff_id);
CREATE INDEX idx_ticket_status          ON tickets(status);
CREATE INDEX idx_ticket_priority_status ON tickets(priority, status);
GO

CREATE TABLE ticket_attachments (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    ticket_id   BIGINT NOT NULL,
    file_name   NVARCHAR(255) NOT NULL,
    file_url    NVARCHAR(500) NOT NULL,
    uploaded_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_attachment_ticket FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE
);
GO

CREATE TABLE ticket_messages (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    ticket_id   BIGINT NOT NULL,
    sender_id   BIGINT NOT NULL,
    sender_role NVARCHAR(20) NOT NULL,
    message     NVARCHAR(MAX) NOT NULL,
    created_at  DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT ck_msg_sender_role CHECK (sender_role IN ('USER','STAFF','ADMIN','SYSTEM')),
    CONSTRAINT fk_msg_ticket FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE,
    CONSTRAINT fk_msg_sender FOREIGN KEY (sender_id) REFERENCES users(id)
);
GO
CREATE INDEX idx_msg_ticket ON ticket_messages(ticket_id);
GO

CREATE TABLE ticket_history (
    id                  BIGINT IDENTITY(1,1) PRIMARY KEY,
    ticket_id           BIGINT NULL,
    actor_id            BIGINT NULL,
    actor_name_snapshot NVARCHAR(100) NOT NULL,
    action              NVARCHAR(150) NOT NULL,
    old_value           NVARCHAR(255),
    new_value           NVARCHAR(255),
    reason              NVARCHAR(255),
    created_at          DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_history_ticket FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE SET NULL,
    CONSTRAINT fk_history_actor  FOREIGN KEY (actor_id)  REFERENCES users(id) ON DELETE SET NULL
);
GO
CREATE INDEX idx_history_ticket ON ticket_history(ticket_id);
GO

CREATE TABLE notifications (
    id         BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id    BIGINT NOT NULL,
    ticket_id  BIGINT NULL,
    title      NVARCHAR(150) NOT NULL,
    body       NVARCHAR(500) NOT NULL,
    type       NVARCHAR(20) NOT NULL,
    is_read    BIT NOT NULL DEFAULT 0,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT ck_noti_type CHECK (type IN ('ASSIGN','REPLY','ESCALATE','CLOSE','SLA','NEW')),
    CONSTRAINT fk_noti_user   FOREIGN KEY (user_id)   REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_noti_ticket FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE
);
GO
CREATE INDEX idx_noti_user ON notifications(user_id, is_read);
GO

CREATE TABLE ratings (
    id         BIGINT IDENTITY(1,1) PRIMARY KEY,
    ticket_id  BIGINT NOT NULL,
    staff_id   BIGINT NOT NULL,
    user_id    BIGINT NOT NULL,
    score      TINYINT NOT NULL,
    comment    NVARCHAR(MAX),
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uk_rating_ticket UNIQUE (ticket_id),
    CONSTRAINT ck_rating_score CHECK (score BETWEEN 1 AND 5),
    CONSTRAINT fk_rating_ticket FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE,
    CONSTRAINT fk_rating_staff  FOREIGN KEY (staff_id)  REFERENCES users(id),
    CONSTRAINT fk_rating_user   FOREIGN KEY (user_id)   REFERENCES users(id)
);
GO

CREATE TABLE canned_responses (
    id            BIGINT IDENTITY(1,1) PRIMARY KEY,
    shortcut      NVARCHAR(50),
    title         NVARCHAR(150) NOT NULL,
    body_template NVARCHAR(MAX) NOT NULL,
    created_by    BIGINT NOT NULL,
    created_at    DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updated_at    DATETIME2 NULL,
    CONSTRAINT fk_canned_creator FOREIGN KEY (created_by) REFERENCES users(id)
);
GO

CREATE TABLE purchases (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id        BIGINT NOT NULL,
    game_id        BIGINT NOT NULL,
    purchase_date  DATE NOT NULL,
    playtime_hours DECIMAL(8,2) DEFAULT 0,
    amount         DECIMAL(12,2) NOT NULL,
    payment_method NVARCHAR(50),
    CONSTRAINT fk_purchase_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_purchase_game FOREIGN KEY (game_id) REFERENCES games(id)
);
GO

CREATE TABLE wallets (
    user_id    BIGINT PRIMARY KEY,
    balance    DECIMAL(14,2) NOT NULL DEFAULT 0,
    updated_at DATETIME2 NULL,
    CONSTRAINT fk_wallet_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
GO

CREATE TABLE wallet_transactions (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    wallet_user_id BIGINT NOT NULL,
    ticket_id      BIGINT NULL,
    amount         DECIMAL(14,2) NOT NULL,
    type           NVARCHAR(20) NOT NULL,
    created_at     DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT ck_wtxn_type CHECK (type IN ('REFUND','ADJUST')),
    CONSTRAINT fk_wtxn_wallet FOREIGN KEY (wallet_user_id) REFERENCES wallets(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_wtxn_ticket FOREIGN KEY (ticket_id) REFERENCES tickets(id)
);
GO

CREATE TABLE refund_requests (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    ticket_id      BIGINT NOT NULL,
    amount         DECIMAL(14,2) NOT NULL,
    payment_method NVARCHAR(50),
    bank_account   NVARCHAR(100),
    reason         NVARCHAR(MAX),
    result         NVARCHAR(20) NOT NULL,
    reviewed_by    BIGINT NULL,
    created_at     DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    reviewed_at    DATETIME2 NULL,
    CONSTRAINT uk_refund_ticket UNIQUE (ticket_id),
    CONSTRAINT ck_refund_result CHECK (result IN ('AUTO_APPROVED','PENDING_REVIEW','REJECTED')),
    CONSTRAINT fk_refund_ticket FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE,
    CONSTRAINT fk_refund_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(id)
);
GO

CREATE TABLE blacklists (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    identifier  NVARCHAR(150) NOT NULL,
    type        NVARCHAR(10) NOT NULL,
    reason      NVARCHAR(255),
    expires_at  DATETIME2 NULL,
    created_by  BIGINT NOT NULL,
    created_at  DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT ck_blacklist_type CHECK (type IN ('IP','HWID','EMAIL')),
    CONSTRAINT fk_blacklist_creator FOREIGN KEY (created_by) REFERENCES users(id)
);
GO
CREATE INDEX idx_blacklist_identifier ON blacklists(identifier, type);
GO

CREATE TABLE incident_tickets (
    id               BIGINT IDENTITY(1,1) PRIMARY KEY,
    master_ticket_id BIGINT NOT NULL,
    resolution       NVARCHAR(MAX),
    created_by       BIGINT NOT NULL,
    created_at       DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uk_incident_master UNIQUE (master_ticket_id),
    CONSTRAINT fk_incident_master  FOREIGN KEY (master_ticket_id) REFERENCES tickets(id),
    CONSTRAINT fk_incident_creator FOREIGN KEY (created_by) REFERENCES users(id)
);
GO

CREATE TABLE sla_configs (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    priority       NVARCHAR(10) NOT NULL,
    response_hours INT NOT NULL,
    updated_by     BIGINT NULL,
    updated_at     DATETIME2 NULL,
    CONSTRAINT uk_sla_priority UNIQUE (priority),
    CONSTRAINT ck_sla_priority CHECK (priority IN ('LOW','MEDIUM','HIGH')),
    CONSTRAINT fk_sla_updater FOREIGN KEY (updated_by) REFERENCES users(id)
);
GO

CREATE TABLE faq_articles (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    category    NVARCHAR(100) NOT NULL,
    question    NVARCHAR(255) NOT NULL,
    answer      NVARCHAR(MAX) NOT NULL,
    view_count  INT NOT NULL DEFAULT 0,
    created_by  BIGINT NULL,
    created_at  DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updated_at  DATETIME2 NULL,
    CONSTRAINT fk_faq_creator FOREIGN KEY (created_by) REFERENCES users(id)
);
GO

-- ========== Phan CREATE TABLE hoan tat ==========

-- =====================================================================================
-- 2) ALTER TABLE - vi du minh hoa migration thuc te (them cot / index sau khi da co du lieu)
-- =====================================================================================

-- Migration mau: gia su sau khi trien khai, nhom muon truy van nhanh ticket theo tung game
-- (bao cao "loai game bi loi nhieu nhat") - them index thay vi tao lai bang.
CREATE INDEX idx_ticket_game ON tickets(game_id);
GO

-- Migration mau: cho phep Staff ghi chu noi bo (khong hien thi cho User) tren 1 ticket.
-- T-SQL khong ho tro AFTER <cot> nhu MySQL, cot moi se duoc them vao cuoi bang (khong anh huong
-- logic vi Java doc/ghi theo ten cot, khong theo vi tri).
ALTER TABLE tickets ADD internal_note NVARCHAR(500) NULL;
GO

-- =====================================================================================
-- 3) VIEW
-- =====================================================================================

-- View gop thong tin ticket day du, dung truc tiep cho Dashboard va bao cao xuat file.
CREATE OR ALTER VIEW v_ticket_full AS
SELECT
    t.id, t.ticket_code, t.title, t.status, t.priority, t.escalation_level,
    t.sla_deadline, t.created_at, t.resolved_at, t.closed_at,
    u.full_name  AS user_name, u.email AS user_email,
    s.full_name  AS staff_name,
    g.name       AS game_name,
    c.name       AS category_name,
    r.score      AS rating_score
FROM tickets t
JOIN users u ON u.id = t.user_id
LEFT JOIN users s ON s.id = t.staff_id
JOIN games g ON g.id = t.game_id
JOIN ticket_categories c ON c.id = t.category_id
LEFT JOIN ratings r ON r.ticket_id = t.id;
GO

-- View workload hien tai cua tung Staff - dung cho man hinh Hang doi.
-- CAST score sang DECIMAL truoc khi AVG(): T-SQL, khac MySQL, tra ve so nguyen (lam tron mat phan
-- thap phan) neu AVG() tren cot kieu TINYINT/INT ma khong ep kieu truoc.
CREATE OR ALTER VIEW v_staff_workload AS
SELECT
    u.id AS staff_id, u.full_name AS staff_name, u.current_workload,
    (SELECT ROUND(AVG(CAST(r.score AS DECIMAL(5,2))), 2) FROM ratings r WHERE r.staff_id = u.id) AS avg_rating,
    (SELECT COUNT(*) FROM tickets t WHERE t.staff_id = u.id AND t.status IN ('NEW','OPEN','PENDING')) AS open_tickets
FROM users u
WHERE u.role = 'STAFF';
GO

-- =====================================================================================
-- 4) STORED PROCEDURE
-- =====================================================================================

-- Giai phong cac ticket bi khoa qua han (locked_until < now) - phong khi Staff dong trinh duyet
-- dot ngot ma khong bam "Release". Co the goi thu cong hoac dat SQL Server Agent Job goi dinh ky
-- (bo sung cho Singleton Bean o tang ung dung - xem TicketLockService).
CREATE OR ALTER PROCEDURE sp_release_expired_locks
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE tickets
    SET locked_by = NULL, locked_until = NULL
    WHERE locked_until IS NOT NULL AND locked_until < SYSDATETIME();
END
GO

-- Tra ve toan bo thong ke nhanh cho 1 Staff cu the (dung khi can debug/doi soat voi API dashboard).
CREATE OR ALTER PROCEDURE sp_staff_summary
    @p_staff_id BIGINT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        COUNT(*) AS total_tickets,
        SUM(CASE WHEN status IN ('NEW','OPEN','PENDING') THEN 1 ELSE 0 END) AS open_tickets,
        SUM(CASE WHEN status = 'CLOSED' THEN 1 ELSE 0 END) AS closed_tickets,
        (SELECT ROUND(AVG(CAST(score AS DECIMAL(5,2))), 2) FROM ratings WHERE staff_id = @p_staff_id) AS avg_rating
    FROM tickets
    WHERE staff_id = @p_staff_id;
END
GO

-- =====================================================================================
-- 5) TRIGGER
-- T-SQL khong co "BEFORE" trigger nhu MySQL (chi co AFTER / INSTEAD OF), va lam viec theo tap
-- hop dong (inserted/deleted) thay vi tung dong (FOR EACH ROW + NEW/OLD).
-- =====================================================================================

-- Tu dong dien updated_at moi khi ticket doi du lieu - tuong duong @PreUpdate ben tang JPA,
-- giu lai o DB de dam bao dung ngay ca khi co ai do sua du lieu truc tiep bang SQL (ngoai app).
CREATE OR ALTER TRIGGER trg_tickets_after_update
ON tickets
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    -- SQL Server mac dinh CHAN de quy truc tiep cua trigger (option recursive_triggers = OFF cua
    -- database), nen cau UPDATE ben duoi se KHONG tu goi lai chinh trigger nay.
    UPDATE t
    SET t.updated_at = SYSDATETIME()
    FROM tickets t
    JOIN inserted i ON i.id = t.id;
END
GO

-- Khong cho phep xoa mot User con dang co ticket OPEN/PENDING gan cho ho (Staff) - bao ve du lieu
-- toan ven o muc DB, bo sung cho kiem tra o tang Service. Dung AFTER DELETE + ROLLBACK (thay cho
-- BEFORE DELETE + SIGNAL SQLSTATE cua MySQL, vi T-SQL khong co BEFORE trigger).
CREATE OR ALTER TRIGGER trg_users_after_delete
ON users
AFTER DELETE
AS
BEGIN
    SET NOCOUNT ON;
    IF EXISTS (
        SELECT 1
        FROM tickets t
        JOIN deleted d ON d.id = t.staff_id
        WHERE t.status IN ('NEW','OPEN','PENDING')
    )
    BEGIN
        RAISERROR(N'Khong the xoa Staff dang con ticket chua xu ly xong', 16, 1);
        ROLLBACK TRANSACTION;
        RETURN;
    END
END
GO

-- ========== Phan VIEW / PROCEDURE / TRIGGER hoan tat ==========

-- =====================================================================================
-- 6) INSERT SAMPLE DATA
-- Mat khau demo (da bam bang BCrypt, xem PasswordUtil.java): Admin@123 / Staff@123 / User@123
-- Neu AppContextListener (tang Java) cung chay, no se tu phat hien bang users da co du lieu va
-- BO QUA seed lai - khong xay ra trung du lieu du chon ca 2 cach.
-- =====================================================================================

INSERT INTO users (email, password_hash, full_name, role, status, current_workload) VALUES
(N'admin@garena-helpdesk.vn', '$2a$10$2HJZ/iKfr8rWIup8xwlN.OW3rVFW0hRHy58MlKJ40trOyLLZgSUEy', N'Quan Tri Vien', 'ADMIN', 'ACTIVE', 0),
(N'staff@garena-helpdesk.vn', '$2a$10$BZtTx3B4bepjz2qVNHVWBuTfGcFBIcA107MaPveImhNL56Er.bDiC', N'Nhan Vien Ho Tro', 'STAFF', 'ACTIVE', 0),
(N'staff2@garena-helpdesk.vn', '$2a$10$BZtTx3B4bepjz2qVNHVWBuTfGcFBIcA107MaPveImhNL56Er.bDiC', N'Nhan Vien Ho Tro 2', 'STAFF', 'ACTIVE', 0),
(N'user@garena-helpdesk.vn', '$2a$10$IFZMqAI4/WvbqQpVvdtZru/gpw3RtUmKBlCN4hB6WaB0m1C7XI7nO', N'Nguyen Van A (Demo)', 'USER', 'ACTIVE', 0);
GO

INSERT INTO games (name, genre, color_hex) VALUES
(N'Lien Quan Mobile', N'MOBA', '#f5484f'),
(N'Free Fire', N'Battle Royale', '#ff8a00'),
(N'Bang Bang', N'MOBA', '#3b82f6');
GO

INSERT INTO ticket_categories (code, name, default_priority, target_queue) VALUES
('REFUND', N'Thanh toan & Nap tien', 'HIGH', 'BILLING'),
('ACCOUNT', N'Tai khoan', 'MEDIUM', 'SECURITY'),
('TECHNICAL', N'Loi ky thuat', 'MEDIUM', 'TECH'),
('OTHER', N'Khac', 'LOW', 'GENERAL');
GO

INSERT INTO sla_configs (priority, response_hours) VALUES
('HIGH', 4), ('MEDIUM', 8), ('LOW', 24);
GO

INSERT INTO wallets (user_id, balance) VALUES (4, 0);
GO

INSERT INTO tickets (ticket_code, user_id, game_id, category_id, staff_id, title, description,
                      priority, escalation_level, status, sla_deadline, created_at) VALUES
('TK-20260710-001', 4, 1, 3, 2, N'Khong the dang nhap sau khi cap nhat',
 N'Sau khi cap nhat game phien ban moi, toi khong the dang nhap duoc tai khoan.',
 'MEDIUM', 1, 'OPEN', DATEADD(HOUR, 8, SYSDATETIME()), DATEADD(DAY, -2, SYSDATETIME())),
('TK-20260711-001', 4, 2, 1, NULL, N'Yeu cau hoan tien goi kim cuong',
 N'Toi mua nham goi kim cuong nhung chua su dung, mong duoc hoan tien.',
 'HIGH', 1, 'PENDING_ASSIGNMENT', DATEADD(HOUR, 4, SYSDATETIME()), DATEADD(DAY, -1, SYSDATETIME())),
('TK-20260709-001', 4, 1, 3, 2, N'Giat lag khi vao tran dau',
 N'Tu 3 ngay nay toi bi giat lag lien tuc khi vao tran, mang wifi van binh thuong.',
 'LOW', 1, 'CLOSED', DATEADD(DAY, -1, SYSDATETIME()), DATEADD(DAY, -4, SYSDATETIME()));
GO

UPDATE tickets SET resolved_at = DATEADD(DAY, -2, SYSDATETIME()), closed_at = DATEADD(DAY, -1, SYSDATETIME())
WHERE ticket_code = 'TK-20260709-001';
GO

UPDATE users SET current_workload = 1 WHERE id = 2;
GO

INSERT INTO ticket_messages (ticket_id, sender_id, sender_role, message) VALUES
(1, 4, 'USER', N'Toi da thu dang nhap lai nhieu lan nhung van bao loi.'),
(1, 2, 'STAFF', N'Chao ban, ban vui long cho minh xin ma loi hien thi tren man hinh nhe.'),
(3, 4, 'USER', N'Cam on ban da ho tro, gio da vao game binh thuong roi.');
GO

INSERT INTO ticket_history (ticket_id, actor_id, actor_name_snapshot, action, old_value, new_value, reason) VALUES
(1, 4, N'Nguyen Van A (Demo)', N'Tao ticket moi', NULL, 'NEW', NULL),
(1, 2, N'Nhan Vien Ho Tro', N'Nhan ticket (khoa 15 phut)', NULL, N'Nhan Vien Ho Tro', NULL),
(3, 4, N'Nguyen Van A (Demo)', N'Tao ticket moi', NULL, 'NEW', NULL),
(3, 2, N'Nhan Vien Ho Tro', N'Cap nhat trang thai', 'OPEN', 'RESOLVED', N'Da huong dan xu ly xong'),
(3, 4, N'Nguyen Van A (Demo)', N'Xac nhan da giai quyet + danh gia dich vu', 'RESOLVED', 'CLOSED', N'Diem: 5');
GO

INSERT INTO ratings (ticket_id, staff_id, user_id, score, comment) VALUES
(3, 2, 4, 5, N'Ho tro nhanh va nhiet tinh!');
GO

INSERT INTO notifications (user_id, ticket_id, title, body, type, is_read) VALUES
(4, 1, N'Ticket dang duoc xu ly', N'Ticket TK-20260710-001 da duoc Staff tiep nhan.', 'ASSIGN', 0),
(2, 1, N'Ban duoc giao ticket moi', N'Ticket TK-20260710-001 vua duoc dieu phoi cho ban.', 'ASSIGN', 1);
GO

INSERT INTO canned_responses (shortcut, title, body_template, created_by) VALUES
('/refund_deny', N'Tu choi hoan tien', N'Xin chao {tenNguoiDung}, yeu cau hoan tien cho {game} da bi tu choi vi khong dap ung dieu kien hoan tien tu dong.', 2),
('/password_reset', N'Huong dan doi mat khau', N'Xin chao {tenNguoiDung}, ban vui long vao muc Quen mat khau tren trang dang nhap de nhan OTP dat lai mat khau.', 2),
('/ack', N'Xac nhan da tiep nhan', N'Xin chao {tenNguoiDung}, ticket {maTicket} cua ban da duoc {tenNhanVien} tiep nhan va dang xu ly.', 2);
GO

INSERT INTO faq_articles (category, question, answer, created_by) VALUES
(N'Tai khoan', N'Lam sao de doi mat khau?', N'Vao trang Dang nhap, chon "Quen mat khau", nhap email va lam theo huong dan OTP.', 1),
(N'Thanh toan', N'Toi mua nham vat pham thi lam sao?', N'Ban co the gui ticket loai "Thanh toan & Nap tien" kem ly do, he thong se tu dong xet duyet neu du dieu kien.', 1),
(N'Ky thuat', N'Game bi giat lag phai lam sao?', N'Kiem tra ket noi mang, dong cac ung dung chay nen, va cap nhat game len phien ban moi nhat.', 1);
GO

INSERT INTO purchases (user_id, game_id, purchase_date, playtime_hours, amount, payment_method) VALUES
(4, 2, CAST(DATEADD(DAY, -5, SYSDATETIME()) AS DATE), 1.5, 450000, 'MOMO');
GO

-- ========== Phan INSERT sample data hoan tat ==========
