package dev.serinasya.ragdollmodelcompat;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.BooleanValue YSM;
    public static final ModConfigSpec.BooleanValue FIGURA;
    public static final ModConfigSpec.BooleanValue KEEP_VANILLA_IN_FIRST_PERSON;
    public static final ModConfigSpec.BooleanValue STANDING_POSE;
    public static final ModConfigSpec.BooleanValue LIMB_POSE;
    public static final ModConfigSpec.BooleanValue SHADOWS;
    public static final ModConfigSpec.IntValue PROBE_INTERVAL_TICKS;
    public static final ModConfigSpec.DoubleValue Y_OFFSET;
    public static final ModConfigSpec.DoubleValue SCALE;
    public static final ModConfigSpec.BooleanValue DEBUG_LOG;
    public static final ModConfigSpec.BooleanValue MOB_MODELS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("general");
        ENABLED = b.comment("Turns everything this mod changes about the look of ragdolls on or off.")
                .define("enabled", true);
        DEBUG_LOG = b.comment("Writes details about players and mobs to the log. Only needed for bug reports.")
                .define("debugLog", false);
        b.pop();

        b.push("players");
        YSM = b.comment("Ragdolled players keep their Yes Steve Model character. Does nothing without that mod.")
                .define("yesSteveModel", true);
        FIGURA = b.comment("Ragdolled players keep their Figura avatar. Does nothing without that mod.")
                .define("figura", true);
        KEEP_VANILLA_IN_FIRST_PERSON = b.comment("Show the vanilla body while you are ragdolled in first person.",
                        "Turning this off can put the camera inside the head of your model.")
                .define("keepVanillaInFirstPerson", true);
        STANDING_POSE = b.comment("Draw the model standing instead of sitting while it is ragdolled.")
                .define("standingPose", true);
        LIMB_POSE = b.comment("Head, arms and legs of the model follow the ragdoll.")
                .define("limbPose", true);
        SHADOWS = b.comment("Ragdolled players cast a shadow with Iris shaders. Costs some FPS while somebody is ragdolled.")
                .define("shaderShadows", false);
        PROBE_INTERVAL_TICKS = b.comment("How often a player is checked for a changed Yes Steve Model character, in ticks.")
                .defineInRange("probeIntervalTicks", 100, 20, 1200);
        Y_OFFSET = b.comment("Moves the model up or down, in blocks.")
                .defineInRange("yOffset", 0.0, -2.0, 2.0);
        SCALE = b.comment("Size of the model.")
                .defineInRange("scale", 1.0, 0.1, 3.0);
        b.pop();

        b.push("mobs");
        MOB_MODELS = b.comment("Fixes ragdolled mobs with Fresh Animations and other packs that change mob models. Does nothing without Entity Model Features.")
                .define("fixMobModels", true);
        b.pop();
        SPEC = b.build();
    }

    private ClientConfig() {}
}
