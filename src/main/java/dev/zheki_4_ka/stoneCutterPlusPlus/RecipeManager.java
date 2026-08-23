package dev.zheki_4_ka.stoneCutterPlusPlus;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.StonecuttingRecipe;

import java.io.File;
import java.util.*;

public class RecipeManager {

    private final StoneCutterPlusPlus plugin;

    private final Map<Material, List<ItemStack>> randomOutputs = new HashMap<>();

    private final Set<NamespacedKey> registeredKeys = new HashSet<>();

    public RecipeManager(StoneCutterPlusPlus plugin) {
        this.plugin = plugin;
    }

    public void load() {
        clear();

        loadFile(new File(plugin.getDataFolder(), "builtin-recipes.yml"), "builtin");
        loadFile(new File(plugin.getDataFolder(), "custom-recipes.yml"), "custom");

        plugin.getLogger().info(
                "Loaded " + registeredKeys.size() + " StoneCutter++ recipes."
        );
    }

    private void loadFile(File file, String namespacePrefix) {

        if (!file.exists()) {
            plugin.getLogger().warning(
                    "Recipe file does not exist: " + file.getName()
            );
            return;
        }

        FileConfiguration config = YamlConfiguration.loadConfiguration(file);

        ConfigurationSection recipes =
                config.getConfigurationSection("recipes");

        if (recipes == null) {
            return;
        }

        for (String recipeId : recipes.getKeys(false)) {

            ConfigurationSection recipe =
                    recipes.getConfigurationSection(recipeId);

            if (recipe == null) {
                continue;
            }

            String inputName = recipe.getString("input");

            if (inputName == null) {
                plugin.getLogger().warning(
                        "Recipe '" + recipeId + "' has no input."
                );
                continue;
            }

            Material input;

            try {
                input = Material.valueOf(inputName.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException exception) {
                plugin.getLogger().warning(
                        "Unknown input material '" + inputName +
                                "' in recipe '" + recipeId + "'."
                );
                continue;
            }

            List<Map<?, ?>> outputs =
                    recipe.getMapList("outputs");

            if (outputs.isEmpty()) {
                plugin.getLogger().warning(
                        "Recipe '" + recipeId + "' has no outputs."
                );
                continue;
            }

            int outputIndex = 0;

            for (Map<?, ?> output : outputs) {

                Object materialObject = output.get("material");

                if (!(materialObject instanceof String materialName)) {
                    continue;
                }

                Material material;

                try {
                    material = Material.valueOf(
                            materialName.toUpperCase(Locale.ROOT)
                    );
                } catch (IllegalArgumentException exception) {

                    plugin.getLogger().warning(
                            "Unknown output material '" +
                                    materialName +
                                    "' in recipe '" +
                                    recipeId +
                                    "'."
                    );

                    continue;
                }

                int amount = 1;

                Object amountObject = output.get("amount");

                if (amountObject instanceof Number number) {
                    amount = number.intValue();
                }

                if (amount <= 0) {
                    plugin.getLogger().warning(
                            "Invalid amount in recipe '" +
                                    recipeId + "'."
                    );
                    continue;
                }

                ItemStack result = new ItemStack(material, amount);

                String keyString =
                        namespacePrefix +
                                "_" +
                                recipeId +
                                "_" +
                                outputIndex;

                NamespacedKey key =
                        new NamespacedKey(plugin, keyString);

                StonecuttingRecipe stonecuttingRecipe =
                        new StonecuttingRecipe(
                                key,
                                result,
                                input
                        );

                Bukkit.addRecipe(stonecuttingRecipe);

                registeredKeys.add(key);

                randomOutputs
                        .computeIfAbsent(input, ignored -> new ArrayList<>())
                        .add(result.clone());

                outputIndex++;
            }
        }
    }

    private void clear() {

        for (NamespacedKey key : registeredKeys) {
            Bukkit.removeRecipe(key);
        }

        registeredKeys.clear();
        randomOutputs.clear();
    }

    public List<ItemStack> getRandomOutputs(Material input) {

        List<ItemStack> outputs = randomOutputs.get(input);

        if (outputs == null || outputs.isEmpty()) {
            return List.of();
        }

        return Collections.unmodifiableList(outputs);
    }

    public void reload() {
        load();
    }
}