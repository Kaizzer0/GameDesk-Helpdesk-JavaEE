-- =====================================================================================
-- GAMEDESK / GARENA HELPDESK - SAMPLE DATA MO RONG (thay the muc "6) INSERT SAMPLE DATA"
-- trong database/schema.sql)
--
-- CACH DUNG:
--   1. Chay database/schema.sql nhu binh thuong NHUNG XOA / bo qua toan bo khoi
--      "6) INSERT SAMPLE DATA" (tu dong INSERT INTO users ... cho den het file).
--   2. Chay file nay ngay sau do (cung 1 phien SSMS/sqlcmd, dang o database garena_helpdesk).
--
-- File nay du dinh chay tren DATABASE MOI TAO (bang con rong) vi cac ID duoc gia dinh
-- tang dan tu 1 theo dung THU TU cau lenh INSERT ben duoi (IDENTITY(1,1)). Neu bang da co
-- du lieu, hay TRUNCATE truoc hoac tu doi lai ID cho phu hop.
--
-- Mat khau demo (BCrypt, xem PasswordUtil.java):
--   Admin@123  -> dung cho admin@garena-helpdesk.vn, admin2@garena-helpdesk.vn
--   Staff@123  -> dung cho staff@garena-helpdesk.vn ... staff4@garena-helpdesk.vn
--   User@123   -> dung cho user@garena-helpdesk.vn ... user5@garena-helpdesk.vn
-- =====================================================================================

USE garena_helpdesk;
GO

-- =====================================================================================
-- 0) DON SACH DU LIEU CU (bat buoc neu DB da chay schema.sql va co san du lieu mau goc,
--    vi day la nguyen nhan gay loi UNIQUE KEY / FOREIGN KEY khi chay lai file nay).
--    Xoa theo dung thu tu NGUOC voi khoa ngoai: bang con truoc, bang cha sau.
--    Sau khi xoa se RESEED lai IDENTITY ve 0 de lan insert tiep theo bat dau lai tu id = 1,
--    dung khop voi cac ID duoc gia dinh (comment) trong tung khoi INSERT ben duoi.
-- =====================================================================================
DELETE FROM incident_tickets;
DELETE FROM wallet_transactions;
DELETE FROM refund_requests;
DELETE FROM ratings;
DELETE FROM ticket_history;
DELETE FROM ticket_messages;
DELETE FROM ticket_attachments;
DELETE FROM notifications;
DELETE FROM tickets;              -- xoa toan bo 1 luot nen tu tham chieu merged_into_ticket_id khong bi vuong
DELETE FROM purchases;
DELETE FROM wallets;
DELETE FROM blacklists;
DELETE FROM canned_responses;
DELETE FROM faq_articles;
DELETE FROM sla_configs;
DELETE FROM ticket_categories;
DELETE FROM games;
DELETE FROM password_reset_tokens;
DELETE FROM email_verification_tokens;
DELETE FROM users;
GO

DBCC CHECKIDENT ('incident_tickets',           RESEED, 0);
DBCC CHECKIDENT ('wallet_transactions',        RESEED, 0);
DBCC CHECKIDENT ('refund_requests',            RESEED, 0);
DBCC CHECKIDENT ('ratings',                    RESEED, 0);
DBCC CHECKIDENT ('ticket_history',             RESEED, 0);
DBCC CHECKIDENT ('ticket_messages',            RESEED, 0);
DBCC CHECKIDENT ('ticket_attachments',         RESEED, 0);
DBCC CHECKIDENT ('notifications',              RESEED, 0);
DBCC CHECKIDENT ('tickets',                    RESEED, 0);
DBCC CHECKIDENT ('purchases',                  RESEED, 0);
-- wallets khong dung IDENTITY (PK = user_id) nen khong can reseed
DBCC CHECKIDENT ('blacklists',                 RESEED, 0);
DBCC CHECKIDENT ('canned_responses',           RESEED, 0);
DBCC CHECKIDENT ('faq_articles',               RESEED, 0);
DBCC CHECKIDENT ('sla_configs',                RESEED, 0);
DBCC CHECKIDENT ('ticket_categories',          RESEED, 0);
DBCC CHECKIDENT ('games',                      RESEED, 0);
DBCC CHECKIDENT ('password_reset_tokens',      RESEED, 0);
DBCC CHECKIDENT ('email_verification_tokens',  RESEED, 0);
DBCC CHECKIDENT ('users',                      RESEED, 0);
GO

-- =====================================================================================
-- 1) USERS (11 dong: 2 ADMIN, 4 STAFF, 5 USER) -> id du kien 1..11
-- =====================================================================================
INSERT INTO users (email, password_hash, full_name, role, status, current_workload) VALUES
(N'admin@garena-helpdesk.vn',  '$2a$10$2HJZ/iKfr8rWIup8xwlN.OW3rVFW0hRHy58MlKJ40trOyLLZgSUEy', N'Quan Tri Vien',              'ADMIN', 'ACTIVE',               0), -- id 1
(N'admin2@garena-helpdesk.vn', '$2a$10$2HJZ/iKfr8rWIup8xwlN.OW3rVFW0hRHy58MlKJ40trOyLLZgSUEy', N'Quan Tri Vien 2',            'ADMIN', 'ACTIVE',               0), -- id 2
(N'staff@garena-helpdesk.vn',  '$2a$10$BZtTx3B4bepjz2qVNHVWBuTfGcFBIcA107MaPveImhNL56Er.bDiC', N'Nhan Vien Ky Thuat (TECH)',   'STAFF', 'ACTIVE',               2), -- id 3
(N'staff2@garena-helpdesk.vn', '$2a$10$BZtTx3B4bepjz2qVNHVWBuTfGcFBIcA107MaPveImhNL56Er.bDiC', N'Nhan Vien Thanh Toan (BILLING)','STAFF','ACTIVE',              2), -- id 4
(N'staff3@garena-helpdesk.vn', '$2a$10$BZtTx3B4bepjz2qVNHVWBuTfGcFBIcA107MaPveImhNL56Er.bDiC', N'Nhan Vien Bao Mat (SECURITY)', 'STAFF', 'ACTIVE',              2), -- id 5
(N'staff4@garena-helpdesk.vn', '$2a$10$BZtTx3B4bepjz2qVNHVWBuTfGcFBIcA107MaPveImhNL56Er.bDiC', N'Nhan Vien Tong Hop (GENERAL)', 'STAFF', 'LOCKED',              1), -- id 6 (dang bi khoa tai khoan)
(N'user@garena-helpdesk.vn',   '$2a$10$IFZMqAI4/WvbqQpVvdtZru/gpw3RtUmKBlCN4hB6WaB0m1C7XI7nO', N'Nguyen Van A (Demo)',        'USER',  'ACTIVE',               0), -- id 7
(N'user2@garena-helpdesk.vn',  '$2a$10$IFZMqAI4/WvbqQpVvdtZru/gpw3RtUmKBlCN4hB6WaB0m1C7XI7nO', N'Tran Thi B',                 'USER',  'ACTIVE',               0), -- id 8
(N'user3@garena-helpdesk.vn',  '$2a$10$IFZMqAI4/WvbqQpVvdtZru/gpw3RtUmKBlCN4hB6WaB0m1C7XI7nO', N'Le Van C',                   'USER',  'ACTIVE',               0), -- id 9
(N'user4@garena-helpdesk.vn',  '$2a$10$IFZMqAI4/WvbqQpVvdtZru/gpw3RtUmKBlCN4hB6WaB0m1C7XI7nO', N'Pham Thi D',                 'USER',  'PENDING_VERIFICATION', 0), -- id 10 (chua xac minh email)
(N'user5@garena-helpdesk.vn',  '$2a$10$IFZMqAI4/WvbqQpVvdtZru/gpw3RtUmKBlCN4hB6WaB0m1C7XI7nO', N'Hoang Van E',                'USER',  'BANNED',              0); -- id 11 (bi cam vi vi pham)
GO

-- =====================================================================================
-- 2) EMAIL VERIFICATION TOKEN (cho user4 dang PENDING_VERIFICATION) -> id 1
-- =====================================================================================
INSERT INTO email_verification_tokens (user_id, token, expires_at, verified_at) VALUES
(10, N'6b6f2e2a-9e2b-4a7f-9f7c-verify-token-01', DATEADD(HOUR, 24, SYSDATETIME()), NULL);
GO

-- =====================================================================================
-- 3) PASSWORD RESET TOKEN (mo phong user2 vua yeu cau quen mat khau) -> id 1
-- =====================================================================================
INSERT INTO password_reset_tokens (user_id, otp_code, token, expires_at, used_at) VALUES
(8, N'482913', N'6c9f1a3d-reset-token-01', DATEADD(MINUTE, 15, SYSDATETIME()), NULL);
GO

-- =====================================================================================
-- 4) GAMES (5 dong) -> id 1..5
-- =====================================================================================
INSERT INTO games (name, genre, color_hex) VALUES
(N'Lien Quan Mobile',      N'MOBA',          '#f5484f'), -- id 1
(N'Free Fire',             N'Battle Royale', '#ff8a00'), -- id 2
(N'Bang Bang',             N'MOBA',          '#3b82f6'), -- id 3
(N'PUBG Mobile',           N'Battle Royale', '#facc15'), -- id 4
(N'Lien Minh Toc Chien',   N'MOBA',          '#22c55e'); -- id 5
GO

-- =====================================================================================
-- 5) TICKET CATEGORIES (4 dong) -> id 1..4
-- =====================================================================================
INSERT INTO ticket_categories (code, name, default_priority, target_queue) VALUES
('REFUND',    N'Thanh toan & Nap tien', 'HIGH',   'BILLING'),  -- id 1
('ACCOUNT',   N'Tai khoan',             'MEDIUM', 'SECURITY'), -- id 2
('TECHNICAL', N'Loi ky thuat',          'MEDIUM', 'TECH'),     -- id 3
('OTHER',     N'Khac',                  'LOW',    'GENERAL');  -- id 4
GO

-- =====================================================================================
-- 6) SLA CONFIGS (3 dong) -> id 1..3
-- =====================================================================================
INSERT INTO sla_configs (priority, response_hours, updated_by, updated_at) VALUES
('HIGH',   4,  1, DATEADD(DAY, -10, SYSDATETIME())),
('MEDIUM', 8,  1, DATEADD(DAY, -10, SYSDATETIME())),
('LOW',    24, 1, DATEADD(DAY, -10, SYSDATETIME()));
GO

-- =====================================================================================
-- 7) WALLETS (1 vi / user co role USER) -> user_id 7,8,9,10,11
-- =====================================================================================
INSERT INTO wallets (user_id, balance, updated_at) VALUES
(7,  150000, DATEADD(DAY, -1, SYSDATETIME())),
(8,  0,      NULL),
(9,  320000, DATEADD(DAY, -3, SYSDATETIME())),
(10, 0,      NULL),
(11, 0,      NULL);
GO

-- =====================================================================================
-- 8) TICKETS (14 dong) -> id 1..14
--    Quy uoc staff theo hang doi: staff id 3 = TECH, id 4 = BILLING, id 5 = SECURITY, id 6 = GENERAL
-- =====================================================================================
INSERT INTO tickets (ticket_code, user_id, game_id, category_id, staff_id, title, description,
                      priority, escalation_level, status, sla_deadline, created_at) VALUES
(N'TK-20260701-001', 7, 1, 3, 3, N'Khong the dang nhap sau khi cap nhat',
 N'Sau khi cap nhat game phien ban moi, toi khong the dang nhap duoc tai khoan.',
 'MEDIUM', 1, 'OPEN',     DATEADD(HOUR, 8, SYSDATETIME()),  DATEADD(DAY, -9, SYSDATETIME())), -- id 1
(N'TK-20260702-001', 7, 2, 1, 4, N'Yeu cau hoan tien goi kim cuong mua nham',
 N'Toi mua nham goi 500 kim cuong nhung chua su dung, mong duoc hoan tien.',
 'HIGH', 1, 'RESOLVED',  DATEADD(HOUR, 4, SYSDATETIME()),  DATEADD(DAY, -8, SYSDATETIME())), -- id 2
(N'TK-20260703-001', 8, 3, 2, 5, N'Tai khoan bi dang nhap tu thiet bi la',
 N'He thong bao co dang nhap tu mot thiet bi khac ma khong phai toi, xin ho tro bao mat lai.',
 'MEDIUM', 1, 'CLOSED',   DATEADD(HOUR, 8, SYSDATETIME()),  DATEADD(DAY, -7, SYSDATETIME())), -- id 3
(N'TK-20260704-001', 8, 1, 3, NULL, N'Game bi crash khi vao tran',
 N'Game tu dong thoat ra man hinh chinh moi khi vao duoc khoang 2 phut trong tran dau.',
 'LOW', 1, 'PENDING_ASSIGNMENT',        DATEADD(HOUR, 24, SYSDATETIME()), DATEADD(DAY, -1, SYSDATETIME())), -- id 4
(N'TK-20260705-001', 9, 4, 1, 4, N'Da thanh toan nhung khong nhan duoc UC',
 N'Toi da chuyen khoan thanh cong nhung sau 30 phut van chua thay UC cong vao tai khoan game.',
 'HIGH', 2, 'PENDING',    DATEADD(HOUR, 4, SYSDATETIME()),  DATEADD(DAY, -3, SYSDATETIME())), -- id 5
(N'TK-20260706-001', 9, 5, 4, 6, N'Gop y giao dien ung dung',
 N'Ung dung nen co che do toi (dark mode) de de nhin hon khi dung ban dem.',
 'LOW', 1, 'CLOSED',      DATEADD(HOUR, 24, SYSDATETIME()), DATEADD(DAY, -6, SYSDATETIME())), -- id 6
(N'TK-20260707-001', 10, 2, 2, 5, N'Khong nhan duoc email xac minh tai khoan',
 N'Toi da dang ky tai khoan hon 1 gio nhung chua nhan duoc email xac minh, da kiem tra spam.',
 'MEDIUM', 1, 'OPEN',     DATEADD(HOUR, 8, SYSDATETIME()),  DATEADD(DAY, -1, SYSDATETIME())), -- id 7
(N'TK-20260708-001', 10, 3, 3, 3, N'Giat lag nghiem trong tren mang 4G',
 N'Ket noi 4G on dinh nhung game van bi giat lag lien tuc trong tran dau xep hang.',
 'HIGH', 1, 'RESOLVED',  DATEADD(HOUR, 4, SYSDATETIME()),  DATEADD(DAY, -2, SYSDATETIME())), -- id 8
(N'TK-20260709-001', 11, 1, 1, 4, N'Yeu cau hoan tien sau khi bi khoa tai khoan',
 N'Toi bi khoa tai khoan nhung van con giao dich nap tien chua su dung, yeu cau hoan lai.',
 'HIGH', 1, 'CLOSED',     DATEADD(HOUR, 4, SYSDATETIME()),  DATEADD(DAY, -5, SYSDATETIME())), -- id 9
(N'TK-20260710-001', 7, 4, 3, 3, N'Mat ket noi may chu lien tuc',
 N'Tu chieu nay toi bi rot mang/mat ket noi may chu game lien tuc du wifi binh thuong.',
 'MEDIUM', 2, 'OPEN',     DATEADD(HOUR, 8, SYSDATETIME()),  DATEADD(HOUR, -20, SYSDATETIME())), -- id 10 (master, se duoc merge)
(N'TK-20260710-002', 7, 4, 3, 3, N'Server lag / rot mang khi choi',
 N'Tuong tu nhieu nguoi khac, toi cung bi rot ket noi may chu lien tuc chieu nay.',
 'MEDIUM', 1, 'MERGED',   DATEADD(HOUR, 8, SYSDATETIME()),  DATEADD(HOUR, -18, SYSDATETIME())), -- id 11 (bi gop vao id 10)
(N'TK-20260711-001', 8, 5, 4, NULL, N'Hoi ve chuong trinh doi thuong',
 N'Toi muon hoi chi tiet dieu kien tham gia chuong trinh doi thuong thang nay.',
 'LOW', 1, 'PENDING_ASSIGNMENT',         DATEADD(HOUR, 24, SYSDATETIME()), DATEADD(HOUR, -5, SYSDATETIME())), -- id 12
(N'TK-20260712-001', 9, 1, 2, 5, N'Quen ten dang nhap tai khoan',
 N'Toi con nho email nhung khong nho duoc ten hien thi tai khoan de khoi phuc.',
 'MEDIUM', 1, 'OPEN',     DATEADD(HOUR, 8, SYSDATETIME()),  DATEADD(HOUR, -10, SYSDATETIME())), -- id 13
(N'TK-20260713-001', 10, 2, 1, 4, N'Nap tien bi tru tien nhung chua nhan duoc vat pham',
 N'Giao dich nap 200.000d bi tru trong sao ke ngan hang nhung tai khoan game khong nhan duoc.',
 'HIGH', 1, 'PENDING',    DATEADD(HOUR, 4, SYSDATETIME()),  DATEADD(HOUR, -2, SYSDATETIME())); -- id 14
GO

-- Cap nhat cac moc thoi gian resolved/closed cho nhung ticket da RESOLVED/CLOSED (mo phong trigger updated_at)
UPDATE tickets SET resolved_at = DATEADD(DAY, -7, SYSDATETIME()), closed_at = DATEADD(DAY, -6, SYSDATETIME()) WHERE id = 3;
UPDATE tickets SET resolved_at = DATEADD(DAY, -8, SYSDATETIME())                                             WHERE id = 2;
UPDATE tickets SET resolved_at = DATEADD(DAY, -6, SYSDATETIME()), closed_at = DATEADD(DAY, -5, SYSDATETIME()) WHERE id = 6;
UPDATE tickets SET resolved_at = DATEADD(DAY, -2, SYSDATETIME())                                             WHERE id = 8;
UPDATE tickets SET resolved_at = DATEADD(DAY, -5, SYSDATETIME()), closed_at = DATEADD(DAY, -4, SYSDATETIME()) WHERE id = 9;
GO

-- Ghi chu noi bo (cot internal_note them qua ALTER TABLE trong schema.sql) cho 2 ticket dang xu ly
UPDATE tickets SET internal_note = N'Nghi ngo do server vung Ha Noi qua tai, da bao doi ha tang.' WHERE id = 10;
UPDATE tickets SET internal_note = N'Da doi chieu voi bien lai ngan hang, cho ke toan xac nhan.'  WHERE id = 14;
GO

-- Merge: TK-20260710-002 (id 11) duoc gop vao TK-20260710-001 (id 10)
UPDATE tickets SET merged_into_ticket_id = 10 WHERE id = 11;
GO

-- Mo phong 1 ticket dang bi Staff khoa de xu ly (TicketLockService)
UPDATE tickets SET locked_by = 3, locked_until = DATEADD(MINUTE, 15, SYSDATETIME()) WHERE id = 1;
GO

-- Danh dau ticket co yeu cau hoan tien
UPDATE tickets SET refund_requested = 1 WHERE id IN (2, 5, 9, 14);
GO

-- =====================================================================================
-- 9) TICKET ATTACHMENTS -> id 1..4
-- =====================================================================================
INSERT INTO ticket_attachments (ticket_id, file_name, file_url) VALUES
(1,  N'loi-dang-nhap.png',        N'/uploads/tickets/1/loi-dang-nhap.png'),
(3,  N'canh-bao-dang-nhap-la.jpg',N'/uploads/tickets/3/canh-bao-dang-nhap-la.jpg'),
(8,  N'video-giat-lag.mp4',       N'/uploads/tickets/8/video-giat-lag.mp4'),
(14, N'bien-lai-chuyen-khoan.png',N'/uploads/tickets/14/bien-lai-chuyen-khoan.png');
GO

-- =====================================================================================
-- 10) TICKET MESSAGES -> id 1..10
-- =====================================================================================
INSERT INTO ticket_messages (ticket_id, sender_id, sender_role, message) VALUES
(1, 7, 'USER',  N'Toi da thu dang nhap lai nhieu lan nhung van bao loi.'),
(1, 3, 'STAFF', N'Chao ban, ban vui long cho minh xin ma loi hien thi tren man hinh nhe.'),
(1, 7, 'USER',  N'Ma loi la ERR_AUTH_004 ban oi.'),
(2, 4, 'STAFF', N'Chao ban, minh da kiem tra va se tien hanh hoan tien trong 24h toi.'),
(3, 5, 'STAFF', N'He thong da khoa dang nhap tu thiet bi la, ban vui long doi mat khau ngay.'),
(3, 8, 'USER',  N'Cam on ban, toi da doi mat khau xong roi.'),
(3, 5, 'STAFF', N'Tuyet voi, minh dong ticket nay nhe. Chuc ban choi game vui ve!'),
(8, 3, 'STAFF', N'Ban co the cho minh xin video quay man hinh luc bi giat lag khong?'),
(8, 10, 'USER', N'Toi vua gui video dinh kem roi nhe.'),
(8, 3, 'STAFF', N'Da xac nhan loi tu server vung, bo phan ha tang dang xu ly, cam on ban da phan hoi.');
GO

-- =====================================================================================
-- 11) TICKET HISTORY -> id 1..14
-- =====================================================================================
INSERT INTO ticket_history (ticket_id, actor_id, actor_name_snapshot, action, old_value, new_value, reason) VALUES
(1,  7, N'Nguyen Van A (Demo)',  N'Tao ticket moi',             NULL,     'NEW',    NULL),
(1,  3, N'Nhan Vien Ky Thuat (TECH)', N'Nhan ticket (khoa 15 phut)', NULL, N'Nhan Vien Ky Thuat (TECH)', NULL),
(1,  3, N'Nhan Vien Ky Thuat (TECH)', N'Cap nhat trang thai',   'NEW',    'OPEN',   N'Dang cho ma loi tu khach hang'),
(2,  7, N'Nguyen Van A (Demo)',  N'Tao ticket moi',             NULL,     'NEW',    NULL),
(2,  4, N'Nhan Vien Thanh Toan (BILLING)', N'Duyet hoan tien tu dong', 'NEW', 'RESOLVED', N'Du dieu kien hoan tien tu dong (chua su dung goi)'),
(3,  8, N'Tran Thi B',           N'Tao ticket moi',             NULL,     'NEW',    NULL),
(3,  5, N'Nhan Vien Bao Mat (SECURITY)', N'Khoa dang nhap tu thiet bi la', 'NEW', 'OPEN', NULL),
(3,  5, N'Nhan Vien Bao Mat (SECURITY)', N'Cap nhat trang thai', 'OPEN', 'RESOLVED', N'Da ho tro doi mat khau thanh cong'),
(3,  8, N'Tran Thi B',           N'Xac nhan da giai quyet + danh gia dich vu', 'RESOLVED', 'CLOSED', N'Diem: 5'),
(6,  9, N'Le Van C',             N'Tao ticket moi',             NULL,     'NEW',    NULL),
(6,  6, N'Nhan Vien Tong Hop (GENERAL)', N'Ghi nhan gop y va dong ticket', 'NEW', 'CLOSED', N'Da chuyen gop y cho doi San pham'),
(8,  10, N'Pham Thi D',          N'Tao ticket moi',             NULL,     'NEW',    NULL),
(8,  3, N'Nhan Vien Ky Thuat (TECH)', N'Cap nhat trang thai',   'OPEN',   'RESOLVED', N'Xac dinh loi ha tang server vung, da bao doi van hanh'),
(9,  4, N'Nhan Vien Thanh Toan (BILLING)', N'Tu choi yeu cau hoan tien', 'NEW', 'CLOSED', N'Tai khoan da bi cam vi vi pham dieu khoan, khong du dieu kien hoan tien'),
(10, 7, N'Nguyen Van A (Demo)',  N'Tao ticket moi',             NULL,     'NEW',    NULL),
(11, 7, N'Nguyen Van A (Demo)',  N'Tao ticket moi',             NULL,     'NEW',    NULL),
(11, 3, N'Nhan Vien Ky Thuat (TECH)', N'Gop ticket trung lap',  'NEW',    'MERGED', N'Trung noi dung voi TK-20260710-001');
GO

-- =====================================================================================
-- 12) RATINGS (chi cho ticket da CLOSED, moi ticket toi da 1 rating) -> id 1..3
-- =====================================================================================
INSERT INTO ratings (ticket_id, staff_id, user_id, score, comment) VALUES
(3, 5, 8,  5, N'Ho tro nhanh va bao mat rat tot!'),
(6, 6, 9,  4, N'Phan hoi nhiet tinh, mong som co dark mode.'),
(9, 4, 11, 2, N'Khong hai long vi khong duoc hoan tien.');
GO

-- =====================================================================================
-- 13) NOTIFICATIONS -> id 1..10
-- =====================================================================================
INSERT INTO notifications (user_id, ticket_id, title, body, type, is_read) VALUES
(7,  1,  N'Ticket dang duoc xu ly',      N'Ticket TK-20260701-001 da duoc Staff tiep nhan.',        'ASSIGN',   0),
(3,  1,  N'Ban duoc giao ticket moi',    N'Ticket TK-20260701-001 vua duoc dieu phoi cho ban.',     'ASSIGN',   1),
(7,  2,  N'Ticket da duoc giai quyet',   N'Yeu cau hoan tien TK-20260702-001 da duoc duyet.',       'CLOSE',    0),
(8,  3,  N'Ticket da dong',              N'Ticket TK-20260703-001 da duoc dong sau khi xu ly xong.',
 'CLOSE',    1),
(9,  5,  N'Ticket sap qua han SLA',      N'Ticket TK-20260705-001 sap qua han phan hoi, vui long theo doi.', 'SLA', 0),
(4,  5,  N'Ticket duoc nang muc uu tien','Ticket TK-20260705-001 da duoc nang len escalation level 2.',
 'ESCALATE', 0),
(10, 7,  N'Ticket moi da duoc tao',      N'Ticket TK-20260707-001 cua ban da duoc ghi nhan.',       'NEW',      1),
(10, 8,  N'Nhan vien da phan hoi ticket',N'Ticket TK-20260708-001 co phan hoi moi tu nhan vien ho tro.', 'REPLY', 0),
(11, 9,  N'Yeu cau hoan tien bi tu choi',N'Ticket TK-20260709-001 da bi tu choi hoan tien.',        'CLOSE',    0),
(7,  10, N'Ticket duoc tiep nhan',       N'Ticket TK-20260710-001 dang duoc nhan vien xu ly.',      'ASSIGN',   0);
GO

-- =====================================================================================
-- 14) CANNED RESPONSES -> id 1..5
-- =====================================================================================
INSERT INTO canned_responses (shortcut, title, body_template, created_by) VALUES
('/refund_deny',    N'Tu choi hoan tien',           N'Xin chao {tenNguoiDung}, yeu cau hoan tien cho {game} da bi tu choi vi khong dap ung dieu kien hoan tien tu dong.', 4),
('/refund_approve', N'Chap nhan hoan tien',         N'Xin chao {tenNguoiDung}, yeu cau hoan tien cho {game} da duoc chap nhan. So tien se duoc hoan trong vong 24h.',     4),
('/password_reset', N'Huong dan doi mat khau',      N'Xin chao {tenNguoiDung}, ban vui long vao muc Quen mat khau tren trang dang nhap de nhan OTP dat lai mat khau.',   5),
('/ack',            N'Xac nhan da tiep nhan',       N'Xin chao {tenNguoiDung}, ticket {maTicket} cua ban da duoc {tenNhanVien} tiep nhan va dang xu ly.',                3),
('/lag_guide',      N'Huong dan xu ly giat lag',    N'Xin chao {tenNguoiDung}, ban vui long kiem tra ket noi mang, dong ung dung chay nen va cap nhat game len ban moi nhat de khac phuc giat lag.', 3);
GO

-- =====================================================================================
-- 15) FAQ ARTICLES -> id 1..8
-- =====================================================================================
INSERT INTO faq_articles (category, question, answer, view_count, created_by) VALUES
(N'Tai khoan',  N'Lam sao de doi mat khau?',
 N'Vao trang Dang nhap, chon "Quen mat khau", nhap email va lam theo huong dan OTP.', 152, 1),
(N'Tai khoan',  N'Toi khong nhan duoc email xac minh thi lam sao?',
 N'Kiem tra thu muc Spam, hoac lien he ho tro de duoc gui lai email xac minh moi.', 47, 5),
(N'Thanh toan', N'Toi mua nham vat pham thi lam sao?',
 N'Ban co the gui ticket loai "Thanh toan & Nap tien" kem ly do, he thong se tu dong xet duyet neu du dieu kien.', 210, 1),
(N'Thanh toan', N'Da bi tru tien nhung chua nhan duoc vat pham, xu ly the nao?',
 N'Vui long gui ticket kem bien lai giao dich, doi ke toan se doi chieu trong vong 24-48h.', 88, 4),
(N'Ky thuat',   N'Game bi giat lag phai lam sao?',
 N'Kiem tra ket noi mang, dong cac ung dung chay nen, va cap nhat game len phien ban moi nhat.', 305, 3),
(N'Ky thuat',   N'Game bi crash / tu thoat khi vao tran?',
 N'Thu go cai va cai lai ung dung, dam bao thiet bi con du bo nho trong va dang chay he dieu hanh moi nhat.', 176, 3),
(N'Bao mat',    N'Lam sao biet tai khoan bi dang nhap trai phep?',
 N'He thong se gui thong bao neu phat hien dang nhap tu thiet bi/vi tri la, ban nen doi mat khau ngay khi nhan duoc canh bao.', 63, 5),
(N'Khac',       N'Lam sao de gop y tinh nang moi cho ung dung?',
 N'Ban co the tao ticket loai "Khac" de gui gop y, doi San pham se xem xet trong cac ban cap nhat tiep theo.', 39, 2);
GO

-- =====================================================================================
-- 16) PURCHASES -> id 1..8
-- =====================================================================================
INSERT INTO purchases (user_id, game_id, purchase_date, playtime_hours, amount, payment_method) VALUES
(7,  2, CAST(DATEADD(DAY, -8, SYSDATETIME())  AS DATE), 1.5,  450000, 'MOMO'),
(7,  1, CAST(DATEADD(DAY, -20, SYSDATETIME()) AS DATE), 88.0, 120000, 'ZALOPAY'),
(8,  3, CAST(DATEADD(DAY, -3, SYSDATETIME())  AS DATE), 12.0, 90000,  'VNPAY'),
(9,  4, CAST(DATEADD(DAY, -3, SYSDATETIME())  AS DATE), 5.0,  250000, 'MOMO'),
(9,  5, CAST(DATEADD(DAY, -15, SYSDATETIME()) AS DATE), 40.0, 60000,  'THE_CAO'),
(10, 2, CAST(DATEADD(DAY, -1, SYSDATETIME())  AS DATE), 0.5,  200000, 'BANK_TRANSFER'),
(10, 3, CAST(DATEADD(DAY, -30, SYSDATETIME()) AS DATE), 200.0,150000, 'MOMO'),
(11, 1, CAST(DATEADD(DAY, -40, SYSDATETIME()) AS DATE), 15.0, 300000, 'ZALOPAY');
GO

-- =====================================================================================
-- 17) REFUND REQUESTS (moi ticket toi da 1 refund request) -> id 1..4
-- =====================================================================================
INSERT INTO refund_requests (ticket_id, amount, payment_method, bank_account, reason, result, reviewed_by, created_at, reviewed_at) VALUES
(2,  450000, 'MOMO',           NULL,                  N'Mua nham goi kim cuong, chua su dung',        'AUTO_APPROVED',  4, DATEADD(DAY, -8, SYSDATETIME()), DATEADD(DAY, -8, SYSDATETIME())),
(5,  250000, 'MOMO',           NULL,                  N'Da thanh toan nhung chua nhan duoc UC',        'PENDING_REVIEW', NULL, DATEADD(DAY, -3, SYSDATETIME()), NULL),
(9,  300000, 'ZALOPAY',        NULL,                  N'Con giao dich nap tien chua su dung truoc khi bi khoa tai khoan', 'REJECTED', 4, DATEADD(DAY, -5, SYSDATETIME()), DATEADD(DAY, -4, SYSDATETIME())),
(14, 200000, 'BANK_TRANSFER',  N'0123456789 - Vietcombank', N'Bi tru tien nhung chua nhan vat pham',   'PENDING_REVIEW', NULL, DATEADD(HOUR, -2, SYSDATETIME()), NULL);
GO

-- =====================================================================================
-- 18) WALLET TRANSACTIONS -> id 1..3
-- =====================================================================================
INSERT INTO wallet_transactions (wallet_user_id, ticket_id, amount, type, created_at) VALUES
(7, 2, 450000, 'REFUND', DATEADD(DAY, -8, SYSDATETIME())),
(9, NULL,      50000,   'ADJUST', DATEADD(DAY, -2, SYSDATETIME())),
(7, NULL,     -300000,  'ADJUST', DATEADD(DAY, -1, SYSDATETIME()));
GO

-- =====================================================================================
-- 19) BLACKLISTS -> id 1..3
-- =====================================================================================
INSERT INTO blacklists (identifier, type, reason, expires_at, created_by) VALUES
(N'user5@garena-helpdesk.vn', 'EMAIL', N'Gian lan giao dich nap tien nhieu lan',        NULL,                          1),
(N'203.113.152.44',           'IP',    N'Phat hien spam tao ticket ao (bot)',            DATEADD(DAY, 30, SYSDATETIME()), 1),
(N'8f14e45fceea167a5a36dedd4bea2543', 'HWID', N'Thiet bi lien quan toi hack/cheat tool', NULL,                          2);
GO

-- =====================================================================================
-- 20) INCIDENT TICKETS (ket qua cua thao tac Merge o tren) -> id 1
-- =====================================================================================
INSERT INTO incident_tickets (master_ticket_id, resolution, created_by) VALUES
(10, N'Gop 2 ticket bao loi mat ket noi may chu cung khung gio, xac dinh chung 1 nguyen nhan ha tang.', 3);
GO

-- =====================================================================================
-- 21) Dong bo lai current_workload cho tung Staff theo so ticket dang mo (NEW/OPEN/PENDING)
-- =====================================================================================
UPDATE u
SET u.current_workload = t.open_count
FROM users u
JOIN (
    SELECT staff_id, COUNT(*) AS open_count
    FROM tickets
    WHERE staff_id IS NOT NULL AND status IN ('NEW','OPEN','PENDING')
    GROUP BY staff_id
) t ON t.staff_id = u.id;
GO

