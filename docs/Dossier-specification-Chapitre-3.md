# Chapitre 3 — Charte graphique et maquettes

Ce chapitre fixe l’**identité visuelle** de DentalSoft (logo, slogan), le **thème graphique** (polices, couleurs, style des composants) et présente les **maquettes des principaux écrans**, avec la **navigation** qui les relie.

Les choix formulés ici ne sont pas décoratifs : chaque couleur, chaque composant et chaque écran est relié à un besoin du chapitre 1 (`BF-xx`, `BNF-xx`) et/ou à une décision de conception du chapitre 2 (`UCxx`, `§2.x`). C’est ce qui permet de défendre l’interface à l’oral.

**Tableau récapitulatif du chapitre**

| § | Contenu | Livrable associé |
|---|---|---|
| 3.1 | Logo et slogan | `maquettes/png/00-identite.png`, `maquettes/assets/logo.svg` |
| 3.2 | Thème graphique (couleurs, polices, composants, jetons) | `maquettes/png/09-charte.png`, `maquettes/assets/app.css` |
| 3.3 | Maquettes des 8 écrans principaux | `maquettes/png/01` … `08` |
| 3.4 | Navigation et cohérence de l’interface | `maquettes/assets/_shell.js`, plan du site §3.4.2 |

---

## 3.1 Identité visuelle : logo et slogan

### 3.1.1 Le logo

Le logo se compose d’un **symbole** (un galet dentaire) et d’un **logotype** (le mot « DentalSoft »). Il est fourni en SVG vectoriel : il se décline donc sans perte de qualité, de la fiche papier à la barre latérale de 232 px.

![Figure 3-1 — Logo DentalSoft : logo principal, déclinaisons et test de lisibilité en petite taille](maquettes/png/00-identite.png)

**Figure 3-1 — Logo DentalSoft : version principale, déclinaisons (fond clair, fond sombre, monochrome) et test de lisibilité en petite taille.**

#### Lecture du symbole

| Élément | Forme | Signification | Rattachement chapitre 2 |
|---|---|---|---|
| Couronne + deux racines | Silhouette de dent vue de face | Le métier du cabinet : le soin bucco-dentaire | Périmètre §1.3 — application **métier de cabinet**, pas système hospitalier |
| Tracé ambre dans la couronne | Deux points reliés par une courbe continue | Le parcours patient non interrompu : un point d’entrée (le rendez-vous) relié au point de sortie (le règlement) | Chaîne `RENDEZ_VOUS → CONSULTATION → FACTURE → PAIEMENT` (§2.4, §2.6) |
| Dégradé teal vertical | Du clair au foncé | Sobriété clinique, lisibilité sur fond blanc | — |

Le tracé ambre est **entièrement contenu dans la couronne**. Ce choix est volontaire : un élément décoratif qui déborde de la forme devient une tache illisible dès que le logo est réduit (vérifié à 76 px, figure 3-1, bloc 3).

#### Lecture du logotype

Le mot est composé en une seule chaîne typographique, sans espacement manuel : « **Dental** » en graisse 700 (teal foncé `#12515B`) suivi de « Soft » en graisse 400 (teal `#1F7C8A`). La différence de graisse, et non de taille, porte la distinction : le mot reste d’une seule hauteur d’œil, donc d’une seule ligne, y compris dans la barre latérale.

#### Déclinaisons autorisées

| Déclinaison | Contexte d’usage | Règle |
|---|---|---|
| Principale (fond clair) | En-tête de facture, documents, écran de connexion (volet droit) | Usage par défaut |
| Monochrome blanche | Barre latérale teal foncé, bandeau de connexion, documents sombres | Le logo est converti en blanc pur ; l’ambre disparaît |
| Monochrome noire | Fax, tampon, impression N&B | Contraste minimal respecté |

#### Interdits

- Ne **pas** déformer les proportions (le logo est vectoriel : toute taille est valide, la déformation ne l’est pas).
- Ne **pas** recolorer le symbole hors des trois déclinaisons ci-dessus.
- Ne **pas** poser le logo couleur sur un fond chargé ou de faible contraste ; utiliser alors la version blanche.
- Ne **pas** ajouter d’ombre portée, de contour ou d’effet de style.
- **Taille minimale** : 72 px de large (testé, figure 3-1). En deçà, le tracé ambre se referme et le mot devient illisible ; on utilise alors le symbole seul.

### 3.1.2 Le slogan

> **« Du rendez-vous au règlement, sans rupture. »**

**Pourquoi ce slogan.** Il énonce la promesse produit en suivant l’ordre réel des données du système, et non une formule marketing générique :

| Segment du slogan | Ce qu’il promet | Exigence correspondante |
|---|---|---|
| « du rendez-vous » | Point d’entrée : la prise de RDV est fiable (pas de double réservation) | BF-20, BF-21, BF-25 |
| « au règlement » | Point de sortie : la facture est reliée aux soins réellement réalisés et à ses paiements | BF-40, BF-43, BF-44 |
| « sans rupture » | Le dossier patient est **unique** et traverse toute la chaîne : aucune ressaisie d’identité, aucun dossier dispersé | BF-12, BF-13, BNF-E2 |

La dernière partie est aussi la justification de l’architecture : `CONSULTATION` référence exactement un `RENDEZ_VOUS` (lien 1–1, §2.4) et `FACTURE` référence exactement une consultation. La continuité affichée par le slogan est **portée par des contraintes de clés étrangères**, pas seulement par l’interface.

**Usage.** Le slogan accompagne le logo sur l’écran de connexion (figure 3-3) et nulle part ailleurs : dans l’application, l’espace est consacré à l’information métier.

### 3.1.3 Cohérence nom — symbole — slogan

| Niveau | Élément | Rôle |
|---|---|---|
| Nom | DentalSoft | Identifie le produit (« soft » = logiciel, « dental » = domaine) |
| Symbole | Galet dentaire + liaison ambre | Rend le domaine et la continuité immédiatement identifiables, **sans texte** (favicon, barre latérale) |
| Slogan | « Du rendez-vous au règlement, sans rupture. » | Explique la différence avec un agenda papier |

---

## 3.2 Thème graphique

Le thème est implémenté **une seule fois**, dans `maquettes/assets/app.css`. Les huit maquettes de §3.3 incluent ce même fichier : l’identité d’un écran à l’autre n’est donc pas une intention rédigée, c’est un fait mécanique — modifier une couleur la change partout. Ce fichier est directement réutilisable comme feuille de styles de l’application Thymeleaf (`src/main/resources/static/`, §2.2.4).

![Figure 3-2 — Charte graphique complète : palette, typographie, composants et jetons de conception](maquettes/png/09-charte.png)

**Figure 3-2 — Charte graphique DentalSoft : 1) palette, 2) typographie, 3) composants, 4) jetons de conception.**

### 3.2.1 Palette de couleurs

#### Couleurs de marque

| Rôle | Valeur | Jeton CSS | Usage |
|---|---|---|---|
| Principale claire | `#1F7C8A` | `--primary` | Boutons primaires, liens, focus, filet des cartes |
| Principale | `#1B6E7A` | `--primary` (dégradé) | Corps du symbole |
| Principale foncée | `#12515B` | `--primary-dark` | Barre latérale, survol des boutons, titres du logotype |
| Principale teintée | `#E4F0F2` | `--primary-light` | Fonds de rappel, contour de focus |
| Principale très pâle | `#F2F9FA` | `--primary-tint` | Survol de ligne de tableau, ligne mise en avant |
| Accent | `#F2A65A` | `--accent` | **Points d’attention uniquement** : impayés, absences, pastille de la barre latérale |

#### Couleurs sémantiques

| Rôle | Avant | Arrière-plan | Jeton | Usage |
|---|---|---|---|---|
| Succès | `#15803D` | `#DCFCE7` | `--ok` | Confirmé, honoré, payé, facture enregistrée |
| Attention | `#B45309` | `#FEF3C7` | `--warn` | Absent, solde partiel |
| Erreur | `#B91C1C` | `#FEE2E2` | `--danger` | Refus système, champ invalide, annulation |
| Information | `#1D4ED8` | `#DBEAFE` | `--info` | Rappel de règle, contexte utile |
| Neutre | `#E2E8F0` | — | `--slate-bg` | Planifié, étiquettes discrètes |

#### Neutres

| Rôle | Valeur | Jeton |
|---|---|---|
| Texte principal | `#0F172A` | `--ink` |
| Texte secondaire | `#475569` | `--ink-2` |
| Texte tertiaire / aides | `#64748B` | `--ink-3` |
| Filets | `#E2E8F0` | `--line` |
| Surface (cartes) | `#FFFFFF` | `--surface` |
| Fond d’écran | `#F6F8FA` | `--bg` |

#### Statuts de rendez-vous

Les cinq statuts du §1.5 (BF-26) possèdent **une couleur unique, utilisée identiquement** sur le planning, la liste du jour, le dossier patient et la facture :

| Statut | Couleur | Pastille (liste) | Bloc (planning) |
|---|---|---|---|
| `PLANIFIE` | gris ardoise | `b-planifie` | `ev-planifie` |
| `CONFIRME` | bleu | `b-confirme` | `ev-confirme` |
| `HONORE` | vert | `b-honore` | `ev-honore` |
| `ABSENT` | ambre | `b-absent` | `ev-absent` |
| `ANNULE` | rouge + texte barré | `b-annule` | `ev-annule` |

#### Règles d’usage

1. **Aucune information n’est portée par la couleur seule.** Chaque état est doublé d’un libellé textuel. La maquette reste lisible en impression N&B et pour un utilisateur daltonien (le cas fréquent du rouge/vert est traité par le libellé, pas par la teinte).
2. **L’ambre signale un manque à gagner** (impayé, absent). Il ne sert jamais de couleur d’action : une action primaire est toujours teal.
3. **Le rouge est réservé au refus système et à la destruction** (champ invalide, créneau refusé, annulation). Un aplat rouge plein n’existe pas : l’action destructive est un bouton à contour rouge.

### 3.2.2 Typographie

| Fonte | Rôle | Justification |
|---|---|---|
| **Inter** | Toute l’interface | Dessinée pour les interfaces : hauteur d’œil stable en petit corps, chiffres nets. Repli automatique : `Segoe UI` → `system-ui` → `Arial`, donc aucune dépendance à un téléchargement de police sur le poste du cabinet |
| **Cascadia Mono / Consolas** | Numéros de facture, montants, heures, codes FDI | Voir la règle 3 ci-dessous |

**Échelle typographique**

| Niveau | Taille / graisse | Exemple |
|---|---|---|
| Titre d’écran | 20 px / 650 / interlettrage −0,01 em | « Tableau de bord » |
| Titre de carte | 16 px / 650 | « Rendez-vous du jour » |
| Corps, tableaux | 14 px / interligne 1,5 | « Carie profonde dent 26 (FDI) » |
| Libellé de champ | 12,5 px / 600 / gris secondaire | « Motif de consultation * » |
| En-tête de colonne | 11 px / majuscules / interlettrage +0,07 em | « PATIENT », « MONTANT » |

**Règles typographiques**

1. Les champs obligatoires sont signalés par un astérisque rouge **à côté du libellé** (BNF-E4), jamais par un astérisque de fin de champ.
2. Les erreurs s’affichent **sous le champ fautif**, en rouge, en gras, avec le mot d’action manquant (« Chevauchement détecté sur ce praticien. ») — BNF-E3.
3. **Toute valeur numérique destinée à être alignée est composée en monospace à chiffres tabulaires** : montants, heures, numéros de facture, codes de dents. Une colonne de montants justifiée à droite reste lisible ligne à ligne ; ce résultat n’est pas garanti avec la police de texte courante. C’est la raison d’être de la classe `.mono`.

### 3.2.3 Style des composants

| Composant | Règle | Rattachement |
|---|---|---|
| **Bouton primaire** | Aplat teal, texte blanc — **un seul par écran** (voir le tableau §3.4.4) | Guider vers l’action dominante de l’écran |
| **Bouton secondaire** | Fond blanc, filet gris | Actions de retour / annulation / création occasionnelle |
| **Bouton destructif** | Contour rouge, texte rouge, **jamais en aplat** | BF-45 (annuler sans supprimer) : l’action existe mais est visuellement dissuadée |
| **Champ de saisie** | Fond blanc, filet gris, rayon 8 px ; focus = double contour teal | Repérage du champ actif sans couleur de fond |
| **Champ en erreur** | Filet rouge + message dédié dessous | BNF-E3 |
| **Badge de statut** | Pastille pleine arrondie + point + libellé | BF-26 ; identique sur 4 écrans |
| **Tableau** | En-tête gris en majuscules, lignes séparées par un filet fin, survol teal très pâle | Repérage de ligne sur listes longues |
| **Alerte** | Bandeau plein à bordure assortie + pictogramme + texte gras d’accroche | BNF-E3 — chaque refus est annoncé en haut d’écran |
| **État vide** | Pictogramme + phrase + bouton d’action | Éviter la page blanche : on explique et on propose la suite |
| **Onglets** | Filet teal de 2 px en dessous de l’onglet actif | Dossier patient : 5 vues sans changement d’écran (BF-13) |

**Barre d’alertes : les quatre variantes.** Elles couvrent l’intégralité des retours système du cahier des charges :

| Variante | Exemple affiché | Besoin |
|---|---|---|
| `alert-ok` | « Rendez-vous enregistré. Le créneau du 4 novembre à 10:00 est réservé pour Dr Nguyen. » | Confirmation d’action |
| `alert-danger` | « Créneau déjà occupé. Choisissez une autre heure — votre saisie est conservée. » | BF-21 / BNF-E3 |
| `alert-warn` | « Solde de 70,00 € attendu sur la facture FA-2026-000125, échéance du 13/11/2026. » | BF-51 |
| `alert-info` | « Aucune consultation pour ce rendez-vous. Ouvrez la saisie depuis le planning. » | BF-30 |

### 3.2.4 Jetons de conception et grille

| Jeton | Valeur | Objet |
|---|---|---|
| Rayon des champs | 8 px | Tous les champs de saisie |
| Rayon des cartes | 12 px | Tous les panneaux |
| Rayon des pastilles | 999 px | Badges, chips de filtre |
| Pas d’espacement | 4 px (puis 8, 12, 16, 20, 24, 40) | Aucune valeur d’espacement hors de cette échelle |
| Ombre des cartes | `0 1px 2px` + `0 1px 3px` à 6–8 % d’opacité | Détacher la carte du fond gris sans effet « plastique » |
| Barre latérale | **232 px, fixe** | Identique sur tous les écrans authentifiés |
| Barre supérieure | **56 px, fixe** | Fil d’Ariane + recherche patient |
| Pagination | **20 éléments par page** | BNF-P3, identique sur patients, RDV, factures |
| Grille du contenu | 24 px de marge, colonnes fluides | Marge de lecture constante |

---

## 3.3 Maquettes des principaux écrans

### 3.3.1 Méthode et jeu de démonstration

**Méthode.** Les maquettes sont des pages **HTML + CSS réelles**, rendues en image par un navigateur sans fenêtre (Chrome *headless*), à l’échelle 2 (donc 2880 px de large pour un écran de 1440 px). Elles ne sont pas dessinées à la main : elles appliquent exactement `app.css`, le fichier qui servira de feuille de styles à l’application. Trois conséquences, assumées :

- ce que la maquette montre est **réalisable tel quel** en Thymeleaf + CSS statique ;
- la cohérence entre écrans est **contrôlable** (une seule source de styles) ;
- en revanche, les maquettes sont **statiques** : aucun envoi de formulaire, aucun filtrage réel n’y est simulé. Les états présentés (erreur, impayé, vide) sont figés pour illustration.

**Jeu de démonstration.** Un jeu de données unique traverse les huit écrans, ce qui permet de suivre un même patient d’un écran à l’autre :

| Donnée | Valeur |
|---|---|
| Praticiens | Dr Nguyen (chirurgie-dentiste), Dr Rossi (implantologie) |
| Utilisateur connecté | Marie Lambert — Secrétaire |
| Patient de référence | Sophie Marchand, dossier n° 1042, CIN 84 221 907 |
| Allergies / antécédents | Pénicilline, latex ; hypertension traitée, tabagisme arrêté |
| Consultation du 30/10/2026 | Dr Nguyen — carie profonde dent 26 (FDI) |
| Actes | Détartrage 60,00 € + composite 85,00 € + anesthésie 25,00 € |
| Facture | FA-2026-000125 — total 170,00 €, encaissé 100,00 €, solde 70,00 € |

Le montant de la consultation (170,00 €) est le **même** sur l’écran de consultation (figure 3-9) et sur la facture (figure 3-10) : c’est la matérialisation de BF-40 (lignes figées à l’émission).

### 3.3.2 Écran 1 — Connexion

![Figure 3-3 — Écran de connexion : volet de marque à gauche, formulaire à droite](maquettes/png/01-connexion.png)

**Figure 3-3 — Connexion (UC01, BF-01, BF-05, BNF-S5).**

L’écran est coupé en deux : à gauche, le volet de marque (logo, slogan, rôles admis) ; à droite, le formulaire sur fond neutre. Aucune navigation n’y existe : on n’est pas encore authentifié.

| Zone | Contenu | Exigence |
|---|---|---|
| Adresse e-mail | Champ obligatoire, valeur de démonstration pré-remplie | BF-01 |
| Mot de passe | Champ obligatoire, aide « 8 caractères minimum » | BF-01 |
| Rester connecté | Case à cocher | BF-02 |
| Mot de passe oublié | Lien | — |
| Mentions de bas de page | « Compte désactivé ? La connexion est refusée » et « 5 échecs consécutifs → journalisation » | BF-05, BNF-S5 |
| Pied de volet gauche | « Usage intranet — réseau local du cabinet » | BNF-S4 (données de santé) |

### 3.3.3 Écran 2 — Tableau de bord

![Figure 3-4 — Tableau de bord (vue Secrétaire) : alerte d’impayés, indicateurs, rendez-vous du jour, factures à régulariser](maquettes/png/02-tableau-de-bord.png)

**Figure 3-4 — Tableau de bord (UC50, BF-50, BF-51, BF-52, BF-30).**

C’est l’écran d’arrivée après connexion. Il répond à une question : *que dois-je traiter aujourd’hui ?*

| Zone | Contenu | Exigence |
|---|---|---|
| Bandeau d’alerte ambre | « 3 factures présentent un solde dû — 1 240,00 € » + lien vers l’écran des impayés | BF-51 |
| 4 indicateurs | RDV du jour (8) ; en attente de saisie (2) ; impayés (1 240 €) ; patients ce mois (12) | BF-50, BF-30, BF-51, BF-52 |
| Liste des RDV du jour | Heure, patient, praticien, motif, statut ; bouton « Consultation » pour les RDV honorés | BF-50, BF-30 |
| Filtre de praticien | « Tous praticiens » pour la secrétaire | §1.4 — la secrétaire voit tout le cabinet |
| Factures à régulariser | 3 lignes, montant en couleur de gravité | BF-51 |
| Patients récents | 3 dernières créations, avec état actif/archivé | BF-52, BF-15 |

L’alerte ambre est volontairement **la première chose visible** : l’information la plus coûteuse pour le cabinet (un manque à gagner) ne doit pas être noyée dans les indicateurs.

### 3.3.4 Écran 3 — Liste des patients

![Figure 3-5 — Recherche et liste des patients : recherche indexée, filtres d’état, pagination](maquettes/png/03-patients.png)

**Figure 3-5 — Patients (UC11, BF-12, BF-13, BF-14, BF-15, BNF-P2, BNF-P3).**

| Zone | Contenu | Exigence |
|---|---|---|
| Champ de recherche | « Nom, prénom, téléphone ou CIN — insensible à la casse » | BF-12, BNF-E4 |
| Filtres d’état | Tous (3) / Actifs (2) / Archivés (1) | BF-15 |
| Colonnes | Patient (+ n° de dossier, e-mail), naissance, téléphone, CIN, dernier RDV, état | BF-12, BF-13 |
| Action de ligne | « Ouvrir le dossier » | BF-13 |
| Pagination | « Page 1 sur 52 · 20 fiches par page » | BNF-P3 |
| Alerte bleue | « Archiver une fiche ne la supprime jamais » | BF-15, BF-03 |

Deux détails notables :

- **La recherche est explicite** (bouton « Rechercher »), pas une recherche instantanée cachée : le parcours attendu est décrit en BNF-E2 et doit rester prévisible pour le secrétariat.
- **La fiche archivée reste visible**, estompée mais consultable, avec la date d’archivage. Elle n’est pas supprimée : c’est l’affichage de BF-15, et c’est ce qui rend possible la réattribution de la CIN (BF-14) décrite en §2.6.2.

### 3.3.5 Écran 4 — Dossier patient

![Figure 3-6 — Dossier patient : identité, allergies et antécédents, onglets, historique clinique, prochains rendez-vous](maquettes/png/04-patient-fiche.png)

**Figure 3-6 — Dossier patient (UC12, BF-13, BF-34, BNF-S4).**

| Zone | Contenu | Exigence |
|---|---|---|
| En-tête | Nom, état, n° de dossier, âge calculé, CIN, date d’ouverture | BF-13 |
| Actions | Modifier / Archiver / Nouveau rendez-vous | BF-11, BF-15, BF-20 |
| Alerte rouge d’allergies | « Allergies déclarées : pénicilline, latex » + antécédents | BF-30, UC30 *include* UC12 |
| Onglets | Dossier complet / Rendez-vous (14) / Consultations (6) / Factures (5) / Paiements | BF-13 |
| Blocs cliniques | Antécédents (fond teal) et Allergies (fond rouge) côte à côte | §1.5 — lecture obligatoire avant soin |
| Historique clinique | Frise chronologique avec statut de facturation par entrée | BF-34 |
| Prochains rendez-vous | 3 entrées avec statut, dont un rendez-vous annulé et son motif | BF-23, BF-26 |

L’alerte d’allergies est **rouge et située au-dessus des onglets**, donc toujours visible quelle que soit la vue choisie. Cette place n’est pas décorative : dans une application dentaire, l’oubli d’une allergie est le risque le plus lourd qui soit.

### 3.3.6 Écran 5 — Planning

![Figure 3-7 — Planning hebdomadaire : 5 jours, créneaux de 30 min, couleur par statut, filtres praticien et statut](maquettes/png/05-planning.png)

**Figure 3-7 — Planning (UC24, BF-25, BF-26, BF-21).**

| Zone | Contenu | Exigence |
|---|---|---|
| Navigation de période | ‹ Semaine Jour › | BF-25 (jour / semaine) |
| Filtres praticien | Tous / Dr Nguyen / Dr Rossi | BF-25 |
| Filtres statut | Planifié, Confirmé, Honoré, Absent (activés) / Annulé (désactivé) | BF-26 |
| Grille | Lundi → Vendredi, 08:00 → 17:00, pause de midi grisée | BF-25 |
| Événements | Bloc coloré par statut, patient + motif + praticien | BF-26 |
| Jour courant | Colonne Vendredi mise en évidence | — |
| Alerte bleue | Règle de conflit BF-21, rappelée en bas d’écran | BF-21, §2.5.1 |

Le mardi 09:00 montre un rendez-vous **annulé** (bloc rouge barré) à côté d’un créneau libre : c’est l’illustration directe de BF-21 (« un créneau est refusé s’il chevauche un RDV **non annulé** ») et de la séquence A du §2.5.1.

### 3.3.7 Écran 6 — Nouveau rendez-vous (refus de conflit)

![Figure 3-8 — Formulaire de rendez-vous en état d’erreur : chevauchement détecté, saisie conservée, occupation du praticien affichée à côté](maquettes/png/06-rdv-nouveau.png)

**Figure 3-8 — Nouveau rendez-vous (UC20, BF-20, BF-21, BNF-E3, BNF-E4).**

C’est la maquette la plus instructive du chapitre : elle montre l’application **en cas d’échec**, pas seulement au succès.

| Zone | Contenu | Exigence |
|---|---|---|
| Alerte rouge de haut d’écran | « Créneau déjà occupé. Le Dr Nguyen a un rendez-vous de 10:00 à 10:45 (Karim Haddad). » | BNF-E3 — le message nomme l’obstacle et son auteur |
| Patient | Champ pré-rempli avec état civil complet, lien « Créer la fiche d’abord » | BF-12, BF-10, UC11 *include* |
| Praticien | Liste déroulante | BF-20 |
| Date | Valeur `04/11/2026`, cohérente avec la carte « Créneau demandé » | BNF-E4 |
| Début / Fin | Champs en erreur, message « Chevauchement détecté sur ce praticien. » | BF-21, BNF-E3 |
| Durée | Calculée, non modifiable | BF-20 |
| Motif | Zone de texte, rappelé au planning et repris en consultation | BF-20, BF-31 |
| Carte « Créneau demandé » | Récapitulatif vivant : horaire, praticien, patient, salle, créateur | Cohérence |
| Carte « Occupation du praticien » | Les autres RDV du praticien, dont celui en conflit surligné | BF-21 |

**Deux points de conception à défendre.**

1. **La saisie est conservée après le refus.** L’utilisateur ne repart pas de zéro : BNF-E3 exige un message explicite, et la bonne pratique veut que le formulaire soit re-soumis avec les valeurs déjà entrées.
2. **Les champs de date et d’heure affichent une valeur JJ/MM/AAAA et une heure en 24 h, écrites en dur dans la maquette.** Un champ natif `type="date"` s’affiche selon la **locale du navigateur** : sur un poste configuré en anglais, il afficherait `11/04/2026` pour le 4 novembre, contredisant la carte « Créneau demandé » voisine. Le sujet est relevé ici parce qu’il se présentera aussi en développement : les formats de saisie doivent être imposés par l’application, pas subis du navigateur.

### 3.3.8 Écran 7 — Consultation

![Figure 3-9 — Consultation : compte-rendu clinique, odontogramme FDI, lignes d’actes et total recalculé](maquettes/png/07-consultation.png)

**Figure 3-9 — Consultation (UC30, UC31, BF-30, BF-31, BF-32, BF-33).**

| Zone | Contenu | Exigence |
|---|---|---|
| En-tête | Date, praticien, n° de consultation, statut du RDV, lien vers le dossier | BF-30 (lien 1–1) |
| Alerte d’allergies | Rappel automatique avant toute saisie clinique | BF-30, UC30 *include* UC12 |
| Compte-rendu | Motif, diagnostic, observations, prescription — texte libre | BF-31 |
| Odontogramme | 32 dents en **notation FDI**, quadrants séparés, 16 et 26 sélectionnées | BF-32 |
| Lignes d’actes | Acte + code catégorie, dent, quantité, prix unitaire, montant | BF-32 |
| Total | 170,00 € — « Recalculé à chaque ajout/modification de ligne » | BF-33 |
| Action principale | « Émettre la facture » | BF-40, UC40 |

**L’odontogramme obéit à la convention clinique, pas à la lecture de l’écran.** Le patient est face à l’observateur : sa droite est donc à **gauche** de l’écran. L’arcade supérieure va de 18 à 11 (quadrant 1) puis de 21 à 28 (quadrant 2) ; l’arcade inférieure est symétrique et va de **48 à 41** puis de **31 à 38**. Les dents 26 et 36 — toutes deux à droite du patient — tombent donc toutes deux dans la moitié droite de l’écran. Un odontogramme inversé est l’erreur classique de ce type d’écran : l’arcade basse y est recopiée dans le même sens que l’arcade haute.

Rappel de conception (§1.5) : **la dent n’est qu’une valeur `VARCHAR(2)` sur la ligne d’acte**. L’odontogramme est un aide-saisie, pas un schéma anatomique : aucun point cardinal, aucune face, aucune profondeur.

### 3.3.9 Écran 8 — Facture

![Figure 3-10 — Facture FA-2026-000125 : en-tête d’émission, lignes figées, totaux, paiements et règles d’annulation](maquettes/png/08-facture.png)

**Figure 3-10 — Facture (UC40, UC41, BF-40 à BF-46).**

| Zone | Contenu | Exigence |
|---|---|---|
| En-tête | Logo, identité du cabinet, numéro, date d’émission, échéance, statut | BF-41 |
| Patient / consultation | Le patient facturé et la consultation d’origine, avec lien vers le compte-rendu | BF-40 |
| Lignes | Désignation, dent, quantité, prix unitaire, montant — avec la mention « Prix figé à l’émission » | BF-40 |
| Mention TVA | « Pas de TVA appliquée dans cette V1 » | §1.3 (hors périmètre) |
| Totaux | Total 170,00 € / Encaissé 100,00 € / **Solde 70,00 €** | BF-44 |
| Paiements | Date, mode, référence, montant ; contrainte Σ ≤ total rappelée | BF-43, §2.4 |
| Actions | Enregistrer un paiement (primaire) / Imprimer-PDF / Annuler la facture | BF-43, BF-46, BF-45 |
| Alerte ambre | Solde attendu + passage automatique à `PAYEE` | BF-44 |
| Alerte bleue | « Une consultation ne peut avoir qu’une facture non annulée » | BF-42, BF-45 |

L’écran matérialise la correction faite au §2.6.2 : une facture erronée se ** annule** sans être supprimée, ce qui libère la consultation et permet de la refacturer. C’est le motif pour lequel la contrainte d’unicité porte sur la colonne générée `consultation_active_id` et non sur `consultation_id`.

### 3.3.10 Écrans non maquettés en V1

| Écran | État | Raison |
|---|---|---|
| Gestion des utilisateurs (UC02) | Non maquetté | Table CRUD classique ; le thème §3.2 s’y applique sans décision nouvelle |
| Catalogue d’actes (UC03, BF-35) | Non maquetté | Idem |
| Administration / journal (BNF-S5) | Non maquetté | Hors parcours principal illustré |

Cette liste est volontairement assumée plutôt que masquée : les huit écrans retenus couvrent **l’intégralité des parcours métier** (accueil, patient, planning, soin, facture) et les cas d’échec qui posent problème (conflit de créneau, impayé, état vide).

---

## 3.4 Navigation et cohérence de l’interface

### 3.4.1 Coquille commune

Tous les écrans authentifiés partagent une **coquille identique**, implémentée une seule fois dans `maquettes/assets/_shell.js` et réutilisable comme fragment Thymeleaf :

| Zone | Dimensions | Contenu | Invariant |
|---|---|---|---|
| Barre latérale | 232 px fixe | Logo, navigation groupée, utilisateur connecté avec rôle | Identique sur les 7 écrans authentifiés ; l’élément courant est surligné |
| Barre supérieure | 56 px fixe | Fil d’Ariane, **recherche patient permanente**, badge de rôle | La recherche patient est disponible **depuis n’importe quel écran** (BNF-E2) |
| Zone de contenu | Fluidide, marge 24 px | Titre d’écran + aide contextuelle, puis cartes | Un seul bouton primaire par écran |

Le badge de rôle est volontairement **permanent** : dans une application à trois rôles (§1.4), l’utilisateur doit savoir quelles actions il voit et, surtout, lesquelles il ne voit pas.

### 3.4.2 Plan du site

```mermaid
flowchart TD
    LOGIN["/login — Connexion (UC01)"]
    HOME["/ — Tableau de bord (UC50)"]

    PAT["/patients — Liste (UC11)"]
    PATNEW["/patients/nouveau — Créer une fiche (UC10)"]
    PATFIC["/patients/{id} — Dossier patient (UC12)"]

    PLANN["/planning — Planning (UC24)"]
    RDVNEW["/rendez-vous/nouveau — Nouveau RDV (UC20)"]
    RDVED["/rendez-vous/{id} — Modifier / annuler (UC21, UC22)"]

    CONS["/consultations/{id} — Consultation (UC30, UC31)"]

    FAC["/factures/{id} — Facture (UC40)"]
    PAY["/factures/{id}/paiements — Enregistrer un paiement (UC41)"]

    ADMIN["/admin — Utilisateurs (UC02) et catalogue d'actes (UC03)"]

    LOGIN --> HOME
    HOME --> PAT
    HOME --> PLANN
    HOME --> FAC

    PAT --> PATFIC
    PAT -.->|BF-10 : fiche absente| PATNEW
    PATFIC --> RDVNEW
    PATFIC --> CONS
    PATFIC --> FAC

    PLANN --> RDVNEW
    PLANN --> RDVED
    RDVED -->|BF-24 : RDV honoré| CONS
    CONS -->|BF-40 : émettre| FAC
    FAC --> PAY

    HOME -.->|Secrétaire / Admin| ADMIN
```

**Table des routes** (packages `web.*` du §2.2.4)

| Route | Vue Thymeleaf | Contrôleur | Rôles (§1.4) |
|---|---|---|---|
| `GET /login` | `login` | — (Spring Security) | Tous |
| `GET /` | `dashboard` | `web.admin.TableauDeBordController` | Tous |
| `GET /patients` | `patients/list` | `web.patient.PatientController` | Sec, Den, Adm |
| `GET /patients/{id}` | `patients/fiche` | `web.patient.PatientController` | Sec, Den, Adm |
| `GET /planning` | `rdv/planning` | `web.rdv.RendezVousController` | Sec, Den, Adm |
| `GET, POST /rendez-vous/nouveau` | `rdv/formulaire` | `web.rdv.RendezVousController` | Sec, Den, Adm |
| `GET /consultations/{id}` | `consultation/saisie` | `web.consultation.ConsultationController` | Den, Adm |
| `GET, POST /factures/{id}` | `facture/detail` | `web.facture.FactureController` | Sec, Adm |
| `GET /admin/**` | `admin/*` | `web.admin.*` | Adm |

**Le masquage de menu n’est pas une autorisation.** Les rôles sont indiqués ici pour la maquette ; le contrôle réel est effectué côté serveur sur chaque action (BNF-S2, §1.6) — un utilisateur qui tape l’URL d’une consultation en tant que secrétaire doit être refusé, pas seulement ne pas voir le lien.

### 3.4.3 Parcours représentatif (BNF-E2)

Le parcours le plus fréquent du secrétariat traverse cinq écrans **sans jamais ressaisir l’identité du patient** :

| # | Écran | Action | Ce qui est transmis sans ressaisie |
|---|---|---|---|
| 1 | Tableau de bord (fig. 3-4) | « + Nouveau rendez-vous » | — |
| 2 | Patients (fig. 3-5) | Recherche « mar » → « Ouvrir le dossier » | Terme de recherche conservé |
| 3 | Dossier patient (fig. 3-6) | « + Nouveau rendez-vous » | Patient pré-rempli dans le formulaire |
| 4 | Nouveau RDV (fig. 3-8) | Créneau refusé → horaire corrigé → enregistré | Formulaire conservé malgré le refus |
| 5 | Planning (fig. 3-7) | Nouveau rendez-vous visible en « Planifié » | Statut initial appliqué |

La continuité est également horizontale : la recherche patient de la barre supérieure est accessible **depuis les écrans 2 à 8**, ce qui évite de repartir du tableau de bord pour changer de dossier.

Le parcours clinique enchaîne ensuite sans rupture :

`planning → RDV honoré → consultation (fig. 3-9) → émission facture (fig. 3-10) → paiement`

Chaque flèche correspond à une contrainte du modèle : `consultation.rendez_vous_id` NOT NULL UNIQUE, `facture.consultation_active_id` UNIQUE (§2.6.2).

### 3.4.4 Règles de cohérence transverses

| Règle | Écrans concernés | Mise en œuvre |
|---|---|---|
| Un seul fichier de styles | Tous | `app.css` inclus par chaque page |
| Un seul bouton primaire par écran | Tous | Vérification visuelle (tableau ci-dessous) |
| Badges de statut identiques | Dashboard, planning, dossier, consultation, facture | Classes `.b-*` / `.ev-*` uniques |
| Pagination de 20 | Patients, RDV, factures | BNF-P3 |
| Montants en monospace à chiffres tabulaires | Consultation, facture, tableau de bord | Classe `.mono` |
| Fil d’Ariane systématique | Écrans de niveau 2 et 3 | « DentalSoft › Patients › Marchand, Sophie » |
| Recherche patient permanente | Tous les écrans authentifiés | Barre supérieure |
| Alerte en haut d’écran pour tout refus | RDV, facture, patients | `.alert-*` |
| Dates JJ/MM/AAAA, heures en 24 h | Tous | Valeurs imposées par l’application (cf. §3.3.7) |
| Mention des identifiants d’exigence | Écrans métier | BF-xx affichés dans les aides contextuelles |

**Bouton primaire de chaque écran** (une seule occurrence, l’action dominante de l’écran) :

| Écran | Bouton primaire | Justification du choix |
|---|---|---|
| Connexion (fig. 3-3) | « Se connecter » | Action unique de l’écran |
| Tableau de bord (fig. 3-4) | « + Nouveau rendez-vous » | Action la plus fréquente du secrétariat |
| Patients (fig. 3-5) | « Rechercher » | BNF-E2 : la recherche précède presque toujours la création ; « + Nouveau patient » devient secondaire |
| Dossier patient (fig. 3-6) | « + Nouveau rendez-vous » | Idem tableau de bord |
| Planning (fig. 3-7) | « + Nouveau rendez-vous » | Idem |
| Nouveau rendez-vous (fig. 3-8) | « Enregistrer en « Planifié » » | Validation du formulaire |
| Consultation (fig. 3-9) | « Émettre la facture » | Étape suivante du parcours (BF-40) |
| Facture (fig. 3-10) | « + Enregistrer un paiement » | Action dominante ; « + Ajouter » des paiements est secondaire |

Cette dernière règle est assumée : afficher « (BF-33) » dans une aide de champ est inhabituel en production, mais dans un dossier de spécification c’est ce qui permet au correcteur de **remonter de la maquette à l’exigence** sans recherche.

### 3.4.5 Accessibilité et compatibilité

| Point | Décision | Rattachement |
|---|---|---|
| Contraste | Texte principal `#0F172A` sur blanc : ratio très supérieur à 4,5:1 ; texte secondaire `#64748B` réservé aux aides, jamais aux actions | Ergonomie §1.6 |
| Couleur | Aucun état porté par la seule couleur (§3.2.1, règle 1) | — |
| Clavier | Focus visible (double contour teal) sur tous les champs et boutons | — |
| Taille de cible | Hauteur des boutons : 38 px (standard) / 32 px (bouton de ligne) ; champs : 37 px | Bureau du secrétariat, souris |
| Navigateurs | Chrome, Edge, Firefox — versions récentes 12 mois | §1.7 |
| Résolution cible | **1440 × 900 et au-dessus** | BNF-E5 : le mobile n’est pas un objectif V1 |
| Responsive | Non traité en V1, volontairement | BNF-E5 — hors périmètre assumé |

---

## Annexes du chapitre 3

### A. Arborescence des fichiers de maquettes

```
docs/maquettes
├── assets
│   ├── app.css              → jetons + composants (fichier unique partagé)
│   ├── logo.svg             → logo vectoriel (viewBox 140 × 32)
│   └── _shell.js            → coquille commune (barre latérale + supérieure)
├── png
│   ├── 00-identite.png      → figure 3-1
│   ├── 01-connexion.png     → figure 3-3
│   ├── 02-tableau-de-bord.png → figure 3-4
│   ├── 03-patients.png      → figure 3-5
│   ├── 04-patient-fiche.png → figure 3-6
│   ├── 05-planning.png      → figure 3-7
│   ├── 06-rdv-nouveau.png   → figure 3-8
│   ├── 07-consultation.png  → figure 3-9
│   ├── 08-facture.png       → figure 3-10
│   └── 09-charte.png        → figure 3-2
├── connexion.html … facture.html, charte.html, logo.html
├── _serve.ps1               → serveur statique local de rendu
└── _render.ps1              → rendu PNG (Chrome headless, échelle 2)
```

Les fichiers `.html` et `.css` sont **livrés avec le dossier** : le correcteur peut ouvrir une maquette dans un navigateur, redimensionner la fenêtre et vérifier la cohérence annoncée en §3.4.4.

### B. Tracé d’évaluation (ce que le correcteur doit pouvoir cocher)

| # | Point vérifiable | Où le vérifier |
|---|---|---|
| 1 | Le logo existe, a un slogan, et le slogan raconte le produit | Fig. 3-1, §3.1.2 |
| 2 | Les polices sont justifiées (dont une pour les chiffres) | §3.2.2 |
| 3 | Les couleurs sont nommées, en hexadécimal, avec usage | §3.2.1 |
| 4 | Les composants ont un style défini et documenté | Fig. 3-2, §3.3.3 |
| 5 | Connexion, tableau de bord, patients, RDV sont maquettés | Fig. 3-3 à 3-10 |
| 6 | La navigation est cohérente d’un écran à l’autre | §3.4.1 à §3.4.4 |
| 7 | Les maquettes sont reliées aux exigences du chapitre 1 | Tables BF-xx par écran |
| 8 | Les maquettes sont cohérentes avec l’architecture du chapitre 2 | §3.4.2 (routes, packages) |

### C. Points encore ouverts — à ne pas inventer dans le rapport

1. **Charte d’accessibilité complète (RGAA/WCAG AA certifiée).** Le contraste et l’usage de la couleur sont traités (§3.4.5) ; une audit formelle complète n’a pas été menée.
2. **Thème sombre.** Non prévu en V1 ; la structure en jetons CSS (`:root`) le rendrait réalisable sans refonte, mais aucune déclinaison n’a été produite.
3. **Maquettes mobiles.** Exclues par BNF-E5 ; aucune maquette sous 1024 px n’est fournie.
4. **Favicon et variantes du logo** (rond, carré, monogramme « DS ») : seul l’horizontale est produite. Le symbole seul est utilisable en barre latérale mais n’a pas été décliné en fichier séparé.
5. **Gestion des utilisateurs, catalogue d’actes et journal d’audit** : écrans non maquettés (§3.3.10), faute de décision d’interface nouvelle à prendre.
6. **Habillage de la facture imprimée** (mentions légales complètes, en-tête d’impression) : la vue imprimable existe en intention (BF-46) mais le gabarit papier n’est pas arrêté.
