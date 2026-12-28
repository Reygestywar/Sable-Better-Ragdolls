package dev.serinasya.ragdollmodelcompat;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class MixinSelector implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        return switch (mixin.substring(mixin.lastIndexOf('.') + 1)) {
            case "RagdollPartRendererMixin", "PlayerRendererProbeMixin", "NameTagSuppressMixin", "SableRenderPlayerMixin",
                    "EntityVehicleMixin", "PlayerModelLimbMixin", "LevelRendererMixin" -> Installed.PLAYER_MODELS;
            case "FiguraTickMixin" -> Installed.FIGURA;
            case "IrisShadowMixin" -> Installed.IRIS;
            case "EpicFightMotionMixin", "EpicFightLookMixin" -> Installed.PLAYER_MODELS && Installed.EPIC_FIGHT;
            case "EntityTextureMixin", "MushroomLayerMixin", "WolfCollarLayerMixin" -> Installed.EMF && !Installed.EMF_COMPAT;
            default -> true;
        };
    }

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> mine, Set<String> others) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}

    @Override
    public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
