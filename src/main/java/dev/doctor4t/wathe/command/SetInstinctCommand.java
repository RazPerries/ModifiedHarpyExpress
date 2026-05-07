package dev.doctor4t.wathe.command;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.cca.PlayerInstinctComponent;
import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

import java.util.Collection;

public class SetInstinctCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
                CommandManager.literal("wathe:setInstinct")
                        .then(CommandManager.literal("set")
                                .then(CommandManager.argument("amount", FloatArgumentType.floatArg(0f, 100f))
                                        .executes(context -> set(ImmutableList.of(context.getSource().getEntityOrThrow()),  FloatArgumentType.getFloat(context, "amount")))
                                        .then(CommandManager.argument("targets", EntityArgumentType.entities())
                                                .executes(context -> set(EntityArgumentType.getEntities(context, "targets"),  FloatArgumentType.getFloat(context, "amount")))
                                        )
                                )
                        )
                        .then(CommandManager.literal("add")
                                .then(CommandManager.argument("amount", FloatArgumentType.floatArg(0f, 100f))
                                        .executes(context -> add(ImmutableList.of(context.getSource().getEntityOrThrow()),  FloatArgumentType.getFloat(context, "amount")))
                                        .then(CommandManager.argument("targets", EntityArgumentType.entities())
                                                .executes(context -> add(EntityArgumentType.getEntities(context, "targets"),  FloatArgumentType.getFloat(context, "amount")))
                                        )
                                )
                        )
                        .then(CommandManager.literal("remove")
                                .then(CommandManager.argument("amount", FloatArgumentType.floatArg(0f, 100f))
                                        .executes(context -> remove(ImmutableList.of(context.getSource().getEntityOrThrow()),  FloatArgumentType.getFloat(context, "amount")))
                                        .then(CommandManager.argument("targets", EntityArgumentType.entities())
                                                .executes(context -> remove(EntityArgumentType.getEntities(context, "targets"),  FloatArgumentType.getFloat(context, "amount")))
                                        )
                                )
                        )
        );
    }

    private static int set(Collection<? extends Entity> targets, float amount) {
        for (Entity target : targets) {
            PlayerInstinctComponent.KEY.get(target).setInstinctCharge(amount);
        }
        return 1;
    }

    private static int add(Collection<? extends Entity> targets, float amount) {
        for (Entity target : targets) {
            PlayerInstinctComponent.KEY.get(target).setInstinctCharge(PlayerInstinctComponent.KEY.get(target).getCharge() + amount);
        }
        return 1;
    }

    private static int remove(Collection<? extends Entity> targets, float amount) {
        for (Entity target : targets) {
            PlayerInstinctComponent.KEY.get(target).setInstinctCharge(PlayerInstinctComponent.KEY.get(target).getCharge() - amount);
        }
        return 1;
    }
}