/* =====================================================================
   Shared API Client, Auth Helpers, Formatters, Toast & Modal Utilities
   ===================================================================== */

const API_BASE = '/api';

async function apiFetch(path, options = {}) {
  const isFormData = options.body instanceof FormData;
  const headers = Object.assign({}, options.headers || {});
  if (!isFormData && options.body && !headers['Content-Type']) {
    headers['Content-Type'] = 'application/json';
  }
  const resp = await fetch(`${API_BASE}${path}`, {
    credentials: 'include',
    ...options,
    headers
  });

  if (resp.headers.get('content-type')?.includes('text/csv')) {
    if (!resp.ok) throw new Error('Export failed.');
    return resp.blob();
  }

  let data = null;
  const text = await resp.text();
  if (text) {
    try { data = JSON.parse(text); } catch { data = { message: text }; }
  }

  if (!resp.ok) {
    const err = new Error(data?.message || `Request failed (${resp.status})`);
    err.status = resp.status;
    err.data = data;
    throw err;
  }
  return data;
}

function escapeHtml(value) {
  if (value === null || value === undefined) return '';
  return String(value)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;');
}

function formatCurrency(val) {
  const num = Number(val || 0);
  return '₹' + num.toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function formatDateTime(val) {
  if (!val) return '—';
  const d = new Date(val);
  if (Number.isNaN(d.getTime())) return String(val);
  return d.toLocaleString('en-US', {
    year: 'numeric', month: 'short', day: 'numeric',
    hour: '2-digit', minute: '2-digit'
  });
}

function formatDate(val) {
  if (!val) return '—';
  const parts = String(val).split('T')[0].split('-');
  if (parts.length !== 3) return String(val);
  const d = new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
  return d.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' });
}

function toInputDateTime(dateObj) {
  const pad = (n) => String(n).padStart(2, '0');
  return `${dateObj.getFullYear()}-${pad(dateObj.getMonth() + 1)}-${pad(dateObj.getDate())}T${pad(dateObj.getHours())}:${pad(dateObj.getMinutes())}`;
}

function statusBadge(status) {
  if (!status) return '';
  const cls = String(status).toLowerCase();
  return `<span class="badge badge-${escapeHtml(cls)}">${escapeHtml(String(status).replace(/_/g, ' '))}</span>`;
}

function showToast(message, type = 'info') {
  let container = document.getElementById('toastContainer');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toastContainer';
    container.className = 'toast-container';
    document.body.appendChild(container);
  }
  const el = document.createElement('div');
  el.className = `toast ${type}`;
  el.textContent = message;
  container.appendChild(el);
  setTimeout(() => el.remove(), 3800);
}

function openModal(id) {
  const m = document.getElementById(id);
  if (m) m.classList.add('open');
}

function closeModal(id) {
  const m = document.getElementById(id);
  if (m) m.classList.remove('open');
}

async function getCurrentSession() {
  try {
    return await apiFetch('/auth/me');
  } catch {
    return { authenticated: false };
  }
}

async function logoutUser() {
  try {
    await apiFetch('/auth/logout', { method: 'POST' });
    showToast('Logged out successfully.', 'success');
    setTimeout(() => { window.location.href = '/index.html'; }, 350);
  } catch (err) {
    showToast(err.message, 'error');
  }
}

function getQueryParam(name) {
  return new URLSearchParams(window.location.search).get(name);
}

function vehicleImage(url) {
  return url && url.trim() ? url : '/images/sedan.svg';
}

function renderReceiptHtml(r) {
  return `
    <div id="printableReceipt" class="receipt-box">
      <div class="receipt-header">
        <div>
          <h2 style="margin:0;color:#0f172a;">Gamyra</h2>
          <p style="margin:2px 0 0;color:#64748b;font-size:0.86rem;">Official Payment Receipt</p>
        </div>
        <div style="text-align:right;">
          <strong style="font-size:1rem;">${escapeHtml(r.receiptNumber)}</strong><br>
          <span style="color:#64748b;font-size:0.84rem;">${formatDateTime(r.paidAt)}</span><br>
          ${statusBadge(r.paymentStatus)}
        </div>
      </div>
      <div class="receipt-grid">
        <div>
          <strong style="font-size:0.78rem;text-transform:uppercase;color:#64748b;">Billed To</strong>
          <div style="margin-top:4px;font-weight:700;">${escapeHtml(r.customerName)}</div>
          <div>${escapeHtml(r.customerEmail)}</div>
          <div>${escapeHtml(r.customerPhone || '')}</div>
        </div>
        <div>
          <strong style="font-size:0.78rem;text-transform:uppercase;color:#64748b;">Booking Details</strong>
          <div style="margin-top:4px;"><strong>Booking:</strong> ${escapeHtml(r.bookingCode)}</div>
          <div><strong>Vehicle:</strong> ${escapeHtml(r.vehicleName)} (${escapeHtml(r.vehicleRegNo)})</div>
          <div><strong>Pickup:</strong> ${formatDateTime(r.pickupDatetime)}</div>
          <div><strong>Return:</strong> ${formatDateTime(r.returnDatetime)}</div>
        </div>
      </div>
      <div class="price-breakdown">
        <div class="price-line"><span>Base Rental (${escapeHtml(r.unitsBilled)} ${escapeHtml(r.billingUnit)} @ ${formatCurrency(r.unitRate)})</span><span>${formatCurrency(r.baseAmount)}</span></div>
        ${Number(r.discountAmount || 0) > 0 ? `<div class="price-line discount"><span>Coupon Discount</span><span>-${formatCurrency(r.discountAmount)}</span></div>` : ''}
        ${Number(r.lateFee || 0) > 0 ? `<div class="price-line"><span>Late Return Fee</span><span>${formatCurrency(r.lateFee)}</span></div>` : ''}
        ${Number(r.damageFee || 0) > 0 ? `<div class="price-line"><span>Damage Fee</span><span>${formatCurrency(r.damageFee)}</span></div>` : ''}
        <div class="price-line"><span>Tax</span><span>${formatCurrency(r.taxAmount)}</span></div>
        <div class="price-line total"><span>Booking Total</span><span>${formatCurrency(r.totalAmount)}</span></div>
        <div class="price-line" style="font-weight:700;color:#059669;"><span>Amount Paid (${escapeHtml(r.paymentMethod)})</span><span>${formatCurrency(r.amountPaid)}</span></div>
      </div>
      <p style="margin-top:14px;font-size:0.82rem;color:#64748b;">Transaction Reference: ${escapeHtml(r.transactionReference || '—')}</p>
    </div>`;
}

function renderPriceBreakdownHtml(calc) {
  const hasDiscount = Number(calc.discountAmount || 0) > 0;
  const origTotal = Number(calc.originalTotalAmount || (Number(calc.baseAmount || 0) + Number(calc.taxAmount || 0)));
  const finalTotal = Number(calc.totalAmount || 0);
  const totalSavings = Number(calc.totalSavings || Math.max(0, origTotal - finalTotal));
  const dropPct = origTotal > 0 ? Math.round((totalSavings / origTotal) * 100) : 0;

  return `
    ${hasDiscount ? `
      <div class="savings-banner">
        <div class="savings-banner-top">
          <span>&#127881; Offer Applied: ${escapeHtml(calc.couponCode)}</span>
          <span class="savings-pill">SAVE ${formatCurrency(totalSavings)} (${dropPct}% OFF)</span>
        </div>
        <div class="savings-drop-row">
          <span style="font-size:0.82rem;color:#065f46;">Actual Price:</span>
          <span class="price-strike">${formatCurrency(origTotal)}</span>
          <span style="font-size:0.9rem;">&rarr;</span>
          <span class="price-after-drop">${formatCurrency(finalTotal)}</span>
        </div>
      </div>
    ` : ''}
    <div class="price-breakdown">
      <div class="price-line"><span>Base Rental (${escapeHtml(calc.unitsBilled)} ${escapeHtml(calc.billingUnit)} &times; ${formatCurrency(calc.unitRate)})</span><span>${formatCurrency(calc.baseAmount)}</span></div>
      ${hasDiscount ? `<div class="price-line discount"><span>Coupon Discount (${escapeHtml(calc.couponCode)})</span><span>-${formatCurrency(calc.discountAmount)}</span></div>` : ''}
      ${hasDiscount ? `<div class="price-line" style="font-size:0.83rem;color:var(--text-light);"><span>Original Total (before offer)</span><span class="price-strike" style="font-size:0.85rem;">${formatCurrency(origTotal)}</span></div>` : ''}
      <div class="price-line"><span>GST / Tax (${Math.round(Number(calc.taxRate || 0) * 100)}%)</span><span>${formatCurrency(calc.taxAmount)}</span></div>
      <div class="price-line total">
        <span>${hasDiscount ? 'Final Amount to Pay' : 'Total Payable'}</span>
        <span>${formatCurrency(finalTotal)}</span>
      </div>
      ${hasDiscount ? `<div style="margin-top:6px;text-align:right;font-size:0.82rem;font-weight:700;color:var(--success);">Total price dropped by ${formatCurrency(totalSavings)} (including tax savings)!</div>` : ''}
    </div>`;
}

async function copyTextReliable(text) {
  try {
    if (navigator.clipboard && window.isSecureContext) {
      await navigator.clipboard.writeText(text);
      return true;
    }
  } catch { /* fallback below */ }
  const ta = document.createElement('textarea');
  ta.value = text;
  ta.style.position = 'fixed';
  ta.style.opacity = '0';
  document.body.appendChild(ta);
  ta.focus();
  ta.select();
  const ok = document.execCommand('copy');
  ta.remove();
  return ok;
}

function renderInvoiceHtml(inv) {
  const insps = inv.inspections || [];
  return `
    <div id="printableReceipt" class="receipt-box">
      <div class="receipt-header">
        <div>
          <h2 style="margin:0;color:#0f172a;">Gamyra Tax Invoice</h2>
          <p style="margin:2px 0 0;color:#64748b;font-size:0.84rem;">Transparent Billing &amp; Policy Summary &middot; support@gamyra.in</p>
        </div>
        <div style="text-align:right;">
          <strong style="font-size:1rem;">${escapeHtml(inv.invoiceNumber)}</strong><br>
          <span style="color:#64748b;font-size:0.82rem;">Generated: ${formatDateTime(inv.generatedAt)}</span><br>
          ${statusBadge(inv.bookingStatus)}
        </div>
      </div>
      <div class="receipt-grid">
        <div>
          <strong style="font-size:0.75rem;text-transform:uppercase;color:#64748b;">Customer</strong>
          <div style="font-weight:700;margin-top:3px;">${escapeHtml(inv.customerName)}</div>
          <div>${escapeHtml(inv.customerEmail)}</div>
          <div>${escapeHtml(inv.customerPhone || '')}</div>
          ${inv.drivingLicense ? `<div><strong>DL:</strong> ${escapeHtml(inv.drivingLicense)}</div>` : ''}
        </div>
        <div>
          <strong style="font-size:0.75rem;text-transform:uppercase;color:#64748b;">Vehicle &amp; Trip</strong>
          <div style="font-weight:700;margin-top:3px;">${escapeHtml(inv.vehicleName)} (${escapeHtml(inv.vehicleRegNo)})</div>
          <div>${escapeHtml(inv.vehicleCategory)} &middot; ${escapeHtml(inv.fuelType)}</div>
          <div><strong>Pickup:</strong> ${formatDateTime(inv.pickupDatetime)}</div>
          <div><strong>Return:</strong> ${formatDateTime(inv.actualReturnDatetime || inv.returnDatetime)}</div>
          <div><strong>Mileage Plan:</strong> ${inv.unlimitedMileage ? 'Unlimited KM' : `${inv.dailyKmLimit || 0} km/day (Extra: ${formatCurrency(inv.extraKmRate)}/km)`}</div>
        </div>
      </div>

      <div class="price-breakdown">
        <div class="price-line"><span>Base Rental (${escapeHtml(inv.unitsBilled)} ${escapeHtml(inv.billingUnit)} &times; ${formatCurrency(inv.unitRate)})</span><span>${formatCurrency(inv.baseAmount)}</span></div>
        ${Number(inv.unlimitedMileageFee || 0) > 0 ? `<div class="price-line"><span>Unlimited Mileage Add-On</span><span>${formatCurrency(inv.unlimitedMileageFee)}</span></div>` : ''}
        ${Number(inv.discountAmount || 0) > 0 ? `<div class="price-line discount"><span>Coupon Discount (${escapeHtml(inv.couponCode || '')})</span><span>-${formatCurrency(inv.discountAmount)}</span></div>` : ''}
        ${Number(inv.lateFee || 0) > 0 ? `<div class="price-line"><span>Late Return Fee</span><span>${formatCurrency(inv.lateFee)}</span></div>` : ''}
        ${Number(inv.fuelCharge || 0) > 0 ? `<div class="price-line"><span>Fuel / EV Battery Shortage Charge</span><span>${formatCurrency(inv.fuelCharge)}</span></div>` : ''}
        ${Number(inv.excessKmCharge || 0) > 0 ? `<div class="price-line"><span>Excess Mileage Charge (${inv.extraKm} km)</span><span>${formatCurrency(inv.excessKmCharge)}</span></div>` : ''}
        ${Number(inv.damageFee || 0) > 0 ? `<div class="price-line"><span>Damage / Repair Charge (net of insurance)</span><span>${formatCurrency(inv.damageFee)}</span></div>` : ''}
        <div class="price-line"><span>GST / Tax (10%)</span><span>${formatCurrency(inv.taxAmount)}</span></div>
        <div class="price-line total"><span>Total Rental Charges</span><span>${formatCurrency(inv.totalAmount)}</span></div>
        <div class="price-line" style="color:var(--success);font-weight:700;"><span>Amount Paid</span><span>${formatCurrency(inv.paidAmount)}</span></div>
        ${Number(inv.balanceDue || 0) > 0 ? `<div class="price-line" style="color:var(--danger);font-weight:700;"><span>Balance Due</span><span>${formatCurrency(inv.balanceDue)}</span></div>` : ''}
      </div>

      <div class="price-breakdown" style="margin-top:12px;border:1px solid #bfdbfe;background:#eff6ff;">
        <div class="price-line"><span><strong>Refundable Security Deposit</strong> (held separately)</span><strong>${formatCurrency(inv.securityDeposit)}</strong></div>
        <div class="price-line"><span>Deposit Status</span><span>${statusBadge(inv.depositStatus || 'NOT_COLLECTED')} ${Number(inv.depositRefundedAmount || 0) > 0 ? `(Refunded: ${formatCurrency(inv.depositRefundedAmount)})` : ''}</span></div>
        ${inv.bookingStatus === 'CANCELLED' ? `
          <div class="price-line"><span>Cancellation Fee</span><span>${formatCurrency(inv.cancellationFee)}</span></div>
          <div class="price-line"><span>Cancellation Refund (${escapeHtml(inv.refundStatus)})</span><strong style="color:var(--success);">${formatCurrency(inv.refundAmount)}</strong></div>
        ` : ''}
      </div>

      ${insps.length ? `
        <div style="margin-top:14px;">
          <h4 style="margin:0 0 8px;">Pickup &amp; Return Inspection Log</h4>
          ${insps.map((i) => `
            <div style="padding:8px 10px;border:1px solid var(--border);border-radius:8px;margin-bottom:6px;font-size:0.83rem;">
              <strong>${escapeHtml(i.inspectionType)}</strong> (${formatDateTime(i.inspectedAt)}) —
              Condition: ${escapeHtml(i.conditionStatus)} |
              Fuel: ${escapeHtml(i.fuelLevel || '—')} |
              ${i.batteryPercent !== null && i.batteryPercent !== undefined ? `Battery: ${i.batteryPercent}% | ` : ''}
              Odometer: ${i.odometerReading ?? '—'} km
              ${i.existingScratches ? `<br><em>Existing Scratches:</em> ${escapeHtml(i.existingScratches)}` : ''}
              ${i.damageNotes ? `<br><em>Notes:</em> ${escapeHtml(i.damageNotes)}` : ''}
              ${(i.photoUrls || []).length ? `<div style="display:flex;gap:8px;margin-top:6px;flex-wrap:wrap;">${i.photoUrls.map((u) => `<a href="${escapeHtml(u)}" target="_blank"><img src="${escapeHtml(u)}" style="width:76px;height:52px;object-fit:cover;border-radius:6px;border:1px solid var(--border);"></a>`).join('')}</div>` : ''}
            </div>
          `).join('')}
        </div>
      ` : ''}

      <p style="margin:14px 0 0;font-size:0.78rem;color:#64748b;">
        Terms Accepted: ${inv.termsAccepted ? 'Yes ✓' : 'Recorded'} |
        ${inv.insuranceTerms ? escapeHtml(inv.insuranceTerms) : ''}
      </p>
    </div>`;
}

// Close modals on backdrop click
document.addEventListener('click', (e) => {
  if (e.target.classList && e.target.classList.contains('modal-backdrop')) {
    e.target.classList.remove('open');
  }
});
