package game;

public class Player {
    private Position pos;
    private int energie;
    private int bombes;

    public Player(Position pos, int energie) {
        this.pos = pos;
        this.energie = energie;
    }

    public Position pos() { return pos; }
    public int energie() { return energie; }
    public int bombes() { return bombes; }

    public void move(Position p) { pos = p; }
    public void addEnergy(int e) { energie += e; }
    public void consumeEnergy(int e) { energie -= e; }
    public void addBomb() { bombes++; }
    public boolean useBomb() {
        if (bombes > 0) { bombes--; return true; }
        return false;
    }
}
