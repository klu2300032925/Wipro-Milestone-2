document.addEventListener('DOMContentLoaded', async () => {
  await initNavbar('home');
  initSearchDates();
  await Promise.all([loadStats(), loadHomeOffers(), loadCategoriesAndFleet()]);

  document.getElementById('heroSearchForm').addEventListener('submit', (e) => {
    e.preventDefault();
    const params = new URLSearchParams();
    const q = document.getElementById('hsQuery').value.trim();
    const cat = document.getElementById('hsCategory').value;
    const pickup = document.getElementById('hsPickup').value;
    const ret = document.getElementById('hsReturn').value;
    if (q) params.set('q', q);
    if (cat) params.set('categoryId', cat);
    if (pickup && ret) {
      params.set('pickupDatetime', pickup);
      params.set('returnDatetime', ret);
    }
    window.location.href = `/vehicles.html?${params.toString()}`;
  });
});

function initSearchDates() {
  const now = new Date();
  now.setMinutes(0, 0, 0);
  const pickup = new Date(now.getTime() + 2 * 3600 * 1000);
  const ret = new Date(pickup.getTime() + 24 * 3600 * 1000);
  document.getElementById('hsPickup').value = toInputDateTime(pickup);
  document.getElementById('hsReturn').value = toInputDateTime(ret);
}

async function loadStats() {
  try {
    const s = await apiFetch('/stats/public');
    document.getElementById('statTotalVehicles').textContent = s.totalVehicles ?? 0;
    document.getElementById('statAvailableVehicles').textContent = s.availableVehicles ?? 0;
    document.getElementById('statTotalCustomers').textContent = s.totalCustomers ?? 0;
    document.getElementById('statCompletedBookings').textContent = s.completedBookings ?? 0;
  } catch {
    // Keep placeholders
  }
}

async function loadHomeOffers() {
  const grid = document.getElementById('homeOffersGrid');
  if (!grid) return;
  try {
    const offers = await apiFetch('/offers');
    const featured = offers.slice(0, 3);
    if (!featured.length) {
      grid.innerHTML = '<div class="empty-state"><p>Check back soon for new combo deals!</p></div>';
      return;
    }
    grid.innerHTML = featured.map((o) => {
      const perks = (o.perks || '').split('|').map((p) => p.trim()).filter(Boolean).slice(0, 3);
      return `
        <article class="offer-card offer-theme-${escapeHtml(o.theme || 'blue')}">
          <div class="offer-top">
            <span class="offer-badge">${escapeHtml(o.badge)}</span>
            <span style="font-size:0.76rem;opacity:0.9;">Till ${formatDate(o.validUntil)}</span>
          </div>
          <div class="offer-discount">${escapeHtml(o.discountLabel)}</div>
          <h3 class="offer-title">${escapeHtml(o.title)}</h3>
          <p class="offer-desc">${escapeHtml(o.description)}</p>
          ${perks.length ? `<ul class="offer-perks">${perks.map((p) => `<li>${escapeHtml(p)}</li>`).join('')}</ul>` : ''}
          <div class="offer-footer">
            ${o.couponCode ? `<button type="button" class="offer-code-box" onclick="copyHomeCoupon('${escapeHtml(o.couponCode)}')">${escapeHtml(o.couponCode)} &#128203;</button>` : '<span></span>'}
            <a href="/vehicles.html${o.couponCode ? `?couponCode=${encodeURIComponent(o.couponCode)}` : ''}" class="offer-cta-btn">Grab Deal &rarr;</a>
          </div>
        </article>`;
    }).join('');
  } catch {
    grid.innerHTML = '<div class="empty-state"><p>Offers will appear after server restart.</p></div>';
  }
}

async function copyHomeCoupon(code) {
  const ok = await copyTextReliable(code);
  if (ok) {
    showToast(`Copied "${code}"! Paste or tap it at checkout to see the price drop.`, 'success');
  } else {
    showToast(`Coupon code: ${code}`, 'info');
  }
}

async function loadCategoriesAndFleet() {
  const select = document.getElementById('hsCategory');
  const grid = document.getElementById('categoryGrid');
  const featuredEl = document.getElementById('featuredVehicles');
  try {
    const [cats, vehicles] = await Promise.all([apiFetch('/categories'), apiFetch('/vehicles')]);

    // Compute starting price per category from live MySQL fleet
    const minPriceByCat = {};
    vehicles.forEach((v) => {
      const p = Number(v.dailyPrice || 0);
      if (minPriceByCat[v.categoryId] === undefined || p < minPriceByCat[v.categoryId]) {
        minPriceByCat[v.categoryId] = p;
      }
    });

    cats.forEach((c) => {
      const opt = document.createElement('option');
      opt.value = c.id;
      opt.textContent = c.name;
      select.appendChild(opt);
    });
    if (!cats.length) {
      grid.innerHTML = '<div class="empty-state"><p>No categories found yet.</p></div>';
    } else {
      grid.innerHTML = cats.map((c) => `
        <div class="category-card" onclick="window.location.href='/vehicles.html?categoryId=${encodeURIComponent(c.id)}'">
          <h4>${escapeHtml(c.name)}</h4>
          <p>${escapeHtml(c.description || 'Explore vehicles in this category')}</p>
          ${minPriceByCat[c.id] !== undefined ? `<span class="category-start-price">From ${formatCurrency(minPriceByCat[c.id])}/day</span>` : ''}
        </div>
      `).join('');
    }

    // Show a diverse mix across all 9 categories on the home page!
    const seenCats = new Set();
    const featured = [];
    for (const v of vehicles) {
      if (!seenCats.has(v.categoryId)) {
        seenCats.add(v.categoryId);
        featured.push(v);
      }
      if (featured.length >= 9) break;
    }
    if (!featured.length) {
      featuredEl.innerHTML = '<div class="empty-state"><h3>No vehicles in fleet yet</h3><p>Administrators can add vehicles from the Admin Console.</p></div>';
    } else {
      featuredEl.innerHTML = featured.map(renderVehicleCard).join('');
    }
  } catch (err) {
    grid.innerHTML = '<div class="empty-state"><p>Could not load categories.</p></div>';
    featuredEl.innerHTML = `<div class="empty-state"><p>${escapeHtml(err.message)}</p></div>`;
  }
}

function renderVehicleCard(v) {
  return `
    <article class="vehicle-card">
      <div class="vehicle-img-wrap">
        <img src="${escapeHtml(vehicleImage(v.imageUrl))}" alt="${escapeHtml(v.name)}">
        <span class="vehicle-category-float">${escapeHtml(v.categoryName)}</span>
        <span class="vehicle-status-float">${statusBadge(v.status)}</span>
      </div>
      <div class="vehicle-card-body">
        ${v.subType ? `<span class="subtype-badge">${escapeHtml(v.subType)}</span>` : ''}
        <h3 class="vehicle-title">${escapeHtml(v.name)}</h3>
        <div class="vehicle-sub">${escapeHtml(v.brandName)} &middot; ${escapeHtml(v.model)} &middot; ${escapeHtml(v.manufacturingYear)}</div>
        <div class="spec-chips">
          <span class="spec-chip">${escapeHtml(v.fuelType)}</span>
          <span class="spec-chip">${escapeHtml(v.transmission)}</span>
          <span class="spec-chip">${escapeHtml(v.seatingCapacity)} Seats</span>
        </div>
        <div class="vehicle-card-footer">
          <div class="price-block">
            <span class="price-main">${formatCurrency(v.dailyPrice)}<small style="font-weight:500;font-size:0.75rem;color:var(--text-light);">/day</small></span>
            <span class="price-sub">${formatCurrency(v.hourlyPrice)}/hour</span>
          </div>
          <a href="/vehicle-details.html?id=${encodeURIComponent(v.id)}" class="btn btn-primary btn-sm">View Details</a>
        </div>
      </div>
    </article>
  `;
}
