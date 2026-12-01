**Version de bureau pour l’évaluation** — [Lancer DentalSoft Desktop et consulter son guide](DentalSoft-Desktop/README.md). Le texte ci-dessous décrit le prototype web.

**Dépôt complet du binôme** — Ce dépôt partage le projet web (`src/`),
le projet de bureau (`DentalSoft-Desktop/`), la démonstration pédagogique
(`demo-dentalpro/`) et les documents (`docs/`). Consulter le
[guide de collaboration Git](CONTRIBUTING.md) pour travailler avec GitHub Desktop.
Sur le poste de Zakaria, utiliser la copie `C:\Users\zikor\OneDrive\Bureau\dental`.

# DentalSoft — gestion de cabinet dentaire (V1)

Application web de gestion d’un cabinet dentaire : dossier patient unique,
planning sans chevauchement, consultation reliée aux actes puis à la facture,
encaissement et journal d’audit.

| Élément | Choix |
|---|---|
| Langage | Java 25 |
| Framework | Spring Boot 4.1.1 (Web, Thymeleaf, Data JPA, Security, Validation) |
| Base | MySQL 8 (`utf8mb4`) — schéma SQL fourni, `ddl-auto=validate` |
| Build | Maven Wrapper (`mvnw.cmd` sous Windows, `./mvnw` sous Linux/macOS) |
| Interface | Français, Thymeleaf sans logique métier, cible bureau (≥ 1440 × 900) |

Le cahier des charges, les maquettes et le schéma de référence sont dans
[`docs/`](docs/) : `docs/latex/DentalSoft.tex` (exigences BF-xx / BNF-xx),
`docs/maquettes/` et `docs/schema-mysql.sql` (**source de vérité** du modèle).

---

## 1. Prérequis

- **JDK 25** (`java -version`).
- **MySQL 8** démarré sur `localhost:3306` (installation locale ou conteneur).
- **PowerShell** (exemples Windows) ou un shell POSIX.
- Aucun secret n’est stocké dans le dépôt : tout passe par des variables
  d’environnement (BNF-S1, BNF-S8).

Le wrapper Maven télécharge Maven et les dépendances au premier lancement.

---

## 2. Préparer la base

Le schéma crée la base `dentalsoft` en `utf8mb4`, les tables et les
contraintes (PK, FK, UNIQUE, CHECK). Aucun jeu de données n’est inséré.

```powershell
# PowerShell : la redirection « < » n'existe pas, on passe par cmd.
cmd /c "mysql -u root -p --default-character-set=utf8mb4 < docs\schema-mysql.sql"
```

Vérification rapide :

```powershell
mysql -u root -p -e "USE dentalsoft; SHOW TABLES;"
```

> Le schéma doit être chargé **avant** le premier démarrage : Hibernate
> valide le modèle (`spring.jpa.hibernate.ddl-auto=validate`) et refuse de
> démarrer si une table ou une colonne manque. Il ne crée jamais rien.

---

## 3. Variables d’environnement

| Variable | Rôle | Défaut |
|---|---|---|
| `MYSQL_USER` | Compte MySQL | `root` |
| `MYSQL_PASSWORD` | Mot de passe MySQL | vide |
| `ADMIN_INITIAL_PASSWORD` | Mot de passe du premier administrateur (8 caractères minimum) | vide → aucun compte créé |
| `REMEMBER_ME_KEY` | Clé de signature des jetons « rester connecté » (BNF-S1) | vide → clé aléatoire par démarrage (jetons invalidés au redémarrage) |

Exemple PowerShell :

```powershell
$env:MYSQL_USER = "dentalsoft"
$env:MYSQL_PASSWORD = "mot-de-passe-local"
$env:ADMIN_INITIAL_PASSWORD = "un-mot-de-passe-solide"
```

L’URL JDBC est définie dans `src/main/resources/application.properties`
(`jdbc:mysql://localhost:3306/dentalsoft`). Elle reste surchargeable par la
variable Spring standard `SPRING_DATASOURCE_URL`.

---

## 4. Démarrer

```powershell
.\mvnw.cmd spring-boot:run
```

Ouvrir <http://localhost:8080> → page de connexion.

### Premier compte

Au démarrage, si **aucun** utilisateur n’existe et que
`ADMIN_INITIAL_PASSWORD` est renseigné, `AdminBootstrapRunner` crée :

- e-mail : `admin@dentalsoft.local`
- mot de passe : la valeur de `ADMIN_INITIAL_PASSWORD`

puis journalise la création sans jamais afficher le secret. **Changez ce mot
de passe après la première connexion** (Administration → Comptes du
personnel). Si la variable est absente ou trop courte, aucun compte n’est
créé et un avertissement (sans secret) est écrit dans les logs.

Les autres comptes (dentistes, secrétaires) se créent depuis
**Administration → Comptes du personnel**. Il n’y a pas de jeu de
démonstration livré : les données de recette se saisissent via l’interface.

---

## 5. Rôles et droits (matrice §3.2)

| Domaine | Administrateur | Dentiste | Secrétaire |
|---|---|---|---|
| Patients (création, modification, recherche, dossier) | oui | oui | oui |
| Archivage d’une fiche (BF-15) | oui | non | oui |
| Rendez-vous (planning, création, report, annulation) | oui | oui | oui |
| Marquer honoré / absent (BF-24) | non | oui | oui |
| Consultation : lecture | oui | oui | non |
| Consultation : écriture clinique et actes (BF-31/32) | non | oui | non |
| Émission de facture (BF-40) | oui | oui | oui |
| Encaissement (BF-43) et impression (BF-46) | oui | non | oui |
| Annulation / régularisation de facture (BF-45/47) | oui | non | non |
| Comptes du personnel, catalogue d’actes, journal d’audit | oui | non | non |
| Tableau de bord : impayés (BF-51) | oui | non | oui |
| Tableau de bord : patients récents (BF-52) | oui | non | non |

Le dentiste ne voit que **son** activité au tableau de bord (BF-50) ; le
planning reste partagé entre praticiens (filtre par praticien, BF-25). Le
contrôle est appliqué côté serveur dans `SecurityConfig` (BNF-S2) ; le
masquage des menus n’est qu’un confort.

---

## 6. Vérifier la construction

```powershell
# Compilation + packaging, sans base de données.
.\mvnw.cmd -DskipTests clean package

# Tests unitaires purs (aucun contexte Spring, aucune base requise).
.\mvnw.cmd "-Dtest=MontantsTest,LabelsTest,JournalAuditServiceTest,RendezVousServiceTest" test
```

`mvnw test` complet exécute aussi `DentalSoftApplicationTests`, qui démarre
le contexte Spring et donc **nécessite MySQL** (schéma chargé, variables
d’environnement définies).

La recette fonctionnelle manuelle (parcours et résultats attendus) est
décrite dans [`docs/recette.md`](docs/recette.md).

---

## 7. Sécurité et audit

- Mots de passe hachés **BCrypt**, jamais stockés ni journalisés en clair.
- CSRF actif sur tous les formulaires (jeton injecté par Thymeleaf).
- Session expirée après 30 minutes d’inactivité (durée non spécifiée par le
  cahier des charges — hypothèse assumée), cookie `HttpOnly` + `SameSite=Lax`.
- Journal d’audit en **ajout seul** (table `journal_audit`, BNF-S5) :
  échecs de connexion, ouverture de dossier, création/modification/
  annulation/statut de rendez-vous, émission/encaissement/annulation/
  régularisation de facture. Aucun secret, aucune donnée bancaire, aucun
  contenu clinique détaillé.
- Écran **Administration → Journal d’audit** réservé à l’administrateur,
  paginé à 20 lignes par page (BNF-P3), du plus récent au plus ancien.

---

## 8. Structure du projet

```
src/main/java/com/dentalsoft/
  config/        sécurité, beans applicatifs
  domain/        entités JPA et énumérations (alignées sur le schéma SQL)
  repository/    Spring Data JPA (requêtes groupées, pas de N+1)
  service/       règles métier, transactions, audit
  security/      UserDetails, bootstrap admin, écouteur d’échecs
  web/           contrôleurs, formulaires, formatage (Labels, Montants)
src/main/resources/
  templates/     vues Thymeleaf (français, sans logique)
  static/        CSS et logo
  application.properties
src/test/java/   tests unitaires purs
docs/            cahier des charges (LaTeX), maquettes, schéma MySQL, recette
```

---

## 9. Limites assumées de la V1

- **Pas d’échéance de facture** : le schéma ne contient pas de date
  d’échéance ; l’alerte « échue depuis X jours » de la maquette n’est donc
  pas reprise. Les impayés sont les factures dont le solde (total − Σ
  paiements) est strictement positif.
- **Pas de suppression physique** : patients et comptes sont archivés ou
  désactivés, l’historique et le journal d’audit sont conservés.
- **Pas de jeu de démonstration** : les comptes se créent via l’interface
  d’administration ; aucun mot de passe de démo n’est versionné.
- **Clé « remember-me »** : la clé de signature n'est plus codée en dur.
  Elle se règle par la variable d'environnement `REMEMBER_ME_KEY`
  (BNF-S1) ; laissée vide, Spring Security en génère une aléatoire à
  chaque démarrage — sûre par défaut, mais les jetons ne survivent alors
  pas à un redémarrage. Renseigner une valeur stable et secrète en
  production.
- **Identité du cabinet** (nom, adresse, SIRET) fixée dans
  `FactureController` pour la V1 ; à externaliser avant mise en production,
  avec les mentions légales (hors périmètre §1.3).
- **Bureau uniquement** : cible ≥ 1440 × 900 ; mobile hors V1 (BNF-E5).
- **Pas d’envoi d’e-mail/SMS**, pas d’export comptable, pas de portail
  patient, pas de gestion de stock — hors périmètre du cahier des charges.
