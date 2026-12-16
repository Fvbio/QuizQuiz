# Quiz Quiz

## Présentation du projet

Quiz Quiz est une application mobile Android permettant aux utilisateurs de tester leurs connaissances à travers différents quiz interactifs.

L'application est développée en Kotlin avec Jetpack Compose dans le cadre d'un projet académique de développement mobile.

## Fonctionnalités

- Sélection d'un thème.
- Lancement d'un quiz aléatoire.
- Choix du niveau de difficulté : facile, moyen ou difficile.
- Choix du nombre de questions : 5, 10 ou 15.
- Trois types de quiz : QCM, vrai ou faux et réponses multiples.
- Récupération des questions depuis une API externe.
- Calcul automatique du score et du pourcentage de réussite.
- Consultation de l'historique des résultats.
- Sauvegarde locale des résultats.
- Réutilisation des questions sauvegardées hors connexion.
- Gestion des erreurs réseau.
- Mode clair et mode sombre selon les paramètres du téléphone.

## Écrans de l'application

| Écran | Description |
|---|---|
| Accueil | Accès aux principales fonctionnalités |
| Catégories | Sélection du thème du quiz |
| Configuration | Choix de la difficulté, du nombre de questions et du type de quiz |
| Quiz | Affichage des questions et sélection des réponses |
| Résultats | Affichage du score et des statistiques |
| Historique | Consultation des résultats précédents |

## Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Kotlin | Langage de programmation |
| Jetpack Compose | Interface utilisateur |
| Material 3 | Design de l'application |
| Navigation Compose | Navigation entre les écrans |
| Retrofit | Communication avec l'API externe |
| Gson | Conversion des données JSON |
| Room | Base de données locale |
| Kotlin Coroutines | Gestion des opérations asynchrones |
| ViewModel | Gestion des états de l'application |
| JUnit | Tests unitaires |
| Mockito | Simulation des dépendances |
| Robolectric | Tests Android locaux |
| Compose UI Test | Tests des interfaces |
| JaCoCo | Mesure de la couverture du code |
| Git et GitHub | Gestion des versions du projet |

## Architecture

Le projet repose sur l'architecture MVVM (Model-View-ViewModel).

Cette architecture permet de séparer l'interface utilisateur, la logique métier et la gestion des données afin de faciliter la maintenance et les tests.

### Organisation du projet

```text
com.example.quizquiz/
├── data/
│   ├── local/
│   ├── remote/
│   ├── QuizRepository.kt
│   └── ResultRepository.kt
├── domain/
├── model/
├── navigation/
├── ui/
│   ├── screens/
│   └── theme/
├── viewmodel/
└── MainActivity.kt
```

- **data** : gestion des données locales et distantes.
- **domain** : logique métier et règles du quiz.
- **model** : modèles de données.
- **navigation** : gestion des déplacements entre les écrans.
- **ui** : interfaces utilisateur et thème graphique.
- **viewmodel** : gestion des états et communication entre l'interface et les repositories.

## API externe

L'application utilise l'API Open Trivia Database pour récupérer les questions.

- Site officiel : https://opentdb.com/
- Format des données : JSON.
- Communication HTTP avec Retrofit.
- Récupération asynchrone avec Kotlin Coroutines.

Les questions fournies par Open Trivia Database sont disponibles sous licence Creative Commons Attribution-ShareAlike 4.0 International.

## Base de données locale

Room est utilisé pour conserver les données directement sur le téléphone.

La base de données contient deux tables principales :

- `quiz_results` : sauvegarde des résultats des quiz.
- `cached_questions` : sauvegarde des questions récupérées depuis l'API.

Les questions sauvegardées peuvent être réutilisées hors connexion lorsque suffisamment de questions correspondent à la configuration sélectionnée.

## Tests

Le projet comporte 206 tests implémentés.

| Type de tests | Nombre |
|---|---:|
| Tests unitaires classiques | 174 |
| Tests supplémentaires avec Mockito | 2 |
| Tests Android locaux avec Robolectric | 15 |
| Tests instrumentés | 15 |
| **Total** | **206** |

Les tests permettent notamment de vérifier :

- Les règles de validation des réponses.
- Le calcul des scores et des pourcentages.
- La configuration des quiz.
- Le fonctionnement des ViewModels.
- Le fonctionnement des repositories.
- La gestion des erreurs réseau.
- La récupération des questions hors connexion.
- La sauvegarde des résultats avec Room.
- La navigation entre les écrans.
- Les interactions avec les interfaces Compose.

## Couverture du code

La couverture du code est mesurée avec JaCoCo.

| Indicateur | Couverture |
|---|---:|
| Lignes de code | **80,41 %** |
| Instructions | 76 % |
| Branches | 71 % |
| Lignes couvertes | 1 334 / 1 659 |
| Méthodes couvertes | 271 / 326 |
| Classes couvertes | 49 / 50 |

La couverture des lignes dépasse le seuil de 50 % demandé dans le sujet académique.

Ces résultats correspondent aux tests locaux exécutés sur la JVM, comprenant les tests unitaires classiques, Mockito et Robolectric. Les tests instrumentés sur émulateur ne sont pas inclus dans ce rapport.

JaCoCo est configuré pour prendre en compte les classes chargées par Robolectric, sans exclure les classes du code principal de l'application.

## Installation et lancement

### Prérequis

- Android Studio.
- SDK Android 37.
- Émulateur Android ou téléphone Android compatible.
- Version minimale d'Android : Android 8.0 (API 26).
- Connexion Internet pour récupérer de nouvelles questions.

### Installation

1. Cloner le dépôt GitHub.
2. Ouvrir le projet dans Android Studio.
3. Synchroniser les dépendances Gradle.
4. Démarrer un émulateur Android ou connecter un téléphone.
5. Cliquer sur Run pour lancer l'application.

## Exécution des tests

### Tests locaux

```bash
./gradlew :app:testDebugUnitTest
```

### Tests instrumentés

Un émulateur ou un téléphone Android doit être connecté.

```bash
./gradlew :app:connectedDebugAndroidTest
```

### Rapport de couverture des tests locaux

```bash
./gradlew :app:createDebugUnitTestCoverageReport
```

Le rapport HTML est disponible dans :

```text
app/build/reports/coverage/test/debug/index.html
```

### Rapport de couverture combinée

Après avoir exécuté les tests locaux et instrumentés :

```bash
./gradlew :app:combinedCoverageReport --no-configuration-cache
```

Le rapport est disponible dans :

```text
app/build/reports/coverage/combined/index.html
```

## Limites actuelles

- Les questions de l'API sont principalement en anglais.
- L'API ne propose pas directement de questions à réponses multiples. Ce mode est adapté à partir des questions à choix unique.
- Le mode hors connexion nécessite des questions préalablement sauvegardées.
- L'API impose des restrictions sur la fréquence des requêtes.
- Les notifications push prévues dans le cahier des charges initial ne sont pas implémentées.

## Améliorations possibles

- Ajouter des questions en français.
- Intégrer des notifications de rappel.
- Ajouter de nouvelles catégories.
- Proposer des statistiques plus détaillées.
- Ajouter un système de classement.

## Auteurs

Projet réalisé en binôme dans le cadre d'un projet académique de développement d'applications Android.
