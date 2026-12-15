package com.example.ecosword;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SkillEngine {
    private final EcoSwordPlugin plugin;
    private final NamespacedKey swordKey;
    private final NamespacedKey skillKey;
    private final Map<String, Long> cooldowns = new ConcurrentHashMap<>();

    public static final Component GUI_TITLE = Component.text("Eco Sword — Chọn Kỹ Năng (1-18)", NamedTextColor.GOLD, TextDecoration.BOLD);

    public SkillEngine(EcoSwordPlugin plugin) {
        this.plugin = plugin;
        this.swordKey = new NamespacedKey(plugin, "eco_sword");
        this.skillKey = new NamespacedKey(plugin, "active_skill");
    }

    public boolean isEcoSword(ItemStack item) {
        if (item == null || item.getType() != Material.NETHERITE_SWORD || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(swordKey, PersistentDataType.BYTE);
    }

    public SkillType getActiveSkill(ItemStack item) {
        if (!isEcoSword(item)) return SkillType.THUNDER_STRIKE;
        Integer id = item.getItemMeta().getPersistentDataContainer().get(skillKey, PersistentDataType.INTEGER);
        return SkillType.byId(id == null ? 1 : id);
    }

    public ItemStack createEcoSword(SkillType skill) {
        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = sword.getItemMeta();
        meta.displayName(Component.text("Eco Sword — Huyền Thoại", NamedTextColor.GOLD, TextDecoration.BOLD));
        meta.getPersistentDataContainer().set(swordKey, PersistentDataType.BYTE, (byte) 1);
        sword.setItemMeta(meta);
        setActiveSkill(sword, skill);
        return sword;
    }

    public void setActiveSkill(ItemStack sword, SkillType skill) {
        if (!isEcoSword(sword)) return;
        ItemMeta meta = sword.getItemMeta();
        meta.getPersistentDataContainer().set(skillKey, PersistentDataType.INTEGER, skill.getId());

        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("Kỹ năng hiện tại: ", NamedTextColor.GRAY)
                .append(Component.text("#" + skill.getId() + " " + skill.getDisplayName(), NamedTextColor.AQUA)));
        lore.add(Component.text("Vật phẩm kích hoạt: ", NamedTextColor.GRAY)
                .append(Component.text(skill.getCatalystItem().name(), NamedTextColor.YELLOW)));
        lore.add(Component.text("Chuột phải: Tung kỹ năng", NamedTextColor.GREEN));
        lore.add(Component.text("Shift + Chuột trái: Chuyển sang skill kế tiếp", NamedTextColor.LIGHT_PURPLE));
        lore.add(Component.text("Shift + Chuột phải: Mở bảng chọn 18 kỹ năng", NamedTextColor.GOLD));
        lore.add(Component.text("Cầm item kích hoạt ở tay phụ: Tự động đồng bộ", NamedTextColor.DARK_AQUA));
        meta.lore(lore);
        sword.setItemMeta(meta);
    }

    public void openSkillGui(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, GUI_TITLE);
        for (SkillType skill : SkillType.values()) {
            ItemStack icon = new ItemStack(skill.getCatalystItem());
            ItemMeta meta = icon.getItemMeta();
            meta.displayName(Component.text("#" + skill.getId() + " " + skill.getDisplayName(), NamedTextColor.GOLD, TextDecoration.BOLD));
            List<Component> lore = List.of(
                    Component.text("Item kích hoạt: " + skill.getCatalystItem().name(), NamedTextColor.YELLOW),
                    Component.text("Sát thương cơ bản: " + skill.getDamage(), NamedTextColor.RED),
                    Component.text("Hồi chiêu: " + skill.getCooldownSeconds() + "s", NamedTextColor.AQUA),
                    Component.text("Nhấn để trang bị cho Eco Sword", NamedTextColor.GREEN)
            );
            meta.lore(lore);
            meta.getPersistentDataContainer().set(skillKey, PersistentDataType.INTEGER, skill.getId());
            icon.setItemMeta(meta);
            gui.setItem(skill.getId() - 1, icon);
        }
        player.openInventory(gui);
    }

    public void cycleSkill(Player player, ItemStack sword) {
        SkillType current = getActiveSkill(sword);
        int nextId = (current.getId() % SkillType.values().length) + 1;
        SkillType next = SkillType.byId(nextId);
        setActiveSkill(sword, next);
        player.sendActionBar(Component.text("Đã đổi sang: #" + next.getId() + " " + next.getDisplayName()
                + " [" + next.getCatalystItem().name() + "]", NamedTextColor.GOLD));
    }

    public void triggerSkill(Player player, ItemStack sword) {
        ItemStack offHand = player.getInventory().getItemInOffHand();
        SkillType offHandSkill = SkillType.byCatalyst(offHand.getType());
        if (offHandSkill != null && offHandSkill != getActiveSkill(sword)) {
            setActiveSkill(sword, offHandSkill);
        }

        SkillType skill = getActiveSkill(sword);
        if (!player.hasPermission("ecosword.admin") && !hasCatalyst(player, skill.getCatalystItem())) {
            player.sendActionBar(Component.text("Cần có vật phẩm [" + skill.getCatalystItem().name() + "] trong túi đồ để kích hoạt!", NamedTextColor.RED));
            return;
        }

        String cdKey = player.getUniqueId() + ":" + skill.getId();
        long now = System.currentTimeMillis();
        Long expire = cooldowns.get(cdKey);
        if (expire != null && expire > now) {
            double remain = (expire - now) / 1000.0;
            player.sendActionBar(Component.text(String.format("Hồi chiêu %s: %.1fs", skill.getDisplayName(), remain), NamedTextColor.RED));
            return;
        }

        cooldowns.put(cdKey, now + (long) (skill.getCooldownSeconds() * 1000L));
        executeSkillEffect(player, skill);
        player.sendActionBar(Component.text("KÍCH HOẠT: " + skill.getDisplayName() + "!", NamedTextColor.AQUA, TextDecoration.BOLD));
    }

    private boolean hasCatalyst(Player player, Material mat) {
        return player.getInventory().contains(mat) || player.getInventory().getItemInOffHand().getType() == mat;
    }

    private void executeSkillEffect(Player player, SkillType skill) {
        Location origin = player.getLocation();
        World world = player.getWorld();
        Vector dir = origin.getDirection().normalize();

        world.playSound(origin, skill.getSound(), 1.2f, 1.0f);
        world.spawnParticle(skill.getParticle(), origin.clone().add(0, 1.2, 0), 35, 1.2, 0.8, 1.2, 0.1);

        switch (skill) {
            case THUNDER_STRIKE -> {
                Location targetLoc = getTargetLocation(player, 14);
                FoliaHelper.runLocation(plugin, targetLoc, () -> {
                    world.strikeLightningEffect(targetLoc);
                    damageArea(player, targetLoc, 4.5, skill.getDamage(), null);
                });
            }
            case FLAME_NOVA -> damageArea(player, origin, 5.5, skill.getDamage(), target -> target.setFireTicks(80));
            case FROST_SHATTER -> damageArea(player, origin, 5.5, skill.getDamage(), target -> {
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 3));
                target.setFreezeTicks(140);
            });
            case SHADOW_STEP -> {
                Location blink = getTargetLocation(player, 10);
                blink.setDirection(dir);
                player.teleportAsync(blink).thenRun(() ->
                        FoliaHelper.runEntity(plugin, player, () ->
                                damageArea(player, player.getLocation(), 4.0, skill.getDamage(), null)
                        )
                );
            }
            case WIND_SLASH -> {
                player.setVelocity(dir.clone().multiply(1.35).setY(0.45));
                damageArea(player, origin.clone().add(dir.multiply(2.5)), 4.5, skill.getDamage(),
                        target -> target.setVelocity(dir.clone().multiply(1.4).setY(0.5)));
            }
            case EARTH_QUAKE -> damageArea(player, origin, 6.5, skill.getDamage(), target -> {
                target.setVelocity(new Vector(0, 0.85, 0));
                target.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 80, 1));
            });
            case VENOM_FANG -> damageArea(player, origin.clone().add(dir.multiply(2.5)), 4.5, skill.getDamage(),
                    target -> target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 100, 1)));
            case SOLAR_FLARE -> damageArea(player, origin, 6.0, skill.getDamage(), target -> {
                target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0));
                target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 120, 0));
            });
            case VOID_RIFT -> {
                Location rift = getTargetLocation(player, 12);
                damageArea(player, rift, 5.0, skill.getDamage(),
                        target -> target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 80, 1)));
            }
            case BLOOD_SIPHON -> damageArea(player, origin, 5.0, skill.getDamage(), target -> {
                AttributeInstance maxHpAttr = player.getAttribute(Attribute.MAX_HEALTH);
                double maxHp = maxHpAttr != null ? maxHpAttr.getValue() : 20.0;
                player.setHealth(Math.min(maxHp, player.getHealth() + 2.0));
            });
            case STAR_FALL -> {
                Location starLoc = getTargetLocation(player, 14);
                FoliaHelper.runEntityLater(plugin, player, () -> {
                    world.spawnParticle(Particle.EXPLOSION_EMITTER, starLoc, 3);
                    damageArea(player, starLoc, 5.5, skill.getDamage(), null);
                }, 10L);
            }
            case AEGIS_WARD -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 160, 2));
                player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 120, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 80, 1));
            }
            case GRAVITY_PULL -> {
                Location center = origin.clone().add(dir.multiply(4.0));
                damageArea(player, center, 7.0, skill.getDamage(), target -> {
                    Vector pull = center.toVector().subtract(target.getLocation().toVector()).normalize().multiply(1.1);
                    target.setVelocity(pull);
                });
            }
            case SONIC_ROAR -> {
                for (int i = 1; i <= 10; i++) {
                    Location point = origin.clone().add(0, 1.2, 0).add(dir.clone().multiply(i * 1.2));
                    world.spawnParticle(skill.getParticle(), point, 1);
                    damageArea(player, point, 2.2, skill.getDamage() * 0.4, null);
                }
            }
            case MAGMA_SURGE -> damageArea(player, origin, 5.5, skill.getDamage(), target -> {
                target.setFireTicks(100);
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1));
            });
            case STORM_VORTEX -> damageArea(player, origin, 6.0, skill.getDamage(), target -> {
                target.setVelocity(new Vector(0, 1.0, 0));
                world.strikeLightningEffect(target.getLocation());
            });
            case SOUL_REAP -> damageArea(player, origin.clone().add(dir.multiply(2.5)), 4.5, skill.getDamage(), target -> {
                target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 100, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 80, 1));
            });
            case CELESTIAL_JUDGMENT -> {
                Location targetLoc = getTargetLocation(player, 15);
                FoliaHelper.runLocation(plugin, targetLoc, () -> {
                    world.strikeLightningEffect(targetLoc);
                    world.spawnParticle(Particle.EXPLOSION_EMITTER, targetLoc, 4);
                    damageArea(player, targetLoc, 7.5, skill.getDamage(), target -> {
                        target.setFireTicks(100);
                        target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 160, 0));
                    });
                });
            }
        }
    }

    private Location getTargetLocation(Player player, int maxDist) {
        var block = player.getTargetBlockExact(maxDist);
        if (block != null) {
            return block.getLocation().add(0.5, 1.0, 0.5);
        }
        return player.getLocation().add(player.getLocation().getDirection().normalize().multiply(maxDist));
    }

    private interface TargetAction {
        void apply(LivingEntity target);
    }

    private void damageArea(Player caster, Location center, double radius, double amount, TargetAction extra) {
        for (Entity entity : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (entity instanceof LivingEntity target && !entity.getUniqueId().equals(caster.getUniqueId())) {
                FoliaHelper.runEntity(plugin, target, () -> {
                    if (!target.isDead() && target.isValid()) {
                        target.damage(amount, caster);
                        if (extra != null) {
                            extra.apply(target);
                        }
                    }
                });
            }
        }
    }
    }
