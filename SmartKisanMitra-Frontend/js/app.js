const API = window.SMART_KISAN_API_URL || 'http://localhost:8081/api';

function money(value) {
  return '₹' + Number(value || 0).toLocaleString('en-IN', { maximumFractionDigits: 2 });
}

function escapeHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, character => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
  })[character]);
}

async function apiRequest(path, options = {}) {
  const response = await fetch(`${API}${path}`, {
    ...options,
    headers: {
      ...(options.body && !(options.body instanceof FormData) ? { 'Content-Type': 'application/json' } : {}),
      ...options.headers
    }
  });
  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = text;
    }
  }
  if (!response.ok) {
    throw new Error(data?.message || `Request failed (${response.status})`);
  }
  return data;
}

function setMarketStatus(message, isError = false) {
  const status = document.getElementById('marketStatus');
  status.textContent = message;
  status.classList.toggle('error', isError);
}

async function loadCategories() {
  const select = document.getElementById('residueCategory');
  try {
    const categories = await apiRequest('/categories');
    select.innerHTML = '<option value="">No category</option>' + categories
      .map(category => `<option value="${escapeHtml(category.id)}">${escapeHtml(category.name)}</option>`)
      .join('');
  } catch (error) {
    setMarketStatus(`Categories load nahi ho sakin: ${error.message}`, true);
  }
}

function renderResidues(page) {
  const results = document.getElementById('residueResults');
  const residues = Array.isArray(page) ? page : page?.content;
  if (!Array.isArray(residues)) {
    throw new Error('Backend se listings ka response samajh nahi aaya.');
  }
  if (!residues.length) {
    results.innerHTML = '<p>Abhi koi available listing nahi hai.</p>';
    return;
  }
  results.innerHTML = residues.map(residue => `
    <article class="crop-card">
      <span class="badge">${escapeHtml(residue.status || 'AVAILABLE')}</span>
      <h3>${escapeHtml(residue.materialName)}</h3>
      <small>Quantity</small><b>${escapeHtml(residue.quantity)} ${escapeHtml(residue.unit)}</b>
      <small>Price per unit</small><b>${money(residue.pricePerUnit)} / ${escapeHtml(residue.unit)}</b>
      <small>Location</small><b>${escapeHtml(residue.location)}</b>
      <small>Category</small><b>${escapeHtml(residue.category?.name || 'Uncategorized')}</b>
      ${residue.description ? `<p>${escapeHtml(residue.description)}</p>` : ''}
    </article>
  `).join('');
}

async function loadResidues() {
  setMarketStatus('Listings load ho rahi hain...');
  try {
    const page = await apiRequest('/residues?page=0&size=12');
    renderResidues(page);
    setMarketStatus('Marketplace backend se connected hai.');
  } catch (error) {
    document.getElementById('residueResults').innerHTML = '';
    setMarketStatus(`Backend se listings nahi mil sakin: ${error.message}. Spring Boot aur MySQL check karein.`, true);
  }
}

async function createResidue(event) {
  event.preventDefault();
  const categoryId = document.getElementById('residueCategory').value;
  const request = {
    farmerId: Number(document.getElementById('residueFarmerId').value),
    materialName: document.getElementById('residueMaterialName').value.trim(),
    quantity: Number(document.getElementById('residueQuantity').value),
    unit: document.getElementById('residueUnit').value.trim(),
    pricePerUnit: Number(document.getElementById('residuePrice').value),
    location: document.getElementById('residueLocation').value.trim(),
    description: document.getElementById('residueDescription').value.trim() || null,
    categoryId: categoryId ? Number(categoryId) : null
  };

  setMarketStatus('Listing save ho rahi hai...');
  try {
    const created = await apiRequest('/residues', {
      method: 'POST',
      body: JSON.stringify(request)
    });
    document.getElementById('residueForm').reset();
    setMarketStatus(`Listing successfully post hui${created?.id ? ` (ID: ${created.id})` : ''}.`);
    await loadResidues();
  } catch (error) {
    setMarketStatus(`Listing post nahi hui: ${error.message}. Farmer ID valid hona chahiye.`, true);
  }
}

async function registerFarmer(event) {
  event.preventDefault();
  const request = {
    name: document.getElementById('farmerName').value.trim(),
    email: document.getElementById('farmerEmail').value.trim(),
    password: document.getElementById('farmerPassword').value,
    role: 'FARMER'
  };

  setMarketStatus('Farmer account create ho raha hai...');
  try {
    const farmer = await apiRequest('/users', {
      method: 'POST',
      body: JSON.stringify(request)
    });
    if (!farmer?.id) {
      throw new Error('Account bana, lekin backend ne farmer ID return nahi ki.');
    }
    document.getElementById('farmerRegisterForm').reset();
    document.getElementById('residueFarmerId').value = farmer.id;
    setMarketStatus(`Farmer account ban gaya. Aapka Farmer ID ${farmer.id} hai; listing form me ID bhar di gayi hai.`);
  } catch (error) {
    setMarketStatus(`Farmer account create nahi hua: ${error.message}`, true);
  }
}

function calculateProfit() {
  const area = Number(document.getElementById('area').value);
  const yieldPerAcre = Number(document.getElementById('yield').value);
  const estimatedCost = Number(document.getElementById('cost').value);
  const marketPrice = Number(document.getElementById('price').value);
  if (![area, yieldPerAcre, estimatedCost, marketPrice].every(Number.isFinite) ||
      area <= 0 || yieldPerAcre <= 0 || estimatedCost < 0 || marketPrice < 0) {
    alert('Please enter valid positive area/yield and non-negative cost/price.');
    return;
  }
  const production = area * yieldPerAcre;
  const revenue = production * marketPrice;
  const profit = revenue - estimatedCost;
  document.getElementById('profitValue').textContent = money(profit);
  document.getElementById('production').textContent = `${production} Quintal`;
  document.getElementById('revenue').textContent = money(revenue);
  document.getElementById('totalCost').textContent = money(estimatedCost);
  document.getElementById('netProfit').textContent = money(profit);
}

async function getRecommendations() {
  const soil = document.getElementById('soil').value;
  const season = document.getElementById('season').value;
  const status = document.getElementById('advisorStatus');
  const results = document.getElementById('cropResults');
  status.textContent = 'Recommendations load ho rahi hain...';
  status.classList.remove('error');
  try {
    const query = new URLSearchParams({ soilType: soil, season });
    const crops = await apiRequest(`/crop-advisor/recommendations?${query}`);
    if (!Array.isArray(crops) || crops.length === 0) {
      results.innerHTML = '<p>Is soil aur season ke liye recommendation nahi mili.</p>';
    } else {
      results.innerHTML = crops.map((crop, index) => `
        <article class="crop-card">
          <div class="crop-img ${index === 0 ? 'wheat' : index === 1 ? 'potato' : 'mustard'}"></div>
          <span class="badge">${index === 0 ? '✓ Suggested' : '◉ Option'}</span>
          <h3>${escapeHtml(crop.name)}</h3>
          <small>Indicative yield</small><b>${escapeHtml(crop.expectedYieldPerAcre)} per acre</b>
          <small>Approx. crop duration</small><b>${escapeHtml(crop.durationDays)} days</b>
          <small>Sowing window</small><b>${escapeHtml(crop.sowingWindow)}</b>
          <p>${escapeHtml(crop.advisory)}</p>
        </article>
      `).join('');
    }
    status.textContent = 'Soil aur season ke hisaab se general recommendations loaded.';
  } catch (error) {
    status.textContent = `Recommendations load nahi hui: ${error.message}`;
    status.classList.add('error');
  }
}

async function loadMandi() {
  const selects = document.querySelectorAll('#mandi .form-row select');
  const crop = document.getElementById('mandiCrop').value;
  const state = selects[1].value;
  const district = selects[2].value;
  const body = document.getElementById('mandiBody');
  body.innerHTML = '<tr><td colspan="5">Mandi rates load ho rahe hain...</td></tr>';
  try {
    const query = new URLSearchParams({ crop, state, district });
    const response = await apiRequest(`/mandi/rates?${query}`);
    body.innerHTML = response.rates.map(rate => `
      <tr>
        <td>${escapeHtml(rate.mandiName)}</td>
        <td>${money(rate.minimumPrice)}</td>
        <td>${money(rate.maximumPrice)}</td>
        <td>${money(rate.modalPrice)}</td>
        <td class="${rate.trend.startsWith('-') ? 'down' : 'up'}">${escapeHtml(rate.trend)}</td>
      </tr>
    `).join('') || '<tr><td colspan="5">Is crop aur district ke liye rates nahi mile.</td></tr>';
    document.querySelector('#mandi .section-title p').textContent = response.dataNote;
  } catch (error) {
    body.innerHTML = `<tr><td colspan="5">${escapeHtml(error.message)}</td></tr>`;
  }
}

async function loadWeather(showForecast = true) {
  const location = document.getElementById('location').value.split(',')[0].trim();
  const metrics = document.querySelector('#weather .metric-grid');
  metrics.innerHTML = '<div>Weather forecast load ho raha hai...</div>';
  try {
    const query = new URLSearchParams({ location });
    const weather = await apiRequest(`/weather?${query}`);
    const current = weather.current;
    const weatherLabel = escapeHtml(current.condition);
    document.querySelector('#weather .weather-big > div > b').textContent = `📍 ${weather.location}`;
    document.querySelector('#weather .weather-big > div > small').textContent = current.time;
    document.querySelector('#weather .weather-big > strong').textContent = `${current.temperatureC}°C`;
    document.querySelector('#weather .weather-big > span').textContent = `🌤️ ${weatherLabel}`;

    const summary = document.querySelector('.weather-card');
    summary.querySelector('.date').textContent = current.time;
    summary.querySelector('.temp-row strong').textContent = `${current.temperatureC}°C`;
    summary.querySelector('.weather-stats').innerHTML = `
      <span>💧 Humidity <b>${escapeHtml(current.humidityPercent)}%</b></span>
      <span>💨 Wind Speed <b>${escapeHtml(current.windSpeedKmh)} km/h</b></span>
    `;
    const tomorrow = weather.daily[1] || weather.daily[0];
    summary.querySelector('.alert').innerHTML = `🌧 ${escapeHtml(tomorrow.precipitationProbabilityPercent)}% rain chance ${escapeHtml(tomorrow.date)}<br><small>Forecast guidance; check local conditions before field work.</small>`;

    if (showForecast) {
      metrics.innerHTML = weather.daily.map(day => `
        <div><small>${escapeHtml(day.date)}</small><b>${escapeHtml(day.minimumTemperatureC)}°–${escapeHtml(day.maximumTemperatureC)}°C</b><small>${escapeHtml(day.condition)} · Rain ${escapeHtml(day.precipitationProbabilityPercent)}%</small></div>
      `).join('');
    } else {
      metrics.innerHTML = `
        <div>💧<b>${escapeHtml(current.humidityPercent)}%</b><small>Humidity</small></div>
        <div>💨<b>${escapeHtml(current.windSpeedKmh)} km/h</b><small>Wind Speed</small></div>
        <div>◉<b>${escapeHtml(current.pressureHpa)} hPa</b><small>Pressure</small></div>
        <div>🌧<b>${escapeHtml(tomorrow.precipitationProbabilityPercent)}%</b><small>Tomorrow rain chance</small></div>
      `;
    }
  } catch (error) {
    metrics.innerHTML = `<div class="error">${escapeHtml(error.message)}</div>`;
  }
}

function ask(text) {
  document.getElementById('question').value = text;
  sendQuestion();
}

async function sendQuestion() {
  const input = document.getElementById('question');
  const text = input.value.trim();
  if (!text) return;
  const chat = document.getElementById('chat');
  input.value = '';
  const message = document.createElement('div');
  message.className = 'bot';
  message.textContent = `You: ${text}\nKisan AI: jawab taiyar ho raha hai...`;
  chat.append(message);
  chat.scrollTop = chat.scrollHeight;
  try {
    const response = await apiRequest('/assistant/chat', {
      method: 'POST',
      body: JSON.stringify({ question: text })
    });
    message.textContent = `You: ${text}\nKisan AI: ${response.answer}`;
  } catch (error) {
    message.textContent = `You: ${text}\nKisan AI: jawab nahi mil saka - ${error.message}`;
  }
  chat.scrollTop = chat.scrollHeight;
}

async function showFile(input) {
  if (!input.files.length) return;
  const file = input.files[0];
  const diagnosis = document.querySelector('.diagnosis');
  if (!['image/jpeg', 'image/png'].includes(file.type) || file.size > 5 * 1024 * 1024) {
    diagnosis.innerHTML = '<h3>Please choose a JPG or PNG image under 5 MB.</h3>';
    return;
  }
  diagnosis.innerHTML = `<h3>${escapeHtml(file.name)}: visual screening chal rahi hai...</h3>`;
  const form = new FormData();
  form.append('image', file);
  try {
    const result = await apiRequest('/disease-detection/analyze', {
      method: 'POST',
      body: form
    });
    diagnosis.innerHTML = `
      <span class="badge">${escapeHtml(result.symptom)}</span>
      <h3>Visual screening only — confirmed diagnosis nahi</h3>
      <p><b>Observation:</b> ${escapeHtml(result.observations)}</p>
      <p><b>Next steps:</b></p>
      <ul>${result.recommendations.map(item => `<li>${escapeHtml(item)}</li>`).join('')}</ul>
      <small>${escapeHtml(result.disclaimer)}</small>
    `;
  } catch (error) {
    diagnosis.innerHTML = `<h3>Image analyze nahi ho saki</h3><p>${escapeHtml(error.message)}</p>`;
  }
}

function getFarmProfileId() {
  let profileId = localStorage.getItem('smartKisanFarmProfileId');
  if (!profileId) {
    profileId = crypto.randomUUID();
    localStorage.setItem('smartKisanFarmProfileId', profileId);
  }
  return profileId;
}

async function loadFarm() {
  const inputs = document.querySelectorAll('#farm .form-row input, #farm .form-row select');
  try {
    const farm = await apiRequest(`/farms/${getFarmProfileId()}`);
    if (farm.areaAcres != null) inputs[0].value = farm.areaAcres;
    if (farm.soilType) inputs[1].value = farm.soilType;
    if (farm.village) inputs[2].value = farm.village;
    if (farm.state) inputs[3].value = farm.state;
  } catch (error) {
    document.getElementById('farmMsg').textContent = `Farm profile load nahi hui: ${error.message}`;
  }
}

async function saveFarm() {
  const inputs = document.querySelectorAll('#farm .form-row input, #farm .form-row select');
  const message = document.getElementById('farmMsg');
  message.textContent = 'Farm profile save ho rahi hai...';
  try {
    await apiRequest(`/farms/${getFarmProfileId()}`, {
      method: 'PUT',
      body: JSON.stringify({
        areaAcres: Number(inputs[0].value),
        soilType: inputs[1].value,
        village: inputs[2].value.trim(),
        state: inputs[3].value.trim()
      })
    });
    message.textContent = 'Farm profile successfully save ho gayi.';
  } catch (error) {
    message.textContent = `Farm profile save nahi hui: ${error.message}`;
  }
}

document.getElementById('question').addEventListener('keydown', event => {
  if (event.key === 'Enter') sendQuestion();
});
document.getElementById('residueForm').addEventListener('submit', createResidue);
document.getElementById('farmerRegisterForm').addEventListener('submit', registerFarmer);
loadCategories();
loadResidues();
loadMandi();
loadWeather(false);
loadFarm();
