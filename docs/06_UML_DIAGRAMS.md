# PHẦN 6 — BACKEND UML

## 1. Package Diagram

```mermaid
graph TD
    controller["com.garena.helpdesk.controller<br/>(Servlet)"]
    filter["com.garena.helpdesk.filter"]
    listener["com.garena.helpdesk.listener<br/>(MDB + ContextListener)"]
    service["com.garena.helpdesk.service<br/>(interface)"]
    serviceimpl["com.garena.helpdesk.service.impl<br/>(EJB Bean)"]
    dao["com.garena.helpdesk.dao<br/>(interface)"]
    daoimpl["com.garena.helpdesk.dao.impl"]
    entity["com.garena.helpdesk.entity<br/>(JPA)"]
    dto["com.garena.helpdesk.dto"]
    mapper["com.garena.helpdesk.mapper"]
    exception["com.garena.helpdesk.exception"]
    util["com.garena.helpdesk.util"]
    validator["com.garena.helpdesk.validator"]
    config["com.garena.helpdesk.config"]

    controller --> service
    controller --> dto
    controller --> mapper
    controller --> exception
    controller --> validator
    filter --> service
    listener --> service
    listener --> entity
    serviceimpl --> dao
    serviceimpl --> entity
    serviceimpl --> mapper
    serviceimpl --> dto
    serviceimpl --> exception
    serviceimpl --> config
    serviceimpl --> util
    daoimpl --> entity
    mapper --> entity
    mapper --> dto
```

Quy tắc phụ thuộc 1 chiều: `controller → service → dao → entity`. Không có chiều ngược (ví dụ `entity` không bao giờ import `service`), giữ đúng nguyên tắc Layered Architecture.

## 2. Layer Diagram

Xem ASCII diagram chi tiết tại `02_KIEN_TRUC_BACKEND.md` mục 1.

## 3. Component Diagram

```mermaid
graph LR
    Browser["Trình duyệt<br/>(JSP render + AJAX)"]
    GF["GlassFish 8.0+"]
    subgraph GF
        WebContainer["Web Container<br/>(Servlet/JSP/Filter)"]
        EJBContainer["EJB Container<br/>(Stateless/Singleton/MDB)"]
        JMSProvider["JMS Provider (OpenMQ)<br/>jms/TicketQueue"]
        TimerService["EJB Timer Service<br/>(@Schedule)"]
    end
    SqlServer[("SQL Server 2019+<br/>garena_helpdesk")]
    SMTP["SMTP Server<br/>(Gmail, tùy chọn)"]

    Browser -- HTTP/AJAX --> WebContainer
    WebContainer -- "@EJB" --> EJBContainer
    EJBContainer -- JPA/JTA --> SqlServer
    EJBContainer -- "gửi message" --> JMSProvider
    JMSProvider -- "onMessage()" --> EJBContainer
    TimerService -- "gọi định kỳ" --> EJBContainer
    EJBContainer -- JavaMail --> SMTP
```

## 4. Class Diagram (nhóm lớp trung tâm — )

```mermaid
classDiagram
    class Ticket {
        -Long id
        -String ticketCode
        -Priority priority
        -TicketStatus status
        -Integer escalationLevel
        -LocalDateTime slaDeadline
        -User lockedBy
        -Ticket mergedIntoTicket
    }
    class User {
        -Long id
        -String email
        -Role role
        -Integer currentWorkload
    }
    class TicketService {
        <<interface>>
        +createTicket(userId, req) TicketDetailDTO
        +updateStatus(ticketId, actor, status, reason)
        +reopen(ticketId, userId, reason)
        +sendMessage(ticketId, senderId, msg)
        +escalate(ticketId, actor, level, reason)
        +overrideStatus(ticketId, admin, status, reason)
    }
    class TicketServiceImpl {
        -TicketDao ticketDao
        -AuditService auditService
        -RefundEngineService refundEngineService
        -JMSContext jmsContext
    }
    class TicketDao {
        <<interface>>
        +findByTicketCode(code) Optional~Ticket~
        +search(status, priority, kw, page, size) List~Ticket~
        +findAllBreachingSla(now) List~Ticket~
    }
    class TicketLockService {
        <<interface, Singleton Bean>>
        +lock(ticketId, staffId, staffName)
        +unlock(ticketId, staffId)
        +isLocked(ticketId) boolean
    }
    class TicketRoutingMDB {
        <<Message-Driven Bean>>
        +onMessage(Message)
    }
    class SlaEscalationServiceImpl {
        <<Singleton, @Schedule>>
        +scanAndEscalate()
    }
    class RefundEngineService {
        <<interface, Stateless>>
        +evaluate(ticketId) RefundResult
    }

    TicketServiceImpl ..|> TicketService
    TicketServiceImpl --> TicketDao
    TicketServiceImpl --> TicketLockService
    TicketServiceImpl --> RefundEngineService
    TicketRoutingMDB --> TicketDao : (qua TicketRoutingService)
    SlaEscalationServiceImpl --> TicketDao
    Ticket "1" --> "0..1" User : lockedBy
    Ticket "1" --> "0..1" Ticket : mergedIntoTicket
    Ticket "*" --> "1" User : user
```

## 5. Sequence Diagram

### 5.1 — Tạo ticket và điều phối bất đồng bộ

```mermaid
sequenceDiagram
    actor U as User (JSP/AJAX)
    participant F as TicketBlacklistFilter
    participant S as TicketServlet
    participant TS as TicketServiceImpl
    participant Q as jms/TicketQueue
    participant MDB as TicketRoutingMDB
    participant RS as TicketRoutingServiceImpl
    participant DB as SQL Server

    U->>F: POST /api/tickets
 F->>F: kiểm tra IP trong Blacklist
    F->>S: chain.doFilter()
    S->>TS: createTicket(userId, req)
    TS->>DB: INSERT ticket (status=NEW)
    TS->>Q: send(ticket.id)  note right: bất đồng bộ, KHÔNG chờ
    TS-->>S: TicketDetailDTO
    S-->>U: 200 OK (trả về ngay)

    par Xử lý song song, không chặn response ở trên
        Q->>MDB: onMessage(ticketId)
        MDB->>RS: assignBestStaff(ticketId)
        RS->>DB: SELECT staff ORDER BY workload ASC
        RS->>DB: UPDATE ticket SET staff_id=..., status=OPEN
        RS->>DB: UPDATE users SET current_workload+1
        RS->>DB: INSERT notification (ASSIGN)
    end
```

### 5.2 — Nhận ticket (Singleton Lock)

```mermaid
sequenceDiagram
    actor St as Staff A
    actor St2 as Staff B (gần như đồng thời)
    participant Svl as TicketServlet
    participant Lock as TicketLockServiceImpl (Singleton, @Lock WRITE)
    participant DB as SQL Server

    St->>Svl: POST /api/tickets/{id}/receive
    Svl->>Lock: lock(ticketId, staffA)
    activate Lock
    St2->>Svl: POST /api/tickets/{id}/receive
    Svl->>Lock: lock(ticketId, staffB)
    note over Lock: @Lock(WRITE) đảm bảo 2 lời gọi<br/>được xử lý TUẦN TỰ, không xen kẽ
    Lock->>Lock: kiểm tra ConcurrentHashMap
    Lock->>DB: UPDATE tickets SET locked_by=staffA
    Lock-->>Svl: OK (staffA)
    deactivate Lock
    Lock->>Lock: phát hiện đã bị staffA khóa
    Lock-->>Svl: ConflictException("đang được xử lý")
    Svl-->>St2: 409 Conflict
```

## 6. Deployment Diagram

```mermaid
graph TB
    subgraph "Máy Client"
        Browser["Trình duyệt<br/>(Chrome/Edge)"]
    end
    subgraph "Máy chủ ứng dụng (1 máy trong nhóm hoặc server chung)"
        subgraph "GlassFish 8.0+ — port 8080"
            WAR["gamedesk-helpdesk.war"]
        end
    end
    subgraph "Máy chủ CSDL"
        SqlServer[("SQL Server 2019+ — port 1433<br/>garena_helpdesk")]
    end
    subgraph "Dịch vụ ngoài (tùy chọn)"
        SMTP["SMTP Gmail — port 587"]
    end

    Browser -- "HTTPS/HTTP" --> WAR
    WAR -- "JDBC (jdbc/GarenaHelpdesk)" --> SqlServer
    WAR -- "JavaMail (nếu EMAIL_DEV_MODE=false)" --> SMTP
```

Khi demo trong buổi bảo vệ, cả 3 khối (Browser, GlassFish, SQL Server) hoàn toàn có thể chạy trên **cùng 1 laptop** (localhost) — sơ đồ tách riêng ở trên chỉ để thể hiện đúng ranh giới vật lý theo chuẩn Deployment Diagram, còn triển khai thật cho đồ án dùng 1 máy là đủ.
