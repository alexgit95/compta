# budget-expense-tracking Specification

## Purpose
TBD - created by archiving change budget-expense-toggle-shopping-count. Update Purpose after archive.
## Requirements
### Requirement: État initial cohérent des dépenses récurrentes
Le système SHALL considérer une dépense récurrente comme déjà comptée lorsque son jour du mois est inférieur ou égal au jour courant, de façon identique dans l'affichage, la projection et le solde par défaut.

#### Scenario: Dépense du jour
- **WHEN** nous sommes le 15 et une dépense de 200 € est prévue le 15
- **THEN** la ligne est cochée et barrée, et les 200 € ne figurent pas dans les dépenses restantes

#### Scenario: Dépense à venir
- **WHEN** nous sommes le 15 et une dépense est prévue le 20
- **THEN** la ligne est décochée et son montant figure dans les dépenses restantes

### Requirement: Case à cocher par dépense
Le système SHALL afficher une case à cocher sur chaque dépense récurrente, modifiable pour n'importe quelle date et par tous les profils, sans persistance.

#### Scenario: Décocher une dépense passée
- **WHEN** l'utilisateur décoche une dépense dont la date est passée
- **THEN** la ligne n'est plus barrée et son montant est ajouté aux dépenses restantes

#### Scenario: Cocher une dépense à venir
- **WHEN** l'utilisateur coche une dépense dont la date est à venir
- **THEN** son montant est retiré des dépenses restantes

#### Scenario: Rechargement
- **WHEN** la page est rechargée
- **THEN** les cases reviennent à leur état initial

### Requirement: Recalcul dynamique
Le système SHALL recalculer sans rechargement le total des récurrentes, les dépenses restantes, le solde de fin de mois et le graphique d'évolution du solde à chaque changement de case. Une dépense décochée dont la date est passée SHALL être déduite à la date du jour dans le graphique.

#### Scenario: Mise à jour des totaux
- **WHEN** l'utilisateur change l'état d'une case
- **THEN** les cartes et le graphique reflètent immédiatement le nouvel état

### Requirement: Solde par défaut figé
Lorsqu'aucun solde n'est saisi, le système SHALL calculer le solde par défaut une seule fois au chargement (dépenses dont le jour est strictement supérieur à aujourd'hui + 700 €) et il SHALL NOT le modifier lors du changement d'une case.

#### Scenario: Case modifiée sans solde saisi
- **WHEN** aucun solde n'est saisi et l'utilisateur décoche une dépense
- **THEN** le solde actuel affiché reste inchangé et le solde de fin de mois diminue du montant décoché

