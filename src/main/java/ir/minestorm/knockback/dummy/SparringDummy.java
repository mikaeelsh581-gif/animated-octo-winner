package ir.minestorm.knockback.dummy;

import com.mojang.authlib.GameProfile;
import ir.minestorm.knockback.KnockbackSandbox;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityDestroy;
import net.minecraft.server.v1_8_R3.PacketPlayOutNamedEntitySpawn;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction;
import net.minecraft.server.v1_8_R3.PlayerInteractManager;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftServer;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class SparringDummy {

    private final KnockbackSandbox plugin;
    private final Player owner;
    private final DummyMode mode;
    private EntityPlayer nmsEntity;
    private int strafeDirection = 1;
    private int tickCount = 0;

    public SparringDummy(KnockbackSandbox plugin, Player owner, DummyMode mode) {
        this.plugin = plugin;
        this.owner = owner;
        this.mode = mode;
    }

    public void spawn() {
        Location loc = owner.getLocation().clone().add(owner.getLocation().getDirection().multiply(2.5));
        MinecraftServer server = ((CraftServer) owner.getServer()).getServer();
        WorldServer world = ((CraftWorld) loc.getWorld()).getHandle();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "KBDummy");
        this.nmsEntity = new EntityPlayer(server, world, profile, new PlayerInteractManager(world));
        nmsEntity.setPositionRotation(loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());

        CraftPlayer cp = ((CraftPlayer) owner);
        cp.getHandle().playerConnection.sendPacket(new PacketPlayOutPlayerInfo(EnumPlayerInfoAction.ADD_PLAYER, nmsEntity));
        cp.getHandle().playerConnection.sendPacket(new PacketPlayOutNamedEntitySpawn(nmsEntity));
    }

    public void despawn() {
        if (nmsEntity == null) return;
        CraftPlayer cp = ((CraftPlayer) owner);
        cp.getHandle().playerConnection.sendPacket(new PacketPlayOutPlayerInfo(EnumPlayerInfoAction.REMOVE_PLAYER, nmsEntity));
        cp.getHandle().playerConnection.sendPacket(new PacketPlayOutEntityDestroy(nmsEntity.getId()));
        nmsEntity = null;
    }

    public void tick() {
        if (nmsEntity == null) return;
        tickCount++;
        if (mode == DummyMode.STRAFE_AND_TRADE && tickCount % 10 == 0) {
            strafeDirection = -strafeDirection;
            double offsetX = strafeDirection * 0.3;
            nmsEntity.setPositionRotation(
                    nmsEntity.locX + offsetX,
                    nmsEntity.locY,
                    nmsEntity.locZ,
                    nmsEntity.yaw,
                    nmsEntity.pitch
            );
        }
    }

    public int getEntityId() { return nmsEntity == null ? -1 : nmsEntity.getId(); }
    public Player getOwner() { return owner; }
    public DummyMode getMode() { return mode; }
}
