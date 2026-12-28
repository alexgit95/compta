# api-dedicated-port Specification

## Purpose
TBD - created by archiving change replace-auth-with-cloudflare-access. Update Purpose after archive.
## Requirements
### Requirement: API d'export sur un port dédié
Le système SHALL exposer `/api/export` sur le port `API_PORT` (8081 par défaut), authentifié uniquement par `X-API-KEY` (`ROLE_API`), sans dépendre de Cloudflare.

#### Scenario: Export avec clé valide
- **WHEN** une requête `GET /api/export` avec une clé API valide arrive sur `API_PORT`
- **THEN** le système répond 200 avec l'export

#### Scenario: Clé absente ou invalide
- **WHEN** la requête sur `API_PORT` n'a pas de clé valide
- **THEN** le système répond 401 ou 403

### Requirement: Port API limité à l'API
Le port `API_PORT` SHALL servir uniquement `/api/export` ; toute autre URL MUST être refusée, et aucun JWT Cloudflare n'y est accepté.

#### Scenario: Page web sur le port API
- **WHEN** une requête `GET /budget` arrive sur `API_PORT`
- **THEN** le système répond 404 ou 403

### Requirement: Port web fermé à l'API
Le port web (8080) MUST refuser `/api/**`, même avec une clé API valide.

#### Scenario: Clé API sur le port web
- **WHEN** une requête `GET /api/export` avec une clé valide arrive sur le port 8080
- **THEN** le système répond 404 ou 403

### Requirement: Port configurable
Le port API SHALL être configurable via la variable d'environnement `API_PORT` ; la documentation MUST préciser qu'il ne doit pas être déclaré dans le tunnel Cloudflare.

#### Scenario: Port personnalisé
- **WHEN** l'application démarre avec `API_PORT=9090`
- **THEN** l'API d'export est servie sur le port 9090
