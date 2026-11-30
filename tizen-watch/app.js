(() => {
  const setup = document.getElementById('setup');
  const messages = document.getElementById('messages');
  const hostInput = document.getElementById('host');
  const items = document.getElementById('items');
  const state = document.getElementById('state');
  let endpoint = '';
  let timer = null;

  function connect() {
    const host = hostInput.value.trim().replace(/^https?:\/\//, '').replace(/\/$/, '');
    if (!host || !/^[a-zA-Z0-9.:-]+$/.test(host)) {
      alert('Enter the phone IP address shown in the Android app.');
      return;
    }
    endpoint = 'http://' + host + ':8765/notifications';
    setup.hidden = true;
    messages.hidden = false;
    poll();
    if (timer) clearInterval(timer);
    timer = setInterval(poll, 4000);
  }

  function poll() {
    const xhr = new XMLHttpRequest();
    xhr.open('GET', endpoint + '?t=' + Date.now(), true);
    xhr.timeout = 3500;
    xhr.onload = () => {
      if (xhr.status !== 200) {
        state.textContent = 'Phone returned HTTP ' + xhr.status;
        return;
      }
      try {
        const data = JSON.parse(xhr.responseText);
        items.innerHTML = '';
        if (!data.length) {
          items.innerHTML = '<p class="empty">No WhatsApp notifications yet.</p>';
        } else {
          data.slice(0, 8).forEach(item => {
            const card = document.createElement('article');
            card.className = 'message';
            const title = document.createElement('b');
            title.textContent = item.title || 'WhatsApp';
            const body = document.createElement('p');
            body.textContent = item.text || '';
            const time = document.createElement('time');
            time.textContent = item.time || '';
            card.append(title, body, time);
            items.appendChild(card);
          });
        }
        state.textContent = 'Connected · refreshes every 4 seconds';
      } catch (_) {
        state.textContent = 'Could not read the phone response.';
      }
    };
    xhr.onerror = xhr.ontimeout = () => { state.textContent = 'Cannot reach phone. Check Wi-Fi and IP.'; };
    xhr.send();
  }

  document.getElementById('connect').addEventListener('click', connect);
  document.getElementById('change').addEventListener('click', () => {
    if (timer) clearInterval(timer);
    messages.hidden = true;
    setup.hidden = false;
  });
})();
