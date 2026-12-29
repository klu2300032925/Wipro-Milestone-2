/* =====================================================================
   Dynamic Navbar Renderer (Session-Aware)
   ===================================================================== */

async function initNavbar(activePage) {
  const nav = document.getElementById('navbar');
  if (!nav) return;

  const session = await getCurrentSession();
  const user = session.authenticated ? session.user : null;

  let actionsHtml = '';
  if (user) {
    const dashUrl = user.role === 'ADMIN' ? '/admin-dashboard.html' : '/customer-dashboard.html';
    const dashLabel = user.role === 'ADMIN' ? 'Admin Panel' : 'My Dashboard';
    actionsHtml = `
      <div class="notif-wrap">
        <button type="button" class="notif-bell-btn" id="notifBellBtn" title="Notifications">
          &#128276; <span class="notif-badge" id="notifUnreadBadge" style="display:none;">0</span>
        </button>
        <div class="notif-dropdown" id="notifDropdown">
          <div class="notif-header">
            <span>Notifications</span>
            <button type="button" class="btn btn-ghost btn-sm" id="markAllNotifBtn" style="font-size:0.75rem;padding:2px 8px;">Mark all read</button>
          </div>
          <div id="notifListBody"><div style="padding:14px;text-align:center;color:var(--text-light);font-size:0.84rem;">Loading...</div></div>
        </div>
      </div>
      <span class="nav-user-pill">${escapeHtml(user.fullName)}</span>
      <a class="btn btn-primary btn-sm" href="${dashUrl}">${dashLabel}</a>
      <button class="btn btn-outline-light btn-sm" onclick="logoutUser()">Logout</button>
    `;
  } else {
    actionsHtml = `
      <a class="btn btn-outline-light btn-sm" href="/login.html">Login</a>
      <a class="btn btn-primary btn-sm" href="/register.html">Register</a>
    `;
  }

  nav.className = 'navbar';
  nav.innerHTML = `
    <div class="navbar-inner">
      <a href="/index.html" class="brand">
        <span class="brand-mark">G</span>
        <span>Gamyra</span>
      </a>
      <div class="nav-links" id="navLinks">
        <a href="/index.html" class="${activePage === 'home' ? 'active' : ''}">Home</a>
        <a href="/vehicles.html" class="${activePage === 'vehicles' ? 'active' : ''}">Browse Fleet</a>
        <a href="/offers.html" class="${activePage === 'offers' ? 'active' : ''}">Offers & Combos</a>
        <a href="/policies.html" class="${activePage === 'policies' ? 'active' : ''}">Policies & Rules</a>
        ${user && user.role === 'CUSTOMER' ? `<a href="/customer-dashboard.html" class="${activePage === 'customer' ? 'active' : ''}">My Bookings</a>` : ''}
        ${user && user.role === 'ADMIN' ? `<a href="/admin-dashboard.html" class="${activePage === 'admin' ? 'active' : ''}">Admin Dashboard</a>` : ''}
      </div>
      <div class="nav-actions">${actionsHtml}</div>
      <button class="mobile-menu-btn" aria-label="Menu" onclick="document.getElementById('navLinks').classList.toggle('mobile-open')">&#9776;</button>
    </div>
  `;

  if (user) {
    initNotificationBell();
  }
  return user;
}

async function initNotificationBell() {
  const btn = document.getElementById('notifBellBtn');
  const dd = document.getElementById('notifDropdown');
  const markAll = document.getElementById('markAllNotifBtn');
  if (!btn || !dd) return;

  btn.addEventListener('click', async (e) => {
    e.stopPropagation();
    dd.classList.toggle('open');
    if (dd.classList.contains('open')) await refreshNotifications();
  });
  document.addEventListener('click', (e) => {
    if (!e.target.closest('.notif-wrap')) dd.classList.remove('open');
  });
  if (markAll) {
    markAll.addEventListener('click', async () => {
      try {
        await apiFetch('/notifications/read-all', { method: 'POST' });
        await refreshNotifications();
      } catch { /* ignore */ }
    });
  }
  await refreshNotifications();
}

async function refreshNotifications() {
  const badge = document.getElementById('notifUnreadBadge');
  const body = document.getElementById('notifListBody');
  if (!badge || !body) return;
  try {
    const data = await apiFetch('/notifications');
    const unread = Number(data.unreadCount || 0);
    badge.textContent = unread > 99 ? '99+' : String(unread);
    badge.style.display = unread > 0 ? 'inline-block' : 'none';
    const items = data.notifications || [];
    if (!items.length) {
      body.innerHTML = '<div style="padding:18px;text-align:center;color:var(--text-light);font-size:0.84rem;">No notifications yet.</div>';
      return;
    }
    body.innerHTML = items.slice(0, 15).map((n) => `
      <div class="notif-item ${n.read ? '' : 'unread'}" onclick="markSingleNotifRead(${n.id})" style="cursor:pointer;">
        <strong>${escapeHtml(n.title)}</strong>
        <div>${escapeHtml(n.message)}</div>
        <small>${formatDateTime(n.createdAt)}</small>
      </div>
    `).join('');
  } catch { /* ignore */ }
}

async function markSingleNotifRead(id) {
  try {
    await apiFetch(`/notifications/${id}/read`, { method: 'PATCH' });
    await refreshNotifications();
  } catch { /* ignore */ }
}
