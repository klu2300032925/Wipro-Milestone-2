let bookingVehicle = null;
let lastCalc = null;

document.addEventListener('DOMContentLoaded', async () => {
  const user = await initNavbar('vehicles');
  const container = document.getElementById('bookingContent');
  const vehicleId = getQueryParam('vehicleId');

  if (!user) {
    const redirectUrl = encodeURIComponent(window.location.pathname + window.location.search);
    container.innerHTML = `
      <div class="card" style="max-width:560px;margin:0 auto;">
        <div class="card-body empty-state">
          <h3>Customer Sign-In Required</h3>
          <p>Please log in or create a customer account to complete your booking.</p>
          <div style="display:flex;gap:10px;justify-content:center;margin-top:16px;">
            <a href="/login.html?redirect=${redirectUrl}" class="btn btn-primary">Login</a>
            <a href="/register.html" class="btn btn-outline">Register</a>
          </div>
        </div>
      </div>`;
    return;
  }

  if (user.role !== 'CUSTOMER') {
    container.innerHTML = '<div class="alert alert-warning">Booking checkout is available for customer accounts only. Please use a customer account to reserve vehicles.</div>';
    return;
  }

  if (!vehicleId) {
    container.innerHTML = '<div class="alert alert-danger">No vehicle selected. <a href="/vehicles.html" style="text-decoration:underline;">Browse vehicles</a></div>';
    return;
  }

  try {
    bookingVehicle = await apiFetch(`/vehicles/${encodeURIComponent(vehicleId)}`);
    const now = new Date();
    now.setMinutes(0, 0, 0);
    const defaultPickup = getQueryParam('pickupDatetime') || toInputDateTime(new Date(now.getTime() + 2 * 3600 * 1000));
    const defaultReturn = getQueryParam('returnDatetime') || toInputDateTime(new Date(now.getTime() + 26 * 3600 * 1000));
    const defaultMode = getQueryParam('rentalMode') || 'DAILY';
    const defaultCoupon = getQueryParam('couponCode') || '';

    container.innerHTML = `
      <div class="details-grid">
        <form id="bookingForm" class="card">
          <div class="card-body">
            <h2 style="margin:0 0 18px;font-size:1.3rem;">Reservation Details</h2>
            <div id="bookingAlert"></div>

            <div class="form-row">
              <div class="form-group">
                <label for="bMode">Rental Mode *</label>
                <select id="bMode" class="form-control">
                  <option value="DAILY" ${defaultMode === 'DAILY' ? 'selected' : ''}>Daily (${formatCurrency(bookingVehicle.dailyPrice)}/day)</option>
                  <option value="HOURLY" ${defaultMode === 'HOURLY' ? 'selected' : ''}>Hourly (${formatCurrency(bookingVehicle.hourlyPrice)}/hr)</option>
                </select>
              </div>
              <div class="form-group">
                <label for="bPayMethod">Optional Immediate Payment</label>
                <select id="bPayMethod" class="form-control">
                  <option value="">Pay Later (from Dashboard)</option>
                  <option value="CARD">Credit / Debit Card</option>
                  <option value="UPI">UPI</option>
                  <option value="NET_BANKING">Net Banking</option>
                  <option value="CASH">Cash at Pickup</option>
                </select>
              </div>
            </div>

            <div class="form-row">
              <div class="form-group">
                <label for="bPickup">Pickup Date & Time *</label>
                <input type="datetime-local" id="bPickup" class="form-control" required value="${escapeHtml(defaultPickup)}">
              </div>
              <div class="form-group">
                <label for="bReturn">Return Date & Time *</label>
                <input type="datetime-local" id="bReturn" class="form-control" required value="${escapeHtml(defaultReturn)}">
              </div>
            </div>

            <div class="form-row">
              <div class="form-group">
                <label for="bPickupLoc">Pickup Location *</label>
                <input type="text" id="bPickupLoc" class="form-control" required placeholder="e.g. City Center Hub / Airport Terminal 1">
              </div>
              <div class="form-group">
                <label for="bDropoffLoc">Drop-off Location *</label>
                <input type="text" id="bDropoffLoc" class="form-control" required placeholder="Same or different return hub">
              </div>
            </div>

            <div class="form-group">
              <label for="bCoupon">Coupon Code (Optional — Paste or Tap a Chip)</label>
              <div style="display:flex;gap:8px;flex-wrap:wrap;">
                <input type="text" id="bCoupon" class="form-control" style="flex:1;min-width:180px;text-transform:uppercase;" value="${escapeHtml(defaultCoupon)}" placeholder="Paste or type e.g. WELCOME15">
                <button type="button" class="btn btn-primary" id="applyCouponBtn">Apply</button>
                <button type="button" class="btn btn-outline" id="clearCouponBtn" style="display:none;">Remove</button>
              </div>
              <div class="coupon-chips" id="bookingCouponChips"></div>
              <div id="couponFeedback" class="form-hint"></div>
            </div>

            <div class="form-group">
              <label for="bNotes">Additional Notes / Requests</label>
              <textarea id="bNotes" class="form-control" placeholder="Child seat, helmet size, arrival flight info..."></textarea>
            </div>

            <div class="card" style="background:var(--surface-alt);margin-bottom:14px;padding:14px;border:1px solid var(--border-strong);">
              <label style="display:flex;align-items:center;gap:10px;margin:0;cursor:pointer;font-weight:700;color:var(--text);">
                <input type="checkbox" id="bUnlimitedMileage">
                <span>Add Unlimited Mileage Option <small id="unlimitedHint" style="color:var(--primary);font-weight:600;"></small></span>
              </label>
            </div>

            <div id="categoryPolicyBox" class="alert alert-info" style="font-size:0.84rem;margin-bottom:14px;">Loading rental policies for this category...</div>

            <div class="form-group" style="margin-bottom:18px;">
              <label style="display:flex;align-items:flex-start;gap:10px;cursor:pointer;font-weight:600;color:var(--text);">
                <input type="checkbox" id="bTermsAccepted" required style="margin-top:3px;">
                <span>I confirm I hold a valid driving licence, meet the minimum age requirement, and agree to Gamyra's <a href="/policies.html" target="_blank" style="color:var(--primary);text-decoration:underline;">Fuel, Damage, Deposit, Cancellation &amp; Safety Policies</a>.</span>
              </label>
            </div>

            <button type="submit" class="btn btn-primary btn-lg btn-block" id="submitBookingBtn">Confirm Booking</button>
          </div>
        </form>

        <aside class="card" style="position:sticky;top:90px;">
          <div class="vehicle-img-wrap" style="height:175px;">
            <img src="${escapeHtml(vehicleImage(bookingVehicle.imageUrl))}" alt="${escapeHtml(bookingVehicle.name)}">
          </div>
          <div class="card-body">
            <h3 style="margin:0 0 4px;">${escapeHtml(bookingVehicle.name)}</h3>
            <div style="color:var(--text-light);font-size:0.86rem;margin-bottom:12px;">
              ${escapeHtml(bookingVehicle.brandName)} &middot; ${escapeHtml(bookingVehicle.categoryName)} &middot; ${escapeHtml(bookingVehicle.registrationNumber)}
            </div>
            <div id="bAvailBox"></div>
            <div id="bPriceBox"></div>
          </div>
        </aside>
      </div>`;

    ['bMode', 'bPickup', 'bReturn', 'bUnlimitedMileage'].forEach((id) => {
      const el = document.getElementById(id);
      if (el) el.addEventListener('change', recalcBooking);
    });
    document.getElementById('applyCouponBtn').addEventListener('click', recalcBooking);
    document.getElementById('clearCouponBtn').addEventListener('click', () => {
      document.getElementById('bCoupon').value = '';
      recalcBooking();
    });
    document.getElementById('bCoupon').addEventListener('keydown', (e) => {
      if (e.key === 'Enter') { e.preventDefault(); recalcBooking(); }
    });
    document.getElementById('bCoupon').addEventListener('paste', () => {
      setTimeout(() => {
        const inp = document.getElementById('bCoupon');
        inp.value = inp.value.replace(/\s+/g, '').toUpperCase();
        recalcBooking();
      }, 20);
    });
    document.getElementById('bookingForm').addEventListener('submit', submitBooking);

    await recalcBooking();
    loadBookingCouponChips();
    loadBookingCategoryPolicy();
  } catch (err) {
    container.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
  }
});

async function loadBookingCategoryPolicy() {
  const box = document.getElementById('categoryPolicyBox');
  if (!box || !bookingVehicle) return;
  try {
    const p = await apiFetch(`/policies/category/${bookingVehicle.categoryId}`);
    const unlimHint = document.getElementById('unlimitedHint');
    if (unlimHint) {
      if (p.unlimitedMileageAvailable) {
        unlimHint.textContent = `(+${formatCurrency(p.unlimitedMileageDailyFee)}/day — zero extra KM fee!)`;
      } else {
        unlimHint.textContent = '(Not available for this heavy category)';
        const cb = document.getElementById('bUnlimitedMileage');
        if (cb) { cb.checked = false; cb.disabled = true; }
      }
    }
    box.innerHTML = `
      <strong>${escapeHtml(p.categoryName)} Policies &amp; Deposit:</strong><br>
      &bull; <strong>Refundable Security Deposit:</strong> ${formatCurrency(p.securityDeposit)} (shown separately &amp; refunded after inspection)<br>
      &bull; <strong>Mileage Limit:</strong> ${p.dailyKmLimit} km/day (Extra: ${formatCurrency(p.extraKmRate)}/km)<br>
      &bull; <strong>Min Age &amp; Licence:</strong> ${p.minDriverAge}+ yrs &middot; ${escapeHtml(p.safetyRules)}<br>
      &bull; <strong>Free Cancellation:</strong> Up to ${p.freeCancelHoursBefore} hrs before pickup (${p.cancelPenaltyPercent}% fee after)
    `;
  } catch {
    box.innerHTML = 'Standard Gamyra rental policies apply. <a href="/policies.html" target="_blank">View Policies</a>';
  }
}

async function loadBookingCouponChips() {
  const wrap = document.getElementById('bookingCouponChips');
  if (!wrap) return;
  try {
    const coupons = await apiFetch('/coupons/active');
    wrap.innerHTML = coupons.slice(0, 6).map((c) => {
      const label = c.discountType === 'PERCENTAGE' ? `${c.discountValue}%` : `₹${c.discountValue}`;
      return `<button type="button" class="coupon-chip" title="${escapeHtml(c.description || '')}" onclick="document.getElementById('bCoupon').value='${escapeHtml(c.code)}';recalcBooking();">${escapeHtml(c.code)} (${escapeHtml(label)} OFF)</button>`;
    }).join('');
  } catch { /* ignore */ }
}

async function recalcBooking() {
  const pickup = document.getElementById('bPickup').value;
  const ret = document.getElementById('bReturn').value;
  const mode = document.getElementById('bMode').value;
  const couponInput = document.getElementById('bCoupon');
  const coupon = couponInput.value.replace(/\s+/g, '').toUpperCase();
  couponInput.value = coupon;
  const applyBtn = document.getElementById('applyCouponBtn');
  const clearBtn = document.getElementById('clearCouponBtn');
  const availBox = document.getElementById('bAvailBox');
  const priceBox = document.getElementById('bPriceBox');
  const couponFb = document.getElementById('couponFeedback');
  const submitBtn = document.getElementById('submitBookingBtn');

  if (applyBtn) applyBtn.disabled = false;
  if (!pickup || !ret) return;
  const unlimCb = document.getElementById('bUnlimitedMileage');
  const unlimitedMileage = unlimCb ? unlimCb.checked : false;
  const params = new URLSearchParams({ pickupDatetime: pickup, returnDatetime: ret, rentalMode: mode, unlimitedMileage: String(unlimitedMileage) });
  if (coupon) params.set('couponCode', coupon);

  try {
    const calc = await apiFetch(`/vehicles/${bookingVehicle.id}/calculate?${params.toString()}`);
    lastCalc = calc;
    if (clearBtn) clearBtn.style.display = calc.couponCode ? 'inline-flex' : 'none';
    availBox.innerHTML = `<div class="alert ${calc.available ? 'alert-success' : 'alert-danger'}" style="font-size:0.84rem;">${escapeHtml(calc.availabilityMessage)}</div>`;
    const depHtml = Number(calc.securityDeposit || 0) > 0
      ? `<div class="price-breakdown" style="margin-top:10px;border:1px solid #bfdbfe;background:#eff6ff;">
           <div class="price-line"><span>&#128274; Refundable Security Deposit</span><strong>${formatCurrency(calc.securityDeposit)}</strong></div>
           <div style="font-size:0.76rem;color:#1e40af;">Displayed separately from rental charges &amp; refunded after return inspection.</div>
         </div>` : '';
    const addonLine = Number(calc.unlimitedMileageFee || 0) > 0
      ? `<div style="margin-top:6px;font-size:0.8rem;color:var(--primary);font-weight:700;">&#10003; Includes Unlimited Mileage Add-On: ${formatCurrency(calc.unlimitedMileageFee)}</div>` : '';
    priceBox.innerHTML = renderPriceBreakdownHtml(calc) + addonLine + depHtml;
    if (calc.couponCode) {
      couponFb.textContent = `✓ Coupon ${calc.couponCode} applied! Actual ${formatCurrency(calc.originalTotalAmount)} → Pay only ${formatCurrency(calc.totalAmount)} (Saved ${formatCurrency(calc.totalSavings)}).`;
      couponFb.style.color = 'var(--success)';
      couponFb.style.fontWeight = '700';
      if (applyBtn) applyBtn.textContent = 'Applied ✓';
    } else {
      couponFb.textContent = '';
      couponFb.style.fontWeight = '';
      if (applyBtn) applyBtn.textContent = 'Apply';
    }
    submitBtn.disabled = !calc.available;
  } catch (err) {
    couponFb.textContent = err.message;
    couponFb.style.color = 'var(--danger)';
    couponFb.style.fontWeight = '600';
    if (applyBtn) { applyBtn.textContent = 'Apply'; applyBtn.disabled = false; }
    if (clearBtn) clearBtn.style.display = coupon ? 'inline-flex' : 'none';

    if (coupon) {
      // Fall back to base calculation without coupon so user still sees actual price & can book if desired
      try {
        const baseCalc = await apiFetch(`/vehicles/${bookingVehicle.id}/calculate?${new URLSearchParams({ pickupDatetime: pickup, returnDatetime: ret, rentalMode: mode }).toString()}`);
        lastCalc = baseCalc;
        availBox.innerHTML = `<div class="alert ${baseCalc.available ? 'alert-success' : 'alert-danger'}" style="font-size:0.84rem;">${escapeHtml(baseCalc.availabilityMessage)}</div>`;
        priceBox.innerHTML = renderPriceBreakdownHtml(baseCalc);
        submitBtn.disabled = !baseCalc.available;
      } catch {
        lastCalc = null;
        availBox.innerHTML = `<div class="alert alert-danger" style="font-size:0.84rem;">${escapeHtml(err.message)}</div>`;
        priceBox.innerHTML = '';
        submitBtn.disabled = true;
      }
    } else {
      lastCalc = null;
      availBox.innerHTML = `<div class="alert alert-danger" style="font-size:0.84rem;">${escapeHtml(err.message)}</div>`;
      priceBox.innerHTML = '';
      submitBtn.disabled = true;
    }
  }
}

async function submitBooking(e) {
  e.preventDefault();
  const alertBox = document.getElementById('bookingAlert');
  const btn = document.getElementById('submitBookingBtn');
  alertBox.innerHTML = '';
  btn.disabled = true;
  btn.textContent = 'Creating booking...';

  try {
    const typedCoupon = document.getElementById('bCoupon').value.replace(/\s+/g, '').toUpperCase();
    const validCouponToSend = (lastCalc && lastCalc.couponCode) ? lastCalc.couponCode : null;
    if (typedCoupon && !validCouponToSend) {
      throw new Error(`Coupon "${typedCoupon}" could not be applied. Please click Remove or fix the code first.`);
    }
    if (!document.getElementById('bTermsAccepted').checked) {
      throw new Error('Please accept the Rental Terms & Policies checkbox before confirming.');
    }
    const payload = {
      vehicleId: bookingVehicle.id,
      pickupDatetime: document.getElementById('bPickup').value,
      returnDatetime: document.getElementById('bReturn').value,
      pickupLocation: document.getElementById('bPickupLoc').value.trim(),
      dropoffLocation: document.getElementById('bDropoffLoc').value.trim(),
      rentalMode: document.getElementById('bMode').value,
      couponCode: validCouponToSend,
      unlimitedMileage: !!document.getElementById('bUnlimitedMileage')?.checked,
      termsAccepted: true,
      notes: document.getElementById('bNotes').value.trim() || null
    };
    const booking = await apiFetch('/customer/bookings', {
      method: 'POST',
      body: JSON.stringify(payload)
    });

    const payMethod = document.getElementById('bPayMethod').value;
    if (payMethod && payMethod !== 'CASH') {
      await apiFetch('/customer/payments/pay', {
        method: 'POST',
        body: JSON.stringify({
          bookingId: booking.id,
          paymentMethod: payMethod,
          notes: 'Paid during online checkout'
        })
      });
    }

    showToast(`Booking ${booking.bookingCode} created successfully!`, 'success');
    setTimeout(() => { window.location.href = '/customer-dashboard.html'; }, 700);
  } catch (err) {
    alertBox.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
    btn.disabled = false;
    btn.textContent = 'Confirm Booking';
  }
}
