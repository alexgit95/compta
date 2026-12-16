# budget-shopping-forecast Specification

## Purpose
TBD - created by archiving change budget-expense-toggle-shopping-count. Update Purpose after archive.
## Requirements
### Requirement: Saisie du nombre de courses restantes
Le système SHALL afficher en haut de l'onglet Budget un champ numérique « Courses restantes ce mois », dont la valeur est persistée.

#### Scenario: Valeur par défaut
- **WHEN** aucune valeur n'a été saisie pour le mois courant
- **THEN** le champ affiche le nombre calculé à partir de la dernière course et de la fréquence

#### Scenario: Valeur saisie
- **WHEN** l'utilisateur saisit 3 et valide
- **THEN** la valeur est enregistrée et réaffichée après rechargement durant le même mois

#### Scenario: Nouveau mois
- **WHEN** le mois courant diffère du mois de la valeur enregistrée
- **THEN** la valeur enregistrée est ignorée et la valeur par défaut est utilisée

### Requirement: Budget courses restant
Le système SHALL calculer le budget courses restant comme le nombre de courses restantes multiplié par le montant unitaire, et l'inclure dans les dépenses restantes et le solde de fin de mois.

#### Scenario: Calcul du budget
- **WHEN** le montant unitaire est 80 € et le nombre de courses restantes est 3
- **THEN** le budget courses restant est 240 €

#### Scenario: Valeur invalide
- **WHEN** l'utilisateur saisit un nombre négatif ou non entier
- **THEN** la saisie est refusée

