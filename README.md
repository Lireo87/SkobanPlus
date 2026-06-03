# Sokoban+

Projet L2 Programmation Orientée Objet – 2025/2026

---

## Auteurs
Projet réalisé en binôme :  
*EL OUARDI Loubna*  
*HANI Hidaya*

---

## Description et Progression du Projet

Sokoban+ est un jeu en console ASCII inspiré du jeu Sokoban enrichi avec une gestion d’énergie, différents types de blocs et des explosifs. Le projet a été développé progressivement selon les étapes du sujet L2 POO :

1. **Implémentation du moteur de jeu**  
   - Gestion du joueur, de sa position et de ses ressources (énergie et bombes)  
   - Déplacements, interactions avec les blocs, batteries et explosifs  
   - Affichage ASCII et boucle principale (`Game`)  
   - Détection des conditions de victoire ou de défaite  

2. **Gestion des blocs et règles avancées**  
   - Blocs légers (`o`) et glissants (`O`) poussables  
   - Blocs énergivores (`*`) consommant de l’énergie  
   - Blocs fixes (`X`) destructibles uniquement par bombe  
   - Règles de poussée et de disparition des blocs strictement définies  

3. **Chargement dynamique des niveaux**  
   - Format JSON pour les niveaux (`Level` + `Loader`)  
   - Lecture de l’énergie initiale et de la grille  

4. **Développement du solveur automatique**  
   - Recherche en largeur (BFS) implémentée dans `Solver`  
   - Utilisation d’un `record` (`EtatJeu`) pour représenter un état immuable  
   - Signature des états pour éviter les boucles  
   - Alignement strict avec les règles du moteur de jeu  

Chaque étape a été testée séparément avant d’être intégrée garantissant une progression cohérente et un projet final stable et fonctionnel.

---

## Fonctionnalités

### 🎮 Jeu
- Déplacements du joueur (`z`, `q`, `s`, `d`)
- Gestion de l’énergie
- Interaction avec différents types de blocs
- Ramassage d’objets (batteries, explosifs)
- Utilisation de bombes (`b <direction>`)
- Affichage ASCII après chaque action
- Détection de victoire ou de défaite

### 🤖 Solveur automatique
- Recherche en largeur (BFS)
- États immuables (`record`)
- Détection des états déjà visités
- Affichage du nombre d’états explorés
- Rejeu automatique de la solution trouvée

---

## Règles du jeu

### Symboles de la grille

| Symbole | Signification |
|------|--------------|
| `#` | Mur (indestructible) |
| `X` | Bloc fixe destructible |
| `o` | Bloc léger |
| `O` | Bloc glissant |
| `*` | Bloc énergivore |
| `+` | Batterie d’énergie (+5) |
| `E` | Explosif |
| `.` | Objectif |
| `@` | Joueur |
| ` ` | Case vide |

---

### Déplacements et énergie

- Chaque déplacement coûte *3 points d’énergie*
- Si l’énergie devient insuffisante, la partie se termine

---

### Blocs

- *Bloc léger (`o`)*: peut être poussé d’une case
- *Bloc glissant (`O`)* : glisse jusqu’à rencontrer un obstacle
- *Bloc énergivore (`*`)* : disparaît au contact et consomme de l’énergie supplémentaire
- *Bloc fixe (`X`)* : détruit uniquement par une bombe

---

### Objets

- *Batterie (`+`)* : +5 énergie
- *Explosif (`E`)* : ajoute une bombe à l’inventaire
- *Bombe (`b <direction>`)* : détruit un bloc fixe adjacent

---

### 🎯 Condition de victoire

 *La victoire est atteinte lorsqu’il ne reste plus aucun bloc dans la grille*,  
c’est-à-dire lorsque tous les blocs suivants ont disparu :
- blocs légers (`o`)
- blocs glissants (`O`)
- blocs énergivores (`*`)
- blocs fixes (`X`)

Cette règle est identique dans le moteur de jeu et dans le solveur automatique.

---

## Architecture

- *Game* : boucle principale du jeu et gestion des commandes
- *Grid* : représentation de la grille et règles de déplacement
- *Player* : position du joueur, énergie et bombes
- *TileType* : enum représentant les différents types de cases
- *Solver* : solveur automatique utilisant une recherche BFS
- *EtatJeu* : record représentant un état immuable du jeu
- *Direction* : enum des directions possibles
- *Loader* : chargement des niveaux depuis des fichiers JSON (Gson)

---

## Lancement

Le programme se lance depuis la classe `Main`.  
Un menu permet de choisir le niveau à jouer (facile, difficile ou sans solution).

---

## Choix techniques

- Utilisation d’`enum` (`TileType`, `Direction`) afin d’éviter les tests directs sur les caractères
- Séparation claire des responsabilités (une classe = un rôle)
- Utilisation d’un `record` pour garantir l’immutabilité des états du solveur
- Usage très limité de `static` (uniquement pour les constantes et méthodes utilitaires)
- Application des mêmes règles de jeu dans le moteur et dans le solveur automatique

---

## Limites

- Interface uniquement en console ASCII
- Solveur non optimisé pour de très grandes grilles
- Pas de sauvegarde de partie

---
