package dev.zheki_4_ka.stoneCutterPlusPlus;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class StoneCutterPlusPlus extends JavaPlugin {

    private StoneCutterConfig stoneCutterConfig;
    private RecipeManager recipeManager;
    private StoneCutterListener stoneCutterListener;

    @Override
    public void onEnable() {
        saveDefaultFiles();

        stoneCutterConfig = new StoneCutterConfig(this);
        stoneCutterConfig.load();

        recipeManager = new RecipeManager(this);
        recipeManager.load();

        stoneCutterListener = new StoneCutterListener(
                this,
                recipeManager,
                stoneCutterConfig
        );

        getServer().getPluginManager().registerEvents(
                stoneCutterListener,
                this
        );

        stoneCutterListener.startTasks();

        getLogger().info("StoneCutter++ enabled.");
    }

    @Override
    public void onDisable() {
        if (stoneCutterListener != null) {
            stoneCutterListener.stopTasks();
        }

        getLogger().info("StoneCutter++ disabled.");
    }

    private void saveDefaultFiles() {
        saveDefaultConfig();

        if (!getDataFolder().exists()) {
            if (!getDataFolder().mkdirs()) {
                getLogger().warning(
                        "Failed to create plugin data folder."
                );
            }
        }

        saveResourceIfMissing("builtin-recipes.yml");
        saveResourceIfMissing("custom-recipes.yml");
    }

    private void saveResourceIfMissing(String fileName) {
        File file = new File(getDataFolder(), fileName);

        if (!file.exists()) {
            saveResource(fileName, false);
        }
    }
}
