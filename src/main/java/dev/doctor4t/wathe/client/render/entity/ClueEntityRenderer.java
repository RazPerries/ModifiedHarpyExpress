package dev.doctor4t.wathe.client.render.entity;

import dev.doctor4t.wathe.entity.ClueEntity;
import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.jetbrains.annotations.NotNull;

public class ClueEntityRenderer extends EntityRenderer<ClueEntity> {
    private final ItemRenderer itemRenderer;
    private final float scale;

    public ClueEntityRenderer(EntityRendererFactory.Context ctx, float scale) {
        super(ctx);
        this.itemRenderer = ctx.getItemRenderer();
        this.scale = scale;
    }

    public ClueEntityRenderer(EntityRendererFactory.Context context) {
        this(context, 1.0F);
    }

    @Override
    public void render(@NotNull ClueEntity clue, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        boolean isCooldownActive = clue.getCooldownCheck();
        if (isCooldownActive) return;
        if (clue.age >= 2 || !(this.dispatcher.camera.getFocusedEntity().squaredDistanceTo(clue) < 12.25)) {
            matrices.push();
            matrices.translate(0, clue.getHeight() / 2f, 0);
            matrices.multiply(clue.getDirection().getRotationQuaternion());
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-clue.getYaw()));
            matrices.translate(0, clue.hashCode() % 24f * .0001f, 0);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));
            matrices.scale(this.scale * .4f, this.scale * .4f, this.scale * .4f);
            this.itemRenderer.renderItem(WatheItems.CLUE.getDefaultStack(), ModelTransformationMode.FIXED, light, OverlayTexture.DEFAULT_UV, matrices, vertexConsumers, clue.getWorld(), clue.getId());
            matrices.pop();
            super.render(clue, yaw, tickDelta, matrices, vertexConsumers, light);
        }
    }

    @Override
    public Identifier getTexture(ClueEntity entity) {
        return PlayerScreenHandler.BLOCK_ATLAS_TEXTURE;
    }
}