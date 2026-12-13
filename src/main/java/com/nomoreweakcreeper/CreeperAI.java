package com.nomoreweakcreeper;

import com.nomoreweakcreeper.mixin.MobAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

public final class CreeperAI {
    private static final ResourceLocation RANGE_ID = NoMoreWeakCreeper.id("follow_range");
    private static final ResourceLocation CHASE_ID = NoMoreWeakCreeper.id("chase_speed");

    static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Creeper creeper)) return;
        AttributeInstance range = creeper.getAttribute(Attributes.FOLLOW_RANGE);
        if (range != null) range.addOrUpdateTransientModifier(new AttributeModifier(RANGE_ID,
                Math.max(0, Config.FOLLOW_RANGE.get() - range.getBaseValue()), AttributeModifier.Operation.ADD_VALUE));
        creeper.getNavigation().setMaxVisitedNodesMultiplier(2.0F);
        int memory = Config.MEMORY_SECONDS.get() * 20;
        var targets = ((MobAccessor) creeper).nmwc$targetSelector();
        targets.addGoal(1, new NearestAttackableTargetGoal<>(creeper, Player.class, 5, true, false, null)
                .setUnseenMemoryTicks(memory));
        double sense = Config.SENSE_RANGE.get();
        if (sense > 0) targets.addGoal(1, new NearestAttackableTargetGoal<>(creeper, Player.class, 5, false, false,
                target -> creeper.distanceToSqr(target) <= sense * sense));
    }

    static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Creeper creeper) || creeper.level().isClientSide()
                || creeper.tickCount % 10 != 0) return;
        AttributeInstance speed = creeper.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        boolean chasing = creeper.getTarget() != null;
        if (chasing && !speed.hasModifier(CHASE_ID)) {
            speed.addTransientModifier(new AttributeModifier(CHASE_ID, Config.CHASE_SPEED.get(),
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        } else if (!chasing) speed.removeModifier(CHASE_ID);
    }
    private CreeperAI() {}
}
