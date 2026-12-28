# Budget App

Application Spring Boot de gestion de budget personnel et d'épargne, avec interface web Thymeleaf.

## Fonctionnalités

- **Budget** : saisie du solde courant, projection quotidienne jusqu'en fin de mois avec graphique d'évolution
  - **Dépenses récurrentes simulables** : une case à cocher par dépense (cochée = déjà débitée) permet de décocher une dépense non encore prélevée ; restant, solde de fin de mois et graphique sont recalculés immédiatement (simulation non enregistrée)
  - Saisie du nombre de courses restantes ce mois (enregistrée pour le mois en cours)
  - Gestion des courses : configuration du montant des courses et de leur fréquence (nombre de jours entre chaque achat)
  - Affichage du nombre de courses restantes ce mois et du montant restant à dépenser en courses
  - Prévision des dépenses de courses basée sur la date courante et la dernière date d'achat
  - **Décomposition des dépenses** : la carte "Dépenses restantes ce mois" affiche le montant total avec ventilation entre dépenses récurrentes et courses
- **Dépenses récurrentes** : gestion des dépenses mensuelles (catégorie, libellé, montant, jour du mois)
- **Épargne** : suivi de plusieurs comptes épargne avec simulation de progression et graphiques
  - Catégorie par compte : 🔄 **Fond de roulement** (livrets, dépenses courantes) ou 📈 **Épargne long terme** (prise en compte dans le patrimoine)
  - Deux graphiques séparés partageant les mêmes contrôles (mode réelles / + projection / + tendance 2 ans, plage de dates, plein écran) :
    - 🔄 Livrets & fond de roulement
    - 📈 Épargne long terme
  - Tableau de variation sur une période : plage de dates partagée, deux sous-tableaux par catégorie (solde début, solde fin, variation €)
  - Typage des comptes par type de support (Livret, PEA, Assurance Vie, SCPI, Crypto…) avec icônes
  - Diagramme en donut de la répartition par type de support
  - Conseil de répartition : comparaison allocation actuelle vs recommandée
  - Indicateur d'épargne de précaution (objectif 3 à 6 mois de revenus en liquidités)
- **Objectifs** : définition d'objectifs de solde cible ou de versement mensuel par compte épargne :
  - Histogramme comparant versements actuels vs objectifs de versement mensuel
  - Histogramme synthèse solde actuel vs solde objectif + courbes de tendance par compte
  - Calcul automatique de la date d'atteinte de l'objectif selon la tendance observée sur X années (paramétrable)
  - Alerte automatique si un objectif de solde est atteint mais que des versements sont encore actifs
  - Accès lecture VIEWER/EDITOR/ADMIN, modification réservée EDITOR et ADMIN
- **Crédits** : suivi de tous vos crédits en cours (immobilier, automobile, consommation, travaux, étudiant, autre)
  - Ajout / modification / suppression de crédits avec type, montant, taux, dates, mensualité et montant restant
  - Tableau récapitulatif avec barre de progression du remboursement (%) et durée restante (années/mois)
  - Cartes synthèse : total mensualités, total restant dû, nombre de crédits
  - Rattachement optionnel d'un crédit à un bien immobilier déclaré en administration
  - Prise en charge complète dans l'import/export JSON
- **Patrimoine** : vue consolidée de votre patrimoine financier
  - 4 indicateurs synthétiques : Patrimoine brut, Patrimoine net, Valeur immobilière, Valeur du capital (épargne long terme)
  - Patrimoine brut = valeur actuelle des biens immobiliers + somme des comptes épargne catégorisés **📈 Épargne long terme**
  - Patrimoine net = patrimoine brut − restant dû de tous les crédits
  - La catégorie (🔄 Fond de roulement / 📈 Épargne long terme) se configure **compte par compte** dans Épargne → ✏️ Modifier le compte
  - Graphique d'évolution dans le temps (patrimoine brut et net) basé sur l'amortissement des crédits et la tendance d'épargne des N derniers mois (régression linéaire) ou les versements mensuels (projection)
  - Tableau de projections : patrimoine brut et net estimé à horizon 6 mois, 1 an et 5 ans avec évolution nette
  - Support plein écran avec zoom et déplacement
- **Administration** (réservée ADMIN) :
  - Gestion des catégories avec icônes emoji
  - Gestion des biens immobiliers (libellé, valeur d'achat, date d'achat, valeur actuelle sur le marché)
  - Gestion des types de support d'épargne avec icônes et pourcentages recommandés
  - Gestion des courses : configuration du montant et de la fréquence avec affichage des prévisions
  - Gestion des utilisateurs par email (3 rôles : ADMIN, EDITOR, VIEWER)
  - Clés API avec nom, durée de validité et historique d'utilisation
  - Import / Export JSON de toute la base de données (incluant biens immobiliers, liaisons crédit-bien et configuration des courses)
- **Sécurité** : authentification déléguée à Cloudflare Access (vérification du JWT), rôle déduit de l'email, protection CSRF
- **API REST** : endpoint `/api/export` protégé par clé API, sur un port dédié (hors tunnel Cloudflare)

## Prérequis

- Java 25
- Maven 3.9+
- Docker (pour la production)

## Démarrage en local

```bash
# Lancer l'application (profil local avec SQLite, sans Cloudflare)
./mvnw spring-boot:run
```

L'application est accessible sur `http://localhost:8080` **sans authentification** : en profil `local`, un utilisateur `ADMIN` (`dev@local`) est injecté. L'API d'export est sur `http://localhost:8081/api/export`.

Au démarrage, un administrateur est créé à partir de `ADMIN_EMAIL` (`admin@local` par défaut en local) s'il n'existe aucun ADMIN.

## Profils

| Profil | Base de données | Usage |
|--------|----------------|-------|
| `local` (défaut) | SQLite (`./budget.db`) | Développement, **sans Cloudflare** (utilisateur ADMIN injecté) |
| `prod` | PostgreSQL | Production (Docker), JWT Cloudflare Access obligatoire |

## Déploiement Docker (Raspberry Pi ARM64)

### Variables d'environnement requises

| Variable | Description | Défaut |
|----------|-------------|--------|
| `CF_TEAM_DOMAIN` | Domaine d'équipe Cloudflare Zero Trust, ex. `monequipe.cloudflareaccess.com` (**obligatoire en `prod`**) | — |
| `CF_ACCESS_AUD` | Application Audience (AUD) Tag de l'application Access (**obligatoire en `prod`**) | — |
| `ADMIN_EMAIL` | Email du premier administrateur (créé s'il n'existe aucun ADMIN) | — (`admin@local` en local) |
| `API_PORT` | Port dédié à l'API d'export par clé API | `8081` |
| `SPRING_DATASOURCE_URL` | URL PostgreSQL | — |
| `SPRING_DATASOURCE_USERNAME` | User PostgreSQL | — |
| `SPRING_DATASOURCE_PASSWORD` | Mot de passe PostgreSQL | — |
| `APP_TIMEZONE` | Fuseau horaire de l'application (format IANA, ex: `Europe/Paris`) | `Europe/Paris` |

> ⚠️ En profil `prod`, l'application **refuse de démarrer** si `CF_TEAM_DOMAIN` ou `CF_ACCESS_AUD` est absent.
>
> ⚠️ Les anciennes variables `ADMIN_USERNAME`, `ADMIN_PASSWORD`, `REMEMBER_ME_KEY` et `WEBAUTHN_*` ne sont plus utilisées. Au premier démarrage, les anciennes tables d'authentification (`app_user`, `user_credentials`, `user_entities`) sont supprimées : **sauvegardez la base avant de déployer**, puis recréez les utilisateurs par email dans Administration > Utilisateurs.

### Exemple docker-compose.yml

```yaml
version: "3.8"
services:
  app:
    image: <votre-dockerhub>/budget-app:latest
    ports:
      - "8080:8080"          # tunnel Cloudflare uniquement (cloudflared -> app:8080)
      - "8081:8081"          # API d'export : réseau local, ne PAS l'ajouter au tunnel
    environment:
      SPRING_PROFILES_ACTIVE: prod
      CF_TEAM_DOMAIN: ${CF_TEAM_DOMAIN}
      CF_ACCESS_AUD: ${CF_ACCESS_AUD}
      ADMIN_EMAIL: ${ADMIN_EMAIL}
      API_PORT: 8081
      SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/budget
      SPRING_DATASOURCE_USERNAME: budget
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      APP_TIMEZONE: Europe/Paris
    depends_on:
      - db
  db:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: budget
      POSTGRES_USER: budget
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - pgdata:/var/lib/postgresql/data
volumes:
  pgdata:
```

## CI/CD (GitHub Actions)

Le workflow `.github/workflows/docker-build.yml` :
1. Compile et teste avec Maven
2. Construit une image multi-plateforme (`amd64` + `arm64`)
3. Pousse sur Docker Hub (sur push vers `main` ou tag `v*`)

**Secrets GitHub requis :**
- `DOCKERHUB_USERNAME`
- `DOCKERHUB_TOKEN`

## Authentification (Cloudflare Access)

L'application n'a plus de login : l'accès est protégé par **Cloudflare Access**, qui ajoute à chaque requête le header `Cf-Access-Jwt-Assertion`. L'application :

1. vérifie la signature du JWT (clés publiques `https://<CF_TEAM_DOMAIN>/cdn-cgi/access/certs`), l'`iss`, l'`aud` (`CF_ACCESS_AUD`) et l'expiration ;
2. lit l'`email` du jeton et en déduit le rôle via la table des utilisateurs (Administration > Utilisateurs) ;
3. répond **401** sans jeton valide et **403** si l'email n'est pas dans la liste.

```
Internet ─► Cloudflare Access ─► tunnel cloudflared ─► app :8080   (JWT vérifié, rôle par email)
Réseau local ────────────────────────────► app :8081   (API d'export, clé X-API-KEY uniquement)
```

Les deux ports sont étanches : `/api/**` est refusé sur le port 8080 (même avec une clé valide), et le port 8081 ne sert que `/api/export`.

### Récupérer les variables Cloudflare

**Prérequis** : un compte Cloudflare avec Zero Trust activé et un tunnel `cloudflared` qui pointe sur `http://<hôte>:8080`.

1. **`CF_TEAM_DOMAIN`** : [dash.cloudflare.com](https://dash.cloudflare.com) > **Zero Trust** > **Settings** > **Custom Pages** : le *Team domain* a la forme `monequipe.cloudflareaccess.com` (sans `https://`).
2. Créer l'application Access : **Zero Trust** > **Access** > **Applications** > **Add an application** > *Self-hosted*, saisir le nom de domaine public du tunnel, puis ajouter une **politique** *Allow* (emails ou groupes autorisés, fournisseur d'identité de votre choix).
3. **`CF_ACCESS_AUD`** : **Zero Trust** > **Access** > **Applications** > votre application > **Overview** (ou *Edit* > *Basic information*) : copier la valeur **Application Audience (AUD) Tag** (chaîne hexadécimale de 64 caractères).
4. **`ADMIN_EMAIL`** : l'email de votre compte Cloudflare Access ; il devient le premier ADMIN. Les autres emails se gèrent ensuite dans Administration > Utilisateurs.

Un email présent dans la politique Cloudflare mais absent de la liste des utilisateurs de l'application reçoit un **403**.

> ⚠️ Ne publiez jamais le port `API_PORT` dans le tunnel Cloudflare, et n'exposez pas le port 8080 en dehors du réseau du tunnel.

## Rôles et droits

| Action | VIEWER | EDITOR | ADMIN |
|--------|--------|--------|-------|
| Voir le budget | ✅ | ✅ | ✅ |
| Modifier les dépenses récurrentes | ❌ | ✅ | ✅ |
| Voir l'épargne | ✅ | ✅ | ✅ |
| Actualiser les soldes épargne | ❌ | ✅ | ✅ |
| Administration (tout) | ❌ | ❌ | ✅ |

## Export API

L'API est servie sur le port dédié `API_PORT` (8081 par défaut), jamais derrière Cloudflare :

```bash
curl -H "X-Api-Key: <votre-clé>" http://<hôte-local>:8081/api/export
```

Retourne un fichier JSON complet (hors utilisateurs : l'import/export ne touche plus aux accès). Les clés API se gèrent depuis Administration > Clés API.

## Tests
  
```bash
./mvnw verify
```

## Contribution

1. Fork du projet
2. Créer une branche feature (`git checkout -b feature/ma-feature`)
3. Committer les changements (`git commit -m "feat: ma feature"`)
4. Mettre à jour `CHANGELOG.md`
5. Ouvrir une Pull Request
