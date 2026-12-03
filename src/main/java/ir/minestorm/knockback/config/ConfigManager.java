package ir.minestorm.knockback.config;

import ir.minestorm.knockback.KnockbackSandbox;
import org.bukkit.configuration.file.FileConfiguration;

public final class ConfigManager {

    private final KnockbackSandbox plugin;

    public ConfigManager(KnockbackSandbox plugin) {
        this.plugin = plugin;
    }

    public FileConfiguration cfg() { return plugin.getConfig(); }

    public boolean cancelNativeVelocity() { return cfg().getBoolean("engine.cancel-native-velocity", true); }
    public int hitDelayTicks() { return cfg().getInt("engine.hit-delay-ticks", 10); }
    public double friction() { return cfg().getDouble("engine.friction", 1.0); }
    public double verticalCap() { return cfg().getDouble("engine.vertical-cap", 0.42); }
    public double heightLimitY() { return cfg().getDouble("engine.height-limit-y", 1.4); }
    public double heightVerticalMultiplier() { return cfg().getDouble("engine.height-vertical-multiplier", 1.08); }

    public long sprintResetWindowMs() { return cfg().getLong("detection.sprint-reset-window-ms", 300L); }
    public long zestTapWindowMs() { return cfg().getLong("detection.zest-tap-window-ms", 180L); }

    public double projectileHorizontal() { return cfg().getDouble("projectile.horizontal", 0.42); }
    public double projectileVertical() { return cfg().getDouble("projectile.vertical", 0.36); }
    public double punchPerLevel() { return cfg().getDouble("projectile.punch-per-level", 0.5); }
    public double knockbackPerLevel() { return cfg().getDouble("enchantments.knockback-per-level", 0.4); }

    public String guiTitle() { return cfg().getString("gui.title", "&8KnockbackSandbox"); }
    public double stepMain() { return cfg().getDouble("gui.step-main", 0.02); }
    public double stepShift() { return cfg().getDouble("gui.step-shift", 0.005); }
    public int stepTick() { return cfg().getInt("gui.step-tick", 1); }
    public int stepMsMain() { return cfg().getInt("gui.step-ms-main", 10); }
    public int stepMsShift() { return cfg().getInt("gui.step-ms-shift", 5); }

    public void reload() {
        plugin.reloadConfig();
    }
}
