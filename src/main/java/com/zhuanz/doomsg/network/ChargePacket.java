package com.zhuanz.doomsg.network;

import com.zhuanz.doomsg.client.ClientCharges;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> Client: charge snapshot for every ability (for the HUD ammo count + reload bar). */
public class ChargePacket {

    private final int[] charges;
    private final long[] snapshot;
    private final int[] max;
    private final int[] recharge;

    public ChargePacket(int[] charges, long[] snapshot, int[] max, int[] recharge) {
        this.charges = charges;
        this.snapshot = snapshot;
        this.max = max;
        this.recharge = recharge;
    }

    public static void encode(ChargePacket m, FriendlyByteBuf b) {
        int n = m.charges.length;
        b.writeVarInt(n);
        for (int i = 0; i < n; i++) {
            b.writeVarInt(m.charges[i]);
            b.writeLong(m.snapshot[i]);
            b.writeVarInt(m.max[i]);
            b.writeVarInt(m.recharge[i]);
        }
    }

    public static ChargePacket decode(FriendlyByteBuf b) {
        int n = b.readVarInt();
        int[] c = new int[n];
        long[] s = new long[n];
        int[] mx = new int[n];
        int[] r = new int[n];
        for (int i = 0; i < n; i++) {
            c[i] = b.readVarInt();
            s[i] = b.readLong();
            mx[i] = b.readVarInt();
            r[i] = b.readVarInt();
        }
        return new ChargePacket(c, s, mx, r);
    }

    public static void handle(ChargePacket m, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientCharges.set(m.charges, m.snapshot, m.max, m.recharge)));
        c.setPacketHandled(true);
    }
}
