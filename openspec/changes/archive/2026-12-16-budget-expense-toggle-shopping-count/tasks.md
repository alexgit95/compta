## 1. Correction du jour J (serveur)

- [x] 1.1 Passer `projectBalance` à `> today` et retirer la déduction des dépenses du jour
- [x] 1.2 Passer le solde par défaut du `BudgetController` à `> today`
- [x] 1.3 Ajouter les tests unitaires de `BudgetService` (dépense du jour, à venir, fin de mois)

## 2. Cases à cocher et recalcul dynamique

- [x] 2.1 Exposer en JSON les dépenses (jour, montant), le solde, le montant unitaire et le nombre de courses
- [x] 2.2 Ajouter une case par ligne de `budget.html` (cochée si `dayOfMonth <= today`), visible pour tous les rôles
- [x] 2.3 Écrire le JavaScript de recalcul des cartes et du graphique, avec les dépenses décochées passées placées à aujourd'hui
- [x] 2.4 Mettre à jour la légende et les styles (`app.css`)

## 3. Courses restantes

- [x] 3.1 Ajouter les clés `AppSetting` (nombre et mois) et leur lecture/écriture dans `AppSettingService`
- [x] 3.2 Calculer la valeur effective dans le contrôleur (valeur saisie du mois courant, sinon calcul par défaut)
- [x] 3.3 Ajouter `POST /budget/shopping-count` avec validation (entier >= 0), réservé ADMIN/EDITOR
- [x] 3.4 Ajouter le champ en haut de `budget.html` (bouton d'enregistrement réservé ADMIN/EDITOR) et le brancher sur le recalcul JS
- [x] 3.5 Tester la logique de valeur effective, y compris le changement de mois

## 4. Finalisation

- [x] 4.1 Vérifier l'import/export des nouvelles clés et ajouter les tests associés
- [x] 4.2 Mettre à jour `CHANGELOG.md` et `README.md`
- [x] 4.3 Lancer la suite de tests complète
