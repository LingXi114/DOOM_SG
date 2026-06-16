package com.zhuanz.doomsg.command;

import com.electronwill.nightconfig.core.file.FileConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.DoomSG;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * DOOM SG commands. {@code /doom reload} re-reads ONLY this mod's config file
 * ({@code doom_sg-common.toml}) from disk — it does not touch other mods, datapacks, or recipes.
 * (KubeJS recipe edits still need a full vanilla {@code /reload}.)
 */
@Mod.EventBusSubscriber(modid = DoomSG.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DoomCommands {

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        d.register(Commands.literal("doom")
            .then(Commands.literal("reload")
                .requires(s -> s.hasPermission(2))
                .executes(DoomCommands::reload))
            .then(Commands.literal("pvp")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("value", BoolArgumentType.bool())
                    .executes(ctx -> setPvp(ctx, BoolArgumentType.getBool(ctx, "value"))))));
    }

    /** /doom pvp true|false — toggle PvP at runtime and persist it to the config file. */
    private static int setPvp(CommandContext<CommandSourceStack> ctx, boolean value) {
        try {
            Config.PVP_ENABLED.set(value);
            Config.SPEC.save();
            ctx.getSource().sendSuccess(() ->
                Component.literal("[DOOM SG] PVP 已" + (value ? "开启" : "关闭") + "。"), true);
        } catch (Throwable t) {
            ctx.getSource().sendFailure(Component.literal("[DOOM SG] 设置 PVP 失败: " + t.getMessage()));
        }
        return 1;
    }

    private static int reload(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        try {
            if (DoomSG.COMMON_CONFIG != null && DoomSG.COMMON_CONFIG.getConfigData() instanceof FileConfig fc) {
                fc.load();                 // re-read the .toml from disk into the live config object
                Config.SPEC.afterReload();  // clear cached values so .get() returns the new ones
                source.sendSuccess(() -> Component.literal("[DOOM SG] 已重载本模组配置 (doom_sg-common.toml)。"), true);
            } else {
                source.sendFailure(Component.literal("[DOOM SG] 无法访问配置数据，重载失败。"));
            }
        } catch (Throwable t) {
            source.sendFailure(Component.literal("[DOOM SG] 配置重载失败: " + t.getMessage()));
        }
        return 1;
    }

    private DoomCommands() {}
}

