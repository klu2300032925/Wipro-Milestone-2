document.addEventListener('DOMContentLoaded', async () => {
  const user = await initNavbar('');

  const loginForm = document.getElementById('loginForm');
  if (loginForm) {
    if (user) {
      window.location.href = user.role === 'ADMIN' ? '/admin-dashboard.html' : '/customer-dashboard.html';
      return;
    }

    const tabs = document.querySelectorAll('.auth-tab');
    const roleInput = document.getElementById('expectedRole');
    const idLabel = document.getElementById('identifierLabel');
    const idInput = document.getElementById('identifier');
    const regWrap = document.getElementById('registerLinkWrap');
    const adminRegWrap = document.getElementById('adminRegisterLinkWrap');

    tabs.forEach((tab) => {
      tab.addEventListener('click', () => {
        tabs.forEach((t) => t.classList.remove('active'));
        tab.classList.add('active');
        const role = tab.dataset.role;
        roleInput.value = role;
        if (role === 'ADMIN') {
          idLabel.textContent = 'Admin Username or Email';
          idInput.placeholder = 'Enter your admin username or email';
          regWrap.style.display = 'none';
          if (adminRegWrap) adminRegWrap.style.display = 'block';
        } else {
          idLabel.textContent = 'Email Address';
          idInput.placeholder = 'you@example.com';
          regWrap.style.display = 'block';
          if (adminRegWrap) adminRegWrap.style.display = 'none';
        }
      });
    });

    if (getQueryParam('role') === 'admin') {
      document.getElementById('tabAdmin').click();
    }

    loginForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const alertBox = document.getElementById('authAlert');
      const btn = document.getElementById('loginBtn');
      alertBox.innerHTML = '';
      btn.disabled = true;
      btn.textContent = 'Signing in...';

      try {
        const resp = await apiFetch('/auth/login', {
          method: 'POST',
          body: JSON.stringify({
            identifier: idInput.value.trim(),
            password: document.getElementById('password').value,
            expectedRole: roleInput.value
          })
        });
        showToast(`Welcome back, ${resp.fullName}!`, 'success');
        const redirect = getQueryParam('redirect');
        setTimeout(() => {
          if (redirect && redirect.startsWith('/')) {
            window.location.href = redirect;
          } else {
            window.location.href = resp.role === 'ADMIN' ? '/admin-dashboard.html' : '/customer-dashboard.html';
          }
        }, 350);
      } catch (err) {
        alertBox.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
      } finally {
        btn.disabled = false;
        btn.textContent = 'Sign In';
      }
    });
  }

  const registerForm = document.getElementById('registerForm');
  const adminRegisterForm = document.getElementById('adminRegisterForm');
  if (registerForm && adminRegisterForm) {
    const regTabs = document.querySelectorAll('.auth-tab[data-reg-role]');
    const alertBox = document.getElementById('registerAlert');

    regTabs.forEach((tab) => {
      tab.addEventListener('click', () => {
        regTabs.forEach((t) => t.classList.remove('active'));
        tab.classList.add('active');
        alertBox.innerHTML = '';
        if (tab.dataset.regRole === 'ADMIN') {
          registerForm.style.display = 'none';
          adminRegisterForm.style.display = 'block';
        } else {
          adminRegisterForm.style.display = 'none';
          registerForm.style.display = 'block';
        }
      });
    });

    if (getQueryParam('role') === 'admin') {
      const admTab = document.getElementById('regTabAdmin');
      if (admTab) admTab.click();
    }

    adminRegisterForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const btn = document.getElementById('adminRegisterBtn');
      alertBox.innerHTML = '';

      const pwd = document.getElementById('admPassword').value;
      const confirmPwd = document.getElementById('admConfirmPassword').value;
      if (pwd !== confirmPwd) {
        alertBox.innerHTML = '<div class="alert alert-danger">Passwords do not match.</div>';
        return;
      }

      btn.disabled = true;
      btn.textContent = 'Creating admin account...';

      try {
        await apiFetch('/auth/register-admin', {
          method: 'POST',
          body: JSON.stringify({
            fullName: document.getElementById('admFullName').value.trim(),
            username: document.getElementById('admUsername').value.trim(),
            email: document.getElementById('admEmail').value.trim(),
            phone: document.getElementById('admPhone').value.trim() || null,
            password: pwd
          })
        });
        showToast('Admin account saved to MySQL!', 'success');
        setTimeout(() => { window.location.href = '/admin-dashboard.html'; }, 400);
      } catch (err) {
        alertBox.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
      } finally {
        btn.disabled = false;
        btn.textContent = 'Create Admin Account & Open Dashboard';
      }
    });
  }

  if (registerForm) {
    registerForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const alertBox = document.getElementById('registerAlert');
      const btn = document.getElementById('registerBtn');
      alertBox.innerHTML = '';

      const pwd = document.getElementById('regPassword').value;
      const confirmPwd = document.getElementById('confirmPassword').value;
      if (pwd !== confirmPwd) {
        alertBox.innerHTML = '<div class="alert alert-danger">Passwords do not match.</div>';
        return;
      }

      btn.disabled = true;
      btn.textContent = 'Creating account...';

      try {
        await apiFetch('/auth/register', {
          method: 'POST',
          body: JSON.stringify({
            fullName: document.getElementById('fullName').value.trim(),
            email: document.getElementById('email').value.trim(),
            phone: document.getElementById('phone').value.trim(),
            password: pwd,
            address: document.getElementById('address').value.trim() || null,
            dateOfBirth: document.getElementById('dateOfBirth').value || null,
            drivingLicenseNumber: document.getElementById('drivingLicenseNumber').value.trim() || null,
            licenseExpiryDate: document.getElementById('licenseExpiryDate').value || null,
            idProofType: document.getElementById('idProofType').value || null,
            idProofNumber: document.getElementById('idProofNumber').value.trim() || null
          })
        });
        showToast('Account created successfully!', 'success');
        setTimeout(() => { window.location.href = '/customer-dashboard.html'; }, 400);
      } catch (err) {
        alertBox.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
      } finally {
        btn.disabled = false;
        btn.textContent = 'Create Account & Continue';
      }
    });
  }
});
