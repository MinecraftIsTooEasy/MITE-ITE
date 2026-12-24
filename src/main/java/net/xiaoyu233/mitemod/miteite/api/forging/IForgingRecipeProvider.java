package net.xiaoyu233.mitemod.miteite.api.forging;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

@FunctionalInterface
public interface IForgingRecipeProvider {

    @Nullable
    IForgingRecipe findRecipe(@Nonnull ForgingContext context);

    @Nonnull
    default List<IForgingRecipe> getRecipes() {
        return Collections.emptyList();
    }
}
