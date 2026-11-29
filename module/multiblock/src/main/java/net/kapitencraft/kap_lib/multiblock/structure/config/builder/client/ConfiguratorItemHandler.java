package net.kapitencraft.kap_lib.multiblock.structure.config.builder.client;

import net.kapitencraft.kap_lib.multiblock.registry.MBItemComponentTypes;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.MultiblockStructureConfigurationBlockEntity;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.item.ConfigurationTool;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

public class ConfiguratorItemHandler {
    private static @Nullable MultiblockStructureConfigurationBlockEntity refPoint;
    private static ConfigurationTool tool = ConfigurationTool.MODIFY_QUANTIFIERS;

    public static void onKeyInput(int key) {

    }

    public static void onClickWithConfigurator(UseOnContext context) {
        if (refPoint != null) {
            Direction.Axis axis = context.getClickedFace().getAxis();
            refPoint.selectOrCreateQuantifier(context.getClickedPos(), axis);
        }
    }

    public void setTool(ConfigurationTool tool) {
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

    public static boolean onMouseScroll(double scrollDeltaY) {
        if (refPoint != null) {
            if (tool == ConfigurationTool.MODIFY_QUANTIFIERS && refPoint.selectedQuantifierAxis != null) {
                LocalPlayer player = Minecraft.getInstance().player;
                int direction = getDirectionOnHorizontalAxis(refPoint.selectedQuantifierAxis, player.getYRot(), player.getXRot());
                refPoint.updateQuantifier((int) scrollDeltaY, direction);
                return true;
            }
        }
        return false;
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
}
