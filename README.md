# 📖 La Sainte Bible - Application Android (Traduction Louis Segond)

Une application Android moderne, élégante et performante dédiée à la lecture, l'étude et la méditation des Saintes Écritures. Développée en **Kotlin** avec **Jetpack Compose** et **Room / SQLite**.

---

## 🎨 Direction Artistique & Thème Visuel

L'application suit une identité visuelle minimale, sobre et chaleureuse inspirée des livres physiques de prestige :

* **Vert Profond (`#243B32`)** : Couleur principale des en-têtes, des cartes d'accentuation et des boutons d'action.
* **Or Doux (`#D5AA63`)** : Touche dorée pour les badges, numéros de versets et éléments mis en valeur.
* **Fond Ivoire (`#F7F5EF`)** : Arrière-plan apaisant et confortable pour la lecture prolongée.
* **Formes & Ombres** : Cartes aux coins arrondis de 14 à 18 dp avec des ombres discrètes et de généreux espacements.

---

## 🚀 Architecture du Projet

L'application repose sur une architecture propre de séparation des responsabilités (**Clean Architecture / MVVM**) :

```
com.example.bible/
│
├── data/
│   ├── local/
│   │   ├── BibleDatabaseHelper.kt    <-- Moteur SQLite natif (bible_lsg1910.sqlite : 66 livres, 31 102 versets)
│   │   ├── UserDatabase.kt           <-- Base Room locale pour les favoris et notes de l'utilisateur
│   │   ├── dao/ (BookmarkDao.kt)
│   │   └── entity/ (BookEntity, VerseEntity, BookmarkEntity)
│   └── repository/
│       └── BibleRepository.kt        <-- Repository centralisé distribuant les données aux ViewModels
│
├── domain/
│   └── model/ (Book.kt, Verse.kt, Bookmark.kt)
│
├── ui/
│   ├── theme/ (Color.kt, Theme.kt, Type.kt)
│   └── ecrans/
│       ├── HomeScreen.kt / HomeViewModel.kt         <-- 🏠 Écran d'Accueil Minimaliste
│       ├── ReadingScreen.kt / ReadingViewModel.kt   <-- 📖 Lecteur Biblique Complète
│       ├── FavoritesScreen.kt / FavoritesViewModel.kt <-- ⭐ Gestion des Favoris
│       └── SearchScreen.kt / SearchViewModel.kt     <-- 🔍 Barre de Recherche
│
└── MainActivity.kt                   <-- Bottom Navigation & Câblage principal
```

---

## 📱 Parcours Utilisateur & Fonctionnalités

1. **Écran d'Accueil (`HomeScreen`)** :
   - **En-tête Sobre** : Titre *La Sainte Bible*, sous-titre *Louis Segond*.
   - **Verset du Jour** : Carte visuelle d'inspiration quotidienne avec options **Favori ❤️**, **Partager 📤** et **Lire le chapitre 📖**.
   - **Reprendre ma lecture** : Accès direct en un clic au dernier chapitre consulté (ex: *Jean 3*).
   - **Explorer par Testament** : Cartes visuelles distinctes pour l'**Ancien Testament (39 livres)** et le **Nouveau Testament (27 livres)**.
   - **Bouton "Explorer les 66 livres"** : Ouvre un écran modal avec la grille complète des 66 livres et une barre de recherche rapide par nom.

2. **Lecteur Biblique (`ReadingScreen`)** :
   - Chargement réel des versets de la base de données.
   - Numéros de versets mis en valeur par des pastilles dorées.
   - Contrôles de taille de police (`A-` / `A+`).
   - Boutons `⬅️ Précédent` et `Suivant ➡️` avec gestion automatique du passage au livre suivant/précédent.

---

## 👥 Guide de Collaboration pour l'Équipe (4 Membres)

### 📥 1. Initialisation pour chaque membre
Avant de commencer à coder, chaque coéquipier doit faire :
```bash
# Se mettre à jour avec les derniers travaux
git checkout master
git pull origin master

# Créer sa propre branche de travail
git checkout -b feature/votre-nom
```

---

### 📋 2. Découpage des Responsabilités

| Membre | Branche Git | Fichier Principal | Tâches en simple |
| :--- | :--- | :--- | :--- |
| **WILFRID** (Chef de Projet) | `master` | `HomeScreen.kt` | Architecture Room/SQLite, Redesign de l'Accueil, Câblage principal, Validation des PRs. |
| **BELMONDE** | `feature/lecture-belmonde` | `ReadingScreen.kt` | Affichage des versets, boutons Précédent/Suivant, taille du texte (`A-`/`A+`), bouton Cœur ❤️ et Synthèse vocale 🔊 (`TextToSpeech`). |
| **KARIM** | `feature/favoris-karim` | `FavoritesScreen.kt` | Affichage de la liste des versets favoris enregistrés, suppression de favoris, ajout de notes personnelles. |
| **SOUDESSI** | `feature/recherche-soudessi` | `SearchScreen.kt` | Barre de recherche par mots-clés (ex: *"amour"*, *"paix"*), affichage des résultats trouvés et carte d'image de verset. |

---

### 💡 3. Exemples d'utilisation du Repository dans les ViewModels

Les dépendances et les ViewModels sont **déjà configurés**. Chaque membre utilise simplement son ViewModel :

#### Pour Belmonde (Lecture) :
```kotlin
// Charger un chapitre
viewModel.loadChapter(bookId = 43, chapter = 3) // Jean 3

// Naviguer au chapitre suivant / précédent
viewModel.nextChapter()
viewModel.previousChapter()
```

#### Pour Karim (Favoris) :
```kotlin
// Observer les favoris
val bookmarks by viewModel.bookmarks.collectAsState()

// Supprimer un favori
viewModel.removeBookmark(bookmark)
```

#### Pour Soudessi (Recherche) :
```kotlin
// Rechercher un mot-clé
viewModel.onSearchQueryChange("paix")
val searchResults by viewModel.searchResults.collectAsState()
```

---

### 📤 4. Publication des travaux
Une fois le travail terminé sur une branche :
```bash
git add .
git commit -m "feat: finalisation de mon ecran"
git push origin feature/votre-nom
```
Puis créer une **Pull Request (PR)** sur GitHub vers la branche `master`.

---

## 🛠️ Configuration du Projet
* **Compilation Target** : Android SDK 37 / Min SDK 24
* **Jetpack Compose** : Material 3
* **Kotlin** : 2.2.10
* **Google KSP** : 2.2.10-2.0.2
* **Room Database** : 2.8.5
