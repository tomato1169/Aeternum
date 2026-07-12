package aeternum.spells;

import aeternum.Aeternum;
import aeternum.WorldUtils;
import aeternum.players.ElementSpellsSelection;
import aeternum.players.ElementSpellsSelection.Spells;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import aeternum.spells.enums.*;
import aeternum.spells.runesPacket.*;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedParticle;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;


public class SpellManager {

    private static final Map<ElementSpellsSelection.Spells, BiConsumer<Player, Location>> SPELL_CASTERS = new EnumMap<>(ElementSpellsSelection.Spells.class);

    public static List<String> messageCooldown = List.of("§cПока рано!", "§cЕще не готова!", "§cРано", "§cЕще не время!");
    static {
        // Регистрируем все заклинания
        SPELL_CASTERS.put(ElementSpellsSelection.Spells.FIREBALL, SpellManager::castFireball);
        SPELL_CASTERS.put(Spells.ICEBALL, (player, target) -> {
            playerInfo stats = PlayerManager.getInstance().getPlayer(player.getName());
            int level = stats.getLevel(); // или как ты получаешь уровень
            castIceball(player, target, level);
        });
        SPELL_CASTERS.put(Spells.FIREAREA, (player, target) -> createFireWall(player));
        SPELL_CASTERS.put(Spells.EARTHSPIKE, (player, target) -> createEarthArea(player));
        SPELL_CASTERS.put(Spells.ICEAREA, (player, target) -> createIceArea(player));
        SPELL_CASTERS.put(Spells.LIGHTAREA, (player, target) -> createLightArea(player));
        SPELL_CASTERS.put(Spells.DARKAREA, (player, target) -> createDarkArea(player));
        SPELL_CASTERS.put(Spells.AIRBALL, (player, target) -> {
            playerInfo stats = PlayerManager.getInstance().getPlayer(player.getName());
            int damage = 80;
            castAirBall(player, player.getEyeLocation(), target, damage, "centrepoint");
        });
        SPELL_CASTERS.put(Spells.EARTHBALL, SpellManager::castEarthBall);
        SPELL_CASTERS.put(Spells.DARKBALL, SpellManager::castDarkBall);
        SPELL_CASTERS.put(Spells.LIGHTBALL, SpellManager::castLightBall);
        SPELL_CASTERS.put(Spells.LIGHTNING, SpellManager::castLightning);
        SPELL_CASTERS.put(Spells.LIGHTNINGAREA, (player, target) -> createLightningArea(player));
        SPELL_CASTERS.put(Spells.AIRAREA, (player, target) -> createAirArea(player, 5.0));
    }


    public static void sendParticleToPlayer(Player player, Location loc, Particle particle,
                                     int count, double offsetX, double offsetY,
                                     double offsetZ, double speed) {
        PacketContainer packet = new PacketContainer(PacketType.Play.Server.WORLD_PARTICLES);

        // Получаем прямой доступ к полям пакета через структуру
        packet.getModifier().write(0, particle);           // Тип частицы
        packet.getModifier().write(1, false);              // Far distance (false)
        packet.getModifier().write(2, (float) loc.getX());  // X
        packet.getModifier().write(3, (float) loc.getY());  // Y
        packet.getModifier().write(4, (float) loc.getZ());  // Z
        packet.getModifier().write(5, (float) offsetX);     // Offset X
        packet.getModifier().write(6, (float) offsetY);     // Offset Y
        packet.getModifier().write(7, (float) offsetZ);     // Offset Z
        packet.getModifier().write(8, (float) speed);       // Speed
        packet.getModifier().write(9, count);               // Count

        Aeternum.getProtocolManager().sendServerPacket(player, packet);
    }


    public static void castSpell(Player player, Spells spell, Location target) {
        BiConsumer<Player, Location> caster = SPELL_CASTERS.get(spell);

        if (caster == null) {
            return;
        }

        try {
            if (!canCastSpell(player, spell)) {
                return;
            }

            caster.accept(player, target);

            updateCooldown(player, spell);


        } catch (Exception e) {
            player.sendMessage("§cОшибка при касте заклинания!");
            e.printStackTrace();
        }
    }

    private static boolean canCastSpell(Player player, Spells spell) {
        playerInfo stats = PlayerManager.getInstance().getPlayer(player.getName());


        if (stats.getDebuff().get("silence") != null && stats.getDebuff().get("silence") > System.currentTimeMillis()) {
            player.sendMessage("§cВы под эффектом молчания!");
            return false;
        }


        if (hasCooldown(stats, spell)) {
            player.sendMessage(messageCooldown.get(new Random().nextInt(0, messageCooldown.size())));
            return false;
        }


        if (!hasEnoughMana(stats, spell)) {
            player.sendMessage("§cНедостаточно маны!");
            return false;
        }

        return true;
    }

    private static boolean hasCooldown(playerInfo stats, Spells spell) {

        Map<Spells, Long> cooldowns = stats.getSpellcooldown();

        return cooldowns.get(spell) != null && cooldowns.get(spell) > System.currentTimeMillis();
    }

    private static boolean hasEnoughMana(playerInfo playerInfo, Spells spell){

        return true;
    }

    private static void updateCooldown(Player player, Spells spell) {
        playerInfo stats = PlayerManager.getInstance().getPlayer(player.getName());
        stats.getSpellcooldown().put(spell, System.currentTimeMillis());
    }



    public static void castFireball(Player caster, Location target) {
        playerInfo stats = PlayerManager.getInstance().getPlayer(caster.getName());
        double baseDamage = 10.0;
        String rune = stats.getActiveRunes().get(Spells.FIREBALL);

        MagicProjectile projectile = new MagicProjectile(
                caster, caster.getEyeLocation(), "fireball", rune, baseDamage, Particle.FLAME
        );


        projectile.launch(target, "fireball", rune.contains("fastcast"));

        caster.sendMessage(WorldUtils.worldName() + " Запуск файер бола");
        caster.getWorld().spawnParticle(Particle.FLAME, caster.getLocation(),10);
        caster.playSound(caster.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.0f);
    }

    public static void castIceball(Player caster, Location target, int level) {
        playerInfo stats = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = stats.getActiveRunes().get(Spells.ICEBALL);
        double Damage = RuneDamageCalculator.getDamage("iceball." + rune, level);

        MagicProjectile projectile = new MagicProjectile(
                caster, caster.getEyeLocation(), "iceball", rune, Damage, Particle.SNOWFLAKE
        );
        caster.sendMessage(WorldUtils.worldName() + " Запуск ледяного шара");
        projectile.launch(target, "iceball", rune.contains("fastcast"));

        caster.getWorld().spawnParticle(Particle.SNOWFLAKE, caster.getLocation(), 15);
        caster.playSound(caster.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.0f, 0.8f);
    }

    public static void createFireWall(Player caster){
        fireAreaRunes.defaultBorderRandomRepulsionRunes(caster);
    }

    public static void createEarthArea(Player caster){
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(caster.getName());
        Location location = caster.getLocation();
        caster.sendMessage(WorldUtils.worldName() + " Запуск шипа");
        earthAreaRunes.defaultBorderRandomRepulsionRunes(caster);
    }


    public static void createIceArea(Player caster){
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(caster.getName());
        Location location = caster.getLocation();
        caster.sendMessage(WorldUtils.worldName() + " Запуск ледяной территории");
        iceEffect.createAnimatedSnowflake(caster);
    }

    public static void createLightArea(Player caster) {
        Location center = caster.getLocation();
        playerInfo stats = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = stats.getActiveRunes().get(Spells.LIGHTAREA);

        lightEffect.createLightSphereEffect(caster, rune);

        caster.sendMessage(WorldUtils.worldName() + " Призыв Небесной Сферы");
        caster.getWorld().spawnParticle(Particle.GLOW, caster.getLocation(), 15);
        caster.playSound(caster.getLocation(), Sound.BLOCK_BELL_USE, 1.0f, 1.5f);
    }

    public static void createDarkArea(Player caster) {
        Location center = caster.getLocation();
        playerInfo stats = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = stats.getActiveRunes().get(Spells.DARKAREA);

        darkEffect.createDarknessAreaEffect(caster, rune);

        caster.sendMessage(WorldUtils.worldName() + " Наложение Метки Теней");
        caster.getWorld().spawnParticle(Particle.SQUID_INK, caster.getLocation(), 10);
        caster.playSound(caster.getLocation(), Sound.ENTITY_WARDEN_AMBIENT, 0.5f, 0.8f);
    }

    public static void castAirBall(Player caster, Location startLoc, Location target, int damage, String threeCharges) {
        playerInfo stats = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = stats.getActiveRunes().get(Spells.AIRBALL);

        switch (threeCharges){
            case "leftpoint" -> stats.getTargetAtAirBall().put("leftpoint", target);
            case "centrepoint" -> stats.getTargetAtAirBall().put("centrepoint", target);
            case "rightpoint" -> stats.getTargetAtAirBall().put("rightpoint", target);
        }
        MagicProjectile projectile = null;

            projectile = new MagicProjectile(
                    caster, startLoc, "airball", rune, damage, Particle.CLOUD
            );

        airProjectileRune.onCast(caster, rune, damage);

        projectile.launch(target, "airball", rune.contains("fastcast"));

        caster.getWorld().spawnParticle(Particle.CLOUD, caster.getLocation(), 15);
        caster.playSound(caster.getLocation(), Sound.ENTITY_WIND_CHARGE_THROW, 1.0f, 1.2f);
    }
    public static void castEarthBall(Player caster, Location target) {
        playerInfo stats = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = stats.getActiveRunes().get(Spells.EARTHBALL);
        double baseDamage = 80.0;

        MagicProjectile projectile = new MagicProjectile(
                caster, caster.getEyeLocation(), "earthball", rune, baseDamage, Particle.CLOUD
        );
        caster.sendMessage(WorldUtils.worldName() + " Запуск земляного шара");
        projectile.launch(target, "earthball", rune.contains("fastcast"));

        caster.getWorld().spawnParticle(Particle.CLOUD, caster.getLocation(), 15);
        caster.playSound(caster.getLocation(), Sound.ENTITY_WIND_CHARGE_THROW, 1.0f, 1.2f);
    }

    public static void castDarkBall(Player caster, Location target) {
        playerInfo stats = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = stats.getActiveRunes().get(Spells.DARKBALL);
        double baseDamage = 80.0;

        MagicProjectile projectile = new MagicProjectile(
                caster, caster.getEyeLocation(),"darkball", rune, baseDamage, Particle.SQUID_INK
        );
        caster.sendMessage(WorldUtils.worldName() + " Запуск шара тьмы");
        projectile.launch(target, "darkball", rune.contains("fastcast"));


        caster.getWorld().spawnParticle(Particle.SQUID_INK, caster.getLocation(), 15);
        caster.playSound(caster.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.8f);
    }

    public static void castLightBall(Player caster, Location target) {
        playerInfo stats = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = stats.getActiveRunes().get(Spells.LIGHTBALL);
        double baseDamage = 80.0;

        MagicProjectile projectile = new MagicProjectile(
                caster, caster.getEyeLocation(), "lightball", rune, baseDamage, Particle.GLOW
        );
        caster.sendMessage(WorldUtils.worldName() + " Запуск шара света");
        projectile.launch(target, "lightball", rune.contains("fastcast"));

        caster.getWorld().spawnParticle(Particle.GLOW, caster.getLocation(), 15);
        caster.playSound(caster.getLocation(), Sound.BLOCK_BELL_USE, 1.0f, 1.5f);
    }

    public static void castLightning(Player caster, Location target) {
        playerInfo stats = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = stats.getActiveRunes().get(Spells.LIGHTNING);
        double baseDamage = 90.0;

        MagicProjectile projectile = new MagicProjectile(
                caster, caster.getEyeLocation(), "lightning", rune, baseDamage, Particle.ELECTRIC_SPARK
        );

        caster.sendMessage(WorldUtils.worldName() + " Запуск молнии");
        projectile.launch(target, "lightning", rune.contains("fastcast"));

        caster.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, caster.getLocation(), 15);
        caster.playSound(caster.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
    }

    public static void createLightningArea(Player caster) {
        Location center = caster.getLocation();
        playerInfo stats = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = stats.getActiveRunes().get("lightningarea");

        lightningEffect.createLightningStormEffect(caster, rune);

        caster.sendMessage(WorldUtils.worldName() + " Призыв Грозы Безмолвия");
        caster.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, caster.getLocation(), 12);
        caster.playSound(caster.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.7f, 1.1f);
    }

    public static void createAirArea(Player caster, double radius) {
        Location center = caster.getLocation();
        World world = center.getWorld();

        airEffect.playVortexEffect(center, radius, caster);


        List<LivingEntity> nearbyMobs = center.getNearbyLivingEntities(radius).stream()
                .filter(entity -> entity != caster)
                .filter(entity -> entity instanceof Monster)
                .toList();

        for (LivingEntity mob : nearbyMobs) {
            Vector direction = center.toVector().subtract(mob.getLocation().toVector()).normalize();
            mob.setVelocity(direction.multiply(1.2).setY(0.3));

            airEffect.playMobPullEffects(mob, caster);
        }

        world.playSound(center, Sound.ENTITY_BREEZE_CHARGE, 1.5f, 0.7f);
        world.playSound(center, Sound.ENTITY_WIND_CHARGE_WIND_BURST, 1.2f, 1.0f);
    }

    
}