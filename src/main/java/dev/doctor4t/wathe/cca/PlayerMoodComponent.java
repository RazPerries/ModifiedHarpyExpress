package dev.doctor4t.wathe.cca;

import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.client.WatheClient;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheDataComponentTypes;
import dev.doctor4t.wathe.index.tag.WatheItemTags;
import dev.doctor4t.wathe.item.ItemWithSkin;
import dev.doctor4t.wathe.util.TaskCompletePayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Util;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ClientTickingComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;

import java.util.*;
import java.util.function.Function;

import static dev.doctor4t.wathe.Wathe.isSkyVisibleAdjacent;

public class PlayerMoodComponent implements AutoSyncedComponent, ServerTickingComponent, ClientTickingComponent {
    public static final ComponentKey<PlayerMoodComponent> KEY = ComponentRegistry.getOrCreate(Wathe.id("mood"), PlayerMoodComponent.class);
    private final PlayerEntity player;
    public final Map<Task, TrainTask> tasks = new HashMap<>();
    public final Map<Task, Integer> timesGotten = new HashMap<>();
    private int nextTaskTimer = 0;
    private float mood = 1f;
    private final HashMap<UUID, ItemStack> psychosisItems = new HashMap<>();
    private static List<Item> cachedPsychosisItems = null;
    /* Player Mood Types
    0 = Null
    1 = Civilian
    2 = Killer
     */
    public int MoodType = 0;
    public int TaskCount = 0;

    public PlayerMoodComponent(PlayerEntity player) {
        this.player = player;
    }

    public void sync() {
        KEY.sync(this.player);
    }

    public void reset() {
        this.tasks.clear();
        this.timesGotten.clear();
        this.nextTaskTimer = GameConstants.TIME_TO_FIRST_TASK;
        this.psychosisItems.clear();
        this.setMood(1f);
        this.MoodType = 0;
        this.TaskCount = 0;
        this.sync();
    }

    private List<Item> getPsychosisItemPool() {
        if (cachedPsychosisItems == null) {
            cachedPsychosisItems = this.player.getRegistryManager()
                    .createRegistryLookup()
                    .getOrThrow(RegistryKeys.ITEM)
                    .getOptional(WatheItemTags.PSYCHOSIS_ITEMS)
                    .map(RegistryEntryList.ListBacked::stream)
                    .map(stream -> stream.map(RegistryEntry::value).toList())
                    .orElseGet(() -> {
                        Wathe.LOGGER.error("Server provided empty tag {}", WatheItemTags.PSYCHOSIS_ITEMS.id());
                        return List.of();
                    });
        }
        return cachedPsychosisItems;
    }

    @Override
    public void clientTick() {
        if (!GameWorldComponent.KEY.get(this.player.getWorld()).isRunning() || !WatheClient.isPlayerAliveAndInSurvival())
            return;
        if (!this.tasks.isEmpty()) this.setMood(this.mood - this.tasks.size() * getMoodDrain());

        if (this.isLowerThanMid()) {
            // imagine random items for players
            for (PlayerEntity playerEntity : this.player.getWorld().getPlayers()) {
                if (!playerEntity.equals(this.player) && this.player.getWorld().getRandom().nextInt(GameConstants.ITEM_PSYCHOSIS_REROLL_TIME) == 0) {
                    ItemStack psychosisStack;
                    List<Item> taggedItems = getPsychosisItemPool();

                    if (!taggedItems.isEmpty() && this.player.getRandom().nextFloat() < GameConstants.ITEM_PSYCHOSIS_CHANCE) {
                        Item item = Util.getRandom(taggedItems, this.player.getRandom());
                        psychosisStack = new ItemStack(item);
                    } else {
                        psychosisStack = playerEntity.getMainHandStack();
                    }

                    //this.psychosisItems.put(playerEntity.getUuid(), playerEntity.getRandom().nextFloat() < GameConstants.ITEM_PSYCHOSIS_CHANCE ? PSYCHOSIS_ITEM_POOL[playerEntity.getRandom().nextInt(PSYCHOSIS_ITEM_POOL.length)].getDefaultStack() : playerEntity.getMainHandStack());
                    if (psychosisStack.getItem() instanceof ItemWithSkin) {
                        psychosisStack.set(WatheDataComponentTypes.OWNER, playerEntity.getUuidAsString());
                    }
                    this.psychosisItems.put(playerEntity.getUuid(), psychosisStack);
                }
            }
        } else {
            if (!this.psychosisItems.isEmpty()) this.psychosisItems.clear();
        }
    }

    @Override
    public void serverTick() {
        GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(this.player.getWorld());
        if (!gameWorldComponent.isRunning() || !GameFunctions.isPlayerAliveAndSurvival(this.player)) return;
        if (!this.tasks.isEmpty()) this.setMood(this.mood - this.tasks.size() * getMoodDrain());
        boolean shouldSync = false;
        this.nextTaskTimer--;
        if (this.nextTaskTimer <= 0) {
            TrainTask task = this.generateTask();
            if (task != null) {
                this.tasks.put(task.getType(), task);
                this.timesGotten.putIfAbsent(task.getType(), 1);
                this.timesGotten.put(task.getType(), this.timesGotten.get(task.getType()) + 1);
            }
            this.nextTaskTimer = (int) (this.player.getRandom().nextFloat() * (GameConstants.MAX_TASK_COOLDOWN - GameConstants.MIN_TASK_COOLDOWN) + GameConstants.MIN_TASK_COOLDOWN);
            this.nextTaskTimer = Math.max(this.nextTaskTimer, 2);
            shouldSync = true;
        }
        ArrayList<Task> removals = new ArrayList<>();
        for (TrainTask task : this.tasks.values()) {
            task.tick(this.player);
            if (task.isFulfilled(this.player)) {
                removals.add(task.getType());
                this.setMood(this.mood + getMoodGain());

                if (!longTasks.contains(task.getType())) {
                    this.TaskCount++;
                }

                PlayerInstinctComponent instinctComponent = PlayerInstinctComponent.KEY.get(this.player);
                instinctComponent.setInstinctCharge(instinctComponent.getCharge() + instinctComponent.TASK_INSTINCT_REGEN);

                if (this.player instanceof ServerPlayerEntity tempPlayer)
                    ServerPlayNetworking.send(tempPlayer, new TaskCompletePayload());
                shouldSync = true;
            }
        }
        for (Task task : removals) this.tasks.remove(task);
        if (shouldSync) this.sync();
    }

    private @Nullable TrainTask generateTask() {
        if (!this.tasks.isEmpty()) return null;
        HashMap<Task, Float> map = new HashMap<>();
        float total = 0f;
        int longTaskTime = player.getWorld().random.nextBetween(2,4);
        if (this.TaskCount >= longTaskTime) {
            this.TaskCount = 0;
            for (Task task : longTasks) {
                if (this.tasks.containsKey(task)) continue;
                float weight = 1f / this.timesGotten.getOrDefault(task, 1);
                if (task.equals(Task.OUTSIDE) && PlayerOutsideComponent.KEY.get(player).getOutsideTicks() > GameConstants.getInTicks(0,15)) {
                    weight = 0f;
                }
                map.put(task, weight);
                total += weight;
            }
        } else {
            for (Task task : lightTasks) {
                if (this.tasks.containsKey(task)) continue;
                float weight = 1f / this.timesGotten.getOrDefault(task, 1);
                map.put(task, weight);
                total += weight;
            }
        }
        float random = this.player.getRandom().nextFloat() * total;
        for (Map.Entry<Task, Float> entry : map.entrySet()) {
            random -= entry.getValue();
            if (random <= 0) {
                return switch (entry.getKey()) {
                    case SLEEP -> new SleepTask(GameConstants.SLEEP_TASK_DURATION);
                    case OUTSIDE -> new OutsideTask(GameConstants.OUTSIDE_TASK_DURATION);
                    case EAT -> new EatTask();
                    case DRINK -> new DrinkTask();
                    case SMOKE -> new SmokeTask();
                    case SIT -> new SittingTask(GameConstants.SITTING_TASK_DURATION);
                    case BINGE -> new BingeTask();
                };
            }
        }
        return null;
    }

    public float getMood() {
        GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(this.player.getWorld());

        Role role = gameWorldComponent.getRole(player);
        if (gameWorldComponent.isRunning() && role != null && role.getMoodType() == Role.MoodType.REAL) {
            this.MoodType = 1;
            return this.mood;
        } else {
            this.MoodType = 2;
            return 1;
        }
    }

    public void setMood(float mood) {
        Role role = GameWorldComponent.KEY.get(this.player.getWorld()).getRole(player);

        if (role != null && role.getMoodType() == Role.MoodType.REAL) {
            this.mood = Math.clamp(mood, 0, 1);
        } else {
            this.mood = 1;
        }
        this.sync();
    }

    public float getMoodDrain() {
        if (PlayerOutsideComponent.KEY.get(player).getOutsideTicks() > GameConstants.OUTSIDE_PENALTY_MAJOR && GameWorldComponent.KEY.get(player.getWorld()).isInnocent(player)) return GameConstants.MOOD_DRAIN*3;
        else if (PlayerOutsideComponent.KEY.get(player).getOutsideTicks() > GameConstants.OUTSIDE_PENALTY_MINOR && GameWorldComponent.KEY.get(player.getWorld()).isInnocent(player)) return GameConstants.MOOD_DRAIN*2;
        return GameConstants.MOOD_DRAIN;
    }

    public float getMoodGain() {
        return GameConstants.MOOD_GAIN;
    }

    public void eatFood() {
        if (this.tasks.get(Task.EAT) instanceof EatTask eatTask) eatTask.fulfilled = true;
        if (this.tasks.get(Task.BINGE) instanceof BingeTask bingeTask) {
            bingeTask.eatCount++;
            if (bingeTask.eatCount >= GameConstants.BINGE_EAT_COUNT && !(bingeTask.drinkCount >= GameConstants.BINGE_DRINK_COUNT)) {
                player.sendMessage(Text.literal("I've had enough food. I want more drinks now.").withColor(Colors.LIGHT_GRAY), true);
            }
        }
    }

    public void drinkCocktail() {
        if (this.tasks.get(Task.DRINK) instanceof DrinkTask drinkTask) drinkTask.fulfilled = true;
        if (this.tasks.get(Task.BINGE) instanceof BingeTask bingeTask) {
            bingeTask.drinkCount++;
            if (bingeTask.drinkCount >= GameConstants.BINGE_DRINK_COUNT && !(bingeTask.eatCount >= GameConstants.BINGE_EAT_COUNT)) {
                player.sendMessage(Text.literal("I've had enough drinks. I want more food now.").withColor(Colors.LIGHT_GRAY), true);
            }
        }
    }

    public void smokeCount() {
        if (this.tasks.get(Task.SMOKE) instanceof SmokeTask smokeTask) smokeTask.smokeCount++;
    }

    public boolean isLowerThanMid() {
        return this.getMood() < GameConstants.MID_MOOD_THRESHOLD;
    }

    public boolean isLowerThanDepressed() {
        return this.getMood() < GameConstants.DEPRESSIVE_MOOD_THRESHOLD;
    }

    public HashMap<UUID, ItemStack> getPsychosisItems() {
        return this.psychosisItems;
    }
    @Override
    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.@NotNull WrapperLookup registryLookup) {
        tag.putFloat("mood", this.mood);
        tag.putInt("TaskCount", this.TaskCount);
        NbtList tasks = new NbtList();
        for (TrainTask task : this.tasks.values()) tasks.add(task.toNbt());
        tag.put("tasks", tasks);
        tag.putInt("MoodType",this.MoodType);
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.@NotNull WrapperLookup registryLookup) {
        this.mood = tag.contains("mood", NbtElement.FLOAT_TYPE) ? tag.getFloat("mood") : 1f;
        this.TaskCount = tag.contains("TaskCount", NbtElement.INT_TYPE) ? tag.getInt("TaskCount") : 0;
        this.tasks.clear();
        if (tag.contains("tasks", NbtElement.LIST_TYPE)) {
            for (NbtElement element : tag.getList("tasks", NbtElement.COMPOUND_TYPE)) {
                if (element instanceof NbtCompound compound && compound.contains("type")) {
                    int type = compound.getInt("type");
                    if (type < 0 || type >= Task.values().length) continue;
                    Task typeEnum = Task.values()[type];
                    this.tasks.put(typeEnum, typeEnum.setFunction.apply(compound));
                }
            }
        }
        this.MoodType = tag.contains("MoodType") ? tag.getInt("MoodType") : 0;
    }

    public enum Task {
        SLEEP(nbt -> new SleepTask(nbt.getInt("timer"))),
        OUTSIDE(nbt -> new OutsideTask(nbt.getInt("timer"))),
        EAT(nbt -> new EatTask()),
        DRINK(nbt -> new DrinkTask()),
        SMOKE(nbt -> new SmokeTask()),
        SIT(nbt -> new SittingTask(nbt.getInt("timer"))),
        BINGE(nbt -> new BingeTask());

        public final @NotNull Function<NbtCompound, TrainTask> setFunction;

        Task(@NotNull Function<NbtCompound, TrainTask> function) {
            this.setFunction = function;
        }
    }

    public static final Set<Task> lightTasks = Set.of(Task.EAT, Task.DRINK, Task.SMOKE, Task.SIT);

    public static final Set<Task> longTasks = Set.of(Task.SLEEP, Task.OUTSIDE, Task.BINGE);

    public static class SleepTask implements TrainTask {
        private int timer;

        public SleepTask(int time) {
            this.timer = time;
        }

        @Override
        public void tick(@NotNull PlayerEntity player) {
            if (player.isSleeping() && this.timer > 0) this.timer--;
        }

        @Override
        public boolean isFulfilled(@NotNull PlayerEntity player) {
            return this.timer <= 0;
        }

        @Override
        public String getName() {
            return "sleep";
        }

        @Override
        public Task getType() {
            return Task.SLEEP;
        }

        @Override
        public NbtCompound toNbt() {
            NbtCompound nbt = new NbtCompound();
            nbt.putInt("type", Task.SLEEP.ordinal());
            nbt.putInt("timer", this.timer);
            return nbt;
        }
    }

    public static class OutsideTask implements TrainTask {
        private int timer;

        public OutsideTask(int time) {
            this.timer = time;
        }

        @Override
        public void tick(@NotNull PlayerEntity player) {
            if (isSkyVisibleAdjacent(player) && this.timer > 0) this.timer--;
        }

        @Override
        public boolean isFulfilled(@NotNull PlayerEntity player) {
            return this.timer <= 0;
        }

        @Override
        public String getName() {
            return "outside";
        }

        @Override
        public Task getType() {
            return Task.OUTSIDE;
        }

        @Override
        public NbtCompound toNbt() {
            NbtCompound nbt = new NbtCompound();
            nbt.putInt("type", Task.OUTSIDE.ordinal());
            nbt.putInt("timer", this.timer);
            return nbt;
        }
    }

    public static class EatTask implements TrainTask {
        public boolean fulfilled = false;

        @Override
        public boolean isFulfilled(@NotNull PlayerEntity player) {
            return this.fulfilled;
        }

        @Override
        public String getName() {
            return "eat";
        }

        @Override
        public Task getType() {
            return Task.EAT;
        }

        @Override
        public NbtCompound toNbt() {
            NbtCompound nbt = new NbtCompound();
            nbt.putInt("type", Task.EAT.ordinal());
            return nbt;
        }
    }

    public static class DrinkTask implements TrainTask {
        public boolean fulfilled = false;

        @Override
        public boolean isFulfilled(@NotNull PlayerEntity player) {
            return this.fulfilled;
        }

        @Override
        public String getName() {
            return "drink";
        }

        @Override
        public Task getType() {
            return Task.DRINK;
        }

        @Override
        public NbtCompound toNbt() {
            NbtCompound nbt = new NbtCompound();
            nbt.putInt("type", Task.DRINK.ordinal());
            return nbt;
        }
    }

    public static class SmokeTask implements TrainTask {
        private int smokeCount;

        @Override
        public boolean isFulfilled(@NotNull PlayerEntity player) {
            return this.smokeCount >= GameConstants.SMOKE_COUNT;
        }

        @Override
        public String getName() {
            return "smoke";
        }

        @Override
        public Task getType() {
            return Task.SMOKE;
        }

        @Override
        public NbtCompound toNbt() {
            NbtCompound nbt = new NbtCompound();
            nbt.putInt("type", Task.SMOKE.ordinal());
            nbt.putInt("smokeCount", this.smokeCount);
            return nbt;
        }
    }

    public static class SittingTask implements TrainTask {
        private int timer;

        public SittingTask(int time) {
            this.timer = time;
        }

        @Override
        public void tick(@NotNull PlayerEntity player) {
            if (player.getVehicle() != null && this.timer > 0) this.timer--;
            else if (player.getVehicle() == null && this.timer < GameConstants.SITTING_TASK_DURATION) this.timer = Math.min(this.timer + 2, GameConstants.SITTING_TASK_DURATION);
        }

        @Override
        public boolean isFulfilled(@NotNull PlayerEntity player) {
            return this.timer <= 0;
        }

        @Override
        public String getName() {
            return "sit";
        }

        @Override
        public Task getType() {
            return Task.SIT;
        }

        @Override
        public NbtCompound toNbt() {
            NbtCompound nbt = new NbtCompound();
            nbt.putInt("type", Task.SIT.ordinal());
            nbt.putInt("timer", this.timer);
            return nbt;
        }
    }

    public static class BingeTask implements TrainTask {
        private int drinkCount;
        private int eatCount;


        @Override
        public boolean isFulfilled(@NotNull PlayerEntity player) {
            return (this.drinkCount >= GameConstants.BINGE_DRINK_COUNT && this.eatCount >= GameConstants.BINGE_EAT_COUNT);
        }

        @Override
        public String getName() {
            return "binge";
        }

        @Override
        public Task getType() {
            return Task.BINGE;
        }

        @Override
        public NbtCompound toNbt() {
            NbtCompound nbt = new NbtCompound();
            nbt.putInt("type", Task.BINGE.ordinal());
            nbt.putInt("eatCount", this.eatCount);
            nbt.putInt("drinkCount", this.drinkCount);
            return nbt;
        }
    }

    public interface TrainTask {
        default void tick(@NotNull PlayerEntity player) {
        }

        boolean isFulfilled(PlayerEntity player);

        String getName();

        Task getType();

        NbtCompound toNbt();
    }
}
