package net.kapitencraft.kap_lib.core.helpers;

import net.kapitencraft.kap_lib.core.util.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class MiscHelper {
    //EAST = new Rotation("x+", 90, 1);
    //WEST = new Rotation("x-",270, 3);
    //SOUTH = new Rotation("z+", 180, 2);
    //NORTH = new Rotation("z-", 360, 4);

    @Contract("null, _ -> param2; !null, _ -> param1")
    public static <T> T nonNullOr(@Nullable T value, @NotNull T or) {
        return value == null ? or : value;
    }

    /**
     * needed in order for the Mixin invoker on serverside not to cry
     */
    public static void sendManaBoostParticles(Entity target, RandomSource random, Vec3 delta) {
        ClientHelper.sendElytraBoostParticles(target, random, delta, new Color(0, 0, 1, 1), new Color(.5f, 0, .5f, 1));
    }

    /**
     * swaps the items in the two hands of the given entity
     */
    public static void swapHands(@NotNull LivingEntity living) {
        ItemStack mainHand = living.getMainHandItem();
        living.setItemInHand(InteractionHand.MAIN_HAND, living.getOffhandItem());
        living.setItemInHand(InteractionHand.OFF_HAND, mainHand);
    }

    /**
     * checks whether the given item is contained inside the given tag
     */
    public static boolean is(Item item, TagKey<Item> tagKey) {
        return item.builtInRegistryHolder().is(tagKey);
    }

    /**
     * a simple method to get a difficulty sensitive value
     *
     * @param difficulty the difficulty to scan for
     * @param easy       the value if difficulty is easy
     * @param medium     the value if difficulty is medium
     * @param hard       the value if difficulty is hard
     * @param peaceful   the value if difficulty is peaceful
     * @return the value from the check
     */
    public static <T> T forDifficulty(Difficulty difficulty, T easy, T medium, T hard, T peaceful) {
        return switch (difficulty) {
            case EASY -> easy;
            case NORMAL -> medium;
            case HARD -> hard;
            case PEACEFUL -> peaceful;
        };
    }

    /**
     * method to do code when a t is not null
     *
     * @param t value to check null of
     */
    public static <T> void ifNonNull(@Nullable T t, Consumer<T> toDo) {
        if (t != null) {
            toDo.accept(t);
        }
    }

    /**
     * similar method to ifNonNull but with return value and supplier for null
     *
     * @param t         method to check null
     * @param function  transfer-method to convert it into the return value
     * @param defaulted {@link Supplier} to get a value if t was null
     * @return mapped result (either from function or defaulted)
     */
    public static <T, K> @NotNull K ifNonNullOrDefault(@Nullable T t, Function<T, K> function, Supplier<K> defaulted) {
        if (t != null) {
            return function.apply(t);
        }
        return defaulted.get();
    }

    /**
     * @param rarity to add to the {@link Item.Properties}
     * @return a {@link Item.Properties} with the rarity
     */
    @Contract("_ -> new")
    public static Item.Properties rarity(Rarity rarity) {
        return new Item.Properties().rarity(rarity);
    }


    /**
     * @param provider     mapper to get value from
     * @param defaultValue returned if none of the values does
     * @param key          key to search for
     * @param values       values to search in
     * @return the found value or defaultValue if noting was returned
     */
    @SafeVarargs
    public static <T, K> T getValue(Function<T, K> provider, T defaultValue, K key, T... values) {
        for (T t : values) {
            if (provider.apply(t).equals(key)) {
                return t;
            }
        }
        return defaultValue;
    }

    /**
     * a method to delay {@code run} by delayTicks.
     * <br><b>do avoid this method if possible. use a level or a current running event you created instead</b>
     *
     * @param delayTicks time (in ticks) to delay
     * @param run        runnable to execute at the end of the delay
     * @author Kapitencraft
     * @see Level#scheduleTick(BlockPos, Block, int)
     */
    public static void schedule(int delayTicks, Runnable run) {
        new Object() {
            private int ticks = 0;
            private float waitTicks;

            public void start(int waitTicks) {
                this.waitTicks = waitTicks;
                NeoForge.EVENT_BUS.register(this);
            }

            @SubscribeEvent
            public void tick(ServerTickEvent.Post event) {
                this.ticks += 1;
                if (this.ticks >= this.waitTicks)
                    end();
            }

            private void end() {
                NeoForge.EVENT_BUS.unregister(this);
                run.run();
            }
        }.start(delayTicks);
    }

    /**
     * @param components all components to merge to getter
     * @return the merged component
     */
    public static MutableComponent buildComponent(MutableComponent... components) {
        MutableComponent empty = Component.empty();
        for (MutableComponent component : components) {
            empty.append(component);
        }
        return empty;
    }

    /**
     * method to simply get the attacker from a {@link DamageSource}
     *
     * @param source {@link DamageSource} to get attacker from
     * @return the {@link Nullable} {@link LivingEntity} to get from the DamageSource
     */
    public static @Nullable LivingEntity getAttacker(@NotNull DamageSource source) {
        return source.getEntity() instanceof LivingEntity living ? living : null;
    }

    /**
     * creates a  marker armor stand
     */
    public static ArmorStand createMarker(Vec3 pos, Level level, boolean invisible) {
        ArmorStand stand = new ArmorStand(level, pos.x, pos.y, pos.z);
        CompoundTag tag = stand.getPersistentData();
        tag.putBoolean("Marker", true);
        stand.setInvulnerable(true);
        stand.setInvisible(invisible);
        stand.setNoGravity(true);
        stand.setBoundingBox(new AABB(0, 0, 0, 0, 0, 0));
        return stand;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTickerHelper(BlockEntityType<A> p_152133_, BlockEntityType<E> p_152134_, BlockEntityTicker<? super E> p_152135_) {
        return p_152134_ == p_152133_ ? (BlockEntityTicker<A>) p_152135_ : null;
    }

    private static Vec3 getUpdateForPos(Vec3 cam, LivingEntity living) {
        Vec3 livingPos = living.position();
        Vec3 delta = cam.subtract(livingPos);
        return delta.clampLength(.5);
    }

    public static final char HEART = '♡';

    public static Rarity getItemRarity(Item item) {
        return item.components().getOrDefault(DataComponents.RARITY, Rarity.COMMON);
    }

    public static final EquipmentSlot[] ARMOR_EQUIPMENT = Arrays.stream(EquipmentSlot.values()).filter(EquipmentSlot::isArmor).toArray(EquipmentSlot[]::new);
    public static final EquipmentSlot[] WEAPON_SLOT = new EquipmentSlot[]{EquipmentSlot.MAINHAND};

    public static Stream<ItemStack> getArmorEquipment(LivingEntity living) {
        return Arrays.stream(ARMOR_EQUIPMENT).map(living::getItemBySlot);
    }

    /**
     * only increases, not adds the effect duration
     *
     * @param living the entity to increase the effect of
     * @param effect the effect to increase
     * @param ticks  the amount of time, in ticks, to increase by
     * @return whether the effect was active and has been increased
     */
    public static boolean increaseEffectDuration(LivingEntity living, Holder<MobEffect> effect, int ticks) {
        if (living.hasEffect(effect)) {
            MobEffectInstance oldInstance = living.getEffect(effect);
            assert oldInstance != null;
            oldInstance.duration += ticks;
            return true;
        }
        return false;
    }

    public static char[] append(char[] in, char toAppend) {
        char[] copy = new char[in.length + 1];
        System.arraycopy(in, 0, copy, 0, in.length);
        copy[in.length] = toAppend;
        return copy;
    }

    /**
     * @param drops  the drops to remove from
     * @param item   the item to remove
     * @param amount the amount of said item to remove
     * @return the modified list
     */
    @Contract("_, _, _ -> param1")
    public static List<ItemStack> shrinkDrops(@NotNull List<ItemStack> drops, Item item, final int amount) {
        for (int i = 0; i < drops.size(); i++) {
            int varAmount = amount;
            ItemStack stack = drops.get(i);
            if (stack.getItem() == item) {
                while (varAmount > 0) {
                    stack.shrink(1);
                    varAmount--;
                    if (stack.isEmpty()) {
                        drops.remove(i);
                        break;
                    }
                }
            }
        }
        return drops;
    }

    /**
     * gets an array of all items in the given tag
     *
     * @param tag the tag to get all elements of
     * @return an array of all items in the tag
     */
    public static Item[] getItemsFromTag(TagKey<Item> tag) {
        return BuiltInRegistries.ITEM
                .getTag(tag).orElseThrow(NullPointerException::new).stream().map(Holder::value)
                .toArray(Item[]::new);
    }
}