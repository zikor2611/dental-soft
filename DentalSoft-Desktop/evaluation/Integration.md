# État d’avancement du 30 novembre 2026

## Parcours de démonstration intégrée

Zakaria El Azmi et Mehdi El Kriche constituent le binôme. La répartition ci-dessous est une proposition de passage. Les deux étudiants renseignent leurs contributions personnelles et leurs taux d’avancement à partir de travaux qu’ils peuvent expliquer.

| Passage proposé | Module à démontrer | Preuve et cas d’erreur |
|---|---|---|
| Zakaria, coordination et accueil | Compte, patient, agenda | Se connecter, créer un patient, réserver. Une deuxième réservation qui recouvre le créneau échoue. |
| Mehdi, intégration et parcours clinique-financier | Consultation, documents, caisse | Créer et clôturer une consultation, puis payer sa facture dans la session secrétaire. Un paiement qui dépasse le solde échoue. |

Pour les deux propositions, le sprint de préparation comporte l’explication des transactions, la répétition d’un scénario individuel et le passage sur le poste de présentation. Dépendance commune : les deux étudiants doivent avoir accès à Java 27 et à une base fictive. La mesure personnelle se calcule en additionnant les produits poids × taux de réalisation de chaque tâche. Les poids et les taux doivent être confirmés par chacun avant la présentation.

## Assemblage et décisions

| Point d’intégration | Cause constatée | Solution dans le projet | Vérification |
|---|---|---|---|
| Deux technologies d’interface et de persistance | Le dépôt initial emploie Spring MVC et JPA. Le guide impose Swing et JDBC. | Module Maven Desktop autonome, basé sur le code pédagogique. Configuration et fabrique JDBC partagées. | Construction Maven sous Java 27 et ouverture du cadre Swing avec le service connecté. |
| Données médicales et secrétariat | Le guide limite les données renvoyées à la secrétaire. | PracticeService.patientHistory choisit les requêtes selon les rôles lus en base. Les projections patients exposent les données administratives. | Test d’une lecture clinique refusée, contrôle des rubriques de l’historique. |
| Prix de référence et prix facturé | Le catalogue peut évoluer après une visite. | Enregistrement du prix dans intervention, puis calcul du total dans la transaction de facturation. | Les lignes de 400 et 450 MAD produisent 850 MAD. |
| Deux réservations simultanées | Une lecture préalable seule laisse les deux sessions voir le même créneau libre. | Le service verrouille la ligne du médecin puis vérifie les intersections sous verrou. | Deux connexions physiques, une seule réservation acceptée. |
| Deux paiements simultanés | Les deux opérations peuvent viser le même reliquat. | Verrou de facture et lecture verrouillante des paiements. Référence unique en base. | Sur 550 MAD restants, un seul des deux paiements de 550 MAD aboutit. |
| Impression de facture | Le champ statut figurait dans plusieurs tables après l’ajout des lignes détaillées. | Qualification du statut dans le DAO du document. | Recette rejouée sur MySQL, total et reste relus depuis la projection du document. |

L’intégration a été faite dans le répertoire DentalSoft-Desktop du dépôt de travail. Aucun historique de fusion de branches étudiantes n’est attesté. Pour le sprint suivant, une branche par modification puis un passage du scénario avant fusion constituent la stratégie proposée.

## Méthodes à retrouver pendant le passage

| Besoin | Point d’entrée réel | Contrôle à expliquer |
|---|---|---|
| Session et profil | AuthService.authenticate, logout, updateCurrentProfile, changePassword | Le service compare le hash BCrypt et exige un compte actif. |
| Patient et dossier initial | CabinetService.execute avec PATIENT ; patientHistory | Le patient et le dossier partagent la même transaction. L’index unique porte sur le patient. |
| Agenda et indisponibilités | execute avec BOOK, MOVE, BLOCK ; page avec AGENDA | Deux intervalles se croisent si le début existant précède la fin demandée et si la fin existante suit le début demandé. |
| Consultation | execute avec VISIT, CARE, CLOSE | Une consultation liée à un RDV exige un patient arrivé et cohérent avec le dossier. La clôture verrouille les écritures ultérieures. |
| Ordonnance et certificat | execute avec RX_LINE, RX_OK, CERT_OK ; document | Une ordonnance vide est refusée, la période du certificat est ordonnée. |
| Facture, paiement et reçu | execute avec BILL, VALIDATE, PAY ; document | Total calculé et figé, montants décimaux, référence unique et contrôle du solde. |
| Cabinet, indicateurs | execute avec EXPENSE ; dashboard | Les dates bornent les paiements et charges de la période. |

## Mesures et limites de la recette

Machine Windows équipée d’un Intel Core i5-11400H. JDK 27.0.1.1, MySQL 8.0.46 sur boucle locale, Maven 3.10.0. Benchmark.java ajoute 1 000 patients et 10 000 factures avec paiement aux données de démonstration. Il annule les insertions à la fin de la mesure. Le chronométrage porte sur les services et les lectures JDBC. Les index du schéma figurent dans db/01-auth-patients.sql et db/02-cabinet.sql.

| Essai | Recherche patient | Tableau de bord |
|---|---:|---:|
| 1 | 9,6 ms | 8,8 ms |
| 2 | 4,6 ms | 8,5 ms |
| 3 | 4,0 ms | 8,2 ms |

Les essais automatiques utilisent des données fictives. Une répétition du parcours complet au clavier et à la souris sur le poste de l’école et une sortie sur l’imprimante choisie restent à réaliser. Le binôme doit également confirmer l’attribution des modules, les poids et l’avancement personnel avant le passage.
