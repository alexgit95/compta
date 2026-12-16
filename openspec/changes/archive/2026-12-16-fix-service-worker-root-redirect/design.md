## Context

`sw.js` précache `['/', '/css/app.css', manifest, icônes]` à l'installation, puis répond à tout GET par `caches.match(...)` avant le réseau. À l'installation, `/` n'est pas authentifié et renvoie `302 /login` ; `cache.addAll` stocke cette réponse redirigée. Une navigation vers `/` reçoit ensuite cette réponse, que le navigateur rejette. `manifest.webmanifest` a `start_url: "/"`, donc l'app installée est aussi touchée.

## Goals / Non-Goals

**Goals:**
- `/` redirige à nouveau normalement vers `/budget` (ou `/login`).
- Aucune page authentifiée n'est servie depuis le cache.
- Les clients existants se débarrassent de l'ancien cache.

**Non-Goals:**
- Mode hors ligne des pages.
- Changer `LoginController` ou la sécurité (la redirection serveur est déjà correcte).

## Decisions

- **Précache limité aux assets statiques** (`/css/app.css`, manifest, icônes). Alternative rejetée : garder `/` et utiliser `redirect: 'follow'` côté cache, car la page dépend de la session et ne doit pas être mise en cache.
- **Navigations en réseau seul** : si `event.request.mode === 'navigate'`, le worker ne répond pas depuis le cache (`fetch` direct, ou aucun `respondWith`). Les autres GET restent cache d'abord.
- **`CACHE_NAME` passe à `budget-app-v3`** et `activate` supprime tous les caches de nom différent avant `clients.claim()`.

## Risks / Trade-offs

- Les navigateurs gardent l'ancien `sw.js` jusqu'à sa mise à jour → il est vérifié à chaque navigation, un rechargement suffit ; sinon désinscription manuelle.
- Plus de page de secours hors ligne → acceptable, l'app a besoin du serveur et d'une session.
