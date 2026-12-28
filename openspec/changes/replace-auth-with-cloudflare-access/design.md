## Context

L'application Spring Boot (Thymeleaf, SQLite en local, PostgreSQL en prod sur Raspberry Pi ARM64) gère aujourd'hui sa propre authentification : `formLogin`, WebAuthn (passkeys), remember-me, utilisateurs en base avec mot de passe (`UserService`, rôles ADMIN/EDITOR/VIEWER) et un compte admin créé par `DataInitializer` depuis `ADMIN_USERNAME`/`ADMIN_PASSWORD`. Une chaîne unique `SecurityFilterChain` gère le web et `/api/export` (clé `X-API-KEY` → `ROLE_API`).

L'application est désormais placée derrière Cloudflare Access via un tunnel `cloudflared`, qui est l'unique entrée web. Cloudflare Access ajoute à chaque requête le header `Cf-Access-Jwt-Assertion` (JWT signé, claims `iss`, `aud`, `exp`, `email`).

## Goals / Non-Goals

**Goals:**
- Remplacer toute l'authentification applicative par la vérification du JWT Cloudflare Access.
- Conserver les rôles, déduits de l'email du JWT via la table `access_user`.
- Garder l'API d'export par clé API sur un port dédié, jamais tunnelisé, étanche vis-à-vis du port web.
- Permettre un usage local complet sans Cloudflare.
- Supprimer le code, les dépendances, les variables et les tables devenus inutiles.

**Non-Goals:**
- Gestion de comptes, mots de passe ou SSO côté application.
- Migration des anciens utilisateurs (l'admin est amorcé par `ADMIN_EMAIL`, les autres sont recréés par l'écran d'administration).
- Limitation par IP source sur le port API (le réseau local suffit).
- Introduction de Flyway.

## Decisions

### 1. Validation du JWT avec `NimbusJwtDecoder` (oauth2-resource-server)
Utiliser `NimbusJwtDecoder.withJwkSetUri("https://<CF_TEAM_DOMAIN>/cdn-cgi/access/certs")` avec des validateurs `iss` (`https://<CF_TEAM_DOMAIN>`), `exp` et un validateur `aud` (`CF_ACCESS_AUD`). Le JWT est lu dans `Cf-Access-Jwt-Assertion` par un filtre dédié `CloudflareAccessFilter` (pas de `Authorization: Bearer`).
Alternative écartée : filtre maison avec `nimbus-jose-jwt` seul. Plus de code à maintenir, cache JWKS à gérer soi-même.

### 2. Rôle déduit de l'email via `access_user`
Après validation, l'email (normalisé en minuscules) est recherché dans `access_user(id, email unique, role)`. Trouvé → `Authentication` avec `ROLE_<role>` ; absent → 403. Les `@PreAuthorize` et `sec:authorize` existants sont conservés.
`ADMIN_EMAIL` amorce un ADMIN au démarrage s'il n'existe aucun ADMIN (évite le verrouillage).
Alternative écartée : rôle par défaut VIEWER pour un email inconnu (Cloudflare filtre déjà, 403 retenu par l'utilisateur).

### 3. Deux chaînes de sécurité séparées par port
Un second connecteur Tomcat (`WebServerFactoryCustomizer<TomcatServletWebServerFactory>`) écoute sur `API_PORT` (défaut 8081). Deux `SecurityFilterChain` ordonnées, sélectionnées par `request.getLocalPort()` :
- Chaîne API (`localPort == API_PORT`) : uniquement `/api/export`, `ApiKeyAuthFilter`, tout le reste en 404/403, aucun filtre JWT.
- Chaîne web (autres ports) : `CloudflareAccessFilter`, `/api/**` refusé, `X-API-KEY` ignoré.
Alternative écartée : un seul port avec filtrage par header (forgeable, ne garantit pas l'isolation réseau).

### 4. Comportement par profil
- `local` : filtre de substitution injectant un utilisateur ADMIN (`app.auth.dev-email`, défaut `dev@local`), activé uniquement par ce profil.
- `prod` : `CF_TEAM_DOMAIN` et `CF_ACCESS_AUD` obligatoires (`@Validated` sur les propriétés), démarrage refusé si absents.

### 5. Sans session, CSRF par cookie
Politique de session `STATELESS` ; le JWT est revalidé à chaque requête. CSRF conservé pour les formulaires via `CookieCsrfTokenRepository.withHttpOnlyFalse()` ; ignoré pour la chaîne API.

### 6. Nettoyage de la base par `DROP TABLE IF EXISTS`
Un composant exécuté au démarrage (avant le chargement de `DataInitializer`) supprime `app_user` (ancienne table des utilisateurs), `user_entities` et `user_credentials` via `JdbcTemplate` (SQL standard compatible SQLite et PostgreSQL). La nouvelle table `access_user` (email, rôle) est créée par Hibernate (`ddl-auto=update`). Composant temporaire, à retirer ultérieurement.
Alternative écartée : Flyway (dépendance et baseline supplémentaires, non souhaités).

### 7. Suppressions
Code : `WebAuthnConfig`, `WebAuthnDebugAspect`, `PasskeyPageFilter`, `PasskeyDto`, `UserCredentialRecord`, `UserEntityRecord`, `LoginController` (route `/login`, la redirection `/` passe dans `HomeController`), `login.html`, `webauthn/register.html`, `spring-security-webauthn.js`. `PasswordEncoderConfig` est conservé car `ApiKeyService` hache les clés API avec. Les utilisateurs sont retirés de l'import/export (un import ne doit pas effacer les accès). Dépendance : `spring-security-webauthn`. `/` reste redirigé vers `/budget`.

### 8. Documentation et CI
README : création de l'application Access, récupération de `CF_TEAM_DOMAIN` (Zero Trust → Settings → Custom Pages) et `CF_ACCESS_AUD` (Access → Applications → application → Overview → Application Audience (AUD) Tag), tunnel vers `:8080`, publication LAN de `API_PORT`. CHANGELOG, GitHub Actions/Portainer mis à jour (variables et port).

## Risks / Trade-offs

- [Port 8080 joignable hors tunnel] → Signature du JWT vérifiée ; ne pas publier 8080 hors du réseau du tunnel (documenté).
- [Profil `local` activé par erreur en prod] → Profil `prod` obligatoire en conteneur, validation des variables Cloudflare, avertissement au démarrage si l'utilisateur de dev est actif.
- [Verrouillage : plus d'ADMIN] → Ré-amorçage automatique avec `ADMIN_EMAIL` ; protection contre la suppression/rétrogradation du dernier ADMIN.
- [`DROP TABLE` destructif] → Limité à trois tables d'authentification obsolètes ; sauvegarde conseillée avant déploiement (README).
- [Indisponibilité JWKS Cloudflare] → Cache JWKS de Nimbus ; en cas d'échec initial, requêtes refusées (401).
- [Service worker et redirections Cloudflare Access] → Vérifier que `sw.js` ne met pas en cache de réponse d'authentification.
- [Port local vu par `getLocalPort()` derrière Docker] → Il s'agit du port du conteneur, indépendant du mapping hôte ; testé en intégration.
