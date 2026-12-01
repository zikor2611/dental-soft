# Démonstration pédagogique DentalPro

Ce dossier contient le JAR de démonstration, son schéma et une configuration
exemple. Le projet développé en Swing se trouve dans `../DentalSoft-Desktop`.

Sur un nouveau poste, copier `application.properties.example` sous le nom
`application.properties`, puis renseigner localement les paramètres MySQL.
Ce fichier privé est ignoré par Git. Ne jamais y publier de vrai mot de passe.

Avant d'exécuter `schema.sql`, lire ses instructions et utiliser une base
réservée à la démonstration avec des données fictives. Le JAR demande Java 27.
Après préparation de la base et de la configuration, depuis ce dossier :

```powershell
java -jar DentalPro-Auth-1.0.jar
```
