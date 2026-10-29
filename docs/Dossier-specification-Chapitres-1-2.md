# Dossier de spécification — DentalSoft

**Application de gestion de cabinet dentaire**

| Élément | Valeur |
|---|---|
| Projet | DentalSoft |
| Type de livrable | Dossier de spécification (Chapitres 1, 2 et 3) |
| Année | 2026–2027 |
| Groupe | *[À compléter : 4 à 6 étudiants, noms et identifiants]* |
| Encadrant | *[À compléter]* |
| Établissement / filière | *[À compléter]* |

> Le chapitre 4 (organisation agile) sera ajouté dans une version ultérieure du dossier.

---

# Chapitre 1 — Cahier des charges

## 1.1 Présentation générale du projet et contexte

DentalSoft est une application web de gestion d’un **cabinet dentaire de taille petite à moyenne** (un à quelques praticiens, une secrétariat, un administrateur). Elle vise à remplacer un fonctionnement encore largement fondé sur l’agenda papier, les fiches patients dispersées et la facturation manuelle.

**Contexte d’usage.** Un cabinet dentaire enchaîne des activités fortement liées : accueil, prise de rendez-vous, constitution du dossier patient, réalisation des actes, prescription, facturation et suivi des paiements. Ces activités partagent les mêmes données (identité du patient, historique clinique, créneaux du praticien). Lorsqu’elles sont gérées dans des supports séparés, les incohérences apparaissent vite : double réservation, dossier incomplet au moment de l’acte, facture déconnectée des soins réellement réalisés.

**Positionnement.** DentalSoft n’est pas un système hospitalier (DPI hospitalier, imagerie DICOM, télétransmission généralisée). C’est un **outil métier de cabinet**, centré sur quatre piliers : patient, planning, dossier clinique, facturation simple.

**Nom du produit.** DentalSoft. L’identité visuelle (logo, slogan, charte) est renvoyée au chapitre 3.

## 1.2 Problématique et solution proposée

### Problématique

Sans outil intégré, le cabinet rencontre des difficultés récurrentes :

1. **Planning fragile.** Les rendez-vous notés sur papier ou dans un agenda non partagé provoquent des chevauchements, des oublis et une mauvaise visibilité de la charge du praticien.
2. **Dossier patient fragmenté.** Identité, antécédents, allergies et historique des actes ne sont pas toujours au même endroit. Le risque opérationnel (geste sans information clinique utile) et le risque administratif (recherche longue) en découlent.
3. **Rupture entre soin et facturation.** Si l’acte n’est pas tracé de façon structurée, la facture se reconstitue de mémoire. Cela favorise les oublis, les montants erronés et l’absence de suivi des impayés.
4. **Droits d’accès flous.** Secrétariat, praticien et administration n’ont pas les mêmes besoins. Un fichier partagé ou un tableur unique ne permet pas de séparer clairement les responsabilités.
5. **Traçabilité insuffisante.** En cas de litige (rendez-vous annulé, paiement contesté), l’historique est difficile à reconstituer.

### Solution proposée

DentalSoft propose une **application web unique**, authentifiée, organisée par rôles, qui :

- centralise le **dossier administratif et clinique** du patient ;
- gère le **planning des rendez-vous** avec contrôle des conflits de créneaux pour un même praticien ;
- permet la **saisie des consultations et des actes** (catalogue tarifaire, dent concernée en notation FDI) ;
- produit une **facture** liée à la consultation et enregistre les **paiements** ;
- journalise les actions sensibles (connexion, modification de rendez-vous, émission de facture).

La solution est conçue pour un usage **intranet / réseau local du cabinet**, accessible depuis un navigateur, sans application mobile native dans le périmètre V1.

## 1.3 Objectifs et périmètre du projet

### Objectifs

| Code | Objectif | Indicateur de réussite (V1) |
|---|---|---|
| O1 | Fiabiliser la prise de rendez-vous | Aucun chevauchement de créneaux pour un même praticien ; statuts de RDV explicites |
| O2 | Disposer d’un dossier patient unique | Fiche patient consultable en moins de quelques clics ; historique des RDV et consultations visible |
| O3 | Relier soin et facturation | Toute facture émise référence une consultation et un patient |
| O4 | Contrôler les accès | Trois rôles distincts ; actions métier refusées hors rôle |
| O5 | Rendre le travail quotidien plus rapide | Parcours secrétaire (accueil → patient → RDV) et parcours dentiste (planning → consultation → actes) sans rupture d’outil |

### Périmètre fonctionnel — inclus (V1)

- Authentification et gestion des comptes utilisateurs.
- Gestion des patients (création, modification, recherche, consultation du dossier).
- Gestion des rendez-vous (création, modification, annulation, honoré / absent).
- Planning journalier / hebdomadaire par praticien.
- Consultations : motif, diagnostic, observations, prescription textuelle.
- Catalogue d’actes dentaires et lignes d’actes (dent, quantité, prix).
- Factures et paiements (espèces, carte, chèque, virement).
- Tableau de bord : RDV du jour, patients récents, factures impayées (indicateurs simples).

### Périmètre — hors V1 (explicitement exclu)

Ces éléments sont souvent demandés « pour faire riche ». Ils alourdissent le projet sans être nécessaires à un livrable académique cohérent. Ils sont **exclus** :

- Portail patient (prise de RDV en ligne par le patient).
- SMS / e-mail de rappel automatique (peut être une évolution).
- Imagerie dentaire (radio, DICOM).
- Télétransmission assurance / tiers payant / normes de facturation nationales complexes.
- Multi-cabinets, multi-sociétés, comptabilité générale.
- Gestion de stock de consommables.
- Module RH (congés, paie).
- Application mobile native.
- Intelligence artificielle (aide au diagnostic, etc.).

**Règle de priorité.** Si le temps manque, on sacrifie d’abord les statistiques avancées du tableau de bord, pas le triplet patient–RDV–consultation.

## 1.4 Acteurs et rôles des utilisateurs

Le **patient** est un acteur métier : il est l’objet des soins. Il **n’a pas de compte** dans la V1. Le représenter comme utilisateur connecté serait un faux besoin : cela impose inscription, mot de passe, RGPD spécifique, et n’apporte rien au scénario « cabinet ».

| Acteur | Type | Description | Accès principal |
|---|---|---|---|
| Administrateur | Utilisateur système | Paramètre l’application, gère les comptes, le catalogue d’actes | Tout, surtout administration |
| Dentiste (praticien) | Utilisateur système | Réalise les soins, tient le dossier clinique, consulte son planning | Dossier clinique, planning, actes, facturation associée |
| Secrétaire | Utilisateur système | Accueille, gère les fiches patients et le planning, encaisse | Patients, RDV, factures/paiements |
| Patient | Acteur métier, non connecté | Bénéficiaire des soins | Aucun accès direct V1 |

### Matrice des droits (V1)

| Fonction | Admin | Dentiste | Secrétaire |
|---|---|---|---|
| Gérer les utilisateurs | Oui | Non | Non |
| Gérer le catalogue d’actes | Oui | Consultation | Consultation |
| CRUD patients | Oui | Oui | Oui |
| Créer / modifier / annuler un RDV | Oui | Oui (son planning) | Oui |
| Saisir une consultation et des actes | Oui | Oui | Non |
| Émettre une facture | Oui | Oui | Oui |
| Enregistrer un paiement | Oui | Consultation | Oui |
| Tableau de bord | Oui | Vue praticien | Vue accueil |

Un dentiste ne voit en écriture clinique **que ses** consultations. Il peut consulter la fiche patient complète (antécédents, allergies) car c’est une information de sécurité des soins. L’administrateur n’est pas un « super-dentiste » : il a les droits techniques ; en pratique clinique, le dentiste reste responsable du contenu médical.

## 1.5 Analyse des besoins fonctionnels

Les besoins sont formulés de façon **testable**. Priorité MoSCoW.

### Authentification et administration

| ID | Besoin | Priorité | Acteur |
|---|---|---|---|
| BF-01 | S’authentifier par e-mail et mot de passe | Must | Tous |
| BF-02 | Se déconnecter ; session expirée après inactivité | Must | Tous |
| BF-03 | Créer, modifier, désactiver un utilisateur (pas de suppression physique si l’utilisateur a déjà produit des données) | Must | Admin |
| BF-04 | Attribuer un rôle unique parmi Admin, Dentiste, Secrétaire | Must | Admin |
| BF-05 | Empêcher la connexion d’un compte désactivé | Must | Système |

### Patients

| ID | Besoin | Priorité | Acteur |
|---|---|---|---|
| BF-10 | Créer une fiche patient (identité, contact, CIN optionnelle, antécédents, allergies) | Must | Secrétaire, Dentiste, Admin |
| BF-11 | Modifier une fiche patient | Must | Secrétaire, Dentiste, Admin |
| BF-12 | Rechercher un patient (nom, prénom, téléphone, CIN) | Must | Secrétaire, Dentiste, Admin |
| BF-13 | Consulter le dossier : identité, RDV, consultations, factures | Must | Secrétaire, Dentiste, Admin |
| BF-14 | Interdire deux patients actifs avec la même CIN lorsque la CIN est renseignée | Must | Système |
| BF-15 | Archiver un patient (inactif) sans perdre l’historique | Should | Admin, Secrétaire |

### Rendez-vous et planning

| ID | Besoin | Priorité | Acteur |
|---|---|---|---|
| BF-20 | Créer un RDV : patient, praticien, début, fin, motif | Must | Secrétaire, Dentiste, Admin |
| BF-21 | Refuser un créneau qui chevauche un autre RDV **non annulé** du même praticien | Must | Système |
| BF-22 | Modifier un RDV (report) | Must | Secrétaire, Dentiste, Admin |
| BF-23 | Annuler un RDV avec motif d’annulation | Must | Secrétaire, Dentiste, Admin |
| BF-24 | Marquer un RDV honoré ou absent | Must | Secrétaire, Dentiste |
| BF-25 | Afficher le planning d’un praticien (jour / semaine) | Must | Secrétaire, Dentiste, Admin |
| BF-26 | Filtrer les RDV par statut | Should | Secrétaire, Dentiste |

**Statuts de rendez-vous :** `PLANIFIE`, `CONFIRME`, `HONORE`, `ABSENT`, `ANNULE`. Un RDV `ANNULE` ne bloque plus le créneau.

### Consultation et actes

| ID | Besoin | Priorité | Acteur |
|---|---|---|---|
| BF-30 | Ouvrir une consultation à partir d’un RDV `HONORE` (lien 1–1) | Must | Dentiste, Admin |
| BF-31 | Saisir motif, diagnostic, observations, prescription (texte) | Must | Dentiste |
| BF-32 | Ajouter des lignes d’actes : acte du catalogue, dent (FDI, optionnelle), quantité, prix | Must | Dentiste |
| BF-33 | Recalculer le montant prévisionnel de la consultation | Must | Système |
| BF-34 | Consulter l’historique clinique d’un patient, chronologique | Must | Dentiste, Admin |
| BF-35 | Administrer le catalogue d’actes (code, libellé, catégorie, prix, durée estimée, actif) | Must | Admin |

La dent est stockée en **notation FDI** (11–18, 21–28, 31–38, 41–48, et dents temporaires 51–85 si besoin). Ce n’est pas un schéma 3D. Un schéma dentaire graphique pourra apparaître en maquette (chapitre 3) mais le modèle de données reste une valeur par ligne d’acte.

### Facturation et paiements

| ID | Besoin | Priorité | Acteur |
|---|---|---|---|
| BF-40 | Générer une facture à partir d’une consultation (lignes d’actes → lignes de facture figées) | Must | Dentiste, Secrétaire, Admin |
| BF-41 | Attribuer un numéro de facture unique et séquentiel | Must | Système |
| BF-42 | Une consultation donne **au plus une** facture non annulée | Must | Système |
| BF-43 | Enregistrer un ou plusieurs paiements partiels | Must | Secrétaire, Admin |
| BF-44 | Calculer le solde : payée, partiellement payée, impayée | Must | Système |
| BF-45 | Annuler une facture (avoir / statut annulé) sans supprimer l’historique | Should | Admin |
| BF-46 | Imprimer / exporter la facture (PDF ou vue imprimable) | Should | Secrétaire, Admin |

Les prix sont **copiés** sur la ligne de facture au moment de l’émission. Modifier le catalogue ensuite ne réécrit pas les factures déjà émises.

### Tableau de bord

| ID | Besoin | Priorité | Acteur |
|---|---|---|---|
| BF-50 | Afficher les RDV du jour pour le praticien connecté (ou tous pour la secrétaire) | Must | Tous |
| BF-51 | Signaler les factures avec solde > 0 | Should | Secrétaire, Admin |
| BF-52 | Compter les patients créés récemment | Could | Admin |

## 1.6 Besoins non fonctionnels

### Sécurité

| ID | Exigence | Niveau |
|---|---|---|
| BNF-S1 | Mots de passe stockés **uniquement hachés** (algorithme adapté type BCrypt / Argon2). Jamais en clair, jamais réversible. | Must |
| BNF-S2 | Contrôle d’accès **côté serveur** sur chaque action (pas seulement masquage de menu). | Must |
| BNF-S3 | Protection CSRF sur les formulaires ; sessions HTTP sécurisées (cookie HttpOnly). | Must |
| BNF-S4 | Les données de santé sont des données sensibles : accès authentifié uniquement ; pas d’URL publique de dossier patient. | Must |
| BNF-S5 | Journal applicatif des actions sensibles (connexion échouée, création/annulation RDV, émission/annulation facture). | Should |
| BNF-S6 | Validation des entrées (taille, format, types) pour limiter injections et données incohérentes. | Must |

**Ce que ce dossier ne promet pas.** Une homologation HDS, un chiffrement de disque imposé, une PKI interne. Ce serait hors réalisme d’un projet étudiant. La V1 vise des **fondamentaux corrects**, pas une certification.

### Ergonomie

| ID | Exigence |
|---|---|
| BNF-E1 | Interface en français. Libellés métier (patient, rendez-vous, acte, facture), pas du jargon technique. |
| BNF-E2 | Parcours secrétaire : recherche patient → fiche → nouveau RDV en enchaînement, sans ressaisie d’identité. |
| BNF-E3 | Messages d’erreur explicites (créneau occupé, CIN déjà utilisée, solde insuffisant). |
| BNF-E4 | Formulaires avec champs obligatoires visibles ; date/heure via sélecteur, pas saisie libre ambiguë. |
| BNF-E5 | Responsive **minimal** : usage cible = écran de bureau du secrétariat et du cabinet. Le mobile n’est pas un objectif V1. |

### Performance

| ID | Exigence | Cible |
|---|---|---|
| BNF-P1 | Temps de réponse des écrans courants (liste patients, planning jour) | < 2 s sur jeu de données de démo (~1 000 patients, ~5 000 RDV) |
| BNF-P2 | Recherche patient | Indexée ; pas de scan complet non paginé |
| BNF-P3 | Pagination des listes | Pages de 20 éléments par défaut |

Ces cibles sont des **objectifs de conception**. Elles devront être vérifiées sur machine de développement, pas présentées comme des mesures déjà effectuées.

### Fiabilité

| ID | Exigence |
|---|---|
| BNF-F1 | Intégrité référentielle en base (clés étrangères). Pas de RDV orphelin. |
| BNF-F2 | Transactions pour : création RDV + contrôle de conflit ; émission de facture + figeage des lignes. |
| BNF-F3 | Sauvegarde : dump MySQL documenté (procédure manuelle V1). Pas de PRA multi-site. |
| BNF-F4 | En cas d’erreur serveur, message utilisateur générique + log technique. Pas de stack trace dans l’UI. |

## 1.7 Contraintes techniques et pédagogiques

### Contraintes pédagogiques

- Livrable de **spécification** avant (ou en parallèle de) l’implémentation.
- Groupe de **4 à 6** étudiants : le périmètre V1 ci-dessus est calibré pour cela. Ajouter un portail patient ou l’imagerie serait une erreur de charge.
- Diagrammes UML aux **conventions standard** (cas d’utilisation, classes, séquences).
- Architecture à expliquer : **3 tiers** et **MVC**, et surtout **comment ils s’articulent** (ce n’est pas la même coupure).
- Organisation agile à documenter au chapitre 4 (hors du présent livrable partiel).
- Rédaction soignée, français correct, un seul dépôt Classroom par le groupe.

### Contraintes techniques retenues

| Contrainte | Choix | Justification |
|---|---|---|
| Langage / runtime | Java 25 | Version installée sur le poste de développement (**Eclipse Adoptium 25.0.3.9**) et version déclarée dans `pom.xml` : en l’état, le build ne compile pas autrement. L’option **Java 21 LTS**, plus prudente pour des salles de TP partagées, reste ouverte si un JDK 21 est disponible et si la baseline de Spring Boot 4.1.1 l’accepte — **non vérifié ici**. À trancher avant le début du développement et à aligner partout d’un seul coup. |
| Cadre applicatif | Spring Boot | Déjà initialisé dans le dépôt `dental` (`com.example.dentalsoft`). |
| Interface | Application web MVC (Thymeleaf) | Meilleur alignement pédagogique 3 tiers + MVC qu’une API + SPA. Une SPA (React/Angular) est plus lourde à justifier et à livrer pour le même périmètre. |
| Persistance | Spring Data JPA + MySQL 8 | SQL relationnel : patients, RDV, factures sont des données relationnelles. Un NoSQL ici serait un choix de mode, pas un besoin. |
| Sécurité | Spring Security | Rôles, session, CSRF. |
| Construction | Maven (wrapper déjà présent) | Standard du starter. |
| Déploiement V1 | Exécution locale (`mvn spring-boot:run`) + MySQL local | Docker est **facultatif** selon le sujet. Utile, pas obligatoire. |

### Contrainte importante sur l’existant

Le projet Maven actuel ne contient que `spring-boot-starter` (pas de web, pas de JPA, pas de sécurité). **Il ne met pas en œuvre ce cahier des charges.** Les chapitres 1–2 décrivent le système **cible**. L’implémentation exigera d’ajouter les dépendances et les packages décrits au chapitre 2.

### Contraintes d’environnement cabinet

- Postes de secrétariat et de cabinet, navigateur récent.
- Une base unique ; pas de mode hors-ligne.
- Fuseau horaire unique du cabinet ; pas de multi-timezone.

---

# Chapitre 2 — Architecture et conception de l’application

## 2.1 Architecture fonctionnelle

L’application est découpée en **modules métier**, pas en « pages ». Un module a une responsabilité, des données, et des interfaces avec les autres.

```mermaid
flowchart LR
  subgraph Presentation
    UI[Interface web Thymeleaf]
  end

  subgraph Modules
    AUTH[Authentification et comptes]
    PAT[Patients]
    RDV[Rendez-vous et planning]
    CLI[Consultations et actes]
    FAC[Facturation et paiements]
    DASH[Tableau de bord]
  end

  UI --> AUTH
  UI --> PAT
  UI --> RDV
  UI --> CLI
  UI --> FAC
  UI --> DASH

  RDV --> PAT
  CLI --> RDV
  CLI --> PAT
  FAC --> CLI
  FAC --> PAT
  DASH --> RDV
  DASH --> FAC
  DASH --> PAT
```

### Responsabilités

| Module | Responsabilité | Ne fait pas |
|---|---|---|
| Authentification et comptes | Login, session, rôles, CRUD utilisateurs, activation | Logique clinique |
| Patients | Identité, contacts, antécédents, recherche, archivage | Planning |
| Rendez-vous et planning | Créneaux, statuts, conflits de calendrier | Diagnostic, actes |
| Consultations et actes | Compte-rendu, catalogue, lignes d’actes, dent FDI | Encaissement |
| Facturation et paiements | Numérotation, figeage des montants, soldes | Soin clinique |
| Tableau de bord | Agrégats du jour / alertes impayés | Écriture métier (il lit les autres modules) |

### Interactions

1. **Secrétariat :** Patients → Rendez-vous. Un RDV **exige** un patient et un praticien existants.
2. **Soin :** Rendez-vous (`HONORE`) → Consultation (1–1). Pas de consultation « dans le vide » en V1 : cela évite les dossiers fantômes.
3. **Facturation :** Consultation + lignes d’actes → Facture. Le module facturation **copie** les montants ; il ne recalcule pas d’après le catalogue plus tard.
4. **Tableau de bord :** lecture seule sur RDV du jour, patients récents, factures ouvertes.

Couplage volontairement **en étoile autour du patient**, avec une séquence imposée RDV → Consultation → Facture. C’est plus strict qu’un logiciel « tout est optionnel », et c’est plus soutenable à implémenter et à tester.

## 2.2 Architecture technique

### 2.2.1 Schéma des couches et composants (3 tiers)

```mermaid
flowchart TB
  subgraph T1["Tier 1 — Présentation"]
    B[Navigateur]
    V[Vues Thymeleaf]
  end

  subgraph T2["Tier 2 — Application Spring Boot"]
    C[Controllers MVC]
    S[Services métier]
    R[Repositories JPA]
    SEC[Spring Security]
  end

  subgraph T3["Tier 3 — Données"]
    DB[(MySQL 8)]
  end

  B --> V
  B --> C
  C --> V
  C --> S
  S --> R
  C --> SEC
  S --> SEC
  R --> DB
```

| Tier | Localisation | Composants | Responsabilité |
|---|---|---|---|
| 1. Présentation | Navigateur | HTML/CSS, formulaires, éventuellement JS léger | Affichage, saisie, navigation |
| 2. Application | Serveur Spring Boot | Controllers, Services, Security, validation | Règles métier, autorisations, orchestration |
| 3. Données | SGBD MySQL | Tables, contraintes, index | Persistance, intégrité |

Les **trois tiers** répondent à la question : *où s’exécute le code ?* Client / serveur d’application / base.

### 2.2.2 Articulation 3 tiers / MVC

Le **MVC** répond à une autre question : *comment le code du serveur d’application est-il organisé ?*

| Pièce MVC | Dans DentalSoft | Tier |
|---|---|---|
| **Model** | Entités JPA, DTO de formulaire, objets métier renvoyés à la vue | Tier 2 (objets) + Tier 3 (tables) |
| **View** | Templates Thymeleaf (`src/main/resources/templates`) | Produites au tier 2, rendues au tier 1 |
| **Controller** | Classes `@Controller` qui reçoivent HTTP, appellent les services, remplissent le `Model`, retournent le nom de vue | Tier 2 |

**Ce qu’il ne faut pas écrire dans le rapport.** « MVC = 3 tiers ». C’est faux.

- On peut faire du 3 tiers **sans** MVC (API REST + client JS : le serveur n’a pas de View au sens HTML).
- On peut faire du MVC **dans** le tier application, ce qui est le cas ici.

**Circulation d’une requête typique**

1. Le navigateur (tier 1) envoie `POST /rendez-vous`.
2. Le **Controller** (MVC, tier 2) authentifie via Spring Security, valide le formulaire (DTO).
3. Le **Service** applique la règle « pas de chevauchement » et ouvre une transaction.
4. Le **Repository** (model persistant) écrit dans MySQL (tier 3).
5. Le Controller renvoie une **View** Thymeleaf (confirmation ou planning).
6. Le HTML est affiché dans le navigateur (tier 1).

Les règles métier (conflit de créneau, unicité de facture) **restent dans les services**, pas dans les contrôleurs ni dans Thymeleaf. Un contrôleur trop intelligent casse MVC ; un script SQL trop intelligent casse le 3e tier (règles dupliquées et difficiles à tester).

### 2.2.3 Technologies retenues

| Couche | Technologie | Rôle |
|---|---|---|
| Langage | Java 25 | Typage, écosystème Spring (voir §1.7 — version réellement installée sur le poste) |
| Framework | Spring Boot | Conteneur, configuration, exécutable |
| Web MVC | `spring-boot-starter-web` + Thymeleaf | Controllers + vues |
| Validation | Bean Validation (`@Valid`, `@NotNull`, …) | BNF validation |
| Sécurité | Spring Security | BF-01 à BF-05, BNF-S* |
| Persistance | Spring Data JPA / Hibernate | Mapping objet-relationnel |
| SGBD | MySQL 8 | Données |
| Build | Maven Wrapper | Builds reproductibles |
| Tests | `spring-boot-starter-test` | Tests de services et de contexte |

Dépendances **non** retenues en V1 : Spring Cloud, Kafka, Redis, Elasticsearch, React/Angular. Elles n’apportent rien au périmètre et coûtent de l’intégration.

### 2.2.4 Organisation des packages

Package racine existant : `com.example.dentalsoft`.

```
com.example.dentalsoft
├── DentalSoftApplication.java
├── config          → SecurityConfig, configuration JPA / MVC
├── security        → UserDetailsService, hash mot de passe
├── domain          → entités JPA + énumérations
├── repository      → interfaces Spring Data
├── service         → règles métier (une classe principale par module)
├── web             → @Controller, form DTO, advice d’erreurs
│   ├── patient
│   ├── rdv
│   ├── consultation
│   ├── facture
│   └── admin
└── exception       → exceptions métier (CreneauOccupeException, etc.)
```

Ressources :

```
src/main/resources
├── application.properties
├── templates/      → vues Thymeleaf (layout, login, patients, rdv, …)
└── static/         → CSS, images (charte : chapitre 3)
```

**Règle.** `web` ne parle pas à `repository` directement. `service` ne renvoie pas de `ModelAndView`. Cette discipline est ce qui rend le discours « 3 tiers + MVC » vrai dans le code, pas seulement dans le schéma.

### 2.2.5 Accès à la base et circulation des données

1. Propriétés JDBC dans `application.properties` (URL, utilisateur, mot de passe **non commités** en clair dans un dépôt public ; profil `local`).
2. Entité JPA ↔ table. Identifiants techniques `BIGINT` auto-incrémentés.
3. Repository : `JpaRepository` + requêtes dérivées (`findByNomContainingIgnoreCase`, etc.) et requêtes de conflit de créneau.
4. DTO de formulaire ≠ entité : le mot de passe n’est jamais renvoyé à la vue ; les prix de facture ne sont pas l’entité `Acte` live.
5. Transactions `@Transactional` au niveau service pour RDV et facture.

---

## 2.3 Diagramme de cas d’utilisation

**Système :** DentalSoft  
**Acteurs :** Administrateur, Dentiste, Secrétaire

```mermaid
flowchart TB
  subgraph Systeme["DentalSoft"]
    UC01[S'authentifier]
    UC02[Gérer les utilisateurs]
    UC03[Gérer le catalogue d'actes]
    UC10[Gérer les patients]
    UC11[Rechercher un patient]
    UC12[Consulter le dossier patient]
    UC20[Planifier un rendez-vous]
    UC21[Modifier ou reporter un RDV]
    UC22[Annuler un RDV]
    UC23[Marquer honoré ou absent]
    UC24[Consulter le planning]
    UC30[Saisir une consultation]
    UC31[Ajouter des actes]
    UC40[Émettre une facture]
    UC41[Enregistrer un paiement]
    UC50[Consulter le tableau de bord]
  end

  Sec[Secrétaire]
  Den[Dentiste]
  Adm[Administrateur]

  Sec --> UC01
  Den --> UC01
  Adm --> UC01

  Sec --> UC10
  Sec --> UC11
  Sec --> UC12
  Sec --> UC20
  Sec --> UC21
  Sec --> UC22
  Sec --> UC23
  Sec --> UC24
  Sec --> UC40
  Sec --> UC41
  Sec --> UC50

  Den --> UC11
  Den --> UC12
  Den --> UC20
  Den --> UC21
  Den --> UC22
  Den --> UC23
  Den --> UC24
  Den --> UC30
  Den --> UC31
  Den --> UC40
  Den --> UC50

  Adm --> UC02
  Adm --> UC03
  Adm --> UC10
  Adm --> UC24
  Adm --> UC50
```

### Relations include / extend

| Relation | Signification |
|---|---|
| UC20 **include** UC11 | On ne crée pas un RDV sans identifier le patient |
| UC30 **include** UC23 | La consultation V1 part d’un RDV honoré |
| UC30 **include** UC12 | Le dentiste s’appuie sur le dossier (allergies, antécédents) |
| UC40 **include** UC30 | La facture V1 s’appuie sur les actes de la consultation |
| UC21 **extend** UC20 | Le report réutilise les mêmes règles de créneau |
| UC41 **extend** UC40 | Le paiement n’existe que si une facture existe |

### Fiches des cas d’utilisation principaux

**UC20 — Planifier un rendez-vous**

| Rubrique | Contenu |
|---|---|
| Acteurs | Secrétaire (principal), Dentiste |
| Préconditions | Utilisateur authentifié ; patient existant ; praticien actif |
| Scénario nominal | 1. Recherche du patient 2. Choix du praticien et du créneau 3. Saisie du motif 4. Vérification d’absence de chevauchement 5. Enregistrement en `PLANIFIE` 6. Affichage sur le planning |
| Alternatives | Créneau occupé → message, proposition de garder le formulaire. Patient introuvable → création de fiche (UC10) puis retour. |
| Postcondition | Un RDV persistant, visible au planning du praticien |

**UC30 — Saisir une consultation**

| Rubrique | Contenu |
|---|---|
| Acteurs | Dentiste |
| Préconditions | RDV du praticien au statut `HONORE` ; pas déjà de consultation liée |
| Scénario nominal | 1. Ouverture depuis le planning 2. Lecture allergies / antécédents 3. Saisie clinique 4. Ajout d’actes 5. Enregistrement |
| Alternatives | RDV non honoré → refus. Consultation déjà existante → ouverture en modification. |
| Postcondition | Consultation 1–1 avec le RDV ; lignes d’actes persistées |

**UC40 — Émettre une facture**

| Rubrique | Contenu |
|---|---|
| Acteurs | Secrétaire, Dentiste |
| Préconditions | Consultation avec au moins un acte ; aucune facture non annulée déjà liée |
| Scénario nominal | 1. Calcul du total 2. Figeage des lignes 3. Attribution du numéro 4. Statut `EMISE` |
| Alternatives | Consultation sans acte → refus. Facture déjà émise → affichage de l’existante. |
| Postcondition | Facture consultable ; catalogue d’actes non modifié |

---

## 2.4 Diagramme de classes UML

Le diagramme ci-dessous est le **modèle conceptuel d’analyse/conception**, aligné sur les entités JPA. Les classes `*Controller` / `*Service` ne sont pas toutes dessinées : elles suivent un motif unique (un service par agrégat).

```mermaid
classDiagram
    class Utilisateur {
        Long id
        String nom
        String prenom
        String email
        String motDePasseHash
        String telephone
        Role role
        String specialite
        boolean actif
    }

    class Patient {
        Long id
        String nom
        String prenom
        LocalDate dateNaissance
        Sexe sexe
        String cin
        String telephone
        String email
        String adresse
        String groupeSanguin
        String allergies
        String antecedents
        boolean actif
        Instant dateCreation
    }

    class RendezVous {
        Long id
        LocalDateTime debut
        LocalDateTime fin
        String motif
        StatutRdv statut
        String motifAnnulation
    }

    class Consultation {
        Long id
        LocalDateTime date
        String motif
        String diagnostic
        String observations
        String prescription
    }

    class Acte {
        Long id
        String code
        String libelle
        String categorie
        BigDecimal prixUnitaire
        int dureeEstimeeMin
        boolean actif
    }

    class LigneActe {
        Long id
        String dentFdi
        int quantite
        BigDecimal prixUnitaire
        String remarque
    }

    class Facture {
        Long id
        String numero
        LocalDate dateEmission
        BigDecimal montantTotal
        StatutFacture statut
    }

    class LigneFacture {
        Long id
        String designation
        String dentFdi
        int quantite
        BigDecimal prixUnitaire
        BigDecimal montantLigne
    }

    class Paiement {
        Long id
        LocalDateTime date
        BigDecimal montant
        ModePaiement mode
        String reference
    }

    class JournalAudit {
        Long id
        Instant date
        String action
        String details
        String entite
        Long entiteId
    }

    class Role
    class StatutRdv
    class StatutFacture
    class ModePaiement
    class Sexe

    Utilisateur --> Role
    Patient --> Sexe
    RendezVous --> StatutRdv
    Facture --> StatutFacture
    Paiement --> ModePaiement

    Utilisateur "1" --> "*" RendezVous : praticien
    Patient "1" --> "*" RendezVous
    Utilisateur "1" --> "*" RendezVous : creePar
    RendezVous "1" --> "0..1" Consultation
    Utilisateur "1" --> "*" Consultation : praticien
    Patient "1" --> "*" Consultation
    Consultation "1" --> "*" LigneActe
    Acte "1" --> "*" LigneActe
    Consultation "1" --> "0..*" Facture
    Patient "1" --> "*" Facture
    Utilisateur "1" --> "*" Facture : emisePar
    Facture "1" --> "*" LigneFacture
    Facture "1" --> "*" Paiement
    Utilisateur "0..1" --> "*" JournalAudit : auteur
```

### Énumérations

| Enum | Valeurs |
|---|---|
| `Role` | `ADMIN`, `DENTISTE`, `SECRETAIRE` |
| `Sexe` | `F`, `M`, `AUTRE`, `NON_RENSEIGNE` |
| `StatutRdv` | `PLANIFIE`, `CONFIRME`, `HONORE`, `ABSENT`, `ANNULE` |
| `StatutFacture` | `EMISE`, `PARTIELLEMENT_PAYEE`, `PAYEE`, `ANNULEE` |
| `ModePaiement` | `ESPECES`, `CARTE`, `CHEQUE`, `VIREMENT` |

### Contraintes de classes (OCL informel / règles)

- `RendezVous.fin > RendezVous.debut`
- Deux `RendezVous` du même `praticien` avec statut ≠ `ANNULE` ne se chevauchent pas.
- `Consultation` référence exactement un `RendezVous` unique.
- Au plus une facture **non annulée** par `Consultation` ; une facture annulée reste stockée et libère la consultation.
- `somme(Paiement.montant)` d’une facture non annulée ≤ `Facture.montantTotal`
- `LigneActe.quantite >= 1`
- `Utilisateur.email` unique ; `Facture.numero` unique ; `Patient.cin` unique **parmi les patients actifs**.

Les services associés (non détaillés graphiquement) : `AuthService`, `UtilisateurService`, `PatientService`, `RendezVousService`, `ConsultationService`, `FactureService`, `CatalogueActeService`, `DashboardService`.

---

## 2.5 Diagrammes de séquence

Deux scénarios représentatifs, cohérents avec les tiers et le MVC : la prise de rendez-vous (cœur secrétariat) et l’émission de facture après consultation (cœur dentiste + encaissement).

### 2.5.1 Séquence A — Planifier un rendez-vous (UC20)

**Acteur :** Secrétaire  
**Chemin :** Vue `rdv/formulaire` → `RendezVousController` → `RendezVousService` → `RendezVousRepository` + `PatientRepository` → MySQL

```mermaid
sequenceDiagram
    autonumber
    actor Sec as Secrétaire
    participant V as Vue Thymeleaf
    participant C as RendezVousController
    participant Secu as Spring Security
    participant S as RendezVousService
    participant PR as PatientRepository
    participant RR as RendezVousRepository
    participant DB as MySQL

    Sec->>V: Saisit patient, praticien, créneau, motif
    Sec->>C: POST /rendez-vous
    C->>Secu: Vérifie rôle SECRETAIRE ou DENTISTE
    Secu-->>C: Autorisé
    C->>C: @Valid RendezVousForm
    alt formulaire invalide
        C->>V: Redisplay + erreurs
    else formulaire valide
        C->>S: creer(form)
        S->>PR: findById(patientId)
        PR->>DB: SELECT patient
        DB-->>PR: ligne
        PR-->>S: Patient
        alt patient absent ou inactif
            S-->>C: PatientInconnuException
            C->>V: Message métier
        else patient ok
            S->>RR: existsChevauchement(praticien, debut, fin)
            RR->>DB: SELECT conflits
            DB-->>RR: 0..n
            alt conflit
                S-->>C: CreneauOccupeException
                C->>V: "Créneau déjà occupé"
            else libre
                S->>RR: save(rdv PLANIFIE)
                RR->>DB: INSERT rendez_vous
                DB-->>RR: id
                RR-->>S: RendezVous
                S-->>C: rdv créé
                C->>V: Redirect planning + message succès
            end
        end
    end
```

Ce diagramme montre **où** vit la règle de conflit : dans le **service**, à l’intérieur d’une transaction, pas dans la vue.

### 2.5.2 Séquence B — Émettre une facture après consultation (UC40)

**Acteurs :** Dentiste (consultation déjà saisie) puis Secrétaire (émission / encaissement). Le diagramme commence au moment de l’émission, cohérent avec l’architecture : le module facturation lit la consultation, ne la réécrit pas.

```mermaid
sequenceDiagram
    autonumber
    actor Sec as Secrétaire
    participant C as FactureController
    participant FS as FactureService
    participant CS as ConsultationService
    participant FR as FactureRepository
    participant DB as MySQL

    Sec->>C: POST /consultations/{id}/facture
    C->>FS: emettrePourConsultation(id)
    FS->>CS: getAvecLignes(id)
    CS->>DB: SELECT consultation + lignes_actes
    DB-->>CS: agrégat
    CS-->>FS: Consultation

    alt déjà une facture non annulée
        FS-->>C: FactureDejaEmiseException
        C-->>Sec: Redirection vers facture existante
    else aucune ligne d'acte
        FS-->>C: ConsultationSansActeException
        C-->>Sec: Erreur métier
    else ok
        FS->>FS: Copie lignes, calcule total, génère numéro
        FS->>FR: save(facture EMISE + lignes)
        FR->>DB: INSERT facture, lignes_facture
        DB-->>FR: ok
        FR-->>FS: Facture
        FS-->>C: facture
        C-->>Sec: Vue facture + impression
    end
```

La **copie des lignes** est volontaire : c’est le point d’articulation Consultation → Facturation décrit en 2.1. Modifier le prix d’un acte au catalogue n’altère pas les factures passées.

---

## 2.6 Schéma de base de données

### 2.6.1 Modèle logique (tables, PK, FK)

```mermaid
erDiagram
    UTILISATEUR ||--o{ RENDEZ_VOUS : praticien
    UTILISATEUR ||--o{ RENDEZ_VOUS : cree_par
    PATIENT ||--o{ RENDEZ_VOUS : a
    RENDEZ_VOUS ||--o| CONSULTATION : ouvre
    UTILISATEUR ||--o{ CONSULTATION : praticien
    PATIENT ||--o{ CONSULTATION : concerne
    CONSULTATION ||--o{ LIGNE_ACTE : contient
    ACTE ||--o{ LIGNE_ACTE : type
    CONSULTATION ||--o{ FACTURE : facturee
    PATIENT ||--o{ FACTURE : recoit
    UTILISATEUR ||--o{ FACTURE : emise_par
    FACTURE ||--o{ LIGNE_FACTURE : detaille
    FACTURE ||--o{ PAIEMENT : recouvre
    UTILISATEUR ||--o{ JOURNAL_AUDIT : auteur

    UTILISATEUR {
        BIGINT id PK
        VARCHAR nom
        VARCHAR prenom
        VARCHAR email UK
        VARCHAR mot_de_passe_hash
        VARCHAR telephone
        VARCHAR role
        VARCHAR specialite
        BOOLEAN actif
    }

    PATIENT {
        BIGINT id PK
        VARCHAR nom
        VARCHAR prenom
        DATE date_naissance
        VARCHAR sexe
        VARCHAR cin
        VARCHAR telephone
        VARCHAR email
        VARCHAR adresse
        VARCHAR groupe_sanguin
        TEXT allergies
        TEXT antecedents
        BOOLEAN actif
        VARCHAR cin_active UK
        TIMESTAMP date_creation
        TIMESTAMP date_modification
    }

    RENDEZ_VOUS {
        BIGINT id PK
        BIGINT patient_id FK
        BIGINT praticien_id FK
        BIGINT cree_par_id FK
        DATETIME debut
        DATETIME fin
        VARCHAR motif
        VARCHAR statut
        VARCHAR motif_annulation
    }

    CONSULTATION {
        BIGINT id PK
        BIGINT rendez_vous_id FK
        BIGINT patient_id FK
        BIGINT praticien_id FK
        DATETIME date
        TEXT motif
        TEXT diagnostic
        TEXT observations
        TEXT prescription
    }

    ACTE {
        BIGINT id PK
        VARCHAR code UK
        VARCHAR libelle
        VARCHAR categorie
        DECIMAL prix_unitaire
        INT duree_estimee_min
        BOOLEAN actif
    }

    LIGNE_ACTE {
        BIGINT id PK
        BIGINT consultation_id FK
        BIGINT acte_id FK
        VARCHAR dent_fdi
        INT quantite
        DECIMAL prix_unitaire
        VARCHAR remarque
    }

    FACTURE {
        BIGINT id PK
        VARCHAR numero UK
        BIGINT patient_id FK
        BIGINT consultation_id FK
        BIGINT emise_par_id FK
        DATE date_emission
        DECIMAL montant_total
        VARCHAR statut
        BIGINT consultation_active_id
    }

    LIGNE_FACTURE {
        BIGINT id PK
        BIGINT facture_id FK
        VARCHAR designation
        VARCHAR dent_fdi
        INT quantite
        DECIMAL prix_unitaire
        DECIMAL montant_ligne
    }

    PAIEMENT {
        BIGINT id PK
        BIGINT facture_id FK
        DATETIME date
        DECIMAL montant
        VARCHAR mode
        VARCHAR reference
    }

    JOURNAL_AUDIT {
        BIGINT id PK
        BIGINT utilisateur_id FK
        TIMESTAMP date
        VARCHAR action
        VARCHAR entite
        BIGINT entite_id
        TEXT details
    }
```

### 2.6.2 Contraintes principales

| Table | Contrainte |
|---|---|
| `utilisateur` | PK `id` ; UNIQUE `email` ; `role` IN enum ; `actif` NOT NULL |
| `patient` | PK `id` ; `nom`, `prenom` NOT NULL ; UNIQUE `cin_active` = `cin` si `actif = TRUE`, sinon `NULL` (BF-14 sur les actifs, BF-15 sur l’archivage — voir `schema-mysql.sql`) ; index simple sur `cin` pour la recherche |
| `rendez_vous` | PK `id` ; FK `patient_id` → `patient(id)` ; FK `praticien_id` → `utilisateur(id)` ; FK `cree_par_id` → `utilisateur(id)` ; CHECK `fin > debut` |
| `consultation` | PK `id` ; UNIQUE `rendez_vous_id` (1–1) ; FK patient, praticien |
| `acte` | UNIQUE `code` |
| `ligne_acte` | FK consultation ON DELETE CASCADE ; FK acte RESTRICT ; CHECK `quantite >= 1` |
| `facture` | UNIQUE `numero` ; `consultation_id` NOT NULL (FK) ; UNIQUE `consultation_active_id` = `consultation_id` si `statut ≠ ANNULEE`, sinon `NULL` — c’est BF-42 « au plus une facture **non annulée** » appliqué en base, tout en laissant BF-45 conserver plusieurs factures annulées ; FK patient, emise_par |
| `ligne_facture` | FK facture ON DELETE CASCADE ; pas de FK vers `acte` (figeage) |
| `paiement` | FK facture RESTRICT ; CHECK `montant > 0` |
| `journal_audit` | FK utilisateur SET NULL si compte désactivé plus tard |

**Index**

- `patient (nom, prenom)`, `patient (telephone)`, `patient (cin)`
- `rendez_vous (praticien_id, debut)`, `rendez_vous (patient_id, debut)`
- `facture (statut)`, `facture (patient_id)`

**Intégrité du planning.** Le CHECK SQL ne suffit pas à interdire les chevauchements. La règle est appliquée **en transaction** dans `RendezVousService` (SELECT des RDV du praticien dont `[debut, fin)` intersecte le créneau demandé, statut ≠ `ANNULE`). En V1, on documente cette limite : pas de verrou applicatif distribué ; un seul serveur d’application.

### 2.6.3 Dictionnaire de données (extrait utile)

| Attribut | Table | Type | Règle |
|---|---|---|---|
| `email` | utilisateur | VARCHAR(180) | Login ; unique ; format e-mail |
| `mot_de_passe_hash` | utilisateur | VARCHAR(100) | Hash ; jamais affiché |
| `cin` | patient | VARCHAR(20) | Optionnel ; unique si présent |
| `dent_fdi` | ligne_acte | VARCHAR(2) | Ex. `16`, `21` ; nullable (acte global) |
| `numero` | facture | VARCHAR(20) | Ex. `FA-2026-000123` |
| `prix_unitaire` | ligne_facture | DECIMAL(10,2) | Copie à l’émission |

---

## Annexes du chapitre 2

### A. Choix tranchés (pour éviter le flou à l’oral)

| Sujet | Décision | Pourquoi pas l’alternative |
|---|---|---|
| SPA React vs Thymeleaf | Thymeleaf MVC | Le sujet demande d’articuler 3 tiers **et** MVC. Une SPA déplace la vue hors du serveur et complique le groupe. |
| Patient connecté | Non en V1 | Besoin réel de cabinet = staff. Un portail est un second produit. |
| RDV sans patient | Interdit | Évite les « créneaux fantômes » impossibles à facturer proprement. |
| Facture sans consultation | Interdite en V1 | Garantit la traçabilité soin → paiement. |
| Multi-praticiens | Oui (N dentistes) | Un cabinet n’est pas toujours un solo. Le conflit de créneau est **par praticien**. |
| Stock / radio / SMS | Hors V1 | Charge non tenable et hors du cœur évalué. |

### B. Tracé d’évaluation (ce que le correcteur doit pouvoir cocher)

- Besoins numérotés, acteurs, périmètre **avec exclusions**.
- Modules + interactions.
- 3 tiers **et** MVC expliqués comme deux grilles, pas comme des synonymes.
- Packages alignés sur le code cible.
- UC, classes, 2 séquences, MCD avec PK/FK/contraintes.

### C. Points encore ouverts — à ne pas inventer dans le rapport

- Noms des membres du groupe, encadrant, établissement.
- Dates réelles des sprints (chapitre 4).
- Charte graphique (chapitre 3).
- Jeu de données de démonstration réel du cabinet (aucun cabinet partenaire n’est défini ici).
- Contrainte d’environnement exacte des TP (version JDK imposée ou non).

---

*Fin des chapitres 1 et 2. Les chapitres 3 et 4 ne font pas partie de cette version.*
