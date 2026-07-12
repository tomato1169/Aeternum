package aeternum.mob;

import aeternum.mobs.ActiveMob;
import aeternum.mobs.CustomMeleeAttackGoal;
import aeternum.mobs.MobManager;
import aeternum.mobs.WalkToLocationGoal;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.bukkit.Location;

import java.lang.reflect.Field;

import static aeternum.mobs.MobManager.getBlood;

public class RPGChicken extends Chicken {
    static {}
    protected ActiveMob mobData;
    protected boolean initialized = false;


    public RPGChicken(Level world, int id, Location loc) {
        super(EntityType.CHICKEN, world);

        try {

            Field attributeField = LivingEntity.class.getDeclaredField("attributes");
            attributeField.setAccessible(true);
            AttributeMap attributeMap = (AttributeMap) attributeField.get(this);


            AttributeInstance attackDamage = new AttributeInstance(
                    Attributes.ATTACK_DAMAGE,
                    instance -> {}
            );
            attackDamage.setBaseValue(2.0);


            attributeMap.registerAttribute(Attributes.ATTACK_DAMAGE);

            attributeMap.registerAttribute(Attributes.ATTACK_SPEED);

            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2.0);
            this.getAttribute(Attributes.ATTACK_SPEED).setBaseValue(4.0);

        } catch (Exception e) {
            e.printStackTrace();
        }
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
        org.bukkit.entity.Chicken z = (org.bukkit.entity.Chicken) this.getBukkitEntity();
        z.setMaximumNoDamageTicks(0);
        z.setHealth(4.0D);
        z.setRemoveWhenFarAway(false);
        z.setSilent(true);
        z.setPersistent(true);
        z.setCustomNameVisible(true);
        z.setCustomName(MobManager.getFullName(z));
        z.setPersistent(true);
    }
}
