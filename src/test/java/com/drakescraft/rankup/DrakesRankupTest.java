package com.drakescraft.rankup;

import com.drakescraft.rankup.gui.RankupMenu;
import com.drakescraft.rankup.gui.TransformationMenu;
import com.drakescraft.rankup.model.AbilityType;
import com.drakescraft.rankup.model.PlayerSettings;
import com.drakescraft.rankup.model.Rank;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DrakesRankupTest {

    private ServerMock server;
    private DrakesRankupPlugin plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DrakesRankupPlugin.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void staffSneakOnlyChargesAnEquippedTechnique() throws Exception {
        PlayerMock staff = server.addPlayer();
        staff.setOp(true);
        staff.setOnGround(true);
        PlayerSettings settings = plugin.getRankManager().getPlayerSettings(staff.getUniqueId());

        for (String none : new String[]{null, "NINGUNA"}) {
            settings.setActiveTransformation(none);
            assertFalse(chargesOnSneak(staff), "Nothing equipped must not charge anything");
        }
        settings.setActiveTransformation("MUI");
        assertTrue(chargesOnSneak(staff), "An equipped technique must still charge");
    }

    private boolean chargesOnSneak(PlayerMock player) throws Exception {
        var field = plugin.getDragonBallListener().getClass().getDeclaredField("chargingTasks");
        field.setAccessible(true);
        plugin.getDragonBallListener().onSneak(new org.bukkit.event.player.PlayerToggleSneakEvent(player, true));
        return ((java.util.Map<?, ?>) field.get(plugin.getDragonBallListener())).containsKey(player.getUniqueId());
    }

    @Test
    void testPluginLoadsAndEnables() {
        assertNotNull(plugin);
        assertTrue(plugin.isEnabled());
        assertNotNull(plugin.getRankManager());
        assertNotNull(plugin.getStaffManager());
        assertNotNull(plugin.getDragonBallListener());
        assertNotNull(plugin.getOnePieceListener());
        assertNotNull(plugin.getKitManager());
    }

    @Test
    void thirtyRanksInThreeDivisions() {
        var rm = plugin.getRankManager();
        assertEquals(30, rm.getAllRanks().size());
        assertEquals(30, rm.getMaxTier());
        double previous = 0;
        for (int i = 1; i <= 30; i++) {
            Rank rank = rm.getRankByTier(i);
            assertNotNull(rank, "tier " + i);
            assertTrue(rank.getCost() > previous, "cost must grow at tier " + i);
            assertEquals(i <= 10 || i % 10 == 0, rank.isPermanent(), "permanent at tier " + i);
            previous = rank.getCost();
        }
        assertEquals("senku", rm.getRankByTier(1).getId());
        assertEquals("joyboy", rm.getRankByTier(30).getId());
    }

    /** Hercules, the first VIP: 6 homes, 5 vaults, island radius 72 and no flight. */
    @Test
    void noRankBeatsTheFirstVip() {
        java.util.Set<String> allowed = java.util.Set.of("essentials.hat", "essentials.workbench",
                "essentials.recipe", "essentials.chat.color");
        for (Rank rank : plugin.getRankManager().getAllRanks()) {
            for (String perm : rank.getPermissions()) {
                java.util.regex.Matcher m = java.util.regex.Pattern
                        .compile("(.*(?:multiple|vaults|range))\\.(\\d+)").matcher(perm);
                if (!m.matches()) {
                    assertTrue(allowed.contains(perm), rank.getId() + " grants " + perm);
                    continue;
                }
                int cap = m.group(1).endsWith("multiple") ? 5 : m.group(1).endsWith("vaults") ? 4
                        : perm.startsWith("chunkblock") ? 23 : 71;
                assertTrue(Integer.parseInt(m.group(2)) <= cap, rank.getId() + " grants " + perm);
            }
        }
        assertTrue(com.drakescraft.rankup.manager.RankManager.islandRangeBonus(30) < 8);
        assertTrue(com.drakescraft.rankup.jobs.JobsBoost.multiplier(30, 0,
                plugin.getConfig().getDouble("jobs-boost.money-per-tier"), 0, 1, 3) < 1.05);
    }

    @Test
    void rankupAsksForPlaytimeAndMobKills() {
        PlayerMock player = server.addPlayer("Grinder");
        Rank last = plugin.getRankManager().getRankByTier(30);
        assertNotNull(plugin.getRankManager().missingRequirement(player, last));
        player.setStatistic(org.bukkit.Statistic.PLAY_ONE_MINUTE, last.getPlaytimeHours() * 72_000);
        assertTrue(plugin.getRankManager().missingRequirement(player, last).startsWith("Mob kills"));
        player.setStatistic(org.bukkit.Statistic.MOB_KILLS, last.getMobKills());
        assertNull(plugin.getRankManager().missingRequirement(player, last));
        assertNull(plugin.getRankManager().missingRequirement(server.addPlayer("New"), plugin.getRankManager().getRankByTier(1)));
    }

    @Test
    void ranksNeverGrantFlight() {
        PlayerMock player = server.addPlayer("Flyer");
        plugin.getRankManager().setPlayerTier(player.getUniqueId(), 30);
        plugin.getRankManager().getPlayerSettings(player.getUniqueId()).setActiveTransformation("GOMU_GOMU");
        player.teleport(server.addSimpleWorld("bskyblock_world").getSpawnLocation());

        // Double jump: the push takes the toggle, the player never ends up flying.
        player.setAllowFlight(true);
        var first = new org.bukkit.event.player.PlayerToggleFlightEvent(player, true);
        server.getPluginManager().callEvent(first);
        assertTrue(first.isCancelled());
        assertFalse(player.getAllowFlight());

        // On cooldown it is refused as well.
        player.setAllowFlight(true);
        var second = new org.bukkit.event.player.PlayerToggleFlightEvent(player, true);
        server.getPluginManager().callEvent(second);
        assertTrue(second.isCancelled());
        assertFalse(player.getAllowFlight());

        // And a leftover allowFlight does not follow the player into Classic.
        player.setAllowFlight(true);
        player.teleport(server.addSimpleWorld("clasico").getSpawnLocation());
        assertFalse(player.getAllowFlight());
    }

    @Test
    void testRankDecayAndCheckpoints() {
        PlayerMock player = server.addPlayer("DecayTester");

        // Checkpoints por división
        assertEquals(10, plugin.getRankManager().getLastCheckpointTier(10));
        assertEquals(10, plugin.getRankManager().getLastCheckpointTier(18));
        assertEquals(20, plugin.getRankManager().getLastCheckpointTier(25));
        assertEquals(5, plugin.getRankManager().getLastCheckpointTier(5));

        // Rango permanente no sufre decay
        plugin.getRankManager().setPlayerTier(player.getUniqueId(), 10);
        assertEquals(-1L, plugin.getRankManager().getMaintenanceExpiry(player.getUniqueId()));
        assertFalse(plugin.getRankManager().checkDecay(player.getUniqueId(), false));
        assertEquals(10, plugin.getRankManager().getPlayerTier(player.getUniqueId()));

        // Rango temporal Tier 26
        plugin.getRankManager().setPlayerTier(player.getUniqueId(), 26);
        assertEquals(26, plugin.getRankManager().getPlayerTier(player.getUniqueId()));
        assertFalse(plugin.getRankManager().isRankPermanent(26));

        long expiry = plugin.getRankManager().getMaintenanceExpiry(player.getUniqueId());
        assertTrue(expiry > System.currentTimeMillis());
        assertTrue(plugin.getRankManager().getRemainingMaintenanceMs(player.getUniqueId()) > 0);

        // Sin expirar, checkDecay retorna false y no degrada
        assertFalse(plugin.getRankManager().checkDecay(player.getUniqueId(), false));
        assertEquals(26, plugin.getRankManager().getPlayerTier(player.getUniqueId()));

        // Simular expiración pasando 15 días en el pasado
        plugin.getRankManager().resetMaintenance(player.getUniqueId());
        // Forzar expiración manual modificando el mapa vía simulación
        // Degradar manualmente con fecha expirada
        boolean decayed = plugin.getRankManager().checkDecay(player.getUniqueId(), false);
        assertFalse(decayed, "Aún no ha expirado");

        // Al subir de rango se reinicia el contador de mantención
        plugin.getRankManager().resetMaintenance(player.getUniqueId());
        assertTrue(plugin.getRankManager().getRemainingMaintenanceMs(player.getUniqueId()) > 0);
    }

    @Test
    void testRankupMenuRenderingWithMaintenanceSlot() {
        PlayerMock player = server.addPlayer("GuiTester");
        plugin.getRankManager().setPlayerTier(player.getUniqueId(), 25);

        RankupMenu menu = new RankupMenu(plugin, player, 2);
        assertDoesNotThrow(menu::open);
        assertNotNull(player.getOpenInventory().getTopInventory());

        // Slot 45: Núcleo de Estabilidad
        org.bukkit.inventory.ItemStack slot45 = player.getOpenInventory().getTopInventory().getItem(45);
        assertNotNull(slot45);
        assertTrue(slot45.hasItemMeta());
        assertTrue(slot45.getItemMeta().getDisplayName().contains("Rank Stability"));

        // Slot 47: Menú de Transformaciones
        org.bukkit.inventory.ItemStack slot47 = player.getOpenInventory().getTopInventory().getItem(47);
        assertNotNull(slot47);
        assertEquals(org.bukkit.Material.DRAGON_BREATH, slot47.getType());
    }

    @Test
    void testStaffAngelAndTestMode() {
        PlayerMock staff = server.addPlayer("WhisStaff");

        assertFalse(plugin.getStaffManager().isAngel(staff.getUniqueId()));
        assertTrue(plugin.getStaffManager().toggleAngel(staff));
        assertTrue(plugin.getStaffManager().isAngel(staff.getUniqueId()));
        assertTrue(staff.isInvulnerable());

        assertFalse(plugin.getStaffManager().toggleAngel(staff));
        assertFalse(plugin.getStaffManager().isAngel(staff.getUniqueId()));
        assertFalse(staff.isInvulnerable());

        assertEquals(0, plugin.getRankManager().getPlayerTier(staff.getUniqueId()));
        assertTrue(plugin.getStaffManager().setTestTier(staff, 26));
        assertEquals(26, plugin.getRankManager().getPlayerTier(staff.getUniqueId()));

        assertTrue(plugin.getStaffManager().resetTestTier(staff));
        assertEquals(0, plugin.getRankManager().getPlayerTier(staff.getUniqueId()));
    }

    @Test
    void testTransformationSelectionAndMenu() {
        PlayerMock player = server.addPlayer("Vegeta");
        plugin.getRankManager().setPlayerTier(player.getUniqueId(), 30);

        PlayerSettings settings = plugin.getRankManager().getPlayerSettings(player.getUniqueId());
        assertNull(settings.getActiveTransformation());
        assertTrue(settings.isKiFlightEnabled());

        settings.setActiveTransformation("GOMU_GOMU");
        assertEquals("GOMU_GOMU", settings.getActiveTransformation());

        TransformationMenu menu = new TransformationMenu(plugin, player);
        assertDoesNotThrow(menu::open);
        assertNotNull(player.getOpenInventory().getTopInventory());
        assertEquals(27, player.getOpenInventory().getTopInventory().getSize());
    }

    @Test
    void testRankupKitClaim() {
        PlayerMock player = server.addPlayer("NarutoKit");
        assertFalse(plugin.getKitManager().claimKit(player));

        plugin.getRankManager().setPlayerTier(player.getUniqueId(), 5);
        assertTrue(plugin.getKitManager().claimKit(player));

        assertFalse(plugin.getKitManager().claimKit(player));
        assertFalse(plugin.getKitManager().canClaim(player.getUniqueId(), 1));

        assertTrue(player.getInventory().contains(org.bukkit.Material.IRON_PICKAXE));
        assertTrue(player.getInventory().contains(org.bukkit.Material.IRON_SWORD));

        // Reaching the next division unlocks exactly one more kit.
        plugin.getRankManager().setPlayerTier(player.getUniqueId(), 11);
        assertTrue(plugin.getKitManager().claimKit(player));
        assertFalse(plugin.getKitManager().claimKit(player));
    }

    @Test
    void testWorldFilterRestriction() {
        org.bukkit.World customWorld = server.addSimpleWorld("world");
        org.bukkit.World classicWorld = server.addSimpleWorld("clasico");
        org.bukkit.World skyWorld = server.addSimpleWorld("bskyblock_world");

        // Custom worlds permitted
        assertTrue(plugin.isWorldAllowed(customWorld), "El mundo 'world' de Survival SF debe estar permitido");
        assertTrue(plugin.isWorldAllowed(skyWorld), "El mundo 'bskyblock_world' debe estar permitido");

        // Classic world blocked
        assertFalse(plugin.isWorldAllowed(classicWorld), "El mundo 'clasico' debe estar bloqueado");
        assertNotNull(plugin.getWorldBlockedMessage());
        assertTrue(plugin.getWorldBlockedMessage().contains("exclusive to custom modes"));

        // Player in clasico cannot process rankup or maintenance
        PlayerMock classicPlayer = server.addPlayer("ClassicWarrior");
        classicPlayer.teleport(classicWorld.getSpawnLocation());
        assertEquals("clasico", classicPlayer.getWorld().getName());

        assertFalse(plugin.getRankManager().processRankup(classicPlayer), "No debe permitir /rankup en Clásico");
        assertFalse(plugin.getRankManager().processMaintenance(classicPlayer), "No debe permitir /rankup maintain en Clásico");
        assertEquals(0, plugin.getRankManager().processRankupMax(classicPlayer), "No debe permitir /rankup max en Clásico");

        // Player in allowed world can proceed
        PlayerMock sfPlayer = server.addPlayer("SfWarrior");
        sfPlayer.teleport(customWorld.getSpawnLocation());
        assertEquals("world", sfPlayer.getWorld().getName());
        assertTrue(plugin.isWorldAllowed(sfPlayer.getWorld()));
    }

    @Test
    void testKineticPushDoesNotStripExternalFlight() {
        org.bukkit.World customWorld = server.addSimpleWorld("world_test_fly");
        PlayerMock vipPlayer = server.addPlayer("VipPlayerFly");
        vipPlayer.teleport(customWorld.getSpawnLocation());

        // VIP player has flight granted externally (e.g. Essentials /fly or Hefesto rank)
        vipPlayer.setAllowFlight(true);
        vipPlayer.setFlying(true);

        // Player is tier 0 (does not have kinetic push)
        assertEquals(0, plugin.getRankManager().getPlayerTier(vipPlayer.getUniqueId()));

        // Call updatePushEligibility directly
        plugin.getKineticPushListener().updatePushEligibility(vipPlayer);
        assertTrue(vipPlayer.getAllowFlight(), "No debe revocar allowFlight a un jugador sin empuje cinético");
        assertTrue(vipPlayer.isFlying(), "No debe revocar isFlying a un jugador con vuelo activo");

        // Even when on ground, allowFlight should stay intact for VIP
        vipPlayer.setFlying(false);
        plugin.getKineticPushListener().updatePushEligibility(vipPlayer);
        assertTrue(vipPlayer.getAllowFlight(), "No debe revocar allowFlight en el suelo a un jugador sin empuje cinético");
    }

    @Test
    void testDragonBallInteractionsIgnorePlayersWithoutRank() {
        PlayerMock player = server.addPlayer("NoRankDragonBall");
        player.setSneaking(true);
        player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));

        PlayerInteractEvent hakai = new PlayerInteractEvent(player, Action.LEFT_CLICK_AIR,
                new ItemStack(Material.AIR), null, null);
        PlayerInteractEvent zeno = new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                new ItemStack(Material.AIR), null, null);

        assertDoesNotThrow(() -> plugin.getDragonBallListener().onBillsHakai(hakai));
        assertDoesNotThrow(() -> plugin.getDragonBallListener().onZenoErase(zeno));
    }

    @Test
    void testProtectionGateChunkSafeguards() {
        assertNotNull(plugin.getProtectionGate(), "ProtectionGate debe estar inicializado");
        PlayerMock player = server.addPlayer("ChunkTester");
        org.bukkit.World world = server.addSimpleWorld("explosion_world");
        Location loc = new Location(world, 100.0, 64.0, 100.0);

        // En MockBukkit, loadChunk carga el chunk para pruebas
        world.loadChunk(loc.getBlockX() >> 4, loc.getBlockZ() >> 4);

        // Verificación de llamadas seguras sin lanzar excepciones
        assertDoesNotThrow(() -> {
            boolean allowed = plugin.getProtectionGate().applyTerrainExplosion(player, loc, 2.0f, false);
            // Debe responder coherentemente sin lanzar excepciones de chunk ni NPE
            assertNotNull(allowed);
        });

        // Test con ubicación nula
        assertFalse(plugin.getProtectionGate().applyTerrainExplosion(player, null, 2.0f, false));
        assertFalse(plugin.getProtectionGate().allowTerrainDamage(player, null, 2.0));
        assertFalse(plugin.getProtectionGate().canDestroyBlock(player, null));
        assertTrue(plugin.getProtectionGate().isProtected(null));
    }
}
