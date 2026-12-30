/* Каллиграфия — Service Worker (PWA, офлайн-режим) */
const SHELL_CACHE = 'hanzi-shell-v3';
const DATA_CACHE = 'hanzi-data-v2';

// Все пути ОТНОСИТЕЛЬНЫЕ: приложение живёт на /Hanzi/, а не в корне домена.
const ASSETS = [
  './',
  './index.html',
  './manifest.json',
  './vendor/hanzi-writer.min.js',
  './icons/icon-192.png',
  './icons/icon-512.png',
  './icons/icon-maskable-512.png',
  './icons/apple-touch-icon.png',
  './icons/favicon.png'
];

self.addEventListener('install', event => {
  event.waitUntil(
    caches.open(SHELL_CACHE)
      .then(cache => cache.addAll(ASSETS))
      .then(() => self.skipWaiting())
  );
});

self.addEventListener('activate', event => {
  event.waitUntil(
    caches.keys()
      .then(keys => Promise.all(
        keys.filter(key => key !== SHELL_CACHE && key !== DATA_CACHE)
          .map(key => caches.delete(key))
      ))
      .then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', event => {
  const req = event.request;
  if (req.method !== 'GET') return;

  const url = new URL(req.url);

  // Оболочка приложения (HTML): сеть с мгновенным офлайн-фолбэком
  if (req.mode === 'navigate') {
    event.respondWith(
      fetch(req)
        .then(response => {
          const copy = response.clone();
          caches.open(SHELL_CACHE).then(cache => cache.put('./index.html', copy));
          return response;
        })
        .catch(() => caches.match('./index.html'))
    );
    return;
  }

  // Файлы данных иероглифов HanziWriter с CDN: кэшируем после первой загрузки
  const isHanziData = url.hostname === 'cdn.jsdelivr.net' &&
    url.pathname.includes('hanzi-writer-data');

  if (isHanziData) {
    event.respondWith(
      caches.open(DATA_CACHE).then(cache =>
        cache.match(req).then(cached => {
          if (cached) return cached;
          return fetch(req).then(response => {
            if (response.ok || response.type === 'opaque') {
              cache.put(req, response.clone());
            }
            return response;
          });
        })
      )
    );
    return;
  }

  // Прочие ресурсы того же домена: сначала кэш, если нет — сеть и сохранение
  if (url.origin === self.location.origin) {
    event.respondWith(
      caches.open(SHELL_CACHE).then(cache =>
        cache.match(req).then(cached => {
          if (cached) return cached;
          return fetch(req).then(response => {
            if (response.ok) cache.put(req, response.clone());
            return response;
          });
        })
      )
    );
  }
});
