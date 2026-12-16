## 1. Service worker

- [x] 1.1 Retirer `/` de `PRECACHE_URLS` dans `sw.js` et passer `CACHE_NAME` à `budget-app-v3`
- [x] 1.2 Supprimer à l'activation les caches dont le nom diffère de `CACHE_NAME`
- [x] 1.3 Ne pas répondre depuis le cache aux requêtes `navigate` (réseau seul)

## 2. Finalisation

- [x] 2.1 Mettre à jour `CHANGELOG.md`
- [ ] 2.2 Vérifier manuellement : `/` redirige vers `/budget` avec un ancien cache puis après mise à jour du service worker
