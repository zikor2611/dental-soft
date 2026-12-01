# Travailler en binôme avec Git

Le dépôt Git est le dossier parent `dental-soft`. Le projet évalué est
`DentalSoft-Desktop`. Exécuter les commandes Git depuis la racine du dépôt,
et les commandes Maven depuis `DentalSoft-Desktop`.

## État de départ

Ce dépôt contient le projet Desktop, sans l'ancien projet web. L'ajout du projet
Desktop constitue une base de travail commune ; il ne prouve pas une
répartition passée entre les étudiants. Chaque contribution future doit
correspondre à une modification réellement réalisée, comprise et vérifiée.

## Identité et installation de chaque membre

Chaque membre configure son identité dans sa propre copie :

```powershell
git config --local user.name "Votre nom complet"
git config --local user.email "Votre email GitHub ou noreply"
```

Après publication de la base commune, Mehdi clone le dépôt depuis son URL
GitHub avec `git clone URL_DU_DEPOT`, puis suit le README Desktop.
Chacun utilise sa propre base MySQL, créée avec les mêmes scripts SQL.
Les mots de passe réels restent dans le fichier `application.properties`
local à la racine de Desktop (ignoré par Git), ou dans un fichier externe.
La configuration sous `src/main/resources` doit rester un modèle sans secret.
Ne pas partager le répertoire de données MySQL.

## Une branche pour une tâche

Avant de commencer, vérifier que `git status` ne montre pas de modifications
à sauvegarder, puis :

```powershell
git switch main
git pull --ff-only origin main
git switch -c codex/zakaria-patients-validation
```

Pour Mehdi, utiliser par exemple `codex/mehdi-facturation-validation`.
Ces noms sont des exemples de tâches à décider ensemble, pas des preuves
d'attribution déjà réalisée. Ne pas réutiliser une branche déjà fusionnée.

## Enregistrer et partager une modification

1. Modifier les fichiers de la tâche.
2. Dans Desktop, exécuter `mvn package` avec Java 27 et vérifier le scénario
   concerné, y compris un cas d'erreur. Les programmes de `verification/`
   se lancent séparément conformément au README, sur une base de test.
3. À la racine du dépôt, inspecter `git status` et `git diff`.
4. Ajouter uniquement les fichiers voulus avec `git add chemin/du/fichier`.
5. Inspecter `git diff --cached`, puis enregistrer et envoyer :

```powershell
git commit -m "Patients : vérifier les données avant création"
git push -u origin HEAD
```

Créer ensuite une pull request vers `main`. Décrire le besoin, les changements
et les vérifications. L'autre membre relit puis la branche est fusionnée après
validation. Actualiser ensuite chaque copie avec `git pull --ff-only origin main`
depuis `main`, avec un répertoire de travail propre.

## Éviter les conflits

`PracticeService.java`, `WorkspaceFrame.java`, `Operation.java`,
`PracticeStatement.java`, `ApplicationContext.java` et les scripts SQL sont
partagés entre plusieurs fonctionnalités. Annoncer leur modification avant
de travailler ; intégrer les petites tâches fréquemment.

En cas de conflit, lire les deux modifications et conserver le comportement
attendu, puis recompiler et rejouer les scénarios. Ne pas accepter aveuglément
un côté du conflit. Ne pas utiliser `push --force` sur la branche commune.

## Preuves pour la présentation

Pour chaque tâche, conserver son responsable, le lien de la pull request,
les fichiers modifiés, les vérifications et les éventuels problèmes résolus.
Compléter `evaluation/Integration.md` avec ces faits. Chaque membre doit
pouvoir expliquer le parcours interface → service → repository → MySQL
de sa modification. Ne pas inventer de contributions ou de conflits passés.

Le dépôt distant est https://github.com/zikor2611/dental-soft.
Chaque membre configure son identité personnelle dans sa copie.
