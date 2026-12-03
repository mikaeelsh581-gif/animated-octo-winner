KnockbackSandbox

Custom competitive-PvP knockback engine for Minecraft 1.8.8 / 1.8.9 (Spigot, PandaSpigot, CarbonSpigot).

Features
- Custom KB formula with Normal / Sprint / W-Tap / Zest-Tap detection via Netty packet inspection.
- Direct NMS PacketPlayOutEntityVelocity — eliminates the "relog KB bug" and native velocity drift.
- Airborne tuning, altitude multiplier, vertical cap, friction divider, projectile and Knockback/Punch enchantment scaling.
- 54-slot in-game GUI (/kb gui) for live editing: ±0.02 (±0.005 with Shift), ±1 tick, ±10/±5 ms, instant profile swap.
- 5 built-in profiles: zest-pvp, bedwars, buildffa, sumo, combo.
- NMS sparring dummy (/kbtest static|strafe) with action-bar telemetry: Hit Type | H-Vel | Peak-Y | Window (ms) | Delay.
- Public API: KnockbackSandboxAPI for other plugins.

Build
Requires JDK 8 and Maven 3.6+.
mvn clean package

Output: target/KnockbackSandbox-1.0.0.jar.

CI builds on every push via .github/workflows/build.yml.

Commands

Command	Permission	Description
/kb or /kb gui	kbsandbox.admin	Open live editor GUI
/kb profile <name>	kbsandbox.admin	Switch active profile
/kb reload	kbsandbox.admin	Reload config and profiles
/kbtest static	kbsandbox.test	Spawn static sparring dummy
/kbtest strafe	kbsandbox.test	Spawn strafing & trading dummy
/kbtest clear	kbsandbox.test	Remove your dummy

Config
Edit plugins/KnockbackSandbox/config.yml and profiles.yml, then /kb reload.
