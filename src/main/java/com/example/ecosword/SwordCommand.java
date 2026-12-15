package com.example.ecosword;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class SwordCommand implements CommandExecutor, TabCompleter {
    private final SkillEngine engine;

    public SwordCommand(SkillEngine engine) {
        this.engine = engine;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Lenh nay chi danh cho nguoi choi.");
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("give")) {
            if (!player.hasPermission("ecosword.admin")) {
                player.sendMessage(Component.text("Bạn không có quyền nhận EcoSword!", NamedTextColor.RED));
                return true;
            }
            player.getInventory().addItem(engine.createEcoSword(SkillType.THUNDER_STRIKE));
            player.sendMessage(Component.text("Bạn đã nhận được Eco Sword — Huyền Thoại!", NamedTextColor.GOLD));
            return true;
        }

        if (args[0].equalsIgnoreCase("gui")) {
            ItemStack hand = player.getInventory().getItemInMainHand();
            if (!engine.isEcoSword(hand)) {
                player.sendMessage(Component.text("Hãy cầm Eco Sword trên tay chính!", NamedTextColor.RED));
                return true;
            }
            engine.openSkillGui(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("list")) {
            player.sendMessage(Component.text("=== Danh sách 18 Skill EcoSword ===", NamedTextColor.GOLD));
            for (SkillType s : SkillType.values()) {
                player.sendMessage(Component.text("#" + s.getId() + " " + s.getDisplayName()
                        + " | Item: " + s.getCatalystItem().name()
                        + " | CD: " + s.getCooldownSeconds() + "s", NamedTextColor.AQUA));
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("skill") && args.length >= 2) {
            ItemStack hand = player.getInventory().getItemInMainHand();
            if (!engine.isEcoSword(hand)) {
                player.sendMessage(Component.text("Hãy cầm Eco Sword trên tay chính!", NamedTextColor.RED));
                return true;
            }
            try {
                int id = Integer.parseInt(args[1]);
                if (id < 1 || id > 18) throw new NumberFormatException();
                SkillType skill = SkillType.byId(id);
                engine.setActiveSkill(hand, skill);
                player.sendMessage(Component.text("Đã chọn skill #" + id + ": " + skill.getDisplayName()
                        + " (Item: " + skill.getCatalystItem().name() + ")", NamedTextColor.GREEN));
            } catch (NumberFormatException e) {
                player.sendMessage(Component.text("Vui lòng nhập số từ 1 đến 18.", NamedTextColor.RED));
            }
            return true;
        }

        player.sendMessage(Component.text("Sử dụng: /ecosword [give | gui | skill <1-18> | list]", NamedTextColor.YELLOW));
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        List<String> list = new ArrayList<>();
        if (args.length == 1) {
            list.addAll(List.of("give", "gui", "skill", "list"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("skill")) {
            for (int i = 1; i <= 18; i++) list.add(String.valueOf(i));
        }
        return list;
    }
}
