package dev.modlistcheck.mixin;

import dev.modlistcheck.MissingModsScreen;
import dev.modlistcheck.ModListStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Path;
import java.util.List;

/** Shows the missing-mods screen before a world is opened. */
@Mixin(WorldOpenFlows.class)
public abstract class WorldOpenFlowsMixin {
    @Unique
    private boolean modlistcheck$skip;

    @Inject(method = "openWorld", at = @At("HEAD"), cancellable = true)
    private void modlistcheck$check(String levelId, Runnable onFail, CallbackInfo ci) {
        if (modlistcheck$skip) {
            modlistcheck$skip = false;
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Path worldDir = minecraft.getLevelSource().getBaseDir().resolve(levelId);
        List<ModListStore.Entry> missing = ModListStore.missing(worldDir);
        if (missing.isEmpty()) {
            return;
        }
        WorldOpenFlows self = (WorldOpenFlows) (Object) this;
        minecraft.setScreen(new MissingModsScreen(minecraft.screen, missing, () -> {
            modlistcheck$skip = true;
            self.openWorld(levelId, onFail);
        }, () -> ModListStore.forgetMissing(worldDir)));
        ci.cancel();
    }
}
