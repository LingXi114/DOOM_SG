package com.zhuanz.doomsg.network;

import com.zhuanz.doomsg.DoomSG;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {

    private static final String PROTOCOL = "1";
    public static SimpleChannel CHANNEL;

    @SuppressWarnings("deprecation")
    public static void register() {
        CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DoomSG.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

        int id = 0;
        CHANNEL.registerMessage(id++, UseAbilityPacket.class,
            UseAbilityPacket::encode, UseAbilityPacket::decode, UseAbilityPacket::handle);
        CHANNEL.registerMessage(id++, ChargePacket.class,
            ChargePacket::encode, ChargePacket::decode, ChargePacket::handle);
        CHANNEL.registerMessage(id++, UseSlotPacket.class,
            UseSlotPacket::encode, UseSlotPacket::decode, UseSlotPacket::handle);
        CHANNEL.registerMessage(id++, ArmorPacket.class,
            ArmorPacket::encode, ArmorPacket::decode, ArmorPacket::handle);
        CHANNEL.registerMessage(id++, SlicePacket.class,
            SlicePacket::encode, SlicePacket::decode, SlicePacket::handle);
        CHANNEL.registerMessage(id++, SyringeSelectPacket.class,
            SyringeSelectPacket::encode, SyringeSelectPacket::decode, SyringeSelectPacket::handle);
        CHANNEL.registerMessage(id++, SyringeInjectPacket.class,
            SyringeInjectPacket::encode, SyringeInjectPacket::decode, SyringeInjectPacket::handle);
    }

    private ModNetwork() {}
}
