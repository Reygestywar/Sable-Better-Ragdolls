package dev.serinasya.ragdollmodelcompat;

import net.neoforged.fml.loading.LoadingModList;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

public final class Installed {
    public static final boolean YSM = has("yes_steve_model");
    public static final boolean FIGURA = has("figura");
    public static final boolean PLAYER_MODELS = YSM || FIGURA;
    public static final boolean EPIC_FIGHT = has("epicfight");
    public static final boolean EPIC_YSM = has("epicysm");
    public static final boolean IRIS = has("iris");
    public static final boolean EMF = has("entity_model_features");
    public static final boolean EMF_COMPAT = has("mob_ragdoll_emf_compat");
    public static final boolean MOB_RAGDOLLS = atLeast("sable_player_ragdoll", "0.7.0");

    private Installed() {}

    private static boolean has(String mod) {
        return LoadingModList.get().getModFileById(mod) != null;
    }

    private static boolean atLeast(String mod, String version) {
        return has(mod) && new DefaultArtifactVersion(LoadingModList.get().getModFileById(mod).versionString())
                .compareTo(new DefaultArtifactVersion(version)) >= 0;
    }
}
