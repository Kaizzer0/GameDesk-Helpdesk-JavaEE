# PHẦN 5 — SƠ ĐỒ ERD

Dùng cú pháp Mermaid `erDiagram` — dán trực tiếp vào https://mermaid.live hoặc plugin Mermaid của NetBeans/VSCode để xem hình.

```mermaid
erDiagram
    USERS ||--o| WALLETS : "1-1 (shared PK)"
    USERS ||--o{ TICKETS : "gửi (user_id)"
    USERS ||--o{ TICKETS : "xử lý (staff_id)"
    USERS ||--o{ EMAIL_VERIFICATION_TOKENS : ""
    USERS ||--o{ PASSWORD_RESET_TOKENS : ""
    USERS ||--o{ TICKET_MESSAGES : "gửi tin nhắn"
    USERS ||--o{ TICKET_HISTORY : "thực hiện hành động"
    USERS ||--o{ NOTIFICATIONS : "nhận"
    USERS ||--o{ RATINGS : "đánh giá / được đánh giá"
    USERS ||--o{ CANNED_RESPONSES : "tạo mẫu"
    USERS ||--o{ PURCHASES : "mua"
    USERS ||--o{ BLACKLISTS : "tạo bởi Admin"
    USERS ||--o{ INCIDENT_TICKETS : "tạo bởi Staff"
    USERS ||--o{ FAQ_ARTICLES : "tạo bởi Admin"

    GAMES ||--o{ TICKETS : ""
    GAMES ||--o{ PURCHASES : ""

    TICKET_CATEGORIES ||--o{ TICKETS : "định tuyến (target_queue)"

    TICKETS ||--o{ TICKET_ATTACHMENTS : ""
    TICKETS ||--o{ TICKET_MESSAGES : ""
    TICKETS ||--o{ TICKET_HISTORY : ""
    TICKETS ||--o{ NOTIFICATIONS : ""
    TICKETS ||--o| RATINGS : "1 đánh giá duy nhất"
    TICKETS ||--o| REFUND_REQUESTS : "1 yêu cầu duy nhất"
    TICKETS ||--o| INCIDENT_TICKETS : "là ticket master"
    TICKETS ||--o{ WALLET_TRANSACTIONS : ""
    TICKETS |o--o{ TICKETS : "merged_into_ticket_id (tự tham chiếu)"

    WALLETS ||--o{ WALLET_TRANSACTIONS : ""

    USERS {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar full_name
        enum role
        enum status
        int current_workload
    }
    WALLETS {
        bigint user_id PK "FK -> users.id"
        decimal balance
    }
    GAMES {
        bigint id PK
        varchar name
        varchar genre
    }
    TICKET_CATEGORIES {
        bigint id PK
        varchar code UK
        enum default_priority
        enum target_queue
    }
    TICKETS {
        bigint id PK
        varchar ticket_code UK
        bigint user_id FK
        bigint game_id FK
        bigint category_id FK
        bigint staff_id FK
        enum priority
        enum status
        tinyint escalation_level
        datetime sla_deadline
        bigint locked_by FK
        bigint merged_into_ticket_id FK
    }
    TICKET_ATTACHMENTS {
        bigint id PK
        bigint ticket_id FK
        varchar file_url
    }
    TICKET_MESSAGES {
        bigint id PK
        bigint ticket_id FK
        bigint sender_id FK
        text message
    }
    TICKET_HISTORY {
        bigint id PK
        bigint ticket_id FK "nullable"
        bigint actor_id FK "nullable"
        varchar action
    }
    NOTIFICATIONS {
        bigint id PK
        bigint user_id FK
        bigint ticket_id FK
        enum type
        boolean is_read
    }
    RATINGS {
        bigint id PK
        bigint ticket_id FK UK
        bigint staff_id FK
        tinyint score
    }
    CANNED_RESPONSES {
        bigint id PK
        varchar shortcut
        text body_template
        bigint created_by FK
    }
    PURCHASES {
        bigint id PK
        bigint user_id FK
        bigint game_id FK
        decimal amount
    }
    WALLET_TRANSACTIONS {
        bigint id PK
        bigint wallet_user_id FK
        bigint ticket_id FK
        decimal amount
        enum type
    }
    REFUND_REQUESTS {
        bigint id PK
        bigint ticket_id FK UK
        decimal amount
        enum result
    }
    BLACKLISTS {
        bigint id PK
        varchar identifier
        enum type
        bigint created_by FK
    }
    INCIDENT_TICKETS {
        bigint id PK
        bigint master_ticket_id FK UK
        text resolution
    }
    SLA_CONFIGS {
        bigint id PK
        enum priority UK
        int response_hours
    }
    FAQ_ARTICLES {
        bigint id PK
        varchar category
        varchar question
        int view_count
    }
    EMAIL_VERIFICATION_TOKENS {
        bigint id PK
        bigint user_id FK
        varchar token UK
    }
    PASSWORD_RESET_TOKENS {
        bigint id PK
        bigint user_id FK
        varchar otp_code
        varchar token UK
    }
```

**Ghi chú:** Không có bảng trung gian N-N nào trong thiết kế này — xem giải thích tại `04_THIET_KE_DATABASE.md` mục 3.
