package net.kapitencraft.kap_lib.multiblock.structure.config.builder.client;

import com.google.common.collect.ImmutableList;
import net.kapitencraft.kap_lib.core.client.gui.screen.RoundedGuiRenderer;
import net.kapitencraft.kap_lib.multiblock.registry.MBBlocks;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.MultiblockStructureConfigurationBlockEntity;
import net.kapitencraft.kap_lib.multiblock.network.C2S.SetMultiblockStructureConfigurationBlockDataPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class MultiblockStructureConfigurationEditScreen extends Screen {
    private static final ImmutableList<MultiblockStructureConfigurationBlockEntity.Mode> ALL_MODES = ImmutableList.copyOf(MultiblockStructureConfigurationBlockEntity.Mode.values());

    private MultiblockStructureConfigurationBlockEntity.Mode initialMode = MultiblockStructureConfigurationBlockEntity.Mode.SAVE;

    private final MultiblockStructureConfigurationBlockEntity configuration;
    private ConfigureGroupsWidget groupSelector;
    private EditBox nameEdit;
    private EditBox posXEdit;
    private EditBox posYEdit;
    private EditBox posZEdit;
    private EditBox sizeXEdit, sizeYEdit, sizeZEdit;
    private Button saveButton;
    private Button detectButton;
    private int left, top, sidebar, formX, formWidth, panelHeight;
    private static final int BG = 0xFF121A24, BORDER = 0xFF354657, TEXT = 0xFFF0F5FA, MUTED = 0xFF9DAFBE, ACCENT = 0xFF56D9E7;

    
    public MultiblockStructureConfigurationEditScreen(MultiblockStructureConfigurationBlockEntity configuration) {
        super(Component.translatable(MBBlocks.MULTIBLOCK_STRUCTURE_CONFIG.get().getDescriptionId()));
        this.configuration = configuration;
    }

    private void onDone() {
        if (this.sendToServer(MultiblockStructureConfigurationBlockEntity.UpdateType.UPDATE_DATA)) {
            this.minecraft.setScreen(null);
        }
    }

    private void onCancel() {
        this.minecraft.setScreen(null);
    }

    @Override
    protected void init() {
        super.init();
        int total = Math.min(470, this.width - 16);
        panelHeight = Math.max(202, Math.min(232, this.height - 16));
        left = (this.width - total) / 2;
        top = (this.height - panelHeight) / 2;
        sidebar = Math.min(142, total / 3);
        formX = left + sidebar + 18;
        formWidth = total - sidebar - 30;
        int fieldWidth = (formWidth - 12) / 3;
        int actionY = top + panelHeight - 48;
        int bottomY = top + panelHeight - 24;
        int half = (formWidth - 6) / 2;
        this.groupSelector = new ConfigureGroupsWidget(left + 8, top + 30, sidebar - 16, panelHeight - 40, Component.translatable("cmsb.groups"));
        this.groupSelector.importFrom(this.configuration);
        this.addRenderableWidget(this.groupSelector);
        BlockPos pos = configuration.getRelativeStructurePos();
        Vec3i size = configuration.getStructureSize();
        this.posXEdit = field(formX, top + 74, fieldWidth, pos.getX(), "X");
        this.posYEdit = field(formX + fieldWidth + 6, top + 74, fieldWidth, pos.getY(), "Y");
        this.posZEdit = field(formX + 2 * (fieldWidth + 6), top + 74, fieldWidth, pos.getZ(), "Z");
        this.sizeXEdit = field(formX, top + 108, fieldWidth, size.getX(), "X");
        this.sizeYEdit = field(formX + fieldWidth + 6, top + 108, fieldWidth, size.getY(), "Y");
        this.sizeZEdit = field(formX + 2 * (fieldWidth + 6), top + 108, fieldWidth, size.getZ(), "Z");
        this.nameEdit = new EditBox(this.font, formX + 4, top + 40, formWidth - 8, 18, Component.translatable("structure_block.structure_name")) {
            @Override
            public boolean charTyped(char c, int modifiers) {
                return MultiblockStructureConfigurationEditScreen.this.isValidCharacterForName(getValue(), c, getCursorPosition()) && super.charTyped(c, modifiers);
            }
        };
        nameEdit.setBordered(false);
        nameEdit.setMaxLength(128);
        nameEdit.setValue(configuration.getStructureName());
        addRenderableWidget(nameEdit);
        this.initialMode = configuration.getMode();
        addRenderableWidget(new StyledButton(formX, actionY, half, 20, modeText(), button -> {
            int next = (configuration.getMode().ordinal() + 1) % ALL_MODES.size();
            configuration.setMode(ALL_MODES.get(next));
            button.setMessage(modeText());
            updateMode(configuration.getMode());
        }));
        saveButton = addRenderableWidget(new StyledButton(formX + half + 6, actionY, half, 20, Component.literal("Save structure"), button -> {
            if (configuration.getMode() == MultiblockStructureConfigurationBlockEntity.Mode.SAVE && sendToServer(MultiblockStructureConfigurationBlockEntity.UpdateType.SAVE_CONFIGURATION)) minecraft.setScreen(null);
        }));
        detectButton = addRenderableWidget(new StyledButton(formX, top + 130, formWidth, 20, Component.literal("Detect dimensions"), button -> {
            if (configuration.getMode() == MultiblockStructureConfigurationBlockEntity.Mode.SAVE && sendToServer(MultiblockStructureConfigurationBlockEntity.UpdateType.SCAN_AREA)) minecraft.setScreen(null);
        }));
        addRenderableWidget(new StyledButton(formX, bottomY, half, 20, CommonComponents.GUI_DONE, button -> onDone()));
        addRenderableWidget(new StyledButton(formX + half + 6, bottomY, half, 20, CommonComponents.GUI_CANCEL, button -> onCancel()));
        this.updateMode(this.initialMode);
    }

    private Component modeText() {
        return Component.translatable("structure_block.mode." + configuration.getMode().getSerializedName());
    }

    private EditBox field(int x, int y, int width, int value, String axis) {
        EditBox box = new EditBox(font, x + 4, y, width - 8, 18, Component.literal(axis));
        box.setBordered(false);
        box.setMaxLength(15);
        box.setValue(Integer.toString(value));
        return addRenderableWidget(box);
    }

    private void fieldBackground(GuiGraphics g, EditBox box) {
        if (!box.visible) return;
        RoundedGuiRenderer.panel(g, box.getX() - 4, box.getY() - 3, box.getWidth() + 8, 20, 5, 0xFF202C39, box.isFocused() ? ACCENT : BORDER);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        RoundedGuiRenderer.shadow(g, left, top, sidebar, panelHeight, 9);
        RoundedGuiRenderer.panel(g, left, top, sidebar, panelHeight, 9, BG, BORDER);
        RoundedGuiRenderer.shadow(g, formX - 10, top, formWidth + 20, panelHeight, 9);
        RoundedGuiRenderer.panel(g, formX - 10, top, formWidth + 20, panelHeight, 9, BG, BORDER);
        g.drawString(font, "GROUPS", left + 9, top + 10, ACCENT, false);
        g.drawString(font, "MULTIBLOCK / CONFIGURATION", formX, top + 10, ACCENT, false);
        g.drawString(font, "Structure name", formX, top + 25, MUTED, false);
        fieldBackground(g, nameEdit);
        if (posXEdit.visible) {
            g.drawString(font, "Relative position / X Y Z", formX, top + 60, MUTED, false);
            g.drawString(font, "Structure size / X Y Z", formX, top + 94, MUTED, false);
            for (EditBox box : new EditBox[]{posXEdit, posYEdit, posZEdit, sizeXEdit, sizeYEdit, sizeZEdit}) fieldBackground(g, box);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }

    private static class StyledButton extends Button {
        StyledButton(int x, int y, int w, int h, Component text, OnPress action) {
            super(x, y, w, h, text, action, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            boolean highlighted = isHoveredOrFocused();
            RoundedGuiRenderer.panel(g, getX(), getY(), getWidth(), getHeight(), 5, highlighted ? 0xFF203E49 : 0xFF202C39, highlighted ? ACCENT : BORDER);
            renderScrollingString(g, net.minecraft.client.Minecraft.getInstance().font, 4, active ? TEXT : MUTED);
        }
    }

    @Override
    protected void setInitialFocus() {
        this.setInitialFocus(this.nameEdit);
    }

    private void updateMode(MultiblockStructureConfigurationBlockEntity.Mode structureMode) {
        this.sizeXEdit.setVisible(false);
        this.sizeYEdit.setVisible(false);
        this.sizeZEdit.setVisible(false);
        this.posXEdit.setVisible(false);
        this.posYEdit.setVisible(false);
        this.posZEdit.setVisible(false);
        this.groupSelector.visible = false;
        this.saveButton.visible = false;
        this.detectButton.visible = false;
        switch (structureMode) {
            case SAVE:
                this.sizeXEdit.setVisible(true);
                this.sizeYEdit.setVisible(true);
                this.sizeZEdit.setVisible(true);
                this.posXEdit.setVisible(true);
                this.posYEdit.setVisible(true);
                this.posZEdit.setVisible(true);
                this.groupSelector.visible = true;
                this.saveButton.visible = true;
                this.detectButton.visible = true;
                break;
            case CORNER:
                break;
        }
    }

    private boolean sendToServer(MultiblockStructureConfigurationBlockEntity.UpdateType updateType) {
        BlockPos blockpos = new BlockPos(
                this.parseCoordinate(this.posXEdit.getValue()), this.parseCoordinate(this.posYEdit.getValue()), this.parseCoordinate(this.posZEdit.getValue())
        );
        Vec3i vec3i = new Vec3i(
                this.parseCoordinate(this.sizeXEdit.getValue()), this.parseCoordinate(this.sizeYEdit.getValue()), this.parseCoordinate(this.sizeZEdit.getValue())
        );
        this.minecraft
                .getConnection()
                .send(
                        new SetMultiblockStructureConfigurationBlockDataPacket(
                                this.configuration.getMode(),
                                this.configuration.getBlockPos(),
                                blockpos,
                                vec3i,
                                this.nameEdit.getValue(),
                                updateType
                        )
                );
        return true;
    }

    private int parseCoordinate(String coordinate) {
        try {
            return Integer.parseInt(coordinate);
        } catch (NumberFormatException numberformatexception) {
            return 0;
        }
    }
}
