package com.zhuanz.doomsg.network;

import com.zhuanz.doomsg.common.Abilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Client -> Server: the player pressed a cannon-slot key. The server reads whatever item
 * is loaded in that slot and fires the matching ability (keys map to slots, not functions).
 */
public class UseSlotPacket {

    private final int slot;

    public UseSlotPacket(int slot) {
        this.slot = slot;
    }

    public static void encode(UseSlotPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.slot);
    }

    public static UseSlotPacket decode(FriendlyByteBuf buf) {
        return new UseSlotPacket(buf.readVarInt());
    }

    public static void handle(UseSlotPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            Abilities.useSlot(player, msg.slot);
        });
        context.setPacketHandled(true);
    }
}
