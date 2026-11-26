package net.barribob.parkour.mixin;

import kotlin.Pair;
import net.barribob.parkour.Parkour;
import net.barribob.parkour.ai.AIInjector;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mixin(MobEntity.class)
public class AIManipulationMixin {
    private static final Logger LOGGER = LoggerFactory.getLogger(Parkour.MODID);

    @Shadow
    @Final
    protected GoalSelector goalSelector;

    @Inject(at = @At(value = "RETURN"), method = "<init>")
    private void goal(CallbackInfo info) {
        MobEntity entity = (MobEntity) (Object) this;
        if (entity.getWorld() != null && !entity.getWorld().isClient) {
            String mobId = EntityType.getId(entity.getType()).toString();
            AIInjector aiInjector = Parkour.INSTANCE.getAiInjector();

            if (aiInjector.getInjections().containsKey(mobId)) {
                aiInjector.getInjections().get(mobId).forEach((generator) -> {
                    Pair<Integer, Goal> pair = generator.invoke(entity);
                    if (pair.component2() != null) {
                        this.goalSelector.add(pair.component1(), pair.component2());
                    } else {
                        LOGGER.error("AI to be injected for {} was null", mobId);
                    }
                });
            }
        }
    }
}
