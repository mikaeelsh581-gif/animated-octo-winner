package ir.minestorm.knockback.gui;

import ir.minestorm.knockback.KnockbackSandbox;
import ir.minestorm.knockback.api.KnockbackProfile;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public final class GUIListener implements Listener {

    private final KnockbackSandbox plugin;
    private final KnockbackGUI gui;

    public GUIListener(KnockbackSandbox plugin, KnockbackGUI gui) {
        this.plugin = plugin;
        this.gui = gui;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (e.getView() == null || e.getView().getTitle() == null) return;
        if (!ChatColor.stripColor(e.getView().getTitle()).equals(ChatColor.stripColor(gui.title()))) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player)) return;
        Player p = (Player) e.getWhoClicked();
        int slot = e.getRawSlot();
        if (slot < 0 || slot >= KnockbackGUI.SIZE) return;

        // Profile row
        for (java.util.Map.Entry<String, Integer> ent : gui.profileSlots().entrySet()) {
            if (ent.getValue() == slot) {
                if (plugin.getProfileManager().setActive(ent.getKey())) {
                    p.sendMessage(ChatColor.GREEN + "[KB] Active profile → " + ent.getKey());
                    gui.open(p);
                }
                return;
            }
        }

        // Action buttons
        if (slot == 49) {
            plugin.getProfileManager().save();
            plugin.saveConfig();
            p.sendMessage(ChatColor.GREEN + "[KB] Saved profiles.yml & config.yml");
            return;
        }
        if (slot == 48) {
            plugin.reloadConfig();
            plugin.getProfileManager().load();
            p.sendMessage(ChatColor.YELLOW + "[KB] Reloaded.");
            gui.open(p);
            return;
        }
        if (slot == 50) {
            p.closeInventory();
            return;
        }

        // Field tiles
        String key = gui.fieldSlots().get(slot);
        if (key == null) return;
        KnockbackProfile prof = plugin.getProfileManager().getActiveProfile();
        double current = gui.readField(prof, key);
        double step = gui.stepFor(key, e.getClick() == ClickType.SHIFT_LEFT || e.getClick() == ClickType.SHIFT_RIGHT);
        boolean inc = e.getClick() == ClickType.LEFT || e.getClick() == ClickType.SHIFT_LEFT;
        double next = inc ? current + step : current - step;
        gui.writeField(prof, key, next);
        gui.open(p);
    }
}
