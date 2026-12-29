let allOffers = [];

document.addEventListener('DOMContentLoaded', async () => {
  await initNavbar('offers');
  document.querySelectorAll('.sub-tab[data-filter]').forEach((btn) => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.sub-tab[data-filter]').forEach((b) => b.classList.remove('active'));
      btn.classList.add('active');
      renderOffers(btn.dataset.filter);
    });
  });
  await Promise.all([loadOffers(), loadActiveCouponsTable()]);
});

async function loadOffers() {
  const grid = document.getElementById('offersGrid');
  try {
    allOffers = await apiFetch('/offers');
    renderOffers('ALL');
  } catch (err) {
    grid.innerHTML = `<div class="card" style="grid-column:1/-1;"><div class="empty-state"><h3>Offers unavailable</h3><p>${escapeHtml(err.message)}</p></div></div>`;
  }
}

function renderOffers(filterType) {
  const grid = document.getElementById('offersGrid');
  const filtered = filterType === 'ALL'
    ? allOffers
    : allOffers.filter((o) => String(o.offerType || '').toUpperCase() === filterType);

  if (!filtered.length) {
    grid.innerHTML = `<div class="card" style="grid-column:1/-1;"><div class="empty-state"><h3>No offers in this category</h3><p>Check "All Offers" to explore every active combo pack.</p></div></div>`;
    return;
  }

  grid.innerHTML = filtered.map(renderOfferCard).join('');
}

function renderOfferCard(o) {
  const perksList = (o.perks || '').split('|').map((p) => p.trim()).filter(Boolean);
  const code = o.couponCode || '';
  const theme = o.theme || 'blue';
  return `
    <article class="offer-card offer-theme-${escapeHtml(theme)}">
      <div class="offer-top">
        <span class="offer-badge">${escapeHtml(o.badge)}</span>
        <span style="font-size:0.78rem;opacity:0.9;">Valid till ${formatDate(o.validUntil)}</span>
      </div>
      <div class="offer-discount">${escapeHtml(o.discountLabel)}</div>
      <h3 class="offer-title">${escapeHtml(o.title)}</h3>
      <p class="offer-desc">${escapeHtml(o.description)}</p>
      ${perksList.length ? `<ul class="offer-perks">${perksList.map((pk) => `<li>${escapeHtml(pk)}</li>`).join('')}</ul>` : ''}
      <div class="offer-footer">
        ${code ? `<button type="button" class="offer-code-box" onclick="copyCouponCode('${escapeHtml(code)}')" title="Click to copy">${escapeHtml(code)} <span>&#128203;</span></button>` : '<span></span>'}
        <a class="offer-cta-btn" href="/vehicles.html${code ? `?couponCode=${encodeURIComponent(code)}` : ''}">Book with Offer &rarr;</a>
      </div>
    </article>
  `;
}

async function loadActiveCouponsTable() {
  const body = document.getElementById('couponsTableBody');
  try {
    const coupons = await apiFetch('/coupons/active');
    if (!coupons.length) {
      body.innerHTML = '<tr><td colspan="5" style="padding:20px;text-align:center;color:var(--text-light);">No active coupons right now.</td></tr>';
      return;
    }
    body.innerHTML = coupons.map((c) => `
      <tr style="border-top:1px solid var(--border);">
        <td style="padding:12px 16px;"><code><strong>${escapeHtml(c.code)}</strong></code></td>
        <td style="padding:12px 16px;">${escapeHtml(c.description || '—')}</td>
        <td style="padding:12px 16px;font-weight:700;color:var(--success);">${c.discountType === 'PERCENTAGE' ? `${c.discountValue}% OFF` : `${formatCurrency(c.discountValue)} OFF`}</td>
        <td style="padding:12px 16px;">${formatCurrency(c.minBookingAmount)}</td>
        <td style="padding:12px 16px;"><button class="btn btn-outline btn-sm" onclick="copyCouponCode('${escapeHtml(c.code)}')">Copy Code</button></td>
      </tr>
    `).join('');
  } catch {
    body.innerHTML = '<tr><td colspan="5" style="padding:20px;text-align:center;color:var(--text-light);">Could not load coupons.</td></tr>';
  }
}

async function copyCouponCode(code) {
  const ok = await copyTextReliable(code);
  if (ok) {
    showToast(`Copied "${code}"! Paste or tap it at checkout to see the price drop.`, 'success');
  } else {
    showToast(`Coupon code: ${code}`, 'info');
  }
}
