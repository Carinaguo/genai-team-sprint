function fillConvertSelect(select, values, preferred) {
  select.innerHTML = values.map((value) => `<option value="${value}">${value}</option>`).join('');
  if (preferred && values.includes(preferred)) {
    select.value = preferred;
  }
}

function keepConvertPairDifferent(baseSelect, quoteSelect) {
  if (baseSelect.value !== quoteSelect.value) return;
  const next = Array.from(quoteSelect.options)
    .map((option) => option.value)
    .find((value) => value !== baseSelect.value);
  if (next) quoteSelect.value = next;
}

function setConvertStatus(element, message, isError) {
  element.textContent = message;
  element.classList.toggle('err', Boolean(isError));
}

function renderConversion(result) {
  document.getElementById('result-rate').textContent = result.rate;
  document.getElementById('result-converted').textContent = result.converted;
  document.getElementById('result-fee').textContent = result.fee;
  document.getElementById('result-total').textContent = result.total;
  document.getElementById('convert-result').hidden = false;
}

async function requestConversion(base, quote, amount) {
  const response = await fetch('/api/transfers', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ base, quote, amount: Number(amount) })
  });
  if (!response.ok) {
    const payload = await response.json().catch(() => ({}));
    throw new Error(payload.error || `HTTP ${response.status}`);
  }
  return response.json();
}

async function initConvertPage() {
  const form = document.getElementById('convert-form');
  const baseSelect = document.getElementById('convert-base');
  const quoteSelect = document.getElementById('convert-quote');
  const amountInput = document.getElementById('convert-amount');
  const status = document.getElementById('convert-status');
  if (!form || !baseSelect || !quoteSelect || !amountInput || !status) return;

  const submit = async (event) => {
    event.preventDefault();
    try {
      const result = await requestConversion(baseSelect.value, quoteSelect.value, amountInput.value);
      renderConversion(result);
      setConvertStatus(
        status,
        `${result.amount} ${baseSelect.value} -> ${result.converted} ${quoteSelect.value}, fee ${result.fee}, total ${result.total}.`,
        false
      );
    } catch (err) {
      document.getElementById('convert-result').hidden = true;
      setConvertStatus(status, err.message, true);
    }
  };

  try {
    const response = await fetch('/api/rates');
    if (!response.ok) throw new Error(`HTTP ${response.status}`);

    const rates = await response.json();
    if (rates.length === 0) {
      form.querySelector('button').disabled = true;
      baseSelect.disabled = true;
      quoteSelect.disabled = true;
      amountInput.disabled = true;
      setConvertStatus(status, 'No rates are available in the database.', true);
      return;
    }

    const currencies = [...new Set(rates.flatMap((rate) => [rate.base, rate.quote]))].sort();
    fillConvertSelect(baseSelect, currencies, 'EUR');
    fillConvertSelect(quoteSelect, currencies, 'USD');
    keepConvertPairDifferent(baseSelect, quoteSelect);

    baseSelect.addEventListener('change', () => keepConvertPairDifferent(baseSelect, quoteSelect));
    quoteSelect.addEventListener('change', () => keepConvertPairDifferent(quoteSelect, baseSelect));
    form.addEventListener('submit', submit);

    await submit(new Event('submit'));
  } catch (err) {
    form.querySelector('button').disabled = true;
    setConvertStatus(status, `Could not load supported pairs. (${err.message})`, true);
  }
}

initConvertPage();