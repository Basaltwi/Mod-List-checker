package dev.modlistcheck;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.stream.Collectors;

public class MissingModsScreen extends Screen {
    private static final int TOP = 40;
    private static final int LINE = 12;

    private final Screen parent;
    private final List<ModListStore.Entry> missing;
    private final Runnable loadAnyway;
    private final Runnable forget;
    private int scroll;

    public MissingModsScreen(Screen parent, List<ModListStore.Entry> missing, Runnable loadAnyway, Runnable forget) {
        super(Component.literal("Missing mods: " + missing.size()));
        this.parent = parent;
        this.missing = missing;
        this.loadAnyway = loadAnyway;
        this.forget = forget;
    }

    @Override
    protected void init() {
        int y = height - 28;
        int x = width / 2 - 154;
        addRenderableWidget(Button.builder(Component.literal("Copy list"), button -> {
            minecraft.keyboardHandler.setClipboard(asText());
            button.setMessage(Component.literal("Copied!"));
        }).bounds(x, y, 74, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Load anyway"), b -> loadAnyway.run())
                .bounds(x + 78, y, 74, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Forget these"), b -> {
            forget.run();
            onClose();
        }).bounds(x + 156, y, 74, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
                .bounds(x + 234, y, 74, 20).build());
    }

    private String asText() {
        return missing.stream()
                .map(mod -> mod.name() + " " + mod.version() + " (" + mod.id() + ")"
                        // Lists saved by the first version have no filename.
                        + (mod.file() == null ? "" : " - " + mod.file()))
                .collect(Collectors.joining("\n"));
    }

    private int visibleLines() {
        return Math.max(1, (height - TOP - 36) / LINE);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int max = Math.max(0, missing.size() - visibleLines());
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(scrollY)));
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, 16, 0xFFFFFF);
        int end = Math.min(missing.size(), scroll + visibleLines());
        for (int i = scroll; i < end; i++) {
            ModListStore.Entry mod = missing.get(i);
            graphics.drawCenteredString(font, mod.name() + " " + mod.version(),
                    width / 2, TOP + (i - scroll) * LINE, 0xCCCCCC);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
