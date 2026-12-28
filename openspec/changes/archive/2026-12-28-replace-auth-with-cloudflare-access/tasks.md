## 1. Dépendances et configuration

- [x] 1.1 Dans `pom.xml`, retirer `spring-security-webauthn` et ajouter `spring-boot-starter-oauth2-resource-server`
- [x] 1.2 Mettre à jour `application*.properties` : ajouter `CF_TEAM_DOMAIN`, `CF_ACCESS_AUD`, `ADMIN_EMAIL`, `API_PORT` (8081) et `app.auth.dev-email` ; retirer `ADMIN_USERNAME`, `ADMIN_PASSWORD`, `REMEMBER_ME_KEY`, `WEBAUTHN_*`
- [x] 1.3 Créer les propriétés typées `@Validated` (team domain et AUD obligatoires en profil `prod`)

## 2. Modèle et nettoyage de la base

- [x] 2.1 Remplacer l'entité `User` par `AppUser(id, email unique en minuscules, role)` et son repository
- [x] 2.2 Supprimer `UserCredentialRecord`, `UserEntityRecord` et leurs repositories
- [x] 2.3 Créer le composant de démarrage `DROP TABLE IF EXISTS` (`users`, `user_entity_records`, `user_credential_records`) exécuté avant l'initialisation des données, compatible SQLite et PostgreSQL
- [x] 2.4 Réécrire `DataInitializer` pour amorcer un ADMIN depuis `ADMIN_EMAIL` si aucun ADMIN n'existe

## 3. Authentification Cloudflare

- [x] 3.1 Créer le `JwtDecoder` (JWKS `https://<CF_TEAM_DOMAIN>/cdn-cgi/access/certs`, validateurs `iss`, `exp`, `aud`)
- [x] 3.2 Créer `CloudflareAccessFilter` : lit `Cf-Access-Jwt-Assertion`, valide, résout l'email vers `AppUser`, 401 si JWT invalide, 403 si email inconnu
- [x] 3.3 Créer le filtre de profil `local` injectant un ADMIN (`app.auth.dev-email`), actif uniquement en `local`
- [x] 3.4 Réécrire `UserService` (gestion `AppUser` par email, protection du dernier ADMIN)

## 4. Sécurité et ports

- [x] 4.1 Ajouter le second connecteur Tomcat sur `API_PORT`
- [x] 4.2 Réécrire `SecurityConfig` avec deux `SecurityFilterChain` séparées par `getLocalPort()` : chaîne API (`/api/export` + `ApiKeyAuthFilter`, reste refusé) et chaîne web (`CloudflareAccessFilter`, `/api/**` refusé, `STATELESS`, CSRF par cookie)
- [x] 4.3 Adapter `ApiKeyAuthFilter` pour ne s'appliquer que sur la chaîne API
- [x] 4.4 Supprimer `formLogin`, `webAuthn`, `rememberMe`, `logout`, `PasswordEncoderConfig` et `DaoAuthenticationProvider`

## 5. Suppression de l'authentification applicative

- [x] 5.1 Supprimer `WebAuthnConfig`, `WebAuthnDebugAspect`, `PasskeyPageFilter`, `PasskeyDto`
- [x] 5.2 Supprimer la route `/login` de `LoginController` (conserver la redirection `/`) et `login.html`, `webauthn/register.html`, `static/js/spring-security-webauthn.js`
- [x] 5.3 Mettre à jour `layout.html` (retirer lien passkeys et déconnexion, ajouter éventuellement le lien de logout Cloudflare)
- [x] 5.4 Vérifier que `sw.js` ne met pas en cache de réponse d'authentification

## 6. Administration des utilisateurs

- [x] 6.1 Adapter `AdminController` et `admin/users.html` : ajout par email + rôle, changement de rôle, suppression, sans mot de passe
- [x] 6.2 Afficher un message clair quand l'opération sur le dernier ADMIN est refusée

## 7. Tests

- [x] 7.1 Tests unitaires de `CloudflareAccessFilter` avec JWKS local en mémoire : JWT valide, expiré, mauvaise signature, mauvais `aud`, mauvais `iss`, absent, email inconnu (403)
- [x] 7.2 Tests d'intégration des rôles par email (ADMIN, EDITOR, VIEWER) sur les routes protégées
- [x] 7.3 Tests d'intégration d'étanchéité des ports : clé API sur 8080 refusée, JWT et pages web sur `API_PORT` refusés, export OK sur `API_PORT`
- [x] 7.4 Tests du profil `local` (accès ADMIN sans JWT) et du refus de démarrage en `prod` sans variables Cloudflare
- [x] 7.5 Test du `DROP TABLE` idempotent et de l'amorçage `ADMIN_EMAIL`
- [x] 7.6 Adapter les tests existants (dont import/export) à la nouvelle sécurité et vérifier que toute la suite passe

## 8. Documentation, CI et déploiement

- [x] 8.1 README : architecture auth, création de l'application Access, récupération de `CF_TEAM_DOMAIN` et `CF_ACCESS_AUD`, tunnel vers `:8080`, publication LAN de `API_PORT`, sauvegarde avant déploiement
- [x] 8.2 Mettre à jour `CHANGELOG.md`
- [x] 8.3 Mettre à jour le Dockerfile (`EXPOSE` du port API) et le workflow GitHub Actions / exemple Portainer (nouvelles variables, port publié)
- [x] 8.4 Mettre à jour `SPEC.md` si nécessaire
