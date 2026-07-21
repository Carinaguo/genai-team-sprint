function formatDateTime(value) {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return date.toLocaleString();
}

async function loadHistory() {
  const rows = document.getElementById('history-rows');
  const status = document.getElementById('history-status');
  if (!rows || !status) return;

  try {
    const response = await fetch('/api/transfers');
    if (!response.ok) throw new Error(`HTTP ${response.status}`);

    const transfers = await response.json();
    if (transfers.length === 0) {
      rows.innerHTML = '<tr><td colspan="6" class="status">No transfers found.</td></tr>';
      status.textContent = '';
      return;
    }

    rows.innerHTML = transfers.map((t) => `
      <tr>
        <td>${formatDateTime(t.executedAt)}</td>
        <td class="mono">${t.fromAccount}</td>
        <td class="mono">${t.toAccount}</td>
        <td>${t.amount}</td>
        <td class="mono">${t.currency}</td>
        <td>${t.status}</td>
      </tr>`).join('');

    status.textContent = `${transfers.length} transfers loaded (newest first).`;
    status.classList.remove('err');
  } catch (err) {
    rows.innerHTML = '<tr><td colspan="6" class="status err">Could not load transfer history.</td></tr>';
    status.textContent = `Could not load transfer history. (${err.message})`;
    status.classList.add('err');
  }
}

loadHistory();
