package dev.zheki_4_ka.stoneCutterPlusPlus;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import dev.zheki_4_ka.stoneCutterPlusPlus.compat.SoundHelper;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class StoneCutterListener implements Listener {

    private static final int PENDING_ITEM_TIMEOUT_TICKS = 100;

    private final StoneCutterPlusPlus plugin;
    private final RecipeManager recipeManager;
    private final StoneCutterConfig config;

    private final Set<UUID> processedItems = new HashSet<>();
    private final Set<UUID> pendingItems = new HashSet<>();

    private BukkitTask damageTask;
    private BukkitTask randomCraftTask;

    public StoneCutterListener(
            StoneCutterPlusPlus plugin,
            RecipeManager recipeManager,
            StoneCutterConfig config
    ) {
        this.plugin = plugin;
        this.recipeManager = recipeManager;
        this.config = config;
    }

    public void startTasks() {
        stopTasks();

        if (config.isDamageEnabled()) {
            int interval = Math.max(1, config.getDamageIntervalTicks());

            damageTask = Bukkit.getScheduler().runTaskTimer(
                    plugin,
                    this::applyDamageToEntitiesOnStonecutters,
                    interval,
                    interval
            );
        }

        if (config.isRandomCraftEnabled()) {
            randomCraftTask = Bukkit.getScheduler().runTaskTimer(
                    plugin,
                    this::processPendingItems,
                    1L,
                    1L
            );
        }
    }

    public void stopTasks() {
        if (damageTask != null) {
            damageTask.cancel();
            damageTask = null;
        }

        if (randomCraftTask != null) {
            randomCraftTask.cancel();
            randomCraftTask = null;
        }

        pendingItems.clear();
    }

    private void applyDamageToEntitiesOnStonecutters() {
        if (!config.isDamageEnabled()) {
            return;
        }

        for (LivingEntity entity : Bukkit.getWorlds().stream()
                .flatMap(world -> world.getLivingEntities().stream())
                .toList()) {

            if (!entity.isValid() || entity.isDead()) {
                continue;
            }

            if (getStonecutterBelow(entity.getLocation()) == null) {
                continue;
            }

            applyDamage(entity);
        }
    }

    private void applyDamage(LivingEntity entity) {
        entity.damage(
                config.getDamageAmount(),
                DamageSource.builder(DamageType.GENERIC).build()
        );

        if (config.isDamageSoundEnabled()) {
            entity.getWorld().playSound(
                    entity.getLocation(),
                    SoundHelper.STONECUTTER_RESULT,
                    config.getDamageSoundVolume(),
                    config.getDamageSoundPitch()
            );
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        if (!config.isRandomCraftEnabled()) {
            return;
        }

        pendingItems.add(event.getEntity().getUniqueId());
    }

    private void processPendingItems() {
        if (!config.isRandomCraftEnabled()) {
            return;
        }

        Iterator<UUID> iterator = pendingItems.iterator();

        while (iterator.hasNext()) {
            UUID itemId = iterator.next();

            Entity entity = Bukkit.getEntity(itemId);

            if (!(entity instanceof Item item) || !item.isValid() || item.isDead()) {
                iterator.remove();
                continue;
            }

            if (item.getTicksLived() < config.getRandomCraftCheckDelayTicks()) {
                continue;
            }

            if (item.getTicksLived() > PENDING_ITEM_TIMEOUT_TICKS) {
                iterator.remove();
                continue;
            }

            if (getStonecutterBelow(item.getLocation()) == null) {
                continue;
            }

            if (processItem(item)) {
                iterator.remove();
            }
        }
    }

    private boolean processItem(Item item) {
        if (processedItems.contains(item.getUniqueId())) {
            return true;
        }

        ItemStack input = item.getItemStack();
        Material inputMaterial = input.getType();

        List<ItemStack> outputs = recipeManager.getRandomOutputs(inputMaterial);

        if (outputs.isEmpty()) {
            return false;
        }

        processedItems.add(item.getUniqueId());

        ItemStack output = outputs.get(
                ThreadLocalRandom.current().nextInt(outputs.size())
        ).clone();

        output.setAmount(output.getAmount() * input.getAmount());

        Location dropLocation = item.getLocation();
        item.remove();

        item.getWorld().dropItemNaturally(dropLocation, output);

        if (config.isRandomCraftSoundEnabled()) {
            item.getWorld().playSound(
                    dropLocation,
                    SoundHelper.STONECUTTER_RESULT,
                    config.getRandomCraftSoundVolume(),
                    config.getRandomCraftSoundPitch()
            );
        }

        return true;
    }

    private Block getStonecutterBelow(Location location) {
        Block block = location.getBlock();

        if (block.getType() == Material.STONECUTTER) {
            return block;
        }

        Block below = block.getRelative(BlockFace.DOWN);

        if (below.getType() == Material.STONECUTTER) {
            return below;
        }

        Block offsetBelow = location.clone().subtract(0, 0.2, 0).getBlock();

        if (offsetBelow.getType() == Material.STONECUTTER) {
            return offsetBelow;
        }

        return null;
    }
}
