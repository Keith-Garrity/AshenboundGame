package io.github.some_example_name;

public class EliteEnemy extends Enemy {
    private final Enemy baseEnemy;
    public EliteEnemy(Enemy baseEnemy) {
        super(
            "Elite " + baseEnemy.getName(),
            (int) Math.ceil(baseEnemy.getMaxHealth() * 1.5),
            (int) Math.ceil(baseEnemy.getAttack() * 1.5),
            (int) Math.ceil(baseEnemy.getDefense() * 1.5),
            baseEnemy.getDescription()
        );
        this.baseEnemy = baseEnemy;
    }
    @Override
    public String getImagePath() {
        return baseEnemy.getImagePath();
    }
    @Override
    public String getMoveName(int turn) {
        return baseEnemy.getMoveName(turn);
    }
    @Override
    public int getMoveDamage(int turn) {
        return (int) Math.ceil(
            baseEnemy.getMoveDamage(turn) * 1.5
        );
    }
}
