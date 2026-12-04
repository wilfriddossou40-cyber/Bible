# La Sainte Bible - Application Android

Application mobile Android développée en Kotlin avec Jetpack Compose, Room et SQLite, permettant la lecture hors-ligne de la Bible (Traduction Louis Segond).

---

## 1. Architecture et Fonctionnement Technique

* **Base de données SQLite (Lecture seule)** : Le fichier `bible_lsg1910.sqlite` (66 livres, 31 102 versets) est embarqué dans les assets de l'application. Au premier démarrage, il est copié de manière asynchrone dans le stockage interne du téléphone pour garantir un accès instantané et 100% hors-ligne.
* **Base de données Room (Données utilisateur)** : `UserDatabase` gère localement les favoris et les notes personnelles de l'utilisateur (`user_bible_data.db`).
* **Architecture MVVM** : Séparation stricte entre la couche de données (`Repository`), la logique métier (`ViewModel`) et l'interface utilisateur (`Jetpack Compose`).

---

## 2. Équipe et Branches de Travail

Le projet est conçu pour un travail collaboratif en parallèle à 4 développeurs :

| Membre | Rôle principal | Branche Git |
| :--- | :--- | :--- |
| **Wilfrid** | Architecture globale, Base SQLite/Room, Accueil, Intégration | `master` |
| **Belmonde** | Lecteur biblique, navigation chapitres, typographie, audio | `feat/readingScreen-belmonde` |
| **Karim** | Gestion des favoris et notes personnelles | `feature/favoris-karim` |
| **Soudessi** | Moteur de recherche textuelle de livres et de versets | `feature/recherche-soudessi` |

---

## 3. Fonctionnalités de l'Application

* **Écran d'Accueil** :
  - Verset du jour (mis à jour quotidiennement).
  - Bouton "Reprendre ma lecture" (mémorise dynamiquement le dernier chapitre lu).
  - Accès rapide par Testament (Ancien et Nouveau Testament).
  - Explorateur global des 66 livres avec recherche intégrée.
* **Lecteur Biblique** :
  - Affichage complet des versets avec numérotation.
  - Navigation fluide (chapitre suivant / précédent).
  - Réglage de la taille du police (A- / A+).
  - Partage de verset sous forme de carte image PNG.
* **Recherche** :
  - Recherche instantanée par mots-clés ou par nom de livre.
  - Suggestions de thèmes populaires.

---

## 4. Génération et Utilisation de l'APK

1. **Génération de l'exécutable** :
   Dans Android Studio, allez dans le menu :
   `Build > Build Bundle(s) / APK(s) > Build APK(s)`
2. **Premier lancement** :
   Lors de l'installation de l'APK sur un appareil, un écran de chargement s'affiche brièvement pendant la copie initiale de la base de données. Aux lancements suivants, l'application s'ouvre instantanément.
