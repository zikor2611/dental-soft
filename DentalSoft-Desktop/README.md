# DentalSoft Desktop — YOU SMILE

Application de bureau Java pour la démonstration du cabinet dentaire. Binôme : Zakaria El Azmi et Mehdi El Kriche. Les noms figurent comme membres du groupe ; chacun doit confirmer les modules qu’il présente et déclarer sa contribution réelle.

## Démarrer sur le poste de Zakaria

Double-cliquer sur **Lancer-DentalSoft.cmd**. Le lanceur utilise le JDK 27 local et l’instance MySQL de démonstration sur 127.0.0.1:33316. Cette instance a sa propre base `dentalsoft_classe`. Le lanceur peut la redémarrer après un redémarrage de Windows. Les identifiants JDBC de ce poste se trouvent dans la configuration privée du dossier local DentalPro.

| Espace | Identifiant de démonstration | Mot de passe de démonstration |
|---|---|---|
| Administration | admin.omar | Admin@2025 |
| Secrétariat | amina.secretariat | Secretariat@2025 |
| Médecin | dr.amine | Medecin@2025 |

## Installer sur un autre poste

1. Installer un JDK 27 et MySQL 8. Définir JAVA_HOME sur le JDK.
2. Dans le client MySQL, créer et sélectionner une **base vide** en utf8mb4. Exécuter successivement `SOURCE C:/chemin/db/01-auth-patients.sql` et `SOURCE C:/chemin/db/02-cabinet.sql`. Les scripts utilisent la base sélectionnée. Le premier contient les données fictives du professeur.
3. Créer un utilisateur MySQL local réservé à cette base et lui accorder SELECT, INSERT, UPDATE et DELETE. Garder les privilèges de création de schéma sur le compte d’installation.
4. Copier `src/main/resources/application.properties` (ou `application.properties.example` dans la distribution) sous le nom `application.properties` à côté du lanceur. Renseigner dataSource.url, dataSource.user et dataSource.pass localement. Conserver les clés dao.*, service.* et controller.*.
5. Avec le code source, exécuter `mvn package` dans ce module. Avec la distribution, le JAR est déjà construit. Lancer le fichier CMD ou exécuter `java -jar DentalSoft-Desktop-1.0-SNAPSHOT.jar` depuis le répertoire de distribution.

## Journée de présentation

Le lanceur local utilise classroom.properties. La base de recette automatisée reste dentalsoft_evaluation et utilise assessment.properties. La journée fictive du 1er décembre 2026 comprend quatre rendez-vous, un patient reçu, un patient en attente et une consultation clôturée. La facture de 850 MAD a reçu 300 MAD et garde un solde de 550 MAD. Les charges sont de 200 MAD.

Pour retrouver ce jeu les jours suivants, sélectionner le 2026-12-01 dans les deux dates du tableau de bord. Le script db/03-journee-demo.sql prépare la journée courante lors d'une nouvelle installation dans une base vierge après les deux scripts de structure. L'exécuter une seule fois. Les actions réalisées pendant une démonstration restent enregistrées.

## Parcours à présenter

- **Secrétariat.** Créer un patient et retrouver sa fiche par nom ou téléphone. Ouvrir son historique. Le dossier médical est créé dans la même transaction. Dans Médecins, relever l’identifiant du praticien. Dans Agenda, réserver un créneau et tester un chevauchement. Marquer le rendez-vous ARRIVE.
- **Médecin.** Retrouver le patient dans la file et son numéro de dossier dans Dossiers médicaux. Ouvrir la consultation avec ces identifiants. Ajouter une consultation globale à 400 MAD et un soin localisé à 450 MAD (zone obligatoire). Tester la prescription vide, puis ajouter une ligne fictive et valider avant la clôture. Créer, valider et prévisualiser un certificat. Clôturer.
- **Caisse.** Revenir au secrétariat, ouvrir Consultations à facturer, générer puis valider la facture. Encaisser 300 MAD avec une référence unique, consulter le reste de 550 MAD, puis encaisser 550 MAD avec une autre référence. Tester le refus d’un paiement supplémentaire. Sélectionner le reçu pour l’aperçu et l’impression.
- **Pilotage.** Filtrer le tableau de bord par période. Une charge saisie par le médecin diminue le solde du cabinet et conserve le total des factures. Les charges sont réservées au médecin.
- **Administration.** Créer un compte, modifier ses coordonnées, attribuer ou retirer un rôle et vérifier la désactivation. Le service protège le dernier administrateur actif. Mon profil permet à chaque utilisateur de modifier ses propres coordonnées et son mot de passe.

## Architecture et choix de conception

Maven, Swing, Lombok, JDBC MySQL et BCrypt. Le point d’entrée est ma.dentalPro.App. ApplicationContext assemble les composants par réflexion à partir du fichier externe. JdbcConnectionFactory établit la connexion. Le contrôleur de connexion du support ouvre WorkspaceFrame après authentification. Les vues envoient les actions à CabinetService. PracticeService contrôle la session, les rôles et les invariants. JdbcCabinetRepository prépare les requêtes, lie leurs paramètres, lit les ResultSet et ferme les ressources. PracticeStatement regroupe le SQL paramétré. Les listes renvoient des projections TablePage et restent séparées des entités de persistance.

La base réutilise les tables et les données du support Auth/Patient. Le module de cabinet ajoute l’archivage, la consultation administrative distincte du dossier clinique et les transactions agenda, consultation et caisse. Le guide donne deux règles différentes pour les paiements du médecin : le tableau détaillé des pages 5–6 est retenu. La secrétaire encaisse et le médecin consulte. La création automatique du dossier vide accompagne la fiche administrative ; l’accès aux données cliniques est réservé au médecin.

## Recette reproductible

Depuis ce module et avec Java 27, exécuter la classe source avec le JAR dans le classpath :

```powershell
java "-Ddentalpro.config=$env:LOCALAPPDATA/DentalPro/assessment.properties" -cp target/DentalSoft-Desktop-1.0-SNAPSHOT.jar verification/Scenario.java
```

Le scénario crée des données fictives identifiables par un suffixe unique. Employer une base de démonstration. Les contrôles portent sur les services et la base réelle. La validation visuelle de la soutenance et l’impression sur l’imprimante de l’école doivent être répétées sur place.
