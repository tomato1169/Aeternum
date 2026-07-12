package aeternum.mobs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.EntityType;

import java.util.Objects;

public class CustomMeleeAttackGoal extends MeleeAttackGoal {


    private long lastAttackTime;
    private final PathfinderMob mob;
    private final Level world;
    private final double speedModifier;
    private final boolean followingTargetEvenIfNotSeen;
    private int ticksUntilNextPathRecalculation;
    private double pathedTargetX;
    private double pathedTargetY;
    private double pathedTargetZ;
    private long attackTime = 0L;

    public CustomMeleeAttackGoal(PathfinderMob mob, double speedModifier, boolean followingTargetEvenIfNotSeen) {
        super(mob, speedModifier, followingTargetEvenIfNotSeen);
        this.mob = mob;
        this.world = mob.level();
        this.speedModifier = speedModifier;
        this.followingTargetEvenIfNotSeen = followingTargetEvenIfNotSeen;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return false;
        } else if (!target.isAlive()) {
            return false;
        } else {
            if (followingTargetEvenIfNotSeen) {
                if (this.mob.getSensing().hasLineOfSight(target)) {
                    return true;
                }
            }
            return this.mob.getNavigation().createPath(target, 0) != null;
        }
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return false;
        } else if (!target.isAlive()) {
            return false;
        } else if (!this.followingTargetEvenIfNotSeen) {
            return !this.mob.getNavigation().isDone();
         } else {
            if(target instanceof Player){
                return (!((Player)target).isSpectator() && !((Player)target).isCreative());
            }else{
                return true;
            }
        }
    }

    @Override
    public void start() {
        this.mob.getNavigation().moveTo(Objects.requireNonNull(this.mob.getTarget()), this.speedModifier);
        this.ticksUntilNextPathRecalculation = 0;
    }

    @Override
    public void stop() {
        LivingEntity target = this.mob.getTarget();
        if (target instanceof Player && (((Player)target).isSpectator() || ((Player)target).isCreative())) {
            this.mob.setTarget(null);
        }
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        ActiveMob mob1 = MobManager.getActiveMobs().get(this.mob.getBukkitEntity().getUniqueId());

        if (target.getBukkitEntity().getType() != EntityType.PLAYER &&
                        (mob1.getDebuffs() == null ||
                                mob1.getDebuffs().get("curse") == null ||
                                mob1.getDebuffs().get("curse") <= System.currentTimeMillis())) {
            return;
        }



        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double distanceToTarget = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());

        this.ticksUntilNextPathRecalculation--;
        if ((this.followingTargetEvenIfNotSeen || this.mob.getSensing().hasLineOfSight(target))
                && this.ticksUntilNextPathRecalculation <= 0
                && (this.pathedTargetX == 0.0 && this.pathedTargetY == 0.0 && this.pathedTargetZ == 0.0
                || target.distanceToSqr(this.pathedTargetX, this.pathedTargetY, this.pathedTargetZ) >= 1.0
                || this.mob.getRandom().nextFloat() < 0.05F)) {

            this.pathedTargetX = target.getX();
            this.pathedTargetY = target.getY();
            this.pathedTargetZ = target.getZ();
            this.ticksUntilNextPathRecalculation = 4 + this.mob.getRandom().nextInt(7);

            if (distanceToTarget > 1024.0) {
                this.ticksUntilNextPathRecalculation += 10;
            } else if (distanceToTarget > 256.0) {
                this.ticksUntilNextPathRecalculation += 5;
            }

            if (!this.mob.getNavigation().moveTo(target, this.speedModifier)) {
                this.ticksUntilNextPathRecalculation += 15;
            }
        }


        this.attackTime = Math.max(this.attackTime - 1, 0);
        this.checkAndPerformAttack((((CraftWorld) this.mob.getBukkitEntity().getLocation().getWorld()).getHandle()), target /*distanceToTarget*/);
    }


    protected void checkAndPerformAttack(ServerLevel level, LivingEntity target) {
        boolean isMoving = this.mob.getDeltaMovement().x != 0.0 || this.mob.getDeltaMovement().z != 0.0;

        org.bukkit.entity.Entity bukkitEntity = this.mob.getBukkitEntity();
        ActiveMob info = MobManager.getActiveMobs().get(bukkitEntity.getUniqueId());
        if (info == null) return;

        boolean hasValidTarget;

        if (target instanceof Player) {
            hasValidTarget = MobManager.getTarget(bukkitEntity) != null;
        } else {
            hasValidTarget = true;
        }

        boolean canAttack = canAttack(info, target);
        boolean canPerformAttack = (this.lastAttackTime + 1000L * info.getTemplate().getAttackspeed() / 20L) < System.currentTimeMillis();

        if (hasValidTarget && canAttack && canPerformAttack) {
            this.attackTime = isMoving ? 10 : 5;
            this.mob.swing(this.mob.getUsedItemHand());
            this.mob.doHurtTarget(level, target);
            this.lastAttackTime = System.currentTimeMillis();
        }
    }

    private boolean canAttack(ActiveMob info, LivingEntity target) {

        if (target instanceof Player && ((Player)target).isSpectator()) {
            return false;
        }

        if (!this.world.getWorld().getUID().equals(target.level().getWorld().getUID())) {
            return false;
        }

        if(!info.getDebuffs().isEmpty() && info.getDebuffs().get("stan") != null && info.getDebuffs().get("stan") > System.currentTimeMillis()){
            return false;
        }

        double range = info.getTemplate().getRange();
        double distance = target.getBukkitEntity().getLocation().distance(this.mob.getBukkitEntity().getLocation());

        return distance <= range;
    }

    protected double getAttackReachSqr(LivingEntity target) {
        return this.mob.getBbWidth() * 3.0F * this.mob.getBbWidth() * 3.0F + target.getBbWidth();
    }
}