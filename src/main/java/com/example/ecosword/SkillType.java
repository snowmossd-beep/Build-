package com.example.ecosword;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;

public enum SkillType {
    THUNDER_STRIKE(1, "Lôi Phạt Thiên", Material.LIGHTNING_ROD, 6.0, 8.0, Particle.ELECTRIC_SPARK, Sound.ENTITY_LIGHTNING_BOLT_THUNDER),
    FLAME_NOVA(2, "Hỏa Bạo Vòng", Material.BLAZE_POWDER, 5.5, 7.5, Particle.FLAME, Sound.ENTITY_BLAZE_SHOOT),
    FROST_SHATTER(3, "Hàn Băng Phá", Material.BLUE_ICE, 6.0, 6.5, Particle.SNOWFLAKE, Sound.BLOCK_GLASS_BREAK),
    SHADOW_STEP(4, "Ảnh Độn Truy Kích", Material.ENDER_PEARL, 7.0, 6.0, Particle.PORTAL, Sound.ENTITY_ENDERMAN_TELEPORT),
    WIND_SLASH(5, "Cuồng Phong Trảm", Material.WIND_CHARGE, 4.0, 7.0, Particle.CLOUD, Sound.ENTITY_WIND_CHARGE_WIND_BURST),
    EARTH_QUAKE(6, "Địa Chấn Liệt", Material.HEAVY_CORE, 8.0, 9.0, Particle.EXPLOSION, Sound.ENTITY_GENERIC_EXPLODE),
    VENOM_FANG(7, "Độc Nha Hủ Thực", Material.SPIDER_EYE, 5.0, 5.0, Particle.ITEM_SLIME, Sound.ENTITY_SPIDER_AMBIENT),
    SOLAR_FLARE(8, "Nhật Diệu Liệt Quang", Material.GLOWSTONE_DUST, 6.5, 8.5, Particle.END_ROD, Sound.BLOCK_BEACON_ACTIVATE),
    VOID_RIFT(9, "Hư Không Liệt Phách", Material.ECHO_SHARD, 8.0, 9.5, Particle.SCULK_SOUL, Sound.ENTITY_WARDEN_SONIC_BOOM),
    BLOOD_SIPHON(10, "Huyết Thực Hồi Sinh", Material.REDSTONE, 5.5, 6.0, Particle.DAMAGE_INDICATOR, Sound.ENTITY_PLAYER_HURT),
    STAR_FALL(11, "Tinh Thạch Giáng Thế", Material.AMETHYST_SHARD, 7.5, 8.5, Particle.WITCH, Sound.BLOCK_AMETHYST_BLOCK_CHIME),
    AEGIS_WARD(12, "Thánh Thuẫn Hộ Thể", Material.TOTEM_OF_UNDYING, 10.0, 0.0, Particle.TOTEM_OF_UNDYING, Sound.ITEM_TOTEM_USE),
    GRAVITY_PULL(13, "Trọng Lực Hút Hồn", Material.LODESTONE, 7.0, 5.5, Particle.REVERSE_PORTAL, Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE),
    SONIC_ROAR(14, "Âm Ba Chấn Phá", Material.GOAT_HORN, 6.5, 7.5, Particle.SONIC_BOOM, Sound.ENTITY_WARDEN_SONIC_CHARGE),
    MAGMA_SURGE(15, "Dung Nham Trào Dâng", Material.MAGMA_CREAM, 6.0, 7.5, Particle.LAVA, Sound.BLOCK_LAVA_POP),
    STORM_VORTEX(16, "Bão Tố Cuộn Trào", Material.TRIDENT, 7.0, 8.0, Particle.SPLASH, Sound.ITEM_TRIDENT_THUNDER),
    SOUL_REAP(17, "Đoạt Hồn Trảm", Material.SOUL_LANTERN, 6.5, 9.0, Particle.SOUL, Sound.PARTICLE_SOUL_ESCAPE),
    CELESTIAL_JUDGMENT(18, "Thiên Phán Chí Tôn", Material.NETHER_STAR, 12.0, 12.0, Particle.FIREWORK, Sound.UI_TOAST_CHALLENGE_COMPLETE);

    private final int id;
    private final String displayName;
    private final Material catalystItem;
    private final double cooldownSeconds;
    private final double damage;
    private final Particle particle;
    private final Sound sound;

    SkillType(int id, String displayName, Material catalystItem, double cooldownSeconds, double damage, Particle particle, Sound sound) {
        this.id = id;
        this.displayName = displayName;
        this.catalystItem = catalystItem;
        this.cooldownSeconds = cooldownSeconds;
        this.damage = damage;
        this.particle = particle;
        this.sound = sound;
    }

    public int getId() { return id; }
    public String getDisplayName() { return displayName; }
    public Material getCatalystItem() { return catalystItem; }
    public double getCooldownSeconds() { return cooldownSeconds; }
    public double getDamage() { return damage; }
    public Particle getParticle() { return particle; }
    public Sound getSound() { return sound; }

    public static SkillType byId(int id) {
        for (SkillType s : values()) {
            if (s.id == id) return s;
        }
        return THUNDER_STRIKE;
    }

    public static SkillType byCatalyst(Material material) {
        for (SkillType s : values()) {
            if (s.catalystItem == material) return s;
        }
        return null;
    }
}
