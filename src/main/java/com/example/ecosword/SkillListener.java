package com.example.ecosword;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class SkillListener implements Listener {
    private final EcoSwordPlugin plugin;
    private final SkillEngine engine;

    public SkillListener(EcoSwordPlugin plugin, SkillEngine engine) {
        this.plugin = plugin;
        this.engine = engine;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (!engine.isEcoSword(item)) return;

        Action action = event.getAction();
        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            event.setCancelled(true);
            if (player.isSneaking()) {
                engine.openSkillGui(player);
            } else {
                engine.triggerSkill(player, item);
            }
        } else if ((action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) && player.isSneaking()) {
            event.setCancelled(true);
            engine.cycleSkill(player, item);
        }
    }

    @EventHandler
    public void onGuiClick(InventoryClickEvent event) {
        if (!event.getView().title().equals(SkillEngine.GUI_TITLE)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;

        int slot = event.getRawSlot();
        if (slot < 0 || slot >= SkillType.values().length) return;

        ItemStack hand = player.getInventory().getItemInMainHand();
        if (!engine.isEcoSword(hand)) {
            player.closeInventory();
            player.sendMessage(Component.text("Hãy cầm Eco Sword trên tay chính!", NamedTextColor.RED));
            return;
        }

        SkillType selected = SkillType.byId(slot + 1);
        engine.setActiveSkill(hand, selected);
        player.closeInventory();
        player.sendActionBar(Component.text("Đã chọn skill #" + selected.getId() + ": " + selected.getDisplayName()
                + " [" + selected.getCatalystItem().name() + "]", NamedTextColor.GREEN));
    }
}
