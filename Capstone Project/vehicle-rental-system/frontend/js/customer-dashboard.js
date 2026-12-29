let custBookingsCache = [];
let custFeedbackCache = [];

document.addEventListener('DOMContentLoaded', async () => {
  const user = await initNavbar('customer');
  if (!user) {
    window.location.href = '/login.html?redirect=/customer-dashboard.html';
    return;
  }
  if (user.role !== 'CUSTOMER') {
    window.location.href = '/admin-dashboard.html';
    return;
  }

  document.getElementById('custWelcomeName').textContent = user.fullName;

  document.querySelectorAll('.sidebar-btn[data-tab]').forEach((btn) => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.sidebar-btn[data-tab]').forEach((b) => b.classList.remove('active'));
      document.querySelectorAll('.tab-panel').forEach((p) => p.classList.remove('active'));
      btn.classList.add('active');
      document.getElementById(`tab-${btn.dataset.tab}`).classList.add('active');
    });
  });

  document.getElementById('profileForm').addEventListener('submit', saveProfile);
  document.getElementById('passwordForm').addEventListener('submit', changePassword);
  document.getElementById('payForm').addEventListener('submit', submitPayment);
  document.getElementById('incidentForm').addEventListener('submit', submitIncident);
  document.getElementById('extensionForm').addEventListener('submit', submitExtension);
  document.getElementById('feedbackForm').addEventListener('submit', submitFeedback);
  const starLabels = { 1: 'Poor', 2: 'Fair', 3: 'Good', 4: 'Very Good', 5: 'Excellent' };
  const modalPicker = document.getElementById('modalStarPicker');
  if (modalPicker) {
    modalPicker.querySelectorAll('.star-btn').forEach((btn) => {
      btn.addEventListener('click', () => {
        const val = Number(btn.dataset.val);
        document.getElementById('fbRating').value = String(val);
        modalPicker.querySelectorAll('.star-btn').forEach((b) => b.classList.toggle('active', Number(b.dataset.val) <= val));
        document.getElementById('modalRatingLabel').textContent = `${val} / 5 — ${starLabels[val]}`;
      });
    });
  }

  await loadAllCustomerData();
});

async function loadAllCustomerData() {
  await Promise.all([loadSummary(), loadBookings(), loadPayments(), loadProfile(), loadCustomerSupport(), loadCustomerNotificationsAndFeedback()]);
}

async function loadSummary() {
  try {
    const s = await apiFetch('/customer/summary');
    document.getElementById('csTotal').textContent = s.totalBookings ?? 0;
    document.getElementById('csPending').textContent = s.pendingBookings ?? 0;
    document.getElementById('csActive').textContent = s.activeBookings ?? 0;
    document.getElementById('csCompleted').textContent = s.completedBookings ?? 0;
    document.getElementById('csSpent').textContent = formatCurrency(s.totalSpent);
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function loadBookings() {
  try {
    const bookings = await apiFetch('/customer/bookings');
    custBookingsCache = bookings;
    const recentBody = document.getElementById('recentBookingsBody');
    const allBody = document.getElementById('allBookingsBody');

    if (!bookings.length) {
      const empty = '<tr><td colspan="7" class="empty-state">No bookings yet. <a href="/vehicles.html" style="color:var(--primary);font-weight:600;">Browse vehicles</a> to make your first reservation.</td></tr>';
      recentBody.innerHTML = '<tr><td colspan="7" class="empty-state">No bookings yet.</td></tr>';
      allBody.innerHTML = empty;
      return;
    }

    recentBody.innerHTML = bookings.slice(0, 5).map((b) => `
      <tr>
        <td><strong>${escapeHtml(b.bookingCode)}</strong></td>
        <td>${escapeHtml(b.vehicleName)}</td>
        <td>${formatDateTime(b.pickupDatetime)}</td>
        <td>${formatDateTime(b.returnDatetime)}</td>
        <td>${formatCurrency(b.totalAmount)}${Number(b.securityDeposit || 0) > 0 ? `<br><small style="color:var(--primary);">Dep: ${formatCurrency(b.securityDeposit)}</small>` : ''}</td>
        <td>${statusBadge(b.status)}</td>
        <td>
          <div class="td-actions">
            <button class="btn btn-outline btn-sm" onclick="viewInvoice(${b.id})">Invoice</button>
            ${Number(b.balanceDue) > 0 && b.status !== 'CANCELLED'
              ? `<button class="btn btn-success btn-sm" onclick="openPayModal(${b.id}, '${escapeHtml(b.bookingCode)}', ${b.balanceDue})">Pay Due</button>` : ''}
          </div>
        </td>
      </tr>
    `).join('');

    allBody.innerHTML = bookings.map((b) => `
      <tr>
        <td><strong>${escapeHtml(b.bookingCode)}</strong><br><small style="color:var(--text-light);">${escapeHtml(b.rentalMode)}${b.unlimitedMileage ? ' &middot; Unlimited KM' : ''}</small></td>
        <td>${escapeHtml(b.vehicleName)}<br><small style="color:var(--text-light);">${escapeHtml(b.vehicleRegNo)}</small></td>
        <td>${formatDateTime(b.pickupDatetime)}<br><small style="color:var(--text-light);">to ${formatDateTime(b.returnDatetime)}</small></td>
        <td>
          <strong>${formatCurrency(b.totalAmount)}</strong>
          ${Number(b.securityDeposit || 0) > 0 ? `<br><small style="color:var(--primary);">Deposit: ${formatCurrency(b.securityDeposit)} (${escapeHtml(b.depositStatus || 'NOT_COLLECTED')})</small>` : ''}
          ${Number(b.fuelCharge || 0) + Number(b.excessKmCharge || 0) + Number(b.lateFee || 0) + Number(b.damageFee || 0) > 0
            ? `<br><small style="color:var(--warning);">Extra charges incl.</small>` : ''}
        </td>
        <td>
          <span style="color:var(--success);font-weight:600;">${formatCurrency(b.paidAmount)}</span><br>
          <small style="color:${Number(b.balanceDue) > 0 ? 'var(--danger)' : 'var(--text-light)'};font-weight:600;">Due: ${formatCurrency(b.balanceDue)}</small>
        </td>
        <td>
          ${statusBadge(b.status)}
          ${b.status === 'CANCELLED' && Number(b.refundAmount || 0) > 0 ? `<br><small style="color:var(--success);">Refund: ${formatCurrency(b.refundAmount)} (${escapeHtml(b.refundStatus)})</small>` : ''}
          ${b.status === 'CANCELLED' && Number(b.cancellationFee || 0) > 0 ? `<br><small style="color:var(--danger);">Cancel Fee: ${formatCurrency(b.cancellationFee)}</small>` : ''}
          ${b.rejectionReason ? `<br><small style="color:var(--danger);">${escapeHtml(b.rejectionReason)}</small>` : ''}
        </td>
        <td>
          <div class="td-actions">
            <button class="btn btn-outline btn-sm" onclick="viewInvoice(${b.id})">Invoice</button>
            ${Number(b.balanceDue) > 0 && b.status !== 'CANCELLED'
              ? `<button class="btn btn-success btn-sm" onclick="openPayModal(${b.id}, '${escapeHtml(b.bookingCode)}', ${b.balanceDue})">Pay</button>` : ''}
            ${(b.status === 'CONFIRMED' || b.status === 'ACTIVE')
              ? `<button class="btn btn-primary btn-sm" onclick="openExtensionModal(${b.id})">Extend</button>` : ''}
            ${(b.status !== 'CANCELLED')
              ? `<button class="btn btn-outline btn-sm" onclick="openFeedbackModal(${b.id})">Rate</button>` : ''}
            ${(b.status === 'PENDING' || b.status === 'CONFIRMED')
              ? `<button class="btn btn-danger btn-sm" onclick="cancelBooking(${b.id})">Cancel</button>` : ''}
          </div>
        </td>
      </tr>
    `).join('');
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function loadPayments() {
  try {
    const payments = await apiFetch('/customer/payments');
    const body = document.getElementById('paymentsBody');
    if (!payments.length) {
      body.innerHTML = '<tr><td colspan="8" class="empty-state">No payment history found.</td></tr>';
      return;
    }
    body.innerHTML = payments.map((p) => `
      <tr>
        <td><strong>${escapeHtml(p.receiptNumber)}</strong></td>
        <td>${escapeHtml(p.bookingCode)}</td>
        <td>${escapeHtml(p.vehicleName)}</td>
        <td>${escapeHtml(p.paymentMethod)}</td>
        <td><strong>${formatCurrency(p.amount)}</strong></td>
        <td>${statusBadge(p.status)}</td>
        <td>${formatDateTime(p.paidAt || p.createdAt)}</td>
        <td><button class="btn btn-outline btn-sm" onclick="viewReceipt(${p.id})">Receipt</button></td>
      </tr>
    `).join('');
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function loadProfile() {
  try {
    const p = await apiFetch('/customer/profile');
    document.getElementById('pFullName').value = p.fullName || '';
    document.getElementById('pEmail').value = p.email || '';
    document.getElementById('pPhone').value = p.phone || '';
    document.getElementById('pDob').value = p.dateOfBirth || '';
    document.getElementById('pAddress').value = p.address || '';
    document.getElementById('pLicense').value = p.drivingLicenseNumber || '';
    document.getElementById('pLicenseExpiry').value = p.licenseExpiryDate || '';
    document.getElementById('pIdType').value = p.idProofType || '';
    document.getElementById('pIdNum').value = p.idProofNumber || '';
    document.getElementById('profileVerifyBadge').innerHTML = `Identity: ${statusBadge(p.verificationStatus)}`;

    const notice = document.getElementById('verificationNotice');
    if (p.verificationStatus === 'PENDING') {
      notice.innerHTML = `<div class="alert alert-warning">Identity Verification: <strong>PENDING</strong>. Make sure your driving license and ID proof details are complete in My Profile.</div>`;
    } else if (p.verificationStatus === 'REJECTED') {
      notice.innerHTML = `<div class="alert alert-danger">Identity Verification: <strong>REJECTED</strong>. Please update your driving license / ID documents in My Profile for re-review.</div>`;
    } else {
      notice.innerHTML = '';
    }
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function saveProfile(e) {
  e.preventDefault();
  try {
    await apiFetch('/customer/profile', {
      method: 'PUT',
      body: JSON.stringify({
        fullName: document.getElementById('pFullName').value.trim(),
        phone: document.getElementById('pPhone').value.trim(),
        dateOfBirth: document.getElementById('pDob').value || null,
        address: document.getElementById('pAddress').value.trim() || null,
        drivingLicenseNumber: document.getElementById('pLicense').value.trim() || null,
        licenseExpiryDate: document.getElementById('pLicenseExpiry').value || null,
        idProofType: document.getElementById('pIdType').value || null,
        idProofNumber: document.getElementById('pIdNum').value.trim() || null
      })
    });
    showToast('Profile updated successfully.', 'success');
    await loadProfile();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function changePassword(e) {
  e.preventDefault();
  const np = document.getElementById('newPwd').value;
  if (np !== document.getElementById('confNewPwd').value) {
    showToast('New passwords do not match.', 'error');
    return;
  }
  try {
    await apiFetch('/auth/change-password', {
      method: 'POST',
      body: JSON.stringify({
        currentPassword: document.getElementById('curPwd').value,
        newPassword: np
      })
    });
    document.getElementById('passwordForm').reset();
    showToast('Password changed successfully.', 'success');
  } catch (err) {
    showToast(err.message, 'error');
  }
}

function openPayModal(bookingId, code, balanceDue) {
  document.getElementById('payBookingId').value = bookingId;
  document.getElementById('payBookingInfo').textContent = `Booking ${code} — Balance Due: ${formatCurrency(balanceDue)}`;
  document.getElementById('payAmount').value = Number(balanceDue).toFixed(2);
  document.getElementById('payRef').value = '';
  openModal('payModal');
}

async function submitPayment(e) {
  e.preventDefault();
  try {
    await apiFetch('/customer/payments/pay', {
      method: 'POST',
      body: JSON.stringify({
        bookingId: Number(document.getElementById('payBookingId').value),
        amount: Number(document.getElementById('payAmount').value),
        paymentMethod: document.getElementById('payMethod').value,
        transactionReference: document.getElementById('payRef').value.trim() || null
      })
    });
    closeModal('payModal');
    showToast('Payment completed successfully!', 'success');
    await loadAllCustomerData();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function cancelBooking(id) {
  const reason = prompt('Optional reason for cancellation:');
  if (reason === null) return;
  try {
    await apiFetch(`/customer/bookings/${id}/cancel`, {
      method: 'POST',
      body: JSON.stringify({ reason })
    });
    showToast('Booking cancelled.', 'success');
    await loadAllCustomerData();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function viewReceipt(paymentId) {
  try {
    const r = await apiFetch(`/customer/payments/${paymentId}/receipt`);
    document.getElementById('receiptModalBody').innerHTML = renderReceiptHtml(r);
    openModal('receiptModal');
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function viewInvoice(bookingId) {
  try {
    const inv = await apiFetch(`/customer/bookings/${bookingId}/invoice`);
    document.getElementById('receiptModalBody').innerHTML = renderInvoiceHtml(inv);
    openModal('receiptModal');
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function loadCustomerSupport() {
  try {
    const [incidents, exts] = await Promise.all([
      apiFetch('/customer/incidents'),
      apiFetch('/customer/extensions')
    ]);
    const ib = document.getElementById('custIncidentsBody');
    if (ib) {
      ib.innerHTML = incidents.length ? incidents.map((i) => `
        <tr>
          <td><strong>${escapeHtml(i.bookingCode)}</strong></td>
          <td>${escapeHtml(i.vehicleName)}</td>
          <td>${escapeHtml(i.reportType)}</td>
          <td>${escapeHtml(i.severity)}</td>
          <td>${formatCurrency(i.repairEstimate)}</td>
          <td style="font-weight:700;color:${Number(i.customerLiability) > 0 ? 'var(--danger)' : 'var(--success)'};">${Number(i.customerLiability) === 0 ? '₹0.00 (Covered)' : formatCurrency(i.customerLiability)}</td>
          <td>${statusBadge(i.status)}</td>
        </tr>`).join('') : '<tr><td colspan="7" class="empty-state">No incidents or breakdowns reported.</td></tr>';
    }
    const eb = document.getElementById('custExtensionsBody');
    if (eb) {
      eb.innerHTML = exts.length ? exts.map((x) => `
        <tr>
          <td><strong>${escapeHtml(x.bookingCode)}</strong></td>
          <td>${escapeHtml(x.vehicleName)}</td>
          <td>${formatDateTime(x.currentReturnDatetime)}</td>
          <td>${formatDateTime(x.requestedReturnDatetime)}</td>
          <td>${formatCurrency(x.extraCharge)}</td>
          <td>${statusBadge(x.status)}</td>
        </tr>`).join('') : '<tr><td colspan="6" class="empty-state">No extension requests yet.</td></tr>';
    }
  } catch { /* ignore */ }
}

function openIncidentModal() {
  const sel = document.getElementById('incBookingId');
  const eligible = custBookingsCache.filter((b) => b.status !== 'CANCELLED');
  if (!eligible.length) { showToast('No active bookings to report for.', 'warning'); return; }
  sel.innerHTML = eligible.map((b) => `<option value="${b.id}">${escapeHtml(b.bookingCode)} — ${escapeHtml(b.vehicleName)}</option>`).join('');
  document.getElementById('incidentForm').reset();
  openModal('incidentModal');
}

async function submitIncident(e) {
  e.preventDefault();
  const fd = new FormData();
  fd.append('bookingId', document.getElementById('incBookingId').value);
  fd.append('reportType', document.getElementById('incType').value);
  fd.append('severity', document.getElementById('incSeverity').value);
  fd.append('location', document.getElementById('incLocation').value.trim());
  fd.append('description', document.getElementById('incDesc').value.trim());
  const photo = document.getElementById('incPhoto').files[0];
  if (photo) fd.append('photo', photo);
  try {
    await apiFetch('/customer/incidents', { method: 'POST', body: fd });
    closeModal('incidentModal');
    showToast('Report submitted! Gamyra support will review it immediately.', 'success');
    await loadCustomerSupport();
  } catch (err) { showToast(err.message, 'error'); }
}

function openExtensionModal(preselectBookingId = null) {
  const sel = document.getElementById('extBookingId');
  const eligible = custBookingsCache.filter((b) => b.status === 'CONFIRMED' || b.status === 'ACTIVE');
  if (!eligible.length) { showToast('Only CONFIRMED or ACTIVE bookings can be extended.', 'warning'); return; }
  sel.innerHTML = eligible.map((b) => `<option value="${b.id}">${escapeHtml(b.bookingCode)} — ${escapeHtml(b.vehicleName)} (Return: ${formatDateTime(b.returnDatetime)})</option>`).join('');
  if (preselectBookingId) sel.value = String(preselectBookingId);
  const chosen = eligible.find((b) => String(b.id) === sel.value) || eligible[0];
  const next = new Date(new Date(chosen.returnDatetime).getTime() + 6 * 3600 * 1000);
  document.getElementById('extNewReturn').value = toInputDateTime(next);
  document.getElementById('extReason').value = '';
  openModal('extensionModal');
}

async function submitExtension(e) {
  e.preventDefault();
  const id = document.getElementById('extBookingId').value;
  const newRet = document.getElementById('extNewReturn').value;
  const reason = document.getElementById('extReason').value.trim();
  const params = new URLSearchParams({ requestedReturnDatetime: newRet, reason });
  try {
    await apiFetch(`/customer/bookings/${id}/extensions?${params.toString()}`, { method: 'POST' });
    closeModal('extensionModal');
    showToast('Extension request sent to admin for approval!', 'success');
    await loadCustomerSupport();
  } catch (err) { showToast(err.message, 'error'); }
}

async function loadCustomerNotificationsAndFeedback() {
  try {
    const [notifsData, fbList] = await Promise.all([apiFetch('/notifications'), apiFetch('/customer/feedback')]);
    custFeedbackCache = fbList || [];
    const nc = document.getElementById('custNotifsContainer');
    if (nc) {
      const items = notifsData.notifications || [];
      nc.innerHTML = items.length ? items.map((n) => `
        <div class="notif-item ${n.read ? '' : 'unread'}" style="border-radius:8px;margin-bottom:6px;">
          <strong>${escapeHtml(n.title)} ${n.referenceCode ? `<span class="badge badge-info" style="margin-left:6px;">${escapeHtml(n.referenceCode)}</span>` : ''}</strong>
          <div>${escapeHtml(n.message)}</div>
          <small>${formatDateTime(n.createdAt)}</small>
        </div>`).join('') : '<div class="empty-state"><p>No notifications yet.</p></div>';
    }
    const fb = document.getElementById('custFeedbackBody');
    if (fb) {
      fb.innerHTML = fbList.length ? fbList.map((f) => `
        <tr>
          <td><strong>${escapeHtml(f.bookingCode)}</strong></td>
          <td>${escapeHtml(f.vehicleName)}</td>
          <td class="star-gold">${'★'.repeat(f.rating)}${'☆'.repeat(5 - f.rating)} (${f.rating}/5)</td>
          <td>${escapeHtml(f.comment || '—')}</td>
          <td>${formatDateTime(f.createdAt)}</td>
        </tr>`).join('') : '<tr><td colspan="5" class="empty-state">You have not submitted any reviews yet.</td></tr>';
    }
  } catch { /* ignore */ }
}

async function markAllCustomerNotifsRead() {
  try {
    await apiFetch('/notifications/read-all', { method: 'POST' });
    showToast('All notifications marked as read.', 'success');
    await loadCustomerNotificationsAndFeedback();
    if (typeof refreshNotifications === 'function') refreshNotifications();
  } catch (err) { showToast(err.message, 'error'); }
}

function openFeedbackModal(preselectBookingId = null) {
  const sel = document.getElementById('fbBookingId');
  const reviewedIds = new Set((custFeedbackCache || []).map((f) => Number(f.bookingId)));
  const eligible = custBookingsCache.filter((b) => b.status !== 'CANCELLED' && !reviewedIds.has(Number(b.id)));
  if (!eligible.length) {
    showToast('All your eligible bookings have already been reviewed! Thank you.', 'info');
    return;
  }
  sel.innerHTML = eligible.map((b) => `<option value="${b.id}">${escapeHtml(b.bookingCode)} — ${escapeHtml(b.vehicleName)}</option>`).join('');
  if (preselectBookingId && eligible.some((b) => Number(b.id) === Number(preselectBookingId))) {
    sel.value = String(preselectBookingId);
  }
  document.getElementById('fbRating').value = '5';
  const lbl = document.getElementById('modalRatingLabel');
  if (lbl) lbl.textContent = '5 / 5 — Excellent';
  const picker = document.getElementById('modalStarPicker');
  if (picker) picker.querySelectorAll('.star-btn').forEach((b) => b.classList.add('active'));
  document.getElementById('fbComment').value = '';
  openModal('feedbackModal');
}

async function submitFeedback(e) {
  e.preventDefault();
  try {
    await apiFetch('/customer/feedback', {
      method: 'POST',
      body: JSON.stringify({
        bookingId: Number(document.getElementById('fbBookingId').value),
        rating: Number(document.getElementById('fbRating').value),
        comment: document.getElementById('fbComment').value.trim() || null
      })
    });
    closeModal('feedbackModal');
    showToast('Thank you for your feedback!', 'success');
    await loadCustomerNotificationsAndFeedback();
  } catch (err) { showToast(err.message, 'error'); }
}
