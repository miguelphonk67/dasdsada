package com.ahorcado.client;

import com.ahorcado.entity.SogaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SogaRenderer extends GeoEntityRenderer<SogaEntity> {
    public SogaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new SimpleModel<>("soga"));
    }
}
