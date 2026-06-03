package game;

import java.util.List;

/**
 * Représente un état immuable du jeu pour le solveur.
 * Contient la position du joueur, les blocs restants,
 * les ressources et la liste des actions menant à cet état.
 */
public record EtatJeu(
        Position joueur,
        List<Position> blocs,
        int energie,
        int bombes,
        List<String> actions
) {}
