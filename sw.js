// Focus service worker: network first (so updates arrive as soon as you're online), cached copy when offline.
const CACHE = 'focus-v1'; // the name stays, so the saved copy survives updates
const PHOTOS = 'focus-photos'; // background photos, kept across updates
const CORE = ['./', 'index.html', 'manifest.webmanifest', 'icons/icon-192.png', 'icons/icon-512.png', 'icons/icon-maskable-512.png', 'third-party/three.min.js', 'third-party/GLTFLoader.js', 'assets/mars/sand.jpg', 'assets/mars/sand_n.jpg', 'assets/mars/bark.jpg', 'assets/mars/leaf_atlas.png', 'assets/mars/leaf_atlas_g.png', 'assets/mars/earth.jpg', 'assets/mars/char/man.gltf', 'assets/mars/char/man.bin', 'assets/mars/char/anims.glb', 'assets/mars/char/body.jpg', 'assets/mars/char/body_n.jpg', 'assets/mars/char/body_r.jpg', 'assets/mars/char/hair.png', 'assets/mars/char/eye.png', 'assets/mars/char/hair_buzzed.gltf', 'assets/mars/char/hair_buzzed.bin', 'assets/mars/char/hair_beard.gltf', 'assets/mars/char/hair_beard.bin', 'assets/mars/char/eyebrows_regular.gltf', 'assets/mars/char/eyebrows_regular.bin', 'assets/mars/kit/solarpanel_ground.gltf', 'assets/mars/kit/rover_1.gltf', 'assets/mars/kit/rover_round.gltf', 'assets/mars/kit/roof_radar.gltf', 'assets/mars/kit/rock_large_1.gltf', 'assets/mars/kit/rock_large_2.gltf'];

self.addEventListener('install', e => {
  e.waitUntil(caches.open(CACHE).then(c => c.addAll(CORE)).then(() => self.skipWaiting()));
});
self.addEventListener('activate', e => {
  e.waitUntil(caches.keys()
    .then(keys => Promise.all(keys.filter(k => k !== CACHE && k !== PHOTOS && k !== 'focus-sounds' && k !== 'focus-start').map(k => caches.delete(k))))
    .then(() => self.clients.claim()));
});
self.addEventListener('fetch', e => {
  const req = e.request;
  if (req.method !== 'GET') return;
  if (req.headers.has('range')) return; // long sounds stream in parts: let the browser handle them
  if (/\/assets\/sfx\/(ambient\/|mars\/(wind|inside)\.)/.test(req.url)) return; // long sounds: never copied into the app cache (downloads are saved by the Sounds page)
  const url = new URL(req.url);
  if (url.origin === location.origin) {
    // the app itself: try the network and keep the fresh copy; offline, or on a network so slow it takes
    // more than 1.5 seconds, open the saved copy at once (the fresh one is still saved for next time)
    const saved = () => caches.match(req, { ignoreSearch: req.mode === 'navigate' }).then(r => r || (req.mode === 'navigate' ? caches.match('index.html') : null)); // only the page itself falls back to the app
    const net = fetch(req).then(res => {
      if (res.ok) { const copy = res.clone(); caches.open(CACHE).then(c => c.put(req, copy)); }
      return res;
    });
    e.respondWith(new Promise(resolve => {
      let done = false;
      const give = r => { if (!done && r) { done = true; resolve(r); } };
      const slow = setTimeout(() => saved().then(give), req.mode === 'navigate' ? 1500 : 3000); // a slow connection never keeps you waiting more than 1.5 s to open Focus
      net.then(r => { clearTimeout(slow); if (!r.ok && req.mode === 'navigate') saved().then(c => give(c || r)); else give(r); }) // the site having a bad moment: open the saved app
        .catch(() => { clearTimeout(slow); saved().then(r => { give(r || Response.error()); }); });
    }));
  } else if (url.hostname === 'fonts.googleapis.com' || url.hostname === 'fonts.gstatic.com') {
    // fonts: saved after the first visit
    e.respondWith(caches.match(req).then(r => r || fetch(req).then(res => {
      const copy = res.clone(); caches.open(CACHE).then(c => c.put(req, copy)); return res;
    })));
  } else if ((url.hostname === 'picsum.photos' && url.pathname.startsWith('/id/')) || url.hostname === 'upload.wikimedia.org' || url.hostname === 'images.unsplash.com') {
    // background photos: saved the first time, then they work offline
    e.respondWith(caches.open(PHOTOS).then(c => c.match(req.url).then(r => r || fetch(req).then(res => {
      if (res.ok || res.type === 'opaque') c.put(req.url, res.clone()).then(() => c.keys()).then(k => { k.slice(0, Math.max(0, k.length - 60)).forEach(o => c.delete(o)); }).catch(() => {}); // the 60 latest photos are kept, older ones make room
      return res;
    }))));
  }
  // everything else (the online Qur'an verses, the photo searches) goes straight to the internet
});
