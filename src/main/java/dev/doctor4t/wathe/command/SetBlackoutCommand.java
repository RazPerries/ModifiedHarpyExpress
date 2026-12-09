package dev.doctor4t.wathe.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.WorldBlackoutComponent;
import dev.doctor4t.wathe.game.GameConstants;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

public class SetBlackoutCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
                CommandManager.literal("wathe:setBlackout")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("set")
                                .then(CommandManager.argument("seconds", IntegerArgumentType.integer(0))
                                        .executes(context -> set(context.getSource(), IntegerArgumentType.getInteger(context, "seconds")))
                                )
                        )
        );
    }

    private static int set(ServerCommandSource source, int seconds) {
        if (!GameWorldComponent.KEY.get(source.getWorld()).isRunning()) return 0;
        WorldBlackoutComponent.KEY.get(source.getWorld()).setBlackoutTicks(GameConstants.getInTicks(0, seconds));
        return 1;
    }

}
