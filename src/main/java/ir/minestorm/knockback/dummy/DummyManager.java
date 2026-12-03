package ir.minestorm.knockback.dummy;

import ir.minestorm.knockback.KnockbackSandbox;
import org.bukkit.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class DummyManager {

    private final KnockbackSandbox plugin;
    private final Map<UUID, SparringDummy> dummies = new HashMap<>();

    public DummyManager(KnockbackSandbox plugin) {
        this.plugin = plugin;
        // Tick loop for strafe mode and position upkeep
        new BukkitRunnable() {
            @Override public void run() {
                for (SparringDummy d : dummies.values()) d.tick();
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    public void spawn(Player owner, DummyMode mode) {
        remove(owner);
        try {
            SparringDummy d = new SparringDummy(plugin, owner, mode);
            d.spawn();
            dummies.put(owner.getUniqueId(), d);
            owner.sendMessage(ChatColor.GREEN + "[KB] Dummy spawned in " + mode.name() + " mode.");
        } catch (Throwable t) {
            owner.sendMessage(ChatColor.RED + "[KB] Failed to spawn dummy: " + t.getMessage());
            plugin.getLogger().warning("Dummy spawn failed: " + t);
        }
    }

    public void remove(Player owner) {
        SparringDummy d = dummies.remove(owner.getUniqueId());
        if (d != null) d.despawn();
    }

    public void removeAll() {
        for (SparringDummy d : dummies.values()) d.despawn();
        dummies.clear();
    }

    public SparringDummy get(Player owner) { return dummies.get(owner.getUniqueId()); }
}
