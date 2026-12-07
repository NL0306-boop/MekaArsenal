package dev.nl0306.mekaarsenal.client;

import dev.nl0306.mekaarsenal.MekaArsenal;
import dev.nl0306.mekaarsenal.content.drone.TurretDroneEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TurretDroneRenderer extends MobRenderer<TurretDroneEntity, TurretDroneModel> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(MekaArsenal.MODID, "textures/entity/turret_drone.png");

    public TurretDroneRenderer(EntityRendererProvider.Context context) {
        super(context, new TurretDroneModel(context.bakeLayer(TurretDroneModel.LAYER)), 0.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(TurretDroneEntity entity) {
        return TEXTURE;
    }
}
