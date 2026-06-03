package game;

import java.util.*;

/**
 * Solveur automatique basé sur une recherche en largeur (BFS).
 * Il explore les états possibles du jeu en respectant strictement
 * les mêmes règles que le moteur principal.
 */
public class Solver {

    private static final int MOVE_COST = 3;
    private static final int ENERGY_BLOCK_COST = 2;

    /* ===================== API PUBLIQUE ===================== */

    public static List<String> solve(EtatJeu initial, Grid initialGrid) {

        Queue<Node> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();

        queue.add(new Node(initial, initialGrid.clone()));

        int explored = 0;

        while (!queue.isEmpty()) {

            Node node = queue.poll();
            EtatJeu e = node.state;
            Grid grid = node.grid;

            explored++;

            //  VICTOIRE : TOUS LES BLOCS ONT DISPARU
            if (e.blocs().isEmpty()) {
                System.out.println("États explorés : " + explored);
                return e.actions();
            }

            /* ===================== ACTIONS ===================== */

            List<Node> successors = new ArrayList<>();

            // ---------- Déplacements ----------
            for (Direction d : Direction.values()) {
                Node n = tryMove(e, grid, d);
                if (n != null) successors.add(n);
            }

            // ---------- Bombes ----------
            if (e.bombes() > 0) {
                for (Direction d : Direction.values()) {
                    Node n = tryBomb(e, grid, d);
                    if (n != null) successors.add(n);
                }
            }

            // ---------- VISITED APRÈS GÉNÉRATION ----------
            String sig = signature(e, grid);
            if (!visited.add(sig)) continue;

            successors.forEach(queue::add);
        }

        System.out.println("États explorés : " + explored);
        return List.of();
    }

    /* ===================== DÉPLACEMENT ===================== */

    private static Node tryMove(EtatJeu e, Grid grid, Direction d) {

        if (e.energie() < MOVE_COST) return null;

        Position next = e.joueur().move(d);
        if (!grid.inBounds(next)) return null;

        TileType tile = grid.tileAt(next);

        Grid g2 = grid.clone();
        List<Position> blocs = new ArrayList<>(e.blocs());

        Position newPos = e.joueur();
        int energy = e.energie();
        int bombs = e.bombes();

        boolean valid = true;

        switch (tile) {

            case EMPTY, GOAL -> {
                energy -= MOVE_COST;
                newPos = next;
            }

            case BATTERY -> {
                energy -= MOVE_COST;
                energy += 5;
                g2.set(next, TileType.EMPTY);
                newPos = next;
            }

            case ENERGY -> {
                if (energy < MOVE_COST + ENERGY_BLOCK_COST) valid = false;
                else {
                    energy -= (MOVE_COST + ENERGY_BLOCK_COST);
                    g2.set(next, TileType.EMPTY);
                    blocs.remove(next);
                    newPos = next;
                }
            }

            case EXPLOSIVE -> {
                energy -= MOVE_COST;
                bombs++;
                g2.set(next, TileType.EMPTY);
                newPos = next;
            }

            case LIGHT, SLIDING -> {
                if (!pushBloc(tile, next, d, g2, blocs))
                    valid = false;
                else {
                    energy -= MOVE_COST;
                    newPos = next;
                }
            }

            default -> valid = false;
        }

        if (!valid || energy < 0) return null;

        return new Node(
            new EtatJeu(
                newPos,
                blocs,
                energy,
                bombs,
                append(e.actions(), d.name())
            ),
            g2
        );
    }

    /* ===================== BOMBE ===================== */

    private static Node tryBomb(EtatJeu e, Grid grid, Direction d) {

        Position target = e.joueur().move(d);
        if (!grid.inBounds(target)) return null;

        if (grid.tileAt(target) != TileType.FIXED)
            return null;

        Grid g2 = grid.clone();
        g2.set(target, TileType.EMPTY);

        List<Position> blocs = new ArrayList<>(e.blocs());
        blocs.remove(target);

        return new Node(
            new EtatJeu(
                e.joueur(),
                blocs,
                e.energie(),
                e.bombes() - 1,
                append(e.actions(), "b " + d.name())
            ),
            g2
        );
    }

    /* ===================== POUSSÉE ===================== */

    private static boolean pushBloc(
        TileType type,
        Position bloc,
        Direction d,
        Grid grid,
        List<Position> blocs
    ) {
        Position next = bloc.move(d);
        if (!grid.inBounds(next)) return false;

        TileType dest = grid.tileAt(next);

        // ----- Bloc léger -----
        if (type == TileType.LIGHT) {

            if (dest != TileType.EMPTY && dest != TileType.GOAL)
                return false;

            blocs.remove(bloc);
            grid.set(bloc, TileType.EMPTY);

            if (dest != TileType.GOAL) {
                blocs.add(next);
                grid.set(next, TileType.LIGHT);
            }
            return true;
        }

        // ----- Bloc glissant -----
        Position cur = bloc;
        Position n = cur.move(d);

        while (grid.inBounds(n) &&
               grid.tileAt(n) == TileType.EMPTY) {
            cur = n;
            n = cur.move(d);
        }

        blocs.remove(bloc);
        grid.set(bloc, TileType.EMPTY);

        if (grid.inBounds(n) && grid.tileAt(n) == TileType.GOAL) {
            return true; // bloc consommé
        }

        blocs.add(cur);
        grid.set(cur, TileType.SLIDING);
        return true;
    }

    /* ===================== SIGNATURE ===================== */

    private static String signature(EtatJeu e, Grid g) {
        return e.joueur() + "|" +
               e.bombes() + "|" +
               e.blocs().stream()
                   .map(Position::toString)
                   .sorted()
                   .toList() + "|" +
               gridSignature(g);
    }

    private static String gridSignature(Grid g) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < g.height(); i++)
            for (int j = 0; j < g.width(); j++)
                sb.append(g.tileAt(new Position(i, j)).symbol);
        return sb.toString();
    }

    private static List<String> append(List<String> a, String x) {
        var r = new ArrayList<>(a);
        r.add(x);
        return r;
    }

    /* ===================== NOEUD ===================== */

    private record Node(EtatJeu state, Grid grid) {}
}
