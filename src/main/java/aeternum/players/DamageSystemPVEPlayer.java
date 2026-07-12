package aeternum.players;

import aeternum.Aeternum;
import aeternum.Events.EventsCore;
import aeternum.WorldUtils;
import aeternum.items.getItemStat;
import aeternum.mobs.ActiveMob;
import aeternum.mobs.MobManager;
import aeternum.spells.MagicProjectile;
import aeternum.spells.enums.glitch;
import aeternum.spells.runesPacket.airProjectileRune;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class DamageSystemPVEPlayer implements Listener
{

    static HashMap<String, Long> time = new HashMap<>();

    @EventHandler
    public void mobByPlayer(EntityDamageByEntityEvent e) {
        try {
            if (isMagicProjectile(e.getDamager())) {
                handleMagicProjectileHit(e);
                return;
            }

            if (!(e.getDamager().getType() == EntityType.PLAYER || e.getDamager().getType() == EntityType.ARROW)) {
                return;
            }

            if (e.getDamager().getType() == EntityType.PLAYER) {
                EventsCore.unmount((Player) e.getDamager());
            }

            if (!(e.getEntity() instanceof Damageable) ||
                    e.getEntity().getType() == EntityType.ARMOR_STAND ||
                    e.getEntity().getType() == EntityType.PLAYER || Boolean.TRUE.equals(e.getEntity().getPersistentDataContainer().has(new NamespacedKey(Aeternum.getInstance(), "npcs"), PersistentDataType.BOOLEAN)) ||
                    e.getEntity().hasMetadata("mount"))
            {
                e.setCancelled(true);
                return;
            }

            Player p = null;
            playerInfo rpgPlayer = null;
            ItemStack item = null;
            boolean isBow = false;
            double damagePower = 1.0;
            long cd;
            double attackSpeed;
            int minDamage;
            int maxDamage;
            int maxAttack;
            int attack;
            int critChance;
            int vampiric;
            int ignoringArmor;



            if (e.getDamager().getType() == EntityType.ARROW) {
                if (!e.getDamager().hasMetadata("caster")) {
                    e.setCancelled(true);
                    return;
                }

                MetadataValue casterMeta = e.getDamager().getMetadata("caster").get(0);
                p = (Player) casterMeta.value();
                double length = e.getDamager().getMetadata("length").get(0).asDouble();
                damagePower = Math.max(1.0, length / 1.5);
                isBow = true;

                if (e.getDamager().hasMetadata("item")) {
                    item = (ItemStack) e.getDamager().getMetadata("item").get(0).value();
                }
            }
            else if (e.getDamager().getType() == EntityType.PLAYER) {
                p = (Player) e.getDamager();
                item = p.getInventory().getItemInMainHand();
            }

            if (p == null) return;


            rpgPlayer = PlayerManager.getInstance().getPlayer(p.getName());
            if (rpgPlayer == null) return;


            boolean cancelled = !getItemStat.canuseitem(rpgPlayer, item);
            if (cancelled) {
                p.sendMessage(WorldUtils.worldName() + " Нельзя использовать этот предмет!");
                e.setCancelled(true);
                return;
            }else{
                minDamage = getStat(item, "damage");
                maxDamage = getStat(item, "maxdamage");
                attack = getStat(item, "attack");
                maxAttack = getStat(item, "maxattack");
                critChance = getStat(item, "critchance");
                vampiric = getStat(item, "vampiric");
                ignoringArmor = getStat(item, "ignorarmor");
                attackSpeed = getItemStat.getItemStat(
                        item,
                        "attackspeed",
                        PersistentDataType.DOUBLE
                ) * (rpgPlayer.getAttackSpeedBuff() == 0 ? 1.0 : rpgPlayer.getAttackSpeedBuff());
            }

            if (damagePower > 1.0) {
                minDamage = (int)(minDamage * damagePower);
                maxDamage = (int)(maxDamage * damagePower);
                attack = (int)(attack * damagePower);
                maxAttack = (int)(maxAttack * damagePower);
            }


            if (attackSpeed > 4.0) attackSpeed = 4.0;
            if (attackSpeed < 0.3) attackSpeed = 0.3;

            cd = (long)(1000 / attackSpeed);

            if (time.containsKey(rpgPlayer.getName())) {
                if (time.get(rpgPlayer.getName()) + cd > System.currentTimeMillis()) {
                    e.setCancelled(true);
                    return;
                } else {
                    time.put(rpgPlayer.getName(), System.currentTimeMillis());
                }
            } else {
                time.put(rpgPlayer.getName(), System.currentTimeMillis());
            }

            if (e.isCancelled()) {
                return;
            }

            ActiveMob mobInfo = MobManager.getActiveMobs().get(e.getEntity().getUniqueId());
            if (mobInfo == null) {
                return;
            }

            int finalDamage = calculateFinalDamage(
                    minDamage, maxDamage, attack, maxAttack,
                    critChance,
                    mobInfo, ignoringArmor,
                    rpgPlayer
            );

            if(glitch.tryDodgeMob((LivingEntity) e.getEntity(), (Player) e.getDamager())){
                e.setCancelled(true);
                return;
            }else{
                if(rpgPlayer.getDebuff().get("ctMob") != null && rpgPlayer.getDebuff().get("ctMob") <= System.currentTimeMillis()){
                    RPGDamageble.damage(rpgPlayer.getPlayer(), finalDamage, null, null);
                }
                rpgPlayer.getDebuff().put("ct", System.currentTimeMillis() + 9000L);
                MobManager.damageMob((org.bukkit.entity.LivingEntity) e.getEntity(), finalDamage, e.getDamager(), isBow);

                ActionBar.actionbar(p, 1, "§a(§l+" + ((vampiric > 0.0D) ? Long.valueOf(Math.round(vampiric)) : "") + "§a) §c❤ §c§l" + rpgPlayer.getHealth() + "§7§l/§c§l" + rpgPlayer.getMaxHealth() + " §8| §c❤ §c§l" + mobInfo.getCurrentHealth() + "§7§l/§c§l" + mobInfo.getCurrentMaxHealth() + " §c(§l-" + Math.round(finalDamage) + "§c)");


                applyDamageAndEffects(e, p, e.getEntity(), finalDamage, vampiric, isBow, mobInfo);
                e.setCancelled(true);
            }


        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }



    private boolean isMagicProjectile(Entity damager) {
        boolean isMagicType = (
                damager.getType() == EntityType.ARROW ||
                        damager.getType() == EntityType.SMALL_FIREBALL ||
                        damager.getType() == EntityType.SNOWBALL
        );

        return isMagicType && damager.hasMetadata("magicData");
    }


    private void handleMagicProjectileHit(EntityDamageByEntityEvent e) {
        try {
            Entity damager = e.getDamager();
            Entity target = e.getEntity();


            if (!(target instanceof LivingEntity) ||
                    target.getType() == EntityType.PLAYER ||
                    target.getType() == EntityType.ARMOR_STAND ||
                    target.hasMetadata("mount")) {
                e.setCancelled(true);
                return;
            }

            MetadataValue magicData = damager.getMetadata("magicData").get(0);

            Map<String, Object> data = (Map<String, Object>) magicData.value();
            if (data == null) {
                e.setCancelled(true);
                return;
            }

            String casterUUID = (String) data.get("caster");
            String spellId = (String) data.get("spellId");

            @SuppressWarnings("unchecked")
            String rune = (String) data.get("rune");

            double baseDamage = (double) data.get("baseDamage");


            Player caster = Bukkit.getPlayer(casterUUID);
            if (caster == null) {
                e.setCancelled(true);
                return;
            }

            double finalDamage = baseDamage;

            if (rune != null) {
                // MagicProjectile.applyRunes(target, target.getLocation(), rune, spellId, caster);

            }




            ActiveMob mobInfo = MobManager.getActiveMobs().get(target.getUniqueId());
            if (mobInfo != null) {
                MobManager.damageMob((LivingEntity) target, (int) finalDamage, caster, false);
            }

            if (caster.isOnline()) {
                ActionBar.actionbar(caster, 1, "§e" + spellId + " §c-§l" + Math.round(finalDamage) + "❤");
            }


            if(spellId.equals("airball"))
                airProjectileRune.onHit(caster, target, rune, (int) baseDamage);
            MagicProjectile.createMagicImpactEffects(caster, (LivingEntity) target, target.getLocation(), spellId);
            e.setCancelled(true);


        } catch (Exception ex) {
            ex.printStackTrace();
            e.setCancelled(true);
        }
    }


    @EventHandler
    public void damageMob(EntityDamageEvent e) {
        if (e.getEntity().getType().equals(EntityType.PLAYER))
            return;
        if (e.getEventName().equals("EntityDamageByEntityEvent"))
            return;
        if (e.getCause().equals(EntityDamageEvent.DamageCause.CUSTOM))
            return;
        e.setCancelled(true);
    }

    private int calculateFinalDamage(int minDamage, int maxDamage, int minAttack, int maxAttack,
                                     int critChance,
                                     ActiveMob mobInfo, int ignoringArmor,
                                     playerInfo rpgPlayer) {
        int finaldamage;
        int damage = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
        int attack = ThreadLocalRandom.current().nextInt(minAttack, maxAttack + 1);
        double mitigation = (double) mobInfo.getCurrentArmor() / (mobInfo.getCurrentArmor() + mobInfo.getCurrentShield() + 50);
        finaldamage = (int) Math.round((damage + attack) * (1 - mitigation));

        finaldamage = Math.max(1, finaldamage);
        if(rpgPlayer.getBuffForCollections().get(1)) finaldamage += (int) (finaldamage * 0.1);
        if( ThreadLocalRandom.current().nextInt(100) <= critChance) finaldamage *= 2;
        return finaldamage;
    }

    private void applyDamageAndEffects(EntityDamageByEntityEvent e, Player p, Entity target,
                                       int damage, int vampiric, boolean isBow,
                                       ActiveMob mobInfo) {

    }

    static int getStat(ItemStack item, String key) {
        return Objects.requireNonNullElse(
                getItemStat.getItemStat(
                        item,
                        key,
                        PersistentDataType.INTEGER
                ),
                0
        );
    }

}
