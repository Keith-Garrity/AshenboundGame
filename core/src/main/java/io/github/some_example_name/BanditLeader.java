package io.github.some_example_name;
public class BanditLeader extends Enemy {
    public BanditLeader() {
        super(
            "Bandit Leader",
            20, /*realistically would be 175 */
            0, /*realistically would be 10 */
            0, /* realistically would be like 4 */
            "The ruthless leader of the bandits who destroyed your home and killed your parents."
        );
    }
    private boolean isSecondPhase() {
        return getHealth() <= getMaxHealth() / 2;
    }
    @Override
    public String getMoveName(int turn) {
        if (isSecondPhase()) {
            if (getHealth() <= getMaxHealth() / 4) {
                return "Ruthless Execution";
            }
            switch (turn % 3) {
                case 0: return "Donkey Kong Smash";
                case 1: return "Heavy Cleave";
                default: return "Savage Slash";
            }
        }
        switch (turn % 3) {
            case 0: return "Heavy Cleave";
            case 1: return "Savage Slash";
            default: return "Donkey Kong Smash";
        }
    }
    @Override
    public int getMoveDamage(int turn) {
        if (isSecondPhase()) {
            if (getHealth() <= getMaxHealth() / 4) {
                return 45;
            }
            switch (turn % 3) {
                case 0: return 14;
                case 1: return 12;
                default: return 10;
            }
        }
        switch (turn % 3) {
            case 0: return 12;
            case 1: return 10;
            default: return 16;
        }
    }
}
