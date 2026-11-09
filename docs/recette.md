# Recette fonctionnelle — DentalSoft V1

> **Statut.** Ce plan de recette est prévu pour une instance MySQL 8
> fraîchement chargée avec `docs/schema-mysql.sql`. Il n’a **pas** été
> exécuté dans l’environnement de développement (aucune base MySQL
> disponible) : la construction et les tests unitaires y ont été vérifiés,
> pas les parcours ci-dessous. Cocher chaque ligne lors de l’exécution
> réelle et consigner tout écart.

## 1. Environnement de recette

1. Charger le schéma (voir le README) et vérifier que `SHOW TABLES` liste
   les 10 tables (`utilisateur`, `patient`, `acte`, `rendez_vous`,
   `consultation`, `ligne_acte`, `facture`, `ligne_facture`, `paiement`,
   `journal_audit`).
2. Démarrer l’application avec `MYSQL_USER`, `MYSQL_PASSWORD` et
   `ADMIN_INITIAL_PASSWORD` définis.
3. Se connecter avec `admin@dentalsoft.local`, puis créer depuis
   **Administration → Comptes du personnel** :
   - un dentiste A (ex. Lan Nguyen, spécialité « chirurgie-dentiste ») ;
   - un dentiste B (ex. Rossi) pour les tests de périmètre ;
   - une secrétaire (ex. Marie Lambert).
4. Créer depuis **Administration → Catalogue d’actes** au moins trois actes :
   consultation (23,00 €), détartrage (60,00 €), couronne (500,00 €).
5. Créer deux patients de test (Sophie Marchand, Karim Haddad) avec CIN,
   téléphone et date de naissance.

Les mots de passe de test ne sont consignés ni dans ce document ni dans le
dépôt. Utiliser des comptes jetables sur une base de recette.

## 2. Connexion et sécurité

| # | Scénario | Résultat attendu | Réf. |
|---|---|---|---|
| A1 | Connexion admin valide | Arrivée sur le tableau de bord, identité et rôle dans la barre latérale | BF-01 |
| A2 | Mot de passe erroné | Retour à la connexion, message « Connexion refusée », aucune session ouverte | BF-05, BNF-E3 |
| A3 | Connexion d’un compte désactivé (désactivé par l’admin puis testé) | Refus identique à A2, aucun accès | BF-05 |
| A4 | La secrétaire ouvre `/admin/utilisateurs` par l’URL | Page « Accès refusé » (403), pas de contenu administratif | BNF-S2 |
| A5 | Déconnexion puis retour arrière du navigateur | Session terminée, retour à la connexion ; aucune page protégée restaurée | BF-02 |
| A6 | Ouvrir `/page-inexistante` | Page « Page introuvable » (404) avec liens de retour, pas de trace technique | BNF-E1 |
| A7 | Ouvrir `/patients/999999` | Page 404, pas une erreur 500 | BNF-E1 |
| A8 | Après 30 min d’inactivité, cliquer un lien | Retour à `/login?expired` avec message de session expirée | BF-02 |
| A9 | Soumettre un formulaire sans jeton CSRF (outil de développement) | Requête refusée (403) | BNF-S3 |

## 3. Patients

| # | Scénario | Résultat attendu | Réf. |
|---|---|---|---|
| B1 | Créer un patient avec nom, prénom, CIN, téléphone | Fiche créée, CIN normalisée (majuscules, espaces réduits), patient actif | BF-10, BF-14, RG6 |
| B2 | Créer un second patient **actif** avec la même CIN | Refus explicite : CIN déjà portée par un patient actif | BF-14 |
| B3 | Archiver le premier patient puis réutiliser sa CIN | Archivage conservé dans l’historique ; CIN acceptée pour un nouveau patient actif | BF-15 |
| B4 | Depuis n’importe quel écran, saisir « marchand » dans la recherche du bandeau | Liste filtrée (nom, prénom, téléphone ou CIN), insensible à la casse | BF-12, BNF-E2 |
| B5 | Recherche sans résultat | Message d’état vide et lien de création, table sans ligne fantôme | BNF-E3 |
| B6 | Compter les lignes de la liste avec plus de 20 patients | 20 fiches par page, pagination qui conserve recherche et filtres | BNF-P3 |
| B7 | Ouvrir un dossier | Identité, prochains rendez-vous, consultations et factures du patient ; aucune ressaisie | BF-13, BNF-E2 |
| B8 | Vérifier le journal après ouverture de dossier | Ligne « Consultation de dossier », auteur et n° de patient | BNF-S5 |
| B9 | Tenter de créer un rendez-vous pour un patient archivé | Refus explicite, aucun rendez-vous créé | BF-15 |

## 4. Rendez-vous et planning

| # | Scénario | Résultat attendu | Réf. |
|---|---|---|---|
| C1 | Créer un rendez-vous depuis une fiche patient | Patient prérempli, créneau enregistré au statut « Planifié » | BF-20, BNF-E2 |
| C2 | Créer un second rendez-vous qui chevauche le premier chez le **même** praticien | Alerte rouge nommant praticien, horaires, patient et date ; saisie conservée | BF-21, BNF-E3 |
| C3 | Même créneau chez l’autre praticien | Accepté | BF-21 |
| C4 | Modifier un rendez-vous sans changer son créneau | Aucun faux conflit avec lui-même | BF-22 |
| C5 | Annuler avec un motif | Statut « Annulé », motif conservé, ligne d’audit | BF-23, BNF-S5 |
| C6 | Annuler sans motif | Refus explicite | BF-23 |
| C7 | Marquer un rendez-vous honoré puis absent (secrétaire et dentiste) | Statut mis à jour, ligne d’audit | BF-24 |
| C8 | Planning semaine puis jour, filtres praticien et statuts | Vues cohérentes, navigation datée, annulés masqués par défaut | BF-25, BF-26 |
| C9 | Un dentiste ouvre `/rendez-vous` | Planning partagé consultable, filtre praticien disponible | BF-25 |

## 5. Consultation et catalogue

| # | Scénario | Résultat attendu | Réf. |
|---|---|---|---|
| D1 | Ouvrir une consultation depuis un rendez-vous **non honoré** | Refus explicite, retour au rendez-vous | BF-30, UC30 |
| D2 | Marquer le rendez-vous honoré puis ouvrir la consultation (dentiste) | Formulaire clinique vide, motif prérempli depuis le rendez-vous | BF-30, BF-31 |
| D3 | La secrétaire ouvre `/consultations/{id}` | 403, aucun contenu clinique | BNF-S2 |
| D4 | Rouvrir la consultation déjà créée | Mode modification, aucune seconde consultation pour le même rendez-vous | RG3 |
| D5 | Ajouter des actes avec quantité et prix, puis enregistrer | Lignes et total recalculés, aucun montant négatif accepté | BF-32, RG5 |
| D6 | Un administrateur ouvre la consultation | Lecture seule (aucun bouton d’écriture clinique) | §3.2 |
| D7 | Acte désactivé dans le catalogue | Absent des choix de saisie ; actes déjà facturés inchangés | BF-32, BF-40 |

## 6. Facturation et paiements

| # | Scénario | Résultat attendu | Réf. |
|---|---|---|---|
| E1 | Émettre une facture depuis une consultation avec actes | Numéro séquentiel `FA-AAAA-NNNNNN`, total recopié, patient recopié | BF-40, BF-41, RG3 |
| E2 | Émettre sans aucun acte | Refus explicite | BF-40 |
| E3 | Réémettre pour la même consultation | Refus : une seule facture active par consultation | BF-42 |
| E4 | Modifier le prix d’un acte au catalogue après émission | Facture inchangée : lignes et prix figés | BF-40 |
| E5 | Encaisser un montant partiel | Statut « Partiellement payée », solde = total − Σ paiements | BF-43, BF-44 |
| E6 | Encaisser un montant supérieur au solde | Refus explicite, aucun dépassement | BF-43, RG8 |
| E7 | Encaisser le solde restant | Statut « Payée », solde nul | BF-44 |
| E8 | Encaisser avec un mode du référentiel (espèces, carte, chèque, virement) | Paiement enregistré, ligne d’audit « Encaissement » | BF-43, BNF-S5 |
| E9 | Le dentiste tente d’encaisser | 403 ; il ne voit que les factures de ses consultations | §3.2 |
| E10 | Annuler une facture en tant qu’admin, avec motif | Statut « Annulé », paiements conservés, ligne d’audit ; la consultation peut être refacturée | BF-45, BF-42 |
| E11 | Annuler sans motif, ou en tant que secrétaire | Refus / 403 | BF-45 |
| E12 | Régulariser une facture annulée ayant des paiements | Trace « Régularisation », motif obligatoire, une seule fois, paiements inchangés | BF-47 |
| E13 | Imprimer une facture (secrétaire, admin) | Vue imprimable sans navigation ; le dentiste reçoit 403 | BF-46 |
| E14 | Rechercher une facture par numéro ou patient | Résultats filtrés ; état vide explicite | BF-40 |

## 7. Tableau de bord

| # | Scénario | Résultat attendu | Réf. |
|---|---|---|---|
| F1 | Connexion secrétaire | Tous les rendez-vous du jour, alerte et liste des impayés, pas de patients récents | BF-50, BF-51 |
| F2 | Connexion dentiste | Uniquement ses rendez-vous du jour, aucun bloc impayés ni patients récents | BF-50 |
| F3 | Connexion admin | Tous les rendez-vous, impayés et compteurs de patients du mois + trois dernières fiches | BF-50, BF-51, BF-52 |
| F4 | Comparer le compteur « RDV du jour » au planning du jour | Même total, répartition par statut cohérente | BF-50 |
| F5 | Vérifier « En attente de saisie » | Nombre de rendez-vous honorés sans consultation | BF-30, BF-50 |
| F6 | Vérifier le total des impayés | Somme des soldes strictement positifs ; liste triée du plus gros solde au plus petit | BF-51 |
| F7 | Vérifier qu’une facture soldée ou annulée n’apparaît pas | Absente de l’alerte et de la liste | BF-51 |
| F8 | Ouvrir « Voir les impayés » et une ligne de rendez-vous | Liens vers la liste des factures et la consultation/le rendez-vous attendus | BF-50, BF-51 |

## 8. Journal d’audit

| # | Scénario | Résultat attendu | Réf. |
|---|---|---|---|
| G1 | Admin ouvre `/admin/audit` | Lignes les plus récentes en premier, 20 par page, pagination | BNF-S5, BNF-P3 |
| G2 | Secrétaire ou dentiste ouvre `/admin/audit` | 403 | BNF-S2 |
| G3 | Provoquer une connexion refusée | Ligne « Échec de connexion », auteur « Système », identifiant saisi visible, aucun mot de passe | BNF-S5, BNF-S8 |
| G4 | Créer, modifier, annuler un rendez-vous ; changer son statut | Une ligne par action avec cible et libellé factuel | BNF-S5 |
| G5 | Émettre, encaisser, annuler et régulariser une facture | Une ligne par action ; montants lisibles ; aucune donnée bancaire | BNF-S5 |
| G6 | Tenter de modifier ou supprimer une ligne du journal depuis l’UI | Aucun contrôle d’écriture ou de suppression : journal en ajout seul | BNF-S5 |

## 9. Interface et messages

| # | Scénario | Résultat attendu | Réf. |
|---|---|---|---|
| H1 | Parcourir tous les écrans | Libellés métier en français, aucun texte technique (sauf codes métier assumés) | BNF-E1 |
| H2 | Soumettre un formulaire avec champs obligatoires vides | Astérisque rouge près du libellé, message sous le champ fautif, valeurs conservées | BNF-E3, BNF-E4 |
| H3 | Vérifier les menus selon le rôle | Entrées Administration et Journal d’audit absentes pour dentiste et secrétaire | §3.2 |
| H4 | Cliquer chaque lien de la barre latérale et des en-têtes | Aucun lien mort ; l’entrée courante est active | exigence 3.4 |
| H5 | Imprimer le tableau de bord | Mise en page lisible, navigation masquée à l’impression | BF-50 |
| H6 | Redimensionner à 1440 × 900 | Aucun chevauchement, tables lisibles ; le mobile est hors V1 | BNF-E5 |

## 10. Contrôles SQL d’intégrité

À exécuter sur la base de recette après les parcours :

```sql
-- Soldes des factures non annulées (doit correspondre au tableau de bord).
SELECT f.numero,
       f.montant_total - COALESCE(SUM(p.montant), 0) AS solde
FROM facture f
LEFT JOIN paiement p ON p.facture_id = f.id
WHERE f.statut <> 'ANNULEE'
GROUP BY f.id, f.numero, f.montant_total
HAVING solde > 0
ORDER BY solde DESC;

-- Invariant RG8 : aucun encaissement ne dépasse le total (0 ligne attendue).
SELECT f.numero, f.montant_total, COALESCE(SUM(p.montant), 0) AS encaisse
FROM facture f
LEFT JOIN paiement p ON p.facture_id = f.id
GROUP BY f.id, f.numero, f.montant_total
HAVING encaisse > f.montant_total;

-- BF-42 : au plus une facture non annulée par consultation (0 ligne attendue).
SELECT consultation_id, COUNT(*) AS actives
FROM facture
WHERE statut <> 'ANNULEE'
GROUP BY consultation_id
HAVING actives > 1;

-- Journal : 20 dernières traces, les plus récentes d'abord.
SELECT date, action, entite, entite_id, details
FROM journal_audit
ORDER BY date DESC, id DESC
LIMIT 20;
```

## 11. Critères de sortie

- Tous les cas A à H sont conformes, ou chaque écart est documenté avec sa
  gravité et sa décision (correction, report, limite assumée).
- Les trois requêtes d’intégrité de la section 10 renvoient zéro ligne.
- `.\mvnw.cmd -DskipTests clean package` réussit.
- Les tests unitaires purs réussissent :
  `.\mvnw.cmd "-Dtest=MontantsTest,LabelsTest,JournalAuditServiceTest,RendezVousServiceTest" test`.
- L’application démarre avec `spring.jpa.hibernate.ddl-auto=validate` sur le
  schéma fourni, sans erreur de validation.
