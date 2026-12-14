// Focus as a real Windows app. The window can turn itself into a small
// always-on-top mini window in the top-right corner (like Windows Clock) and back.
const { app, BrowserWindow, ipcMain, screen, nativeTheme, Menu, Tray, Notification, shell, nativeImage, net } = require('electron');
const path = require('path');
const fs = require('fs');

const gotLock = app.requestSingleInstanceLock();
if (!gotLock) { app.quit(); }
app.setAppUserModelId('Focus');

let win = null;
let saved = null; // the big window's size and state while mini mode is on
let sit = null;     // the running sit, as told by the page: { endAt, planned, label, over }
let tray = null, endTimer = null, quitting = false, island = null, checkTimer = null, hiddenRun = false;
const ICON = path.join(__dirname, 'still.ico');
const LOG = path.join(path.dirname(process.execPath), '..', 'focus-log.txt');
function log(...a) {
  try {
    const line = a.map(x => x instanceof Error ? (x.stack || x.message) : typeof x === 'object' ? JSON.stringify(x) : String(x)).join(' ');
    fs.appendFileSync(LOG, new Date().toLocaleString() + '  ' + line + '\n');
  } catch (e) {}
}
process.on('uncaughtException', e => log('ERROR', e));
log('Focus started (pill version 4)');
if (!gotLock) log('another Focus is already running: handing over to it');
// remember this version's files: if they change on disk (an update), the next click on the icon restarts Focus with the new version
const CODE_FILES = ['main.js', 'preload.js', 'island-preload.js'].map(f => path.join(__dirname, f));
const codeStamp = () => CODE_FILES.map(f => { try { return fs.statSync(f).mtimeMs; } catch (e) { return 0; } }).join(',');
const startStamp = codeStamp();
const MINI_W = 340, MINI_H = 300;
const wait = ms => new Promise(r => setTimeout(r, ms));

// Focus loads the online version, so the laptop updates itself like the phone (the page keeps working offline from its
// own cache after the first visit). Only if it has never been reachable does it fall back to the copy inside this folder.
const SITE = 'https://abuelgasimmohamedsaeed.github.io/Focus/';
const MOVED = path.join(app.getPath('userData'), 'progress-moved-online.txt');
async function loadApp() {
  try {
    await win.loadURL(SITE);
  } catch (e) {
    log('online version unreachable, using the copy on this laptop:', e.message);
    if (win) win.loadFile(path.join(__dirname, 'still.html')).catch(() => {});
    return;
  }
  if (fs.existsSync(MOVED)) return;
  // the first time online: bring over the progress the offline copy kept on this laptop
  try {
    const reader = new BrowserWindow({ show: false, webPreferences: { contextIsolation: true, sandbox: true } });
    await reader.loadFile(path.join(__dirname, 'blank.html'));
    const old = await reader.webContents.executeJavaScript("localStorage.getItem('still.v1')");
    reader.destroy();
    if (old && win) {
      const now = await win.webContents.executeJavaScript("localStorage.getItem('still.v1')");
      const count = j => { try { const o = JSON.parse(j); return (o.sessions || []).length + ((o.dhikr && o.dhikr.log) || []).length; } catch (e) { return 0; } };
      if (!now || count(now) < count(old)) {
        log('moving this laptop\'s progress to the online version');
        await win.webContents.executeJavaScript("localStorage.setItem('still.v1', " + JSON.stringify(old) + "); location.reload(); true");
      }
    }
    fs.writeFileSync(MOVED, new Date().toISOString());
  } catch (e) { log('moving progress failed', e); }
}

function createWindow() {
  nativeTheme.themeSource = 'dark';      // dark title bar to match the app
  Menu.setApplicationMenu(null);         // no File/Edit menu bar
  win = new BrowserWindow({
    width: 1200, height: 820, minWidth: 320, minHeight: 260,
    title: 'Focus', backgroundColor: '#09090b', show: false,
    icon: path.join(__dirname, 'still.ico'),
    webPreferences: {
      preload: path.join(__dirname, 'preload.js'),
      contextIsolation: true, sandbox: true,
      backgroundThrottling: false,                 // timers and bells keep running when hidden
      autoplayPolicy: 'no-user-gesture-required'   // the end bell can always play
    }
  });
  win.once('ready-to-show', () => { if (hiddenRun) return; win.maximize(); win.show(); }); // hiddenRun: opened unseen only to stop a sit nobody answered
  win.webContents.on('preload-error', (_e, p, err) => log('preload error', p, err));
  win.webContents.on('console-message', (_e, level, msg) => { if (level >= 2) log('app says:', msg); });
  loadApp();
  // links to other sites open in the normal browser, never inside Focus (the Focus window has the laptop bridge)
  win.webContents.setWindowOpenHandler(({ url }) => { if (/^https:\/\//.test(url)) shell.openExternal(url).catch(() => {}); return { action: 'deny' }; });
  win.webContents.on('will-navigate', (e, url) => { if (!url.startsWith(SITE) && !url.startsWith('file:')) { e.preventDefault(); if (/^https:\/\//.test(url)) shell.openExternal(url).catch(() => {}); } });
  // if the page's engine crashes or runs out of memory, open Focus again instead of leaving a blank window
  win.webContents.on('render-process-gone', (_e, d) => { log('page crashed', d && d.reason); if (d && d.reason !== 'clean-exit' && win && !win.isDestroyed()) setTimeout(() => { if (win && !win.isDestroyed()) loadApp(); }, 500); });
  // closing during a sit: shut the window down completely and keep only the tray + one timer (lightest on battery)
  win.on('close', e => {
    log('window closing; sit running:', !!sit);
    if (quitting || !sit) return;
    e.preventDefault();
    showTray();
    win.destroy();
  });
  win.on('closed', () => { win = null; saved = null; updateIsland(); });
  ['focus', 'blur', 'minimize', 'restore', 'show', 'hide'].forEach(ev => win.on(ev, () => setTimeout(updateIsland, 50)));
}

// ---- the pill: a phone-style live timer at the top of the screen while a sit runs and Focus isn't in front
const ISLAND_W = 380, ISLAND_H = 60;
let islandDismissed = '';  // the sit whose pill you closed with the cross
const PREFS = path.join(app.getPath('userData'), 'pill.json');
let islandCollapsed = false;
try { islandCollapsed = !!JSON.parse(fs.readFileSync(PREFS, 'utf8')).collapsed; } catch (e) {}
const sitKey = () => sit ? String(sit.endAt - sit.planned * 60000) : ''; // stays the same when you add or remove 5 minutes
const islandMsg = () => Object.assign({}, sit, { collapsed: islandCollapsed });
function islandWanted() {
  if (!sit || saved) return false;                 // no sit, or Focus is already a mini window on top
  if (islandDismissed && islandDismissed === sitKey()) return false; // you closed it for this sit
  if (!win) return true;                           // Focus closed: show it
  return !(win.isVisible() && !win.isMinimized() && win.isFocused());
}
function ensureIsland() {
  if (island) return island;
  const wa = screen.getPrimaryDisplay().workArea;
  log('creating pill at top of screen', wa);
  island = new BrowserWindow({
    x: Math.round(wa.x + (wa.width - ISLAND_W) / 2), y: wa.y + 4, width: ISLAND_W, height: ISLAND_H,
    frame: false, transparent: true, resizable: false, movable: false, minimizable: false, maximizable: false,
    fullscreenable: false, skipTaskbar: true, focusable: true, hasShadow: false, show: false,
    alwaysOnTop: true, backgroundColor: '#00000000',
    webPreferences: { preload: path.join(__dirname, 'island-preload.js'), contextIsolation: true, sandbox: true }
  });
  island.webContents.on('did-finish-load', () => { log('pill loaded'); if (island && sit) island.webContents.send('island:state', islandMsg()); updateIsland(); });
  island.webContents.on('did-fail-load', (_e, code, desc) => log('pill failed to load', code, desc));
  island.webContents.on('render-process-gone', (_e, d) => log('pill crashed', d));
  island.webContents.on('console-message', (_e, level, msg) => log('pill says:', msg));
  island.on('closed', () => { island = null; });
  try { island.setIgnoreMouseEvents(true, { forward: true }); } catch (e) { log('click-through error', e); }
  island.loadFile(path.join(__dirname, 'island.html')).catch(e => log('pill loadFile error', e));
  try { island.setAlwaysOnTop(true, 'screen-saver'); } catch (e) { log('setAlwaysOnTop error', e); }
  return island;
}
function updateIsland() {
  try {
    if (!sit) { if (island) { island.destroy(); island = null; log('pill removed'); } return; }
    if (!islandWanted()) { if (island && island.isVisible()) { island.hide(); log('pill hidden (Focus in front)'); } return; }
    const isl = ensureIsland();
    if (!isl.webContents.isLoading()) {
      isl.webContents.send('island:state', islandMsg());
      if (!isl.isVisible()) { isl.showInactive(); log('pill shown'); }
    }
  } catch (e) { log('updateIsland error', e); }
}
ipcMain.on('island:open', () => openWindow());
ipcMain.on('island:close', () => { islandDismissed = sitKey(); log('pill closed for this sit'); updateIsland(); });
ipcMain.on('island:collapse', (_e, on) => {
  islandCollapsed = !!on; log('pill', on ? 'shows only the line' : 'shows the full timer');
  try { fs.writeFileSync(PREFS, JSON.stringify({ collapsed: islandCollapsed })); } catch (e) {}
});
ipcMain.on('island:mouse', (_e, over) => { try { if (island) island.setIgnoreMouseEvents(!over, { forward: true }); } catch (e) {} });

function openWindow() {
  if (win) { hiddenRun = false; if (win.isMinimized()) win.restore(); if (!win.isVisible()) win.maximize(); win.show(); win.focus(); return; }
  createWindow();
}

// ---- tray (only while a sit runs with the window closed)
const clock = t => new Date(t).toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' });
function trayText() {
  if (!sit) return 'Focus';
  return 'Focus \u00b7 ' + (sit.label ? sit.label + ' \u00b7 ' : '') + (sit.over ? 'time is up, extra time counting' : 'ends at ' + clock(sit.endAt));
}
function showTray() {
  if (!tray) {
    tray = new Tray(nativeImage.createFromPath(ICON));
    tray.on('click', openWindow);
    tray.setContextMenu(Menu.buildFromTemplate([
      { label: 'Open Focus', click: openWindow },
      { type: 'separator' },
      { label: 'Quit (the sit stays saved)', click: () => { quitting = true; app.quit(); } }
    ]));
  }
  tray.setToolTip(trayText());
}
function hideTray() { if (tray) { tray.destroy(); tray = null; } }

// ---- one timer for the end of the sit, then a Windows notification
function scheduleEnd() {
  clearTimeout(endTimer); endTimer = null;
  if (!sit || sit.over || sit.open) return; // a count-up has no "time's up": its checks end it (scheduleCheck)
  const ms = sit.endAt - Date.now();
  if (ms <= 0) return;
  endTimer = setTimeout(onEnd, Math.min(ms, 2147483000));
}
function onEnd() {
  log('time is up');
  if (!sit) return;
  sit.over = true; sit.ok = 0;
  scheduleCheck(); // the extra time is checked from now on
  if (tray) tray.setToolTip(trayText());
  updateIsland();
  const open = win && win.isVisible() && win.isFocused();
  if (open || !Notification.isSupported()) return; // the open app rings its own bell
  const n = new Notification({
    title: 'Time\u2019s up' + (sit.label ? ' \u00b7 ' + sit.label : ''),
    body: sit.planned + ' min done. Extra time counts every 5 min until you press Done.',
    icon: ICON, silent: false
  });
  n.on('click', openWindow);
  n.show();
}
// ---- "Still focusing?" with Focus closed or behind other windows: every 30 minutes of a count-up (up to 3 hours) and of the
// extra time after a goal, the same rule as the page. No Yes within 5 minutes: Focus opens unseen, the page stops the sit
// at the last Yes (and tells your other devices), then closes again. If the laptop slept through it, this runs on waking.
const CHECK = 30 * 60000, GRACE = 5 * 60000, CAP = 180 * 60000;
const ciBase = s => s.open ? s.startAt : s.endAt;
const ciDue = s => ciBase(s) + Math.min((s.ok || 0) + CHECK, s.open ? CAP : Infinity);
const inFront = () => win && win.isVisible() && win.isFocused() && !hiddenRun;
function scheduleCheck() {
  clearTimeout(checkTimer); checkTimer = null;
  if (!sit || !(sit.open || sit.over) || typeof sit.startAt !== 'number' || sit.stopped) return;
  const due = ciDue(sit), now = Date.now();
  if (now < due) checkTimer = setTimeout(onCheck, Math.min(due - now, 2147483000));
  else if (now < due + GRACE) { onCheck(); }
  else onStopped();
}
function onCheck() {
  if (!sit) return;
  const due = ciDue(sit), left = due + GRACE - Date.now();
  if (left <= 0) return onStopped();
  log('check: still focusing?');
  checkTimer = setTimeout(onStopped, left);
  if (inFront() || !Notification.isSupported()) return; // Focus is in front: its own card asks
  const n = new Notification({
    title: sit.open && (sit.ok || 0) + CHECK >= CAP ? '3 hours. Still here?' : 'Still focusing?' + (sit.label ? ' \u00b7 ' + sit.label : ''),
    body: 'Click to open Focus and press Yes within 5 minutes, or the sit stops at your last Yes.',
    icon: ICON, silent: false, timeoutType: 'never'
  });
  n.on('click', openWindow);
  n.show();
}
function onStopped() {
  if (!sit) return;
  log('check: no answer, the sit stops at the last Yes');
  sit.stopped = true;
  if (tray) tray.setToolTip('Focus \u00b7 stopping: no answer to "Still focusing?"');
  if (!win) { hiddenRun = true; createWindow(); setTimeout(() => { if (hiddenRun && win) { log('unseen run gave up'); hiddenRun = false; win.destroy(); } }, 90000); } // the page does the stop
  if (!inFront() && Notification.isSupported()) {
    const n = new Notification({ title: 'Your sit stopped' + (sit.label ? ' \u00b7 ' + sit.label : ''), body: 'No answer to "Still focusing?", so it saved up to your last Yes.', icon: ICON, silent: true });
    n.on('click', openWindow);
    n.show();
  }
}
ipcMain.handle('still:sit', (_e, state) => {
  sit = state && typeof state.endAt === 'number' ? state : null;
  log('sit from app:', sit ? { label: sit.label, planned: sit.planned, over: sit.over, ok: sit.ok } : 'none');
  scheduleEnd(); scheduleCheck();
  updateIsland();
  if (!sit && hiddenRun) { hiddenRun = false; const w = win; win = null; if (w) w.destroy(); } // the unseen run stopped it: close again
  if (!sit) { hideTray(); if (!win) app.quit(); }
  else if (tray) tray.setToolTip(trayText());
  return true;
});

// Windows shows notifications reliably when the Start menu shortcut carries the app's ID
function ensureStartMenuShortcut() {
  if (process.platform !== 'win32') return;
  try {
    const lnk = path.join(app.getPath('appData'), 'Microsoft', 'Windows', 'Start Menu', 'Programs', 'Focus.lnk');
    shell.writeShortcutLink(lnk, fs.existsSync(lnk) ? 'update' : 'create', {
      target: process.execPath, cwd: path.dirname(process.execPath), icon: ICON, iconIndex: 0,
      appUserModelId: 'Focus', description: 'Focus: meditation, study timer and dhikr'
    });
  } catch (e) {}
}

ipcMain.handle('still:mini', async (_e, on) => {
  if (!win) return false;
  if (on && !saved) {
    saved = { bounds: win.getNormalBounds(), max: win.isMaximized(), full: win.isFullScreen() };
    if (saved.full) { win.setFullScreen(false); await wait(250); }
    if (saved.max) { win.unmaximize(); await wait(120); }
    const wa = screen.getDisplayMatching(win.getBounds()).workArea;
    win.setMinimumSize(220, 180);
    win.setBounds({ x: wa.x + wa.width - MINI_W - 16, y: wa.y + 16, width: MINI_W, height: MINI_H }, true);
    win.setAlwaysOnTop(true, 'floating');
    updateIsland();
  } else if (!on && saved) {
    const s = saved; saved = null;
    win.setAlwaysOnTop(false);
    win.setMinimumSize(320, 260);
    win.setBounds(s.bounds, true);
    if (s.max) { await wait(60); win.maximize(); }
    win.focus();
    updateIsland();
  }
  return true;
});

// ---- automatic backups: Documents\Focus backups
const bkDir = () => path.join(app.getPath('documents'), 'Focus backups');
const hasData = j => { const d = j && j.data; return !!d && ((d.sessions || []).length > 0 || ((d.dhikr && d.dhikr.log) || []).length > 0); };
ipcMain.handle('still:backup', async (_e, json) => {
  try {
    if (typeof json !== 'string' || json.length > 20e6) return false;
    const next = JSON.parse(json);
    const dir = bkDir();
    fs.mkdirSync(dir, { recursive: true });
    const latest = path.join(dir, 'focus-backup-latest.json');
    if (!hasData(next) && fs.existsSync(latest)) {            // never let an empty app overwrite real data
      try { if (hasData(JSON.parse(fs.readFileSync(latest, 'utf8')))) return false; } catch (e) {}
    }
    fs.writeFileSync(latest, json);
    const d = new Date(), pad = n => String(n).padStart(2, '0');
    fs.writeFileSync(path.join(dir, 'focus-backup-' + d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()) + '.json'), json);
    const dated = fs.readdirSync(dir).filter(f => /^focus-backup-\d{4}-\d{2}-\d{2}\.json$/.test(f)).sort();
    dated.slice(0, Math.max(0, dated.length - 30)).forEach(f => fs.unlinkSync(path.join(dir, f))); // keep 30 days
    return true;
  } catch (e) { return false; }
});
ipcMain.handle('still:findBackup', async () => {
  const found = [];
  const look = (dir, re) => {
    try { fs.readdirSync(dir).filter(f => re.test(f)).forEach(f => { const p = path.join(dir, f); found.push({ p, t: fs.statSync(p).mtimeMs }); }); } catch (e) {}
  };
  look(bkDir(), /^focus-backup-.*\.json$/i);
  look(app.getPath('downloads'), /^(focus|still)-backup-.*\.json$/i);  // backups saved from the old browser version
  let best = null; // newest by the save time written inside each backup
  for (const f of found) {
    try {
      const j = JSON.parse(fs.readFileSync(f.p, 'utf8'));
      if (!hasData(j)) continue;
      const when = Date.parse(j.savedAt) || f.t;
      if (!best || when > best.when) best = { when, json: JSON.stringify(j), file: path.basename(f.p) };
    } catch (e) {}
  }
  return best && { json: best.json, file: best.file };
});

// ---- self-update: the laptop app's own files come from GitHub, like the screens do. Checked each time Focus opens (and
// every 6 hours). A newer version is saved beside this one; Focus restarts into it right away if it just opened and no sit
// is running, otherwise the next time it opens. A download that isn't a whole, valid Focus file is never used.
const RAW = 'https://raw.githubusercontent.com/AbuelgasimMohamedSaeed/Focus/main/desktop/';
const SELF = ['main.js', 'preload.js', 'island-preload.js', 'island.html', 'blank.html'];
const startedAt = Date.now();
async function selfUpdate() {
  try {
    const got = {};
    for (const f of SELF) {
      const r = await net.fetch(RAW + f + '?t=' + Date.now(), { cache: 'no-store' });
      if (!r.ok) return;
      got[f] = await r.text();
    }
    if (got['main.js'].length < 5000 || !got['main.js'].includes('async function selfUpdate') || !got['island.html'].includes('</html>')) return;
    for (const f of ['main.js', 'preload.js', 'island-preload.js']) { try { new Function(got[f]); } catch (e) { log('update skipped, broken file:', f, e.message); return; } }
    const changed = SELF.filter(f => { try { return fs.readFileSync(path.join(__dirname, f), 'utf8') !== got[f]; } catch (e) { return true; } });
    if (!changed.length) return;
    for (const f of changed) fs.writeFileSync(path.join(__dirname, f + '.new'), got[f]);
    for (const f of changed) { const p = path.join(__dirname, f); try { fs.copyFileSync(p, p + '.old'); } catch (e) {} fs.renameSync(p + '.new', p); }
    log('laptop app updated:', changed.join(', '));
    if (!sit && Date.now() - startedAt < 60000) { log('restarting into the new version'); quitting = true; if (island) { island.destroy(); island = null; } app.relaunch(); app.exit(0); }
  } catch (e) { log('update check failed:', e && e.message); }
}
app.whenReady().then(() => { ensureStartMenuShortcut(); createWindow(); setTimeout(selfUpdate, 3000); setInterval(selfUpdate, 6 * 3600000); });
app.on('second-instance', () => {
  if (codeStamp() !== startStamp) { // Focus was updated while running: restart with the new version (the sit is saved)
    log('update found: restarting');
    quitting = true;
    if (island) { island.destroy(); island = null; }
    app.relaunch(); app.exit(0);
    return;
  }
  openWindow();
});
app.on('before-quit', () => { quitting = true; if (island) { island.destroy(); island = null; } });
app.on('window-all-closed', () => { if (!sit || quitting) app.quit(); }); // a running sit keeps Focus in the tray (and the pill)
