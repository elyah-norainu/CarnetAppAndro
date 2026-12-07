# CarnetAppAndro

## Navigation Compose

Plusieurs écrans : un `NavHost` déclare chaque écran avec `composable("route")`. Le `NavController` change d'écran avec `navigate("route")`.

Transmettre une information : on met l'argument dans la route, par exemple `detail/{id}`, puis on le lit dans l'écran d'arrivée (ou dans son ViewModel via `SavedStateHandle`).

ViewModel avec Hilt : `hiltViewModel()` appelé dans chaque `composable` crée un ViewModel propre à cet écran.

Amélioration choisie : un écran « Historique » listant toutes les transactions, au-delà des 20 dernières. L'accueil garde les 20 dernières, un lien « Tout voir » ouvre l'historique.
