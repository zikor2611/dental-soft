# Travail en binôme — dépôt complet DentalSoft

Le dépôt partagé est https://github.com/zikor2611/dental-soft.
Sur le poste de Zakaria, la copie de travail est
`C:\Users\zikor\OneDrive\Bureau\dental`.
Dans GitHub Desktop, utiliser **File → Add Local Repository** et choisir
ce dossier. L'ancienne copie `C:\Users\zikor\source\dental-soft` n'est
plus la copie de travail recommandée pour Zakaria.

## Contenu partagé

| Dossier | Contenu |
|---|---|
| `src/`, `pom.xml`, `mvnw*`, `.mvn/` | Application web Spring Boot et ses tests |
| `DentalSoft-Desktop/` | Application Swing/JDBC, scripts et supports d'évaluation |
| `demo-dentalpro/` | Démonstration pédagogique : JAR, schéma et configuration exemple |
| `docs/` | Documentation, spécifications, maquettes et schéma du projet web |

Les projets web et Desktop ont des technologies et des prérequis distincts.
Consulter leur documentation avant de lancer une compilation. Le guide du
professeur impose Swing/JDBC pour l'évaluation ; conserver le projet web
dans ce dépôt ne change pas cette exigence.

Les fichiers de configuration privés, caches d'IDE et résultats de compilation
restent locaux. Les données MySQL ne se synchronisent pas avec Git.

## Travailler à distance

1. Chaque membre clone le dépôt sur son poste et configure son propre nom
   et email Git. Chacun utilise sa propre base et ses identifiants locaux.
2. Partir d'une copie sans modifications en attente, sélectionner `main`,
   puis **Fetch origin** et **Pull origin** dans GitHub Desktop.
3. Créer une branche par tâche, par exemple `zakaria/patient-validation`
   ou `mehdi/facture-validation`.
4. Modifier les fichiers dans l'IDE et vérifier le parcours concerné,
   avec un résultat attendu et un cas d'erreur.
5. Relire les fichiers et les différences dans GitHub Desktop. Saisir un
   message précis, faire **Commit**, puis **Publish branch / Push origin**.
6. Ouvrir une pull request vers `main`. L'autre membre relit les changements
   avant la fusion. Revenir ensuite à `main` et récupérer la version commune.

Annoncer les modifications des fichiers partagés, notamment `PracticeService`,
`WorkspaceFrame`, les propriétés, le `pom.xml` et les scripts SQL. Un conflit
se résout en conservant le comportement attendu, puis en vérifiant le résultat.
Ne pas forcer l'envoi sur `main`.

## Présentation au professeur

L'importation initiale est une base commune préparée avec assistance ; elle
ne prouve pas une répartition antérieure du travail. Documenter les futures
contributions réelles : responsable, tâche, commit/pull request, vérification
et difficultés résolues. Chacun explique les modifications qu'il comprend
et a réellement réalisées, sans inventer de travail ou de conflits passés.
