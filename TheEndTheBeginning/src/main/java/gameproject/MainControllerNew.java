package gameproject;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.Duration;
import main.model.Item;
import main.model.player;

/**
 * Enhanced MainController class - JavaFX Controller for "The End The Beginning" game.
 * 
 * This class serves as the primary game controller, managing the user interface
 * and game logic for the JavaFX version of the dungeon escape game. Now with
 * enhanced features including class selection, inventory system, and improved combat.
 * 
 * NEW FEATURES IN V2.0:
 * - Character class selection (Warrior, Mage, Rogue)
 * - Complete inventory system with item usage
 * - Enhanced monster encounters with proper Player integration
 * - Achievement tracking and progression system
 * - Beautiful UI styling with atmospheric text
 * - Improved combat mechanics with status effects
 * 
 * @author Abdul Fornah
 * @version 2.0 (Enhanced)
 */
public class MainControllerNew implements Initializable {
    
    // ===== JAVAFX UI COMPONENT REFERENCES =====
    @FXML private TextArea gameTextArea;    // Main game text display area
    @FXML private TextField inputField;     // Player text input field
    @FXML private Button submitButton;      // Submit player input
    @FXML private Button startButton;       // Start new game
    @FXML private Button statsButton;       // Display player statistics
    @FXML private Button resetButton;       // Reset/restart game
    @FXML private Label healthLabel;        // Player health display
    @FXML private Label defenseLabel;       // Player defense display
    @FXML private Label attackLabel;        // Player attack display
    @FXML private Label levelLabel;         // Player level display
    
    // ===== GAME STATE MANAGEMENT =====
    private player player;                  // Enhanced player system
    private GameState gameState;            // Legacy compatibility system
    private boolean isGameRunning = false;
    private boolean waitingForInput = false;
    private String expectedInputType = "";
    private Monster currentMonster;
    private int monsterHealth = 0;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize enhanced player system
        player = new player();
        
        // Initialize legacy game state for compatibility
        gameState = new GameState();
        
        displayWelcomeMessage();
        
        // Allow Enter key to submit input
        inputField.setOnAction(event -> handleSubmit());
        
        // Initialize UI
        updateUI();
    }
    
    private void displayWelcomeMessage() {
        appendToGameText("═══════════════════════════════════════════════════════════\n");
        appendToGameText("    ⚔️  终结与开端 - 地牢逃脱 v3.0  ⚔️\n");
        appendToGameText("═══════════════════════════════════════════════════════════\n\n");
        
        appendToGameText("欢迎你，勇敢的冒险者，来到这片神秘与危险的地牢...\n\n");
        
        appendToGameText("🏰 你发现自己置身于一座古老地牢的入口处\n");
        appendToGameText("💀 传说中这里藏着宝藏和恶魔\n");
        appendToGameText("🗝️ 只有聪明且强大的人才能找到通往自由的道路\n\n");
        
        appendToGameText("═══ 主要功能 ═══\n");
        appendToGameText("• 选择你的角色职业（战士、法师、盗贼）\n");
        appendToGameText("• 收集强大的物品和装备\n");
        appendToGameText("• 调整各种特殊怪物\n");
        appendToGameText("• 共计五十个关卡\n");
        appendToGameText("• 保存和加载你的挑战\n");
        appendToGameText("• 解锁成就并查看你的进度\n\n");
        
        appendToGameText("🎮 准备开始时请点击\"开始新游戏\"！\n");
        appendToGameText("📋 使用\"查看统计\"来检查你的进度\n");
        appendToGameText("💾 你的进度会自动保存！\n\n");
    }
    
    @FXML
    public void handleStart() {
        if (!isGameRunning) {
            startNewGame();
        }
    }
    
    @FXML
    public void handleSubmit() {
        String input = inputField.getText().trim();
        if (!input.isEmpty() && waitingForInput) {
            processInput(input);
            inputField.clear();
        }
    }
    
    @FXML
    public void handleStats() {
        if (isGameRunning && player != null) {
            appendToGameText("\n" + player.getDetailedStats() + "\n");
        } else {
            appendToGameText("\n═══ 基础状态 ═══\n");
            appendToGameText("生命值: " + gameState.getHealth() + "\n");
            appendToGameText("防御力: " + gameState.getDefense() + "\n");
            appendToGameText("攻击力: " + gameState.getAttack() + "\n");
            appendToGameText("等级: " + gameState.getLevel() + "\n\n");
        }
    }
    
    @FXML
    public void handleReset() {
        resetGame();
    }
    
    private void startNewGame() {
        player = new player();
        gameState.resetGame();
        isGameRunning = true;
        gameTextArea.clear();
        
        appendToGameText("═══ 开始你的冒险之旅 ═══\n\n");
        
        // Check for existing save
        if (SaveManager.saveExists()) {
            appendToGameText("💾 当前有一个存档\n");
            appendToGameText("   你想加载它还是开始新游戏?\n");
            appendToGameText("   输入 ‘加载’ 或 ‘新’: ");
            waitingForInput = true;
            expectedInputType = "LOAD_OR_NEW";
            return;
        }
        
        appendToGameText("🏰 古老的地牢蔚然矗立在你面前...\n");
        appendToGameText("🕰️ 你的命运在这些被诅咒的大厅中等待着你.\n\n");

        appendToGameText("🤔 有胆子进去吗？ (YES/NO): ");
        waitingForInput = true;
        expectedInputType = "START_CONFIRMATION";
        updateUI();
    }
    
    private void processInput(String input) {
        waitingForInput = false;
        
        switch (expectedInputType) {
            case "LOAD_OR_NEW" -> {
                if (input.equalsIgnoreCase("加载") || input.equalsIgnoreCase("L")) {
                    loadSavedGame();
                } else if (input.equalsIgnoreCase("新") || input.equalsIgnoreCase("N")) {
                    appendToGameText("\n🗑️ 开始新的冒险（旧存档将被覆盖）...\n\n");
                    appendToGameText("🏰 古老的地牢蔚然矗立在你面前...\n");
                    appendToGameText("🕰️ 你的命运在这些被诅咒的大厅中等待着你.\n\n");
                    appendToGameText("🤔 有胆子进去吗？(Y/N): ");
                    waitingForInput = true;
                    expectedInputType = "START_CONFIRMATION";
                } else {
                    appendToGameText("请输入 LOAD or NEW: ");
                    waitingForInput = true;
                }
            }
            case "START_CONFIRMATION" -> {
                if (input.equalsIgnoreCase("YES") || input.equalsIgnoreCase("Y")|| input.equalsIgnoreCase("是")) {
                    askForPlayerClass();
                } else if (input.equalsIgnoreCase("NO") || input.equalsIgnoreCase("N")|| input.equalsIgnoreCase("否")) {
                    showCredits();
                    isGameRunning = false;
                } else {
                    appendToGameText("请输入 YES or NO: ");
                    waitingForInput = true;
                }
            }
            case "CLASS_SELECTION" -> handleClassSelection(input);
            case "DIFFICULTY" -> handleDifficultySelection(input);
            case "PLAYER_NAME" -> {
                player.setName(input);
                startGameplay();
            }
            case "ROOM_ACTION" -> handleRoomAction(input);
            case "MONSTER_ACTION" -> handleMonsterAction(input);
            case "COMBAT_ACTION" -> handleCombatAction(input);
            case "INVENTORY_ACTION" -> handleInventoryAction(input);
        }
    }
    
    private void askForPlayerClass() {
        appendToGameText("\n⚔️ 请选择你的冒险职业:\n\n");
        appendToGameText("🛡️  1: 战士 - 高生命值和防御力，稳定伤害\n");
        appendToGameText("   → 起始属性: 120 HP, 15 ATK, 8 DEF\n\n");
        
        appendToGameText("🧙  2: 法师 - 攻击力高、经验获取效率较高(+20% 经验值)，生命值于防御力较低\n");
        appendToGameText("   → 起始属性: 80 HP, 25 ATK, 3 DEF (+20% EXP)\n\n");
        
        appendToGameText("😏  3: 盗贼 - 各项能力均衡，暴击率较高(+30% 暴击率)\n");
        appendToGameText("   → 起始属性: 100 HP, 20 ATK, 5 DEF (+30% Crit)\n\n");
        
        appendToGameText("🎯 Enter 1, 2, or 3: ");
        waitingForInput = true;
        expectedInputType = "CLASS_SELECTION";
    }
    
    private void handleClassSelection(String input) {
        try {
            int classChoice = Integer.parseInt(input);
            main.model.player.PlayerClass chosenClass;
            
            switch (classChoice) {
                case 1 -> {
                    chosenClass = main.model.player.PlayerClass.WARRIOR;
                    appendToGameText("\n🛡️ 你选择了战士!\n");
                    appendToGameText("你具备坚韧的特性，能够以坚定不易的气度于面对危险.\n");
                }
                case 2 -> {
                    chosenClass = main.model.player.PlayerClass.MAGE;
                    appendToGameText("\n🧙 你选择了法师!\n");
                    appendToGameText("你可与运用神秘的力量，让牛顿掀开棺材板.\n");
                }
                case 3 -> {
                    chosenClass = main.model.player.PlayerClass.ROGUE;
                    appendToGameText("\n😏 你选择了盗贼!\n");
                    appendToGameText("高机动性的你习惯了从角落发起袭击.\n");
                }
                default -> {
                    appendToGameText("请输入 1, 2, or 3: ");
                    waitingForInput = true;
                    return;
                }
            }
            
            player.setPlayerClass(chosenClass);
            askForDifficulty();
            
        } catch (NumberFormatException e) {
            appendToGameText("请输入有效数字 (1-3): ");
            waitingForInput = true;
        }
    }
    
    private void askForDifficulty() {
        appendToGameText("\n⚙️ 请选择你要挑战的难度:\n\n");
        appendToGameText("👍 1: 简单 - 药品和物品数量提升，只能说开心就好。\n");
        appendToGameText("⚖️ 2: 常规 - 正常难度，基本上是个人就能通过。\n");
        appendToGameText("🔥 3: 困难 - 难度稍微有点提升了，资源产量降低。\n");
        appendToGameText("☠️ 4: 地狱 - 不错的气魄，只有真正的勇者（或者sb）才敢挑战的难度。\n\n");
        appendToGameText("🎯 Enter 1-4: ");
        waitingForInput = true;
        expectedInputType = "DIFFICULTY";
    }
    
    private void handleDifficultySelection(String input) {
        try {
            int difficulty = Integer.parseInt(input);
            if (difficulty >= 1 && difficulty <= 4) {
                appendToGameText("\n⚙️ Difficulty set!\n");
                askForPlayerName();
            } else {
                appendToGameText("请输入有效数字 1-4: ");
                waitingForInput = true;
            }
        } catch (NumberFormatException e) {
            appendToGameText("请输入有效数字 (1-4): ");
            waitingForInput = true;
        }
    }
    
    private void askForPlayerName() {
        appendToGameText("\n📝 那些卖唱的想要打着你的名头去赚钱，所以你的名字是__? ");
        waitingForInput = true;
        expectedInputType = "PLAYER_NAME";
    }
    
    private void startGameplay() {
        appendToGameText("\n🌙 你在一个又冷又黑的地牢里醒了，空气里全是铁锈和蜡烛的气息\n");
        appendToGameText("💪 希望你能通过这个考验, " + player.getName() + "。 祝你好运。\n\n");
        
        // Sync player stats to legacy system for compatibility
        syncPlayerToGameState();
        
        displayPlayerStats();
        continueGameplay();
    }
    
    /**
     * Loads a saved game from disk and restores player state.
     */
    private void loadSavedGame() {
        SaveManager.SaveData saveData = SaveManager.loadGame();
        
        if (saveData == null) {
            appendToGameText("\n❌ 加载存档时出现异常，开始新游戏...\n\n");
            appendToGameText("🤔 有胆子进去吗? (YES/NO): ");
            waitingForInput = true;
            expectedInputType = "START_CONFIRMATION";
            return;
        }
        
        try {
            // Restore player class
            main.model.player.PlayerClass loadedClass = 
                main.model.player.PlayerClass.valueOf(saveData.playerClass);
            player = new player(saveData.name, loadedClass);
            
            // Restore player stats
            player.restoreSaveData(
                saveData.level,
                saveData.experience,
                saveData.health,
                saveData.maxHealth,
                saveData.attack,
                saveData.defense,
                saveData.magic,
                saveData.roomsExplored,
                saveData.monstersDefeated
            );
            
            player.setDungeonLevel(saveData.dungeonLevel);
            
            // Sync to game state
            gameState.resetGame();
            gameState.setLevel(saveData.dungeonLevel);
            syncPlayerToGameState();
            
            appendToGameText("\n✅ 游戏加载成功!\n");
            appendToGameText("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            appendToGameText("📜 欢迎回来, " + player.getName() + "!\n");
            appendToGameText("🏰 你从楼层爬起 " + saveData.dungeonLevel + "\n");
            appendToGameText("⭐ 当前人物等级: " + saveData.level + "\n");
            appendToGameText("❤️  生命值: " + saveData.health + "/" + saveData.maxHealth + "\n");
            appendToGameText("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
            
            updateUI();
            continueGameplay();
            
        } catch (Exception e) {
            appendToGameText("\n❌ 还原数据时出错: " + e.getMessage() + "\n");
            appendToGameText("开始新游戏...\n\n");
            player = new player();
            gameState.resetGame();
            appendToGameText("🤔 有胆子进去吗? (YES/NO): ");
            waitingForInput = true;
            expectedInputType = "START_CONFIRMATION";
        }
    }
    
    /**
     * Auto-saves the current game state.
     */
    private void autoSave() {
        if (player != null && isGameRunning) {
            boolean success = SaveManager.saveGame(player, gameState.getLevel());
            if (success) {
                // Optionally show save indicator (commented out to avoid spam)
                // appendToGameText("💾 Game auto-saved.\n");
            }
        }
    }
    
    
    private void syncPlayerToGameState() {
        gameState.setHealth(player.getHealth());
        gameState.setAttack(player.getAttack());
        gameState.setDefense(player.getDefense());
        gameState.setLevel(player.getDungeonLevel());
    }
    
    private void continueGameplay() {
        if (gameState.getLevel() >= 50) {
            appendToGameText("\n🎉 漂亮!你成功的逃出了这个鬼地方\n");
            appendToGameText("🏆 恭喜, " + player.getName() + "! 你是个英雄!\n");
            appendToGameText("⭐ 你征服了这五十层楼!真是一个具备传奇属性的壮举!\n\n");
            showCredits();
            isGameRunning = false;
            return;
        }
        
        if (player.getHealth() <= 0) {
            appendToGameText("\n💀 游戏结束! 菜鸡，重开吧.\n");
            appendToGameText("⚰️ 你的冒险到此结束, " + player.getName() + "...\n\n");
            showCredits();
            isGameRunning = false;
            return;
        }
        
        appendToGameText("\n📍 楼层 " + gameState.getLevel() + " :\n");
        appendToGameText("🚪 房间 " + gameState.getRoom() + " :\n\n");
        
        // Auto-save progress
        autoSave();
        
        int gameEvent = (int) (Math.random() * 4);
        
        if (gameEvent != 3) {
            appendToGameText("🤔 你想要做什么, " + player.getName() + "?\n");
            appendToGameText(" 1: 搜索房间\n 2: 移动到下一个房间\n 3: 检查状态\n 4: 查看背包\n");
            appendToGameText("输入 1-4: ");
            waitingForInput = true;
            expectedInputType = "ROOM_ACTION";
            gameState.setCurrentEvent(gameEvent);
        } else {
            encounterMonster();
        }
    }
    
    private void handleRoomAction(String input) {
        try {
            int choice = Integer.parseInt(input);
            switch (choice) {
                case 1 -> {
                    if (gameState.getRoomSearches() < 3) {
//                        appendToGameText("🔍 You search the room carefully...\n");
                        appendToGameText("🔍 你仔细地搜查了这个房间...\n");
                        gameState.incrementRoomSearches();
                        gameState.incrementRoom();
                        player.recordRoomExplored();
                        handleRoomEvent();
                    } else {
//                        appendToGameText("👀 You've searched enough. Better move on.\n");
                        appendToGameText("👀 你已经搜查了很久了，最好继续前进。\n");
                        gameState.nextLevel();
                        player.setDungeonLevel(gameState.getLevel());
                        handleRoomEvent();
                    }
                }
                case 2 -> {
//                    appendToGameText("🚶 You move to the next room.\n");
                    appendToGameText("🚶 你走进了下一个房间。\n");
                    gameState.nextLevel();
                    player.setDungeonLevel(gameState.getLevel());
                    handleRoomEvent();
                }
                case 3 -> {
                    handleStats();
                    continueGameplay();
                }
                case 4 -> showInventory();
                default -> {
                    appendToGameText("请输入 1, 2, 3, or 4: ");
                    waitingForInput = true;
                }
            }
        } catch (NumberFormatException e) {
            appendToGameText("请输入有效数字 (1-4): ");
            waitingForInput = true;
        }
    }
    
    private void handleRoomEvent() {
        int event = gameState.getCurrentEvent();
        
        switch (event) {
            case 0 -> {
                // Find item
                Item foundItem = Item.generateRandomItem(gameState.getLevel());
                if (player.addItem(foundItem)) {
                    appendToGameText("✨ 你找到了 " + foundItem.getDisplayName() + "!\n");
                    appendToGameText("📦 " + foundItem.getDescription() + "\n");
                } else {
                    appendToGameText("💼 你的背包已经满了！无法获取更多物品。 " + foundItem.getName() + ".\n");
                }
            }
            case 1 -> {
                // Health event
                int healthGain = 10 + (int) (Math.random() * 20);
                int actualHealing = player.heal(healthGain);
                appendToGameText("❤️ 你找到了养生泉! 恢复了 " + actualHealing + " 生命值.\n");
            }
            case 2 -> {
                // Experience event
                int expGain = 20 + gameState.getLevel() * 5;
                boolean leveledUp = player.gainExperience(expGain);
                appendToGameText("⭐ 你找到了古老的符文! 获得了 " + expGain + " 经验.\n");
                if (leveledUp) {
                    appendToGameText("🎉 等级提升! 你变得更强大了!\n");
                }
            }
        }
        
        syncPlayerToGameState();
        updateUI();
        continueGameplay();
    }
    
    private void encounterMonster() {
        // Create a monster based on current level
        String[] monsterNames = {"地精", "兽人", "洞穴潜伏者", "食尸鬼", "暗影兽",};
        int index = Math.min(monsterNames.length - 1, gameState.getLevel() / 2);
        String monsterName = monsterNames[index];
        
        int baseHealth = 30 + (gameState.getLevel() * 10);
        int baseAttack = 5 + (gameState.getLevel() * 3);
        
        currentMonster = new Monster(monsterName, baseHealth, baseAttack, "使用X");
        monsterHealth = currentMonster.getHealth();
        
        appendToGameText("⚠️ 一个 " + monsterName + " ，对你发起了攻击!\n");
        appendToGameText("👹 生命值: " + monsterHealth + " | 攻击力: " + currentMonster.getAttack() + "\n\n");
        
        appendToGameText("🤺 你想怎么做?\n");
        appendToGameText(" 1: 攻击\n 2: 跑路\n 3: 使用物品\n");
        appendToGameText("输入 1-3: ");
        waitingForInput = true;
        expectedInputType = "MONSTER_ACTION";
    }
    
    private void handleMonsterAction(String input) {
        try {
            int choice = Integer.parseInt(input);
            switch (choice) {
                case 1 -> startCombat();
                case 2 -> {
                    if (Math.random() < 0.6) {
                        appendToGameText("💨 逃跑成功，你跑到隔壁房间去了!\n");
                        gameState.nextLevel();
                        player.setDungeonLevel(gameState.getLevel());
                        continueGameplay();
                    } else {
                        appendToGameText("❌ 逃跑失败!怪物发起了攻击\n");
                        int damage = currentMonster.calculateDamage() / 2;
                        int actualDamage = player.takeDamage(damage);
                        appendToGameText("💔 你失去了 " + actualDamage + " 生命值!\n");
                        syncPlayerToGameState();
                        updateUI();
                        continueGameplay();
                    }
                }
                case 3 -> {
                    if (player.getInventory().isEmpty()) {
                        appendToGameText("🎒 你的背包是空的! 选择其他行为。\n");
                        handleMonsterAction("0"); // Invalid choice to re-prompt
                    } else {
                        showInventory();
                    }
                }
                default -> {
                    appendToGameText("请输入 1, 2, or 3: ");
                    waitingForInput = true;
                }
            }
        } catch (NumberFormatException e) {
            appendToGameText("请输入有效数字 (1-3): ");
            waitingForInput = true;
        }
    }
    
    private void startCombat() {
        appendToGameText("⚔️ 战斗开始!\n\n");
        executeCombatRound();
    }
    
    private void executeCombatRound() {
        if (!currentMonster.isAlive()) {
            appendToGameText("🏆 胜利 " + currentMonster.getName() + " 已经被击败了!\n");
            
            // Reward experience and potential 等级提升
            int expReward = 30 + (gameState.getLevel() * 10);
            boolean leveledUp = player.gainExperience(expReward);
            appendToGameText("⭐ 你获得了 " + expReward + " 经验!\n");
            
            if (leveledUp) {
                appendToGameText("🎉 等级提升! 你变得更强大了!\n");
            }
            
            // Record kill for achievements
            player.recordMonsterKill();
            
            // Advance to next level
            gameState.nextLevel();
            player.setDungeonLevel(gameState.getLevel());
            
            syncPlayerToGameState();
            updateUI();
            continueGameplay();
            return;
        }
        
        if (!player.isAlive()) {
            appendToGameText("💀 你被击败了...\n");
            showCredits();
            isGameRunning = false;
            return;
        }
        
        // Player attacks first
        int playerDamage = player.calculateDamage();
        currentMonster.takeDamage(playerDamage);
        appendToGameText("⚔️ 你造成了 " + playerDamage + " 伤害! 怪物生命值: " + currentMonster.getHealth() + "\n");
        
        // Check if monster is defeated
        if (!currentMonster.isAlive()) {
            executeCombatRound(); // Re-run to handle victory
            return;
        }
        
        // Monster attacks back
        int monsterDamage = currentMonster.calculateDamage();
        int actualDamage = player.takeDamage(monsterDamage);
        appendToGameText("💢  " + currentMonster.getName() + " 造成了 " + actualDamage + " 伤害! 你剩余的生命值: " + player.getHealth() + "\n");
        
        syncPlayerToGameState();
        updateUI();
        
        // Check if player is defeated
        if (!player.isAlive()) {
            executeCombatRound(); // Re-run to handle defeat
            return;
        }
        
        // Continue combat
        appendToGameText("\n🤺 是否继续战斗? 1: 是  2: 逃跑\n");
        appendToGameText("输入 1-2: ");
        waitingForInput = true;
        expectedInputType = "COMBAT_ACTION";
    }
    
    private void handleCombatAction(String input) {
        try {
            int choice = Integer.parseInt(input);
            switch (choice) {
                case 1 -> executeCombatRound();
                case 2 -> {
                    if (Math.random() < 0.4) {
                        appendToGameText("💨 逃跑成功! 已经脱离战斗!\n");
                        continueGameplay();
                    } else {
                        appendToGameText("❌ 逃跑失败! 继续战斗!\n");
                        executeCombatRound();
                    }
                }
                default -> {
                    appendToGameText("请输入 1 or 2: ");
                    waitingForInput = true;
                }
            }
        } catch (NumberFormatException e) {
            appendToGameText("请输入有效数字 (1-2): ");
            waitingForInput = true;
        }
    }
    
    private void handleInventoryAction(String input) {
        try {
            if (input.equalsIgnoreCase("back") || input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("返回")) {
                if (currentMonster != null && currentMonster.isAlive()) {
                    // Return to monster encounter
                    appendToGameText("\n🤺 返回战斗页面!\n");
                    appendToGameText(" 1: 攻击\n 2: 尝试逃跑\n 3: 使用物品\n");
                    appendToGameText("输入 1-3: ");
                    waitingForInput = true;
                    expectedInputType = "MONSTER_ACTION";
                } else {
                    continueGameplay();
                }
                return;
            }
            
            int itemIndex = Integer.parseInt(input) - 1;
            List<Item> inventory = player.getInventory();
            
            if (itemIndex < 0 || itemIndex >= inventory.size()) {
                appendToGameText("无效的参数， 请重新输入 '返回': ");
                waitingForInput = true;
                return;
            }
            
            Item selectedItem = inventory.get(itemIndex);
            appendToGameText("\n📦 使用了 " + selectedItem.getName() + "...\n");
            if (player.useItem(selectedItem.getName())) {
                appendToGameText("✅ 物品使用成功!\n");
            } else {
                appendToGameText("❌ 无法使用这个物品.\n");
            }
            
            syncPlayerToGameState();
            updateUI();
            
            // Continue based on context
            PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
            if (currentMonster != null && currentMonster.isAlive()) {
                pause.setOnFinished(e -> {
                    appendToGameText("\n🤺 返回到战斗页面!\n");
                    appendToGameText(" 1: 攻击\n 2: 尝试逃跑\n 3: 使用物品\n");
                    appendToGameText("输入 1-3: ");
                    waitingForInput = true;
                    expectedInputType = "MONSTER_ACTION";
                });
            } else {
                pause.setOnFinished(e -> continueGameplay());
            }
            pause.play();
            
        } catch (NumberFormatException e) {
            appendToGameText("请输入一个物品编号或'返回': ");
            waitingForInput = true;
        }
    }
    
    private void showInventory() {
        appendToGameText("\n" + player.getInventoryString() + "\n");
        
        if (!player.getInventory().isEmpty()) {
            appendToGameText("\n🎯 输入需要使用的物品编号, 或 '返回' 退出背包: ");
            waitingForInput = true;
            expectedInputType = "INVENTORY_ACTION";
        } else {
            // Empty inventory, return to appropriate context
            PauseTransition pause = new PauseTransition(Duration.seconds(2));
            if (currentMonster != null && currentMonster.isAlive()) {
                pause.setOnFinished(e -> {
                    appendToGameText("\n🤺 返回到战斗页面!\n");
                    appendToGameText(" 1: 攻击\n 2: 尝试逃跑\n 3: 使用物品\n");
                    appendToGameText("输入 1-3: ");
                    waitingForInput = true;
                    expectedInputType = "MONSTER_ACTION";
                });
            } else {
                pause.setOnFinished(e -> continueGameplay());
            }
            pause.play();
        }
    }
    
    private void displayPlayerStats() {
        appendToGameText("\n═══角色状态 ═══\n");
        appendToGameText("❤️ 健康值: " + player.getHealth() + "/" + player.getMaxHealth() + "\n");
        appendToGameText("🛡️ 防御力: " + player.getDefense() + "\n");
        appendToGameText("⚔️ 攻击力: " + player.getAttack() + "\n");
        appendToGameText("📈 等级: " + player.getLevel() + "\n");
        appendToGameText("⭐ 经验: " + player.getExperience() + "/" + player.getExperienceToNext() + "\n\n");
    }
    
    private void showCredits() {
        appendToGameText("\n═══ CREDITS ═══\n");
        appendToGameText("🎮 游戏开发者: Abdul Fornah\n");
        appendToGameText("🌍 游戏翻译: Fengyu\n");
        appendToGameText("🛠️ 项目技术: Java + JavaFX\n");
        appendToGameText("🎨 Enhanced UI & Complete RPG System\n");
        appendToGameText("🏆 感谢你的游玩!\n\n");
        
        if (!player.getAchievements().isEmpty()) {
            appendToGameText("🏅 你的成就:\n");
            for (String achievement : player.getAchievements()) {
                appendToGameText("   ★ " + achievement + "\n");
            }
            appendToGameText("\n");
        }
    }
    
    private void resetGame() {
        player = new player();
        gameState.resetGame();
        isGameRunning = false;
        waitingForInput = false;
        expectedInputType = "";
        currentMonster = null;
        monsterHealth = 0;
        gameTextArea.clear();
        displayWelcomeMessage();
        updateUI();
    }
    
    private void updateUI() {
        if (player != null) {
            healthLabel.setText("❤ 生命值: " + player.getHealth());
            defenseLabel.setText("🛡 防御力: " + player.getDefense());
            attackLabel.setText("⚔ 攻击力: " + player.getAttack());
            levelLabel.setText("📈 等级: " + player.getLevel());
            
            // Add visual feedback for low health  低血量反馈
            if (player.getHealth() <= player.getMaxHealth() * 0.25) {
                healthLabel.getStyleClass().add("low-health");
            } else {
                healthLabel.getStyleClass().remove("low-health");
            }
        } else {
            healthLabel.setText("❤ 生命值: " + gameState.getHealth());
            defenseLabel.setText("🛡 防御力: " + gameState.getDefense());
            attackLabel.setText("⚔ 攻击力: " + gameState.getAttack());
            levelLabel.setText("📈 等级: " + gameState.getLevel());
        }
    }
    
    private void appendToGameText(String text) {
        gameTextArea.appendText(text);
    }
    
    // ===== LEGACY GAMESTATE CLASS FOR COMPATIBILITY =====
    private static class GameState {
        private int health = 100;
        private int defense = 1;
        private int attack = 1;
        private int level = 1;
        private int room = 0;
        private int roomSearches = 0;
        private int currentEvent = 0;
        
        public void resetGame() {
            health = 100;
            defense = 1;
            attack = 1;
            level = 1;
            room = 0;
            roomSearches = 0;
            currentEvent = 0;
        }
        
        public void nextLevel() {
            level++;
            room = 0;
            roomSearches = 0;
        }
        
        public void incrementRoom() { room++; }
        public void incrementRoomSearches() { roomSearches++; }
        
        // Getters and setters
        public int getHealth() { return health; }
        public void setHealth(int health) { this.health = health; }
        public int getDefense() { return defense; }
        public void setDefense(int defense) { this.defense = defense; }
        public int getAttack() { return attack; }
        public void setAttack(int attack) { this.attack = attack; }
        public int getLevel() { return level; }
        public void setLevel(int level) { this.level = level; }
        public int getRoom() { return room; }
        public int getRoomSearches() { return roomSearches; }
        public int getCurrentEvent() { return currentEvent; }
        public void setCurrentEvent(int event) { this.currentEvent = event; }
    }
}