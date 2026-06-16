package com.zhuanz.doomsg.common;

import com.zhuanz.doomsg.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * The Crucible Cleave: an instant-kill zone in front of the player. (Phase 1 = instakill + gore
 * particles + SFX. The true HBM-style mesh-slice into molten-cut falling halves is a later pass.)
 */
public final class CrucibleLogic {

    private static final double RADIUS = 3.5D;
    private static final float INSTAKILL = 1_000_000F;

    public static void cleave(ServerPlayer player, InteractionHand hand, ItemStack stack) {
        ServerLevel level = (ServerLevel) player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 center = eye.add(look.scale(RADIUS * 0.6D));
        AABB box = new AABB(center.subtract(RADIUS, RADIUS, RADIUS), center.add(RADIUS, RADIUS, RADIUS));
        DamageSource src = level.damageSources().playerAttack(player);

        List<LivingEntity> victims = level.getEntitiesOfClass(LivingEntity.class, box,
            e -> e != player && e.isAlive() && !e.isSpectator() && !(e instanceof Player)
                 && !MaidCompat.isImmune(e)
                 && e.position().add(0, e.getBbHeight() * 0.5D, 0).distanceToSqr(center) <= RADIUS * RADIUS);

        // Vertical slash plane: normal = the player's horizontal "right" vector.
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        if (right.lengthSqr() < 1.0E-4D) right = new Vec3(1, 0, 0);
        right = right.normalize();

        int killed = 0;
        for (LivingEntity e : victims) {
            Vec3 c = e.position().add(0, e.getBbHeight() * 0.5D, 0);
            e.hurt(src, INSTAKILL);
            if (!e.isAlive() || e.isDeadOrDying()) {
                killed++;
                gore(level, c, e.getBbWidth(), e.getBbHeight());
                final LivingEntity victim = e;
                com.zhuanz.doomsg.network.ModNetwork.CHANNEL.send(
                    net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY.with(() -> victim),
                    new com.zhuanz.doomsg.network.SlicePacket(victim.getId(),
                        (float) right.x, (float) right.y, (float) right.z,
                        (float) c.x, (float) c.y, (float) c.z));
            }
        }

        level.playSound(null, player.blockPosition(), com.zhuanz.doomsg.registry.ModSounds.CRUCIBLE_SWING.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, center.x, center.y, center.z, 1, 0, 0, 0, 0);

        // Spend a charge only if the cleave actually cut something; swap to depleted when exhausted.
        if (killed > 0 && stack.isDamageableItem()) {
            int dv = stack.getDamageValue() + 1;
            if (dv >= stack.getMaxDamage()) {
                player.setItemInHand(hand, new ItemStack(ModItems.CRUCIBLE_DEPLETED.get()));
                // Out-of-energy is a personal feedback cue → only the wielder hears it (the swing
                // SFX above stays a positional world sound).
                player.playNotifySound(com.zhuanz.doomsg.registry.ModSounds.CRUCIBLE_NO_ENERGY.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
            } else {
                stack.setDamageValue(dv);
            }
        }
    }

    private static void gore(ServerLevel level, Vec3 c, float w, float h) {
        double sx = Math.max(0.3D, w * 0.5D);
        double sy = Math.max(0.4D, h * 0.5D);
        level.sendParticles(ParticleTypes.LAVA, c.x, c.y, c.z, 10, sx, sy, sx, 0.0D);
        level.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 24, sx, sy, sx, 0.02D);
        level.sendParticles(Particles.dust("8B0000", 1.4F), c.x, c.y, c.z, 30, sx, sy, sx, 0.05D);
        level.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 12, sx, sy, sx, 0.1D);
    }

    private CrucibleLogic() {}
}
