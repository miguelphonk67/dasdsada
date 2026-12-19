package com.ahorcado.client;

import com.ahorcado.entity.MaquinaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MaquinaRenderer extends GeoEntityRenderer<MaquinaEntity> {
    public MaquinaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new SimpleModel<>("maquinadeescribir"));
    }
}
