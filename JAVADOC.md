# Documentation Javadoc - CyberSlash
## Génération de la documentation
La documentation Javadoc a été ajoutée à toutes les classes principales du projet.
### Commande pour générer la documentation
```bash
./gradlew allJavadoc
```
### Emplacement de la documentation générée
La documentation sera générée dans : `build/docs/javadoc/`
Vous pouvez ouvrir le fichier `build/docs/javadoc/index.html` dans votre navigateur pour consulter la documentation.
### Classes documentées
Les classes suivantes ont été documentées avec Javadoc :
#### Core Classes
- `Character` - Classe abstraite représentant un personnage
- `Player` - Classe abstraite représentant un joueur
- `Monster` - Classe abstraite pour les monstres avec pathfinding
- `Weapon` - Classe abstraite pour les armes
- `Chip` - Classe abstraite pour les améliorations
- `Item` - Classe abstraite pour les objets
#### Pathfinding
- `TileGraph` - Graphe de tuiles pour la navigation
- `TileNode` - Nœud dans le graphe de tuiles
- `IA_Mob` - Implémentation de l'algorithme A*
- `ManhattanHeuristic` - Heuristique de Manhattan
#### Utilitaires
- `Map` - Gestion de la carte Tiled
## Configuration Gradle
La configuration Javadoc a été ajoutée dans `build.gradle` :
- Encodage UTF-8 pour tous les fichiers
- Désactivation des warnings Javadoc stricts
- Tâche personnalisée `allJavadoc` pour générer toute la documentation
