package ir.minestorm.knockback.gui;

import ir.minestorm.knockback.KnockbackSandbox;
import ir.minestorm.knockback.api.KnockbackProfile;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class KnockbackGUI {

    private final KnockbackSandbox plugin;
    private final Map<Integer, String> fieldSlots = new LinkedHashMap<>();
    private final Map<String, Integer> profileSlots = new LinkedHashMap<>();
    public static final int SIZE = 54;

    public KnockbackGUI(KnockbackSandbox plugin) {
        this.plugin = plugin;
        // Row 1: profiles (0-8)
        // Rows 2-4: field tiles
        fieldSlots.put(10, "horizontal");
        fieldSlots.put(11, "vertical");
        fieldSlots.put(12, "sprint-horizontal");
        fieldSlots.put(13, "sprint-vertical");
        fieldSlots.put(14, "wtap-horizontal");
        fieldSlots.put(15, "wtap-vertical");
        fieldSlots.put(16, "zest-horizontal");
        fieldSlots.put(19, "zest-vertical");
        fieldSlots.put(20, "zest-attacker-damping");
        fieldSlots.put(21, "air-horizontal");
        fieldSlots.put(22, "air-vertical");
        fieldSlots.put(23, "friction");
        fieldSlots.put(24, "vertical-cap");
        fieldSlots.put(25, "height-limit-y");
        fieldSlots.put(28, "height-vertical-multiplier");
        fieldSlots.put(29, "hit-delay-ticks");
        fieldSlots.put(30, "sprint-reset-window-ms");
        fieldSlots.put(31, "zest-tap-window-ms");
    }

    public Map<Integer, String> fieldSlots() { return fieldSlots; }
    public Map<String, Integer> profileSlots() { return profileSlots; }

    public String title() { return ChatColor.translateAlternateColorCodes('&', plugin.getConfigManager().guiTitle()); }

    public void open(Player p) {
        Inventory inv = Bukkit.createInventory(null, SIZE, title());
        KnockbackProfile prof = plugin.getProfileManager().getActiveProfile();

        // Profile row
        int slot = 0;
        profileSlots.clear();
        for (String name : plugin.getProfileManager().names()) {
            if (slot > 8) break;
            boolean active = name.equals(plugin.getProfileManager().getActiveProfileName());
            inv.setItem(slot, named(active ? Material.EMERALD_BLOCK : Material.BOOK,
                    (active ? ChatColor.GREEN : ChatColor.YELLOW) + name,
                    ChatColor.GRAY + "Click to switch"));
            profileSlots.put(name, slot);
            slot++;
        }

        // Field tiles
        for (Map.Entry<Integer, String> e : fieldSlots.entrySet()) {
            String key = e.getValue();
            double val = readField(prof, key);
            inv.setItem(e.getKey(), named(iconFor(key),
                    ChatColor.AQUA + key,
                    ChatColor.GRAY + "Value: " + ChatColor.WHITE + formatValue(key, val),
                    ChatColor.DARK_GRAY + "Left: +step   Right: -step",
                    ChatColor.DARK_GRAY + "Shift = fine step"));
        }

        // Save / Reload / Close
        inv.setItem(49, named(Material.ANVIL, ChatColor.GREEN + "Save Profile",
                ChatColor.GRAY + "Writes current values to profiles.yml"));
        inv.setItem(48, named(Material.PAPER, ChatColor.YELLOW + "Reload",
                ChatColor.GRAY + "Reload config.yml and profiles.yml"));
        inv.setItem(50, named(Material.BARRIER, ChatColor.RED + "Close"));

        p.openInventory(inv);
    }

    public double readField(KnockbackProfile prof, String key) {
        switch (key) {
            case "horizontal": return prof.horizontal;
            case "vertical": return prof.vertical;
            case "sprint-horizontal": return prof.sprintHorizontal;
            case "sprint-vertical": return prof.sprintVertical;
            case "wtap-horizontal": return prof.wtapHorizontal;
            case "wtap-vertical": return prof.wtapVertical;
            case "zest-horizontal": return prof.zestHorizontal;
            case "zest-vertical": return prof.zestVertical;
            case "zest-attacker-damping": return prof.zestAttackerDamping;
            case "air-horizontal": return prof.airHorizontal;
            case "air-vertical": return prof.airVertical;
            case "friction": return plugin.getConfig().getDouble("engine.friction");
            case "vertical-cap": return plugin.getConfig().getDouble("engine.vertical-cap");
            case "height-limit-y": return plugin.getConfig().getDouble("engine.height-limit-y");
            case "height-vertical-multiplier": return plugin.getConfig().getDouble("engine.height-vertical-multiplier");
            case "hit-delay-ticks": return plugin.getConfig().getInt("engine.hit-delay-ticks");
            case "sprint-reset-window-ms": return plugin.getConfig().getLong("detection.sprint-reset-window-ms");
            case "zest-tap-window-ms": return plugin.getConfig().getLong("detection.zest-tap-window-ms");
            default: return 0;
        }
    }

    public void writeField(KnockbackProfile prof, String key, double v) {
        switch (key) {
            case "horizontal": prof.horizontal = v; break;
            case "vertical": prof.vertical = v; break;
            case "sprint-horizontal": prof.sprintHorizontal = v; break;
            case "sprint-vertical": prof.sprintVertical = v; break;
            case "wtap-horizontal": prof.wtapHorizontal = v; break;
            case "wtap-vertical": prof.wtapVertical = v; break;
            case "zest-horizontal": prof.zestHorizontal = v; break;
            case "zest-vertical": prof.zestVertical = v; break;
            case "zest-attacker-damping": prof.zestAttackerDamping = v; break;
            case "air-horizontal": prof.airHorizontal = v; break;
            case "air-vertical": prof.airVertical = v; break;
            case "friction": plugin.getConfig().set("engine.friction", v); break;
            case "vertical-cap": plugin.getConfig().set("engine.vertical-cap", v); break;
            case "height-limit-y": plugin.getConfig().set("engine.height-limit-y", v); break;
            case "height-vertical-multiplier": plugin.getConfig().set("engine.height-vertical-multiplier", v); break;
            case "hit-delay-ticks": plugin.getConfig().set("engine.hit-delay-ticks", (int) Math.max(0, v)); break;
            case "sprint-reset-window-ms": plugin.getConfig().set("detection.sprint-reset-window-ms", (long) Math.max(0, v)); break;
            case "zest-tap-window-ms": plugin.getConfig().set("detection.zest-tap-window-ms", (long) Math.max(0, v)); break;
        }
    }

    public double stepFor(String key, boolean shift) {
        if (key.endsWith("-ms")) return shift ? plugin.getConfigManager().stepMsShift() : plugin.getConfigManager().stepMsMain();
        if (key.endsWith("-ticks")) return plugin.getConfigManager().stepTick();
        return shift ? plugin.getConfigManager().stepShift() : plugin.getConfigManager().stepMain();
    }

    public String formatValue(String key, double v) {
        if (key.endsWith("-ms") || key.endsWith("-ticks")) return String.valueOf((long) v);
        return String.format("%.3f", v);
    }

    private Material iconFor(String key) {
        if (key.startsWith("zest")) return Material.BLAZE_POWDER;
        if (key.startsWith("wtap")) return Material.FEATHER;
        if (key.startsWith("sprint")) return Material.SUGAR;
        if (key.startsWith("air")) return Material.GHAST_TEAR;
        if (key.startsWith("height") || key.equals("vertical-cap")) return Material.LADDER;
        if (key.endsWith("-ms") || key.endsWith("-ticks")) return Material.WATCH;
        if (key.equals("friction")) return Material.ICE;
        return Material.IRON_SWORD;
    }

    private ItemStack named(Material mat, String name, String... lore) {
        ItemStack it = new ItemStack(mat);
        ItemMeta m = it.getItemMeta();
        m.setDisplayName(name);
        if (lore.length > 0) m.setLore(Arrays.asList(lore));
        it.setItemMeta(m);
        return it;
    }
}
