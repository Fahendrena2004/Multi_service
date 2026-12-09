# MultiService

Application de bureau Java Swing pour analyser des fichiers PDF et DOCX, calculer le coût des prestations et conserver l'historique hors ligne.

## Architecture

```text
src/main/java/com/multiservice/printmanager/
├── Main.java                         Point d'entrée et assemblage des services
├── config/AppPaths.java              Emplacements locaux des données
├── database/DatabaseManager.java     Stockage SQLite de l'historique
├── models/                           Résultats et paramètres immuables
├── services/                         Analyse, conversion, tarifs, impression
└── views/MainFrame.java              Tableau de bord Swing
src/test/java/                        Tests unitaires et d'intégration
installer/MultiService.iss  Script d'installation Windows
```

## Prérequis

- JDK 8 ou plus récent pour compiler ; l'application et ses bibliothèques ciblent Java 8.
- Maven 3.6 ou plus récent.
- LibreOffice installé pour ouvrir les fichiers DOCX (conversion locale en PDF en mode headless).

## Compilation et lancement

```bash
mvn clean test
mvn package
java -jar target/MultiService-jar-with-dependencies.jar
```

Les paramètres sont enregistrés dans `~/.multiservice-print-manager/settings.properties` et l'historique dans `~/.multiservice-print-manager/history.db` (sur Windows, dans le dossier utilisateur). L'application ne transmet aucun document ni aucune donnée sur Internet.

## Analyse des couleurs

Chaque page est rendue avec PDFBox à 72 DPI et examinée en RGB. Le sous-échantillonnage des images embarquées limite le travail aux détails visibles à la taille de la page ; les pixels sont parcourus ligne par ligne pour réduire le coût de détection. Un pixel est considéré coloré si l'écart entre son canal RGB maximal et minimal dépasse la tolérance configurée (24 par défaut). La page est classée couleur dès qu'au moins huit pixels dépassent cette tolérance et que le seuil de proportion configuré est atteint. Le seuil par défaut est 0 %, afin de ne pas ignorer un petit élément réellement coloré ; l'augmentation du seuil réduit les faux positifs liés aux artefacts. Le total couleur + noir et blanc est vérifié par construction.

Les documents Word sont validés avec Apache POI puis convertis par LibreOffice sans toucher à l'original. Pour une installation non standard, définir la propriété Java `-Dmultiservice.libreoffice=chemin/vers/soffice`.

## Installateur Windows

Sur un poste Windows avec Inno Setup installé : exécuter `mvn clean package`, puis compiler `installer/MultiService.iss` avec Inno Setup Compiler (`ISCC`). Le programme d'installation crée le raccourci Bureau. Java 8+ et LibreOffice doivent être installés sur le poste ; l'installateur ne regroupe pas ces runtimes.
# Multi_service
