package game;

import java.util.*;

public class Grid {
    private char[][] grid;

    public Grid(char[][] g) {
        grid = g;
    }

    public TileType tileAt(Position p) {
        return TileType.fromChar(grid[p.x()][p.y()]);
    }

    public void set(Position p, TileType t) {
        grid[p.x()][p.y()] = t.symbol;
    }

    public boolean inBounds(Position p) {
        return p.x()>=0 && p.y()>=0 &&
               p.x()<grid.length && p.y()<grid[0].length;
    }

    // Victoire atteinte lorsqu'il ne reste plus aucun bloc dans la grille
    public boolean isVictory() {
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                TileType t = TileType.fromChar(grid[i][j]);
                if (t == TileType.LIGHT ||
                    t == TileType.SLIDING ||
                    t == TileType.ENERGY ||
                    t == TileType.FIXED)
                    return false;
            }
        }
        return true;
    }

    public void display(Position joueur) {
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                if (joueur.x() == i && joueur.y() == j)
                    System.out.print('@');
                else
                    System.out.print(grid[i][j]);
            }
            System.out.println();
        }
    }

    public Grid clone() {
        char[][] copy = new char[grid.length][];
        for (int i = 0; i < grid.length; i++)
            copy[i] = grid[i].clone();
        return new Grid(copy);
    }

    public int height() { return grid.length; }
    public int width() { return grid[0].length; }

    public List<Position> getBlocPositions() {
        var res = new ArrayList<Position>();
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                TileType t = TileType.fromChar(grid[i][j]);
                if (t == TileType.LIGHT ||
                    t == TileType.SLIDING ||
                    t == TileType.ENERGY ||
                    t == TileType.FIXED)
                    res.add(new Position(i, j));
            }
        }
        return res;
    }

    public boolean isWall(Position p) {
        if (!inBounds(p)) return true;
        return grid[p.x()][p.y()] == '#';
    }

}
