let adminCache = {
  vehicles: [],
  categories: [],
  brands: [],
  customers: [],
  bookings: [],
  payments: [],
  maintenance: [],
  coupons: [],
  offers: [],
  policies: []
};
let activeReportPeriod = 'daily';
let currentAdminId = null;

document.addEventListener('DOMContentLoaded', async () => {
  const user = await initNavbar('admin');
  if (!user) {
    window.location.href = '/login.html?role=admin&redirect=/admin-dashboard.html';
    return;
  }
  if (user.role !== 'ADMIN') {
    window.location.href = '/customer-dashboard.html';
    return;
  }
  currentAdminId = user.id;

  // Sidebar tab switching
  document.querySelectorAll('.sidebar-btn[data-tab]').forEach((btn) => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.sidebar-btn[data-tab]').forEach((b) => b.classList.remove('active'));
      document.querySelectorAll('.tab-panel').forEach((p) => p.classList.remove('active'));
      btn.classList.add('active');
      document.getElementById(`tab-${btn.dataset.tab}`).classList.add('active');
      if (btn.dataset.tab === 'reports') loadRevenueReport(activeReportPeriod);
    });
  });

  // Report sub-tabs
  document.querySelectorAll('.sub-tab[data-period]').forEach((btn) => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.sub-tab[data-period]').forEach((b) => b.classList.remove('active'));
      btn.classList.add('active');
      activeReportPeriod = btn.dataset.period;
      loadRevenueReport(activeReportPeriod);
    });
  });

  // Form bindings
  document.getElementById('vehicleForm').addEventListener('submit', saveVehicle);
  document.getElementById('categoryForm').addEventListener('submit', saveCategory);
  document.getElementById('brandForm').addEventListener('submit', saveBrand);
  document.getElementById('customerForm').addEventListener('submit', saveCustomer);
  document.getElementById('editBookingForm').addEventListener('submit', saveEditedBooking);
  document.getElementById('returnForm').addEventListener('submit', submitReturn);
  document.getElementById('recordPaymentForm').addEventListener('submit', submitAdminPayment);
  document.getElementById('maintenanceForm').addEventListener('submit', saveMaintenance);
  document.getElementById('couponForm').addEventListener('submit', saveCoupon);
  document.getElementById('offerForm').addEventListener('submit', saveOffer);
  document.getElementById('policyForm').addEventListener('submit', savePolicy);
  document.getElementById('inspectionForm').addEventListener('submit', submitInspection);
  document.getElementById('createAdminForm').addEventListener('submit', createNewAdmin);
  document.getElementById('adminPwdForm').addEventListener('submit', changeAdminPassword);

  document.getElementById('rpBookingId').addEventListener('change', (e) => {
    const bk = adminCache.bookings.find((b) => String(b.id) === e.target.value);
    if (bk) document.getElementById('rpAmount').value = Number(bk.balanceDue > 0 ? bk.balanceDue : bk.totalAmount).toFixed(2);
  });

  await refreshAllAdmin();
});

async function refreshAllAdmin() {
  await Promise.all([
    loadAdminDashboard(),
    loadAdminCategoriesAndBrands(),
    loadAdminVehicles(),
    loadAdminCustomers(),
    loadAdminBookings(),
    loadAdminPayments(),
    loadAdminMaintenance(),
    loadAdminCoupons(),
    loadAdminOffers(),
    loadAdminPolicies(),
    loadAdminInspections(),
    loadAdminIncidentsAndExtensions(),
    loadAdminFeedbackAndNotifs(),
    loadAdminAccounts()
  ]);
  await loadRevenueReport(activeReportPeriod);
}

/* ==================== DASHBOARD KPIs ==================== */
async function loadAdminDashboard() {
  try {
    const s = await apiFetch('/admin/dashboard');
    document.getElementById('kpiTotalVehicles').textContent = s.totalVehicles ?? 0;
    document.getElementById('kpiAvailableVehicles').textContent = s.availableVehicles ?? 0;
    document.getElementById('kpiBookedVehicles').textContent = s.bookedVehicles ?? 0;
    document.getElementById('kpiMaintenanceVehicles').textContent = s.maintenanceVehicles ?? 0;
    document.getElementById('kpiTotalCustomers').textContent = s.totalCustomers ?? 0;
    document.getElementById('kpiTotalBookings').textContent = s.totalBookings ?? 0;
    document.getElementById('kpiTotalRevenue').textContent = formatCurrency(s.totalRevenue);
    document.getElementById('kpiMaintCost').textContent = formatCurrency(s.totalMaintenanceCost);
    document.getElementById('kpiPendingBookings').textContent = s.pendingBookings ?? 0;
    document.getElementById('kpiConfirmedBookings').textContent = s.confirmedBookings ?? 0;
    document.getElementById('kpiActiveBookings').textContent = s.activeBookings ?? 0;
    document.getElementById('kpiCompletedBookings').textContent = s.completedBookings ?? 0;
    document.getElementById('kpiCancelledBookings').textContent = s.cancelledBookings ?? 0;
    document.getElementById('snapGross').textContent = formatCurrency(s.totalRevenue);
    document.getElementById('snapMaint').textContent = formatCurrency(s.totalMaintenanceCost);
    document.getElementById('snapNet').textContent = formatCurrency(s.netRevenue);
    document.getElementById('repPending').textContent = s.pendingBookings ?? 0;
    document.getElementById('repCompleted').textContent = s.completedBookings ?? 0;
    document.getElementById('repCancelled').textContent = s.cancelledBookings ?? 0;
  } catch (err) {
    showToast(err.message, 'error');
  }
}

/* ==================== VEHICLES ==================== */
async function loadAdminVehicles() {
  const q = document.getElementById('vehSearch').value.trim();
  const status = document.getElementById('vehStatusFilter').value;
  const params = new URLSearchParams();
  if (q) params.set('q', q);
  if (status) params.set('status', status);

  try {
    const list = await apiFetch(`/admin/vehicles?${params.toString()}`);
    adminCache.vehicles = list;
    const body = document.getElementById('adminVehiclesBody');
    if (!list.length) {
      body.innerHTML = '<tr><td colspan="8" class="empty-state">No vehicles found.</td></tr>';
      return;
    }
    body.innerHTML = list.map((v) => `
      <tr>
        <td><img src="${escapeHtml(vehicleImage(v.imageUrl))}" class="thumb-sm" alt=""></td>
        <td><strong>${escapeHtml(v.name)}</strong><br><small style="color:var(--text-light);">${escapeHtml(v.model)} (${escapeHtml(v.manufacturingYear)})</small></td>
        <td>${escapeHtml(v.registrationNumber)}</td>
        <td>${escapeHtml(v.categoryName)}<br><small style="color:var(--text-light);">${escapeHtml(v.brandName)}</small></td>
        <td>${escapeHtml(v.fuelType)} / ${escapeHtml(v.transmission)}<br><small style="color:var(--text-light);">${escapeHtml(v.seatingCapacity)} seats</small></td>
        <td><strong>${formatCurrency(v.dailyPrice)}/d</strong><br><small>${formatCurrency(v.hourlyPrice)}/h</small></td>
        <td>
          <select class="form-control" style="padding:4px 8px;font-size:0.78rem;width:auto;" onchange="changeVehicleStatus(${v.id}, this.value)">
            <option value="AVAILABLE" ${v.status === 'AVAILABLE' ? 'selected' : ''}>AVAILABLE</option>
            <option value="BOOKED" ${v.status === 'BOOKED' ? 'selected' : ''}>BOOKED</option>
            <option value="MAINTENANCE" ${v.status === 'MAINTENANCE' ? 'selected' : ''}>MAINTENANCE</option>
          </select>
        </td>
        <td>
          <div class="td-actions">
            <button class="btn btn-outline btn-sm" onclick="openVehicleModal(${v.id})">Edit</button>
            <button class="btn btn-danger btn-sm" onclick="deleteVehicle(${v.id})">Delete</button>
          </div>
        </td>
      </tr>
    `).join('');
  } catch (err) {
    showToast(err.message, 'error');
  }
}

function populateVehicleDropdowns() {
  const brandSel = document.getElementById('vBrand');
  const catSel = document.getElementById('vCategory');
  const mVehSel = document.getElementById('mVehicle');
  brandSel.innerHTML = adminCache.brands.map((b) => `<option value="${b.id}">${escapeHtml(b.name)}</option>`).join('');
  catSel.innerHTML = adminCache.categories.map((c) => `<option value="${c.id}">${escapeHtml(c.name)}</option>`).join('');
  mVehSel.innerHTML = adminCache.vehicles.map((v) => `<option value="${v.id}">${escapeHtml(v.name)} (${escapeHtml(v.registrationNumber)})</option>`).join('');
}

function openVehicleModal(id = null) {
  populateVehicleDropdowns();
  document.getElementById('vehicleForm').reset();
  document.getElementById('vId').value = id || '';
  if (id) {
    const v = adminCache.vehicles.find((x) => x.id === id);
    if (!v) return;
    document.getElementById('vehicleModalTitle').textContent = 'Edit Vehicle';
    document.getElementById('vName').value = v.name;
    document.getElementById('vRegNo').value = v.registrationNumber;
    document.getElementById('vBrand').value = v.brandId;
    document.getElementById('vCategory').value = v.categoryId;
    document.getElementById('vSubType').value = v.subType || '';
    document.getElementById('vModel').value = v.model;
    document.getElementById('vFuel').value = v.fuelType;
    document.getElementById('vTrans').value = v.transmission;
    document.getElementById('vSeats').value = v.seatingCapacity;
    document.getElementById('vYear').value = v.manufacturingYear;
    document.getElementById('vDaily').value = v.dailyPrice;
    document.getElementById('vHourly').value = v.hourlyPrice;
    document.getElementById('vColor').value = v.color || '';
    document.getElementById('vMileage').value = v.mileage || '';
    document.getElementById('vStatus').value = v.status;
    document.getElementById('vDesc').value = v.description || '';
  } else {
    document.getElementById('vehicleModalTitle').textContent = 'Add Vehicle';
  }
  openModal('vehicleModal');
}

async function saveVehicle(e) {
  e.preventDefault();
  const id = document.getElementById('vId').value;
  const payload = {
    name: document.getElementById('vName').value.trim(),
    registrationNumber: document.getElementById('vRegNo').value.trim(),
    brandId: Number(document.getElementById('vBrand').value),
    categoryId: Number(document.getElementById('vCategory').value),
    subType: document.getElementById('vSubType').value.trim() || null,
    model: document.getElementById('vModel').value.trim(),
    fuelType: document.getElementById('vFuel').value,
    transmission: document.getElementById('vTrans').value,
    seatingCapacity: Number(document.getElementById('vSeats').value),
    manufacturingYear: Number(document.getElementById('vYear').value),
    dailyPrice: Number(document.getElementById('vDaily').value),
    hourlyPrice: Number(document.getElementById('vHourly').value),
    color: document.getElementById('vColor').value.trim() || null,
    mileage: document.getElementById('vMileage').value.trim() || null,
    status: document.getElementById('vStatus').value,
    description: document.getElementById('vDesc').value.trim() || null
  };
  try {
    const saved = id
      ? await apiFetch(`/admin/vehicles/${id}`, { method: 'PUT', body: JSON.stringify(payload) })
      : await apiFetch('/admin/vehicles', { method: 'POST', body: JSON.stringify(payload) });

    const fileInput = document.getElementById('vImageFile');
    if (fileInput.files && fileInput.files[0]) {
      const fd = new FormData();
      fd.append('file', fileInput.files[0]);
      await apiFetch(`/admin/vehicles/${saved.id}/image`, { method: 'POST', body: fd });
    }
    closeModal('vehicleModal');
    showToast(id ? 'Vehicle updated.' : 'Vehicle added.', 'success');
    await Promise.all([loadAdminVehicles(), loadAdminDashboard()]);
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function changeVehicleStatus(id, status) {
  try {
    await apiFetch(`/admin/vehicles/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) });
    showToast('Vehicle status updated.', 'success');
    await Promise.all([loadAdminVehicles(), loadAdminDashboard()]);
  } catch (err) {
    showToast(err.message, 'error');
    loadAdminVehicles();
  }
}

async function deleteVehicle(id) {
  if (!confirm('Delete this vehicle permanently?')) return;
  try {
    await apiFetch(`/admin/vehicles/${id}`, { method: 'DELETE' });
    showToast('Vehicle deleted.', 'success');
    await Promise.all([loadAdminVehicles(), loadAdminDashboard()]);
  } catch (err) {
    showToast(err.message, 'error');
  }
}

/* ==================== CATEGORIES & BRANDS ==================== */
async function loadAdminCategoriesAndBrands() {
  try {
    const [cats, brands] = await Promise.all([apiFetch('/admin/categories'), apiFetch('/admin/brands')]);
    adminCache.categories = cats;
    adminCache.brands = brands;

    document.getElementById('adminCategoriesBody').innerHTML = cats.length ? cats.map((c) => `
      <tr>
        <td><strong>${escapeHtml(c.name)}</strong></td>
        <td>${escapeHtml(c.description || '—')}</td>
        <td>${c.active ? statusBadge('ACTIVE') : statusBadge('CANCELLED')}</td>
        <td><div class="td-actions">
          <button class="btn btn-outline btn-sm" onclick="openCategoryModal(${c.id})">Edit</button>
          <button class="btn btn-danger btn-sm" onclick="deleteCategory(${c.id})">Delete</button>
        </div></td>
      </tr>
    `).join('') : '<tr><td colspan="4" class="empty-state">No categories.</td></tr>';

    document.getElementById('adminBrandsBody').innerHTML = brands.length ? brands.map((b) => `
      <tr>
        <td><strong>${escapeHtml(b.name)}</strong></td>
        <td>${escapeHtml(b.country || '—')}</td>
        <td>${b.active ? statusBadge('ACTIVE') : statusBadge('CANCELLED')}</td>
        <td><div class="td-actions">
          <button class="btn btn-outline btn-sm" onclick="openBrandModal(${b.id})">Edit</button>
          <button class="btn btn-danger btn-sm" onclick="deleteBrand(${b.id})">Delete</button>
        </div></td>
      </tr>
    `).join('') : '<tr><td colspan="4" class="empty-state">No brands.</td></tr>';
  } catch (err) {
    showToast(err.message, 'error');
  }
}

function openCategoryModal(id = null) {
  document.getElementById('categoryForm').reset();
  document.getElementById('catId').value = id || '';
  if (id) {
    const c = adminCache.categories.find((x) => x.id === id);
    document.getElementById('catModalTitle').textContent = 'Edit Category';
    document.getElementById('catName').value = c.name;
    document.getElementById('catDesc').value = c.description || '';
    document.getElementById('catActive').checked = !!c.active;
  } else {
    document.getElementById('catModalTitle').textContent = 'Add Category';
    document.getElementById('catActive').checked = true;
  }
  openModal('categoryModal');
}

async function saveCategory(e) {
  e.preventDefault();
  const id = document.getElementById('catId').value;
  const payload = {
    name: document.getElementById('catName').value.trim(),
    description: document.getElementById('catDesc').value.trim() || null,
    active: document.getElementById('catActive').checked
  };
  try {
    await apiFetch(id ? `/admin/categories/${id}` : '/admin/categories', { method: id ? 'PUT' : 'POST', body: JSON.stringify(payload) });
    closeModal('categoryModal');
    showToast('Category saved.', 'success');
    await loadAdminCategoriesAndBrands();
  } catch (err) { showToast(err.message, 'error'); }
}

async function deleteCategory(id) {
  if (!confirm('Delete this category?')) return;
  try {
    await apiFetch(`/admin/categories/${id}`, { method: 'DELETE' });
    showToast('Category deleted.', 'success');
    await loadAdminCategoriesAndBrands();
  } catch (err) { showToast(err.message, 'error'); }
}

function openBrandModal(id = null) {
  document.getElementById('brandForm').reset();
  document.getElementById('brId').value = id || '';
  if (id) {
    const b = adminCache.brands.find((x) => x.id === id);
    document.getElementById('brandModalTitle').textContent = 'Edit Brand';
    document.getElementById('brName').value = b.name;
    document.getElementById('brCountry').value = b.country || '';
    document.getElementById('brDesc').value = b.description || '';
    document.getElementById('brActive').checked = !!b.active;
  } else {
    document.getElementById('brandModalTitle').textContent = 'Add Brand';
    document.getElementById('brActive').checked = true;
  }
  openModal('brandModal');
}

async function saveBrand(e) {
  e.preventDefault();
  const id = document.getElementById('brId').value;
  const payload = {
    name: document.getElementById('brName').value.trim(),
    country: document.getElementById('brCountry').value.trim() || null,
    description: document.getElementById('brDesc').value.trim() || null,
    active: document.getElementById('brActive').checked
  };
  try {
    await apiFetch(id ? `/admin/brands/${id}` : '/admin/brands', { method: id ? 'PUT' : 'POST', body: JSON.stringify(payload) });
    closeModal('brandModal');
    showToast('Brand saved.', 'success');
    await loadAdminCategoriesAndBrands();
  } catch (err) { showToast(err.message, 'error'); }
}

async function deleteBrand(id) {
  if (!confirm('Delete this brand?')) return;
  try {
    await apiFetch(`/admin/brands/${id}`, { method: 'DELETE' });
    showToast('Brand deleted.', 'success');
    await loadAdminCategoriesAndBrands();
  } catch (err) { showToast(err.message, 'error'); }
}

/* ==================== CUSTOMERS ==================== */
async function loadAdminCustomers() {
  const q = document.getElementById('custSearch').value.trim();
  try {
    const list = await apiFetch(`/admin/customers${q ? `?q=${encodeURIComponent(q)}` : ''}`);
    adminCache.customers = list;
    const body = document.getElementById('adminCustomersBody');
    if (!list.length) {
      body.innerHTML = '<tr><td colspan="7" class="empty-state">No customers found.</td></tr>';
      return;
    }
    body.innerHTML = list.map((c) => `
      <tr>
        <td><strong>${escapeHtml(c.fullName)}</strong><br><small style="color:var(--text-light);">${escapeHtml(c.email)}</small></td>
        <td>${escapeHtml(c.phone)}</td>
        <td>${escapeHtml(c.drivingLicenseNumber || '—')}${c.licenseExpiryDate ? `<br><small>Exp: ${formatDate(c.licenseExpiryDate)}</small>` : ''}</td>
        <td>${escapeHtml(c.idProofType || '—')}<br><small>${escapeHtml(c.idProofNumber || '')}</small></td>
        <td>${statusBadge(c.verificationStatus)}</td>
        <td>${c.active ? statusBadge('AVAILABLE').replace('AVAILABLE', 'ACTIVE') : statusBadge('REJECTED').replace('REJECTED', 'DISABLED')}</td>
        <td>
          <div class="td-actions">
            ${c.verificationStatus !== 'VERIFIED' ? `<button class="btn btn-success btn-sm" onclick="verifyCustomer(${c.id}, 'VERIFIED')">Verify</button>` : ''}
            <button class="btn btn-outline btn-sm" onclick="openCustomerModal(${c.id})">Edit</button>
            <button class="btn btn-danger btn-sm" onclick="deleteCustomer(${c.id})">Delete</button>
          </div>
        </td>
      </tr>
    `).join('');
  } catch (err) { showToast(err.message, 'error'); }
}

function openCustomerModal(id) {
  const c = adminCache.customers.find((x) => x.id === id);
  if (!c) return;
  document.getElementById('ecId').value = c.id;
  document.getElementById('ecName').value = c.fullName;
  document.getElementById('ecPhone').value = c.phone;
  document.getElementById('ecAddress').value = c.address || '';
  document.getElementById('ecLicense').value = c.drivingLicenseNumber || '';
  document.getElementById('ecLicenseExp').value = c.licenseExpiryDate || '';
  document.getElementById('ecIdType').value = c.idProofType || '';
  document.getElementById('ecIdNum').value = c.idProofNumber || '';
  document.getElementById('ecVerify').value = c.verificationStatus;
  document.getElementById('ecActive').value = String(c.active);
  openModal('customerModal');
}

async function saveCustomer(e) {
  e.preventDefault();
  const id = document.getElementById('ecId').value;
  try {
    await apiFetch(`/admin/customers/${id}`, {
      method: 'PUT',
      body: JSON.stringify({
        fullName: document.getElementById('ecName').value.trim(),
        phone: document.getElementById('ecPhone').value.trim(),
        address: document.getElementById('ecAddress').value.trim() || null,
        drivingLicenseNumber: document.getElementById('ecLicense').value.trim() || null,
        licenseExpiryDate: document.getElementById('ecLicenseExp').value || null,
        idProofType: document.getElementById('ecIdType').value.trim() || null,
        idProofNumber: document.getElementById('ecIdNum').value.trim() || null,
        verificationStatus: document.getElementById('ecVerify').value,
        active: document.getElementById('ecActive').value === 'true'
      })
    });
    closeModal('customerModal');
    showToast('Customer updated.', 'success');
    await loadAdminCustomers();
  } catch (err) { showToast(err.message, 'error'); }
}

async function verifyCustomer(id, status) {
  try {
    await apiFetch(`/admin/customers/${id}/verify`, { method: 'PATCH', body: JSON.stringify({ status }) });
    showToast(`Customer marked as ${status}.`, 'success');
    await loadAdminCustomers();
  } catch (err) { showToast(err.message, 'error'); }
}

async function deleteCustomer(id) {
  if (!confirm('Delete this customer record?')) return;
  try {
    await apiFetch(`/admin/customers/${id}`, { method: 'DELETE' });
    showToast('Customer deleted.', 'success');
    await Promise.all([loadAdminCustomers(), loadAdminDashboard()]);
  } catch (err) { showToast(err.message, 'error'); }
}

/* ==================== BOOKINGS & RETURNS ==================== */
async function loadAdminBookings() {
  const q = document.getElementById('bkSearch').value.trim();
  const status = document.getElementById('bkStatusFilter').value;
  const params = new URLSearchParams();
  if (q) params.set('q', q);
  if (status) params.set('status', status);

  try {
    const list = await apiFetch(`/admin/bookings?${params.toString()}`);
    adminCache.bookings = list;

    const overviewBody = document.getElementById('overviewRecentBookings');
    overviewBody.innerHTML = list.slice(0, 6).length ? list.slice(0, 6).map((b) => `
      <tr>
        <td><strong>${escapeHtml(b.bookingCode)}</strong></td>
        <td>${escapeHtml(b.customerName)}</td>
        <td>${escapeHtml(b.vehicleName)}</td>
        <td>${formatDateTime(b.pickupDatetime)}</td>
        <td>${formatCurrency(b.totalAmount)}</td>
        <td>${statusBadge(b.status)}</td>
      </tr>
    `).join('') : '<tr><td colspan="6" class="empty-state">No bookings yet.</td></tr>';

    const body = document.getElementById('adminBookingsBody');
    if (!list.length) {
      body.innerHTML = '<tr><td colspan="7" class="empty-state">No bookings match your filters.</td></tr>';
      return;
    }
    body.innerHTML = list.map((b) => `
      <tr>
        <td><strong>${escapeHtml(b.bookingCode)}</strong><br><small style="color:var(--text-light);">${escapeHtml(b.rentalMode)}</small></td>
        <td>${escapeHtml(b.customerName)}<br><small style="color:var(--text-light);">${escapeHtml(b.customerEmail)}</small></td>
        <td>${escapeHtml(b.vehicleName)}<br><small style="color:var(--text-light);">${escapeHtml(b.vehicleRegNo)}</small></td>
        <td>${formatDateTime(b.pickupDatetime)}<br><small>to ${formatDateTime(b.returnDatetime)}</small></td>
        <td><strong>${formatCurrency(b.totalAmount)}</strong><br><small style="color:${Number(b.balanceDue) > 0 ? 'var(--danger)' : 'var(--success)'};">Due: ${formatCurrency(b.balanceDue)}</small></td>
        <td>${statusBadge(b.status)}${b.returnCondition ? `<br><small>${escapeHtml(b.returnCondition)}</small>` : ''}</td>
        <td>
          <div class="td-actions">
            <button class="btn btn-outline btn-sm" onclick="viewAdminInvoice(${b.id})">Invoice</button>
            ${Number(b.securityDeposit || 0) > 0 && b.depositStatus === 'HELD' && b.status === 'COMPLETED'
              ? `<button class="btn btn-success btn-sm" onclick="refundDeposit(${b.id}, ${b.securityDeposit})">Refund Dep</button>` : ''}
            ${b.status === 'CANCELLED' && b.refundStatus === 'PENDING'
              ? `<button class="btn btn-success btn-sm" onclick="completeCancelRefund(${b.id})">Mark Refunded</button>` : ''}
            ${b.status === 'PENDING' ? `<button class="btn btn-success btn-sm" onclick="bookingAction(${b.id}, 'confirm')">Confirm</button>` : ''}
            ${b.status === 'PENDING' ? `<button class="btn btn-danger btn-sm" onclick="bookingReject(${b.id})">Reject</button>` : ''}
            ${b.status === 'CONFIRMED' ? `<button class="btn btn-primary btn-sm" onclick="bookingAction(${b.id}, 'activate')">Start Trip</button>` : ''}
            ${(b.status === 'ACTIVE' || b.status === 'CONFIRMED') ? `<button class="btn btn-warning btn-sm" onclick="openReturnModal(${b.id})">Return</button>` : ''}
            ${(b.status !== 'COMPLETED' && b.status !== 'CANCELLED') ? `<button class="btn btn-outline btn-sm" onclick="openEditBookingModal(${b.id})">Edit</button>` : ''}
            ${(b.status !== 'COMPLETED' && b.status !== 'CANCELLED') ? `<button class="btn btn-danger btn-sm" onclick="bookingCancel(${b.id})">Cancel</button>` : ''}
          </div>
        </td>
      </tr>
    `).join('');
  } catch (err) { showToast(err.message, 'error'); }
}

async function bookingAction(id, action) {
  try {
    await apiFetch(`/admin/bookings/${id}/${action}`, { method: 'POST' });
    showToast(`Booking ${action}ed successfully.`, 'success');
    await Promise.all([loadAdminBookings(), loadAdminVehicles(), loadAdminDashboard()]);
  } catch (err) { showToast(err.message, 'error'); }
}

async function bookingReject(id) {
  const reason = prompt('Reason for rejecting booking:', 'Schedule conflict / verification needed');
  if (reason === null) return;
  try {
    await apiFetch(`/admin/bookings/${id}/reject`, { method: 'POST', body: JSON.stringify({ reason }) });
    showToast('Booking rejected.', 'success');
    await Promise.all([loadAdminBookings(), loadAdminVehicles(), loadAdminDashboard()]);
  } catch (err) { showToast(err.message, 'error'); }
}

async function bookingCancel(id) {
  const reason = prompt('Reason for cancelling booking:', 'Cancelled by admin');
  if (reason === null) return;
  try {
    await apiFetch(`/admin/bookings/${id}/cancel`, { method: 'POST', body: JSON.stringify({ reason }) });
    showToast('Booking cancelled.', 'success');
    await Promise.all([loadAdminBookings(), loadAdminVehicles(), loadAdminDashboard()]);
  } catch (err) { showToast(err.message, 'error'); }
}

function openEditBookingModal(id) {
  const b = adminCache.bookings.find((x) => x.id === id);
  if (!b) return;
  document.getElementById('ebId').value = b.id;
  document.getElementById('ebPickup').value = String(b.pickupDatetime).slice(0, 16);
  document.getElementById('ebReturn').value = String(b.returnDatetime).slice(0, 16);
  document.getElementById('ebPickupLoc').value = b.pickupLocation;
  document.getElementById('ebDropoffLoc').value = b.dropoffLocation;
  document.getElementById('ebMode').value = b.rentalMode;
  document.getElementById('ebNotes').value = b.notes || '';
  openModal('editBookingModal');
}

async function saveEditedBooking(e) {
  e.preventDefault();
  const id = document.getElementById('ebId').value;
  try {
    await apiFetch(`/admin/bookings/${id}`, {
      method: 'PUT',
      body: JSON.stringify({
        pickupDatetime: document.getElementById('ebPickup').value,
        returnDatetime: document.getElementById('ebReturn').value,
        pickupLocation: document.getElementById('ebPickupLoc').value.trim(),
        dropoffLocation: document.getElementById('ebDropoffLoc').value.trim(),
        rentalMode: document.getElementById('ebMode').value,
        notes: document.getElementById('ebNotes').value.trim() || null
      })
    });
    closeModal('editBookingModal');
    showToast('Booking updated and charges recalculated.', 'success');
    await loadAdminBookings();
  } catch (err) { showToast(err.message, 'error'); }
}

function openReturnModal(id) {
  const b = adminCache.bookings.find((x) => x.id === id);
  if (!b) return;
  document.getElementById('retBookingId').value = b.id;
  document.getElementById('retBookingInfo').textContent = `${b.bookingCode} — ${b.vehicleName} (Scheduled Return: ${formatDateTime(b.returnDatetime)})`;
  document.getElementById('retAt').value = toInputDateTime(new Date());
  document.getElementById('retCondition').value = 'GOOD';
  document.getElementById('retDamageFee').value = '0.00';
  document.getElementById('retOdo').value = '';
  document.getElementById('retNotes').value = '';
  openModal('returnModal');
}

async function submitReturn(e) {
  e.preventDefault();
  const id = document.getElementById('retBookingId').value;
  try {
    const res = await apiFetch(`/admin/bookings/${id}/return`, {
      method: 'POST',
      body: JSON.stringify({
        returnedAt: document.getElementById('retAt').value,
        conditionStatus: document.getElementById('retCondition').value,
        fuelLevel: document.getElementById('retFuel').value,
        batteryPercent: document.getElementById('retBattery').value ? Number(document.getElementById('retBattery').value) : null,
        odometerReading: document.getElementById('retOdo').value ? Number(document.getElementById('retOdo').value) : null,
        damageFee: Number(document.getElementById('retDamageFee').value || 0),
        insuranceCovered: !!document.getElementById('retInsured')?.checked,
        insuranceDeductible: Number(document.getElementById('retDeductible')?.value || 0),
        damageNotes: document.getElementById('retNotes').value.trim() || null
      })
    });
    closeModal('returnModal');
    showToast(`Return completed! Final total: ${formatCurrency(res.totalAmount)} (Late fee: ${formatCurrency(res.lateFee)})`, 'success');
    await Promise.all([loadAdminBookings(), loadAdminVehicles(), loadAdminDashboard()]);
  } catch (err) { showToast(err.message, 'error'); }
}

/* ==================== PAYMENTS ==================== */
async function loadAdminPayments() {
  const q = document.getElementById('paySearch').value.trim();
  const status = document.getElementById('payStatusFilter').value;
  const params = new URLSearchParams();
  if (q) params.set('q', q);
  if (status) params.set('status', status);

  try {
    const list = await apiFetch(`/admin/payments?${params.toString()}`);
    adminCache.payments = list;
    const body = document.getElementById('adminPaymentsBody');
    if (!list.length) {
      body.innerHTML = '<tr><td colspan="8" class="empty-state">No payments recorded.</td></tr>';
      return;
    }
    body.innerHTML = list.map((p) => `
      <tr>
        <td><strong>${escapeHtml(p.receiptNumber)}</strong></td>
        <td>${escapeHtml(p.bookingCode)}</td>
        <td>${escapeHtml(p.customerName)}</td>
        <td>${escapeHtml(p.paymentMethod)}</td>
        <td><strong>${formatCurrency(p.amount)}</strong></td>
        <td>
          <select class="form-control" style="padding:4px 8px;font-size:0.78rem;width:auto;" onchange="changePaymentStatus(${p.id}, this.value)">
            <option value="PENDING" ${p.status === 'PENDING' ? 'selected' : ''}>PENDING</option>
            <option value="PAID" ${p.status === 'PAID' ? 'selected' : ''}>PAID</option>
            <option value="FAILED" ${p.status === 'FAILED' ? 'selected' : ''}>FAILED</option>
            <option value="REFUNDED" ${p.status === 'REFUNDED' ? 'selected' : ''}>REFUNDED</option>
          </select>
        </td>
        <td>${formatDateTime(p.paidAt || p.createdAt)}</td>
        <td><button class="btn btn-outline btn-sm" onclick="viewAdminReceipt(${p.id})">Receipt</button></td>
      </tr>
    `).join('');
  } catch (err) { showToast(err.message, 'error'); }
}

function openRecordPaymentModal() {
  const sel = document.getElementById('rpBookingId');
  if (!adminCache.bookings.length) {
    showToast('No bookings available to record a payment for.', 'warning');
    return;
  }
  sel.innerHTML = adminCache.bookings.map((b) =>
    `<option value="${b.id}">${escapeHtml(b.bookingCode)} — ${escapeHtml(b.customerName)} (Due: ${formatCurrency(b.balanceDue)})</option>`
  ).join('');
  const first = adminCache.bookings[0];
  document.getElementById('rpAmount').value = Number(first.balanceDue > 0 ? first.balanceDue : first.totalAmount).toFixed(2);
  document.getElementById('rpRef').value = '';
  document.getElementById('rpNotes').value = '';
  openModal('recordPaymentModal');
}

async function submitAdminPayment(e) {
  e.preventDefault();
  try {
    await apiFetch('/admin/payments', {
      method: 'POST',
      body: JSON.stringify({
        bookingId: Number(document.getElementById('rpBookingId').value),
        amount: Number(document.getElementById('rpAmount').value),
        paymentMethod: document.getElementById('rpMethod').value,
        status: document.getElementById('rpStatus').value,
        transactionReference: document.getElementById('rpRef').value.trim() || null,
        notes: document.getElementById('rpNotes').value.trim() || null
      })
    });
    closeModal('recordPaymentModal');
    showToast('Payment recorded.', 'success');
    await Promise.all([loadAdminPayments(), loadAdminBookings(), loadAdminDashboard()]);
  } catch (err) { showToast(err.message, 'error'); }
}

async function changePaymentStatus(id, status) {
  try {
    await apiFetch(`/admin/payments/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) });
    showToast('Payment status updated.', 'success');
    await Promise.all([loadAdminPayments(), loadAdminBookings(), loadAdminDashboard()]);
  } catch (err) { showToast(err.message, 'error'); }
}

async function viewAdminReceipt(id) {
  try {
    const r = await apiFetch(`/admin/payments/${id}/receipt`);
    document.getElementById('receiptModalBody').innerHTML = renderReceiptHtml(r);
    openModal('receiptModal');
  } catch (err) { showToast(err.message, 'error'); }
}

/* ==================== MAINTENANCE ==================== */
async function loadAdminMaintenance() {
  const status = document.getElementById('maintStatusFilter').value;
  try {
    const list = await apiFetch(`/admin/maintenance${status ? `?status=${encodeURIComponent(status)}` : ''}`);
    adminCache.maintenance = list;
    const body = document.getElementById('adminMaintenanceBody');
    if (!list.length) {
      body.innerHTML = '<tr><td colspan="8" class="empty-state">No maintenance records.</td></tr>';
      return;
    }
    body.innerHTML = list.map((m) => `
      <tr>
        <td><strong>${escapeHtml(m.vehicleName)}</strong><br><small style="color:var(--text-light);">${escapeHtml(m.vehicleRegNo)}</small></td>
        <td>${escapeHtml(m.title)}</td>
        <td>${escapeHtml(m.serviceType)}</td>
        <td>${escapeHtml(m.vendorName || '—')}</td>
        <td>${formatDate(m.serviceDate)}</td>
        <td><strong>${formatCurrency(m.cost)}</strong></td>
        <td>
          <select class="form-control" style="padding:4px 8px;font-size:0.78rem;width:auto;" onchange="changeMaintenanceStatus(${m.id}, this.value)">
            <option value="SCHEDULED" ${m.status === 'SCHEDULED' ? 'selected' : ''}>SCHEDULED</option>
            <option value="IN_PROGRESS" ${m.status === 'IN_PROGRESS' ? 'selected' : ''}>IN_PROGRESS</option>
            <option value="COMPLETED" ${m.status === 'COMPLETED' ? 'selected' : ''}>COMPLETED</option>
            <option value="CANCELLED" ${m.status === 'CANCELLED' ? 'selected' : ''}>CANCELLED</option>
          </select>
        </td>
        <td><div class="td-actions">
          <button class="btn btn-outline btn-sm" onclick="openMaintenanceModal(${m.id})">Edit</button>
          <button class="btn btn-danger btn-sm" onclick="deleteMaintenance(${m.id})">Delete</button>
        </div></td>
      </tr>
    `).join('');
  } catch (err) { showToast(err.message, 'error'); }
}

function openMaintenanceModal(id = null) {
  populateVehicleDropdowns();
  document.getElementById('maintenanceForm').reset();
  document.getElementById('mId').value = id || '';
  if (id) {
    const m = adminCache.maintenance.find((x) => x.id === id);
    document.getElementById('maintModalTitle').textContent = 'Edit Maintenance Record';
    document.getElementById('mVehicle').value = m.vehicleId;
    document.getElementById('mType').value = m.serviceType;
    document.getElementById('mTitle').value = m.title;
    document.getElementById('mCost').value = m.cost;
    document.getElementById('mDate').value = m.serviceDate;
    document.getElementById('mExpDate').value = m.expectedCompletionDate || '';
    document.getElementById('mVendor').value = m.vendorName || '';
    document.getElementById('mStatus').value = m.status;
    document.getElementById('mDesc').value = m.description || '';
  } else {
    document.getElementById('maintModalTitle').textContent = 'Add Maintenance Record';
    document.getElementById('mDate').value = new Date().toISOString().split('T')[0];
  }
  openModal('maintenanceModal');
}

async function saveMaintenance(e) {
  e.preventDefault();
  const id = document.getElementById('mId').value;
  const payload = {
    vehicleId: Number(document.getElementById('mVehicle').value),
    serviceType: document.getElementById('mType').value.trim(),
    title: document.getElementById('mTitle').value.trim(),
    cost: Number(document.getElementById('mCost').value),
    serviceDate: document.getElementById('mDate').value,
    expectedCompletionDate: document.getElementById('mExpDate').value || null,
    vendorName: document.getElementById('mVendor').value.trim() || null,
    status: document.getElementById('mStatus').value,
    description: document.getElementById('mDesc').value.trim() || null
  };
  try {
    await apiFetch(id ? `/admin/maintenance/${id}` : '/admin/maintenance', { method: id ? 'PUT' : 'POST', body: JSON.stringify(payload) });
    closeModal('maintenanceModal');
    showToast('Maintenance record saved. Vehicle availability synced.', 'success');
    await Promise.all([loadAdminMaintenance(), loadAdminVehicles(), loadAdminDashboard()]);
  } catch (err) { showToast(err.message, 'error'); }
}

async function changeMaintenanceStatus(id, status) {
  try {
    await apiFetch(`/admin/maintenance/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) });
    showToast('Maintenance status updated and vehicle synced.', 'success');
    await Promise.all([loadAdminMaintenance(), loadAdminVehicles(), loadAdminDashboard()]);
  } catch (err) { showToast(err.message, 'error'); }
}

async function deleteMaintenance(id) {
  if (!confirm('Delete this maintenance record?')) return;
  try {
    await apiFetch(`/admin/maintenance/${id}`, { method: 'DELETE' });
    showToast('Maintenance record deleted.', 'success');
    await Promise.all([loadAdminMaintenance(), loadAdminVehicles(), loadAdminDashboard()]);
  } catch (err) { showToast(err.message, 'error'); }
}

/* ==================== COUPONS ==================== */
async function loadAdminCoupons() {
  try {
    const list = await apiFetch('/admin/coupons');
    adminCache.coupons = list;
    const body = document.getElementById('adminCouponsBody');
    if (!list.length) {
      body.innerHTML = '<tr><td colspan="8" class="empty-state">No coupons created yet.</td></tr>';
      return;
    }
    body.innerHTML = list.map((c) => `
      <tr>
        <td><strong>${escapeHtml(c.code)}</strong><br><small style="color:var(--text-light);">${escapeHtml(c.description || '')}</small></td>
        <td>${c.discountType === 'PERCENTAGE' ? `${c.discountValue}%` : formatCurrency(c.discountValue)}</td>
        <td>${formatCurrency(c.minBookingAmount)}</td>
        <td>${c.maxDiscountAmount ? formatCurrency(c.maxDiscountAmount) : 'No cap'}</td>
        <td>${formatDate(c.validFrom)} &rarr; ${formatDate(c.validUntil)}</td>
        <td>${c.usedCount} / ${c.usageLimit ?? '&infin;'}</td>
        <td>${c.active ? statusBadge('AVAILABLE').replace('AVAILABLE', 'ACTIVE') : statusBadge('CANCELLED').replace('CANCELLED', 'INACTIVE')}</td>
        <td><div class="td-actions">
          <button class="btn btn-outline btn-sm" onclick="openCouponModal(${c.id})">Edit</button>
          <button class="btn btn-danger btn-sm" onclick="deleteCoupon(${c.id})">Delete</button>
        </div></td>
      </tr>
    `).join('');
  } catch (err) { showToast(err.message, 'error'); }
}

function openCouponModal(id = null) {
  document.getElementById('couponForm').reset();
  document.getElementById('cpId').value = id || '';
  if (id) {
    const c = adminCache.coupons.find((x) => x.id === id);
    document.getElementById('couponModalTitle').textContent = 'Edit Coupon';
    document.getElementById('cpCode').value = c.code;
    document.getElementById('cpType').value = c.discountType;
    document.getElementById('cpValue').value = c.discountValue;
    document.getElementById('cpMin').value = c.minBookingAmount;
    document.getElementById('cpMax').value = c.maxDiscountAmount || '';
    document.getElementById('cpFrom').value = c.validFrom;
    document.getElementById('cpUntil').value = c.validUntil;
    document.getElementById('cpLimit').value = c.usageLimit || '';
    document.getElementById('cpDesc').value = c.description || '';
    document.getElementById('cpActive').checked = !!c.active;
  } else {
    document.getElementById('couponModalTitle').textContent = 'Create Coupon';
    document.getElementById('cpActive').checked = true;
    document.getElementById('cpFrom').value = new Date().toISOString().split('T')[0];
  }
  openModal('couponModal');
}

async function saveCoupon(e) {
  e.preventDefault();
  const id = document.getElementById('cpId').value;
  const payload = {
    code: document.getElementById('cpCode').value.trim().toUpperCase(),
    discountType: document.getElementById('cpType').value,
    discountValue: Number(document.getElementById('cpValue').value),
    minBookingAmount: Number(document.getElementById('cpMin').value || 0),
    maxDiscountAmount: document.getElementById('cpMax').value ? Number(document.getElementById('cpMax').value) : null,
    validFrom: document.getElementById('cpFrom').value,
    validUntil: document.getElementById('cpUntil').value,
    usageLimit: document.getElementById('cpLimit').value ? Number(document.getElementById('cpLimit').value) : null,
    description: document.getElementById('cpDesc').value.trim() || null,
    active: document.getElementById('cpActive').checked
  };
  try {
    await apiFetch(id ? `/admin/coupons/${id}` : '/admin/coupons', { method: id ? 'PUT' : 'POST', body: JSON.stringify(payload) });
    closeModal('couponModal');
    showToast('Coupon saved.', 'success');
    await loadAdminCoupons();
  } catch (err) { showToast(err.message, 'error'); }
}

async function deleteCoupon(id) {
  if (!confirm('Delete this coupon?')) return;
  try {
    await apiFetch(`/admin/coupons/${id}`, { method: 'DELETE' });
    showToast('Coupon deleted.', 'success');
    await loadAdminCoupons();
  } catch (err) { showToast(err.message, 'error'); }
}

/* ==================== REPORTS & PURE CANVAS CHART ==================== */
async function loadRevenueReport(period) {
  try {
    const rep = await apiFetch(`/admin/reports/revenue?period=${encodeURIComponent(period)}`);
    document.getElementById('repTotalRevenue').textContent = formatCurrency(rep.totalRevenue);
    document.getElementById('repTotalTx').textContent = rep.totalTransactions ?? 0;
    document.getElementById('chartPeriodTitle').textContent = period.charAt(0).toUpperCase() + period.slice(1);

    const rows = rep.rows || [];
    document.getElementById('revenueTableBody').innerHTML = rows.map((r) => `
      <tr>
        <td><strong>${escapeHtml(r.label)}</strong></td>
        <td>${r.transactions}</td>
        <td>${formatCurrency(r.revenue)}</td>
      </tr>
    `).join('');

    drawRevenueChart(rows);
  } catch (err) {
    showToast(err.message, 'error');
  }
}

function drawRevenueChart(rows) {
  const canvas = document.getElementById('revenueChart');
  if (!canvas) return;
  const ctx = canvas.getContext('2d');
  const W = canvas.width;
  const H = canvas.height;
  ctx.clearRect(0, 0, W, H);

  const padL = 62, padR = 20, padT = 20, padB = 46;
  const chartW = W - padL - padR;
  const chartH = H - padT - padB;
  const maxVal = Math.max(10, ...rows.map((r) => Number(r.revenue || 0)));

  // Gridlines
  ctx.strokeStyle = '#e2e8f0';
  ctx.lineWidth = 1;
  ctx.font = '12px system-ui, sans-serif';
  ctx.fillStyle = '#64748b';
  for (let i = 0; i <= 4; i++) {
    const y = padT + chartH - (chartH * i) / 4;
    ctx.beginPath();
    ctx.moveTo(padL, y);
    ctx.lineTo(W - padR, y);
    ctx.stroke();
    const labelVal = (maxVal * i) / 4;
    ctx.textAlign = 'right';
    ctx.fillText('₹' + Math.round(labelVal).toLocaleString('en-IN'), padL - 8, y + 4);
  }

  if (!rows.length) return;
  const gap = chartW / rows.length;
  const barW = Math.max(6, Math.min(46, gap * 0.62));
  const labelStep = rows.length > 15 ? Math.ceil(rows.length / 10) : 1;

  rows.forEach((r, idx) => {
    const val = Number(r.revenue || 0);
    const barH = (val / maxVal) * chartH;
    const x = padL + idx * gap + (gap - barW) / 2;
    const y = padT + chartH - barH;

    const grad = ctx.createLinearGradient(0, y, 0, padT + chartH);
    grad.addColorStop(0, '#2563eb');
    grad.addColorStop(1, '#60a5fa');
    ctx.fillStyle = grad;
    ctx.fillRect(x, y, barW, Math.max(val > 0 ? 3 : 0, barH));

    if (idx % labelStep === 0 || idx === rows.length - 1) {
      ctx.fillStyle = '#475569';
      ctx.textAlign = 'center';
      const lbl = String(r.label).length > 7 ? String(r.label).slice(5) : String(r.label);
      ctx.fillText(lbl, x + barW / 2, H - 20);
    }
  });
}

async function exportCsv(type) {
  try {
    const blob = await apiFetch(`/admin/reports/export/csv?type=${encodeURIComponent(type)}&period=${encodeURIComponent(activeReportPeriod)}`);
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = type === 'bookings' ? 'bookings-report.csv' : `revenue-report-${activeReportPeriod}.csv`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);
    showToast('Report exported successfully.', 'success');
  } catch (err) {
    showToast(err.message, 'error');
  }
}

/* ==================== OFFERS & COMBOS ==================== */
async function loadAdminOffers() {
  try {
    const list = await apiFetch('/admin/offers');
    adminCache.offers = list;
    const body = document.getElementById('adminOffersBody');
    if (!body) return;
    if (!list.length) {
      body.innerHTML = '<tr><td colspan="8" class="empty-state">No combo offers created yet.</td></tr>';
      return;
    }
    body.innerHTML = list.map((o) => `
      <tr>
        <td><strong>${escapeHtml(o.title)}</strong><br><small style="color:var(--text-light);">${escapeHtml(o.description)}</small></td>
        <td><span class="badge badge-info">${escapeHtml(o.badge)}</span></td>
        <td>${escapeHtml(o.offerType)}</td>
        <td><strong>${escapeHtml(o.discountLabel)}</strong></td>
        <td>${o.couponCode ? `<code>${escapeHtml(o.couponCode)}</code>` : '—'}</td>
        <td>${formatDate(o.validUntil)}</td>
        <td>${o.active ? statusBadge('AVAILABLE').replace('AVAILABLE', 'ACTIVE') : statusBadge('CANCELLED').replace('CANCELLED', 'INACTIVE')}</td>
        <td><div class="td-actions">
          <button class="btn btn-outline btn-sm" onclick="openOfferModal(${o.id})">Edit</button>
          <button class="btn btn-danger btn-sm" onclick="deleteOffer(${o.id})">Delete</button>
        </div></td>
      </tr>
    `).join('');
  } catch (err) {
    showToast(err.message, 'error');
  }
}

function openOfferModal(id = null) {
  document.getElementById('offerForm').reset();
  document.getElementById('ofId').value = id || '';
  if (id) {
    const o = adminCache.offers.find((x) => x.id === id);
    if (!o) return;
    document.getElementById('offerModalTitle').textContent = 'Edit Offer / Combo';
    document.getElementById('ofTitle').value = o.title;
    document.getElementById('ofBadge').value = o.badge;
    document.getElementById('ofType').value = o.offerType;
    document.getElementById('ofDiscount').value = o.discountLabel;
    document.getElementById('ofTheme').value = o.theme;
    document.getElementById('ofCoupon').value = o.couponCode || '';
    document.getElementById('ofValidUntil').value = o.validUntil;
    document.getElementById('ofDesc').value = o.description;
    document.getElementById('ofPerks').value = o.perks || '';
    document.getElementById('ofFeatured').checked = !!o.featured;
    document.getElementById('ofActive').checked = !!o.active;
  } else {
    document.getElementById('offerModalTitle').textContent = 'Create Offer / Combo';
    document.getElementById('ofFeatured').checked = true;
    document.getElementById('ofActive').checked = true;
  }
  openModal('offerModal');
}

async function saveOffer(e) {
  e.preventDefault();
  const id = document.getElementById('ofId').value;
  const payload = {
    title: document.getElementById('ofTitle').value.trim(),
    badge: document.getElementById('ofBadge').value.trim().toUpperCase(),
    offerType: document.getElementById('ofType').value,
    discountLabel: document.getElementById('ofDiscount').value.trim(),
    theme: document.getElementById('ofTheme').value,
    couponCode: document.getElementById('ofCoupon').value.trim().toUpperCase() || null,
    validUntil: document.getElementById('ofValidUntil').value,
    description: document.getElementById('ofDesc').value.trim(),
    perks: document.getElementById('ofPerks').value.trim() || null,
    featured: document.getElementById('ofFeatured').checked,
    active: document.getElementById('ofActive').checked
  };
  try {
    await apiFetch(id ? `/admin/offers/${id}` : '/admin/offers', {
      method: id ? 'PUT' : 'POST',
      body: JSON.stringify(payload)
    });
    closeModal('offerModal');
    showToast('Offer saved successfully!', 'success');
    await loadAdminOffers();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function deleteOffer(id) {
  if (!confirm('Delete this offer?')) return;
  try {
    await apiFetch(`/admin/offers/${id}`, { method: 'DELETE' });
    showToast('Offer deleted.', 'success');
    await loadAdminOffers();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

/* ==================== POLICIES, INSPECTIONS, INCIDENTS & EXTENSIONS ==================== */
async function loadAdminPolicies() {
  try {
    const list = await apiFetch('/admin/policies');
    adminCache.policies = list;
    const body = document.getElementById('adminPoliciesBody');
    if (!body) return;
    body.innerHTML = list.map((p) => `
      <tr>
        <td><strong>${escapeHtml(p.categoryName)}</strong></td>
        <td style="color:var(--primary);font-weight:700;">${formatCurrency(p.securityDeposit)}</td>
        <td>${p.dailyKmLimit} km/d</td>
        <td>${formatCurrency(p.extraKmRate)}/km</td>
        <td>${formatCurrency(p.lateFeePerHour)}/hr</td>
        <td>${p.freeCancelHoursBefore}h (${p.cancelPenaltyPercent}%)</td>
        <td>${p.minDriverAge}+</td>
        <td><button class="btn btn-outline btn-sm" onclick="openPolicyModal(${p.id})">Edit</button></td>
      </tr>
    `).join('');
  } catch (err) { showToast(err.message, 'error'); }
}

function openPolicyModal(id) {
  const p = adminCache.policies.find((x) => x.id === id);
  if (!p) return;
  document.getElementById('policyModalTitle').textContent = `Edit Policy — ${p.categoryName}`;
  document.getElementById('polId').value = p.id;
  document.getElementById('polDeposit').value = p.securityDeposit;
  document.getElementById('polKmLimit').value = p.dailyKmLimit;
  document.getElementById('polExtraKm').value = p.extraKmRate;
  document.getElementById('polUnlimFee').value = p.unlimitedMileageDailyFee;
  document.getElementById('polRefuel').value = p.refuelChargePerStep;
  document.getElementById('polEvPen').value = p.evChargePenaltyPerPct;
  document.getElementById('polLateFee').value = p.lateFeePerHour;
  document.getElementById('polFreeCancel').value = p.freeCancelHoursBefore;
  document.getElementById('polCancelPct').value = p.cancelPenaltyPercent;
  document.getElementById('polMinAge').value = p.minDriverAge;
  document.getElementById('polUnlimAvail').checked = !!p.unlimitedMileageAvailable;
  document.getElementById('polSafety').value = p.safetyRules || '';
  document.getElementById('polFuel').value = p.fuelPolicyText || '';
  document.getElementById('polDamage').value = p.damagePolicyText || '';
  document.getElementById('polCancelText').value = p.cancellationPolicyText || '';
  document.getElementById('polInsurance').value = p.insuranceTerms || '';
  openModal('policyModal');
}

async function savePolicy(e) {
  e.preventDefault();
  const id = document.getElementById('polId').value;
  try {
    await apiFetch(`/admin/policies/${id}`, {
      method: 'PUT',
      body: JSON.stringify({
        securityDeposit: Number(document.getElementById('polDeposit').value),
        dailyKmLimit: Number(document.getElementById('polKmLimit').value),
        extraKmRate: Number(document.getElementById('polExtraKm').value),
        unlimitedMileageDailyFee: Number(document.getElementById('polUnlimFee').value),
        refuelChargePerStep: Number(document.getElementById('polRefuel').value),
        evChargePenaltyPerPct: Number(document.getElementById('polEvPen').value),
        lateFeePerHour: Number(document.getElementById('polLateFee').value),
        freeCancelHoursBefore: Number(document.getElementById('polFreeCancel').value),
        cancelPenaltyPercent: Number(document.getElementById('polCancelPct').value),
        minDriverAge: Number(document.getElementById('polMinAge').value),
        unlimitedMileageAvailable: document.getElementById('polUnlimAvail').checked,
        safetyRules: document.getElementById('polSafety').value.trim(),
        fuelPolicyText: document.getElementById('polFuel').value.trim(),
        damagePolicyText: document.getElementById('polDamage').value.trim(),
        cancellationPolicyText: document.getElementById('polCancelText').value.trim(),
        insuranceTerms: document.getElementById('polInsurance').value.trim()
      })
    });
    closeModal('policyModal');
    showToast('Policy updated successfully!', 'success');
    await loadAdminPolicies();
  } catch (err) { showToast(err.message, 'error'); }
}

async function loadAdminInspections() {
  try {
    const list = await apiFetch('/admin/inspections');
    const body = document.getElementById('adminInspectionsBody');
    if (!body) return;
    body.innerHTML = list.length ? list.map((i) => `
      <tr>
        <td><strong>${escapeHtml(i.bookingCode)}</strong></td>
        <td>${escapeHtml(i.vehicleName)}</td>
        <td>${statusBadge(i.inspectionType)}</td>
        <td>${escapeHtml(i.fuelLevel || '—')}${i.batteryPercent != null ? ` / ${i.batteryPercent}%` : ''}</td>
        <td>${i.odometerReading ?? '—'} km</td>
        <td>${statusBadge(i.conditionStatus)}</td>
        <td>${(i.photoUrls || []).length ? i.photoUrls.map((u) => `<a href="${escapeHtml(u)}" target="_blank"><img src="${escapeHtml(u)}" class="thumb-sm" style="display:inline-block;margin-right:4px;"></a>`).join('') : '—'}</td>
        <td>${formatDateTime(i.inspectedAt)}</td>
      </tr>
    `).join('') : '<tr><td colspan="8" class="empty-state">No inspections recorded yet.</td></tr>';
  } catch (err) { showToast(err.message, 'error'); }
}

function openInspectionModal() {
  const sel = document.getElementById('insBookingId');
  if (!adminCache.bookings.length) { showToast('No bookings available.', 'warning'); return; }
  sel.innerHTML = adminCache.bookings.map((b) => `<option value="${b.id}">${escapeHtml(b.bookingCode)} — ${escapeHtml(b.vehicleName)}</option>`).join('');
  document.getElementById('inspectionForm').reset();
  openModal('inspectionModal');
}

async function submitInspection(e) {
  e.preventDefault();
  const fd = new FormData();
  fd.append('bookingId', document.getElementById('insBookingId').value);
  fd.append('inspectionType', document.getElementById('insType').value);
  fd.append('fuelLevel', document.getElementById('insFuel').value);
  const bat = document.getElementById('insBattery').value;
  if (bat !== '') fd.append('batteryPercent', bat);
  const odo = document.getElementById('insOdo').value;
  if (odo !== '') fd.append('odometerReading', odo);
  fd.append('conditionStatus', document.getElementById('insCondition').value);
  fd.append('existingScratches', document.getElementById('insScratches').value.trim());
  fd.append('damageNotes', document.getElementById('insNotes').value.trim());
  Array.from(document.getElementById('insPhotos').files || []).forEach((f) => fd.append('photos', f));
  try {
    await apiFetch('/admin/inspections', { method: 'POST', body: fd });
    closeModal('inspectionModal');
    showToast('Inspection & photos saved!', 'success');
    await loadAdminInspections();
  } catch (err) { showToast(err.message, 'error'); }
}

async function loadAdminIncidentsAndExtensions() {
  try {
    const [incidents, exts] = await Promise.all([apiFetch('/admin/incidents'), apiFetch('/admin/extensions')]);
    const ib = document.getElementById('adminIncidentsBody');
    if (ib) {
      ib.innerHTML = incidents.length ? incidents.map((i) => `
        <tr>
          <td><strong>${escapeHtml(i.bookingCode)}</strong></td>
          <td>${escapeHtml(i.customerName)}<br><small>${escapeHtml(i.vehicleName)}</small></td>
          <td>${escapeHtml(i.reportType)}</td>
          <td>${escapeHtml(i.severity)}</td>
          <td>${formatCurrency(i.repairEstimate)}</td>
          <td style="font-weight:700;color:${Number(i.customerLiability) > 0 ? 'var(--danger)' : 'var(--success)'};">${formatCurrency(i.customerLiability)}</td>
          <td>${statusBadge(i.status)}</td>
          <td><button class="btn btn-outline btn-sm" onclick="reviewIncident(${i.id}, ${i.customerFault}, ${i.insuranceCovered}, ${i.repairEstimate}, ${i.insuranceDeductible})">Review</button></td>
        </tr>`).join('') : '<tr><td colspan="8" class="empty-state">No incidents reported.</td></tr>';
    }
    const eb = document.getElementById('adminExtensionsBody');
    if (eb) {
      eb.innerHTML = exts.length ? exts.map((x) => `
        <tr>
          <td><strong>${escapeHtml(x.bookingCode)}</strong></td>
          <td>${escapeHtml(x.customerName)}<br><small>${escapeHtml(x.vehicleName)}</small></td>
          <td>${formatDateTime(x.currentReturnDatetime)}</td>
          <td>${formatDateTime(x.requestedReturnDatetime)}</td>
          <td>${formatCurrency(x.extraCharge)}</td>
          <td>${statusBadge(x.status)}</td>
          <td>
            ${x.status === 'PENDING' ? `<div class="td-actions">
              <button class="btn btn-success btn-sm" onclick="decideExtension(${x.id}, true)">Approve</button>
              <button class="btn btn-danger btn-sm" onclick="decideExtension(${x.id}, false)">Reject</button>
            </div>` : '—'}
          </td>
        </tr>`).join('') : '<tr><td colspan="7" class="empty-state">No extension requests.</td></tr>';
    }
  } catch (err) { showToast(err.message, 'error'); }
}

async function reviewIncident(id, curFault, curInsured, curEst, curDed) {
  const fault = confirm('Is this damage due to CUSTOMER FAULT?\nClick Cancel for normal mechanical failure (₹0 customer charge).');
  const estStr = prompt('Repair estimate amount (₹):', String(curEst || 0));
  if (estStr === null) return;
  const insured = fault ? confirm('Is this covered by insurance?') : false;
  const dedStr = insured ? (prompt('Insurance deductible cap (₹):', String(curDed || 2000)) || '0') : '0';
  try {
    await apiFetch(`/admin/incidents/${id}`, {
      method: 'PUT',
      body: JSON.stringify({
        status: 'RESOLVED',
        customerFault: fault,
        insuranceCovered: insured,
        repairEstimate: Number(estStr),
        insuranceDeductible: Number(dedStr)
      })
    });
    showToast('Incident updated!', 'success');
    await loadAdminIncidentsAndExtensions();
  } catch (err) { showToast(err.message, 'error'); }
}

async function decideExtension(id, approve) {
  const notes = prompt(approve ? 'Optional approval note:' : 'Reason for rejection:', '');
  if (notes === null) return;
  try {
    await apiFetch(`/admin/extensions/${id}/decide`, { method: 'POST', body: JSON.stringify({ approve, adminNotes: notes }) });
    showToast(approve ? 'Extension approved & booking updated!' : 'Extension rejected.', 'success');
    await Promise.all([loadAdminIncidentsAndExtensions(), loadAdminBookings()]);
  } catch (err) { showToast(err.message, 'error'); }
}

async function refundDeposit(bookingId, depAmt) {
  if (!confirm(`Mark security deposit of ${formatCurrency(depAmt)} as REFUNDED?`)) return;
  try {
    await apiFetch(`/admin/bookings/${bookingId}/deposit-refund`, { method: 'POST', body: JSON.stringify({ status: 'REFUNDED' }) });
    showToast('Security deposit marked as REFUNDED!', 'success');
    await loadAdminBookings();
  } catch (err) { showToast(err.message, 'error'); }
}

async function completeCancelRefund(bookingId) {
  try {
    await apiFetch(`/admin/bookings/${bookingId}/refund-complete`, { method: 'POST' });
    showToast('Cancellation refund marked as REFUNDED!', 'success');
    await loadAdminBookings();
  } catch (err) { showToast(err.message, 'error'); }
}

async function viewAdminInvoice(bookingId) {
  try {
    const inv = await apiFetch(`/admin/bookings/${bookingId}/invoice`);
    document.getElementById('receiptModalBody').innerHTML = renderInvoiceHtml(inv);
    openModal('receiptModal');
  } catch (err) { showToast(err.message, 'error'); }
}

/* ==================== REVIEWS & NOTIFICATIONS LOG ==================== */
async function loadAdminFeedbackAndNotifs() {
  try {
    const [fbList, notifList] = await Promise.all([apiFetch('/admin/feedback'), apiFetch('/admin/notifications')]);
    const fb = document.getElementById('adminFeedbackBody');
    if (fb) {
      fb.innerHTML = fbList.length ? fbList.map((f) => `
        <tr>
          <td><strong>${escapeHtml(f.bookingCode)}</strong></td>
          <td>${escapeHtml(f.customerName)}</td>
          <td>${escapeHtml(f.vehicleName)}</td>
          <td class="star-gold">${'★'.repeat(f.rating)}${'☆'.repeat(5 - f.rating)} (${f.rating}/5)</td>
          <td>${escapeHtml(f.comment || '—')}</td>
          <td>${formatDateTime(f.createdAt)}</td>
          <td><button class="btn btn-danger btn-sm" onclick="deleteFeedback(${f.id})">Delete</button></td>
        </tr>`).join('') : '<tr><td colspan="7" class="empty-state">No feedback submitted yet.</td></tr>';
    }
    const nb = document.getElementById('adminNotifsBody');
    if (nb) {
      nb.innerHTML = notifList.length ? notifList.map((n) => `
        <tr>
          <td><span class="badge badge-neutral">${escapeHtml(n.recipientRole)} #${n.recipientId}</span></td>
          <td><strong>${escapeHtml(n.title)}</strong></td>
          <td>${escapeHtml(n.message)}</td>
          <td>${escapeHtml(n.referenceCode || '—')}</td>
          <td>${escapeHtml(n.notificationType)}</td>
          <td>${formatDateTime(n.createdAt)}</td>
        </tr>`).join('') : '<tr><td colspan="6" class="empty-state">No notifications sent yet.</td></tr>';
    }
  } catch (err) { showToast(err.message, 'error'); }
}

async function deleteFeedback(id) {
  if (!confirm('Delete this customer review?')) return;
  try {
    await apiFetch(`/admin/feedback/${id}`, { method: 'DELETE' });
    showToast('Review deleted.', 'success');
    await loadAdminFeedbackAndNotifs();
  } catch (err) { showToast(err.message, 'error'); }
}

/* ==================== ADMIN ACCOUNTS ==================== */
async function loadAdminAccounts() {
  try {
    const list = await apiFetch('/admin/admins');
    const body = document.getElementById('adminAccountsBody');
    if (!body) return;
    if (!list.length) {
      body.innerHTML = '<tr><td colspan="7" class="empty-state">No admin accounts found.</td></tr>';
      return;
    }
    body.innerHTML = list.map((a) => `
      <tr>
        <td><strong>${escapeHtml(a.fullName)}</strong>${a.id === currentAdminId ? ' <span class="badge badge-info">You</span>' : ''}</td>
        <td><code>${escapeHtml(a.username)}</code></td>
        <td>${escapeHtml(a.email)}</td>
        <td>${escapeHtml(a.phone || '—')}</td>
        <td>${a.active ? statusBadge('AVAILABLE').replace('AVAILABLE', 'ACTIVE') : statusBadge('REJECTED').replace('REJECTED', 'DISABLED')}</td>
        <td>${formatDateTime(a.createdAt)}</td>
        <td>
          ${a.id !== currentAdminId ? `<div class="td-actions">
            <button class="btn btn-outline btn-sm" onclick="toggleAdminActive(${a.id}, ${!a.active})">${a.active ? 'Disable' : 'Enable'}</button>
            <button class="btn btn-danger btn-sm" onclick="deleteAdminAccount(${a.id})">Delete</button>
          </div>` : '<span style="color:var(--text-light);font-size:0.82rem;">Current session</span>'}
        </td>
      </tr>
    `).join('');
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function createNewAdmin(e) {
  e.preventDefault();
  try {
    await apiFetch('/admin/admins', {
      method: 'POST',
      body: JSON.stringify({
        fullName: document.getElementById('caFullName').value.trim(),
        username: document.getElementById('caUsername').value.trim(),
        email: document.getElementById('caEmail').value.trim(),
        phone: document.getElementById('caPhone').value.trim() || null,
        password: document.getElementById('caPassword').value
      })
    });
    document.getElementById('createAdminForm').reset();
    closeModal('createAdminModal');
    showToast('New admin account created and stored in MySQL!', 'success');
    await loadAdminAccounts();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function toggleAdminActive(id, active) {
  try {
    await apiFetch(`/admin/admins/${id}/status`, { method: 'PATCH', body: JSON.stringify({ active }) });
    showToast('Admin status updated.', 'success');
    await loadAdminAccounts();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function deleteAdminAccount(id) {
  if (!confirm('Delete this admin account permanently?')) return;
  try {
    await apiFetch(`/admin/admins/${id}`, { method: 'DELETE' });
    showToast('Admin account deleted.', 'success');
    await loadAdminAccounts();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function changeAdminPassword(e) {
  e.preventDefault();
  const np = document.getElementById('aNewPwd').value;
  if (np !== document.getElementById('aConfPwd').value) {
    showToast('New passwords do not match.', 'error');
    return;
  }
  try {
    await apiFetch('/auth/change-password', {
      method: 'POST',
      body: JSON.stringify({
        currentPassword: document.getElementById('aCurPwd').value,
        newPassword: np
      })
    });
    document.getElementById('adminPwdForm').reset();
    showToast('Admin password updated.', 'success');
  } catch (err) {
    showToast(err.message, 'error');
  }
}
