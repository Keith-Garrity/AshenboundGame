package io.github.some_example_name;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import com.badlogic.gdx.utils.Json;
public class Inventory {

    private Item weapon;
    private Item armor;
    private Item equippedWeapon;
    private Item equippedArmor;
    private int potions;
    private final Random random = new Random();
    private static final int MAX_POTIONS = 2;
    public Inventory() {
        weapon = null;
        armor = null;
        equippedWeapon = null;
        equippedArmor = null;
        potions = 0;
    }
    // Add an item to the backpack
    public boolean addItem(Item item) {
        if (item.isWeapon()) {
            if (weapon != null) return false;
            weapon = item;
            return true;
        }
        if (item.isArmor()) {
            if (armor != null) return false;
            armor = item;
            return true;
        }
        if (item.isPotion()) {
            if (potions >= MAX_POTIONS) return false;
            potions++;
            return true;
        }
        return false;
    }
    // Equip the weapon if it matches the character's class
    public boolean equipWeapon(String characterClass) {
        if (weapon == null) return false;
        if (!weapon.getRequiredClass().equalsIgnoreCase(characterClass)) {
            return false;
        }
        equippedWeapon = weapon;
        return true;
    }
    public void unequipWeapon() {
        equippedWeapon = null;
    }
    public boolean isWeaponEquipped() {
        return equippedWeapon != null;
    }
    // Equip armor
    public boolean equipArmor() {
        if (armor == null) return false;
        equippedArmor = armor;
        return true;
    }
    public void unequipArmor() {
        equippedArmor = null;
    }
    public boolean isArmorEquipped() {
        return equippedArmor != null;
    }
    // Weapon increases final damage by 20%
    public double getDamageMultiplier() {
        return equippedWeapon == null ? 1.0 : 1.20;
    }
    // Equipped armor provides 5 additional block
    public int getBlockBonus() {
        return equippedArmor == null ? 0 : 5;
    }
    // Consume one health potion
    public boolean usePotion() {
        if (potions <= 0) return false;
        potions--;
        return true;
    }
    // Generate random enemy drops
    public List<Item> rollEnemyDrops(String characterClass) {
        List<Item> drops = new ArrayList<>();
        // Class-specific weapon: 10%
        if (weapon == null && random.nextInt(100) < Item.KNIGHT_SWORD.getDropChance()) {
            Item classWeapon = null;
            if (characterClass.equalsIgnoreCase("Mage")) {
                classWeapon = Item.MAGE_STAFF;
            } else if (characterClass.equalsIgnoreCase("Rogue")) {
                classWeapon = Item.ROGUE_DAGGER;
            } else if (characterClass.equalsIgnoreCase("Knight")) {
                classWeapon = Item.KNIGHT_SWORD;
            }
            if (classWeapon != null && addItem(classWeapon)) {
                drops.add(classWeapon);
            }
        }
        // Armor: 5%
        if (armor == null && random.nextInt(100) < Item.ARMOR.getDropChance()) {
            if (addItem(Item.ARMOR)) {
                drops.add(Item.ARMOR);
            }
        }
        // Health potion: 30%, potentially 1 or 2
        if (potions < MAX_POTIONS &&
            random.nextInt(100) < Item.HEALTH_POTION.getDropChance()) {
            int potionAmount = random.nextInt(2) + 1;
            for (int i = 0; i < potionAmount; i++) {
                if (addItem(Item.HEALTH_POTION)) {
                    drops.add(Item.HEALTH_POTION);
                }
            }
        }
        return drops;
    }
    // Backpack item getters
    public Item getWeapon() {
        return weapon;
    }
    public Item getArmor() {
        return armor;
    }
    public Item getEquippedWeapon() {
        return equippedWeapon;
    }
    public Item getEquippedArmor() {
        return equippedArmor;
    }
    public int getPotions() {
        return potions;
    }

    // Convert inventory contents into JSON.
    public String saveInventory() {
        InventorySaveData data = new InventorySaveData();
        data.weapon = weapon == null ? null : weapon.name();
        data.armor = armor == null ? null : armor.name();
        data.weaponEquipped = equippedWeapon != null;
        data.armorEquipped = equippedArmor != null;
        data.potions = potions;
        Json json = new Json();
        return json.toJson(data);
    }
    // Restore inventory contents from JSON.
    public void loadInventory(String saveData) {
        Json json = new Json();
        InventorySaveData data =
            json.fromJson(InventorySaveData.class, saveData);
        weapon = data.weapon == null
            ? null : Item.valueOf(data.weapon);
        armor = data.armor == null
            ? null : Item.valueOf(data.armor);
        equippedWeapon = data.weaponEquipped ? weapon : null;
        equippedArmor = data.armorEquipped ? armor : null;
        potions = Math.max(0, Math.min(MAX_POTIONS, data.potions));
    }

}
