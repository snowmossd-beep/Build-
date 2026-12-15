package com.example.ecosword;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class EcoSwordPlugin extends JavaPlugin {
    private SkillEngine skillEngine;

    @Override
    public void onEnable() {
        this.skillEngine = new SkillEngine(this);
        getServer().getPluginManager().registerEvents(new SkillListener(this, skillEngine), this);

        PluginCommand cmd = getCommand("ecosword");
        if (cmd != null) {
            SwordCommand executor = new SwordCommand(skillEngine);
            cmd.setExecutor(executor);
            cmd.setTabCompleter(executor);
        }

        getLogger().info("EcoSword v1.1.0 (MC 1.21.11) da kich hoat | Folia/Canvas: " + FoliaHelper.isFolia());
    }

    public SkillEngine getSkillEngine() {
        return skillEngine;
    }
}
