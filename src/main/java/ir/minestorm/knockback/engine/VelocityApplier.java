package ir.minestorm.knockback.engine;

import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityVelocity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

/** Sends velocity directly via NMS packet, bypassing Bukkit's PlayerVelocityEvent. */
public final class VelocityApplier {

    public void apply(Player player, Vector v) {
        // Native velocity encoding: short = value * 8000, clamped.
        double mx = clamp(v.getX());
        double my = clamp(v.getY());
        double mz = clamp(v.getZ());
        PacketPlayOutEntityVelocity packet = new PacketPlayOutEntityVelocity(
                player.getEntityId(),
                mx, my, mz
        );
        send(player, packet);
        // Mirror onto Bukkit entity so server-side physics is in sync next tick.
        player.setVelocity(new Vector(mx, my, mz));
    }

    private double clamp(double v) {
        double max = 3.9;
        if (v > max) return max;
        if (v < -max) return -max;
        return v;
    }

    private void send(Player p, Packet<?> packet) {
        ((CraftPlayer) p).getHandle().playerConnection.sendPacket(packet);
    }
}
