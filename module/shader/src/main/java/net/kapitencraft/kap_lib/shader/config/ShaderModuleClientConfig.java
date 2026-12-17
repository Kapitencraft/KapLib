package net.kapitencraft.kap_lib.shader.config;

import net.kapitencraft.kap_lib.core.client.chroma.ChromaOrigin;
import net.kapitencraft.kap_lib.core.client.chroma.ChromaType;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ShaderModuleClientConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {

        BUILDER.comment("data to determine how chroma text should be rendered").push("chroma");
        CHROMA_SPEED = BUILDER
                .comment("the speed of chroma")
                .defineInRange("speed", 4., 1., 50.);
        CHROMA_TYPE = BUILDER.comment("the type of chroma ")
                .defineEnum("type", ChromaType.LINEAR);
        CHROMA_SPACING = BUILDER.comment("how wide each color should be rendered\nwith large values = less spread")
                .defineInRange("spacing", 2., 0.5, 5.);
        CHROMA_ORIGIN = BUILDER.comment("where the origin of the chroma (e.g. it's rotation and animation direction) should be")
                .defineEnum("origin", ChromaOrigin.BOTTOM_RIGHT);
        BUILDER.pop();
        if (!FMLEnvironment.production) {
            BUILDER.push("gallery");
            BUILDER.push("singularity");
            SINGULARITY_SCALE = BUILDER.translation("kap_lib_shader.configuration.singularity.scale")
                    .defineInRange("scale", 1.0, 0.25, 4.0);
            SINGULARITY_RATE = BUILDER.translation("kap_lib_shader.configuration.singularity.rate")
                    .defineInRange("rate", 1.0, -3.0, 3.0);
            SINGULARITY_LENSING = BUILDER.translation("kap_lib_shader.configuration.singularity.lensing")
                    .defineInRange("lensing", 1.0, 0.0, 3.0);
            SINGULARITY_DISKTILT = BUILDER.translation("kap_lib_shader.configuration.singularity.diskTilt")
                    .defineInRange("diskTilt", 0.32, 0.08, 1.0);
            BUILDER.pop();
            BUILDER.push("tesla");
            TESLA_SCALE = BUILDER.translation("kap_lib_shader.configuration.tesla.scale")
                    .defineInRange("scale", 1.0, 0.25, 4.0);
            TESLA_RATE = BUILDER.translation("kap_lib_shader.configuration.tesla.rate")
                    .defineInRange("rate", 1.0, -3.0, 3.0);
            TESLA_BRANCHES = BUILDER.translation("kap_lib_shader.configuration.tesla.branches")
                    .defineInRange("branches", 4, 1, 8);
            TESLA_SPREAD = BUILDER.translation("kap_lib_shader.configuration.tesla.spread")
                    .defineInRange("spread", 0.65, 0.0, 1.5);
            BUILDER.pop();
            BUILDER.push("kaleidoscope");
            KALEIDOSCOPE_SCALE = BUILDER.translation("kap_lib_shader.configuration.kaleidoscope.scale")
                    .defineInRange("scale", 1.0, 0.25, 4.0);
            KALEIDOSCOPE_RATE = BUILDER.translation("kap_lib_shader.configuration.kaleidoscope.rate")
                    .defineInRange("rate", 1.0, -3.0, 3.0);
            KALEIDOSCOPE_FACETS = BUILDER.translation("kap_lib_shader.configuration.kaleidoscope.facets")
                    .defineInRange("facets", 7, 3, 16);
            KALEIDOSCOPE_TWIST = BUILDER.translation("kap_lib_shader.configuration.kaleidoscope.twist")
                    .defineInRange("twist", 1.2, -4.0, 4.0);
            BUILDER.pop();
            BUILDER.push("crystal");
            CRYSTAL_SCALE = BUILDER.translation("kap_lib_shader.configuration.crystal.scale")
                    .defineInRange("scale", 1.0, 0.25, 4.0);
            CRYSTAL_RATE = BUILDER.translation("kap_lib_shader.configuration.crystal.rate")
                    .defineInRange("rate", 1.0, -3.0, 3.0);
            CRYSTAL_REFRACTION = BUILDER.translation("kap_lib_shader.configuration.crystal.refraction")
                    .defineInRange("refraction", 0.72, 0.2, 1.0);
            CRYSTAL_THICKNESS = BUILDER.translation("kap_lib_shader.configuration.crystal.thickness")
                    .defineInRange("thickness", 0.18, 0.03, 0.5);
            BUILDER.pop();
            BUILDER.push("watcher");
            WATCHER_SCALE = BUILDER.translation("kap_lib_shader.configuration.watcher.scale")
                    .defineInRange("scale", 1.0, 0.25, 4.0);
            WATCHER_RATE = BUILDER.translation("kap_lib_shader.configuration.watcher.rate")
                    .defineInRange("rate", 1.0, -3.0, 3.0);
            WATCHER_PUPIL = BUILDER.translation("kap_lib_shader.configuration.watcher.pupil")
                    .defineInRange("pupil", 0.32, 0.08, 0.7);
            WATCHER_GAZE = BUILDER.translation("kap_lib_shader.configuration.watcher.gaze")
                    .defineInRange("gaze", 0.65, 0.0, 1.0);
            BUILDER.pop();
            EDGE_WIDTH = BUILDER.defineInRange("edgeWidth", 1.25, 0.0, 4.0);
            FACE_SHADING = BUILDER.defineInRange("faceShading", 0.55, 0.0, 1.0);
            SELECTION_OUTLINE = BUILDER.define("selectionOutline", true);
            FILTER_PATTERNS = BUILDER.define("filterPatterns", true);
            CROSS_CONNECT = BUILDER.comment("Join matching patterns across different palettes.")
                    .define("crossConnect", true);
            BLEND_COLORS = BUILDER.comment("Mix colors across connected palettes.")
                    .define("blendColors", true);
            SPEED = BUILDER.comment("Gallery animation speed. Zero freezes the effect.")
                    .defineInRange("animationSpeed", 1.0, 0.0, 4.0);
            DEFORMATION = BUILDER.comment("Vertex displacement of the moving gallery blocks.")
                    .defineInRange("deformation", 1.0, 0.0, 1.5);
            BUILDER.pop();
        }
    }

    private static final ModConfigSpec.DoubleValue CHROMA_SPEED;
    private static final ModConfigSpec.EnumValue<ChromaType> CHROMA_TYPE;
    private static final ModConfigSpec.DoubleValue CHROMA_SPACING;
    private static final ModConfigSpec.EnumValue<ChromaOrigin> CHROMA_ORIGIN;

    // only present in development, null in production
    /**
     * whether matching patterns connect across different palettes
     */
    public static ModConfigSpec.BooleanValue CROSS_CONNECT;
    /**
     * whether connected palettes mix their colors
     */
    public static ModConfigSpec.BooleanValue BLEND_COLORS;
    /**
     * animation speed of the gallery. zero freezes it
     */
    public static ModConfigSpec.DoubleValue SPEED;
    /**
     * strength of the vertex displacement
     */
    public static ModConfigSpec.DoubleValue DEFORMATION;
    /**
     * width of the block edges in pixels. zero hides them
     */
    public static ModConfigSpec.DoubleValue EDGE_WIDTH;
    /**
     * strength of the directional face shading
     */
    public static ModConfigSpec.DoubleValue FACE_SHADING;
    /**
     * whether shader blocks show the selection outline
     */
    public static ModConfigSpec.BooleanValue SELECTION_OUTLINE;
    /**
     * whether distant patterns are smoothed
     */
    public static ModConfigSpec.BooleanValue FILTER_PATTERNS;
    /**
     * pattern scale. higher values fit more detail into each block
     */
    public static ModConfigSpec.DoubleValue SINGULARITY_SCALE;
    /**
     * playback rate. negative values reverse the animation
     */
    public static ModConfigSpec.DoubleValue SINGULARITY_RATE;
    /**
     * how far the core bends the light around it
     */
    public static ModConfigSpec.DoubleValue SINGULARITY_LENSING;
    /**
     * apparent opening of the spinning disk
     */
    public static ModConfigSpec.DoubleValue SINGULARITY_DISKTILT;
    /**
     * pattern scale. higher values fit more detail into each block
     */
    public static ModConfigSpec.DoubleValue TESLA_SCALE;
    /**
     * playback rate. negative values reverse the animation
     */
    public static ModConfigSpec.DoubleValue TESLA_RATE;
    /**
     * amount of bolts
     */
    public static ModConfigSpec.IntValue TESLA_BRANCHES;
    /**
     * how far the bolts wander from their paths
     */
    public static ModConfigSpec.DoubleValue TESLA_SPREAD;
    /**
     * pattern scale. higher values fit more detail into each block
     */
    public static ModConfigSpec.DoubleValue KALEIDOSCOPE_SCALE;
    /**
     * playback rate. negative values reverse the animation
     */
    public static ModConfigSpec.DoubleValue KALEIDOSCOPE_RATE;
    /**
     * amount of mirrored segments
     */
    public static ModConfigSpec.IntValue KALEIDOSCOPE_FACETS;
    /**
     * how much the tunnel twists with depth
     */
    public static ModConfigSpec.DoubleValue KALEIDOSCOPE_TWIST;
    /**
     * pattern scale. higher values fit more detail into each block
     */
    public static ModConfigSpec.DoubleValue CRYSTAL_SCALE;
    /**
     * playback rate. negative values reverse the animation
     */
    public static ModConfigSpec.DoubleValue CRYSTAL_RATE;
    /**
     * refraction ratio used when entering the crystal
     */
    public static ModConfigSpec.DoubleValue CRYSTAL_REFRACTION;
    /**
     * thickness of the crystal shells
     */
    public static ModConfigSpec.DoubleValue CRYSTAL_THICKNESS;
    /**
     * pattern scale. higher values fit more detail into each block
     */
    public static ModConfigSpec.DoubleValue WATCHER_SCALE;
    /**
     * playback rate. negative values reverse the animation
     */
    public static ModConfigSpec.DoubleValue WATCHER_RATE;
    /**
     * size of the pupil
     */
    public static ModConfigSpec.DoubleValue WATCHER_PUPIL;
    /**
     * how far the eye looks around
     */
    public static ModConfigSpec.DoubleValue WATCHER_GAZE;

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static ChromaType getChromaType() {
        return CHROMA_TYPE.get();
    }

    public static float getChromaSpeed() {
        return (float) (double) CHROMA_SPEED.get();
    }

    public static float getChromaSpacing() {
        return (float) (double) CHROMA_SPACING.get();
    }

    public static ChromaOrigin getChromaOrigin() {
        return CHROMA_ORIGIN.get();
    }
}
