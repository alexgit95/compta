## Why

Ouvrir `/` affiche une erreur alors que `/budget` fonctionne. Le service worker précache `/`, qui répond par une redirection vers `/login` (pas de session à l'installation) ; cette réponse redirigée est ensuite servie depuis le cache, ce que les navigateurs refusent pour une navigation.

## What Changes

- Retirer `/` des URLs précachées dans `sw.js` : seuls les assets statiques sont précachés.
- Ne plus servir les navigations (pages HTML) depuis le cache : toujours passer par le réseau.
- Incrémenter `CACHE_NAME` et supprimer à l'activation les anciens caches pour purger le redirect déjà mis en cache chez les clients.

## Capabilities

### New Capabilities
- `service-worker-caching`: règles de cache du service worker (assets statiques uniquement, navigations toujours via le réseau, purge des anciens caches).

### Modified Capabilities

## Impact

- `src/main/resources/static/sw.js` uniquement.
- Les navigateurs doivent récupérer le nouveau `sw.js` (un rechargement suffit, ou désinscription manuelle du service worker).
- `CHANGELOG.md`.
