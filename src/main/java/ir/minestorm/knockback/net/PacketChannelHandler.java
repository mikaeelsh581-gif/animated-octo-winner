package ir.minestorm.knockback.net;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import ir.minestorm.knockback.KnockbackSandbox;
import ir.minestorm.knockback.engine.CombatTracker;
import ir.minestorm.knockback.engine.PlayerCombatState;
import net.minecraft.server.v1_8_R3.PacketPlayInEntityAction;
import net.minecraft.server.v1_8_R3.PacketPlayInFlying;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;

public final class PacketChannelHandler extends ChannelDuplexHandler {

    private final KnockbackSandbox plugin;
    private final CombatTracker tracker;
    private final Player player;

    private static Field strafeField;
    static {
        try {
            // PacketPlayInFlying.PacketPlayInLook / Position extend PacketPlayInFlying
            // Strafe lives on a sibling packet (PacketPlayInSteerVehicle), not Flying.
            // We detect strafe direction via PlayerCombatState.lastStrafeSign that the
            // server has already decoded through PacketPlayInEntityAction and movement
            // delta from Flying packets below. Field reserved for future NMS use.
        } catch (Throwable ignored) {}
    }

    public PacketChannelHandler(KnockbackSandbox plugin, CombatTracker tracker, Player player) {
        this.plugin = plugin;
        this.tracker = tracker;
        this.player = player;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        try {
            if (msg instanceof PacketPlayInEntityAction) {
                handleEntityAction((PacketPlayInEntityAction) msg);
            } else if (msg instanceof PacketPlayInFlying) {
                handleFlying((PacketPlayInFlying) msg);
            }
            // PacketPlayInUseEntity is observed implicitly via EntityDamageByEntityEvent on the main thread.
        } catch (Throwable t) {
            // Never break the pipeline on a packet parsing issue
            plugin.getLogger().fine("packet read err: " + t.getMessage());
        }
        super.channelRead(ctx, msg);
    }

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        super.write(ctx, msg, promise);
    }

    private void handleEntityAction(PacketPlayInEntityAction packet) {
        PacketPlayInEntityAction.EnumPlayerAction action = packet.b();
        if (action == null) return;
        PlayerCombatState s = tracker.get(player);
        long now = System.currentTimeMillis();
        switch (action) {
            case START_SPRINTING:
                if (!s.sprinting) {
                    s.sprinting = true;
                    s.lastSprintStartMs = now;
                }
                break;
            case STOP_SPRINTING:
                if (s.sprinting) {
                    s.sprinting = false;
                    s.lastSprintStopMs = now;
                }
                break;
            default:
                break;
        }
    }

    private double lastX = Double.NaN, lastZ = Double.NaN;

    private void handleFlying(PacketPlayInFlying packet) {
        if (!packet.g()) return; // 'hasPos' — mapping may vary; wrap in try above
        double x = packet.a(); // X
        double z = packet.c(); // Z
        if (Double.isNaN(lastX)) { lastX = x; lastZ = z; return; }
        double dx = x - lastX;
        double dz = z - lastZ;
        lastX = x; lastZ = z;

        // Translate world delta into a strafe sign relative to look yaw.
        float yaw = (float) Math.toRadians(player.getLocation().getYaw());
        double rightX = -Math.cos(yaw);
        double rightZ = -Math.sin(yaw);
        double strafeDot = dx * rightX + dz * rightZ;

        byte sign = (byte) (strafeDot > 0.015 ? 1 : (strafeDot < -0.015 ? -1 : 0));
        if (sign != 0 && sign != 0 /* keep */ && sign != /* prev */ 0) {
            // flip detection below
        }

        PlayerCombatState s = tracker.get(player);
        if (sign != 0 && s.lastStrafeSign != 0 && sign != s.lastStrafeSign) {
            s.lastStrafeFlipMs = System.currentTimeMillis();
        }
        if (sign != 0) s.lastStrafeSign = sign;
    }
}
