// Single-pair lookup on the welcome page: fetch available currencies, then query one pair.

function fillSelect(select, values, preferred) {
  select.innerHTML = values.map((v) => `<option value="${v}">${v}</option>`).join('');
  if (preferred && values.includes(preferred)) {
    select.value = preferred;
  }
}

function keepDifferent(baseSelect, quoteSelect) {
  if (baseSelect.value !== quoteSelect.value) return;
  const options = Array.from(quoteSelect.options).map((o) => o.value);
  const next = options.find((v) => v !== baseSelect.value);
  if (next) quoteSelect.value = next;
}

async function initPairLookup() {
  const baseSelect = document.getElementById('lookup-base');
  const quoteSelect = document.getElementById('lookup-quote');
  const lookupBtn = document.getElementById('lookup-btn');
  const result = document.getElementById('lookup-result');
  if (!baseSelect || !quoteSelect || !lookupBtn || !result) return;

  const setError = (message) => {
    result.textContent = message;
    result.classList.add('err');
  };

  const setInfo = (message) => {
    result.textContent = message;
    result.classList.remove('err');
  };

  const lookup = async () => {
    const base = baseSelect.value;
    const quote = quoteSelect.value;

    try {
      const response = await fetch(`/api/rates/${encodeURIComponent(base)}/${encodeURIComponent(quote)}`);
      if (!response.ok) {
        let error = `Could not find rate for ${base}/${quote}.`;
        try {
          const payload = await response.json();
          if (payload && payload.error) error = payload.error;
        } catch {
          // Ignore parse failure and keep fallback message.
        }
        setError(error);
        return;
      }

      const rate = await response.json();
      setInfo(`${rate.base}/${rate.quote} = ${rate.rate} (date ${rate.rateDate})`);
    } catch (err) {
      setError(`Could not load pair rate. (${err.message})`);
    }
  };

  try {
    const response = await fetch('/api/rates');
    if (!response.ok) throw new Error(`HTTP ${response.status}`);

    const rates = await response.json();
    if (rates.length === 0) {
      setError('No rates are available in the database.');
      baseSelect.disabled = true;
      quoteSelect.disabled = true;
      lookupBtn.disabled = true;
      return;
    }

    const currencies = [...new Set(rates.flatMap((r) => [r.base, r.quote]))].sort();
    fillSelect(baseSelect, currencies, 'EUR');
    fillSelect(quoteSelect, currencies, 'USD');
    keepDifferent(baseSelect, quoteSelect);

    baseSelect.addEventListener('change', () => keepDifferent(baseSelect, quoteSelect));
    quoteSelect.addEventListener('change', () => keepDifferent(quoteSelect, baseSelect));
    lookupBtn.addEventListener('click', lookup);

    await lookup();
  } catch (err) {
    setError(`Could not load currencies for pair lookup. (${err.message})`);
  }
}

initPairLookup();
