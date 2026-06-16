package com.zhuanz.doomsg.registry;

import com.zhuanz.doomsg.DoomSG;
import com.zhuanz.doomsg.recipe.CannonUpgradeRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipes {

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, DoomSG.MODID);

    public static final RegistryObject<RecipeSerializer<CannonUpgradeRecipe>> CANNON_UPGRADE =
        SERIALIZERS.register("cannon_upgrade", CannonUpgradeRecipe.Serializer::new);

    private ModRecipes() {}
}
