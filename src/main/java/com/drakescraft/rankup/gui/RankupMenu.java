package com.drakescraft.rankup.gui;

import com.drakescraft.rankup.DrakesRankupPlugin;
import com.drakescraft.rankup.model.PlayerSettings;
import com.drakescraft.rankup.model.Rank;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.text.DecimalFormat;
import java.util.*;

public class RankupMenu implements InventoryHolder {

    private final DrakesRankupPlugin plugin;
    @Getter
    private final Player player;
    @Getter
    private final int page; // 0-based division
    public static final DecimalFormat MONEY_FORMAT = new DecimalFormat("#,###,###,###.##");

    private static final String[] DIVISION_NAMES = {
            "Division I: Science & Nen",
            "Division II: Shinobi & Sorcery",
            "Division III: Pirates & Reapers"
    };
    private static final int[] TAB_SLOTS = {1, 2, 3};
    /** Two centred rows of five, one per rank of the division. */
    private static final int[] RANK_SLOTS = {20, 21, 22, 23, 24, 29, 30, 31, 32, 33};

    public RankupMenu(DrakesRankupPlugin plugin, Player player, int page) {
        this.plugin = plugin;
        this.player = player;
        this.page = Math.max(0, Math.min(DIVISION_NAMES.length - 1, page));
    }

    @Override
    public Inventory getInventory() {
        return null;
    }

    public void open() {
        Inventory inv = Bukkit.createInventory(this, 54, "§8§lDRAKES RANKUP §8- " + DIVISION_NAMES[page]);

        // Background fillers
        ItemStack glass = createItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, glass);
        }

        for (int d = 0; d < DIVISION_NAMES.length; d++) {
            boolean current = d == page;
            inv.setItem(TAB_SLOTS[d], createItem(current ? Material.GOLD_BLOCK : Material.IRON_BARS,
                    (current ? "&6&l▶ " : "&7") + DIVISION_NAMES[d],
                    "&7Tiers &f" + (d * 10 + 1) + " &7to &f" + (d * 10 + 10),
                    current ? "&aYou are here" : "&eClick to view this division"));
        }

        // Player Info (Slot 4)
        Rank currentRank = plugin.getRankManager().getPlayerRank(player.getUniqueId());
        int currentTier = currentRank != null ? currentRank.getTier() : 0;
        double monedero = plugin.getEconomy() != null ? plugin.getEconomy().getBalance(player) : 0.0;
        double bolsa = plugin.getRankManager().getBolsa(player.getUniqueId());
        double balance = monedero + bolsa; // fondos de ascenso: bolsa + monedero
        PlayerSettings settings = plugin.getRankManager().getPlayerSettings(player.getUniqueId());

        int maxTier = plugin.getRankManager().getMaxTier();
        inv.setItem(4, createItem(Material.PLAYER_HEAD, "&e&l" + player.getName(),
                "&7Rank: " + (currentRank != null ? currentRank.getDisplayName() : "&7None"),
                "&7Tier: &6" + currentTier + "/" + maxTier,
                "&7Wallet: &a$" + MONEY_FORMAT.format(monedero),
                "&7Rank savings: &6$" + MONEY_FORMAT.format(bolsa) + " &8(/rankup bolsa)"));

        inv.setItem(8, createItem(Material.REPEATER, "&b&lKinetic Push",
                "&7Double-jump dash: " + (settings.isKineticPushEnabled() ? "&aON" : "&cOFF"),
                "&8Unlocks at Tier 11",
                "",
                "&eClick to toggle"));

        // Center 10 Ranks for Current Division
        int startTier = (page * 10) + 1;
        int endTier = Math.min(startTier + 9, maxTier);

        int slotIdx = 0;
        int periodDays = plugin.getConfig().getInt("settings.maintenance.period-days", 30);
        for (int t = startTier; t <= endTier; t++) {
            Rank r = plugin.getRankManager().getRankByTier(t);
            if (r == null) continue;
            int targetSlot = RANK_SLOTS[slotIdx++];

            String statusTitle;
            List<String> lore = new ArrayList<>();
            lore.add("&8" + r.getDivision());
            lore.add("&7Cost: &6$" + MONEY_FORMAT.format(r.getCost()));
            if (r.getPlaytimeHours() > 0) lore.add("&7Playtime: &f" + r.getPlaytimeHours() + " h");
            if (r.getMobKills() > 0) lore.add("&7Mob kills: &f" + r.getMobKills());
            lore.add("&7Type: " + (r.isPermanent() ? "&aPermanent" : "&eRenewed every " + periodDays + " days"));
            lore.add("");
            lore.add("&e&nPerks:&r");
            for (String perk : r.getPerks()) {
                lore.add(" &8▪ &f" + ChatColor.translateAlternateColorCodes('&', perk));
            }
            lore.add("");

            if (currentTier >= t) {
                statusTitle = "&a✔ " + r.getDisplayName() + " &8(&aUnlocked&8)";
                    inv.setItem(targetSlot, createItem(Material.LIME_DYE, statusTitle, lore));
            } else if (t == currentTier + 1) {
                statusTitle = "&e⚡ " + r.getDisplayName() + " &8(&eNext&8)";
                lore.add(nextStatus(r, balance));
                inv.setItem(targetSlot, createItem(r.getIcon(), statusTitle, lore));
            } else {
                statusTitle = "&c🔒 " + r.getDisplayName() + " &8(&cLocked&8)";
                lore.add("&cUnlock the previous ranks first.");
                inv.setItem(targetSlot, createItem(Material.RED_STAINED_GLASS_PANE, statusTitle, lore));
            }
        }

        // Bottom Controls
        // Slot 45: rank maintenance
        if (currentRank == null) {
            inv.setItem(45, createItem(Material.RESPAWN_ANCHOR, "&8Rank Stability", "&7Reach Tier 1 to start."));
        } else if (currentRank.isPermanent()) {
            inv.setItem(45, createItem(Material.BEACON, "&a&lRank Stability", "&aYour rank is permanent."));
        } else {
            long remainingMs = plugin.getRankManager().getRemainingMaintenanceMs(player.getUniqueId());
            long days = remainingMs / 86400000L;
            String color = days >= 3 ? "&a" : days >= 1 ? "&e" : "&c";
            inv.setItem(45, createItem(days >= 1 ? Material.RESPAWN_ANCHOR : Material.REDSTONE_BLOCK, "&6&lRank Stability",
                    "&7Time left: " + color + days + "d " + (remainingMs % 86400000L) / 3600000L + "h",
                    "&7Renewal: &6$" + MONEY_FORMAT.format(currentRank.getMaintenanceCost()) + " &7(+" + periodDays + " days)",
                    "&7If it runs out you go back to Tier " + plugin.getRankManager().getLastCheckpointTier(currentTier) + ".",
                    "",
                    "&eClick to renew"));
        }

        // Help & Info Button (Slot 46)
        inv.setItem(46, createItem(Material.BOOK, "&e&lHow it works",
                "&7" + maxTier + " ranks in " + DIVISION_NAMES.length + " divisions, bought with Dragmas.",
                "&7Later ranks also ask for playtime and mob kills.",
                "&7Tiers 1-10, 20 and 30 are permanent.",
                "",
                "&6/rankup&f, &6/rankup max&f, &6/rankup maintain"));

        // Transformation Menu Button (Slot 47)
        inv.setItem(47, createItem(Material.DRAGON_BREATH, "&d&lTechniques",
                "&7Equip the techniques your rank unlocked.",
                "",
                "&eClick to open /transform"));

        if (page > 0) {
            inv.setItem(48, createItem(Material.ARROW, "&a◀ Previous division", "&7Go to " + DIVISION_NAMES[page - 1]));
        }

        Rank next = plugin.getRankManager().getNextRank(player.getUniqueId());
        if (next != null) {
            inv.setItem(49, createItem(Material.NETHER_STAR, "&6&lRANK UP",
                    "&7Next: " + next.getDisplayName(),
                    "&7Cost: &6$" + MONEY_FORMAT.format(next.getCost()),
                    "",
                    nextStatus(next, balance)));
        } else {
            inv.setItem(49, createItem(Material.BEACON, "&6&lMAX RANK REACHED", "&aYou completed the " + maxTier + " ranks."));
        }

        if (page < DIVISION_NAMES.length - 1) {
            inv.setItem(50, createItem(Material.ARROW, "&aNext division ▶", "&7Go to " + DIVISION_NAMES[page + 1]));
        }

        // Rankup Kit Button (Slot 51)
        int kit = plugin.getKitManager() != null ? plugin.getKitManager().nextClaimable(player.getUniqueId(), currentTier) : 0;
        inv.setItem(51, createItem(Material.CHEST_MINECART, "&6&lDivision Kit",
                "&7One starter kit per division, once.",
                "",
                kit > 0 ? "&a✔ Division " + kit + " kit ready. Click to claim" : "&c✖ Nothing to claim right now"));

        // Max Rankup Button (Slot 52)
        inv.setItem(52, createItem(Material.EMERALD, "&a&lRANK UP TO THE MAX",
                "&7Buys every rank you can afford",
                "&7and qualify for.",
                "",
                "&eClick to run /rankup max"));

        player.openInventory(inv);
    }

    public void handleClick(InventoryClickEvent e, Player p) {
        int slot = e.getRawSlot();

        for (int d = 0; d < TAB_SLOTS.length; d++) {
            if (slot == TAB_SLOTS[d]) {
                new RankupMenu(plugin, p, d).open();
                return;
            }
        }

        // Settings Toggle (Slot 8)
        if (slot == 8) {
            PlayerSettings s = plugin.getRankManager().getPlayerSettings(p.getUniqueId());
            s.setKineticPushEnabled(!s.isKineticPushEnabled());
            plugin.getRankManager().savePlayerData();
            p.sendMessage("§b[Rankup] §7Kinetic Push: " + (s.isKineticPushEnabled() ? "§aON" : "§cOFF"));
            new RankupMenu(plugin, p, page).open();
            return;
        }

        // Maintenance Núcleo Button (Slot 45)
        if (slot == 45) {
            Rank rank = plugin.getRankManager().getPlayerRank(p.getUniqueId());
            if (rank == null || rank.getTier() == 0) {
                p.sendMessage("§cYou have no rank to renew.");
                return;
            }
            if (rank.isPermanent()) {
                p.sendMessage("§aYour rank is permanent.");
                return;
            }
            boolean ok = plugin.getRankManager().processMaintenance(p);
            if (ok) {
                new RankupMenu(plugin, p, page).open();
            }
            return;
        }

        // Transformation Menu Button (Slot 47)
        if (slot == 47) {
            new TransformationMenu(plugin, p).open();
            return;
        }

        // Previous Page
        if (slot == 48 && page > 0) {
            new RankupMenu(plugin, p, page - 1).open();
            return;
        }

        // Next Page
        if (slot == 50 && page < DIVISION_NAMES.length - 1) {
            new RankupMenu(plugin, p, page + 1).open();
            return;
        }

        // Claim Kit Button (Slot 51)
        if (slot == 51) {
            if (plugin.getKitManager() != null) {
                plugin.getKitManager().claimKit(p);
                new RankupMenu(plugin, p, page).open();
            }
            return;
        }

        // Max Rankup Button (Slot 52)
        if (slot == 52) {
            p.closeInventory();
            p.performCommand("rankup max");
            return;
        }

        // Rankup Next Button (Slot 49)
        if (slot == 49) {
            p.closeInventory();
            p.performCommand("rankup");
            return;
        }

        // Click on current available rank to buy directly
        int startTier = (page * 10) + 1;
        int currentTier = plugin.getRankManager().getPlayerTier(p.getUniqueId());

        for (int i = 0; i < RANK_SLOTS.length; i++) {
            if (slot == RANK_SLOTS[i]) {
                int clickedTier = startTier + i;
                if (clickedTier == currentTier + 1) {
                    p.closeInventory();
                    p.performCommand("rankup");
                }
                return;
            }
        }
    }

    private String nextStatus(Rank next, double balance) {
        String missing = plugin.getRankManager().missingRequirement(player, next);
        if (missing != null) return "&c✖ " + missing;
        if (balance < next.getCost()) return "&c✖ You need &e$" + MONEY_FORMAT.format(next.getCost() - balance) + " &cmore";
        return "&a✔ Click to rank up";
    }

    private ItemStack createItem(Material mat, String name, String... lore) {
        return createItem(mat, name, Arrays.asList(lore));
    }

    private ItemStack createItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
            List<String> coloredLore = new ArrayList<>();
            for (String line : lore) {
                coloredLore.add(ChatColor.translateAlternateColorCodes('&', line));
            }
            meta.setLore(coloredLore);
            item.setItemMeta(meta);
        }
        return item;
    }
}
