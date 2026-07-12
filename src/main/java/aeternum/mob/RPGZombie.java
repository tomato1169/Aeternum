package aeternum.mob;


import aeternum.Aeternum;
import aeternum.items.RPGItemFORMobs;
import aeternum.mobs.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;

import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Field;
import java.util.EnumMap;

import static aeternum.mobs.MobManager.getBlood;

public class RPGZombie extends Zombie {


    static {}
    protected ActiveMob mobData;
    protected boolean initialized = false;
    private Zombie zombie;

    public RPGZombie(Level world, int id, Location loc) {
        super(EntityType.ZOMBIE, world);
        RPGMobContainer rpgMobContainer = RPGMobContainer.getTemplate(id);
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
        this.setPersistenceRequired();
    }

    public void initialize(ActiveMob mobData) {
        this.mobData = mobData;
        mobconfig();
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
        org.bukkit.entity.Zombie z = (org.bukkit.entity.Zombie) this.getBukkitEntity();
        z.setMaximumNoDamageTicks(0);
        z.setRemoveWhenFarAway(false);
        z.setSilent(true);
        z.setPersistent(true);
        z.setCustomNameVisible(true);
        z.setCustomName(MobManager.getFullName(z));
        z.setPersistent(true);
        if(mobData.getTemplate().getAmmunition() != null){
            EquipmentSlot[] slots = {
                    EquipmentSlot.HAND,
                    EquipmentSlot.OFF_HAND,
                    EquipmentSlot.HEAD,
                    EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS,
                    EquipmentSlot.FEET
            };
            String[] ammunition = mobData.getTemplate().getAmmunition().split(":");
            org.bukkit.inventory.EntityEquipment equipment = z.getEquipment();
            for (int i = 0; i < Math.min(ammunition.length, slots.length); i++) {
                try {
                    String idStr = ammunition[i].trim();
                    if (!idStr.isEmpty()) {
                        int itemId = Integer.parseInt(idStr);
                        if (itemId > 0) {
                            ItemStack item = new RPGItemFORMobs().getRPGItem(itemId);
                            if (item != null) {
                                setEquipmentItem(equipment, slots[i], item);
                            }
                        }
                    }
                } catch (NumberFormatException e) {
                    Aeternum.getInstance().getLogger().warning(
                            String.format("Некорректный ID предмета для слота %s: %s",
                                    slots[i].name(), ammunition[i])
                    );
                }
            }
        }
    }

    private void setEquipmentItem(EntityEquipment equipment, EquipmentSlot slot, ItemStack item) {
        switch (slot) {
            case HAND -> equipment.setItemInMainHand(item);
            case OFF_HAND -> equipment.setItemInOffHand(item);
            case HEAD -> equipment.setHelmet(item);
            case CHEST -> equipment.setChestplate(item);
            case LEGS -> equipment.setLeggings(item);
            case FEET -> equipment.setBoots(item);
        }
    }

}