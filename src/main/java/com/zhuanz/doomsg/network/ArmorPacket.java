package com.zhuanz.doomsg.network;

import com.zhuanz.doomsg.client.ClientArmor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> Client: the player's current custom-armor value and its cap (for the HUD bar). */
public class ArmorPacket {

    private final float armor;
    private final float max;

    public ArmorPacket(float armor, float max) {
        this.armor = armor;
        this.max = max;
    }

    public static void encode(ArmorPacket m, FriendlyByteBuf b) {
        b.writeFloat(m.armor);
        b.writeFloat(m.max);
    }

    public static ArmorPacket decode(FriendlyByteBuf b) {
        return new ArmorPacket(b.readFloat(), b.readFloat());
    }

    public static void handle(ArmorPacket m, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientArmor.set(m.armor, m.max)));
        c.setPacketHandled(true);
    }
}
