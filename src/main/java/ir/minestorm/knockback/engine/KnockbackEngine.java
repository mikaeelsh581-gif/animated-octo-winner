package ir.minestorm.knockback.engine;

import ir.minestorm.knockback.KnockbackSandbox;
import ir.minestorm.knockback.api.HitType;
import ir.minestorm.knockback.api.KnockbackProfile;
import ir.minestorm.knockback.config.ConfigManager;
import ir.minestorm.knockback.telemetry.ActionBarTelemetry;
import org.bukkit.Location;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public final class KnockbackEngine {

    private final KnockbackSandbox plugin;
    private final CombatTracker tracker;
    private final VelocityApplier velocity;
    private final ActionBarTelemetry telemetry;

    public KnockbackEngine(KnockbackSandbox plugin, CombatTracker tracker,
                           VelocityApplier velocity, ActionBarTelemetry telemetry) {
        this.plugin = plugin;
        this.tracker = tracker;
        this.velocity = velocity;
        this.telemetry = telemetry;
    }

    public void handle(Entity attackerRaw, LivingEntity victim) {
        ConfigManager cfg = plugin.getConfigManager();
        KnockbackProfile prof = plugin.getProfileManager().getActiveProfile();
        if (prof == null) return;

        Player attacker = resolveAttackerPlayer(attackerRaw);
        boolean projectile = attackerRaw instanceof Projectile;

        HitType type;
        double h, v;

        if (projectile) {
            type = HitType.PROJECTILE;
            h = cfg.projectileHorizontal();
            v = cfg.projectileVertical();
            int punch = 0;
            if (attacker != null) {
                ItemStack bow = attacker.getInventory().getItemInHand();
                if (bow != null) punch = bow.getEnchantmentLevel(Enchantment.ARROW_KNOCKBACK);
            }
            h += punch * cfg.punchPerLevel();
        } else if (attacker != null) {
            type = classify(attacker, cfg);
            switch (type) {
                case ZEST:
                    h = prof.zestHorizontal; v = prof.zestVertical;
                    // damp attacker to reduce trade windows
                    Vector av = attacker.getVelocity().clone().multiply(prof.zestAttackerDamping);
                    velocity.apply(attacker, av);
                    break;
                case WTAP:
                    h = prof.wtapHorizontal; v = prof.wtapVertical; break;
                case SPRINT:
                    h = prof.sprintHorizontal; v = prof.sprintVertical; break;
                case AIR:
                    h = prof.airHorizontal; v = prof.airVertical; break;
                case NORMAL:
                default:
                    h = prof.horizontal; v = prof.vertical; break;
            }
            if (!victim.isOnGround()) { // airborne victim override
                h = prof.airHorizontal;
                v = prof.airVertical;
                if (type == HitType.NORMAL) type = HitType.AIR;
            }
            // Knockback enchant on melee
            ItemStack hand = attacker.getInventory().getItemInHand();
            int kb = hand == null ? 0 : hand.getEnchantmentLevel(Enchantment.KNOCKBACK);
            h += kb * cfg.knockbackPerLevel();
        } else {
            type = HitType.NORMAL;
            h = prof.horizontal; v = prof.vertical;
        }

        // Altitude multiplier (attacker above victim past threshold)
        if (attacker != null) {
            Location a = attacker.getLocation(), b = victim.getLocation();
            double dy = a.getY() - b.getY();
            if (dy > cfg.heightLimitY()) v *= cfg.heightVerticalMultiplier();
        }

        // Direction: from attacker to victim on XZ plane
        double dx, dz;
        if (attacker != null) {
            dx = victim.getLocation().getX() - attacker.getLocation().getX();
            dz = victim.getLocation().getZ() - attacker.getLocation().getZ();
        } else {
            dx = victim.getLocation().getDirection().getX();
            dz = victim.getLocation().getDirection().getZ();
        }
        double mag = Math.sqrt(dx * dx + dz * dz);
        if (mag < 1.0E-4) { dx = 0; dz = 0; } else { dx /= mag; dz /= mag; }

        double friction = Math.max(0.0001, cfg.friction());
        Vector current = victim.getVelocity();
        double vx = current.getX() / 2.0 + dx * h;
        double vy = current.getY() / 2.0 + v;
        double vz = current.getZ() / 2.0 + dz * h;

        vx /= friction; vy /= friction; vz /= friction;
        if (vy > cfg.verticalCap()) vy = cfg.verticalCap();

        Vector out = new Vector(vx, vy, vz);

        // Mark this victim as custom-handled so VelocityListener cancels the native event.
        if (victim instanceof Player) {
            PlayerCombatState st = tracker.get((Player) victim);
            st.customVelocityTick = cfg.cancelNativeVelocity();
            st.lastHitType = type;
            // Peak-Y + telemetry
            telemetry.record((Player) victim, type, Math.sqrt(vx * vx + vz * vz), vy,
                    (int) (System.currentTimeMillis() - st.lastAttackMs), cfg.hitDelayTicks());
        }

        if (victim instanceof Player) {
            velocity.apply((Player) victim, out);
        } else {
            victim.setVelocity(out);
        }

        // Set no-damage-ticks so hit delay matches the engine
        victim.setNoDamageTicks(cfg.hitDelayTicks());
    }

    private Player resolveAttackerPlayer(Entity a) {
        if (a instanceof Player) return (Player) a;
        if (a instanceof Projectile) {
            Projectile p = (Projectile) a;
            if (p.getShooter() instanceof Player) return (Player) p.getShooter();
        }
        return null;
    }

    private HitType classify(Player attacker, ConfigManager cfg) {
        PlayerCombatState s = tracker.get(attacker);
        long now = System.currentTimeMillis();
        long sinceSprintStop = now - s.lastSprintStopMs;
        long sinceStrafeFlip = now - s.lastStrafeFlipMs;
        s.lastAttackMs = now;

        boolean freshSprintReset = s.lastSprintStopMs > 0 && sinceSprintStop <= cfg.sprintResetWindowMs();
        boolean freshStrafeFlip = s.lastStrafeFlipMs > 0 && sinceStrafeFlip <= cfg.zestTapWindowMs();

        if (freshSprintReset && freshStrafeFlip && sinceSprintStop <= cfg.zestTapWindowMs()) {
            return HitType.ZEST;
        }
        if (freshSprintReset) return HitType.WTAP;
        if (s.sprinting) return HitType.SPRINT;
        return HitType.NORMAL;
    }
}
