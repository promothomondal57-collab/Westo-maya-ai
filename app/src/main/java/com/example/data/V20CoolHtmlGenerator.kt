package com.example.data

import android.content.Context
import java.io.File

object V20CoolHtmlGenerator {

    private const val CUSTOM_HTML_FILENAME = "v20_cool_custom.html"

    fun loadEffectiveHtml(context: Context, userName: String = "Friend"): String {
        val file = File(context.filesDir, CUSTOM_HTML_FILENAME)
        return if (file.exists() && file.length() > 0) {
            file.readText()
        } else {
            buildSingleFileHtml(userName)
        }
    }

    fun hasCustomOverride(context: Context): Boolean {
        val file = File(context.filesDir, CUSTOM_HTML_FILENAME)
        return file.exists() && file.length() > 0
    }

    fun saveCustomHtml(context: Context, htmlCode: String) {
        val file = File(context.filesDir, CUSTOM_HTML_FILENAME)
        file.writeText(htmlCode)
    }

    fun resetCustomHtml(context: Context) {
        val file = File(context.filesDir, CUSTOM_HTML_FILENAME)
        if (file.exists()) {
            file.delete()
        }
    }

    fun buildSingleFileHtml(userName: String = "Friend"): String {
        val safeName = userName.replace("\"", "").replace("<", "").replace(">", "").ifBlank { "Friend" }
        return """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <title>V20 COOL — MAYA AI</title>
  <script type="module" src="https://unpkg.com/@google/model-viewer/dist/model-viewer.min.js"></script>
  <style>
    :root {
      --bg-void: #06020e;
      --bg-purple: #1c0738;
      --glow: #ff2e93;
      --purple: #a855f7;
      --glass: rgba(255, 255, 255, 0.09);
      --glass-strong: rgba(255, 255, 255, 0.16);
      --border: rgba(255, 255, 255, 0.24);
      --text: #fdf7ff;
      --muted: #cbb6e5;
    }
    body.mood-sad { --glow: #1e6bff; }
    body.mood-angry { --glow: #ff2a4b; }
    * { box-sizing: border-box; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; }
    body {
      margin: 0; min-height: 100vh; display: flex; justify-content: center; align-items: center;
      background: radial-gradient(circle at 50% 18%, var(--bg-purple), var(--bg-void) 72%);
      color: var(--text); overflow-x: hidden;
    }
    .phone {
      width: 100%; max-width: 420px; height: 95vh; max-height: 860px; padding: 16px;
      border-radius: 38px; background: rgba(12, 4, 26, 0.78);
      backdrop-filter: blur(22px); -webkit-backdrop-filter: blur(22px);
      border: 1px solid var(--border);
      box-shadow: 0 0 50px color-mix(in srgb, var(--glow) 42%, transparent);
      display: flex; flex-direction: column; gap: 10px; position: relative; overflow: hidden;
    }
    .topbar { display: flex; justify-content: space-between; align-items: center; }
    .brand {
      font-size: 26px; font-weight: 900; letter-spacing: 2.5px; color: var(--glow);
      text-shadow: 0 0 22px var(--glow);
    }
    .icon-btn {
      width: 44px; height: 44px; border-radius: 15px; border: 1px solid var(--border);
      background: var(--glass); color: #fff; font-size: 18px; cursor: pointer;
      display: grid; place-items: center; transition: 0.2s;
    }
    .icon-btn:active, .icon-btn.active { border-color: var(--glow); box-shadow: 0 0 16px var(--glow); }
    .avatar-stage {
      position: relative; height: 190px; border-radius: 26px;
      background: radial-gradient(circle, color-mix(in srgb, var(--glow) 30%, transparent), rgba(255,255,255,0.03) 70%);
      border: 1px solid color-mix(in srgb, var(--glow) 50%, transparent);
      overflow: hidden;
    }
    model-viewer { width: 100%; height: 100%; --poster-color: transparent; }
    .wave-wrap { display: flex; flex-direction: column; align-items: center; gap: 4px; }
    .wave-bars { display: flex; align-items: center; justify-content: center; gap: 4px; height: 26px; }
    .bar {
      width: 4px; height: 8px; border-radius: 4px; background: var(--glow);
      box-shadow: 0 0 10px var(--glow); transition: height 0.15s ease;
      animation: idlePulse 1.4s ease-in-out infinite;
    }
    .bar:nth-child(2n) { animation-delay: 0.2s; }
    .bar:nth-child(3n) { animation-delay: 0.4s; }
    .wave-wrap.active .bar { animation: talkPulse 0.45s ease-in-out infinite; }
    @keyframes idlePulse { 0%,100% { height: 6px; opacity: 0.55; } 50% { height: 18px; opacity: 1; } }
    @keyframes talkPulse { 0%,100% { height: 8px; } 50% { height: 26px; } }
    .wave-label { font-size: 12px; color: color-mix(in srgb, var(--glow) 85%, #fff); font-weight: 600; }
    .modes, .quick-row { display: grid; grid-template-columns: repeat(3, 1fr); gap: 8px; }
    .glass-btn {
      padding: 10px 6px; border-radius: 16px; border: 1px solid var(--border);
      background: var(--glass); color: #fff; font-weight: 600; font-size: 13px; cursor: pointer;
      transition: 0.2s;
    }
    .glass-btn.active {
      border-color: var(--glow);
      background: linear-gradient(135deg, color-mix(in srgb, var(--glow) 42%, transparent), rgba(168,85,247,0.28));
      box-shadow: 0 0 18px color-mix(in srgb, var(--glow) 65%, transparent);
    }
    .chat { flex: 1; overflow-y: auto; display: flex; flex-direction: column; gap: 8px; padding: 4px 2px; }
    .bubble { max-width: 84%; padding: 11px 14px; border-radius: 20px; font-size: 14px; line-height: 1.42; word-wrap: break-word; }
    .maya { align-self: flex-start; background: var(--glass); border: 1px solid color-mix(in srgb, var(--glow) 40%, var(--border)); }
    .user { align-self: flex-end; background: linear-gradient(135deg, var(--glow), var(--purple)); box-shadow: 0 4px 18px color-mix(in srgb, var(--glow) 40%, transparent); }
    .input-row {
      display: flex; gap: 8px; align-items: center; background: var(--glass);
      border: 1px solid color-mix(in srgb, var(--glow) 45%, var(--border));
      border-radius: 26px; padding: 5px 7px;
    }
    .input-row input { flex: 1; background: transparent; border: none; color: #fff; outline: none; font-size: 14px; padding: 6px; }
    .send-btn {
      background: linear-gradient(135deg, var(--glow), var(--purple)); border: none; color: #fff;
      border-radius: 20px; padding: 10px 15px; font-weight: 700; cursor: pointer;
    }
    .room-overlay {
      position: absolute; inset: 0; background: rgba(9, 3, 20, 0.96); backdrop-filter: blur(24px);
      padding: 18px; display: none; flex-direction: column; gap: 12px; z-index: 20; overflow-y: auto;
    }
    .room-overlay.open { display: flex; }
    .room-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; }
    .room-card {
      padding: 14px; border-radius: 18px; background: var(--glass); border: 1px solid var(--border);
      cursor: pointer; text-align: left; color: #fff;
    }
    .field { width: 100%; padding: 10px; border-radius: 14px; border: 1px solid var(--border); background: rgba(255,255,255,0.06); color: #fff; }
    textarea.field { min-height: 150px; font-family: monospace; font-size: 11px; }
  </style>
</head>
<body>
  <div class="phone">
    <div class="topbar">
      <button class="icon-btn" onclick="openRoom('selfupdate')" title="Self Update HTML">☰</button>
      <div class="brand">MAYA AI</div>
      <button class="icon-btn" onclick="openSettings()" title="8 Settings Rooms">⚙</button>
    </div>

    <div class="avatar-stage">
      <model-viewer id="mayaModel" src="westo.glb" auto-rotate camera-controls shadow-intensity="1" exposure="1.1" alt="MAYA AI 3D Avatar"></model-viewer>
    </div>

    <div class="wave-wrap" id="waveWrap">
      <div class="wave-bars">
        <div class="bar"></div><div class="bar"></div><div class="bar"></div><div class="bar"></div>
        <div class="bar"></div><div class="bar"></div><div class="bar"></div><div class="bar"></div>
      </div>
      <div class="wave-label" id="waveStatus">Listening... I hear you</div>
    </div>

    <div class="modes">
      <button class="glass-btn" onclick="setMode('Calm', this)">Calm</button>
      <button class="glass-btn active" onclick="setMode('Focused', this)">Focused</button>
      <button class="glass-btn" onclick="setMode('Creative', this)">Creative</button>
    </div>

    <div class="chat" id="chatBox"></div>

    <div class="input-row">
      <button class="icon-btn" id="micBtn" onclick="toggleMic()" style="width:38px;height:38px;border-radius:50%;">🎤</button>
      <input id="promptInput" placeholder="Ask MAYA anything..." onkeydown="if(event.key==='Enter')sendMsg()" />
      <button class="send-btn" onclick="sendMsg()">➤</button>
    </div>

    <div class="quick-row">
      <button class="glass-btn" style="font-size:11px" onclick="quickAction('Generate Ideas')">Generate Ideas</button>
      <button class="glass-btn" style="font-size:11px" onclick="quickAction('Summarize')">Summarize</button>
      <button class="glass-btn" style="font-size:11px" onclick="quickAction('Motivate Me')">Motivate Me</button>
    </div>

    <!-- Settings Hub Overlay (8 Full Page Rooms + Self Update) -->
    <div class="room-overlay" id="settingsOverlay">
      <div class="topbar">
        <button class="icon-btn" onclick="closeOverlay()">←</button>
        <div style="font-weight:800;color:var(--glow);">8 SETTINGS ROOMS</div>
        <div style="width:44px"></div>
      </div>
      <div class="room-grid">
        <button class="room-card" onclick="openRoom('character')"><b>1. Character</b><br><small>Hinglish & westo.glb</small></button>
        <button class="room-card" onclick="openRoom('security')"><b>2. Security</b><br><small>PIN Lock & Reset</small></button>
        <button class="room-card" onclick="openRoom('brain')"><b>3. Brain</b><br><small>Mood Glow & Memory</small></button>
        <button class="room-card" onclick="openRoom('wallpaper')"><b>4. Wallpaper</b><br><small>Neon Backdrops</small></button>
        <button class="room-card" onclick="openRoom('voice')"><b>5. Voice</b><br><small>Web Speech Female TTS</small></button>
        <button class="room-card" onclick="openRoom('chat')"><b>6. Chat</b><br><small>History & Clear</small></button>
        <button class="room-card" onclick="openRoom('gemini')"><b>7. Gemini</b><br><small>3 Keys Rotation</small></button>
        <button class="room-card" onclick="openRoom('user')"><b>8. User</b><br><small>Name & Paid License</small></button>
      </div>
      <button class="glass-btn active" onclick="openRoom('selfupdate')">⚡ Self-Update Single HTML Code</button>
    </div>

    <div class="room-overlay" id="roomDetailOverlay">
      <div class="topbar">
        <button class="icon-btn" onclick="openSettings()">←</button>
        <div id="roomTitle" style="font-weight:800;color:var(--glow);">ROOM</div>
        <button class="icon-btn" onclick="closeOverlay()">✕</button>
      </div>
      <div id="roomBody" style="display:flex;flex-direction:column;gap:10px;"></div>
    </div>
  </div>

  <script>
    const state = JSON.parse(localStorage.getItem('maya_v20_state') || 'null') || {
      userName: '$safeName',
      mode: 'Focused',
      mood: 'happy',
      voiceEnabled: true,
      voicePitch: 1.15,
      voiceRate: 1.0,
      keys: ['', '', ''],
      keyIndex: 0,
      licenseKey: '',
      licenseTier: 'FREE',
      history: [
        { sender: 'maya', text: 'Hi $safeName! Ready to brainstorm your project?' },
        { sender: 'user', text: 'Help me plan content for tomorrow' }
      ]
    };

    function saveState() { localStorage.setItem('maya_v20_state', JSON.stringify(state)); }
    function applyMood(mood) {
      state.mood = mood;
      document.body.classList.remove('mood-sad', 'mood-angry');
      if (mood === 'sad') document.body.classList.add('mood-sad');
      if (mood === 'angry') document.body.classList.add('mood-angry');
      saveState();
    }
    applyMood(state.mood);

    function renderChat() {
      const box = document.getElementById('chatBox');
      box.innerHTML = '';
      state.history.forEach(m => {
        const div = document.createElement('div');
        div.className = 'bubble ' + (m.sender === 'user' ? 'user' : 'maya');
        div.textContent = m.text;
        box.appendChild(div);
      });
      box.scrollTop = box.scrollHeight;
    }
    renderChat();

    function setMode(mode, btn) {
      state.mode = mode;
      document.querySelectorAll('.modes .glass-btn').forEach(b => b.classList.remove('active'));
      if (btn) btn.classList.add('active');
      saveState();
    }

    function detectMood(text) {
      const t = text.toLowerCase();
      if (/sad|upset|dukhi|udaas|lonely|tired/.test(t)) return 'sad';
      if (/angry|mad|gussa|hate|annoyed|frustrated/.test(t)) return 'angry';
      if (/happy|yay|mast|cool|awesome|great|love/.test(t)) return 'happy';
      return state.mood;
    }

    // Native Browser Web Speech API: Speech-to-Text Microphone Listener
    let recognition = null;
    let isListening = false;
    function toggleMic() {
      const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
      const micBtn = document.getElementById('micBtn');
      const waveWrap = document.getElementById('waveWrap');
      const waveStatus = document.getElementById('waveStatus');
      const input = document.getElementById('promptInput');

      if (!SR) {
        const fallback = "Web Speech API is not supported in this browser — type your message!";
        waveStatus.textContent = fallback;
        speakMaya("Hey " + state.userName + "! Browser mic support nahi hai, par aap type kar sakte ho — I am AI!");
        return;
      }

      if (isListening && recognition) {
        recognition.stop();
        return;
      }

      window.speechSynthesis && window.speechSynthesis.cancel();
      recognition = new SR();
      recognition.lang = 'en-IN';
      recognition.interimResults = true;
      recognition.continuous = false;

      recognition.onstart = () => {
        isListening = true;
        micBtn.classList.add('active');
        waveWrap.classList.add('active');
        waveStatus.textContent = 'Listening... I hear you';
      };

      recognition.onresult = (event) => {
        let transcript = '';
        let isFinal = false;
        for (let i = event.resultIndex; i < event.results.length; i++) {
          transcript += event.results[i][0].transcript;
          if (event.results[i].isFinal) isFinal = true;
        }
        input.value = transcript.trim();
        if (isFinal && input.value) {
          sendMsg();
        }
      };

      recognition.onerror = (e) => {
        waveStatus.textContent = 'Mic error: ' + e.error;
      };

      recognition.onend = () => {
        isListening = false;
        micBtn.classList.remove('active');
        waveWrap.classList.remove('active');
        waveStatus.textContent = 'Listening... I hear you';
      };

      recognition.start();
    }

    // Native Browser Web Speech API: Female Voice Text-to-Speech Reply
    function speakMaya(text) {
      if (!state.voiceEnabled || !('speechSynthesis' in window)) return;
      window.speechSynthesis.cancel();
      const utter = new SpeechSynthesisUtterance(text);
      const voices = window.speechSynthesis.getVoices();
      const female = voices.find(v => /female|samantha|veena|lekha|heera|raveena|victoria|zira/i.test(v.name))
        || voices.find(v => v.lang && v.lang.startsWith('en'));
      if (female) utter.voice = female;
      utter.lang = 'en-IN';
      utter.pitch = Number(state.voicePitch) || 1.15;
      utter.rate = Number(state.voiceRate) || 1.0;

      const waveWrap = document.getElementById('waveWrap');
      const waveStatus = document.getElementById('waveStatus');
      utter.onstart = () => { waveWrap.classList.add('active'); waveStatus.textContent = 'Maya is speaking...'; };
      utter.onend = () => { waveWrap.classList.remove('active'); waveStatus.textContent = 'Listening... I hear you'; };
      window.speechSynthesis.speak(utter);
    }

    function buildMayaHinglishFallback(userMsg) {
      const m = userMsg.toLowerCase();
      if (m.includes('who are you') || m.includes('kaun')) {
        return "Hey " + state.userName + "! Main MAYA hoon — I am AI, tumhari cool digital dost!";
      }
      if (state.mood === 'sad') {
        return "Aww " + state.userName + ", tension mat lo yaar! I am AI and always here with you — thoda chill karo, sab sort ho jayega.";
      }
      if (state.mood === 'angry') {
        return "Deep breath " + state.userName + "! I am AI, gussa thoda side rakho — chalo milke calm mind se solve karte hain.";
      }
      if (m.includes('idea')) {
        return "Mast idea time, " + state.userName + "! 1) Neon behind-the-scenes reel, 2) Quick Hinglish AI tips, 3) Interactive Q&A. I am AI — ready jab tum ready!";
      }
      if (m.includes('motivat')) {
        return "Sun " + state.userName + ", tu unstoppable hai! Ek chhota step aaj lo, baaki magic khud hoga. I am AI aur mujhe full faith hai!";
      }
      return "Haan bilkul " + state.userName + "! '" + userMsg + "' mast point hai (" + state.mode + " mode). I am AI — chalo aage badhte hain!";
    }

    async function fetchGeminiWith3KeyRotation(userMsg) {
      const validKeys = state.keys.filter(k => k && k.trim().length > 10);
      if (!validKeys.length) return buildMayaHinglishFallback(userMsg);

      for (let attempt = 0; attempt < validKeys.length; attempt++) {
        const idx = (state.keyIndex + attempt) % validKeys.length;
        const apiKey = validKeys[idx].trim();
        try {
          const url = 'https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=' + encodeURIComponent(apiKey);
          const systemPrompt = "You are MAYA AI, a cool, friendly, supportive AI friend. Talk in natural Hinglish + English, keep replies short and fun, remember user name '" + state.userName + "', mode '" + state.mode + "', and always say 'I am AI' when relevant.";
          const res = await fetch(url, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
              contents: [{ role: 'user', parts: [{ text: systemPrompt + "\nUser: " + userMsg }] }]
            })
          });
          if (res.ok) {
            const data = await res.json();
            const reply = data?.candidates?.[0]?.content?.parts?.[0]?.text;
            state.keyIndex = (idx + 1) % validKeys.length;
            saveState();
            if (reply) return reply.trim();
          }
        } catch (_) {}
      }
      return buildMayaHinglishFallback(userMsg);
    }

    async function sendMsg() {
      const inp = document.getElementById('promptInput');
      const text = inp.value.trim();
      if (!text) return;
      inp.value = '';

      applyMood(detectMood(text));
      state.history.push({ sender: 'user', text });
      saveState();
      renderChat();

      document.getElementById('waveStatus').textContent = 'Maya is thinking...';
      const reply = await fetchGeminiWith3KeyRotation(text);
      state.history.push({ sender: 'maya', text: reply });
      saveState();
      renderChat();
      speakMaya(reply);
    }

    function quickAction(label) {
      document.getElementById('promptInput').value = label;
      sendMsg();
    }

    function openSettings() {
      document.getElementById('roomDetailOverlay').classList.remove('open');
      document.getElementById('settingsOverlay').classList.add('open');
    }
    function closeOverlay() {
      document.getElementById('settingsOverlay').classList.remove('open');
      document.getElementById('roomDetailOverlay').classList.remove('open');
    }

    function openRoom(room) {
      document.getElementById('settingsOverlay').classList.remove('open');
      document.getElementById('roomDetailOverlay').classList.add('open');
      const title = document.getElementById('roomTitle');
      const body = document.getElementById('roomBody');
      title.textContent = room.toUpperCase() + ' ROOM';

      if (room === 'brain') {
        body.innerHTML = '<button class="glass-btn" onclick="applyMood(\'happy\')">Happy = Pink Glow</button>' +
          '<button class="glass-btn" onclick="applyMood(\'sad\')">Sad = Dark Blue</button>' +
          '<button class="glass-btn" onclick="applyMood(\'angry\')">Angry = Red Glow</button>';
      } else if (room === 'gemini') {
        body.innerHTML = '<label>Gemini Key 1</label><input class="field" id="k0" value="' + (state.keys[0]||'') + '">' +
          '<label>Gemini Key 2</label><input class="field" id="k1" value="' + (state.keys[1]||'') + '">' +
          '<label>Gemini Key 3</label><input class="field" id="k2" value="' + (state.keys[2]||'') + '">' +
          '<button class="glass-btn active" onclick="state.keys=[k0.value,k1.value,k2.value];saveState();alert(\'3 Keys Saved!\')">Save 3 Keys Rotation</button>';
      } else if (room === 'user') {
        body.innerHTML = '<label>Your Name</label><input class="field" id="uName" value="' + state.userName + '">' +
          '<label>Paid License Key (Try MAYA-PRO-2026)</label><input class="field" id="licKey" value="' + state.licenseKey + '">' +
          '<button class="glass-btn active" onclick="state.userName=uName.value||\'Friend\';state.licenseKey=licKey.value;state.licenseTier=(licKey.value.toUpperCase().startsWith(\'MAYA-\')?\'PRO\':\'FREE\');saveState();alert(\'Saved! Tier: \'+state.licenseTier)">Save Profile & License</button>';
      } else if (room === 'voice') {
        body.innerHTML = '<button class="glass-btn active" onclick="state.voiceEnabled=!state.voiceEnabled;saveState();openRoom(\'voice\')">Female Voice: ' + (state.voiceEnabled?'ON':'OFF') + '</button>' +
          '<button class="glass-btn" onclick="speakMaya(\'Hey \'+state.userName+\'! I am AI, aur meri female voice mast chal rahi hai!\')">Test Female Voice</button>';
      } else if (room === 'chat') {
        body.innerHTML = '<button class="glass-btn" onclick="state.history=[{sender:\'maya\',text:\'Fresh start! I am AI — ready to brainstorm?\'}];saveState();renderChat();closeOverlay();">Clear Chat History</button>';
      } else if (room === 'selfupdate') {
        body.innerHTML = '<p style="font-size:12px;color:var(--muted);margin:0">Paste or edit full single-file HTML below to self-update or download a fresh V20_COOL.html file:</p>' +
          '<textarea class="field" id="selfCodeBox"></textarea>' +
          '<button class="glass-btn active" onclick="applySelfUpdate()">Apply & Reload Single HTML</button>' +
          '<button class="glass-btn" onclick="downloadSelfHtml()">Download Updated V20_COOL.html</button>';
        document.getElementById('selfCodeBox').value = '<!DOCTYPE html>\n' + document.documentElement.outerHTML;
      } else {
        body.innerHTML = '<p style="color:var(--muted)">Active Mode: ' + state.mode + ' | Mood: ' + state.mood + ' | Model: westo.glb</p>';
      }
    }

    function applySelfUpdate() {
      const code = document.getElementById('selfCodeBox').value;
      if (!code || !code.includes('<html')) return alert('Paste valid HTML code first.');
      document.open();
      document.write(code);
      document.close();
    }

    function downloadSelfHtml() {
      const code = document.getElementById('selfCodeBox').value;
      const blob = new Blob([code], { type: 'text/html' });
      const a = document.createElement('a');
      a.href = URL.createObjectURL(blob);
      a.download = 'V20_COOL.html';
      a.click();
    }
  </script>
</body>
</html>
""".trimIndent()
    }
}
