# DentalSoft — document LaTeX unique

Un seul fichier : `DentalSoft.tex`. Il contient tout le travail :

- cahier des charges (BF-01 à BF-52, BNF-S/E/P/F) ;
- architecture et conception : cas d'utilisation, classes, **2 diagrammes de
  séquence**, modèle logique de base — tous dessinés en **TikZ** (UML réel,
  vectoriel, sans outil externe) ;
- charte graphique, logo + slogan, **8 maquettes** embarquées en images
  (`figures/*.png`) avec le code `\includegraphics` ;
- navigation, plan du site, plan de travail agile (sprints, jalons, backlog
  tracé sur les BF) ;
- pagination (en-tête « DentalSoft », folio centré), sommaire, annexes.

## Compiler

### Overleaf (le plus simple)

1. Créer un projet vide → **Upload** → déposer `DentalSoft.tex` **et** le
   dossier `figures/` (les deux au même niveau).
2. Compiler avec **pdfLaTeX** (Menu → Compiler → pdfLaTeX).
3. Compiler **deux fois** (pour le sommaire et les renvois `§`/figures).

### En local (MiKTeX / TeX Live / MacTeX)

```bat
pdflatex DentalSoft.tex
pdflatex DentalSoft.tex
```

ou `latexmk -pdf DentalSoft.tex` (une commande, deux passes automatiques).

Paquetages nécessaires (tous standards, présents dans n'importe quelle
installation complète ou dans Overleaf) : `geometry`, `inputenc`, `fontenc`,
`babel` (french), `lmodern`, `helvet`, `microtype`, `setspace`, `xcolor`
(**option `table`** — déjà passée dans le préambule), `graphicx`, `booktabs`,
`array`, `longtable`, `tabularx`, `enumitem`, `float`, `caption`, `listings`,
`tcolorbox`, `fancyhdr`, `titlesec`, `tikz` (bibliothèques : `arrows.meta`,
`positioning`, `calc`, `shapes.geometric`, `shapes.misc`, `backgrounds`,
`patterns`, `fit`, `decorations.pathreplacing`), `hyperref`.

## Structure du fichier

| Bloc | Contenu |
|---|---|
| Préambule | couleurs de la charte, styles TikZ partagés, listings SQL/Java, pagination |
| Couverture | logo dessiné en TikZ + slogan |
| §1 | introduction générale, périmètre, objectifs |
| §2 | cahier des charges : acteurs, matrice des droits, BF, BNF, contraintes |
| §3 | architecture (3 tiers, MVC), cas d'utilisation, classes, séquences A/B, base de données, extraits SQL/Java |
| §4 | charte graphique, maquettes (figures 3-1 à 3-10), navigation |
| §5 | plan de travail agile |
| §6 | conclusion, annexes |

## Remarques

- Les diagrammes sont du **TikZ inline** : pas d'image externe pour l'UML,
  rien à télécharger, tout est éditable dans le texte.
- Les maquettes sont les PNG rendus par Chrome headless depuis
  `docs/maquettes/*.html` (mêmes jetons `app.css` que l'application cible).
- Le document n'a **pas pu être compilé sur la machine d'origine** (aucun
  LaTeX installé) : la syntaxe a été vérifiée statiquement (équilibre des
  environnements, accolades, courbes TikZ), mais la première compilation
  réelle reste à faire — et à corriger localement si un détail cloche.
