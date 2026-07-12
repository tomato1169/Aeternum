package aeternum.mob;

import aeternum.Aeternum;
import aeternum.items.RPGItemFORMobs;
import aeternum.mobs.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.checkerframework.checker.units.qual.N;

import java.util.HashMap;

import static aeternum.mobs.MobManager.getBlood;

public class RPGHuman extends Zombie {

    private static HashMap<Integer, String> npcsName = new HashMap<>();


    static {
        npcsName.put(1, "§6Тренер");
        npcsName.put(2, "§6Провожатый");
    }

    private Zombie zombie;

    public RPGHuman(Level world, int id) {
        super(EntityType.ZOMBIE, world);
        RPGMobContainer rpgMobContainer = RPGMobContainer.getTemplate(id);
        this.goalSelector.removeAllGoals(goal -> true);
        this.targetSelector.removeAllGoals(goal -> true);
        this.setCustomNameVisible(true);

        this.setPersistenceRequired();
        mobconfig(id);
    }

    private void mobconfig(int id) {
        org.bukkit.entity.Zombie z = (org.bukkit.entity.Zombie) this.getBukkitEntity();
        z.setMaximumNoDamageTicks(0);
        z.setRemoveWhenFarAway(false);
        z.setInvulnerable(true);
        z.getPersistentDataContainer().set(new NamespacedKey(Aeternum.getInstance(), "name"), PersistentDataType.STRING, npcsName.get(id));
        z.getPersistentDataContainer().set(new NamespacedKey(Aeternum.getInstance(), "npcs"), PersistentDataType.BOOLEAN, true);
        z.setSilent(true);
        z.setAI(false);
        z.setSilent(true);
        z.setPersistent(true);
        z.setCustomNameVisible(true);
        z.setCustomName(npcsName.get(id));
        z.setPersistent(true);

    }
}

