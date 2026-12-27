package com.drakescraft.rankup.manager;

import com.drakescraft.rankup.DrakesRankupPlugin;
import com.drakescraft.rankup.model.Rank;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.*;

public class KitManager {

    private final DrakesRankupPlugin plugin;
    private final File kitsFile;
    private FileConfiguration kitsConfig;

    public static final int DIVISIONS = 3;

    // Concurrency lock for kit claims to prevent dupes
    private final Set<UUID> activeKitClaims = Collections.synchronizedSet(new HashSet<>());

    public KitManager(DrakesRankupPlugin plugin) {
        this.plugin = plugin;
        this.kitsFile = new File(plugin.getDataFolder(), "kits.yml");
        loadKitsData();
    }

    public void loadKitsData() {
        if (!kitsFile.exists()) {
            try {
                kitsFile.getParentFile().mkdirs();
                kitsFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("No se pudo crear kits.yml: " + e.getMessage());
            }
        }
        kitsConfig = YamlConfiguration.loadConfiguration(kitsFile);
    }

    public synchronized void saveKitsData() {
        if (kitsConfig == null || kitsFile == null) return;
        try {
            kitsConfig.save(kitsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Error guardando kits.yml: " + e.getMessage());
        }
    }

    public long getLastClaim(UUID uuid, int division) {
        return kitsConfig.getLong(uuid.toString() + ".div_" + division, 0L);
    }

    public void setLastClaim(UUID uuid, int division, long timestamp) {
        kitsConfig.set(uuid.toString() + ".div_" + division, timestamp);
        saveKitsData();
    }

    /** Each division kit is a one-time reward. */
    public boolean canClaim(UUID uuid, int division) {
        return getLastClaim(uuid, division) == 0L;
    }

    public static int divisionOf(int tier) {
        return tier < 1 ? 0 : Math.min(DIVISIONS, (tier - 1) / 10 + 1);
    }

    /** Lowest division already reached whose kit is still unclaimed, or 0. */
    public int nextClaimable(UUID uuid, int tier) {
        for (int d = 1; d <= divisionOf(tier); d++) {
            if (canClaim(uuid, d)) return d;
        }
        return 0;
    }

    public boolean claimKit(Player player) {
        if (player == null || !player.isOnline()) return false;
        UUID uuid = player.getUniqueId();

        if (!activeKitClaims.add(uuid)) {
            return false; // Already processing kit transaction
        }

        try {
            Rank rank = plugin.getRankManager().getPlayerRank(uuid);
            int tier = (rank != null) ? rank.getTier() : 0;

            if (tier < 1) {
                player.sendMessage("§c[Rankup Kit] You need at least Tier 1 (Senku) to claim a kit.");
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                return false;
            }

            int division = nextClaimable(uuid, tier);
            if (division == 0) {
                player.sendMessage("§c[Rankup Kit] You already claimed every kit you have unlocked. The next one comes with your next division.");
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                return false;
            }

            // Mark claimed atomically
            setLastClaim(uuid, division, System.currentTimeMillis());

            // Build items
            List<ItemStack> items = buildKitItems(division);

            // Give items safely (drop excess at feet)
            Location loc = player.getLocation();
            for (ItemStack it : items) {
                HashMap<Integer, ItemStack> excess = player.getInventory().addItem(it);
                for (ItemStack drop : excess.values()) {
                    player.getWorld().dropItemNaturally(loc, drop);
                }
            }

            player.playSound(loc, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.2f);
            player.sendTitle("§6§lRANKUP KIT CLAIMED!", "§eDivision " + division, 10, 50, 10);
            player.sendMessage("§a[Rankup Kit] §fYou received the §6Division " + division + "§f kit.");
            return true;
        } finally {
            activeKitClaims.remove(uuid);
        }
    }

    /** Starter gear in vanilla enchantment range: every piece stays below the first VIP kit. */
    public List<ItemStack> buildKitItems(int division) {
        return switch (division) {
            case 1 -> List.of(
                    gear(Material.IRON_PICKAXE, "&e&lSenku's Pickaxe", Map.of(Enchantment.EFFICIENCY, 3, Enchantment.UNBREAKING, 2)),
                    gear(Material.IRON_SWORD, "&b&lChrome Scalpel", Map.of(Enchantment.SHARPNESS, 2, Enchantment.UNBREAKING, 2)),
                    new ItemStack(Material.GOLDEN_APPLE, 2),
                    new ItemStack(Material.COOKED_BEEF, 32));
            case 2 -> List.of(
                    gear(Material.BOW, "&6&lShinobi Bow", Map.of(Enchantment.POWER, 3, Enchantment.UNBREAKING, 2)),
                    gear(Material.IRON_CHESTPLATE, "&2&lANBU Vest", Map.of(Enchantment.PROTECTION, 3, Enchantment.UNBREAKING, 3)),
                    new ItemStack(Material.ARROW, 64),
                    new ItemStack(Material.ENDER_PEARL, 8),
                    new ItemStack(Material.COOKED_BEEF, 32));
            case 3 -> List.of(
                    gear(Material.DIAMOND_SWORD, "&c&lCaptain's Zanpakuto", Map.of(Enchantment.SHARPNESS, 4, Enchantment.UNBREAKING, 3)),
                    gear(Material.SHIELD, "&6&lConqueror's Shield", Map.of(Enchantment.UNBREAKING, 3)),
                    new ItemStack(Material.GOLDEN_APPLE, 4),
                    new ItemStack(Material.GOLDEN_CARROT, 32));
            default -> List.of();
        };
    }

    private ItemStack gear(Material material, String name, Map<Enchantment, Integer> enchants) {
        ItemStack item = createCustomItem(material, name, List.of("&8DrakesRankup"));
        item.addUnsafeEnchantments(enchants);
        return item;
    }

    private ItemStack createCustomItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
            List<String> coloredLore = new ArrayList<>();
            for (String l : lore) {
                coloredLore.add(ChatColor.translateAlternateColorCodes('&', l));
            }
            meta.setLore(coloredLore);
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            item.setItemMeta(meta);
        }
        return item;
    }
}
