package dev.serinasya.ragdollmodelcompat;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class CommonConfig {
    public static final ModConfigSpec SPEC;
    public static final int NO_LIMIT = 200;
    public static final ModConfigSpec.BooleanValue DOMINO;
    public static final ModConfigSpec.IntValue MAX_MOBS;
    public static final ModConfigSpec.BooleanValue SMOOTH_CROWDS;
    public static final ModConfigSpec.DoubleValue LAUNCH_MILLIS;
    public static final ModConfigSpec.IntValue PIECES_PER_MOB;
    public static final ModConfigSpec.DoubleValue COLLIDE_MILLIS;
    public static final ModConfigSpec.DoubleValue CALM_MILLIS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        DOMINO = b.comment("Thrown mobs and players knock over the mobs they hit.")
                .define("dominoEffect", true);
        MAX_MOBS = b.comment("How many mobs can be ragdolls at the same time, dead ones included. 200 = no limit, 0 = only players.")
                .defineInRange("maxRagdolledMobs", NO_LIMIT, 0, NO_LIMIT);

        b.push("crowds");
        SMOOTH_CROWDS = b.comment("Keeps the game smooth when many mobs are ragdolled at once.")
                .define("smoothCrowds", true);
        LAUNCH_MILLIS = b.comment("Milliseconds per tick for new ragdolls. The rest of a big hit follows in the next ticks.")
                .defineInRange("launchMillisPerTick", 8.0, 1.0, 50.0);
        PIECES_PER_MOB = b.comment("How many ragdoll pieces a single mob can bump into at once.")
                .defineInRange("collidingPiecesPerMob", 4, 1, 64);
        COLLIDE_MILLIS = b.comment("Milliseconds per tick for mobs bumping into ragdolls. After that they walk through them until the next tick.")
                .defineInRange("collisionMillisPerTick", 6.0, 0.0, 50.0);
        CALM_MILLIS = b.comment("Mobs fall one after another while the average server tick is longer than this. 1000 turns it off.")
                .defineInRange("takeTurnsAboveTickMillis", 45.0, 5.0, 1000.0);
        b.pop();
        SPEC = b.build();
    }

    private CommonConfig() {}

    public static boolean smooth() {
        return SPEC.isLoaded() && SMOOTH_CROWDS.get();
    }
}
