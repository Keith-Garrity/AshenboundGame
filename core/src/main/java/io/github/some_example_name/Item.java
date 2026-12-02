package io.github.some_example_name;

public enum Item {
    MAGE_STAFF("Mage Staff", "Mage", 10,
        "Increases final damage by 20%."),
    ROGUE_DAGGER("Rogue Dagger", "Rogue", 10,
        "Increases final damage by 20%."),
    KNIGHT_SWORD("Knight Sword", "Knight", 10,
        "Increases final damage by 20%."),
    ARMOR("Armor", null, 5,
        "Provides 5 additional Block per turn."),
    HEALTH_POTION("Health Potion", null, 30,
        "Restores 30% of your maximum HP.");
    private final String displayName;
    private final String requiredClass;
    private final int dropChance;
    private final String description;
    Item(String displayName, String requiredClass,
         int dropChance, String description) {
        this.displayName = displayName;
        this.requiredClass = requiredClass;
        this.dropChance = dropChance;
        this.description = description;
    }
    public String getDisplayName() {
        return displayName;
    }
    public String getRequiredClass() {
        return requiredClass;
    }
    public int getDropChance() {
        return dropChance;
    }
    public String getDescription() {
        return description;
    }
    public boolean isWeapon() {
        return this == MAGE_STAFF ||
            this == ROGUE_DAGGER ||
            this == KNIGHT_SWORD;
    }
    public boolean isArmor() {
        return this == ARMOR;
    }
    public boolean isPotion() {
        return this == HEALTH_POTION;
    }
}
