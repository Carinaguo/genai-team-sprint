// Rates feature — READ-only: GET /api/rates and render the home page table.
// Same fetch/render pattern as com.fx.sample's currencies.js.

async function loadRates() {
  const rows = document.getElementById('rate-rows');
  const status = document.getElementById('rate-status');
  if (!rows) return; // page without the rates table

  try {
    const res = await fetch('/api/rates');
    if (!res.ok) throw new Error('HTTP ' + res.status);
    const rates = await res.json();

    if (rates.length === 0) {
      rows.innerHTML = '<tr><td colspan="4" class="status">No rates found.</td></tr>';
      status.textContent = '';
      return;
    }

    rows.innerHTML = rates.map(r => `
      <tr>
        <td class="mono">${r.base}</td>
        <td class="mono">${r.quote}</td>
        <td>${r.rate}</td>
        <td>${r.rateDate}</td>
      </tr>`).join('');
    status.textContent = `${rates.length} pairs loaded from the database.`;
    status.classList.remove('err');
  } catch (err) {
    rows.innerHTML = '<tr><td colspan="4" class="status err">Could not load rates.</td></tr>';
    status.textContent = 'Is the app running and the database seeded? Try /api/health/db. (' + err.message + ')';
    status.classList.add('err');
  }
}

loadRates();
