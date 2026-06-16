package com.zhuanz.doomsg.compat.jade;

import com.zhuanz.doomsg.DoomSG;
import com.zhuanz.doomsg.common.DoomArmor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Jade integration (soft dep). Looking at another player shows their DOOM SG shield (custom armor)
 * value in the Jade box. The shield is server-only state ({@link DoomArmor} in the player's
 * persistentData, synced normally only to its owner), so the server-data provider reads it
 * server-side and Jade ferries it to the looking client. {@code @WailaPlugin("jade")} makes this
 * class load ONLY when Jade is present — a clean no-op otherwise.
 *
 * <p>Compiled against Jade 11.13.2 API; not runtime-verified in this environment.
 */
@WailaPlugin("jade")
public class JadePlugin implements IWailaPlugin {

    private static final ResourceLocation UID = new ResourceLocation(DoomSG.MODID, "doom_armor");
    private static final String KEY = "doom_armor";
    private static final String KEY_MAX = "doom_armor_max";

    @Override
    public void register(IWailaCommonRegistration reg) {
        reg.registerEntityDataProvider(ArmorServer.INSTANCE, Player.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration reg) {
        reg.registerEntityComponent(ArmorClient.INSTANCE, Player.class);
    }

    /** Server side: read the looked-at player's shield and pack it into the tooltip NBT. */
    enum ArmorServer implements IServerDataProvider<EntityAccessor> {
        INSTANCE;

        @Override
        public void appendServerData(CompoundTag data, EntityAccessor accessor) {
            if (accessor.getEntity() instanceof Player p) {
                data.putFloat(KEY, DoomArmor.get(p));
                data.putFloat(KEY_MAX, DoomArmor.maxArmor(p));
            }
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }

    /** Client side: render the shield line from the server-packed NBT. */
    enum ArmorClient implements IEntityComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (data == null || !data.contains(KEY)) return;
            float armor = data.getFloat(KEY);
            if (armor <= 0.0F) return; // only show when the player actually has shield
            float max = data.getFloat(KEY_MAX);
            tooltip.add(Component.translatable("tooltip.doom_sg.jade_armor",
                String.format("%.1f", armor), String.format("%.1f", max)));
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }
}
