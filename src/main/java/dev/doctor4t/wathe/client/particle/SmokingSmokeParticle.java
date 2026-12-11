package dev.doctor4t.wathe.client.particle;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.*;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.BlockPos;

public class SmokingSmokeParticle extends SpriteBillboardParticle {
    SmokingSmokeParticle(ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
        super(world, x, y, z, velocityX, velocityY, velocityZ);
        this.scale = 1f;
        this.setBoundingBoxSpacing(0.25F, 0.25F);
        this.maxAge = 60;

        this.gravityStrength = 3.0E-6F;
        this.velocityY = velocityY;
        this.velocityX = velocityX;
        this.velocityZ = velocityZ;
    }

    @Override
    public void tick() {
        this.prevPosX = this.x;
        this.prevPosY = this.y;
        this.prevPosZ = this.z;
        if (this.age++ < this.maxAge && !(this.alpha <= 0.0F)) {
            if (this.velocityY < -0.05F) this.velocityY *= .62f;
            else this.velocityY = Math.abs(this.velocityY * .95f);

            this.velocityX *= 0.9F;
            this.velocityZ *= 0.9F;

            if (world.isSkyVisible(BlockPos.ofFloored(this.x, this.y, this.z))
                    && GameWorldComponent.KEY.get(world).isRunning()) {
                this.move(3.5, this.velocityY, this.velocityZ);
            } else {
                this.move(this.velocityX, this.velocityY, this.velocityZ);
            }

            if (this.age >= this.maxAge - 60 && this.alpha > 0.01F) {
                this.alpha -= 0.015F;
            }
        } else {
            this.markDead();
        }
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider spriteProvider;

        public Factory(SpriteProvider spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        public Particle createParticle(SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i) {
            SmokingSmokeParticle SmokingSmokeParticle = new SmokingSmokeParticle(clientWorld, d, e, f, g, h, i);
            SmokingSmokeParticle.setAlpha(0.95F);
            SmokingSmokeParticle.setSprite(this.spriteProvider);
            return SmokingSmokeParticle;
        }
    }
}
