package com.ahorcado.game;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/ahorcado-common.toml: mute del dibujante (cambia el comando si cambias de mod de voicechat). */
public final class CommonConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue MUTE_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<String> MUTE_COMMAND, UNMUTE_COMMAND;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("mute_dibujante");
        MUTE_ENABLED = b.comment("El dibujante va muteado mientras dibuja").define("activado", true);
        MUTE_COMMAND = b.comment("Comando (sin /) que se ejecuta al volverse dibujante. %player% = nombre del jugador")
                .define("comando_mute", "mute %player%");
        UNMUTE_COMMAND = b.comment("Comando (sin /) que se ejecuta al dejar de ser dibujante o al terminar la partida")
                .define("comando_unmute", "unmute %player%");
        b.pop();
        SPEC = b.build();
    }

    private CommonConfig() {}
}
