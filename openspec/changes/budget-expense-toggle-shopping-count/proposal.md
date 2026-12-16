## Why

Sur l'onglet Budget, le « restant à dépenser » inclut les dépenses du jour même alors que le tableau les affiche comme déjà comptées (règle `<=` dans la vue, `>=` dans le calcul). De plus, l'utilisateur ne peut pas refléter une dépense qui n'a pas encore été débitée, et le budget courses dépend d'une fréquence au lieu d'un nombre de courses restantes saisi directement.

## What Changes

- Corriger l'incohérence du jour J : une dépense dont le jour est `<=` aujourd'hui est considérée comme déjà comptée, dans la vue comme dans `projectBalance` et dans le solde par défaut.
- Ajouter une case à cocher par dépense récurrente : cochée = déjà débitée, décochée = reste à déduire. Modifiable pour n'importe quelle date et tous les profils, sans stockage (état réinitialisé au rechargement).
- Recalculer dynamiquement en JavaScript le total « Récurrentes », « Dépenses restantes », « Solde fin de mois » et le graphique à chaque changement de case.
- Le solde par défaut (dépenses à venir + 700 €) est calculé une seule fois au chargement et ne suit pas les cases.
- Ajouter en haut de la page un champ « Courses restantes ce mois » (nombre), persisté, dont la valeur par défaut est le calcul actuel (dernière course + fréquence) ; budget courses = nombre × montant unitaire.

## Capabilities

### New Capabilities
- `budget-expense-tracking`: état coché/décoché des dépenses récurrentes et recalcul dynamique du restant, du solde de fin de mois et du graphique.
- `budget-shopping-forecast`: saisie persistée du nombre de courses restantes du mois et calcul du budget courses associé.

### Modified Capabilities

## Impact

- `BudgetService.projectBalance`, `BudgetController` (solde par défaut, données JSON des dépenses, nouvelle route POST des courses), `ShoppingService`, `AppSettingService`.
- `templates/budget.html` (cases, champ courses, JavaScript de recalcul), `static/css/app.css`.
- Tests unitaires `BudgetService` / `ShoppingService`, import/export si les réglages `AppSetting` y figurent, `CHANGELOG.md`, `README.md`.
