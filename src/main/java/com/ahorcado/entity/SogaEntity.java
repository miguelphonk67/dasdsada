package com.ahorcado.entity;

import com.ahorcado.game.GameManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Soga provisional (palo negro hasta el cielo). Clic derecho = unirse al equipo vinculado; agachado = salir. */
public class SogaEntity extends StationEntity {
    public SogaEntity(EntityType<? extends SogaEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (hand != InteractionHand.MAIN_HAND || !(player instanceof ServerPlayer sp)) return InteractionResult.PASS;
        GameManager.I.interactRope(sp, getTeamName());
        return InteractionResult.CONSUME;
    }
}
