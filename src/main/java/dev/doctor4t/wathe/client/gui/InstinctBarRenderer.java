package dev.doctor4t.wathe.client.gui;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerInstinctComponent;
import dev.doctor4t.wathe.client.WatheClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

public class InstinctBarRenderer {

    @Environment(EnvType.CLIENT)
    public static void renderHud(@NotNull PlayerEntity player, TextRenderer textRenderer, DrawContext context, RenderTickCounter tickCounter) {

        if (!seeInstinctBar(player)){
            return;
        }

        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        int barX = screenWidth / 2 - 89;
        int barY = screenHeight - 42;
        int barWidth = 180;
        int barHeight = 3;

        context.getMatrices().push();

        context.fill(barX, barY, barX + barWidth, barY + barHeight, 0x88000000);

        PlayerInstinctComponent instinctComponent = PlayerInstinctComponent.KEY.get(player);
        float instinctCharge = instinctComponent.getInstinctChargePercent();

        int filledWidth = (int) (barWidth * instinctCharge);

        int barColor;
        if (instinctCharge >= instinctComponent.High_Threshold) {
            barColor = Color.RED.getRGB();
        } else if (instinctCharge < instinctComponent.High_Threshold && instinctCharge >= instinctComponent.Mid_Threshold) {
            barColor = Color.ORANGE.getRGB();
        } else if (instinctCharge < instinctComponent.Mid_Threshold && instinctCharge >= instinctComponent.Low_Threshold){
            barColor = Color.YELLOW.getRGB();
        } else {
            barColor = Color.GRAY.getRGB();
        }

        context.fill(barX, barY, barX + filledWidth, barY + barHeight, barColor | 0xFF000000);

        context.drawBorder(barX - 1, barY - 1, barWidth + 2, barHeight + 2, 0xFF000000);

        context.getMatrices().pop();
    }

    public static boolean seeInstinctBar(@NotNull PlayerEntity player) {
        GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(player.getWorld());

        if (gameWorldComponent.isRunning() && WatheClient.isPlayerAliveAndInSurvival() && WatheClient.isKiller()) {
            return true;
        }
        return false;
    }
}