package insane96mcp.progressivebosses.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import insane96mcp.progressivebosses.setup.PBEntities;
import net.minecraft.advancements.critereon.EntityTypePredicate;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The Progressive Bosses' Wither replaces the vanilla one, so predicates checking for a vanilla Wither
 * (e.g. the "Monsters Hunted", "Monster Hunter" and "Withering Heights" advancements) also match it.
 */
@Mixin(EntityTypePredicate.class)
public abstract class EntityTypePredicateMixin {

	@Shadow @Final private HolderSet<EntityType<?>> types;

	@ModifyReturnValue(method = "matches", at = @At("RETURN"))
	private boolean progressivebosses$matchPBWitherAsWither(boolean original, EntityType<?> type) {
		if (original || type != PBEntities.WITHER.get())
			return original;
		return EntityType.WITHER.is(this.types);
	}
}
