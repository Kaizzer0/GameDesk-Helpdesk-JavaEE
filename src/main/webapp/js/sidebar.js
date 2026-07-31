/*
 * Dung chung cho tat ca cac trang cua User, Staff, Admin (nhung vao qua common/sidebar.jsp).
 * Tu goi /api/auth/me de biet vai tro dang dang nhap, roi dung ve dung bo menu tuong ung.
 * Khong dung template literal (`` + ${}) vi day la file JS thuan, khong phai JSP, nhung van
 * giu quy uoc noi chuoi bang '+' cho dong bo voi phan con lai cua du an.
 */
/*
 * GameDesk.statusBadge() / GameDesk.priorityBadge()
 * Ham dung chung de ve nhan trang thai / do uu tien, dam bao mau sac va nhan
 * tieng Viet giong nhau o TAT CA cac trang (User, Staff, Admin). Truoc day moi
 * trang tu hardcode class rieng nen mau bi lech nhau (vi du: trang User luon
 * hien badge xam bat ke trang thai that su la gi). Sua tai day 1 lan, dung lai
 * o moi noi de tranh lap lai loi tuong tu trong tuong lai.
 */
/*
 * GameDesk.wsUrl(path)
 * Ham dung chung de dung URL WebSocket (ws:// hoac wss:// tuy trang dang http/https) tu 1
 * duong dan tuong doi, dung lai o ca sidebar.js (kenh thong bao) lan cac trang chi tiet ticket
 * (kenh chat). Tranh lap code doi http(s) -> ws(s) o nhieu noi.
 */
(function () {
  window.GameDesk = window.GameDesk || {};

  window.GameDesk.wsUrl = function (path) {
    var proto = window.location.protocol === 'https:' ? 'wss://' : 'ws://';
    var ctx = window.CTX || '';
    return proto + window.location.host + ctx + path;
  };

  /*
   * GameDesk.connectNotificationSocket()
   * Mo 1 ket noi WebSocket toi /ws/notify (BF5 - Thong bao realtime) va TU DONG RECONNECT neu
   * bi rot (mat mang tam thoi, GlassFish/timeout...). Vi sidebar duoc include o TAT CA trang
   * sau khi dang nhap (common/sidebar.jsp), goi ham nay 1 lan tai day la du cho toan bo app,
   * khong can moi trang tu mo ket noi rieng.
   *
   * Khi co thong bao moi, ham nay:
   *   1. Cap nhat ngay badge "Thong bao (n)" tren sidebar bang unreadCount server gui kem theo
   *      (khong can goi lai API nhu truoc).
   *   2. Phat 1 CustomEvent 'gamedesk:notification' ra window, de cac trang khac (vi du trang
   *      chi tiet ticket) tu lang nghe va tu quyet dinh co can reload du lieu hay khong (vi du
   *      chi reload neu notification.ticketId trung voi ticket dang xem).
   */
  window.GameDesk.connectNotificationSocket = function () {
    var reconnectDelayMs = 3000;
    var socket = null;

    function updateBadge(unreadCount) {
      var link = document.getElementById('sbNotifLink');
      if (!link) return;
      link.textContent = unreadCount > 0 ? ('Thong bao (' + unreadCount + ')') : 'Thong bao';
    }

    function connect() {
      try {
        socket = new WebSocket(window.GameDesk.wsUrl('/ws/notify'));
      } catch (e) {
        setTimeout(connect, reconnectDelayMs);
        return;
      }

      socket.onmessage = function (evt) {
        var payload;
        try { payload = JSON.parse(evt.data); } catch (e) { return; }
        if (payload.type === 'notification') {
          if (typeof payload.unreadCount === 'number') updateBadge(payload.unreadCount);
          window.dispatchEvent(new CustomEvent('gamedesk:notification', { detail: payload.data }));
        }
      };

      // Dong bat thuong (mat mang, server restart...) -> thu ket noi lai sau vai giay.
      // Khong reconnect neu dong do logout/chuyen trang (beforeunload huy socket truoc).
      socket.onclose = function () { setTimeout(connect, reconnectDelayMs); };
      socket.onerror = function () { try { socket.close(); } catch (e) {} };
    }

    window.addEventListener('beforeunload', function () {
      if (socket) { socket.onclose = null; socket.close(); }
    });

    connect();
  };
})();

window.GameDesk = window.GameDesk || {};
(function () {
  var STATUS_MAP = {
    PENDING_ASSIGNMENT: { cls: 'badge-status-pending-assignment', label: 'Cho phan cong' },
    NEW:      { cls: 'badge-status-new',      label: 'Moi' },
    OPEN:     { cls: 'badge-status-open',     label: 'Dang mo' },
    PENDING:  { cls: 'badge-status-pending',  label: 'Cho xu ly' },
    RESOLVED: { cls: 'badge-status-resolved', label: 'Da giai quyet' },
    CLOSED:   { cls: 'badge-status-closed',   label: 'Da dong' },
    MERGED:   { cls: 'badge-status-merged',   label: 'Da gop' }
  };
  var PRIORITY_MAP = {
    LOW:    { cls: 'badge-priority-low',    label: 'Thap' },
    MEDIUM: { cls: 'badge-priority-medium', label: 'Trung binh' },
    HIGH:   { cls: 'badge-priority-high',   label: 'Cao' }
  };

  window.GameDesk.statusBadge = function (status) {
    var m = STATUS_MAP[status] || { cls: 'badge-status-closed', label: status || '-' };
    return '<span class="badge ' + m.cls + '">' + m.label + '</span>';
  };
  window.GameDesk.priorityBadge = function (priority) {
    var m = PRIORITY_MAP[priority] || { cls: 'badge-priority-low', label: priority || '-' };
    return '<span class="badge ' + m.cls + '">' + m.label + '</span>';
  };
})();

(function () {
  var ctx = window.CTX || '';

  var NAV = {
    USER: [
      { items: [
          { label: 'Ticket cua toi', href: '/user-dashboard' },
          { label: 'Tao ticket', href: '/user-create-ticket' },
          { label: 'Vi cua toi', href: '/user-wallet' }
      ]},
      { title: 'Ho tro', items: [
          { label: 'Thu vien FAQ', href: '/user-knowledge-base' },
          { label: 'Thong bao', href: '/notifications', notif: true }
      ]}
    ],
    STAFF: [
      { title: 'Cong viec', items: [
          { label: 'Hang doi ticket', href: '/staff-queue' },
          { label: 'Gop ticket', href: '/staff-merge' },
          { label: 'Lich su nguoi choi', href: '/staff-history' }
      ]},
      { title: 'Ho tro', items: [
          { label: 'Thu vien FAQ', href: '/user-knowledge-base' },
          { label: 'Thong bao', href: '/notifications', notif: true }
      ]}
    ],
    ADMIN: [
      { title: 'Quan ly', items: [
          { label: 'Dashboard', href: '/admin-dashboard' },
          { label: 'Phan cong ticket', href: '/admin-ticket-assignment' },
          { label: 'Xuat bao cao', href: '/admin-export' },
          { label: 'Blacklist', href: '/admin-blacklist' },
          { label: 'Tai khoan', href: '/admin-accounts' },
          { label: 'Cau hinh SLA', href: '/admin-settings' },
          { label: 'Nhat ky', href: '/admin-audit' }
      ]},
      { title: 'Ho tro', items: [
          { label: 'Thong bao', href: '/notifications', notif: true }
      ]}
    ]
  };

  var ROLE_LABEL = { ADMIN: 'Quan tri vien', STAFF: 'Nhan vien ho tro', USER: 'Nguoi choi' };

  function renderNav(role) {
    var navEl = document.getElementById('sbNav');
    var groups = NAV[role];
    if (!navEl || !groups) return;
    var currentPath = window.location.pathname.substring(ctx.length) || '/';
    var html = '';
    groups.forEach(function (group) {
      if (group.title) {
        html += '<div class="sidebar-section">' + group.title + '</div>';
      }
      group.items.forEach(function (item) {
        var cls = 'sidebar-link' + (currentPath === item.href ? ' active' : '');
        var idAttr = item.notif ? ' id="sbNotifLink"' : '';
        html += '<a' + idAttr + ' class="' + cls + '" href="' + ctx + item.href + '">' + item.label + '</a>';
      });
    });
    navEl.innerHTML = html;
  }

  function loadUnreadCount() {
    fetch(ctx + '/api/notifications?page=1').then(function (r) { return r.json(); }).then(function (res) {
      var link = document.getElementById('sbNotifLink');
      if (!link || !res.success) return;
      var count = res.data.unreadCount || 0;
      link.textContent = count > 0 ? ('Thong bao (' + count + ')') : 'Thong bao';
    }).catch(function () {});
  }

  function loadUser() {
    fetch(ctx + '/api/auth/me').then(function (r) {
      if (!r.ok) { window.location.href = ctx + '/login'; return null; }
      return r.json();
    }).then(function (res) {
      if (!res || !res.success) return;
      var u = res.data;
      document.getElementById('sbName').textContent = u.fullName || u.email;
      document.getElementById('sbRole').textContent = ROLE_LABEL[u.role] || u.role;
      renderNav(u.role);
      loadUnreadCount();
      window.GameDesk.connectNotificationSocket();
    });
  }

  function logout() {
    fetch(ctx + '/api/auth/logout', { method: 'POST' }).then(function () {
      window.location.href = ctx + '/login';
    });
  }

  var logoutBtn = document.getElementById('sbLogout');
  if (logoutBtn) logoutBtn.addEventListener('click', logout);

  loadUser();
  // Fallback: neu WebSocket /ws/notify vi ly do gi khong ket noi duoc (proxy chan, trinh duyet
  // cu...), badge van duoc cap nhat toi da sau 30s thay vi khong bao gio cap nhat. Kenh chinh
  // (realtime) la connectNotificationSocket() duoc goi trong loadUser() o tren.
  setInterval(loadUnreadCount, 30000);
})();
