package net.kapitencraft.kap_lib.core.helpers;

import com.google.gson.*;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.kapitencraft.kap_lib.core.io.JsonHelper;
import net.kapitencraft.kap_lib.core.io.StringSegment;
import net.kapitencraft.kap_lib.core.stream.Consumers;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.io.*;
import java.util.*;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IOHelper {
    public static final String LENGTH_ID = "Length";
    private static final Logger LOGGER = LogUtils.getLogger();

    /**
     * @return if the tag contains the given id, and it's an Integer type, and it's value is > 0
     */
    public static boolean checkForIntAbove0(CompoundTag tag, String name) {
        return tag.contains(name, 3) && tag.getInt(name) > 0;
    }

    /**
     * @return if the tag is null or empty
     */
    public static boolean isTagEmpty(@Nullable CompoundTag tag) {
        return tag == null || tag.isEmpty();
    }

    /**
     * increase the given tag's float element found under name
     * @return the new set value
     */
    public static float increaseFloatTagValue(CompoundTag tag, String name, float f) {
        float value = tag.getFloat(name)+f;
        tag.putFloat(name, value);
        return value;
    }

    /**
     * get the data result or the defaulted if the data result is empty
     */
    public static <T> T orElse(DataResult<T> result, @NotNull Supplier<T> defaulted) {
        Optional<T> optional = result.result();
        return optional.orElseGet(defaulted);
    }

    /**
     * creates or gets the given file and apply the given codec to the content or get the defaulted if
     */
    @SuppressWarnings("all")
    public static <T> T loadFile(File file, Codec<T> codec, Supplier<T> defaulted) {
        try {
            if (!file.exists()) return defaulted.get();

            return orElse(codec.parse(JsonOps.INSTANCE, Streams.parse(createReader(file))), defaulted);
        } catch (IOException e) {
            LOGGER.warn("unable to load file: " + file.getPath());
        }
        return defaulted.get();
    }

    @SuppressWarnings("all")
    public static <T> T loadOrCreateFile(File file, Codec<T> codec, Supplier<T> defaulted) {
        try {
            if (!file.exists()) {
                saveFile(file, codec, defaulted.get());
                return defaulted.get();
            }
            return orElse(codec.parse(JsonOps.INSTANCE, Streams.parse(createReader(file))), defaulted);
        } catch (IOException e) {
        }
        return defaulted.get();
    }

    /**
     * creates the given file if it doesn't exist
     */
    @SuppressWarnings("all")
    private static void createFile(File file) {
        try {
            file.getParentFile().mkdirs();
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            LOGGER.warn("unable to create file '{}': {}", file.getName(),  e.getMessage());
        }
    }

    /**
     * create a JsonReader of the given file
     * @throws FileNotFoundException if the file doesn't exist
     */
    private static JsonReader createReader(File file) throws FileNotFoundException {
        return new JsonReader(new FileReader(file));
    }

    /**
     * save the given element to the file, using the given codec
     * <br> will try to create the file if it doesn't already exist
     */
    @SuppressWarnings("all")
    public static <T> void saveFile(File file, Codec<T> codec, T in) {
        try {
            createFile(file);
            FileWriter writer = new FileWriter(file);
            writer.write(JsonHelper.GSON.toJson(orElse(codec.encodeStart(JsonOps.INSTANCE, in), JsonObject::new)));
            writer.close();
        } catch (Exception e) {
            LOGGER.warn("unable to save file: {}", e.getMessage());
        }
    }

    /**
     * increases the given tag element
     * @see IOHelper#increaseFloatTagValue(CompoundTag, String, float)
     */
    public static int increaseIntegerTagValue(CompoundTag tag, String name, int i) {
        int value = tag.getInt(name)+i;
        tag.putInt(name, value);
        return value;
    }

    /**
     * increases the given tag element if the element's value is above 0
     */
    public static int increaseIntOnlyAbove0(CompoundTag tag, String name, int i) {
        if (checkForIntAbove0(tag, name)) {
            return increaseIntegerTagValue(tag, name, i);
        }
        return tag.getInt(name);
    }

    /**
     * reduces the given int tag element by 1
     */
    public static int reduceBy1(CompoundTag tag, String name) {
        return increaseIntOnlyAbove0(tag, name, -1);
    }

    /**
     * merge the CompoundTag into the given entity
     */
    @SuppressWarnings("ALL")
    public static void injectCompoundTag(Entity toInject, CompoundTag tag) {
        CompoundTag data = toInject.getPersistentData();
        Set<String> allKeys = tag.getAllKeys();
        allKeys.forEach(s -> {
            if (tag.get(s) != null) {
                if (tag.get(s) instanceof CompoundTag cTag)
                    injectCompoundTag(toInject, cTag);
                else data.put(s, tag.get(s));
            }
        });
    }

    /**
     * convert a CompoundTag into a string
     */
    public static String fromCompoundTag(CompoundTag tag) {
        return new StringTagVisitor().visit(tag);
    }

    /**
     * @param s the string to convert
     * @return the parsed tag or a new one if the input was invalid
     */
    public static CompoundTag fromString(String s) {
        try {
            return new TagParser(new StringReader(s)).readStruct();
        } catch (CommandSyntaxException e) {
            LOGGER.warn("unable to read Tag '{}': {}", s, e.getMessage());
            return new CompoundTag();
        }
    }

    /**
     * gets or creates a new entry in the given Tag with the given name
     */
    public static CompoundTag getOrCreateCompound(CompoundTag tag, String name) {
        if (tag.contains(name, 10)) return tag.getCompound(name);
        CompoundTag data = new CompoundTag();
        tag.put(name, data);
        return data;
    }

    /**
     * gets or creates a new list in the given Tag with the given name and type
     */
    public static ListTag getOrCreateList(CompoundTag tag, String name, int listType) {
        if (tag.contains(name, Tag.TAG_LIST)) return tag.getList(name, listType);
        ListTag listTag = new ListTag();
        tag.put(name, listTag);
        return listTag;
    }

    @FunctionalInterface
    public interface DataWriter<T> {
        Tag createData(T t);
    }


    public static class TagBuilder {
        private final CompoundTag tag = new CompoundTag();

        public static TagBuilder create() {
            return new TagBuilder();
        }

        public <T> TagBuilder withArg(String name, T value, Consumers.C3<CompoundTag, String, T> consumer) {
            consumer.apply(tag, name, value);
            return this;
        }

        public TagBuilder withString(String name, String val) {
            return withArg(name, val, CompoundTag::putString);
        }

        public TagBuilder withUUID(String name, UUID val) {
            return withArg(name, val, CompoundTag::putUUID);
        }

        public CompoundTag build() {
            return tag;
        }
    }

    /**
     * if the given file does not exist, return an empty list
     * lists all files within that directory, including files inside other files
     * if the given file is not a directory, return itself instead
     * @param file the file to get all children of
     */
    public static List<File> listResources(File file) {
        if (!file.exists()) return List.of();
        if (!file.isDirectory()) return List.of(file);
        List<File> finals = new ArrayList<>();
        List<File> queue = new ArrayList<>();
        queue.add(file);
        while (!queue.isEmpty()) {
            if (queue.getFirst().isDirectory()) {
                String[] childNames = queue.getFirst().list();
                if (childNames != null) for (String childName : childNames) {
                    queue.add(new File(queue.getFirst(), childName));
                }
            } else {
                finals.add(queue.getFirst());
            }
            queue.removeFirst();
        }
        return finals;
    }


    /**
     * @param in the String to check
     * @param openRegex the char that opens the bracket
     * @param closeRegex the char that closes the bracket
     * @return a list of StringSegments that contain the start and end position and the substring inclusive the brackets
     */
    public static List<StringSegment> collectBracketContent(String in, String openRegex, String closeRegex) {
        List<StringSegment> strings = new ArrayList<>();
        Matcher openMatcher = Pattern.compile(openRegex).matcher(in);
        Matcher closeMatcher = Pattern.compile(closeRegex).matcher(in);
        for (int i = 0; i < in.length(); i++) {
            if (openMatcher.find(i) && closeMatcher.find(openMatcher.end())) {
                strings.add(StringSegment.fromString(openMatcher.start(), closeMatcher.end(), in));
            }
        }
        return strings;
    }

}
