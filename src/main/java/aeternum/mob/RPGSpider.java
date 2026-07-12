package aeternum.mob;

import aeternum.mobs.ActiveMob;
import aeternum.mobs.CustomMeleeAttackGoal;
import aeternum.mobs.MobManager;
import aeternum.mobs.WalkToLocationGoal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.bukkit.Location;

import java.lang.reflect.Field;

import static aeternum.mobs.MobManager.getBlood;

public class RPGSpider extends Spider {
    static {}
    protected ActiveMob mobData;
    protected boolean initialized = false;

    public RPGSpider(Level world, int id, Location loc) {
        super(EntityType.SPIDER, world);

        this.goalSelector.removeAllGoals(goal -> true);
        this.targetSelector.removeAllGoals(goal -> true);
        this.setCustomNameVisible(true);

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1.0D));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 2.0F));
        this.goalSelector.addGoal(2, new CustomMeleeAttackGoal(this, 1.3D, true));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(7, new WalkToLocationGoal(this, loc.getX(),loc.getY(), loc.getZ(), 1.0D));
        mobconfig();
        this.setPersistenceRequired();
    }

    public void initialize(ActiveMob mobData) {
        this.mobData = mobData;
        this.initialized = true;
        updateName();

    }

    protected void updateName() {
        if (initialized) {
            String name = String.format("%s [Lvl. %d] %s%s §a(%.0f%%)",
                    getBlood(mobData.getEntity()),
                    mobData.getTemplate().getLvl(),
                    mobData.getTemplate().getName(),
                    MobManager.getChampionName(mobData.getEntity()),
                    MobManager.getPercentHealth(mobData.getEntity())
            );

            this.setCustomName(Component.literal(name));
            this.setCustomNameVisible(true);
        }
    }


    private void mobconfig() {
        org.bukkit.entity.Spider z = (org.bukkit.entity.Spider) this.getBukkitEntity();
        z.setMaximumNoDamageTicks(0);
        z.setRemoveWhenFarAway(false);
        z.setSilent(true);
        z.setPersistent(true);
        z.setCustomNameVisible(true);
        z.setCustomName(MobManager.getFullName(z));
        z.setPersistent(true);
    }
}
