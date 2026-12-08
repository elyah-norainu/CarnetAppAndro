# Carnet de dépenses étudiant (Ariary)

Auteur : FANOMEZANIRINA Elyah Mickaël

Application Android hors ligne pour noter ses entrées et ses dépenses en Ariary et voir son solde.

## Captures d'écran

| Accueil sans transaction | Accueil avec transactions | Nouvelle transaction |
|---|---|---|
| ![](docs/accueil_vide.png) | ![](docs/accueil.png) | ![](docs/formulaire.png) |

## Technologies

Kotlin, Jetpack Compose (Material 3), architecture MVVM, Hilt, Room.

## Architecture

- data : entité, DAO, base Room et repository
- di : module Hilt
- ui : écran d'accueil, formulaire et ViewModel (les calculs sont faits dans le ViewModel)
- util : formatage des montants et des dates

## Navigation Compose

Plusieurs écrans : un `NavHost` déclare chaque écran avec `composable("route")`. Le `NavController` change d'écran avec `navigate("route")`.

Transmettre une information : on met l'argument dans la route, par exemple `detail/{id}`, puis on le lit dans l'écran d'arrivée (ou dans son ViewModel via `SavedStateHandle`).

ViewModel avec Hilt : `hiltViewModel()` appelé dans chaque `composable` crée un ViewModel propre à cet écran.

Amélioration choisie : un écran « Historique » listant toutes les transactions, au-delà des 20 dernières. L'accueil garde les 20 dernières, un lien « Tout voir » ouvre l'historique.
