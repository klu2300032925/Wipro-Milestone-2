let currentVehicle = null;

document.addEventListener('DOMContentLoaded', async () => {
  await initNavbar('vehicles');
  const id = getQueryParam('id');
  const container = document.getElementById('detailsContainer');
  if (!id) {
    container.innerHTML = '<div class="alert alert-danger">No vehicle selected.</div>';
    return;
  }

  try {
    const [v, blocked] = await Promise.all([
      apiFetch(`/vehicles/${encodeURIComponent(id)}`),
      apiFetch(`/vehicles/${encodeURIComponent(id)}/blocked-slots`)
    ]);
    currentVehicle = v;
    document.title = `${v.name} — Gamyra`;

    const now = new Date();
    now.setMinutes(0, 0, 0);
    const defaultPickup = getQueryParam('pickupDatetime') || toInputDateTime(new Date(now.getTime() + 2 * 3600 * 1000));
    const defaultReturn = getQueryParam('returnDatetime') || toInputDateTime(new Date(now.getTime() + 26 * 3600 * 1000));

    container.innerHTML = `
      <div class="details-grid">
        <div>
          <div class="detail-image-box">
            <img src="${escapeHtml(vehicleImage(v.imageUrl))}" alt="${escapeHtml(v.name)}">
          </div>
          <div class="card" style="margin-top:20px;">
            <div class="card-body">
              <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:12px;flex-wrap:wrap;">
                <div>
                  <span class="badge badge-neutral" style="margin-bottom:8px;">${escapeHtml(v.categoryName)}</span>
                  <h1 style="margin:0;font-size:1.85rem;">${escapeHtml(v.name)}</h1>
                  <p style="margin:4px 0 0;color:var(--text-muted);">${escapeHtml(v.brandName)} &middot; ${escapeHtml(v.model)} &middot; Reg: ${escapeHtml(v.registrationNumber)}</p>
                </div>
                <div>${statusBadge(v.status)}</div>
              </div>

              <p style="margin:18px 0 0;color:var(--text-muted);">${escapeHtml(v.description || 'Well-maintained vehicle ready for reliable city or highway travel.')}</p>

              <div class="spec-grid">
                <div class="spec-item"><div class="spec-label">Fuel Type</div><div class="spec-value">${escapeHtml(v.fuelType)}</div></div>
                <div class="spec-item"><div class="spec-label">Transmission</div><div class="spec-value">${escapeHtml(v.transmission)}</div></div>
                <div class="spec-item"><div class="spec-label">Seating</div><div class="spec-value">${escapeHtml(v.seatingCapacity)} Passengers</div></div>
                <div class="spec-item"><div class="spec-label">Year</div><div class="spec-value">${escapeHtml(v.manufacturingYear)}</div></div>
                <div class="spec-item"><div class="spec-label">Color</div><div class="spec-value">${escapeHtml(v.color || 'Standard')}</div></div>
                <div class="spec-item"><div class="spec-label">Mileage</div><div class="spec-value">${escapeHtml(v.mileage || 'N/A')}</div></div>
              </div>

              ${blocked.length ? `
                <div style="margin-top:24px;">
                  <h3 style="margin:0 0 10px;font-size:1rem;">Upcoming Reserved Periods</h3>
                  <div style="display:flex;flex-direction:column;gap:6px;">
                    ${blocked.map((b) => `<div class="alert alert-warning" style="margin:0;padding:8px 12px;font-size:0.84rem;">${formatDateTime(b.pickupDatetime)} &rarr; ${formatDateTime(b.returnDatetime)} (${escapeHtml(b.status)})</div>`).join('')}
                  </div>
                </div>
              ` : ''}
            </div>
          </div>
        </div>

        <aside class="card" style="position:sticky;top:90px;">
          <div class="card-body">
            <div style="display:flex;justify-content:space-between;align-items:baseline;margin-bottom:16px;">
              <div>
                <span style="font-size:1.75rem;font-weight:800;color:var(--primary);">${formatCurrency(v.dailyPrice)}</span>
                <span style="color:var(--text-light);font-size:0.88rem;">/day</span>
              </div>
              <div style="color:var(--text-muted);font-weight:600;font-size:0.9rem;">${formatCurrency(v.hourlyPrice)}/hour</div>
            </div>

            <div class="form-group">
              <label for="calcMode">Rental Mode</label>
              <select id="calcMode" class="form-control">
                <option value="DAILY">Daily Rental</option>
                <option value="HOURLY">Hourly Rental</option>
              </select>
            </div>
            <div class="form-group">
              <label for="calcPickup">Pickup Date & Time</label>
              <input type="datetime-local" id="calcPickup" class="form-control" value="${escapeHtml(defaultPickup)}">
            </div>
            <div class="form-group">
              <label for="calcReturn">Return Date & Time</label>
              <input type="datetime-local" id="calcReturn" class="form-control" value="${escapeHtml(defaultReturn)}">
            </div>
            <div class="form-group">
              <label for="calcCoupon">Coupon Code (Optional)</label>
              <div style="display:flex;gap:6px;">
                <input type="text" id="calcCoupon" class="form-control" value="${escapeHtml(getQueryParam('couponCode') || '')}" placeholder="Paste or type e.g. WELCOME15" style="text-transform:uppercase;">
                <button type="button" class="btn btn-primary btn-sm" id="applyDetailCouponBtn">Apply</button>
                <button type="button" class="btn btn-outline btn-sm" id="clearDetailCouponBtn" style="display:none;">Remove</button>
              </div>
              <div class="coupon-chips" id="detailCouponChips"></div>
            </div>

            <button type="button" class="btn btn-outline btn-block" id="checkPriceBtn" style="margin-bottom:12px;">Check Availability & Estimate</button>
            <div id="availabilityBox"></div>
            <div id="priceBreakdownBox"></div>

            <button type="button" class="btn btn-primary btn-block btn-lg" id="proceedBookBtn" style="margin-top:14px;" ${v.status === 'MAINTENANCE' ? 'disabled' : ''}>
              ${v.status === 'MAINTENANCE' ? 'Under Maintenance' : 'Book This Vehicle'}
            </button>
          </div>
        </aside>
      </div>
    `;

    document.getElementById('checkPriceBtn').addEventListener('click', estimatePrice);
    document.getElementById('applyDetailCouponBtn').addEventListener('click', estimatePrice);
    document.getElementById('clearDetailCouponBtn').addEventListener('click', () => {
      document.getElementById('calcCoupon').value = '';
      estimatePrice();
    });
    document.getElementById('calcCoupon').addEventListener('keydown', (e) => {
      if (e.key === 'Enter') { e.preventDefault(); estimatePrice(); }
    });
    document.getElementById('calcCoupon').addEventListener('paste', () => {
      setTimeout(() => {
        const inp = document.getElementById('calcCoupon');
        inp.value = inp.value.replace(/\s+/g, '').toUpperCase();
        estimatePrice();
      }, 20);
    });
    document.getElementById('calcMode').addEventListener('change', estimatePrice);
    document.getElementById('calcPickup').addEventListener('change', estimatePrice);
    document.getElementById('calcReturn').addEventListener('change', estimatePrice);
    document.getElementById('proceedBookBtn').addEventListener('click', () => {
      const p = document.getElementById('calcPickup').value;
      const r = document.getElementById('calcReturn').value;
      const m = document.getElementById('calcMode').value;
      const c = document.getElementById('calcCoupon').value.trim();
      const params = new URLSearchParams({ vehicleId: v.id, pickupDatetime: p, returnDatetime: r, rentalMode: m });
      if (c) params.set('couponCode', c);
      window.location.href = `/booking.html?${params.toString()}`;
    });

    await estimatePrice();
    loadDetailCouponChips();
    loadDetailPolicyBox();
    loadDetailReviews();
  } catch (err) {
    container.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
  }
});

async function loadDetailReviews() {
  const host = document.querySelector('.details-grid > div');
  if (!host || !currentVehicle) return;
  let card = document.getElementById('vehicleReviewsCard');
  if (!card) {
    card = document.createElement('div');
    card.id = 'vehicleReviewsCard';
    card.className = 'card';
    card.style.marginTop = '18px';
    host.appendChild(card);
  }
  try {
    const [data, session] = await Promise.all([
      apiFetch(`/vehicles/${currentVehicle.id}/reviews`),
      getCurrentSession()
    ]);
    const user = session.authenticated ? session.user : null;
    const stars = (n) => '★'.repeat(Math.round(n)) + '☆'.repeat(Math.max(0, 5 - Math.round(n)));

    let writeBoxHtml = '';
    let eligibleBookings = [];
    if (!user) {
      writeBoxHtml = `
        <div class="review-form-box" style="display:flex;justify-content:space-between;align-items:center;gap:12px;flex-wrap:wrap;">
          <span style="font-size:0.88rem;color:var(--text-muted);">Have you rented this vehicle? Log in to rate &amp; share your feedback.</span>
          <a href="/login.html?redirect=${encodeURIComponent(window.location.pathname + window.location.search)}" class="btn btn-primary btn-sm">Login to Write Review</a>
        </div>`;
    } else if (user.role === 'CUSTOMER') {
      const [myBookings, myReviews] = await Promise.all([
        apiFetch('/customer/bookings').catch(() => []),
        apiFetch('/customer/feedback').catch(() => [])
      ]);
      const reviewedIds = new Set((myReviews || []).map((r) => Number(r.bookingId)));
      eligibleBookings = (myBookings || []).filter(
        (b) => Number(b.vehicleId) === Number(currentVehicle.id)
          && b.status !== 'CANCELLED'
          && !reviewedIds.has(Number(b.id))
      );
      const alreadyReviewedThis = (myBookings || []).some(
        (b) => Number(b.vehicleId) === Number(currentVehicle.id) && reviewedIds.has(Number(b.id))
      );

      if (eligibleBookings.length) {
        writeBoxHtml = `
          <form id="detailReviewForm" class="review-form-box">
            <h4 style="margin:0 0 8px;font-size:0.96rem;">Write Your Review &amp; Feedback</h4>
            ${eligibleBookings.length > 1 ? `
              <div class="form-group" style="margin-bottom:8px;">
                <label for="drBookingId">Select Booking</label>
                <select id="drBookingId" class="form-control">
                  ${eligibleBookings.map((b) => `<option value="${b.id}">${escapeHtml(b.bookingCode)} (${escapeHtml(b.status)})</option>`).join('')}
                </select>
              </div>
            ` : `<input type="hidden" id="drBookingId" value="${eligibleBookings[0].id}">`}
            <div>
              <label style="font-size:0.83rem;font-weight:600;color:var(--text-muted);display:block;">Your Rating</label>
              <div class="star-picker" id="detailStarPicker">
                ${[1, 2, 3, 4, 5].map((n) => `<button type="button" class="star-btn active" data-val="${n}" aria-label="${n} star">★</button>`).join('')}
                <span id="detailRatingLabel" style="margin-left:6px;font-size:0.85rem;font-weight:700;color:var(--text);">5 / 5 — Excellent</span>
              </div>
              <input type="hidden" id="drRating" value="5">
            </div>
            <div class="form-group" style="margin:6px 0 10px;">
              <textarea id="drComment" class="form-control" placeholder="Share how the vehicle condition, comfort, and service were..." style="min-height:70px;"></textarea>
            </div>
            <button type="submit" class="btn btn-primary btn-sm" id="drSubmitBtn">Submit Feedback</button>
          </form>`;
      } else if (alreadyReviewedThis) {
        writeBoxHtml = `
          <div class="review-form-box" style="color:var(--success);font-size:0.88rem;font-weight:600;">
            &#10003; Thank you! You have already reviewed this vehicle. <a href="/customer-dashboard.html" style="color:var(--primary);text-decoration:underline;margin-left:6px;">View My Feedback</a>
          </div>`;
      } else {
        writeBoxHtml = `
          <div class="review-form-box" style="display:flex;justify-content:space-between;align-items:center;gap:12px;flex-wrap:wrap;">
            <span style="font-size:0.86rem;color:var(--text-muted);">Book this vehicle to leave a verified review, or rate your existing trips in My Dashboard.</span>
            <a href="/customer-dashboard.html" class="btn btn-outline btn-sm">Rate My Trips</a>
          </div>`;
      }
    }

    card.innerHTML = `
      <div class="card-body">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;flex-wrap:wrap;gap:8px;">
          <h3 style="margin:0;font-size:1.08rem;">Customer Ratings &amp; Reviews</h3>
          <span style="font-weight:800;font-size:0.95rem;"><span class="star-gold">${stars(data.averageRating || 0)}</span> ${data.averageRating || '0.0'} (${data.totalReviews || 0} review${data.totalReviews === 1 ? '' : 's'})</span>
        </div>
        ${writeBoxHtml}
        <div style="margin-top:14px;">
          ${(data.reviews || []).length ? data.reviews.map((r) => `
            <div style="border-top:1px solid var(--border);padding:10px 0;">
              <div style="display:flex;justify-content:space-between;align-items:center;">
                <strong>${escapeHtml(r.customerName)}</strong>
                <span class="star-gold">${stars(r.rating)} (${r.rating}/5)</span>
              </div>
              ${r.comment ? `<p style="margin:4px 0;font-size:0.88rem;color:var(--text-muted);">${escapeHtml(r.comment)}</p>` : ''}
              <small style="color:var(--text-light);">${formatDateTime(r.createdAt)}</small>
            </div>
          `).join('') : '<p style="margin:0;color:var(--text-light);font-size:0.88rem;">No reviews yet. Be the first to rate this vehicle!</p>'}
        </div>
      </div>`;

    const starLabels = { 1: 'Poor', 2: 'Fair', 3: 'Good', 4: 'Very Good', 5: 'Excellent' };
    const picker = document.getElementById('detailStarPicker');
    if (picker) {
      const ratingInput = document.getElementById('drRating');
      const ratingLabel = document.getElementById('detailRatingLabel');
      const btns = picker.querySelectorAll('.star-btn');
      btns.forEach((btn) => {
        btn.addEventListener('click', () => {
          const val = Number(btn.dataset.val);
          ratingInput.value = String(val);
          btns.forEach((b) => b.classList.toggle('active', Number(b.dataset.val) <= val));
          ratingLabel.textContent = `${val} / 5 — ${starLabels[val]}`;
        });
      });
    }

    const reviewForm = document.getElementById('detailReviewForm');
    if (reviewForm) {
      reviewForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const submitBtn = document.getElementById('drSubmitBtn');
        submitBtn.disabled = true;
        submitBtn.textContent = 'Submitting...';
        try {
          await apiFetch('/customer/feedback', {
            method: 'POST',
            body: JSON.stringify({
              bookingId: Number(document.getElementById('drBookingId').value),
              rating: Number(document.getElementById('drRating').value),
              comment: document.getElementById('drComment').value.trim() || null
            })
          });
          showToast('Thank you! Your review has been posted.', 'success');
          await loadDetailReviews();
          if (typeof refreshNotifications === 'function') refreshNotifications();
        } catch (err) {
          showToast(err.message, 'error');
          submitBtn.disabled = false;
          submitBtn.textContent = 'Submit Feedback';
        }
      });
    }
  } catch (err) {
    card.innerHTML = `<div class="card-body"><p style="margin:0;color:var(--text-light);">Could not load reviews: ${escapeHtml(err.message)}</p></div>`;
  }
}

async function loadDetailPolicyBox() {
  const host = document.querySelector('.details-grid > div');
  if (!host || !currentVehicle) return;
  try {
    const p = await apiFetch(`/policies/category/${currentVehicle.categoryId}`);
    const card = document.createElement('div');
    card.className = 'card';
    card.style.marginTop = '18px';
    card.innerHTML = `
      <div class="card-body">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;flex-wrap:wrap;gap:8px;">
          <h3 style="margin:0;font-size:1.08rem;">${escapeHtml(p.categoryName)} Rental Policies</h3>
          <a href="/policies.html" style="color:var(--primary);font-size:0.84rem;font-weight:700;">View Full Policies &rarr;</a>
        </div>
        <div class="spec-grid" style="margin-top:8px;">
          <div class="spec-item"><div class="spec-label">Security Deposit</div><div class="spec-value" style="color:var(--primary);">${formatCurrency(p.securityDeposit)}</div></div>
          <div class="spec-item"><div class="spec-label">Daily KM Limit</div><div class="spec-value">${p.dailyKmLimit} km/day</div></div>
          <div class="spec-item"><div class="spec-label">Extra KM Rate</div><div class="spec-value">${formatCurrency(p.extraKmRate)}/km</div></div>
          <div class="spec-item"><div class="spec-label">Min Driver Age</div><div class="spec-value">${p.minDriverAge}+ yrs</div></div>
          <div class="spec-item"><div class="spec-label">Free Cancel</div><div class="spec-value">${p.freeCancelHoursBefore} hrs prior</div></div>
          <div class="spec-item"><div class="spec-label">Late Fee</div><div class="spec-value">${formatCurrency(p.lateFeePerHour)}/hr</div></div>
        </div>
        <div style="margin-top:12px;font-size:0.85rem;color:var(--text-muted);display:flex;flex-direction:column;gap:5px;">
          <div><strong>&#9981; Fuel/EV:</strong> ${escapeHtml(p.fuelPolicyText)}</div>
          <div><strong>&#129690; Safety:</strong> ${escapeHtml(p.safetyRules)}</div>
          <div><strong>&#128295; Breakdowns:</strong> ${escapeHtml(p.breakdownPolicyText)}</div>
        </div>
      </div>`;
    host.appendChild(card);
  } catch { /* ignore */ }
}

async function loadDetailCouponChips() {
  const wrap = document.getElementById('detailCouponChips');
  if (!wrap) return;
  try {
    const coupons = await apiFetch('/coupons/active');
    wrap.innerHTML = coupons.slice(0, 5).map((c) => {
      const label = c.discountType === 'PERCENTAGE' ? `${c.discountValue}% OFF` : `₹${c.discountValue} OFF`;
      return `<button type="button" class="coupon-chip" title="${escapeHtml(c.description || '')}" onclick="document.getElementById('calcCoupon').value='${escapeHtml(c.code)}';estimatePrice();">${escapeHtml(c.code)} (${escapeHtml(label)})</button>`;
    }).join('');
  } catch { /* ignore */ }
}

async function estimatePrice() {
  if (!currentVehicle) return;
  const pickup = document.getElementById('calcPickup').value;
  const ret = document.getElementById('calcReturn').value;
  const mode = document.getElementById('calcMode').value;
  const couponInput = document.getElementById('calcCoupon');
  const coupon = couponInput.value.replace(/\s+/g, '').toUpperCase();
  couponInput.value = coupon;
  const clearBtn = document.getElementById('clearDetailCouponBtn');
  const availBox = document.getElementById('availabilityBox');
  const priceBox = document.getElementById('priceBreakdownBox');

  if (!pickup || !ret) return;
  const params = new URLSearchParams({ pickupDatetime: pickup, returnDatetime: ret, rentalMode: mode });
  if (coupon) params.set('couponCode', coupon);

  try {
    const calc = await apiFetch(`/vehicles/${currentVehicle.id}/calculate?${params.toString()}`);
    if (clearBtn) clearBtn.style.display = calc.couponCode ? 'inline-flex' : 'none';
    availBox.innerHTML = `<div class="alert ${calc.available ? 'alert-success' : 'alert-danger'}" style="font-size:0.86rem;">${escapeHtml(calc.availabilityMessage)}</div>`;
    priceBox.innerHTML = renderPriceBreakdownHtml(calc);
  } catch (err) {
    if (clearBtn) clearBtn.style.display = coupon ? 'inline-flex' : 'none';
    availBox.innerHTML = `<div class="alert alert-warning" style="font-size:0.86rem;">${escapeHtml(err.message)}</div>`;
    if (coupon) {
      // Still show the base price without the coupon so the user sees the actual rate
      try {
        const baseCalc = await apiFetch(`/vehicles/${currentVehicle.id}/calculate?${new URLSearchParams({ pickupDatetime: pickup, returnDatetime: ret, rentalMode: mode }).toString()}`);
        priceBox.innerHTML = renderPriceBreakdownHtml(baseCalc);
      } catch {
        priceBox.innerHTML = '';
      }
    } else {
      priceBox.innerHTML = '';
    }
  }
}
