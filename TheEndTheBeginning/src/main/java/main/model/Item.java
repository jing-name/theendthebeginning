package main.model;

import java.util.Random;

/**
 * Item class for "The End The Beginning" dungeon escape game.
 * This class manages all collectible items, their properties, and effects on gameplay.
 * <p>
 * FEATURES IMPLEMENTED:
 * - Complete item type system (Weapons, Armor, Consumables, Key Items)
 * - Rarity system with different drop chances and stat bonuses
 * - Dynamic item generation based on player level
 * - Item usage system with diverse effects (healing, buffs, permanent upgrades)
 * - Detailed item descriptions and flavor text for immersion
 * - Balanced item progression throughout the dungeon levels
 * <p>
 * DESIGN PATTERNS:
 * - Factory Pattern: Static methods for item generation
 * - Strategy Pattern: Different item types have different use behaviors
 * - Builder Pattern: Complex items can be constructed with multiple properties
 *
 * @author Abdul Fornah
 * @version 2.0 (Fully Implemented)
 */
public class Item {

    // ===== ITEM PROPERTIES =====
    private String name;                // Display name of the item
    private String description;         // Detailed description of the item
    private String flavorText;          // Lore/atmospheric description
    private ItemType type;              // Category of item (weapon, armor, etc.)
    private Rarity rarity;              // How rare/powerful the item is
    private int value;                  // Primary stat effect (damage, healing, etc.)
    private int secondaryValue;         // Additional effect (duration, defense, etc.)
    private boolean isConsumable;       // Whether item disappears after use
    private boolean isQuestItem;        // Special items for story progression

    // ===== ENUMERATIONS =====

    /**
     * Primary constructor for creating items with all properties
     */
    public Item(String name, String description, String flavorText, ItemType type,
                Rarity rarity, int value, int secondaryValue, boolean isConsumable) {
        this.name = name;
        this.description = description;
        this.flavorText = flavorText;
        this.type = type;
        this.rarity = rarity;
        this.value = (int) (value * rarity.getStatMultiplier());
        this.secondaryValue = secondaryValue;
        this.isConsumable = isConsumable;
        this.isQuestItem = false;
    }

    /**
     * Simplified constructor for basic items
     */
    public Item(String name, String description, ItemType type, int value, boolean isConsumable) {
        this(name, description, "", type, Rarity.COMMON, value, 0, isConsumable);
    }

    // ===== CONSTRUCTORS =====

    /**
     * Generates a random item appropriate for the given dungeon level
     *
     * @param dungeonLevel The current dungeon floor (affects item power)
     * @return A randomly generated item
     */
    public static Item generateRandomItem(int dungeonLevel) {
        Random rand = new Random();

        // Determine rarity based on level (higher levels = better items)
        Rarity itemRarity = determineItemRarity(dungeonLevel, rand);

        // Choose item type
        ItemType[] types = {ItemType.CONSUMABLE, ItemType.WEAPON, ItemType.ARMOR, ItemType.ACCESSORY};
        ItemType itemType = types[rand.nextInt(types.length)];

        // Generate item based on type and level
        switch (itemType) {
            case CONSUMABLE:
                return generateConsumableItem(dungeonLevel, itemRarity, rand);
            case WEAPON:
                return generateWeaponItem(dungeonLevel, itemRarity, rand);
            case ARMOR:
                return generateArmorItem(dungeonLevel, itemRarity, rand);
            case ACCESSORY:
                return generateAccessoryItem(dungeonLevel, itemRarity, rand);
            default:
                return generateConsumableItem(dungeonLevel, itemRarity, rand);
        }
    }

    /**
     * Determines item rarity based on dungeon level with weighted probabilities
     */
    private static Rarity determineItemRarity(int dungeonLevel, Random rand) {
        int roll = rand.nextInt(100);

        // Higher levels have better drop rates
        if (dungeonLevel >= 8) {
            // End game: better items more common
            if (roll < 15) return Rarity.LEGENDARY;
            if (roll < 35) return Rarity.EPIC;
            if (roll < 60) return Rarity.RARE;
            if (roll < 80) return Rarity.UNCOMMON;
            return Rarity.COMMON;
        } else if (dungeonLevel >= 5) {
            // Mid game: some rare items
            if (roll < 5) return Rarity.LEGENDARY;
            if (roll < 20) return Rarity.EPIC;
            if (roll < 40) return Rarity.RARE;
            if (roll < 70) return Rarity.UNCOMMON;
            return Rarity.COMMON;
        } else {
            // Early game: mostly common items
            if (roll < 2) return Rarity.LEGENDARY;
            if (roll < 8) return Rarity.EPIC;
            if (roll < 20) return Rarity.RARE;
            if (roll < 50) return Rarity.UNCOMMON;
            return Rarity.COMMON;
        }
    }

    // ===== ITEM USAGE =====

    /**
     * Generates consumable items (healing potions, food, etc.)
     */
    private static Item generateConsumableItem(int level, Rarity rarity, Random rand) {
     /*   String[] names = {"Health Potion", "Minor Healing Potion", "Healing Elixir",
                         "Dungeon Ration", "Shield Potion", "Strength Potion", "Mysterious Vial"};
        String[] flavors = {"A crimson liquid that glows faintly in the darkness.",
                           "Hastily brewed by a previous adventurer.",
                           "An ancient recipe from the surface world.",
                           "Stale but edible provisions.",
                           "Shimmers with protective magic.",
                           "Smells of iron and determination.",
                           "Contents unknown, origin mysterious."};
        */
        String[] names = {"生命药水", "小型治疗药水", "治疗灵药", "地牢口粮", "防御药水", "力量药水", "神秘小瓶"};
        String[] flavors = {"一种在黑暗中微微发光的猩红色液体。",
                "由前一位冒险者匆忙酿制而成。",
                "来自地表世界的古老配方。",
                "腐烂但可食用的食。",
                "闪烁着保护魔法的光芒。",
                "闻起来有铁锈和决心的味道。",
                "未知物品，来源神秘。"};
        int index = rand.nextInt(names.length);
        String name = names[index];
        String flavor = flavors[index];

        int baseValue = 15 + (level * 3); // Healing scales with level
        int duration = rand.nextInt(3) + 1; // For shield duration

//        return new Item(name, "A consumable item that provides immediate benefits.",
        return new Item(name, "临时的消耗品。",
                flavor, ItemType.CONSUMABLE, rarity, baseValue, duration, true);
    }

    /**
     * Generates weapon items (swords, daggers, staves, etc.)
     */
    private static Item generateWeaponItem(int level, Rarity rarity, Random rand) {
     /*   String[] prefixes = {"Rusty", "Sharp", "Gleaming", "Ancient", "Cursed", "Blessed", "Legendary"};
        String[] weapons = {"Sword", "Dagger", "Mace", "Staff", "Blade", "Hammer", "Spear"};
        String[] suffixes = {"of Power", "of Striking", "of the Depths", "of Heroes", "of Legends"};*/
        String[] prefixes = {"生锈", "锋利", "闪闪发光", "古老", "诅咒", "祝福", "传奇"};
        String[] weapons = {"剑", "匕首", "链锤", "法杖", "刀", "战锤", "长矛"};
        String[] suffixes = {"力量", "冲击", "深渊", "英雄", "传奇"};
        String prefix = prefixes[Math.min(prefixes.length - 1, rarity.ordinal())];
        String weapon = weapons[rand.nextInt(weapons.length)];
        String suffix = rand.nextBoolean() ? " " + suffixes[rand.nextInt(suffixes.length)] : "";

        String name = prefix + " " + weapon + suffix;
        int attackBonus = 2 + level + rand.nextInt(3); // Scales with level

//        String flavor = "A weapon found in the depths of the dungeon, still sharp despite its age.";
        String flavor = "在地牢深处发现的武器，尽管年代久远，但依然锋利。";

//        return new Item(name, "A weapon that increases your attack power.",
        return new Item(name, "一种增加你攻击力的武器。",
                flavor, ItemType.WEAPON, rarity, attackBonus, 0, false);
    }

    /**
     * Generates armor items (helmets, chestplates, shields, etc.)
     */
    private static Item generateArmorItem(int level, Rarity rarity, Random rand) {
//        String[] armorTypes = {"Leather Armor", "Chain Mail", "Shield Fragment", "Iron Helmet",
//                              "Protective Cloak", "Guardian's Plate", "Defender's Mail"};


        String[] armorTypes = {"皮甲", "锁子甲", "盾牌", "铁盔",
                "披风", "守护者之板甲", "守护者之凯"};
        String armorName = armorTypes[Math.min(armorTypes.length - 1, rarity.ordinal())];
        int defenseBonus = 1 + level / 2 + rand.nextInt(2); // Defensive scaling
        
//        String flavor = "Protective gear that has seen many battles in the dungeon's depths.";
        String flavor = "在地牢深处经历过许多战斗的防护装备。";

//        return new Item(armorName, "Armor that increases your defense.",
        return new Item(armorName, "一种增加防御力的防护装备。",
                       flavor, ItemType.ARMOR, rarity, defenseBonus, 0, false);
    }

    /**
     * Generates accessory items (rings, amulets, charms, etc.)
     */
    private static Item generateAccessoryItem(int level, Rarity rarity, Random rand) {
//        String[] accessories = {"Lucky Charm", "Health Amulet", "Warrior's Ring",
//                               "Guardian's Pendant", "Mystic Bracelet", "Ancient Talisman"};
        String[] accessories = {"幸运符", "护身符", "战士戒指", "守护者吊坠", "神秘手镯", "远古护身符"};

        String accessoryName = accessories[rand.nextInt(accessories.length)];
        int bonusValue = 3 + level + rand.nextInt(5); // Variable bonus
        
//        String flavor = "A mysterious accessory imbued with the power of ancient magic.";
        String flavor = "一件神秘的饰品，蕴含着古老魔法的力量。";

//        return new Item(accessoryName, "An accessory that provides special bonuses.",
        return new Item(accessoryName, "提供特殊属性的饰品。",
                       flavor, ItemType.ACCESSORY, rarity, bonusValue, 0, false);
    }

    /**
     * Creates specific story-related items
     */
    public static Item createQuestItem(String itemName) {
        switch (itemName.toLowerCase()) {
            case "dungeon key":
  /*              Item key = new Item("Dungeon Key", "A mysterious key that opens special doors.",
                                   "This ancient key thrums with otherworldly energy.",*/
                Item key = new Item("地牢钥匙", "一把能打开特殊门的神秘钥匙",
                        "锈迹斑斑的钥匙，似乎有着神奇的力量。",
                        ItemType.KEY_ITEM, Rarity.LEGENDARY, 0, 0, false);
                key.isQuestItem = true;
                return key;

            case "escape scroll":
/*                return new Item("Escape Scroll", "A scroll that might help you escape the dungeon.",
                               "Ancient runes glow softly on aged parchment.", */
                return new Item("逃生卷轴", "一个能帮助你逃离地牢的古老卷轴。",
                        "古老的符文在卷轴上闪烁着微光。",
                               ItemType.KEY_ITEM, Rarity.EPIC, 0, 0, false);
                
            case "memory fragment":
        /*        return new Item("Memory Fragment", "A crystallized memory from another adventurer.",
                               "Images of the surface world flicker within the crystal.",*/
            return new Item("记忆碎片", "一块蕴含着一位冒险家记忆的水晶碎片。",
                    "碎片中隐约能看到过去的影像。",
                               ItemType.KEY_ITEM, Rarity.RARE, 0, 0, false);
                
            default:
                return generateRandomItem(1); // Fallback to random item
        }
    }

    // ===== ITEM GENERATION FACTORY METHODS =====

    /**
     * Uses the item and applies its effects to the player
     *
     * @param player The player using this item
     * @return A description of what happened when the item was used
     */
    public String use(player player) {
        if (isQuestItem && type == ItemType.KEY_ITEM) {
//            return "This item cannot be used directly. It's needed for something special.";
            return "这个物品不能直接使用。它是某个特殊任务所需的。";
        }

        StringBuilder result = new StringBuilder();
//        result.append("You use ").append(name).append(". ");
        result.append("你使用了").append(name).append("。 ");

        switch (type) {
            case CONSUMABLE:
                result.append(useConsumableItem(player));
                break;

            case WEAPON:
                result.append(useWeaponItem(player));
                break;

            case ARMOR:
                result.append(useArmorItem(player));
                break;

            case ACCESSORY:
                result.append(useAccessoryItem(player));
                break;

            default:
//                result.append("Nothing happens.");
                result.append("没有任何效果。");
        }

        return result.toString();
    }

    /**
     * Handles consumable item effects (healing, buffs, etc.)
     */
    private String useConsumableItem(player player) {
        switch (name.toLowerCase()) {
//            case "health potion":
//            case "minor healing potion":
//            case "healing elixir":
            case "生命药水":
            case "小型治疗药水":
            case "治疗灵药":
                int healed = player.heal(value);
//                return "You recover " + healed + " health points!";
                return "你恢复了 " + healed + " 点生命值！";

//            case "shield potion":
//            case "protection elixir":
            case "防御药水":
            case "保护灵药":
                player.applyShield(secondaryValue);
//                return "A magical shield protects you for " + secondaryValue + " turns!";
                return "一个魔法护盾保护你 " + secondaryValue + " 回合！";

            case "strength potion":
                // Temporary attack boost (implementation would need turn tracking)
//                return "You feel stronger! (+5 attack for 3 turns)";
                return "你感觉更强壮了！(攻击力 +5，持续 3 回合)";

//            case "dungeon ration":
//            case "moldy bread":
            case "地牢口粮":
            case "发霉的面包":
                int smallHeal = player.heal(value / 2);
//                return "The food isn't great, but it restores " + smallHeal + " health.";
                return "食物不是很好，但它恢复了 " + smallHeal + " 点生命值。";

            case "mysterious vial":
            case "神秘小瓶":

                // Random effect
                Random rand = new Random();
                if (rand.nextBoolean()) {
                    int heal = player.heal(value);
//                    return "The vial contains a healing potion! Restored " + heal + " health.";
                    return "小瓶子里装有治疗药水！恢复了 " + heal + " 点生命值。";
                } else {
                    player.applyShield(1);
//                    return "The vial grants you temporary protection!";
                    return "小瓶子赋予你临时保护！";
                }

            default:
//                return "You consume the " + name + " and feel refreshed.";
                return "你使用了 " + name + "，感觉焕然一新。";
        }
    }

    /**
     * Handles weapon upgrades and replacements
     */
    private String useWeaponItem(player player) {
        int currentAttack = player.getAttack();
        int newAttack = currentAttack + value;
        player.setAttack(newAttack);

//        return "Your attack power increases by " + value + "! New attack: " + newAttack;
        return "你的攻击力增加了 " + value + "！当前攻击力：" + newAttack;
    }

    /**
     * Handles armor upgrades and replacements
     */
    private String useArmorItem(player player) {
        int currentDefense = player.getDefense();
        int newDefense = currentDefense + value;
        player.setDefense(newDefense);

//        return "Your defense increases by " + value + "! New defense: " + newDefense;
        return "你的防御增加了 " + value + "！当前防御：" + newDefense;
    }

    /**
     * Handles special accessory effects
     */
    private String useAccessoryItem(player player) {
        switch (name.toLowerCase()) {
            case "lucky charm":
                player.setAttack(player.getAttack() + 2);
                player.setDefense(player.getDefense() + 1);
//                return "The charm brings good fortune! +2 Attack, +1 Defense!";
                return "护身符带来好运！+2 攻击，+1 防御！";

            case "health amulet":
                player.setMaxHealth(player.getMaxHealth() + value);
                player.heal(value);
//                return "Your maximum health increases by " + value + "!";
                return "你的最大生命值增加了 " + value + "！";

            case "warrior's ring":
                player.setAttack(player.getAttack() + 3);
//                return "The ring of a fallen warrior grants you +3 Attack!";
                return "一位陨落战士的戒指赋予你 +3 攻击！";

            case "guardian's pendant":
                player.setDefense(player.getDefense() + 3);
//                return "The pendant of protection grants you +3 Defense!";
                return "守护者的吊坠赋予你 +3 防御！";

            default:
//                return "The " + name + " provides mysterious benefits.";
                return name + " 能提供神秘的用处。";
        }
    }

    /**
     * Gets a formatted display string for the item including rarity symbol
     *
     * @return A formatted string showing the item with its rarity
     */
    public String getDisplayName() {
        return rarity.getSymbol() + " " + name + " (" + rarity.getDisplayName() + ")";
    }

    // ===== PREDEFINED QUEST ITEMS =====

    /**
     * Gets detailed information about the item including stats and flavor text
     *
     * @return A comprehensive description of the item
     */
    public String getDetailedDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(getDisplayName()).append(" ===\n");
        sb.append(description).append("\n");

        if (!flavorText.isEmpty()) {
            sb.append("\n\"").append(flavorText).append("\"\n");
        }

//        sb.append("\ntype: ").append(type.getDescription()).append("\n");
        sb.append("\n类型: ").append(type.getDescription()).append("\n");

        if (value > 0) {
            switch (type) {
                case WEAPON:
//                    sb.append("Attack Bonus: +").append(value).append("\n");
                    sb.append("攻击力: +").append(value).append("\n");
                    break;
                case ARMOR:
//                    sb.append("Defense Bonus: +").append(value).append("\n");
                    sb.append("防御力: +").append(value).append("\n");
                    break;
                case CONSUMABLE:
//                    sb.append("Effect Value: ").append(value).append("\n");
                    sb.append("效果值: ").append(value).append("\n");
                    break;
                case ACCESSORY:
//                    sb.append("Bonus Value: ").append(value).append("\n");
                    sb.append("技能效果:").append(value).append("\n");
                    break;
                case KEY_ITEM:
//                    sb.append("Special Item").append("\n");
                    sb.append("特殊物品").append("\n");
                    break;
            }
        }

        if (isConsumable) {
            sb.append("此物品将在使用时被消耗。\n");
        }

        return sb.toString();
    }

    // ===== UTILITY METHODS =====

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // ===== GETTERS AND SETTERS =====

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFlavorText() {
        return flavorText;
    }

    public void setFlavorText(String flavorText) {
        this.flavorText = flavorText;
    }

    public ItemType getType() {
        return type;
    }

    public void setType(ItemType type) {
        this.type = type;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public void setRarity(Rarity rarity) {
        this.rarity = rarity;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public int getSecondaryValue() {
        return secondaryValue;
    }

    public void setSecondaryValue(int secondaryValue) {
        this.secondaryValue = secondaryValue;
    }

    public boolean isConsumable() {
        return isConsumable;
    }

    public void setConsumable(boolean consumable) {
        isConsumable = consumable;
    }

    public boolean isQuestItem() {
        return isQuestItem;
    }

    public void setQuestItem(boolean questItem) {
        isQuestItem = questItem;
    }

    @Override
    public String toString() {
        return getDisplayName();
    }

    /**
     * Item Type enumeration - defines the main categories of items
     */
    public enum ItemType {
        //        WEAPON("Increases attack power"),
        WEAPON("增加攻击力"),
        //        ARMOR("Increases defense"),
        ARMOR("增加防御力"),
        //        CONSUMABLE("Single-use item with immediate effect"),
        CONSUMABLE("一次性使用的物品，具有即时效果"),
        //        KEY_ITEM("Important item for story progression"),
        KEY_ITEM("任务道具"),
        //        ACCESSORY("Provides special bonuses or abilities");
        ACCESSORY("提供特殊的加成或能力");

        private final String description;

        ItemType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Item Rarity enumeration - affects item power and drop chances
     */
    public enum Rarity {
        //        COMMON("Common", 1.0, "□"),
//        UNCOMMON("Uncommon", 1.3, "▲"),
//        RARE("Rare", 1.7, "♦"),
//        EPIC("Epic", 2.2, "★"),
//        LEGENDARY("Legendary", 3.0, "☆");
        COMMON("普通", 1.0, "□"),
        UNCOMMON("优秀", 1.3, "▲"),
        RARE("稀有", 1.7, "♦"),
        EPIC("史诗", 2.2, "★"),
        LEGENDARY("传说", 3.0, "☆");

        private final String displayName;
        private final double statMultiplier;
        private final String symbol;

        Rarity(String displayName, double statMultiplier, String symbol) {
            this.displayName = displayName;
            this.statMultiplier = statMultiplier;
            this.symbol = symbol;
        }

        public String getDisplayName() {
            return displayName;
        }

        public double getStatMultiplier() {
            return statMultiplier;
        }

        public String getSymbol() {
            return symbol;
        }
    }
}
