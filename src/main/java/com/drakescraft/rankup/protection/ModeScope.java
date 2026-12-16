package com.drakescraft.rankup.protection;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Authoritative modality resolver for DrakesRankup.
 * Enabled only for survival, skyblock, oneblock, and onechunk.
 * Classic, laboratory, lobby, boss arenas, and unknown worlds fail closed.
 */
public final class ModeScope {
    private static final Set<String> DENIED_PREFIXES = Set.of(
        "clasico", "world_clasico", "laboratorio", "world_lab",
        "spawnwarps", "boss_", "drakes_bosses", "nlogin_limbo"
    );

    private static final Map<String, List<String>> MODE_WORLDS = Map.of(
        "survival", List.of(
            "world", "overworld", "world_nether", "the_nether", "world_the_end", "the_end",
            "dimensionalhome", "smallspace", "galactifun_space",
            "world_galactifun_earth_orbit", "world_galactifun_enceladus", "world_galactifun_io",
            "world_galactifun_mars", "world_galactifun_moon", "world_galactifun_the_moon",
            "world_galactifun_titan", "world_galactifun_venus"
        ),
        "skyblock", List.of("bskyblock_world", "bskyblock_world_nether", "bskyblock_world_the_end"),
        "oneblock", List.of("oneblock_world", "oneblock_world_nether", "oneblock_world_the_end"),
        "onechunk", List.of("onechunk_world", "onechunk_world_nether", "onechunk_world_the_end")
    );

    private ModeScope() {}

    public static Optional<String> resolveMode(String worldName) {
        if (worldName == null || worldName.isBlank()) {
            return Optional.empty();
        }
        String lower = worldName.toLowerCase(Locale.ROOT);
        for (String denied : DENIED_PREFIXES) {
            if (lower.equals(denied) || lower.startsWith(denied)) {
                return Optional.empty();
            }
        }
        if (lower.equals("world") || lower.equals("overworld")
                || lower.equals("world_nether") || lower.equals("the_nether")
                || lower.equals("world_the_end") || lower.equals("the_end")
                || lower.equals("dimensionalhome") || lower.equals("smallspace")
                || lower.startsWith("galactifun_") || lower.startsWith("world_galactifun_")) {
            return Optional.of("survival");
        }
        if (lower.startsWith("bskyblock_world")) {
            return Optional.of("skyblock");
        }
        if (lower.startsWith("oneblock_world")) {
            return Optional.of("oneblock");
        }
        if (lower.startsWith("onechunk_world")) {
            return Optional.of("onechunk");
        }
        return Optional.empty();
    }

    public static boolean isAllowed(String worldName) {
        return resolveMode(worldName).isPresent();
    }

    public static List<String> worldsForMode(String mode) {
        if (mode == null) return List.of();
        return MODE_WORLDS.getOrDefault(mode.toLowerCase(Locale.ROOT), List.of());
    }

    public static String storageKey(String uuid, String mode) {
        return uuid + ":" + mode.toLowerCase(Locale.ROOT);
    }
}
