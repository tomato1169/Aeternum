package aeternum.mobs;


import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.util.Vector;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Arrow;

import java.util.EnumSet;

public class CustomRangedAttackGoal<T extends Monster & RangedAttackMob> extends Goal {

    private final T mob;
    private final double moveSpeed;
    private int attackCooldown;
    private final float attackRangeSq;
    private int seeTime;
    private boolean strafingClockwise;
    private boolean strafingBackwards;
    private int strafingTime = -1;
    private final boolean isSkeleton;

    public CustomRangedAttackGoal(T mob, double moveSpeed, int attackCooldown, float attackRange, boolean isSkeleton) {
        this.mob = mob;
        this.moveSpeed = moveSpeed;
        this.attackCooldown = attackCooldown;
        this.attackRangeSq = attackRange * attackRange;
        this.isSkeleton = isSkeleton;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.mob.getTarget() != null && this.isHoldingBow();
    }

    @Override
    public boolean canContinueToUse() {
        return (this.canUse() || !this.mob.getNavigation().isDone()) && this.isHoldingBow();
    }

    @Override
    public void start() {
        if (this.isSkeleton) {
            this.mob.setAggressive(true);
        }
    }

    @Override
    public void stop() {
        this.mob.setAggressive(false);
        this.seeTime = 0;
        this.mob.stopUsingItem();
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) return;

        double distanceSq = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
        boolean canSee = this.mob.getSensing().hasLineOfSight(target);

        this.seeTime = canSee ? this.seeTime + 1 : this.seeTime - 1;

        if (distanceSq <= this.attackRangeSq && this.seeTime >= 20) {
            this.mob.getNavigation().stop();
            this.strafingTime++;

            if (this.strafingTime >= 20) {
                if (this.mob.getRandom().nextFloat() < 0.3D) {
                    this.strafingClockwise = !this.strafingClockwise;
                }
                if (this.mob.getRandom().nextFloat() < 0.3D) {
                    this.strafingBackwards = !this.strafingBackwards;
                }
                this.strafingTime = 0;
            }
        } else {
            this.mob.getNavigation().moveTo(target, this.moveSpeed);
            this.strafingTime = -1;
        }

        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);

        if (this.mob.isUsingItem()) {
            if (!canSee && this.seeTime < -60) {
                this.mob.stopUsingItem();
            } else if (canSee) {
                int chargeTime = this.mob.getTicksUsingItem();
                if (chargeTime >= this.attackCooldown) {
                    this.mob.stopUsingItem();
                    this.handleAttack(target, chargeTime);
                }
            }
        } else if (this.seeTime >= -60) {
            this.mob.startUsingItem(InteractionHand.MAIN_HAND);
        }
    }

    private void handleAttack(LivingEntity target, int chargeTime) {
        if (this.isHoldingBow()) {
            if (!this.canMeleeAttack(target, 2.0)) {

            } else {
                this.performMeleeAttack(((CraftWorld) this.mob.getBukkitEntity().getLocation().getWorld()).getHandle(), target);
            }
        } else if (this.canMeleeAttack(target, MobManager.getActiveMobs().get(this.mob.getUUID()).getTemplate().getRange())) {
            this.performMeleeAttack(((CraftWorld) this.mob.getBukkitEntity().getLocation().getWorld()).getHandle(), target);
        }
    }

    private boolean isHoldingBow() {
        return this.mob.isHolding(Items.BOW);
    }

    private boolean canMeleeAttack(LivingEntity target, double range) {
        return !(target instanceof Player && ((Player)target).isSpectator()) &&
                target.distanceToSqr(this.mob) <= range * range;
    }

    private void performMeleeAttack(ServerLevel level, LivingEntity target) {
        this.mob.doHurtTarget(level, target);
        this.mob.swing(InteractionHand.MAIN_HAND);
    }

    private Vector calculateShootVector(LivingEntity target, float power) {
        Vec3 mobPos = this.mob.position();
        Vec3 targetPos = target.position();

        double dx = targetPos.x - mobPos.x;
        double dy = targetPos.y + (target.getBbHeight() / 3.0) - mobPos.y;
        double dz = targetPos.z - mobPos.z;
        double distance = Math.sqrt(dx * dx + dz * dz);

        double velocity = power * 3.0;
        double pitch = Math.atan2(dy, distance);
        double yaw = Math.atan2(dz, dx);

        return new Vector(
                velocity * Math.cos(pitch) * Math.cos(yaw),
                velocity * Math.sin(pitch) + (distance * 0.2 * 0.05),
                velocity * Math.cos(pitch) * Math.sin(yaw)
        );
    }
}