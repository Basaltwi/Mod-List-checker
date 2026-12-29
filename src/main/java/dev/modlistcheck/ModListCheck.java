package dev.modlistcheck;

import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

@Mod(value = "modlistcheck", dist = Dist.CLIENT)
public class ModListCheck {
    public ModListCheck() {
        // Runs each time a singleplayer world finishes starting.
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) ->
                ModListStore.record(event.getServer().getWorldPath(LevelResource.ROOT)));
    }
}
