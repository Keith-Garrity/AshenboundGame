package io.github.some_example_name;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

import java.sql.SQLException;
import java.util.List;
import java.util.Random;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture image;
    private Texture gameBackground;
    private BitmapFont font;
    private Viewport viewport;

    /* regarding character creation*/
    private boolean characterCreation = false;
    private Character player;
    private Texture portrait;
    private String playerName = "";

    private CharacterClass selectedClass = new Knight();
    private Gender selectedGender = Gender.MALE;

    private Button knightButton;
    private Button mageButton;
    private Button rogueButton;
    private Button maleButton;
    private Button femaleButton;
    private Button nameButton;
    private Button createCharacterButton;
    private Button backButton;
    private Button loadBackButton;
    private Button randomNameButton;
    private Button beginAdventureButton;

    private Enemy enemy;
    private Texture enemyTexture;
    private boolean inCombat = false;
    private Combat combat = null;
    private Button combatDoneButton;
    private Button[] abilityButtons = new Button[4];

    private Button newGameButton;
    private Button loadGameButton;
    private Button settingsButton;
    private Button quitButton;

    private boolean inGame = false;   // false = title screen, true = game screen
    private boolean paused = false;
    private PauseMenu pauseMenu;
    private boolean typingName = false;

    private Texture pixel;
    private boolean characterOverview = false;

    // Map system
    private GameMap gameMap;
    private Texture mapBackground;
    private ShapeRenderer shapeRenderer;

    private boolean inMap = false;
    private boolean combatStartedFromMap = false;

    private final Random random = new Random();

    private Texture restSiteBackground;
    private boolean inRestSite = false;

    //invetory screen
    private boolean inventoryOpen = false;
    private List<Item> droppedItems = new java.util.ArrayList<>();
    private boolean dropsGenerated = false;

    // Victory screen and run statistics
    private boolean inVictory = false;
    private int totalDamageDealt = 0;
    private int enemiesKilled = 0;
    private long runStartTime;
    private long runCompletionTime;
    private long bestRunTime = -1;
    private com.badlogic.gdx.Preferences preferences;

    // Save system
    private SaveManager saveManager;
    // Database IDs (must be assigned valid IDs before saving)
    private int playerID;
    private int runID;
    private boolean loadScreen = false;
    private Button slot1Button;
    private Button slot2Button;
    private Button slot3Button;
    private String slot1Description = "Empty Slot";
    private String slot2Description = "Empty Slot";
    private String slot3Description = "Empty Slot";
    private boolean savingSlots = false;

    @Override
    public void create() {
        batch = new SpriteBatch();
        saveManager = new SaveManager();
        image = new Texture("ashenbound_title.png");
        gameBackground = new Texture("ashenbound_title_bg.png");
        mapBackground = new Texture("map_scroll.png");
        restSiteBackground = new Texture("rest_site.png");
        shapeRenderer = new ShapeRenderer();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixel = new Texture(pixmap);
        pixmap.dispose();

        font = new BitmapFont();
        font.getData().setScale(3f);
        viewport = new FitViewport(1920, 1080);

        /* Landing Page Buttons */
        newGameButton = new Button("New Game", font, 0.5f, 0.28f);
        loadGameButton = new Button("Load Game", font, 0.5f, 0.20f);
        settingsButton = new Button("Settings", font, 0.5f, 0.12f);
        quitButton = new Button("Quit Game", font, 0.5f, 0.04f);

        //load screen
        slot1Button = new Button("Slot 1", font, 0.5f, 0.55f);
        slot2Button = new Button("Slot 2", font, 0.5f, 0.40f);
        slot3Button = new Button("Slot 3", font, 0.5f, 0.25f);
        loadBackButton = new Button("Back", font, 0.08f, 0.08f);
            // Increase save slot button dimensions
        slot1Button.setBoxSize(1100, 100);
        slot2Button.setBoxSize(1100, 100);
        slot3Button.setBoxSize(1100, 100);

        /*Character Creation Buttons*/
        knightButton = new Button("Knight", font, 0.25f, 0.35f);
        mageButton = new Button("Mage", font, 0.25f, 0.27f);
        rogueButton = new Button("Rogue", font, 0.25f, 0.19f);

        maleButton = new Button("Male", font, 0.75f, 0.35f);
        femaleButton = new Button("Female", font, 0.75f, 0.27f);
        nameButton = new Button("Enter Name", font, 0.75f, 0.19f);
        createCharacterButton = new Button("Create Character", font, 0.5f, 0.08f);
        backButton = new Button("Back", font, 0.08f, 0.08f);
        typingName = false;
        randomNameButton = new Button("Random Name", font, 0.75f, 0.11f);
        beginAdventureButton = new Button("Begin Adventure", font, 0.5f, 0.11f);
        beginAdventureButton.setBoxSize(400, 80);

        combatDoneButton = new Button("Continue", font, 0.5f, 0.12f);
        combatDoneButton.setBoxSize(360, 72);

        //victory
        preferences = Gdx.app.getPreferences("AshenboundRecords");
        bestRunTime = preferences.getLong("bestRunTime", -1);

        /* Attack Screen */
        for (int i = 0; i < abilityButtons.length; i++) {
            abilityButtons[i] = new Button("", font, 0.2f + i * 0.2f, 0.12f);   // spread across the bottom
            abilityButtons[i].setBoxSize(360, 72);
        }

        pauseMenu = new PauseMenu(font);
        Gdx.input.setInputProcessor(new InputAdapter() {
            public boolean keyDown(int keycode) {
                if (!typingName) return false;
                if (keycode == Input.Keys.BACKSPACE && !playerName.isEmpty()) {
                    playerName = playerName.substring(0, playerName.length() - 1);
                    return true;
                }
                if (keycode == Input.Keys.ENTER || keycode == Input.Keys.ESCAPE) {
                    typingName = false;                  // Enter or Esc finishes typing
                    return true;
                }
                return false;
            }
            public boolean keyTyped(char c) {
                if (!typingName) return false;
                if (c >= 32 && c < 127 && playerName.length() < 16) {   // letters, numbers, spaces; max 16
                    playerName += c;
                    return true;
                }
                return false;
            }
        });
    }

    private void refreshSaveSlots() {
        try {
            slot1Description = saveManager.getSlotDescription(playerID, 1);
            slot2Description = saveManager.getSlotDescription(playerID, 2);
            slot3Description = saveManager.getSlotDescription(playerID, 3);
            slot1Button.setText("Slot 1: " + slot1Description);
            slot2Button.setText("Slot 2: " + slot2Description);
            slot3Button.setText("Slot 3: " + slot3Description);
        } catch (SQLException e) {
            System.err.println("Could not retrieve save slots:");
            e.printStackTrace();
        }
    }

    // Saves the current game into whichever slot the player selected.
    private void saveToSelectedSlot(int slotNumber) {
        try {
            System.out.println("Attempting to save to slot: " + slotNumber);
            GameSaveData data = GameSaveData.create(player, gameMap);
            saveManager.saveGame(
                playerID,
                runID,
                slotNumber,
                gameMap.getCurrentFloor(),
                0,
                data.toJson()
            );
            System.out.println("Successfully saved to slot: " + slotNumber);
            refreshSaveSlots();
            savingSlots = false;
            loadScreen = false;
        } catch (Exception e) {
            System.err.println("Could not save to slot " + slotNumber);
            e.printStackTrace();
        }
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    private void updatePortrait() {
        if (portrait != null) {
            portrait.dispose();
        }
        String imagePath = "characters/" + selectedClass.getName().toLowerCase()
            + "_" + selectedGender.name().toLowerCase() + ".png";
        System.out.println("Loading portrait: " + imagePath);     // DEBUG
        portrait = new Texture(imagePath);
    }

    private void drawCharacterCreation() {
        font.setColor(Color.WHITE);
        font.draw(batch, "CREATE YOUR CHARACTER", 650, 1000);
        font.draw(batch, "Choose Your Class:", 250, 850);
        font.draw(batch, "Choose Your Gender:", 1100, 850);
        String cursor = (typingName && (System.currentTimeMillis() / 500) % 2 == 0) ? "_" : "";
        font.setColor(Color.WHITE);
        font.draw(batch, "Name: " + playerName + cursor, 0, 270, 1920, Align.center, false);
        // Draw character portrait
        if (portrait != null) {
            batch.draw(portrait, 725, 300, 300, 450);
        }
        knightButton.draw(batch);
        mageButton.draw(batch);
        rogueButton.draw(batch);
        randomNameButton.draw(batch);

        maleButton.draw(batch);
        femaleButton.draw(batch);
        nameButton.draw(batch);
        createCharacterButton.draw(batch);
        backButton.draw(batch);
    }

    private void updateCharacterCreation() {
        nameButton.setSelected(typingName);
        knightButton.setSelected(selectedClass instanceof Knight);
        mageButton.setSelected(selectedClass instanceof Mage);
        rogueButton.setSelected(selectedClass instanceof Rogue);
        maleButton.setSelected(selectedGender == Gender.MALE);
        femaleButton.setSelected(selectedGender == Gender.FEMALE);
        if (knightButton.update(viewport)) {
            selectedClass = new Knight();
            updatePortrait();
        }
        if (mageButton.update(viewport)) {
            selectedClass = new Mage();
            updatePortrait();
        }
        if (rogueButton.update(viewport)) {
            selectedClass = new Rogue();
            updatePortrait();
        }
        if (maleButton.update(viewport)) {
            selectedGender = Gender.MALE;
            updatePortrait();
        }
        if (femaleButton.update(viewport)) {
            selectedGender = Gender.FEMALE;
            updatePortrait();
        }
        if (nameButton.update(viewport)) {
            typingName = !typingName;                    // click to start or stop typing
        }
        if (randomNameButton.update(viewport)) {
            playerName = NameGenerator.randomName(selectedGender);
            typingName = false;
        }

        if (createCharacterButton.update(viewport)) {

            if (playerName.isEmpty()) {
                player = new Character(selectedClass, selectedGender);
            } else {
                player = new Character(
                    playerName,
                    selectedClass,
                    selectedGender
                );
            }

            characterCreation = false;
            characterOverview = true;
            inGame = false;
            paused = false;

            System.out.println("Created character: " + player.getName());
        }

        if (backButton.update(viewport)) {
            characterCreation = false;
            inGame = false;
        }
    }

    private void drawCharacterOverview() {
        batch.setColor(Color.BLACK);
        batch.draw(pixel, 0, 0, 1920, 1080);
        batch.setColor(Color.WHITE);
        // Make text smaller for the overview screen
        font.getData().setScale(2f);
        // Character portrait
        if (portrait != null) {
            batch.draw(portrait, 150, 300, 400, 550);
        }
        // Character information
        font.setColor(Color.GOLD);
        font.draw(batch, "CHARACTER OVERVIEW", 700, 950);
        font.setColor(Color.WHITE);
        font.draw(batch, "Name: " + player.getName(), 700, 870);
        font.draw(batch, "Class: "
            + player.getCharacterClass().getName(), 700, 820);
        font.draw(batch, "Level: " + player.getLevel(), 700, 770);
        font.draw(batch, "Health: " + player.getHealth()
            + "/" + player.getMaxHealth(), 700, 720);
        // Class description
        font.setColor(Color.GOLD);
        font.draw(batch, "CLASS DESCRIPTION", 700, 650);
        font.setColor(Color.WHITE);
        GlyphLayout descriptionLayout = new GlyphLayout();
        descriptionLayout.setText(
            font,
            player.getCharacterClass().getDescription(),
            Color.WHITE,
            1050,
            Align.left,
            true
        );
        font.draw(batch, descriptionLayout, 700, 610);
        // Unique class ability
        font.setColor(Color.GOLD);
        font.draw(batch, "SPECIAL ABILITY", 700, 500);
        font.setColor(Color.WHITE);
        GlyphLayout specialAbilityLayout = new GlyphLayout();
        specialAbilityLayout.setText(
            font,
            player.getCharacterClass().getSpecialAbility(),
            Color.WHITE,
            1050,
            Align.left,
            true
        );
        font.draw(batch, specialAbilityLayout, 700, 465);
        // Class abilities
        font.setColor(Color.GOLD);
        font.draw(batch, "CLASS ABILITIES", 700, 390);
        // Display abilities in two columns
        int abilityCount = player.getCharacterClass().getAbilities().size();
        for (int i = 0; i < abilityCount; i++) {
            Ability ability = player.getCharacterClass().getAbilities().get(i);
            // Determine the ability's column and row
            int column = i % 2;
            int row = i / 2;
            float x = 700 + column * 450;
            float y = 330 - row * 100;
            // Ability name
            font.setColor(Color.GOLD);
            font.draw(batch, ability.getName(), x, y);
            // Ability effects
            String effect = "";
            if (ability.getDamage() > 0) {
                effect += "Damage: " + ability.getDamage() + "  ";
            }
            if (ability.getBlock() > 0) {
                effect += "Block: " + ability.getBlock() + "  ";
            }
            if (ability.getHeal() > 0) {
                effect += "Healing: " + ability.getHeal() + "  ";
            }
            if (ability.getCooldown() > 0) {
                effect += "Cooldown: " + ability.getCooldown();
            }
            font.setColor(Color.WHITE);
            GlyphLayout effectLayout = new GlyphLayout();
            effectLayout.setText(
                font,
                effect,
                Color.WHITE,
                480,
                Align.left,
                true
            );
            font.draw(batch, effectLayout, x, y - 35);
        }
        // Begin adventure button
        beginAdventureButton.draw(batch);
        // Restore original font size
        font.getData().setScale(3f);
        font.setColor(Color.WHITE);
    }

    private void drawMap() {
        // Draw parchment background
        batch.draw(mapBackground, 0, 0, 1920, 1080);
        // Get available and previously visited locations
        List<MapNode> availableNodes = gameMap.getAvailableNodes();
        List<MapNode> visibleNodes = new java.util.ArrayList<>();
        // Keep the starting location, completed locations,
        // visited locations, and currently available locations visible
        for (List<MapNode> floor : gameMap.getFloors()) {
            for (MapNode node : floor) {
                if (node.getType() == MapNode.NodeType.START
                    || node.isCompleted()
                    || node.isVisited()
                    || availableNodes.contains(node)) {

                    visibleNodes.add(node);
                }
            }
        }
        // Draw title and floor information while SpriteBatch is active
        font.setColor(Color.BLACK);
        font.draw(batch, "ASHENBOUND", 150, 1000);
        font.draw(batch,
            "Floor: " + (gameMap.getCurrentFloor() + 1) + " / 20",
            1450, 1000);

        // IMPORTANT: End SpriteBatch before using ShapeRenderer
        batch.end();
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        // Draw paths between visible locations
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.BROWN);
        for (int i = 0; i < visibleNodes.size(); i++) {
            for (int j = i + 1; j < visibleNodes.size(); j++) {
                MapNode nodeA = visibleNodes.get(i);
                MapNode nodeB = visibleNodes.get(j);
                if (nodeA.getConnectedNodes().contains(nodeB)
                    || nodeB.getConnectedNodes().contains(nodeA)) {
                    shapeRenderer.line(
                        nodeA.getX(), nodeA.getY(),
                        nodeB.getX(), nodeB.getY()
                    );
                }
            }
        }
        shapeRenderer.end();
        // Draw elite enemy outlines
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        for (MapNode node : availableNodes) {
            if (node.getType() == MapNode.NodeType.ELITE) {
                shapeRenderer.setColor(Color.ORANGE);
                shapeRenderer.circle(node.getX(), node.getY(), 35);

                shapeRenderer.setColor(Color.GOLD);
                shapeRenderer.circle(node.getX(), node.getY(), 29);
            }
        }
        shapeRenderer.end();
        // Draw visible map locations
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (MapNode node : visibleNodes) {
            shapeRenderer.setColor(getNodeColor(node));
            shapeRenderer.circle(node.getX(), node.getY(), 24);
        }
        shapeRenderer.end();
        // IMPORTANT: Restart SpriteBatch before drawing text
        batch.begin();
        // DRAW NODE LABELS TO THE RIGHT
        font.setColor(Color.BLACK);
        for (MapNode node : visibleNodes) {
            font.draw(
                batch,
                node.getType().name(),
                node.getX() + 35,
                node.getY() + 8
            );
        }
        // MAP KEY - TOP LEFT
        font.setColor(Color.BLACK);
        font.draw(batch, "MAP KEY", 150, 925);

        batch.setColor(Color.YELLOW);
        batch.draw(pixel, 150, 850, 25, 25);
        font.draw(batch, "Enemy", 190, 870);

        batch.setColor(Color.ORANGE);
        batch.draw(pixel, 150, 805, 25, 25);
        font.draw(batch, "Elite Enemy", 190, 825);

        batch.setColor(Color.GREEN);
        batch.draw(pixel, 150, 760, 25, 25);
        font.draw(batch, "Rest Site", 190, 780);

        batch.setColor(Color.BLUE);
        batch.draw(pixel, 150, 715, 25, 25);
        font.draw(batch, "Random Event", 190, 735);

        batch.setColor(Color.SCARLET);
        batch.draw(pixel, 150, 670, 25, 25);
        font.draw(batch, "Boss", 190, 690);

        batch.setColor(Color.GRAY);
        batch.draw(pixel, 150, 625, 25, 25);
        font.draw(batch, "Previous Location", 190, 645);
    }

    private Color getNodeColor(MapNode node) {
        if (node.isCompleted()) {
            return Color.GRAY;
        }
        if (node.isVisited()) {
            return Color.PURPLE;
        }
        switch (node.getType()) {
            case START:
                return Color.BLACK;
            case ENEMY:
                return Color.YELLOW;
            case ELITE:
                return Color.ORANGE;
            case REST:
                return Color.GREEN;
            case RANDOM:
                return Color.BLUE;
            case BOSS:
                return Color.SCARLET;
            default:
                return Color.WHITE;
        }
    }

    private void updateMap() {
        // Testing shortcut: press B to fight the Bandit Leader
        if (Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            combatStartedFromMap = true;
            startCombat(new BanditLeader());
            return;
        }
        // Open or close inventory
        if (Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            inventoryOpen = !inventoryOpen;
            return;
        }
        // If inventory is open, handle inventory clicks instead
        if (inventoryOpen) {
            updateInventory();
            return;
        }
        if (!Gdx.input.justTouched()) {
            return;
        }
        Vector2 mousePosition = new Vector2(
            Gdx.input.getX(),
            Gdx.input.getY()
        );
        viewport.unproject(mousePosition);
        for (MapNode node : gameMap.getAvailableNodes()) {
            float dx = mousePosition.x - node.getX();
            float dy = mousePosition.y - node.getY();
            float distanceSquared = dx * dx + dy * dy;
            if (distanceSquared <= 24 * 24) {
                if (gameMap.selectNode(node)) {
                    switch (node.getType()) {
                        case ENEMY:
                            combatStartedFromMap = true;
                            startCombat(createRandomEnemy());
                            break;
                        case ELITE:
                            combatStartedFromMap = true;
                            startCombat(createRandomElite());
                            break;
                        case BOSS:
                            combatStartedFromMap = true;
                            startCombat(new BanditLeader());
                            break;
                        case REST:
                            inRestSite = true;
                            inMap = false;
                            break;
                        case RANDOM:
                            startRandomEvent();
                            break;
                        default:
                            break;
                    }
                }
                return;
            }
        }
    }

    private void updateInventory() {
        if (!Gdx.input.justTouched()) {
            return;
        }
        Vector2 mousePosition = new Vector2(
            Gdx.input.getX(),
            Gdx.input.getY()
        );
        viewport.unproject(mousePosition);
        Inventory inventory = player.getInventory();
        // Weapon slot
        if (mousePosition.x >= 200 && mousePosition.x <= 850 &&
            mousePosition.y >= 650 && mousePosition.y <= 820) {
            if (inventory.getWeapon() != null) {
                if (inventory.isWeaponEquipped()) {
                    inventory.unequipWeapon();
                } else {
                    inventory.equipWeapon(
                        player.getCharacterClass().getName()
                    );
                }
            }
        }
        // Armor slot
        else if (mousePosition.x >= 200 && mousePosition.x <= 850 &&
            mousePosition.y >= 420 && mousePosition.y <= 590) {
            if (inventory.getArmor() != null) {
                if (inventory.isArmorEquipped()) {
                    inventory.unequipArmor();
                } else {
                    inventory.equipArmor();
                }
            }
        }
        // Potion slot
        else if (mousePosition.x >= 200 && mousePosition.x <= 850 &&
            mousePosition.y >= 180 && mousePosition.y <= 360) {
            player.useHealthPotion();
        }
    }

    private void drawInventory() {
        Inventory inventory = player.getInventory();
        // Background
        batch.draw(gameBackground, 0, 0, 1920, 1080);
        // Dark overlay
        batch.setColor(0.02f, 0.02f, 0.05f, 0.85f);
        batch.draw(pixel, 0, 0, 1920, 1080);
        batch.setColor(Color.WHITE);
        // Title
        font.setColor(Color.GOLD);
        font.draw(batch, "INVENTORY", 0, 990, 1920,
            Align.center, false);
        font.setColor(Color.WHITE);
        font.draw(batch, "Press I to return to the map",
            0, 80, 1920, Align.center, false);
        // Weapon panel
        drawPanel(200, 650, 650, 170);
        font.setColor(Color.GOLD);
        font.draw(batch, "WEAPON", 250, 785);
        font.setColor(Color.WHITE);
        if (inventory.getWeapon() != null) {
            font.draw(batch,
                inventory.getWeapon().getDisplayName(),
                250, 730);
            font.draw(batch,
                inventory.getWeapon().getDescription(),
                250, 685);
            font.setColor(
                inventory.isWeaponEquipped() ? Color.GREEN : Color.YELLOW
            );
            font.draw(batch,
                inventory.isWeaponEquipped() ? "EQUIPPED" : "CLICK TO EQUIP",
                650, 730);
        } else {
            font.draw(batch, "No weapon found", 250, 720);
        }
        // Armor panel
        drawPanel(200, 420, 650, 170);
        font.setColor(Color.GOLD);
        font.draw(batch, "ARMOR", 250, 555);
        font.setColor(Color.WHITE);
        if (inventory.getArmor() != null) {
            font.draw(batch,
                inventory.getArmor().getDisplayName(),
                250, 500);
            font.draw(batch,
                inventory.getArmor().getDescription(),
                250, 455);
            font.setColor(
                inventory.isArmorEquipped() ? Color.GREEN : Color.YELLOW
            );
            font.draw(batch,
                inventory.isArmorEquipped() ? "EQUIPPED" : "CLICK TO EQUIP",
                650, 500);
        } else {
            font.draw(batch, "No armor found", 250, 490);
        }
        // Potion panel
        drawPanel(200, 180, 650, 180);
        font.setColor(Color.GOLD);
        font.draw(batch, "HEALTH POTIONS", 250, 325);
        font.setColor(Color.WHITE);
        font.draw(batch,
            "Potions: " + inventory.getPotions() + " / 2",
            250, 270);
        font.draw(batch, "Click to use a potion",
            250, 220);
        // Character panel on the right
        drawPanel(1050, 180, 650, 640);
        font.setColor(Color.GOLD);
        font.draw(batch, "CHARACTER", 1050, 785, 650,
            Align.center, false);
        // Character portrait
        if (portrait != null) {
            batch.draw(portrait, 1210, 330, 330, 420);
        }
        font.setColor(Color.WHITE);
        font.draw(batch, player.getName(),
            1050, 285, 650, Align.center, false);
        font.draw(batch,
            "Class: " + player.getCharacterClass().getName(),
            1050, 235, 650, Align.center, false);
        font.draw(batch,
            "HP: " + player.getHealth() + " / " + player.getMaxHealth(),
            1050, 190, 650, Align.center, false);
        font.setColor(Color.WHITE);
    }

    private Enemy createRandomEnemy() {
        int enemyChoice = random.nextInt(3);
        switch (enemyChoice) {
            case 0:
                return new Wolf();
            case 1:
                return new Zombie();
            case 2:
                return new Bandit();
            default:
                return new Wolf();
        }
    }

    private Enemy createRandomElite() {
        Enemy basicEnemy = createRandomEnemy();
        return new EliteEnemy(basicEnemy);
    }

    private void drawRestSite() {
        batch.draw(restSiteBackground, 0, 0, 1920, 1080);
        font.setColor(Color.WHITE);
        font.draw(
            batch,
            "REST SITE",
            850,
            950
        );
        font.setColor(Color.GOLD);
        font.draw(
            batch,
            "Restores 30% of Maximum HP",
            660,
            850,
            600,
            Align.center,
            false
        );
        font.setColor(Color.WHITE);
        font.draw(
            batch,
            "Continue",
            875,
            150
        );
        font.setColor(Color.WHITE);
    }

    private void updateRestSite() {
        if (Gdx.input.justTouched()) {
            Vector2 mousePosition = new Vector2(
                Gdx.input.getX(),
                Gdx.input.getY()
            );
            viewport.unproject(mousePosition);
            // Continue button area
            if (mousePosition.x >= 810 &&
                mousePosition.x <= 1110 &&
                mousePosition.y >= 90 &&
                mousePosition.y <= 190) {
                player.healAtRestSite();
                gameMap.completeCurrentNode();
                inRestSite = false;
                inMap = true;
            }
        }
    }

    private void startRandomEvent() {
        int eventChoice = random.nextInt(3);
        switch (eventChoice) {
            case 0:
                // Regular enemy
                combatStartedFromMap = true;
                startCombat(createRandomEnemy());
                break;
            case 1:
                // Elite enemy
                combatStartedFromMap = true;
                startCombat(createRandomElite());
                break;
            case 2:
                // Rest site
                inMap = false;
                inRestSite = true;
                break;
        }
    }

    private void startCombat(Enemy enemy) {
        combat = new Combat(player, enemy);
        // Reset item drops for the new encounter
        droppedItems.clear();
        dropsGenerated = false;
        // Load enemy image
        enemyTexture = new Texture(enemy.getImagePath());
        inCombat = true;
        System.out.println("Combat started against " + enemy.getName());
    }

    private void drawHealthBar(float x, float y, float width, float height,
                               int currentHealth, int maxHealth, Color barColor) {
        float percentage = Math.max(0f,
            Math.min(1f, (float) currentHealth / maxHealth));
        // Background of health bar
        batch.setColor(Color.DARK_GRAY);
        batch.draw(pixel, x, y, width, height);
        // Current health
        batch.setColor(barColor);
        batch.draw(pixel, x, y, width * percentage, height);
        batch.setColor(Color.WHITE);
    }

    private void drawPanel(float x, float y, float width, float height) {
        batch.setColor(0.04f, 0.05f, 0.09f, 0.88f);
        batch.draw(pixel, x, y, width, height);
        batch.setColor(Color.WHITE);
    }

    private void drawCombat() {
        if (combat == null) {
            return;
        }
        Enemy enemy = combat.getEnemy();
        // Background
        batch.draw(gameBackground, 0, 0, 1920, 1080);
        // Dark overlay
        batch.setColor(0.02f, 0.02f, 0.05f, 0.65f);
        batch.draw(pixel, 0, 0, 1920, 1080);
        batch.setColor(Color.WHITE);
        // Title
        font.setColor(Color.GOLD);
        font.draw(batch, "BATTLE - TURN " + combat.getTurn(),
            0, 1010, 1920, Align.center, false);
        // Character panels
        drawPanel(120, 280, 650, 650);
        drawPanel(1150, 280, 650, 650);
        // Player portrait
        if (portrait != null) {
            batch.draw(portrait, 275, 390, 340, 450);
        }
        // Enemy artwork
        if (enemyTexture != null) {
            batch.draw(enemyTexture, 1310, 390, 340, 450);
        }
        // Player information
        font.setColor(Color.WHITE);
        font.draw(batch, player.getName(), 120, 875, 650,
            Align.center, false);
        font.draw(batch, "HP: " + player.getHealth() + "/"
            + player.getMaxHealth(), 170, 355);
        drawHealthBar(170, 290, 550, 22,
            player.getHealth(), player.getMaxHealth(), Color.GREEN);
        font.draw(batch, "BLOCK: " + combat.getPlayerBlock(),
            170, 290);
        // Enemy information
        font.setColor(Color.WHITE);
        font.draw(batch, enemy.getName(), 1150, 875, 650,
            Align.center, false);
        font.draw(batch, "HP: " + enemy.getHealth() + "/"
            + enemy.getMaxHealth(), 1200, 355);
        drawHealthBar(1200, 290, 550, 22,
            enemy.getHealth(), enemy.getMaxHealth(), Color.RED);
        // Enemy intent
        if (!combat.isOver()) {
            drawPanel(650, 790, 620, 90);
            font.setColor(Color.ORANGE);
            font.draw(batch, "ENEMY INTENT", 650, 855, 620,
                Align.center, false);
            font.setColor(Color.WHITE);
            font.draw(batch, combat.getEnemyIntent(), 650, 815, 620,
                Align.center, false);
        }
        // Combat log
        drawPanel(650, 430, 620, 250);
        font.setColor(Color.GOLD);
        font.draw(batch, "COMBAT LOG", 650, 650, 620,
            Align.center, false);
        font.setColor(Color.WHITE);
        float logY = 600;
        for (String line : combat.getRecentLog()) {
            font.draw(batch, line, 670, logY, 580,
                Align.center, false);
            logY -= 55;
        }
        // Ability buttons
        if (!combat.isOver()) {
            int abilityCount = Math.min(
                abilityButtons.length,
                combat.getAbilities().size()
            );
            for (int i = 0; i < abilityCount; i++) {
                abilityButtons[i].draw(batch);
            }
        }
        // Victory or defeat
        if (combat.isOver()) {
            drawPanel(600, 430, 720, 220);
            font.setColor(combat.playerWon() ? Color.GOLD : Color.RED);
            font.draw(batch,
                combat.playerWon() ? "VICTORY!" : "DEFEAT",
                600, 620, 720, Align.center, false
            );
            font.setColor(Color.WHITE);
            if (combat.playerWon()) {
                if (droppedItems.isEmpty()) {
                    font.draw(batch,
                        "No items dropped.",
                        600, 550, 720, Align.center, false
                    );
                } else {
                    font.setColor(Color.GREEN);
                    font.draw(batch,
                        "ITEMS FOUND!",
                        600, 565, 720, Align.center, false
                    );
                    font.setColor(Color.WHITE);
                    float dropY = 515;
                    for (Item item : droppedItems) {
                        font.draw(batch,
                            "+ " + item.getDisplayName(),
                            600, dropY, 720, Align.center, false
                        );
                        dropY -= 40;
                    }
                }
            }
            combatDoneButton.draw(batch);
        }
        font.setColor(Color.WHITE);
    }

    private void updateCombat() {
        // Generate item drops once when the player wins
        if (combat.isOver() && combat.playerWon()
            && combatStartedFromMap && !dropsGenerated) {
            droppedItems = player.getInventory().rollEnemyDrops(
                player.getCharacterClass().getName()
            );
            dropsGenerated = true;
        }
        // Immediately finish the run when the final boss is defeated
        if (combat.isOver() && combat.playerWon()
            && combat.getEnemy() instanceof BanditLeader) {
            // Add final battle statistics
            totalDamageDealt += combat.getTotalDamageDealt();
            enemiesKilled++;
            // Calculate completion time
            runCompletionTime = System.nanoTime() - runStartTime;
            saveManager.completeRun(runID, playerID, runCompletionTime);
            // Update personal best
            if (bestRunTime == -1 || runCompletionTime < bestRunTime) {
                bestRunTime = runCompletionTime;
                preferences.putLong("bestRunTime", bestRunTime);
                preferences.flush();
            }
            // Switch directly to the Victory screen
            inCombat = false;
            inVictory = true;
            inMap = false;
            inGame = true;
            combatStartedFromMap = false;
            return;
        }
        if (!combat.isOver()) {
            int abilityCount = Math.min(
                abilityButtons.length,
                combat.getAbilities().size()
            );
            for (int i = 0; i < abilityCount; i++) {
                Ability ability = combat.getAbilities().get(i);
                int cooldown = combat.getCooldownLeft(i);
                abilityButtons[i].setText(
                    cooldown > 0
                        ? ability.getName() + " (" + cooldown + ")"
                        : ability.getName()
                );
                abilityButtons[i].setDisabled(cooldown > 0);
                if (abilityButtons[i].update(viewport)) {
                    combat.useAbility(i);
                }
            }
        } else if (combatDoneButton.update(viewport)) {
            inCombat = false;
            if (combat.playerWon()) {
                // Add statistics from this battle
                totalDamageDealt += combat.getTotalDamageDealt();
                enemiesKilled++;
                // Check if the final boss was defeated
                if (combat.getEnemy() instanceof BanditLeader) {
                    runCompletionTime =
                        System.nanoTime() - runStartTime;
                    // Update best speedrun record
                    if (bestRunTime == -1 ||
                        runCompletionTime < bestRunTime) {
                        bestRunTime = runCompletionTime;
                        preferences.putLong(
                            "bestRunTime",
                            bestRunTime
                        );
                        preferences.flush();
                    }
                    inVictory = true;
                    inMap = false;
                    inGame = true;
                    combatStartedFromMap = false;
                } else if (combatStartedFromMap) {
                    gameMap.completeCurrentNode();
                    inMap = true;
                    combatStartedFromMap = false;
                }
            } else {
                inGame = false;
                inMap = false;
                combatStartedFromMap = false;
            }
        }
    }

    private String formatRunTime(long timeNanos) {
        if (timeNanos < 0) {
            return "--:--";
        }
        long totalSeconds = timeNanos / 1_000_000_000L;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        long milliseconds =
            (timeNanos / 1_000_000L) % 1000;
        return String.format(
            "%02d:%02d.%03d",
            minutes,
            seconds,
            milliseconds
        );
    }

    private void drawVictoryScreen() {
        // Background
        batch.draw(gameBackground, 0, 0, 1920, 1080);
        // Dark overlay
        batch.setColor(0f, 0f, 0f, 0.75f);
        batch.draw(pixel, 0, 0, 1920, 1080);
        batch.setColor(Color.WHITE);
        // Main panel
        drawPanel(350, 120, 1220, 850);
        font.getData().setScale(3.5f);
        // Title
        font.setColor(Color.GOLD);
        font.draw(batch, "VICTORY", 0, 875, 1920,
            Align.center, false);
        font.getData().setScale(2f);
        font.setColor(Color.WHITE);
        // Character portrait
        if (portrait != null) {
            batch.draw(portrait, 480, 380, 300, 400);
        }
        // Character details
        font.setColor(Color.GOLD);
        font.draw(batch, "HERO", 850, 770);
        font.setColor(Color.WHITE);
        font.draw(batch, "Name: " + player.getName(), 850, 710);
        font.draw(batch, "Class: "
            + player.getCharacterClass().getName(), 850, 650);
        font.draw(batch, "Level: " + player.getLevel(), 850, 590);
        // Run statistics
        font.setColor(Color.GOLD);
        font.draw(batch, "RUN STATISTICS", 850, 500);
        font.setColor(Color.WHITE);
        font.draw(batch, "Damage Dealt: " + totalDamageDealt, 850, 440);
        font.draw(batch, "Health Healed: "
            + player.getTotalHealing(), 850, 390);
        font.draw(batch, "Enemies Killed: " + enemiesKilled, 850, 340);
        // Speedrun time
        font.setColor(Color.GOLD);
        font.draw(batch, "COMPLETION TIME", 850, 260);
        font.setColor(Color.WHITE);
        font.draw(batch, formatRunTime(runCompletionTime), 850, 210);
        // Personal best
        font.setColor(Color.GOLD);
        font.draw(batch, "BEST RECORD", 850, 160);
        font.setColor(Color.WHITE);
        font.draw(batch, formatRunTime(bestRunTime), 1150, 160);
        font.getData().setScale(3f);
        font.setColor(Color.WHITE);
    }

    private boolean loadSelectedSlot(int slotNumber) {
        try {
            // Retrieve the saved JSON
            String jsonData = saveManager.loadGame(playerID, slotNumber);
            if (jsonData == null) {
                System.out.println("Save slot is empty!");
                return false;
            }
            // Restore the database RunID
            runID = saveManager.getRunID(playerID, slotNumber);
            if (runID == -1) {
                System.out.println("No saved run found!");
                return false;
            }
            // Convert JSON into save data
            GameSaveData data = GameSaveData.fromJson(jsonData);
            // Restore character and map
            player = data.restoreCharacter();
            gameMap = data.restoreMap();
            // Update the selected class and gender for the portrait
            selectedClass = player.getCharacterClass();
            selectedGender = player.getGender();
            updatePortrait();
            // Set the game state
            characterCreation = false;
            characterOverview = false;
            inVictory = false;
            inCombat = false;
            inRestSite = false;
            inventoryOpen = false;
            paused = false;
            inGame = true;
            inMap = true;
            // Restart the timer for this session
            runStartTime = System.nanoTime();
            return true;
        } catch (Exception e) {
            System.err.println("Could not load game:");
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.12f, 0.04f, 0.03f, 1f);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        // ---------- INPUT HANDLING ----------
        // Handle the existing save/load slot screen first.
        if (loadScreen) {
            if (slot1Button.update(viewport)) {
                if (savingSlots) {
                    saveToSelectedSlot(1);
                } else if (loadSelectedSlot(1)) {
                    loadScreen = false;
                }
            }
            if (slot2Button.update(viewport)) {
                if (savingSlots) {
                    saveToSelectedSlot(2);
                } else if (loadSelectedSlot(2)) {
                    loadScreen = false;
                }
            }
            if (slot3Button.update(viewport)) {
                if (savingSlots) {
                    saveToSelectedSlot(3);
                } else if (loadSelectedSlot(3)) {
                    loadScreen = false;
                }
            }
            if (loadBackButton.update(viewport)) {
                loadScreen = false;
                savingSlots = false;
            }
        } else if (characterCreation) {
            updateCharacterCreation();
        } else if (characterOverview) {
            if (beginAdventureButton.update(viewport)) {
                try {
                    int characterID = saveManager.createCharacter(
                        player.getCharacterClass().getId()
                    );
                    runID = saveManager.createRun(playerID, characterID);
                    System.out.println("CharacterID: " + characterID);
                    System.out.println("RunID: " + runID);
                } catch (SQLException e) {
                    System.err.println("Could not create new run:");
                    e.printStackTrace();
                    return;
                }
                characterOverview = false;
                inGame = true;
                gameMap = new GameMap();
                inMap = true;
                totalDamageDealt = 0;
                enemiesKilled = 0;
                runStartTime = System.nanoTime();
                runCompletionTime = 0;
            }
        } else if (inVictory) {
            // Victory screen remains displayed.
        } else if (!inGame) {
            if (newGameButton.update(viewport)) {
                try {
                    playerID = saveManager.getOrCreatePlayer();
                    System.out.println("Player ID: " + playerID);
                    characterCreation = true;
                    selectedClass = new Knight();
                    selectedGender = Gender.MALE;
                    playerName = NameGenerator.randomName(selectedGender);
                    typingName = false;
                    updatePortrait();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (loadGameButton.update(viewport)) {
                try {
                    playerID = saveManager.getMostRecentPlayerID();
                    if (playerID == -1) {
                        System.out.println("No player profiles found.");
                    } else {
                        refreshSaveSlots();
                        savingSlots = false;
                        loadScreen = true;
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (settingsButton.update(viewport)) {
                System.out.println("Settings clicked!");
            }
            if (quitButton.update(viewport)) {
                Gdx.app.exit();
            }
        } else if (inGame && paused) {
            if (pauseMenu.continueButton.update(viewport)) {
                paused = false;
            }
            if (pauseMenu.saveGameButton.update(viewport)) {
                savingSlots = true;
                refreshSaveSlots();
                loadScreen = true;
            }
            if (pauseMenu.mainMenuButton.update(viewport)) {
                paused = false;
                inGame = false;
                inMap = false;
            }
            if (pauseMenu.settingsButton.update(viewport)) {
                System.out.println("Pause Settings clicked!");
            }
        } else if (inCombat) {
            updateCombat();
        } else if (inRestSite) {
            updateRestSite();
        } else if (inMap) {
            updateMap();
        } else {
            if (Gdx.input.isKeyJustPressed(Input.Keys.C)) {
                startCombat(new Wolf());
            }
        }
        // Toggle pause menu only during gameplay, not while selecting save slots.
        if (!loadScreen && inGame &&
            Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            paused = !paused;
        }
        // ---------- DRAWING ----------
        batch.begin();
        if (characterCreation) {
            batch.draw(gameBackground, 0, 0, 1920, 1080);
            drawCharacterCreation();
        } else if (characterOverview) {
            drawCharacterOverview();
        } else if (loadScreen) {
            if (inGame) {
                batch.draw(gameBackground, 0, 0, 1920, 1080);
            } else {
                batch.draw(image, 0, 0, 1920, 1080);
            }
            font.setColor(Color.WHITE);
            font.draw(
                batch,
                savingSlots ? "SAVE GAME" : "LOAD GAME",
                0, 740, 1920, Align.center, false
            );
            slot1Button.draw(batch);
            slot2Button.draw(batch);
            slot3Button.draw(batch);
            loadBackButton.draw(batch);
        } else if (inVictory) {
            drawVictoryScreen();
        } else if (inCombat) {
            drawCombat();
        } else if (inRestSite) {
            drawRestSite();
        } else if (inMap) {
            if (inventoryOpen) {
                drawInventory();
            } else {
                drawMap();
            }
        } else if (!inGame) {
            batch.draw(image, 0, 0, 1920, 1080);
            newGameButton.draw(batch);
            loadGameButton.draw(batch);
            settingsButton.draw(batch);
            quitButton.draw(batch);
        } else {
            batch.draw(gameBackground, 0, 0, 1920, 1080);

            font.setColor(Color.WHITE);
            font.draw(batch, "ASHENBOUND GAME SCREEN", 600, 900);
            if (player != null) {
                font.draw(batch, "Character: " + player.getName(), 600, 800);
                font.draw(
                    batch,
                    "Health: " + player.getHealth()
                        + " / " + player.getMaxHealth(),
                    600, 730
                );
            }
        }
        // Draw pause menu only when the save/load screen is closed.
        if (inGame && paused && !loadScreen) {
            pauseMenu.draw(batch);
        }
        batch.end();
    }


    @Override /*Deletes Everything at the End */
    public void dispose() {
        batch.dispose();
        image.dispose();
        gameBackground.dispose();
        font.dispose();
        pauseMenu.dispose();
        if (portrait != null) {
            portrait.dispose();
        }
        if (enemyTexture != null) {
            enemyTexture.dispose();
        }
        if (pixel != null) {
            pixel.dispose();
        }
        if (mapBackground != null) {
            mapBackground.dispose();
        }
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
        if (restSiteBackground != null) {
            restSiteBackground.dispose();
        }
    }}

