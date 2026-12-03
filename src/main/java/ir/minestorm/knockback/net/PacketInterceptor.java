package ir.minestorm.knockback.net;

import io.netty.channel.Channel;
import io.netty.channel.ChannelPipeline;
import ir.minestorm.knockback.KnockbackSandbox;
import ir.minestorm.knockback.engine.CombatTracker;
import net.minecraft.server.v1_8_R3.NetworkManager;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

public final class PacketInterceptor {

    public static final String HANDLER_NAME = "kbsandbox_handler";

    private final KnockbackSandbox plugin;
    private final CombatTracker tracker;

    public PacketInterceptor(KnockbackSandbox plugin, CombatTracker tracker) {
        this.plugin = plugin;
        this.tracker = tracker;
    }

    public void inject(Player player) {
        try {
            NetworkManager nm = ((CraftPlayer) player).getHandle().playerConnection.networkManager;
            Channel channel = nm.channel;
            if (channel == null) return;
            ChannelPipeline pipe = channel.pipeline();
            if (pipe.get(HANDLER_NAME) != null) return;
            pipe.addBefore("packet_handler", HANDLER_NAME, new PacketChannelHandler(plugin, tracker, player));
        } catch (Throwable t) {
            plugin.getLogger().warning("Failed to inject " + player.getName() + ": " + t.getMessage());
        }
    }

    public void uninject(Player player) {
        try {
            NetworkManager nm = ((CraftPlayer) player).getHandle().playerConnection.networkManager;
            Channel channel = nm.channel;
            if (channel == null) return;
            ChannelPipeline pipe = channel.pipeline();
            if (pipe.get(HANDLER_NAME) != null) {
                pipe.remove(HANDLER_NAME);
            }
        } catch (Throwable ignored) {}
    }
}
