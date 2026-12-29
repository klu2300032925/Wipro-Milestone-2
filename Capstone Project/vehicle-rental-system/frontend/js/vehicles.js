document.addEventListener('DOMContentLoaded', async () => {
  await initNavbar('vehicles');
  await loadFilterOptions();
  applyUrlParamsToForm();
  await fetchAndRenderVehicles();

  document.getElementById('filterForm').addEventListener('submit', (e) => {
    e.preventDefault();
    fetchAndRenderVehicles();
  });

  document.getElementById('resetFiltersBtn').addEventListener('click', () => {
    document.getElementById('filterForm').reset();
    history.replaceState({}, '', '/vehicles.html');
    fetchAndRenderVehicles();
  });
});

async function loadFilterOptions() {
  const [cats, brands] = await Promise.all([apiFetch('/categories'), apiFetch('/brands')]);
  const catSel = document.getElementById('fCategory');
  const brandSel = document.getElementById('fBrand');
  const pillsBar = document.getElementById('categoryPillsBar');

  cats.forEach((c) => {
    const o = document.createElement('option');
    o.value = c.id;
    o.textContent = c.name;
    catSel.appendChild(o);
  });
  brands.forEach((b) => {
    const o = document.createElement('option');
    o.value = b.id;
    o.textContent = b.name;
    brandSel.appendChild(o);
  });

  if (pillsBar) {
    const activeCat = getQueryParam('categoryId') || '';
    pillsBar.innerHTML = `<button type="button" class="cat-pill-btn ${!activeCat ? 'active' : ''}" data-cat="">All Categories</button>`
      + cats.map((c) => `<button type="button" class="cat-pill-btn ${String(c.id) === String(activeCat) ? 'active' : ''}" data-cat="${c.id}">${escapeHtml(c.name)}</button>`).join('');

    pillsBar.querySelectorAll('.cat-pill-btn').forEach((btn) => {
      btn.addEventListener('click', () => {
        pillsBar.querySelectorAll('.cat-pill-btn').forEach((b) => b.classList.remove('active'));
        btn.classList.add('active');
        document.getElementById('fCategory').value = btn.dataset.cat;
        fetchAndRenderVehicles();
      });
    });
  }
}

function applyUrlParamsToForm() {
  const map = {
    q: 'fQuery',
    categoryId: 'fCategory',
    brandId: 'fBrand',
    fuelType: 'fFuel',
    transmission: 'fTransmission',
    minSeats: 'fSeats',
    maxDailyPrice: 'fMaxPrice',
    status: 'fStatus',
    pickupDatetime: 'fPickup',
    returnDatetime: 'fReturn',
    sortBy: 'fSort'
  };
  Object.entries(map).forEach(([param, id]) => {
    const val = getQueryParam(param);
    if (val) document.getElementById(id).value = val;
  });
}

async function fetchAndRenderVehicles() {
  const grid = document.getElementById('vehiclesGrid');
  const countEl = document.getElementById('resultCount');
  const params = new URLSearchParams();

  const fields = {
    q: document.getElementById('fQuery').value.trim(),
    categoryId: document.getElementById('fCategory').value,
    brandId: document.getElementById('fBrand').value,
    fuelType: document.getElementById('fFuel').value,
    transmission: document.getElementById('fTransmission').value,
    minSeats: document.getElementById('fSeats').value,
    maxDailyPrice: document.getElementById('fMaxPrice').value,
    status: document.getElementById('fStatus').value,
    sortBy: document.getElementById('fSort').value
  };
  Object.entries(fields).forEach(([k, v]) => { if (v) params.set(k, v); });

  const pickup = document.getElementById('fPickup').value;
  const ret = document.getElementById('fReturn').value;
  if ((pickup && !ret) || (!pickup && ret)) {
    countEl.textContent = 'Select both dates';
    grid.innerHTML = `<div class="card" style="grid-column:1/-1;"><div class="empty-state"><h3>Select Both Dates</h3><p>Please fill both <strong>Available From</strong> and <strong>Available Until</strong> to filter by date availability, or clear both to view all vehicles.</p></div></div>`;
    return;
  }
  if (pickup && ret) {
    if (new Date(ret) <= new Date(pickup)) {
      countEl.textContent = 'Invalid date range';
      grid.innerHTML = `<div class="card" style="grid-column:1/-1;"><div class="empty-state"><h3>Invalid Date Range</h3><p><strong>Available Until</strong> must be later than <strong>Available From</strong>.</p></div></div>`;
      return;
    }
    params.set('pickupDatetime', pickup);
    params.set('returnDatetime', ret);
  }

  try {
    const list = await apiFetch(`/vehicles?${params.toString()}`);
    if (pickup && ret) {
      countEl.textContent = `${list.length} available vehicle${list.length === 1 ? '' : 's'} for selected dates`;
    } else {
      countEl.textContent = `${list.length} vehicle${list.length === 1 ? '' : 's'} found`;
    }
    if (!list.length) {
      const hint = pickup && ret
        ? 'Vehicles that are already booked for those dates or under maintenance are hidden. Try different dates, clear the date filter, or select another brand/category.'
        : 'Try adjusting your filters or selecting different dates.';
      grid.innerHTML = `<div class="card" style="grid-column:1/-1;"><div class="empty-state"><h3>No matching vehicles</h3><p>${hint}</p></div></div>`;
      return;
    }
    const extraParams = new URLSearchParams();
    if (pickup && ret) {
      extraParams.set('pickupDatetime', pickup);
      extraParams.set('returnDatetime', ret);
    }
    const urlCoupon = getQueryParam('couponCode');
    if (urlCoupon) extraParams.set('couponCode', urlCoupon);
    const extraDateQuery = extraParams.toString() ? `&${extraParams.toString()}` : '';
    grid.innerHTML = list.map((v) => `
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
            ${v.mileage ? `<span class="spec-chip">${escapeHtml(v.mileage)}</span>` : ''}
          </div>
          <div class="vehicle-card-footer">
            <div class="price-block">
              <span class="price-main">${formatCurrency(v.dailyPrice)}<small style="font-weight:500;font-size:0.75rem;color:var(--text-light);">/day</small></span>
              <span class="price-sub">${formatCurrency(v.hourlyPrice)}/hour</span>
            </div>
            <div style="display:flex;gap:6px;">
              <a href="/vehicle-details.html?id=${encodeURIComponent(v.id)}${extraDateQuery}" class="btn btn-outline btn-sm">Details</a>
              ${v.status !== 'MAINTENANCE' ? `<a href="/booking.html?vehicleId=${encodeURIComponent(v.id)}${extraDateQuery}" class="btn btn-primary btn-sm">Book</a>` : ''}
            </div>
          </div>
        </div>
      </article>
    `).join('');
  } catch (err) {
    countEl.textContent = 'Error loading vehicles';
    showToast(err.message, 'error');
  }
}
