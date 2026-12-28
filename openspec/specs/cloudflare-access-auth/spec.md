# cloudflare-access-auth Specification

## Purpose
TBD - created by archiving change replace-auth-with-cloudflare-access. Update Purpose after archive.
## Requirements
### Requirement: Vérification du JWT Cloudflare Access
Le système SHALL authentifier chaque requête web en validant le JWT du header `Cf-Access-Jwt-Assertion` : signature via le JWKS de `CF_TEAM_DOMAIN`, `iss` égal à `https://<CF_TEAM_DOMAIN>`, `aud` contenant `CF_ACCESS_AUD`, et `exp` non dépassé. Toute requête web sans JWT valide SHALL être refusée.

#### Scenario: JWT valide
- **WHEN** une requête arrive avec un JWT valide dont l'email est connu
- **THEN** la requête est authentifiée avec l'email comme principal

#### Scenario: JWT absent
- **WHEN** une requête web arrive sans header `Cf-Access-Jwt-Assertion`
- **THEN** le système répond 401 et n'expose aucune page

#### Scenario: JWT invalide
- **WHEN** le JWT est expiré, signé par une autre clé, ou porte un `aud` ou un `iss` incorrect
- **THEN** le système répond 401

### Requirement: Rôle déduit de l'email
Le système SHALL déduire le rôle (ADMIN, EDITOR, VIEWER) de l'email du JWT via la table `app_user`, comparé sans tenir compte de la casse. Un email absent de la table SHALL être refusé avec un 403.

#### Scenario: Email connu
- **WHEN** l'email du JWT correspond à une entrée `app_user` de rôle EDITOR
- **THEN** l'utilisateur dispose de `ROLE_EDITOR` et des accès associés

#### Scenario: Email inconnu
- **WHEN** le JWT est valide mais son email n'existe pas dans `app_user`
- **THEN** le système répond 403

### Requirement: Amorçage de l'administrateur
Le système SHALL créer un utilisateur ADMIN avec `ADMIN_EMAIL` au démarrage lorsqu'aucun ADMIN n'existe. Le système MUST refuser la suppression ou la rétrogradation du dernier ADMIN.

#### Scenario: Premier démarrage
- **WHEN** l'application démarre avec `ADMIN_EMAIL=admin@example.com` et sans ADMIN en base
- **THEN** un utilisateur ADMIN `admin@example.com` est créé

#### Scenario: Dernier ADMIN protégé
- **WHEN** un administrateur tente de supprimer ou rétrograder le dernier ADMIN
- **THEN** l'opération est refusée avec un message d'erreur

### Requirement: Administration des utilisateurs par email
Le système SHALL permettre à un ADMIN de créer, modifier le rôle et supprimer des utilisateurs identifiés par email, sans mot de passe ni passkey.

#### Scenario: Ajout d'un utilisateur
- **WHEN** un ADMIN ajoute `lecteur@example.com` avec le rôle VIEWER
- **THEN** cet email peut accéder à l'application en lecture seule

### Requirement: Mode local sans Cloudflare
Avec le profil `local`, le système SHALL donner accès à toute l'application sans JWT, avec un utilisateur ADMIN injecté. Ce comportement MUST NOT être actif hors du profil `local`.

#### Scenario: Accès local
- **WHEN** l'application tourne avec le profil `local` et qu'une requête arrive sans JWT
- **THEN** la requête est authentifiée comme ADMIN

#### Scenario: Pas de contournement en prod
- **WHEN** l'application tourne avec le profil `prod` et qu'une requête arrive sans JWT
- **THEN** la requête est refusée avec un 401

### Requirement: Configuration obligatoire en production
Avec le profil `prod`, le système MUST refuser de démarrer si `CF_TEAM_DOMAIN` ou `CF_ACCESS_AUD` est absent ou vide.

#### Scenario: Variable manquante
- **WHEN** l'application démarre en `prod` sans `CF_ACCESS_AUD`
- **THEN** le démarrage échoue avec un message indiquant la variable manquante

### Requirement: Suppression de l'authentification applicative
Le système SHALL NOT proposer de formulaire de login, de passkeys, de remember-me ni de mots de passe. Au démarrage, les tables `app_user`, `user_entities` et `user_credentials` SHALL être supprimées si elles existent, sans erreur si elles sont absentes.

#### Scenario: Base existante
- **WHEN** l'application démarre sur une base contenant les anciennes tables d'authentification
- **THEN** ces tables sont supprimées et `access_user` est utilisée

#### Scenario: Base propre
- **WHEN** l'application démarre sur une base sans ces tables
- **THEN** le démarrage réussit sans erreur
