package game;

import java.util.Scanner;

// Moteur principal du jeu : gestion des entrées utilisateur,
// application des règles et affichage ASCII.
public class Game {

    private static final int MOVE_COST = 3;
    private static final int ENERGY_BLOCK_COST = 2;

    private final Grid grid;
    private final Player player;
    private final Scanner scanner;

    public Game(Level level) {
        this(level, new Scanner(System.in));
    }

    public Game(Level level, Scanner scanner) {
        this.scanner = scanner;

        char[][] g = new char[level.grille.length][];
        for (int i = 0; i < level.grille.length; i++) {
            g[i] = level.grille[i].toCharArray();
        }

        grid = new Grid(g);

        Player tmp = null;
        for (int i = 0; i < g.length; i++) {
            for (int j = 0; j < g[i].length; j++) {
                if (g[i][j] == '@') {
                    tmp = new Player(new Position(i, j), level.energieInitiale);
                    g[i][j] = ' ';
                }
            }
        }
        if (tmp == null)
            throw new IllegalStateException("Joueur non trouvé dans la grille");
        player = tmp;
    }

    public void run() {

        System.out.println("Commandes :");
        System.out.println("z q s d : déplacement");
        System.out.println("b <dir> : explosion (X adjacent)");
        System.out.println();

        while (true) {
            grid.display(player.pos());
            System.out.println();
            System.out.println("Énergie : " + player.energie() +
                               " | Bombes : " + player.bombes());
            System.out.print("> ");

            String input = scanner.nextLine().trim();
            boolean ok = true;

            if (input.equals("solve")) {
                System.out.println("SOLVE DETECTÉ");
                lancerSolveur();
                return;
            }

            if (input.startsWith("b")) {
                String[] parts = input.split(" ");
                if (parts.length == 2)
                    ok = bomb(parseDir(parts[1]));
            } else {
                ok = move(parseDir(input));
            }

            if (!ok) {
                System.out.println(" Game Over : énergie insuffisante");
                return;
            }

            if (grid.isVictory()) {
                System.out.println(" Niveau réussi !");
                return;
            }
        }
    }

    private Direction parseDir(String s) {
        return switch (s) {
            case "z" -> Direction.UP;
            case "s" -> Direction.DOWN;
            case "q" -> Direction.LEFT;
            case "d" -> Direction.RIGHT;
            default -> null;
        };
    }

    /* ===================== DÉPLACEMENT ===================== */

    private boolean move(Direction dir) {
        if (dir == null) return true;
        if (player.energie() < MOVE_COST) return false;

        Position next = player.pos().move(dir);
        if (!grid.inBounds(next)) return true;

        TileType tile = grid.tileAt(next);

        switch (tile) {

            case EMPTY, GOAL -> {
                player.consumeEnergy(MOVE_COST);
                player.move(next);
            }

            case BATTERY -> {
                player.consumeEnergy(MOVE_COST);
                player.addEnergy(5);
                grid.set(next, TileType.EMPTY);
                player.move(next);
            }

            case ENERGY -> {
                if (player.energie() < MOVE_COST + ENERGY_BLOCK_COST)
                    return false;
                player.consumeEnergy(MOVE_COST + ENERGY_BLOCK_COST);
                grid.set(next, TileType.EMPTY); // * disparaît
                player.move(next);
            }

            case EXPLOSIVE -> {
                player.consumeEnergy(MOVE_COST);
                player.addBomb();
                grid.set(next, TileType.EMPTY);
                player.move(next);
            }

            case LIGHT, SLIDING -> pushBlock(next, dir);

            default -> {}
        }
        return true;
    }

    /* ===================== POUSSÉE DES BLOCS ===================== */

    private void pushBlock(Position bloc, Direction dir) {

        if (player.energie() < MOVE_COST) return;

        TileType typeBloc = grid.tileAt(bloc);

       // ---------- Bloc glissant O ----------
       if (typeBloc == TileType.SLIDING) {

        Position current = bloc;
        Position next = current.move(dir);

        // le bloc glisse tant que c'est vide
        while (grid.inBounds(next) &&
        grid.tileAt(next) == TileType.EMPTY) {
            current = next;
            next = current.move(dir);
        }

        player.consumeEnergy(MOVE_COST);

        // si l'obstacle final est un objectif, victoire
        if (grid.inBounds(next) && grid.tileAt(next) == TileType.GOAL) {
            grid.set(next, TileType.EMPTY);   // objectif consommé
            grid.set(bloc, TileType.EMPTY);   // bloc disparaît
        } 
        // sinon, le bloc s'arrête juste avant
        else {
            grid.set(current, TileType.SLIDING);
            grid.set(bloc, TileType.EMPTY);
        }

        player.move(bloc);
        return;
    }



        // ---------- Bloc léger o ----------
        if (typeBloc == TileType.LIGHT) {

            Position target = bloc.move(dir);
            if (!grid.inBounds(target)) return;

            TileType dest = grid.tileAt(target);
            if (dest != TileType.EMPTY && dest != TileType.GOAL) return;

            player.consumeEnergy(MOVE_COST);

            if (dest == TileType.GOAL) {
                grid.set(target, TileType.EMPTY); // objectif consommé
                grid.set(bloc, TileType.EMPTY);   // bloc disparaît
            } else {
                grid.set(target, TileType.LIGHT);
                grid.set(bloc, TileType.EMPTY);
            }
            player.move(bloc);
        }
    }

    /* ===================== BOMBE ===================== */

    private boolean bomb(Direction dir) {

        if (dir == null) return true;
        if (player.bombes() <= 0) return true;

        Position target = player.pos().move(dir);
        if (!grid.inBounds(target)) return true;

        if (grid.tileAt(target) == TileType.FIXED) {
            player.useBomb();
            grid.set(target, TileType.EMPTY); // X détruit
        }
        return true;
    }

    private void lancerSolveur() {

        System.out.println(" Recherche de solution...");

        EtatJeu initial = new EtatJeu(
            player.pos(),
            grid.getBlocPositions(),
            player.energie(),
            player.bombes(),
            new java.util.ArrayList<>()
        );

        long start = System.currentTimeMillis();
        var solution = Solver.solve(initial, grid);
        long end = System.currentTimeMillis();

        if (solution.isEmpty()) {
            System.out.println(" Aucune solution trouvée.");
            return;
        }

        System.out.println(" Solution trouvée !");
        System.out.println("Actions : " + solution);
        System.out.println("Temps : " + (end - start) + " ms");

        System.out.println("\n Rejeu automatique\n");

        rejouerSolution(solution);
    }


    private void rejouerSolution(java.util.List<String> actions) {

        for (String a : actions) {

            grid.display(player.pos());
            System.out.println();
            System.out.println("Action : " + a);
            System.out.println();

            try { Thread.sleep(500); } catch (Exception e) {}

            if (a.startsWith("b")) {
                String[] p = a.split(" ");
                bomb(Direction.valueOf(p[1]));
            } else {
                move(Direction.valueOf(a));
            }
        } 

        grid.display(player.pos());
        System.out.println("\n Niveau réussi automatiquement !");
    }

}
