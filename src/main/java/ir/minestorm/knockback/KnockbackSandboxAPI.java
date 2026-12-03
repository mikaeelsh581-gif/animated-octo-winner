package ir.minestorm.knockback;

import ir.minestorm.knockback.api.HitType;
import ir.minestorm.knockback.api.KnockbackProfile;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

/**
 * Public API for other plugins to read state, override hits, or supply custom profiles.
 * Obtain via: KnockbackSandbox.get().getApi()
 */
public final class KnockbackSandboxAPI {

    private final KnockbackSandbox plugin;

    public KnockbackSandboxAPI(KnockbackSandbox plugin) {
        this.plugin = plugin;
    }

    public KnockbackProfile getActiveProfile() {
        return plugin.getProfileManager().getActiveProfile();
    }

    public void setActiveProfile(String name) {
        plugin.getProfileManager().setActive(name);
    }

    public HitType getLastHitType(Player player) {
        return plugin.getCombatTracker().getLastHitType(player);
    }

    /** Apply a raw velocity vector via the NMS packet path (bypasses Bukkit). */
    public void applyVelocity(Player target, Vector velocity) {
        plugin.getVelocityApplier().apply(target, velocity);
    }
}
