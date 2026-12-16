# Quiz Quiz

## Présentation

Quiz Quiz est une application mobile Android permettant aux utilisateurs de tester leurs connaissances à travers différents quiz.

Ce projet a été réalisé dans le cadre d'un projet étudiant de développement mobile.

## Fonctionnalités

- Choix d'un thème parmi cinq catégories.
- Quiz aléatoire.
- Trois niveaux de difficulté.
- Choix du nombre de questions : 5, 10 ou 15.
- Trois types de quiz : QCM, vrai ou faux et réponses multiples.
- Récupération des questions depuis une API externe.
- Affichage du score et du pourcentage de réussite.
- Historique des résultats.
- Réutilisation des questions sauvegardées hors connexion.
- Mode clair et mode sombre.

## Technologies utilisées

- Kotlin
- Jetpack Compose
- Material Design 3
- Architecture MVVM
- Retrofit
- Gson
- Room
- Navigation Compose
- Coroutines
- JUnit
- JaCoCo
- Git et GitHub

## Architecture du projet

Le projet est organisé en plusieurs packages :

- `model` : modèles de données.
- `data` : gestion et récupération des données.
- `data.remote` : communication avec l'API.
- `data.local` : base de données Room.
- `domain` : logique métier.
- `viewmodel` : gestion des états et de la logique des écrans.
- `ui.screens` : interfaces de l'application.
- `ui.theme` : couleurs et thème de l'application.
- `navigation` : navigation entre les écrans.

## API utilisée

Les questions sont récupérées depuis Open Trivia Database :

https://opentdb.com/

Les questions fournies par cette API sont principalement en anglais. Le mode réponses multiples est adapté à partir des questions à choix unique en demandant de sélectionner les réponses incorrectes.

Les données de questions d'Open Trivia Database sont distribuées sous licence Creative Commons Attribution-ShareAlike 4.0.

## Installation

1. Cloner le dépôt GitHub.
2. Ouvrir le projet dans Android Studio.
3. Effectuer la synchronisation Gradle.
4. Démarrer un émulateur Android ou connecter un téléphone.
5. Lancer l'application.

## Tests

Le projet comporte des tests unitaires et des tests instrumentés.

Couverture des lignes de code :

| Type de couverture | Résultat |
|---|---:|
| Tests unitaires | 26,04 % |
| Tests instrumentés | 67,09 % |
| Couverture combinée | 80,41 % |

La couverture unitaire des principaux packages de logique métier atteint 89,60 %.

## Limites et améliorations possibles

- Intégration des notifications push.
- Traduction des questions en français.
- Amélioration du mode réponses multiples.
- Augmentation de la couverture unitaire globale.

## Conclusion

Ce projet permet de mettre en pratique les bases du développement Android, la consommation d'une API externe, le stockage local des données, l'architecture MVVM et les tests logiciels.