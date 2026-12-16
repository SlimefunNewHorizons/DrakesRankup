package com.drakescraft.rankup.protection;

import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

class ModeScopeTest {
    @Test
    void allowsOnlyCustomSlimefunModesAndRejectsClassicAndUnknown() {
        assertEquals(Optional.of("survival"), ModeScope.resolveMode("world"));
        assertEquals(Optional.of("survival"), ModeScope.resolveMode("world_nether"));
        assertEquals(Optional.of("survival"), ModeScope.resolveMode("galactifun_space"));
        assertEquals(Optional.of("skyblock"), ModeScope.resolveMode("bskyblock_world"));
        assertEquals(Optional.of("oneblock"), ModeScope.resolveMode("oneblock_world"));
        assertEquals(Optional.of("onechunk"), ModeScope.resolveMode("onechunk_world"));

        assertFalse(ModeScope.isAllowed("clasico"));
        assertFalse(ModeScope.isAllowed("clasico_nether"));
        assertFalse(ModeScope.isAllowed("world_clasico"));
        assertFalse(ModeScope.isAllowed("laboratorio"));
        assertFalse(ModeScope.isAllowed("spawnwarps"));
        assertFalse(ModeScope.isAllowed("unknown_world"));
        assertFalse(ModeScope.isAllowed(null));
    }

    @Test
    void storageKeyIsolatesModesPerPlayerUuid() {
        String uuid = "a5a56959-c112-4faf-9ad9-9564472d1f9c";
        assertNotEquals(ModeScope.storageKey(uuid, "survival"), ModeScope.storageKey(uuid, "oneblock"));
        assertNotEquals(ModeScope.storageKey(uuid, "skyblock"), ModeScope.storageKey(uuid, "onechunk"));
    }
}
