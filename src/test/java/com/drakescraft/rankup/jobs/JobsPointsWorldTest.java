package com.drakescraft.rankup.jobs;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobsPointsWorldTest {

    @Test
    void onlySurvivalWorldsEarnPoints() {
        List<String> prefixes = YamlConfiguration.loadConfiguration(new File("src/main/resources/config.yml"))
                .getStringList("jobs-boost.no-points-world-prefixes");
        for (String world : List.of("clasico_nether", "towny_world", "towny_dev", "bskyblock_world",
                "oneblock_world_the_end", "onechunk_world")) {
            assertTrue(JobsBoostService.hasPrefix(world, prefixes), world);
        }
        for (String world : List.of("world", "world_nether", "world_galactifun_mars", "world_svm_ep_void")) {
            assertFalse(JobsBoostService.hasPrefix(world, prefixes), world);
        }
    }
}
