package com.drakescraft.rankup.gui;

import com.drakescraft.rankup.DrakesRankupPlugin;
import com.drakescraft.rankup.ability.TransformationCatalog;
import com.drakescraft.rankup.model.PlayerSettings;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TransformationMenu implements InventoryHolder {

    private static final int FIRST_SLOT = 10;

    private final DrakesRankupPlugin plugin;
    private final Player player;
    private Inventory inv;

    public TransformationMenu(DrakesRankupPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    @Override
    public Inventory getInventory() {
        return this.inv;
    }

    private record Technique(String key, Material icon, String name, List<String> details) {}

    /** Techniques inside the 30-rank ladder, plus MUI for staff that already may use it. */
    private List<Technique> techniques() {
        List<Technique> list = new ArrayList<>(List.of(
                new Technique("SANTORYU", Material.IRON_SWORD, "&2&lSantoryu (Zoro)", List.of(
                        "&8▪ &fRanged slash for light damage (30s cooldown).",
                        "&8▪ &bUse: &fright click holding a sword.")),
                new Technique("GOMU_GOMU", Material.SLIME_BALL, "&c&lGomu Gomu (Luffy)", List.of(
                        "&8▪ &fGear 4: Speed II and bounces for 20s (2 min cooldown).",
                        "&8▪ &cWater slows and weakens you while it is equipped.",
                        "&8▪ &bUse: &fsneak + left click.")),
                new Technique("HAKI_CONQUEROR", Material.GOLDEN_HELMET, "&6&lConqueror's Haki", List.of(
                        "&8▪ &fSlows and weakens monsters within 8 blocks (1 min cooldown).",
                        "&8▪ &bUse: &fsneak + right click with an empty hand."))));
        if (com.drakescraft.rankup.ability.DragonBallListener.isStaffUI(player)) {
            list.add(new Technique("MUI", Material.NETHER_STAR, "&f&lUltra Instinct &8(staff)", List.of(
                    "&8▪ &bUse: &fhold sneak.")));
        }
        return list;
    }

    private boolean unlocked(Technique technique) {
        return "MUI".equals(technique.key())
                || plugin.getRankManager().getPlayerTier(player.getUniqueId()) >= TransformationCatalog.requiredTier(technique.key());
    }

    public void open() {
        this.inv = Bukkit.createInventory(this, 27, ChatColor.translateAlternateColorCodes('&', "&8&lTECHNIQUES"));
        ItemStack bg = createItem(Material.BLACK_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, bg);
        }
        String active = plugin.getRankManager().getPlayerSettings(player.getUniqueId()).getActiveTransformation();
        List<Technique> techniques = techniques();
        for (int i = 0; i < techniques.size(); i++) {
            Technique technique = techniques.get(i);
            List<String> lore = new ArrayList<>(technique.details());
            lore.add("");
            Material icon = technique.icon();
            if (technique.key().equalsIgnoreCase(active)) {
                lore.add("&a✔ Equipped");
                icon = Material.ENCHANTED_BOOK;
            } else if (unlocked(technique)) {
                lore.add("&eClick to equip");
            } else {
                lore.add("&cUnlocks at Tier " + TransformationCatalog.requiredTier(technique.key()));
                icon = Material.RED_STAINED_GLASS_PANE;
            }
            inv.setItem(FIRST_SLOT + i * 2, createItem(icon, technique.name(), lore));
        }
        inv.setItem(18, createItem(Material.ARROW, "&a◀ Back to ranks"));
        inv.setItem(22, createItem(Material.BARRIER, "&c&lUnequip", "&7Removes the active technique."));
        player.openInventory(inv);
    }

    public void handleClick(InventoryClickEvent e, Player p) {
        int slot = e.getRawSlot();
        PlayerSettings settings = plugin.getRankManager().getPlayerSettings(p.getUniqueId());
        if (slot == 18) {
            new RankupMenu(plugin, p, 0).open();
            return;
        }
        if (slot == 22) {
            settings.setActiveTransformation(null);
            plugin.getRankManager().savePlayerData();
            plugin.getDragonBallListener().revertTransformations(p);
            plugin.getOnePieceListener().revertTransformations(p);
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 0.8f);
            open();
            return;
        }
        int index = slot - FIRST_SLOT;
        List<Technique> techniques = techniques();
        if (index < 0 || index % 2 != 0 || index / 2 >= techniques.size()) return;
        Technique technique = techniques.get(index / 2);
        if (!unlocked(technique)) {
            p.sendMessage("§cThat technique unlocks at Tier " + TransformationCatalog.requiredTier(technique.key()) + ".");
            p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }
        settings.setActiveTransformation(technique.key());
        plugin.getRankManager().savePlayerData();
        p.playSound(p.getLocation(), Sound.ITEM_ARMOR_EQUIP_NETHERITE, 1.0f, 1.2f);
        open();
    }

    private ItemStack createItem(Material mat, String name, String... lore) {
        return createItem(mat, name, Arrays.asList(lore));
    }

    private ItemStack createItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat != null ? mat : Material.STONE);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
            List<String> coloredLore = new ArrayList<>();
            for (String l : lore) {
                coloredLore.add(ChatColor.translateAlternateColorCodes('&', l));
            }
            meta.setLore(coloredLore);
            item.setItemMeta(meta);
        }
        return item;
    }
}
