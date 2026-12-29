document.addEventListener('DOMContentLoaded', async () => {
  await initNavbar('policies');
  const matrixBody = document.getElementById('policyMatrixBody');
  const cardsEl = document.getElementById('categoryPoliciesCards');

  try {
    const policies = await apiFetch('/policies');
    matrixBody.innerHTML = policies.map((p) => `
      <tr style="border-top:1px solid var(--border);">
        <td style="padding:11px 12px;font-weight:700;">${escapeHtml(p.categoryName)}</td>
        <td style="padding:11px 12px;color:var(--primary);font-weight:700;">${formatCurrency(p.securityDeposit)}</td>
        <td style="padding:11px 12px;">${p.dailyKmLimit > 0 ? `${p.dailyKmLimit} km/day` : 'Unlimited'}</td>
        <td style="padding:11px 12px;">${formatCurrency(p.extraKmRate)}/km</td>
        <td style="padding:11px 12px;">${p.unlimitedMileageAvailable ? `${formatCurrency(p.unlimitedMileageDailyFee)}/day` : 'N/A'}</td>
        <td style="padding:11px 12px;">${formatCurrency(p.lateFeePerHour)}/hr</td>
        <td style="padding:11px 12px;">${p.freeCancelHoursBefore} hrs (${p.cancelPenaltyPercent}% late)</td>
        <td style="padding:11px 12px;">${p.minDriverAge}+ yrs</td>
      </tr>
    `).join('');

    cardsEl.innerHTML = policies.map((p) => `
      <article class="card">
        <div class="card-body">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;margin-bottom:10px;">
            <h3 style="margin:0;font-size:1.15rem;">${escapeHtml(p.categoryName)}</h3>
            <span class="badge badge-info">Deposit: ${formatCurrency(p.securityDeposit)}</span>
          </div>
          <div style="font-size:0.86rem;display:flex;flex-direction:column;gap:8px;color:var(--text-muted);">
            <div><strong style="color:var(--text);">Fuel / EV Policy:</strong> ${escapeHtml(p.fuelPolicyText)}</div>
            <div><strong style="color:var(--text);">Damage &amp; Inspection:</strong> ${escapeHtml(p.damagePolicyText)}</div>
            <div><strong style="color:var(--text);">Safety &amp; Eligibility:</strong> ${escapeHtml(p.safetyRules)} ${escapeHtml(p.drivingRulesText)}</div>
            <div><strong style="color:var(--text);">Cancellation:</strong> ${escapeHtml(p.cancellationPolicyText)}</div>
            <div><strong style="color:var(--text);">Breakdown Support:</strong> ${escapeHtml(p.breakdownPolicyText)}</div>
            <div><strong style="color:var(--text);">Insurance Terms:</strong> ${escapeHtml(p.insuranceTerms)}</div>
          </div>
          <div style="margin-top:14px;">
            <a href="/vehicles.html?categoryId=${encodeURIComponent(p.categoryId)}" class="btn btn-outline btn-sm">Browse ${escapeHtml(p.categoryName)} &rarr;</a>
          </div>
        </div>
      </article>
    `).join('');
  } catch (err) {
    cardsEl.innerHTML = `<div class="alert alert-danger">${escapeHtml(err.message)}</div>`;
  }
});
