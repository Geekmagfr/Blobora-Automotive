(() => {
  'use strict';

  const settingsDialog = document.querySelector('[data-trip-cost-settings-dialog]');
  if (!settingsDialog) return;
  const form = settingsDialog.querySelector('[data-trip-cost-settings-form]');
  const storagePrefix = 'blobora.launcher.tripCost.v1.';
  const historyKey = 'blobora.launcher.refuelHistory.v1';
  let language = document.documentElement.lang === 'en' ? 'en' : 'fr';
  let activeWidgetId = null;
  let lastState = null;

  const labels = {
    fr: {
      settingsTitle: 'Coût du trajet · Options', settingsIntro: 'Le coût reste une estimation quand la consommation réelle n’est pas disponible.',
      averageConsumption: 'Consommation moyenne configurée', currency: 'Devise d’affichage', exchangeRate: 'Taux de conversion (1 € =)', exchangeNote: 'Pour une autre devise, indiquez un taux de conversion à jour. La référence du plein reste en euros.',
      reset: 'Remettre le compteur à zéro', saveSettings: 'Enregistrer', costOptions: 'Options du coût du trajet',
      needsPrice: 'Saisir un prix de plein', needsConsumption: 'Moyenne à configurer', needsRate: 'Taux requis pour', estimate: 'Estimé', measured: 'Mesuré',
      noDistance: 'En attente du véhicule', averageUnits: { sp95: 'L/100 km', sp98: 'L/100 km', diesel: 'L/100 km', lpg: 'L/100 km', cng: 'kg/100 km', hydrogen: 'kg/100 km', electricity: 'kWh/100 km' }
    },
    en: {
      settingsTitle: 'Trip cost · Options', settingsIntro: 'Cost remains an estimate when actual consumption is unavailable.',
      averageConsumption: 'Configured average consumption', currency: 'Display currency', exchangeRate: 'Conversion rate (1 € =)', exchangeNote: 'For another currency, enter a current conversion rate. Refuel prices remain stored in euros.',
      reset: 'Reset this widget counter', saveSettings: 'Save', costOptions: 'Trip cost options',
      needsPrice: 'Enter a refuel price', needsConsumption: 'Set average consumption', needsRate: 'Rate required for', estimate: 'Estimate', measured: 'Measured',
      noDistance: 'Waiting for vehicle', averageUnits: { sp95: 'L/100 km', sp98: 'L/100 km', diesel: 'L/100 km', lpg: 'L/100 km', cng: 'kg/100 km', hydrogen: 'kg/100 km', electricity: 'kWh/100 km' }
    }
  };

  function currentLabels() { return labels[language]; }
  function readConfig(id) {
    try {
      const saved = JSON.parse(localStorage.getItem(storagePrefix + id) || 'null');
      return {
        averageConsumption: Number.isFinite(saved?.averageConsumption) && saved.averageConsumption > 0 ? saved.averageConsumption : null,
        currency: ['EUR', 'USD', 'GBP', 'CHF'].includes(saved?.currency) ? saved.currency : 'EUR',
        exchangeRate: Number.isFinite(saved?.exchangeRate) && saved.exchangeRate > 0 ? saved.exchangeRate : null,
        session: saved?.session && typeof saved.session === 'object' ? saved.session : null
      };
    } catch { return { averageConsumption: null, currency: 'EUR', exchangeRate: null, session: null }; }
  }
  function writeConfig(id, config) {
    try { localStorage.setItem(storagePrefix + id, JSON.stringify(config)); } catch { /* Le widget reste utilisable sans stockage local. */ }
  }
  function refuels() {
    try {
      const saved = JSON.parse(localStorage.getItem(historyKey) || '[]');
      return Array.isArray(saved) ? saved.filter(row => row && Number.isFinite(row.quantity) && Number.isFinite(row.unitPrice) && row.quantity > 0) : [];
    } catch { return []; }
  }
  function vehicleName(state) {
    const pack = state?.vehiclePack || window.BLOBORA_VEHICLE_PACK || {};
    const brand = pack.brand || pack.make || pack.marque || pack.vehicle?.brand || '';
    const model = pack.model || pack.modele || pack.vehicle?.model || '';
    return [brand, model].map(value => String(value || '').trim()).filter(Boolean).join(' ');
  }
  function latestPrice(state) {
    const name = vehicleName(state);
    const rows = refuels().filter(row => (!name || row.vehicle === name) && row.energy).sort((a, b) => String(b.date).localeCompare(String(a.date)));
    const candidateEnergy = state?.fuelEnergy || state?.energyType;
    const exactEnergy = ['sp95', 'sp98', 'diesel', 'lpg', 'cng', 'hydrogen', 'electricity'].includes(candidateEnergy) ? candidateEnergy : null;
    const row = exactEnergy ? rows.find(candidate => candidate.energy === exactEnergy) : rows[0];
    return row ? { unitPrice: row.unitPrice, energy: row.energy, vehicle: row.vehicle, date: row.date } : null;
  }
  function numericSignal(state, keys) {
    for (const key of keys) {
      const value = state?.[key];
      if (Number.isFinite(value) && value >= 0) return value;
      if (value && typeof value === 'object' && Number.isFinite(value.value) && value.value >= 0) return value.value;
    }
    return null;
  }
  function sensorReadings(state) {
    const odometerKm = Number.isFinite(state?.odometerKm) && state.odometerKm >= 0 ? state.odometerKm : null;
    const tripKm = Number.isFinite(state?.tripKm) && state.tripKm >= 0 ? state.tripKm : null;
    const speedKph = Number.isFinite(state?.speedKph) && state.speedKph >= 0 ? state.speedKph : null;
    const instantConsumption = numericSignal(state, ['fuelInstantConsumptionPer100Km', 'instantConsumptionPer100Km']);
    return { odometerKm, tripKm, speedKph, instantConsumption, sampledAt: Date.now() };
  }
  function updateSession(id, config, state) {
    const reading = sensorReadings(state);
    if (!config.session) {
      config.session = { distanceKm: 0, consumedUnits: 0, coveredDistanceKm: 0, lastOdometerKm: reading.odometerKm, lastTripKm: reading.tripKm, lastSpeedKph: reading.speedKph, lastSampledAt: reading.sampledAt, consumptionSource: null };
      writeConfig(id, config);
      return config.session;
    }
    const session = config.session;
    const elapsedMs = reading.sampledAt - (Number.isFinite(session.lastSampledAt) ? session.lastSampledAt : reading.sampledAt);
    let deltaKm = 0;
    if (reading.odometerKm !== null && Number.isFinite(session.lastOdometerKm)) {
      const candidate = reading.odometerKm - session.lastOdometerKm;
      if (candidate > 0 && candidate <= 5) deltaKm = candidate;
    }
    if (deltaKm === 0 && reading.tripKm !== null && Number.isFinite(session.lastTripKm)) {
      const candidate = reading.tripKm - session.lastTripKm;
      if (candidate > 0 && candidate <= 5) deltaKm = candidate;
    }
    if (deltaKm === 0 && reading.speedKph !== null && Number.isFinite(session.lastSpeedKph) && elapsedMs > 0 && elapsedMs <= 5000) {
      deltaKm = ((reading.speedKph + session.lastSpeedKph) / 2) * elapsedMs / 3600000;
    }
    const measuredConsumption = reading.instantConsumption;
    const configuredConsumption = Number.isFinite(config.averageConsumption) ? config.averageConsumption : null;
    const consumptionRate = measuredConsumption !== null ? measuredConsumption : configuredConsumption;
    if (deltaKm > 0 && consumptionRate !== null) {
      session.consumedUnits += consumptionRate * deltaKm / 100;
      session.coveredDistanceKm = (Number.isFinite(session.coveredDistanceKm) ? session.coveredDistanceKm : 0) + deltaKm;
      session.consumptionSource = measuredConsumption !== null ? 'measured' : 'estimate';
    }
    session.distanceKm += deltaKm;
    session.lastOdometerKm = reading.odometerKm;
    session.lastTripKm = reading.tripKm;
    session.lastSpeedKph = reading.speedKph;
    session.lastSampledAt = reading.sampledAt;
    writeConfig(id, config);
    return session;
  }
  function currencyFormat(value, currency) {
    return new Intl.NumberFormat(language === 'en' ? 'en-GB' : 'fr-FR', { style: 'currency', currency, maximumFractionDigits: 2 }).format(value);
  }
  function distanceFormat(km) {
    const imperial = document.body.dataset.unitSystem === 'imperial';
    const value = imperial ? km * 0.621371 : km;
    return `${new Intl.NumberFormat(language === 'en' ? 'en-GB' : 'fr-FR', { maximumFractionDigits: 1 }).format(value)} ${imperial ? 'mi' : 'km'}`;
  }
  function consumptionUnit(energy) { return currentLabels().averageUnits[energy] || 'L/100 km'; }
  function renderWidget(widget, state) {
    const id = widget.dataset.widgetId;
    if (!id) return;
    const config = readConfig(id);
    const price = latestPrice(state);
    const session = updateSession(id, config, state);
    const value = widget.querySelector('[data-trip-cost-value]');
    const status = widget.querySelector('[data-trip-cost-status]');
    const measuredUnits = Number.isFinite(session.consumedUnits) ? session.consumedUnits : 0;
    const uncoveredDistance = Math.max(0, session.distanceKm - (session.coveredDistanceKm || 0));
    const estimatedUnits = config.averageConsumption === null ? 0 : config.averageConsumption * uncoveredDistance / 100;
    const hasConsumption = config.averageConsumption !== null || (session.consumptionSource === 'measured' && uncoveredDistance < 0.001);
    const amount = price && hasConsumption ? (measuredUnits + estimatedUnits) * price.unitPrice : null;
    if (!price) {
      value.textContent = '—'; status.textContent = currentLabels().needsPrice;
    } else if (amount === null) {
      value.textContent = '—'; status.textContent = currentLabels().needsConsumption;
    } else if (config.currency !== 'EUR' && config.exchangeRate === null) {
      value.textContent = currencyFormat(amount, 'EUR'); status.textContent = `${currentLabels().needsRate} ${config.currency} · ${distanceFormat(session.distanceKm)}`;
    } else {
      const rate = config.currency === 'EUR' ? 1 : config.exchangeRate;
      value.textContent = currencyFormat(amount * rate, config.currency);
      const source = session.consumptionSource === 'measured' ? currentLabels().measured : currentLabels().estimate;
      status.textContent = `${distanceFormat(session.distanceKm)} · ${source}`;
    }
  }
  function update(state = lastState) {
    if (!state || state.origin !== 'SIMULATED') return;
    lastState = state;
    document.querySelectorAll('.vehicle-widget[data-widget-type="tripCost"]').forEach(widget => renderWidget(widget, state));
  }
  function relabel() {
    language = document.documentElement.lang === 'en' ? 'en' : 'fr';
    settingsDialog.querySelectorAll('[data-trip-i18n]').forEach(node => { node.textContent = currentLabels()[node.dataset.tripI18n]; });
    document.querySelectorAll('[data-trip-i18n-aria]').forEach(node => { node.setAttribute('aria-label', currentLabels()[node.dataset.tripI18nAria]); });
    if (lastState) update(lastState);
  }
  function resetWidget(id) {
    const config = readConfig(id);
    const reading = lastState ? sensorReadings(lastState) : { odometerKm: null, tripKm: null, speedKph: null, sampledAt: Date.now() };
    config.session = { distanceKm: 0, consumedUnits: 0, coveredDistanceKm: 0, lastOdometerKm: reading.odometerKm, lastTripKm: reading.tripKm, lastSpeedKph: reading.speedKph, lastSampledAt: reading.sampledAt, consumptionSource: null };
    writeConfig(id, config);
    update(lastState);
  }
  document.addEventListener('click', event => {
    const button = event.target.closest('[data-trip-cost-options]');
    if (!button) return;
    activeWidgetId = button.closest('[data-widget-id]')?.dataset.widgetId || null;
    if (!activeWidgetId) return;
    const config = readConfig(activeWidgetId);
    const price = latestPrice(lastState);
    form.elements.averageConsumption.value = config.averageConsumption ?? '';
    form.elements.currency.value = config.currency;
    form.elements.exchangeRate.value = config.exchangeRate ?? (config.currency === 'EUR' ? 1 : '');
    settingsDialog.querySelector('[data-trip-consumption-unit]').textContent = consumptionUnit(price?.energy);
    settingsDialog.showModal();
  });
  form.addEventListener('submit', event => {
    event.preventDefault();
    if (!activeWidgetId) return;
    const previous = readConfig(activeWidgetId);
    const average = Number(form.elements.averageConsumption.value);
    const rate = Number(form.elements.exchangeRate.value);
    const config = {
      ...previous,
      averageConsumption: Number.isFinite(average) && average > 0 ? average : null,
      currency: ['EUR', 'USD', 'GBP', 'CHF'].includes(form.elements.currency.value) ? form.elements.currency.value : 'EUR',
      exchangeRate: Number.isFinite(rate) && rate > 0 ? rate : null
    };
    writeConfig(activeWidgetId, config);
    settingsDialog.close('save');
    update(lastState);
  });
  form.querySelector('[data-trip-cost-reset]').addEventListener('click', () => { if (activeWidgetId) resetWidget(activeWidgetId); });
  form.elements.currency.addEventListener('change', () => {
    if (form.elements.currency.value === 'EUR') form.elements.exchangeRate.value = '1';
    else if (Number(form.elements.exchangeRate.value) === 1) form.elements.exchangeRate.value = '';
  });
  window.addEventListener('blobora:vehicle-state', event => update(event.detail));
  window.addEventListener('blobora:refuel-history-changed', () => update(lastState));
  window.addEventListener('storage', event => { if (event.key === historyKey) update(lastState); });
  window.BloboraTripCost = { update, relabel };
  relabel();
})();
