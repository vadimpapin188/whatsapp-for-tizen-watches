(() => {
  const setup = document.getElementById('setup');
  const messages = document.getElementById('messages');
  const hostInput = document.getElementById('host');
  const items = document.getElementById('items');
  const state = document.getElementById('state');
  const connectButton = document.getElementById('connect');
  let endpoint = '';
  let timer = null;
  let request = null;

  const savedHost = localStorage.getItem('whatsapp-companion-host');
  if (savedHost) hostInput.value = savedHost;

  function showSetup() {
    if (timer) clearInterval(timer);
    if (request) request.abort();
    timer = null;
    request = null;
    messages.hidden = true;
    setup.hidden = false;
  }

  function connect() {
    const host = hostInput.value.trim().replace(/^https?:\\/\\//i, '').replace(/\\/$/, '');
    if (!host || !/^[a-zA-Z0-9.:-]+$/.test(host) || host.includes('/')) {
      alert('Enter the phone IP address shown in the phone app.');
      return;
    }

    localStorage.setItem('whatsapp-companion-host', host);
    endpoint = 'http://' + host + ':8765/notifications';
    setup.hidden = true;
    messages.hidden = false;
    poll();
    if (timer) clearInterval(timer);
    timer = setInterval(poll, 4000);
  }

  function poll() {
    if (request) request.abort();
    request = new XMLHttpRequest();
    request.open('GET', endpoint, true);
    request.timeout = 5000;
    request.onload = () => {
      if (request.status !== 200) {
        state.textContent = 'Phone error: HTTP ' + request.status;
        return;
      }
      try {
        const data = JSON.parse(request.responseText);
        if (!Array.isArray(data)) throw new Error('Unexpected response');
        items.textContent = '';
        if (data.length === 0) {
          const empty = document.createElement('p');
          empty.className = 'empty';
          empty.textContent = 'No WhatsApp notifications yet.';
          items.appendChild(empty);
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
        state.textContent = 'Connected · updates every 4 sec';
      } catch (_) {
        state.textContent = 'Invalid response from phone.';
      }
    };
    request.onerror = () => { state.textContent = 'Phone unreachable. Check Wi-Fi and IP.'; };
    request.ontimeout = () => { state.textContent = 'Phone did not respond in time.'; };
    request.send();
  }

  connectButton.addEventListener('click', connect);
  document.getElementById('change').addEventListener('click', showSetup);
  window.addEventListener('tizenhwkey', event => {
    if (event.keyName === 'back' && !messages.hidden) showSetup();
  });
})();
