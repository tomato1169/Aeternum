package aeternum.mobs;

import aeternum.Aeternum;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.scheduler.BukkitRunnable;

public class Hologramm {
    public static void tempHolo(String holo, String subholo, double time, Location loc) {
        final ArmorStand armorStand = (ArmorStand)loc.getWorld().spawn(loc.add(0.0D, 0.5D, 0.0D), ArmorStand.class);
        armorStand.setVisible(false);
        armorStand.setGravity(false);
        armorStand.setSmall(true);
        armorStand.setBasePlate(false);
        armorStand.setMarker(true);
        armorStand.setCanPickupItems(false);
        armorStand.setCustomNameVisible(true);
        armorStand.setCustomName(holo);
        final ArmorStand armorStand1 = (ArmorStand)loc.getWorld().spawn(loc.add(0.0D, -0.25D, 0.0D), ArmorStand.class);
        armorStand1.setVisible(false);
        armorStand1.setGravity(false);
        armorStand1.setSmall(true);
        armorStand1.setBasePlate(false);
        armorStand1.setMarker(true);
        armorStand1.setCanPickupItems(false);
        armorStand1.setCustomNameVisible(true);
        armorStand1.setCustomName(subholo);
        Aeternum.getInstance();
        (new BukkitRunnable() {
            public void run() {
                armorStand.remove();
                armorStand1.remove();
            }
        }).runTaskLater(Aeternum.getInstance(), (long)(time * 20.0D));
    }
}
