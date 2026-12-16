## Context

`budget.html` barre les dépenses avec `dayOfMonth <= today` alors que `BudgetService.projectBalance` et le solde par défaut de `BudgetController` utilisent `>= today`. Le total « Récurrentes » est `|solde - solde fin de mois|`, il inclut donc les dépenses du jour. Le budget courses vient de `ShoppingSettings` (dernière course + fréquence).

## Goals / Non-Goals

**Goals:**
- Règle unique `<= today` = déjà comptée.
- Simulation interactive côté navigateur de l'état des dépenses, sans stockage.
- Nombre de courses restantes saisissable et persisté.

**Non-Goals:**
- Persister l'état des cases.
- Rendre le 700 € configurable.
- Supprimer `frequencyDays` / `lastShoppingDate` (ils fournissent la valeur par défaut).

## Decisions

- **Recalcul en JavaScript** : le serveur injecte en JSON la liste `{id, day, amount}`, le solde, le montant unitaire et le nombre de courses ; le script calcule restant = somme des dépenses décochées + courses, fin de mois = solde - restant, et reconstruit les séries du graphique. Alternative rejetée : aller-retour serveur à chaque clic (lent, inutile sans stockage).
- **Projection côté serveur** : `projectBalance` passe à `> today` (le jour J n'est plus déduit) ; le JS reproduit la même logique en plaçant les dépenses décochées passées à aujourd'hui.
- **Solde par défaut figé** : calculé au chargement avec `> today` + 700, jamais recalculé par le JS.
- **Courses persistées dans `AppSetting`** : deux clés numériques, le nombre et le mois (`yyyyMM`). Si le mois diffère, la valeur par défaut calculée est utilisée, ce qui évite une valeur périmée. Nouvelle route `POST /budget/shopping-count`, réservée à ADMIN/EDITOR ; la case des dépenses reste, elle, accessible à tous car sans effet serveur.
- Le Sankey (`KEY_BUDGET_COURSES`) reste inchangé.

## Risks / Trade-offs

- Duplication de la logique de calcul entre Java et JS → couvrir `projectBalance` par des tests unitaires et garder le JS minimal.
- Les `AppSetting` peuvent être concernés par l'import/export → vérifier et tester l'export des nouvelles clés.
- Les VIEWER voient le champ courses mais ne peuvent pas l'enregistrer → champ désactivé pour eux.
