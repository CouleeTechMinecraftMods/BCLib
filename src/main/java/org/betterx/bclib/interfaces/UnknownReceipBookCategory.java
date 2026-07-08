package org.betterx.bclib.interfaces;

import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;

/**
 * Marker for BCLib recipe types that have no dedicated recipe book tab.
 * <p>
 * Since MC 26.2 the recipe book category is provided server-side via
 * {@link net.minecraft.world.item.crafting.Recipe#recipeBookCategory()} and sent to the
 * client in the recipe display entry, so no client mixin is needed anymore.
 * <p>
 * Note: because this interface does not extend {@code Recipe}, this default method does not
 * satisfy the abstract {@code Recipe#recipeBookCategory()} — implementing recipe classes must
 * declare their own override returning a valid vanilla {@link RecipeBookCategory}.
 */
public interface UnknownReceipBookCategory {
    default RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }
}
