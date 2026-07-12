package aeternum.mobs;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;
import java.util.Optional;

public class WalkToLocationGoal extends Goal {
    protected final PathfinderMob mob;
    protected double targetX;
    protected double targetY;
    protected double targetZ;
    protected final double speedModifier;
    protected int interval;
    protected boolean forceTrigger;

    public WalkToLocationGoal(PathfinderMob mob, double x, double y, double z, double speed) {
        this(mob, x, y, z, speed, 5);
    }

    public WalkToLocationGoal(PathfinderMob mob, double x, double y, double z, double speed, int timeBetweenMovement) {
        this.mob = mob;
        this.speedModifier = speed;
        this.targetX = x;
        this.targetY = y;
        this.targetZ = z;
        this.interval = timeBetweenMovement;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!this.forceTrigger) {
            if (this.mob.getNoActionTime() >= 100) {
                return false;
            }
            if (this.mob.getRandom().nextInt(this.interval) != 0) {
                return false;
            }
        }
        this.forceTrigger = false;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        if (this.mob != null) {
            this.mob.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, this.speedModifier);
        }
    }

    public void trigger() {
        this.forceTrigger = true;
    }

    public void setTimeBetweenMovement(int interval) {
        this.interval = interval;
    }

}
