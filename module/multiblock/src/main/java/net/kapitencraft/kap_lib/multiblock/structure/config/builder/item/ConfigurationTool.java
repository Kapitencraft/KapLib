package net.kapitencraft.kap_lib.multiblock.structure.config.builder.item;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public enum ConfigurationTool implements StringRepresentable {
	MODIFY_QUANTIFIERS(Items.REPEATER),
	CHANGE_BLOCK(Items.BRICKS);

	public static final Codec<ConfigurationTool> CODEC =
			StringRepresentable.fromEnum(ConfigurationTool::values);

	private final Item icon;

	ConfigurationTool(Item icon) {
		this.icon = icon;
	}

	public ItemStack getIcon() {
		return icon.getDefaultInstance();
	}

	public Component getDisplayName() {
		return Component.translatable(
				"mb.structure.configurator.tool." + getSerializedName()
		);
	}

	public Component getDescription() {
		return Component.translatable(
				"mb.structure.configurator.tool."
						+ getSerializedName()
						+ ".description"
		);
	}

	@Override
	public @NotNull String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}
}