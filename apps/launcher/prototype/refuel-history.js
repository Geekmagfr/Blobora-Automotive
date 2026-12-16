(() => {
  'use strict';

  const storageKey = 'blobora.launcher.refuelHistory.v1';
  const privacyKey = 'blobora.launcher.refuelLocationEnabled.v1';
  const drawer = document.querySelector('#fuel-history');
  if (!drawer) return;

  const form = drawer.querySelector('[data-fuel-form]');
  const list = drawer.querySelector('[data-fuel-entry-list]');
  const empty = drawer.querySelector('[data-fuel-empty]');
  const formTitle = drawer.querySelector('[data-fuel-form-title]');
  const dateFromFilter = drawer.querySelector('[data-fuel-filter-from]');
  const dateToFilter = drawer.querySelector('[data-fuel-filter-to]');
  const vehicleFilter = drawer.querySelector('[data-fuel-filter-vehicle]');
  const energyFilter = drawer.querySelector('[data-fuel-filter-energy]');
  const chart = drawer.querySelector('[data-fuel-chart]');
  const chartEmpty = drawer.querySelector('[data-fuel-chart-empty]');
  const localeText = {
    fr: {
      title: 'Historique des pleins et coûts', intro: 'Suivez les ravitaillements et recharges de votre véhicule.',
      detectionReady: 'La maquette crée une ligne à compléter après une hausse stable du niveau simulé. Aucun bus réel n’est connecté.', fromDate: 'Du', toDate: 'Au', allVehicles: 'Tous', energy: 'Énergie', allEnergies: 'Toutes', fuelOnly: 'Carburants', electricity: 'Électricité', add: 'Ajouter un plein', totalCost: 'Coût total', totalQuantity: 'Quantités enregistrées', averagePrice: 'Prix moyen pondéré', costTrend: 'Évolution des coûts', chartEmpty: 'Aucune opération complète sur cette période.',
      newEntry: 'Nouveau ravitaillement', editEntry: 'Compléter le ravitaillement', cancel: 'Annuler', date: 'Date et heure', vehicle: 'Véhicule', energyType: 'Énergie', quantity: 'Quantité', unitPrice: 'Prix unitaire', total: 'Coût total calculé', odometer: 'Kilométrage', odometerManual: 'Pas de relevé véhicule disponible · saisie manuelle', odometerAuto: 'Prérempli depuis le dernier relevé véhicule', comment: 'Commentaire ou justificatif (facultatif)', saveLocation: 'Enregistrer les coordonnées GPS de cette opération (elles ne seront pas affichées)', locationNote: 'La position est enregistrée uniquement si le navigateur l’autorise. Elle reste stockée dans cette maquette sur cet appareil.', save: 'Enregistrer', update: 'Enregistrer les modifications', history: 'Opérations', emptyTitle: 'Aucun plein enregistré', emptyHint: 'Ajoutez une opération pour commencer votre historique.', prototypeNote: 'Les données de cette maquette restent dans le stockage local du navigateur. Les signaux véhicule réels ne sont pas connectés.',
      detected: 'Plein détecté', detectedHint: 'Une remontée stable du niveau a été détectée. Saisissez le prix pour compléter cette ligne.', detectedStatus: 'Détecté · à compléter', manualStatus: 'À compléter', edit: 'Compléter', modify: 'Modifier', chooseEnergy: 'Choisir une énergie', detectedFuel: 'Carburant détecté', energyNames: { sp95: 'Essence SP95-E10', sp98: 'Essence SP98', diesel: 'Gazole', lpg: 'GPL', cng: 'GNV', hydrogen: 'Hydrogène', electricity: 'Électricité' },
      none: '—', units: { sp95: 'L', sp98: 'L', diesel: 'L', lpg: 'L', cng: 'kg', hydrogen: 'kg', electricity: 'kWh' }
    },
    en: {
      title: 'Refuelling history and costs', intro: 'Track your vehicle refuels and charging sessions.',
      detectionReady: 'The prototype creates an incomplete entry after a stable rise in simulated fuel level. No real vehicle bus is connected.', fromDate: 'From', toDate: 'To', allVehicles: 'All', energy: 'Energy', allEnergies: 'All', fuelOnly: 'Fuel', electricity: 'Electricity', add: 'Add refuel', totalCost: 'Total cost', totalQuantity: 'Recorded quantities', averagePrice: 'Weighted average price', costTrend: 'Cost over time', chartEmpty: 'No complete operations in this period.',
      newEntry: 'New refuel', editEntry: 'Complete refuel details', cancel: 'Cancel', date: 'Date and time', vehicle: 'Vehicle', energyType: 'Energy', quantity: 'Quantity', unitPrice: 'Unit price', total: 'Calculated total', odometer: 'Odometer', odometerManual: 'No vehicle reading available · enter manually', odometerAuto: 'Prefilled from the latest vehicle reading', comment: 'Comment or receipt (optional)', saveLocation: 'Save GPS coordinates for this operation (they will not be displayed)', locationNote: 'Location is saved only if the browser allows it. It remains on this device in this prototype.', save: 'Save', update: 'Save changes', history: 'Operations', emptyTitle: 'No refuels recorded', emptyHint: 'Add an operation to start your history.', prototypeNote: 'This prototype stores entries in browser storage. It is not connected to a real vehicle.',
      detected: 'Refuel detected', detectedHint: 'A stable rise in fuel level was detected. Enter the price to complete this entry.', detectedStatus: 'Detected · incomplete', manualStatus: 'Incomplete', edit: 'Complete', modify: 'Edit', chooseEnergy: 'Choose energy', detectedFuel: 'Fuel detected', energyNames: { sp95: 'Petrol SP95-E10', sp98: 'Petrol SP98', diesel: 'Diesel', lpg: 'LPG', cng: 'CNG', hydrogen: 'Hydrogen', electricity: 'Electricity' },
      none: '—', units: { sp95: 'L', sp98: 'L', diesel: 'L', lpg: 'L', cng: 'kg', hydrogen: 'kg', electricity: 'kWh' }
    }
  };
  let language = document.documentElement.lang === 'en' ? 'en' : 'fr';
  let entries = readEntries();
  let stableFuelLevel = null;
  let pendingRise = null;

  function readEntries() {
    try {
      const saved = JSON.parse(localStorage.getItem(storageKey) || '[]');
      if (!Array.isArray(saved)) return [];
      let migrated = false;
      const imperial = document.body.dataset.unitSystem === 'imperial';
      const valid = saved.filter(entry => entry && typeof entry.id === 'string');
      for (const entry of valid) {
        if (!Number.isFinite(entry.odometerKm) && Number.isFinite(entry.odometer)) {
          entry.odometerKm = imperial ? entry.odometer / 0.621371 : entry.odometer;
          delete entry.odometer;
          migrated = true;
        }
      }
      if (migrated) localStorage.setItem(storageKey, JSON.stringify(valid));
      return valid;
    } catch { return []; }
  }

  function saveEntries() {
    localStorage.setItem(storageKey, JSON.stringify(entries));
    window.dispatchEvent(new CustomEvent('blobora:refuel-history-changed'));
  }
  function currentText() { return localeText[language]; }
  function localDateTime() {
    const now = new Date();
    now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
    return now.toISOString().slice(0, 16);
  }
  function unitFor(energy) { return currentText().units[energy] || 'L'; }
  function displayDistance(kilometres) {
    return document.body.dataset.unitSystem === 'imperial' ? kilometres * 0.621371 : kilometres;
  }
  function distanceUnit() { return document.body.dataset.unitSystem === 'imperial' ? 'mi' : 'km'; }
  function money(value) {
    return new Intl.NumberFormat(language === 'en' ? 'en-GB' : 'fr-FR', { style: 'currency', currency: 'EUR' }).format(value);
  }
  function number(value, digits = 2) {
    return new Intl.NumberFormat(language === 'en' ? 'en-GB' : 'fr-FR', { maximumFractionDigits: digits }).format(value);
  }
  function formatDate(value) {
    const date = new Date(value);
    return Number.isNaN(date.valueOf()) ? '' : new Intl.DateTimeFormat(language === 'en' ? 'en-GB' : 'fr-FR', { dateStyle: 'medium', timeStyle: 'short' }).format(date);
  }
  function localDateKey(value) {
    const date = new Date(value);
    if (Number.isNaN(date.valueOf())) return '';
    date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
    return date.toISOString().slice(0, 10);
  }
  function coordsIfAllowed(requestPermission) {
    if (!navigator.geolocation) return Promise.resolve(null);
    const position = () => new Promise(resolve => {
      navigator.geolocation.getCurrentPosition(
        value => resolve({ latitude: value.coords.latitude, longitude: value.coords.longitude, accuracyMeters: value.coords.accuracy, capturedAt: new Date(value.timestamp).toISOString() }),
        () => resolve(null), { enableHighAccuracy: true, maximumAge: 60000, timeout: 3500 }
      );
    });
    if (requestPermission) return position();
    if (!navigator.permissions?.query) return Promise.resolve(null);
    return navigator.permissions.query({ name: 'geolocation' }).then(permission => permission.state === 'granted' ? position() : null).catch(() => null);
  }
  function selectedVehicle(state = window.bloboraLatestVehicleState) {
    const pack = state?.vehiclePack || window.BLOBORA_VEHICLE_PACK || {};
    const brand = pack.brand || pack.make || pack.marque || pack.vehicle?.brand || '';
    const model = pack.model || pack.modele || pack.vehicle?.model || '';
    return [brand, model].map(part => String(part || '').trim()).filter(Boolean).join(' ') || '';
  }
  function currentOdometer(state = window.bloboraLatestVehicleState) {
    if (!Number.isFinite(state?.odometerKm) || state.odometerKm < 0) return null;
    return state.odometerKm;
  }
  function relabel() {
    language = document.documentElement.lang === 'en' ? 'en' : 'fr';
    const labels = currentText();
    drawer.querySelectorAll('[data-fuel-i18n]').forEach(node => {
      const value = labels[node.dataset.fuelI18n];
      if (typeof value === 'string') node.textContent = value;
    });
    drawer.querySelector('[data-fuel-energy-choice]').textContent = labels.chooseEnergy;
    drawer.querySelectorAll('[data-fuel-energy]').forEach(option => { option.textContent = labels.energyNames[option.dataset.fuelEnergy]; });
    drawer.querySelector('[data-fuel-distance-unit]').textContent = document.body.dataset.unitSystem === 'imperial' ? 'mi' : 'km';
    drawer.querySelector('[data-fuel-price-unit]').textContent = `€/${unitFor(form.elements.energy.value)}`;
    if (form.dataset.editId) formTitle.textContent = labels.editEntry;
    render();
    updateTotalPreview();
  }
  function visibleEntries() {
    const from = dateFromFilter.value;
    const to = dateToFilter.value;
    const vehicle = vehicleFilter.value;
    const energy = energyFilter.value;
    return [...entries].filter(entry => {
      const date = localDateKey(entry.date);
      if (from && date < from) return false;
      if (to && date > to) return false;
      if (vehicle !== 'all' && entry.vehicle !== vehicle) return false;
      if (energy === 'electricity' && entry.energy !== 'electricity') return false;
      if (energy === 'fuel' && entry.energy === 'electricity') return false;
      return true;
    }).sort((a, b) => String(b.date).localeCompare(String(a.date)));
  }
  function render() {
    const labels = currentText();
    const selectedVehicle = vehicleFilter.value;
    const vehicles = [...new Set(entries.map(entry => entry.vehicle).filter(Boolean))].sort((a, b) => a.localeCompare(b, language));
    vehicleFilter.replaceChildren();
    const allVehicles = document.createElement('option'); allVehicles.value = 'all'; allVehicles.textContent = labels.allVehicles; vehicleFilter.append(allVehicles);
    for (const vehicle of vehicles) { const option = document.createElement('option'); option.value = vehicle; option.textContent = vehicle; vehicleFilter.append(option); }
    vehicleFilter.value = vehicles.includes(selectedVehicle) ? selectedVehicle : 'all';
    const shown = visibleEntries();
    list.replaceChildren();
    drawer.querySelector('[data-fuel-entry-count]').textContent = String(shown.length);
    empty.hidden = shown.length > 0;
    const complete = shown.filter(entry => Number.isFinite(entry.quantity) && Number.isFinite(entry.unitPrice));
    const totalCost = complete.reduce((sum, entry) => sum + entry.quantity * entry.unitPrice, 0);
    const aggregates = new Map();
    for (const entry of complete) {
      const unit = unitFor(entry.energy);
      const aggregate = aggregates.get(entry.energy) || { unit, quantity: 0, cost: 0 };
      aggregate.quantity += entry.quantity;
      aggregate.cost += entry.quantity * entry.unitPrice;
      aggregates.set(entry.energy, aggregate);
    }
    drawer.querySelector('[data-fuel-total-cost]').textContent = money(totalCost);
    drawer.querySelector('[data-fuel-total-quantity]').textContent = aggregates.size ? [...aggregates].map(([energy, aggregate]) => `${number(aggregate.quantity)} ${aggregate.unit} · ${labels.energyNames[energy]}`).join(' · ') : labels.none;
    const average = [...aggregates].map(([energy, aggregate]) => `${number(aggregate.cost / aggregate.quantity, 3)} €/${aggregate.unit} · ${labels.energyNames[energy]}`).join(' · ');
    drawer.querySelector('[data-fuel-average-price]').textContent = average || labels.none;
    const now = new Date();
    const latestEntryDate = complete.reduce((latest, entry) => {
      const date = new Date(entry.date);
      return !latest || date > latest ? date : latest;
    }, null);
    const endMonth = dateToFilter.value
      ? new Date(`${dateToFilter.value}T00:00:00`)
      : latestEntryDate && latestEntryDate.getFullYear() < now.getFullYear() || latestEntryDate && latestEntryDate.getFullYear() === now.getFullYear() && latestEntryDate.getMonth() < now.getMonth()
        ? latestEntryDate
        : now;
    const firstMonth = dateFromFilter.value ? new Date(`${dateFromFilter.value}T00:00:00`) : new Date(endMonth.getFullYear(), endMonth.getMonth() - 5, 1);
    const monthCount = Math.min(6, Math.max(1, (endMonth.getFullYear() - firstMonth.getFullYear()) * 12 + endMonth.getMonth() - firstMonth.getMonth() + 1));
    const months = Array.from({ length: monthCount }, (_, index) => new Date(endMonth.getFullYear(), endMonth.getMonth() - monthCount + index + 1, 1));
    const costsByMonth = new Map(months.map(month => [`${month.getFullYear()}-${String(month.getMonth() + 1).padStart(2, '0')}`, 0]));
    for (const entry of complete) {
      const key = localDateKey(entry.date).slice(0, 7);
      if (costsByMonth.has(key)) costsByMonth.set(key, costsByMonth.get(key) + entry.quantity * entry.unitPrice);
    }
    const maxMonthlyCost = Math.max(...costsByMonth.values());
    chart.replaceChildren();
    chart.style.gridTemplateColumns = `repeat(${months.length}, minmax(0, 1fr))`;
    for (const month of months) {
      const key = `${month.getFullYear()}-${String(month.getMonth() + 1).padStart(2, '0')}`;
      const amount = costsByMonth.get(key) || 0;
      const column = document.createElement('div'); column.className = 'fuel-chart-month';
      const wrap = document.createElement('div'); wrap.className = 'fuel-chart-bar-wrap';
      const bar = document.createElement('span'); bar.className = 'fuel-chart-bar'; bar.style.height = `${amount > 0 && maxMonthlyCost > 0 ? Math.max(4, amount / maxMonthlyCost * 70) : 3}px`; bar.title = money(amount); bar.setAttribute('aria-hidden', 'true');
      const monthLabel = document.createElement('small'); monthLabel.textContent = new Intl.DateTimeFormat(language === 'en' ? 'en-GB' : 'fr-FR', { month: 'short' }).format(month);
      wrap.append(bar); column.append(wrap, monthLabel); chart.append(column);
    }
    chart.setAttribute('aria-label', months.map(month => {
      const key = `${month.getFullYear()}-${String(month.getMonth() + 1).padStart(2, '0')}`;
      return `${new Intl.DateTimeFormat(language === 'en' ? 'en-GB' : 'fr-FR', { month: 'long', year: 'numeric' }).format(month)}: ${money(costsByMonth.get(key) || 0)}`;
    }).join('. '));
    chart.hidden = complete.length === 0;
    chartEmpty.hidden = complete.length > 0;
    for (const entry of shown) {
      const completeEntry = Number.isFinite(entry.quantity) && Number.isFinite(entry.unitPrice);
      const card = document.createElement('article');
      card.className = `fuel-entry${completeEntry ? '' : ' fuel-entry--incomplete'}`;
      const main = document.createElement('div'); main.className = 'fuel-entry-main';
      const title = document.createElement('strong'); title.textContent = `${labels.energyNames[entry.energy] || labels.detectedFuel} · ${formatDate(entry.date)}`;
      const meta = document.createElement('small');
      const details = [];
      if (completeEntry) details.push(`${number(entry.quantity)} ${unitFor(entry.energy)} × ${number(entry.unitPrice, 3)} €/${unitFor(entry.energy)}`);
      if (Number.isFinite(entry.odometerKm)) details.push(`${number(displayDistance(entry.odometerKm), 0)} ${distanceUnit()}`);
      if (entry.vehicle) details.push(entry.vehicle);
      main.append(title);
      if (details.length) { meta.textContent = details.join(' · '); main.append(meta); }
      if (!completeEntry) { const status = document.createElement('span'); status.className = 'fuel-entry-status'; status.textContent = entry.detected ? labels.detectedStatus : labels.manualStatus; main.append(status); }
      if (entry.comment) { const comment = document.createElement('small'); comment.textContent = entry.comment; main.append(comment); }
      const price = document.createElement('strong'); price.className = 'fuel-entry-price'; price.textContent = completeEntry ? money(entry.quantity * entry.unitPrice) : labels.none;
      const actions = document.createElement('div'); actions.className = 'fuel-entry-actions';
      const edit = document.createElement('button'); edit.type = 'button'; edit.dataset.fuelEdit = entry.id; edit.textContent = completeEntry ? labels.modify : labels.edit;
      actions.append(edit); card.append(main, price, actions); list.append(card);
    }
  }
  function updateTotalPreview() {
    const quantity = Number(form.elements.quantity.value);
    const price = Number(form.elements.unitPrice.value);
    drawer.querySelector('[data-fuel-form-total]').textContent = quantity > 0 && price >= 0 ? money(quantity * price) : money(0);
  }
  function setEnergyUnits() {
    const unit = unitFor(form.elements.energy.value);
    drawer.querySelector('[data-fuel-unit]').textContent = unit;
    drawer.querySelector('[data-fuel-price-unit]').textContent = `€/${unit}`;
    updateTotalPreview();
  }
  function openForm(entry = null) {
    form.reset();
    form.hidden = false;
    const savedDate = entry?.date ? new Date(entry.date) : null;
    form.elements.date.value = savedDate && !Number.isNaN(savedDate.valueOf())
      ? `${savedDate.getFullYear()}-${String(savedDate.getMonth() + 1).padStart(2, '0')}-${String(savedDate.getDate()).padStart(2, '0')}T${String(savedDate.getHours()).padStart(2, '0')}:${String(savedDate.getMinutes()).padStart(2, '0')}`
      : localDateTime();
    form.elements.vehicle.value = entry?.vehicle || selectedVehicle();
    form.elements.energy.value = entry?.energy || '';
    form.elements.quantity.value = Number.isFinite(entry?.quantity) ? entry.quantity : '';
    form.elements.unitPrice.value = Number.isFinite(entry?.unitPrice) ? entry.unitPrice : '';
    form.elements.comment.value = entry?.comment || '';
    const readingKm = Number.isFinite(entry?.odometerKm) ? entry.odometerKm : currentOdometer();
    const displayedReading = readingKm === null ? null : displayDistance(readingKm);
    form.elements.odometer.value = displayedReading === null ? '' : String(Math.round(displayedReading));
    form.elements.saveLocation.checked = localStorage.getItem(privacyKey) !== 'false';
    form.dataset.editId = entry?.id || '';
    formTitle.textContent = entry ? currentText().editEntry : currentText().newEntry;
    drawer.querySelector('[data-fuel-odometer-note]').textContent = readingKm === null ? currentText().odometerManual : currentText().odometerAuto;
    drawer.querySelector('[data-fuel-save]').textContent = entry ? currentText().update : currentText().save;
    setEnergyUnits();
    form.scrollIntoView({ behavior: 'smooth', block: 'start' });
    form.elements.quantity.focus({ preventScroll: true });
  }
  function closeForm() { form.hidden = true; form.dataset.editId = ''; }
  function notifyDetected() {
    const labels = currentText();
    const alert = document.createElement('button');
    alert.type = 'button'; alert.className = 'dashboard-alert dashboard-alert--cold'; alert.setAttribute('role', 'status');
    alert.innerHTML = `<span class="dashboard-alert__icon" aria-hidden="true">⛽</span><span class="dashboard-alert__copy"><strong>${labels.detected}</strong><small>${labels.detectedHint}</small></span>`;
    const region = document.querySelector('.dashboard-alerts'); region.append(alert);
    const timer = window.setTimeout(() => alert.remove(), 10000);
    alert.addEventListener('click', () => {
      window.clearTimeout(timer); alert.remove();
      document.querySelector('[data-open="fuel-history"]').click();
      window.setTimeout(() => { const entry = entries.find(item => item.detected && !Number.isFinite(item.unitPrice)); if (entry) openForm(entry); }, 0);
    });
  }
  async function addDetectedEntry(state, rise) {
    const detectedAt = new Date().toISOString();
    const entry = {
      id: crypto.randomUUID(), date: detectedAt, vehicle: selectedVehicle(state),
      energy: Object.prototype.hasOwnProperty.call(currentText().energyNames, state.fuelEnergy) ? state.fuelEnergy : '',
      quantity: null, unitPrice: null, odometerKm: Number.isFinite(state.odometerKm) ? state.odometerKm : null,
      odometerSource: Number.isFinite(state.odometerKm) ? state.origin : null,
      comment: '', detected: true, fuelLevelBefore: rise.before, fuelLevelAfter: state.fuelPercent, location: null
    };
    entries.unshift(entry); saveEntries(); render(); notifyDetected();
    const locationAllowed = localStorage.getItem(privacyKey) !== 'false';
    const location = locationAllowed ? await coordsIfAllowed(false) : null;
    if (location) { entry.location = location; saveEntries(); }
  }
  function onVehicleState(state) {
    if (!state || state.origin !== 'SIMULATED' || !Number.isFinite(state.fuelPercent)) return;
    const level = Math.max(0, Math.min(100, state.fuelPercent));
    if (stableFuelLevel === null) { stableFuelLevel = level; return; }
    if (!pendingRise && level - stableFuelLevel >= 5) pendingRise = { before: stableFuelLevel, level, since: Date.now() };
    else if (pendingRise) {
      if (level < pendingRise.before + 4) {
        pendingRise = null;
        stableFuelLevel = level;
      } else if (Math.abs(level - pendingRise.level) > 1) {
        pendingRise.level = level;
        pendingRise.since = Date.now();
      } else if (Date.now() - pendingRise.since >= 1000) {
        const rise = pendingRise; pendingRise = null; stableFuelLevel = level; addDetectedEntry(state, rise);
      }
    } else if (level < stableFuelLevel - 1) stableFuelLevel = level;
  }

  drawer.querySelector('[data-fuel-add]').addEventListener('click', () => openForm());
  drawer.querySelector('[data-fuel-cancel]').addEventListener('click', closeForm);
  drawer.querySelector('.close-button').addEventListener('click', closeForm);
  form.elements.energy.addEventListener('change', setEnergyUnits);
  form.elements.quantity.addEventListener('input', updateTotalPreview);
  form.elements.unitPrice.addEventListener('input', updateTotalPreview);
  dateFromFilter.addEventListener('change', render);
  dateToFilter.addEventListener('change', render);
  vehicleFilter.addEventListener('change', render);
  energyFilter.addEventListener('change', render);
  list.addEventListener('click', event => {
    const edit = event.target.closest('[data-fuel-edit]');
    if (!edit) return;
    const entry = entries.find(item => item.id === edit.dataset.fuelEdit);
    if (entry) openForm(entry);
  });
  form.addEventListener('submit', async event => {
    event.preventDefault();
    const data = new FormData(form);
    const energy = String(data.get('energy'));
    const quantity = Number(data.get('quantity'));
    const unitPrice = Number(data.get('unitPrice'));
    if (!Number.isFinite(quantity) || quantity <= 0 || !Number.isFinite(unitPrice) || unitPrice < 0) return;
    const id = form.dataset.editId || crypto.randomUUID();
    const old = entries.find(entry => entry.id === id);
    const odometerValue = Number(data.get('odometer'));
    const hasOdometer = String(data.get('odometer')).trim() !== '' && Number.isFinite(odometerValue) && odometerValue >= 0;
    const odometerKm = hasOdometer
      ? (document.body.dataset.unitSystem === 'imperial' ? odometerValue / 0.621371 : odometerValue)
      : null;
    const locationEnabled = data.get('saveLocation') === 'on';
    localStorage.setItem(privacyKey, String(locationEnabled));
    const location = locationEnabled ? await coordsIfAllowed(true) : null;
    const entry = {
      id, date: new Date(String(data.get('date'))).toISOString(), vehicle: String(data.get('vehicle') || '').trim(), energy,
      quantity, unitPrice, odometerKm,
      comment: String(data.get('comment') || '').trim(), detected: old?.detected || false,
      fuelLevelBefore: old?.fuelLevelBefore, fuelLevelAfter: old?.fuelLevelAfter,
      odometerSource: old?.odometerSource || (hasOdometer ? 'USER' : null),
      location: locationEnabled ? (location || old?.location || null) : null
    };
    entries = [entry, ...entries.filter(item => item.id !== id)];
    saveEntries(); render(); closeForm();
  });
  window.addEventListener('blobora:vehicle-state', event => onVehicleState(event.detail));
  window.addEventListener('storage', event => { if (event.key === storageKey) { entries = readEntries(); render(); } });
  window.BloboraFuelHistory = { relabel };
  relabel();
})();
