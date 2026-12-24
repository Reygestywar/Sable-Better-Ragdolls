package dev.serinasya.ragdollmodelcompat;

import net.neoforged.fml.loading.LoadingModList;

public final class Installed {
    public static final boolean YSM = has("yes_steve_model");
    public static final boolean FIGURA = has("figura");
    public static final boolean PLAYER_MODELS = YSM || FIGURA;
    public static final boolean EPIC_FIGHT = has("epicfight");
    public static final boolean EPIC_YSM = has("epicysm");
    public static final boolean EMF = has("entity_model_features");

    private Installed() {}

    private static boolean has(String mod) {
        return LoadingModList.get().getModFileById(mod) != null;
    }
}
