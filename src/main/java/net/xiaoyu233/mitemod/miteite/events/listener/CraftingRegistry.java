package net.xiaoyu233.mitemod.miteite.events.listener;

import moddedmite.rustedironcore.api.event.events.CraftingRecipeRegisterEvent;
import net.minecraft.Item;
import net.minecraft.ItemArmor;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.xiaoyu233.mitemod.miteite.block.MITEITEBlockRegistryInit;
import net.xiaoyu233.mitemod.miteite.item.MITEITEItemRegistryInit;

import java.util.function.Consumer;

public class CraftingRegistry implements Consumer<CraftingRecipeRegisterEvent> {
    @Override
    public void accept(CraftingRecipeRegisterEvent event) {
        MITEITEItemRegistryInit.registerRecipes(event);
        MITEITEBlockRegistryInit.registerRecipes(event);
        registerRemoveRecipes(event);
        registerModifiedRecipes(event);
    }

    private static void registerRemoveRecipes(CraftingRecipeRegisterEvent event) {
        event.getVanilla().removeIf(recipe -> {
            ItemStack result = recipe.getRecipeOutput();
            if (result == null) return false;
            if (result.getItem() instanceof ItemArmor armor) {
                if (armor.isChainMail()) return false;
                if (result.hasMaterial(Material.adamantium)) return true;
                if (result.hasMaterial(Material.mithril)) return true;
            }
            if (result.equals(new ItemStack(Item.appleGold, 1, 0))) {
                return true;
            }
            return false;
        });
        removeEmeraldRecipes(event);
    }
    
    private static void removeEmeraldRecipes(CraftingRecipeRegisterEvent event) {
        event.getVanilla().removeIf(recipe -> {
            ItemStack result = recipe.getRecipeOutput();
            if (result == null) return false;
            if (result.getItem() == Item.emerald) {
                return true;
            }
            if (result.getItem() == Item.shardEmerald) {
                return true;
            }
            return false;
        });
    }
    
    private static void registerModifiedRecipes(CraftingRecipeRegisterEvent event) {
        event.registerShapedRecipe(new ItemStack(Item.emerald),
                true,
                "SS",
                "SS",
                'S', Item.shardEmerald);
        event.registerShapelessRecipe(new ItemStack(Item.shardEmerald, 4), true, Item.emerald);

        event.registerShapedRecipe(new ItemStack(Item.appleGold, 1, 0), true,
                "###",
                "IXI",
                "###",
                '#', Item.goldNugget,
                'I', Item.ingotGold,
                'X', Item.appleRed);
        
        event.registerShapedRecipe(new ItemStack(Item.helmetAdamantium),true,
                "AHA",
                "A A",
                'A', Item.ingotAdamantium,
                'H', Item.helmetAncientMetal).extendsNBT();
        event.registerShapedRecipe(new ItemStack(Item.plateAdamantium),true,
                "A A",
                "APA",
                "AAA",
                'A', Item.ingotAdamantium,
                'P', Item.plateAncientMetal).extendsNBT();
        event.registerShapedRecipe(new ItemStack(Item.legsAdamantium),true,
                "ALA",
                "A A",
                "A A",
                'A', Item.ingotAdamantium,
                'L', Item.legsAncientMetal).extendsNBT();
        event.registerShapedRecipe(new ItemStack(Item.bootsAdamantium),true,
                "B A",
                "A A",
                'A', Item.ingotAdamantium,
                'B', Item.bootsAncientMetal).extendsNBT();
        
        
        //Iron -> Mithril
        event.registerShapedRecipe(new ItemStack(Item.helmetMithril),true,
                "AAA",
                "AHA",
                'A', Item.ingotMithril,
                'H', Item.helmetIron).extendsNBT();
        event.registerShapedRecipe(new ItemStack(Item.plateMithril),true,
                "APA",
                "AAA",
                "AAA",
                'A', Item.ingotMithril,
                'P', Item.plateIron).extendsNBT();
        event.registerShapedRecipe(new ItemStack(Item.legsMithril),true,
                "AAA",
                "ALA",
                "A A",
                'A', Item.ingotMithril,
                'L', Item.legsIron).extendsNBT();
        event.registerShapedRecipe(new ItemStack(Item.bootsMithril),true,
                "ABA",
                "A A",
                'A', Item.ingotMithril,
                'B', Item.bootsIron).extendsNBT();
    }
}
