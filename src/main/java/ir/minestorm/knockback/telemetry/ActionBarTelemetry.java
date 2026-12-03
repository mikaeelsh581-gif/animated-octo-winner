package ir.minestorm.knockback.telemetry;

import ir.minestorm.knockback.api.HitType;
import net.minecraft.server.v1_8_R3.ChatComponentText;
import net.minecraft.server.v1_8_R3.PacketPlayOutChat;
import org.bukkit.ChatColor;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

public final class ActionBarTelemetry {

    public void record(Player victim, HitType type, double hVel, double peakY, int windowMs, int delayTicks) {
        String msg = ChatColor.AQUA + type.name()
                + ChatColor.DARK_GRAY + " | " + ChatColor.WHITE + "H=" + String.format("%.3f", hVel)
                + ChatColor.DARK_GRAY + " | " + ChatColor.WHITE + "Y=" + String.format("%.3f", peakY)
                + ChatColor.DARK_GRAY + " | " + ChatColor.WHITE + windowMs + "ms"
                + ChatColor.DARK_GRAY + " | " + ChatColor.WHITE + delayTicks + "t";
        try {
            PacketPlayOutChat packet = new PacketPlayOutChat(new ChatComponentText(msg), (byte) 2);
            ((CraftPlayer) victim).getHandle().playerConnection.sendPacket(packet);
        } catch (Throwable ignored) {}
    }
}
