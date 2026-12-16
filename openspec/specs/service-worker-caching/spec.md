# service-worker-caching Specification

## Purpose
TBD - created by archiving change fix-service-worker-root-redirect. Update Purpose after archive.
## Requirements
### Requirement: Navigations servies par le réseau
Le service worker SHALL traiter les requêtes de navigation via le réseau et SHALL NOT répondre à une navigation avec une réponse du cache.

#### Scenario: Ouverture de la racine
- **WHEN** l'utilisateur ouvre `/`
- **THEN** la redirection du serveur vers `/budget` (ou `/login` sans session) est suivie normalement et aucune erreur n'est affichée

#### Scenario: Application installée
- **WHEN** l'application installée démarre sur son `start_url` `/`
- **THEN** la page Budget ou la page de connexion s'affiche

### Requirement: Précache limité aux ressources statiques
Le service worker SHALL précacher uniquement des ressources statiques non authentifiées et SHALL NOT précacher de réponse redirigée.

#### Scenario: Installation
- **WHEN** le service worker s'installe sans session
- **THEN** seules les ressources statiques (CSS, manifest, icônes) sont mises en cache

### Requirement: Purge des anciens caches
À l'activation, le service worker SHALL supprimer tous les caches dont le nom diffère du cache courant.

#### Scenario: Mise à jour depuis une version précédente
- **WHEN** une nouvelle version du service worker s'active
- **THEN** l'ancien cache, y compris une éventuelle réponse redirigée pour `/`, est supprimé

