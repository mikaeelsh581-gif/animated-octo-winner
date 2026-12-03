package ir.minestorm.knockback.api;

import org.bukkit.configuration.ConfigurationSection;

public final class KnockbackProfile {

    private String name;
    public double horizontal, vertical;
    public double sprintHorizontal, sprintVertical;
    public double wtapHorizontal, wtapVertical;
    public double zestHorizontal, zestVertical, zestAttackerDamping;
    public double airHorizontal, airVertical;

    public KnockbackProfile(String name) { this.name = name; }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }

    public static KnockbackProfile fromSection(String name, ConfigurationSection s) {
        KnockbackProfile p = new KnockbackProfile(name);
        p.horizontal = s.getDouble("horizontal", 0.40);
        p.vertical = s.getDouble("vertical", 0.36);
        p.sprintHorizontal = s.getDouble("sprint-horizontal", 0.48);
        p.sprintVertical = s.getDouble("sprint-vertical", 0.37);
        p.wtapHorizontal = s.getDouble("wtap-horizontal", 0.52);
        p.wtapVertical = s.getDouble("wtap-vertical", 0.38);
        p.zestHorizontal = s.getDouble("zest-horizontal", 0.56);
        p.zestVertical = s.getDouble("zest-vertical", 0.39);
        p.zestAttackerDamping = s.getDouble("zest-attacker-damping", 0.85);
        p.airHorizontal = s.getDouble("air-horizontal", 0.46);
        p.airVertical = s.getDouble("air-vertical", 0.34);
        return p;
    }

    public void writeTo(ConfigurationSection s) {
        s.set("horizontal", horizontal);
        s.set("vertical", vertical);
        s.set("sprint-horizontal", sprintHorizontal);
        s.set("sprint-vertical", sprintVertical);
        s.set("wtap-horizontal", wtapHorizontal);
        s.set("wtap-vertical", wtapVertical);
        s.set("zest-horizontal", zestHorizontal);
        s.set("zest-vertical", zestVertical);
        s.set("zest-attacker-damping", zestAttackerDamping);
        s.set("air-horizontal", airHorizontal);
        s.set("air-vertical", airVertical);
    }
}
