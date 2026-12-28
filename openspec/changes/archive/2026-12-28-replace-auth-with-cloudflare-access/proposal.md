## Why

L'authentification de l'application (formulaire de login, passkeys WebAuthn, remember-me, mots de passe en base) est désormais portée par Cloudflare Access. Elle est redondante, alourdit le code et la base, et multiplie les secrets à gérer. L'application doit se limiter à vérifier le jeton Cloudflare et à en déduire le rôle de l'utilisateur.

## What Changes

- **BREAKING** Suppression du login applicatif : formulaire, passkeys WebAuthn, remember-me, logout, génération de mots de passe.
- Ajout d'un filtre de vérification du JWT Cloudflare Access (`Cf-Access-Jwt-Assertion`) : signature via JWKS, `iss`, `aud`, `exp`.
- Le rôle (ADMIN / EDITOR / VIEWER) est déduit de l'email du JWT via une table `app_user(email, role)` ; email inconnu → 403.
- **BREAKING** `ADMIN_EMAIL` remplace `ADMIN_USERNAME` / `ADMIN_PASSWORD` pour amorcer (et ré-amorcer si absent) le premier ADMIN.
- L'API d'export (`/api/export`, clé `X-API-KEY`) est servie sur un port dédié `API_PORT` (8081 par défaut), non exposé au tunnel Cloudflare ; étanchéité stricte entre les deux ports.
- Profil `local` : application accessible sans Cloudflare avec un utilisateur injecté ADMIN. Profil `prod` : refus de démarrer sans `CF_TEAM_DOMAIN` et `CF_ACCESS_AUD`.
- Nettoyage de la base : `DROP TABLE IF EXISTS` de `users`, `user_entity_records`, `user_credential_records` au démarrage.
- Écran d'administration des utilisateurs : gestion email + rôle, sans mot de passe.
- Suppression des variables `ADMIN_USERNAME`, `ADMIN_PASSWORD`, `REMEMBER_ME_KEY`, `WEBAUTHN_*` ; ajout de `CF_TEAM_DOMAIN`, `CF_ACCESS_AUD`, `ADMIN_EMAIL`, `API_PORT`.
- Mise à jour du README (récupération des variables Cloudflare, ports Docker), du CHANGELOG, du workflow GitHub Actions et des tests.

## Capabilities

### New Capabilities
- `cloudflare-access-auth`: vérification du JWT Cloudflare Access, mapping email → rôle, amorçage de l'admin, comportement par profil (local/prod).
- `api-dedicated-port`: exposition de l'API d'export par clé API sur un port dédié, isolation avec le port web.

### Modified Capabilities

## Impact

- Code : `SecurityConfig`, `ApiKeyAuthFilter`, `DataInitializer`, `UserService`, `AdminController`, `LoginController`, `model/User` ; suppression de `WebAuthnConfig`, `WebAuthnDebugAspect`, `PasskeyPageFilter`, `PasskeyDto`, `UserCredentialRecord`, `UserEntityRecord`, `login.html`, `webauthn/register.html`, `spring-security-webauthn.js`.
- Templates : `layout.html`, `admin/users.html` ; `sec:authorize` conservés grâce aux rôles issus de l'email.
- Dépendances : retrait de `spring-security-webauthn`, ajout de `spring-boot-starter-oauth2-resource-server`.
- Configuration : `application*.properties`, Dockerfile / Portainer (publication du port API), GitHub Actions.
- Base de données : suppression de tables, nouvelle table `app_user`.
- Documentation : README, CHANGELOG.
