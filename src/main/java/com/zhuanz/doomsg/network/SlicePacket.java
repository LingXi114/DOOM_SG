package com.zhuanz.doomsg.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> Client: a mob was sliced by the Crucible; rebuild it into falling molten-cut halves. */
public class SlicePacket {

    private final int entityId;
    private final float nx, ny, nz, px, py, pz;

    public SlicePacket(int entityId, float nx, float ny, float nz, float px, float py, float pz) {
        this.entityId = entityId;
        this.nx = nx; this.ny = ny; this.nz = nz;
        this.px = px; this.py = py; this.pz = pz;
    }

    public static void encode(SlicePacket m, FriendlyByteBuf b) {
        b.writeVarInt(m.entityId);
        b.writeFloat(m.nx); b.writeFloat(m.ny); b.writeFloat(m.nz);
        b.writeFloat(m.px); b.writeFloat(m.py); b.writeFloat(m.pz);
    }

    public static SlicePacket decode(FriendlyByteBuf b) {
        return new SlicePacket(b.readVarInt(), b.readFloat(), b.readFloat(), b.readFloat(),
            b.readFloat(), b.readFloat(), b.readFloat());
    }

    public static void handle(SlicePacket m, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
            com.zhuanz.doomsg.client.slice.MeshSlicer.onSlicePacket(m.entityId, m.nx, m.ny, m.nz, m.px, m.py, m.pz)));
        c.setPacketHandled(true);
    }
}
