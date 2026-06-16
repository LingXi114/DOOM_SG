package com.zhuanz.doomsg.network;

import com.zhuanz.doomsg.common.Abilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> Server: the player pressed an ability key. */
public class UseAbilityPacket {

    private final int ability;

    public UseAbilityPacket(Abilities.Type type) {
        this.ability = type.ordinal();
    }

    private UseAbilityPacket(int ability) {
        this.ability = ability;
    }

    public static void encode(UseAbilityPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.ability);
    }

    public static UseAbilityPacket decode(FriendlyByteBuf buf) {
        return new UseAbilityPacket(buf.readVarInt());
    }

    public static void handle(UseAbilityPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            Abilities.Type[] values = Abilities.Type.values();
            if (msg.ability >= 0 && msg.ability < values.length) {
                Abilities.use(player, values[msg.ability]);
            }
        });
        context.setPacketHandled(true);
    }
}
