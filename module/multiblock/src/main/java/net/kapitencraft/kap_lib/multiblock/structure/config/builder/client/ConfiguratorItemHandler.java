package net.kapitencraft.kap_lib.multiblock.structure.config.builder.client;

import net.kapitencraft.kap_lib.multiblock.registry.MBItemComponentTypes;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.MultiblockStructureConfigurationBlockEntity;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.item.ConfigurationTool;
import net.minecraft.client.Minecraft;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.item.MultiblockStructureConfiguratorItem;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

public class ConfiguratorItemHandler {
    private static @Nullable MultiblockStructureConfigurationBlockEntity refPoint;
    private static ConfigurationTool tool = ConfigurationTool.MODIFY_QUANTIFIERS;
    private static int toolIdx = 0;
    private static BlockPos selectedBP;

    public static ConfigurationTool getTool() { return tool; }
    public static boolean isConnected() { return refPoint != null; }
    public static @Nullable BlockPos getAnchorPosition() { return refPoint == null ? null : refPoint.getBlockPos(); }
    public static @Nullable String getStructureName() { return refPoint == null || !refPoint.hasStructureName() ? null : refPoint.getStructureName(); }
    public static @Nullable Direction.Axis getSelectedAxis() { return refPoint == null ? null : refPoint.selectedQuantifierAxis; }
    public static @Nullable BlockPos getSelectedBlockPosition() { return refPoint == null ? null : refPoint.selectedBP; }
    public static boolean isHoldingConfigurator() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getMainHandItem().getItem() instanceof MultiblockStructureConfiguratorItem;
    }
    public static boolean isMenuOpen() {
        Minecraft mc = Minecraft.getInstance();
        return mc.screen == null && !mc.options.hideGui && isHoldingConfigurator() && Screen.hasAltDown();
    }

    public static void onKeyInput(int key) {

    }

    public static void onClickWithConfigurator(UseOnContext context) {
        if (refPoint != null) {
            if (tool == ConfigurationTool.MODIFY_QUANTIFIERS) {
                Direction.Axis axis = context.getClickedFace().getAxis();
                refPoint.selectOrCreateQuantifier(context.getClickedPos(), axis);
            } else {
                refPoint.selectedBP = context.getClickedPos();
            }
        }
    }

    public static void setTool(ConfigurationTool tool) {
        ConfiguratorItemHandler.tool = tool;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            if (refPoint != null) {
                refPoint.unselectQuantifier();
                refPoint = null;
            }
            return;
        }

        BlockPos pos = player.getMainHandItem().get(MBItemComponentTypes.MB_STRUCTURE_CONFIGURATION_ANCHOR);
        if (pos == null) {
            if (refPoint != null) {
                refPoint.unselectQuantifier();
                refPoint = null;
            }
            return;
        }
        BlockEntity entity = player.level().getBlockEntity(pos);
        if (entity instanceof MultiblockStructureConfigurationBlockEntity mbsCBE) {
            refPoint = mbsCBE;
        } else if (refPoint != null) {
            refPoint.unselectQuantifier();
            refPoint = null;
        }
    }

    public static boolean isLookingFor(MultiblockStructureConfigurationBlockEntity blockEntity) {
        return blockEntity == refPoint;
    }

    private static int getDirectionOnHorizontalAxis(Direction.Axis axis, float rotY, float rotX) {
        //0 = south, 90 = west
        //180 = north, 270 = east
        if (axis == Direction.Axis.Y) {
            return rotX > 0 ? -1 : 1;
        }
        rotY %= 360;
        if (rotY < 0)
            rotY += 360;
        if (axis == Direction.Axis.X) {
            return (rotY - 90) < 90 ? -1 : 1;
        }
        return rotY < 90 || rotY > 270 ? 1 : -1;
    }

    public static boolean onMouseScroll(int scrollDeltaY) {
        if (!isHoldingConfigurator() || Minecraft.getInstance().screen != null || scrollDeltaY == 0) return false;
        if (isMenuOpen()) {
            tool = ConfigurationTool.values()[Math.floorMod(tool.ordinal() + scrollDeltaY, ConfigurationTool.values().length)];
            return true;
        }
        if (refPoint != null) {
            if (tool == ConfigurationTool.MODIFY_QUANTIFIERS) {
                if (refPoint.selectedQuantifierAxis != null) {
                    LocalPlayer player = Minecraft.getInstance().player;
                    int direction = getDirectionOnHorizontalAxis(refPoint.selectedQuantifierAxis, player.getYRot(), player.getXRot());
                    refPoint.updateQuantifier(scrollDeltaY, direction);
                    return true;
                }
            } else if (tool == ConfigurationTool.CHANGE_BLOCK) {
                if (refPoint.selectedBP != null) {
                    LocalPlayer player = Minecraft.getInstance().player;
                    while (scrollDeltaY-- > 0)
                        refPoint.cycleState(refPoint.selectedBP, player);
                    return true;
                }
            }
        }
        return false;
    }
}
