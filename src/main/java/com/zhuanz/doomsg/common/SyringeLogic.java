package com.zhuanz.doomsg.common;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.registry.ModItems;
import com.zhuanz.doomsg.registry.ModSounds;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;
import java.util.Optional;

/**
 * The Med Syringe's data + injection logic. Storage: a 16-slot potion inventory in NBT
 * ({@code Potions}) where each slot stacks the same potion up to {@code maxStackPerType}, plus a
 * {@code Selected} index. Injection consumes one bottle, applies the potion (Instant Health heals a
 * % of max HP per level; everything else applies the potion's effects), with a short cooldown.
 */
public final class SyringeLogic {

    public static final int SLOTS = 16;
    public static final String POTIONS_KEY = "Potions";
    public static final String SELECTED_KEY = "Selected";

    public static boolean isPotion(ItemStack stack) {
        return !stack.isEmpty()
            && (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION));
    }

    public static ItemStackHandler readHandler(ItemStack syringe) {
        ItemStackHandler h = new ItemStackHandler(SLOTS);
        if (syringe.hasTag() && syringe.getTag().contains(POTIONS_KEY)) {
            h.deserializeNBT(syringe.getTag().getCompound(POTIONS_KEY));
        }
        return h;
    }

    public static void writeHandler(ItemStack syringe, ItemStackHandler h) {
        syringe.getOrCreateTag().put(POTIONS_KEY, h.serializeNBT());
    }

    public static int getSelected(ItemStack syringe) {
        return (syringe.hasTag() && syringe.getTag().contains(SELECTED_KEY)) ? syringe.getTag().getInt(SELECTED_KEY) : 0;
    }

    public static void setSelected(ItemStack syringe, int idx) {
        syringe.getOrCreateTag().putInt(SELECTED_KEY, Math.floorMod(idx, SLOTS));
    }

    /** Loaded (non-empty) slot indices, in order. */
    public static int[] loadedSlots(ItemStackHandler h) {
        int n = 0;
        for (int i = 0; i < h.getSlots(); i++) if (!h.getStackInSlot(i).isEmpty()) n++;
        int[] out = new int[n];
        int k = 0;
        for (int i = 0; i < h.getSlots(); i++) if (!h.getStackInSlot(i).isEmpty()) out[k++] = i;
        return out;
    }

    /** Move the selection to the next/prev LOADED slot (server-side; persists to NBT). */
    public static void cycleSelected(ServerPlayer player, int delta) {
        Optional<ItemStack> opt = CuriosIntegration.getSyringe(player);
        if (opt.isEmpty()) return;
        ItemStack syringe = opt.get();
        ItemStackHandler h = readHandler(syringe);
        int[] loaded = loadedSlots(h);
        if (loaded.length == 0) return;
        int cur = getSelected(syringe);
        // find current position in loaded[]
        int pos = 0;
        for (int i = 0; i < loaded.length; i++) if (loaded[i] == cur) { pos = i; break; }
        pos = Math.floorMod(pos + delta, loaded.length);
        setSelected(syringe, loaded[pos]);
    }

    public static void inject(ServerPlayer player) {
        if (!Config.MOD_ENABLED.get()) return;
        Optional<ItemStack> opt = CuriosIntegration.getSyringe(player);
        if (opt.isEmpty()) { fail(player); return; }
        ItemStack syringe = opt.get();
        Item syringeItem = ModItems.SYRINGE.get();
        if (player.getCooldowns().isOnCooldown(syringeItem)) return;

        ItemStackHandler h = readHandler(syringe);
        int[] loaded = loadedSlots(h);
        if (loaded.length == 0) { fail(player); return; }

        int sel = getSelected(syringe);
        ItemStack potion = h.getStackInSlot(sel);
        if (potion.isEmpty()) {                 // selection points at an empty slot -> use the first loaded one
            sel = loaded[0];
            setSelected(syringe, sel);
            potion = h.getStackInSlot(sel);
        }
        if (potion.isEmpty()) { fail(player); return; }

        applyPotion(player, potion);

        potion.shrink(1);
        h.setStackInSlot(sel, potion.isEmpty() ? ItemStack.EMPTY : potion);
        writeHandler(syringe, h);

        player.getCooldowns().addCooldown(syringeItem, Config.SYRINGE_COOLDOWN.get());
        // Personal action SFX: send only to the user (positional at the player, with normal distance
        // falloff) so other players don't hear someone else's injection. World effects (the splash/
        // lingering AoE buffs) are applied above and need no broadcast sound of their own.
        player.playNotifySound(ModSounds.SYRINGE_INJECT.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
    }

    private static void applyPotion(ServerPlayer caster, ItemStack potion) {
        boolean splash = potion.is(Items.SPLASH_POTION) || potion.is(Items.LINGERING_POTION);
        List<MobEffectInstance> effects = PotionUtils.getMobEffects(potion);
        boolean pvp = Config.PVP_ENABLED.get();

        List<Player> targets;
        if (splash) {
            double r = Config.SYRINGE_AOE_RADIUS.get();
            AABB box = caster.getBoundingBox().inflate(r);
            targets = caster.level().getEntitiesOfClass(Player.class, box,
                p -> p.isAlive() && !p.isSpectator() && p.distanceToSqr(caster) <= r * r);
            if (!targets.contains(caster)) targets.add(caster);
        } else {
            targets = List.of(caster);
        }

        for (Player t : targets) {
            boolean self = t == caster;
            for (MobEffectInstance eff : effects) {
                if (eff.getEffect() == MobEffects.HEAL) {            // Instant Health -> % max HP per level
                    float frac = (float) ((eff.getAmplifier() + 1) * Config.SYRINGE_HEAL_PER_LEVEL.get());
                    t.heal(frac * t.getMaxHealth());
                    continue;
                }
                boolean beneficial = eff.getEffect().isBeneficial();
                if (self || beneficial || pvp) {                    // harmful effects on OTHER players need PvP on
                    t.addEffect(new MobEffectInstance(eff.getEffect(), eff.getDuration(), eff.getAmplifier(),
                        eff.isAmbient(), eff.isVisible(), eff.showIcon()));
                }
            }
        }
    }

    private static void fail(ServerPlayer player) {
        player.playNotifySound(ModSounds.NOT_READY.get(), SoundSource.PLAYERS, 0.7F, 1.0F);
    }

    private SyringeLogic() {}
}
