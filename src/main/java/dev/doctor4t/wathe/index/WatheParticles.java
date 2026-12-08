package dev.doctor4t.wathe.index;

import dev.doctor4t.ratatouille.util.registrar.ParticleTypeRegistrar;
import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.client.particle.*;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.SimpleParticleType;

public interface WatheParticles {
    ParticleTypeRegistrar registrar = new ParticleTypeRegistrar(Wathe.MOD_ID);

    SimpleParticleType SNOWFLAKE = (SimpleParticleType) registrar.create("snowflake", FabricParticleTypes.simple(true));
    SimpleParticleType GUNSHOT = (SimpleParticleType) registrar.create("gunshot", FabricParticleTypes.simple(true));
    SimpleParticleType EXPLOSION = (SimpleParticleType) registrar.create("explosion", FabricParticleTypes.simple(true));
    SimpleParticleType BIG_EXPLOSION = (SimpleParticleType) registrar.create("big_explosion", FabricParticleTypes.simple(true));
    SimpleParticleType POISON = (SimpleParticleType) registrar.create("poison", FabricParticleTypes.simple(true));
    SimpleParticleType FAKE_POISON = (SimpleParticleType) registrar.create("fake_poison", FabricParticleTypes.simple(true));
    SimpleParticleType BLACK_SMOKE = (SimpleParticleType) registrar.create("black_smoke", FabricParticleTypes.simple(true));
    SimpleParticleType SMOKING_SMOKE = (SimpleParticleType) registrar.create("smoking_smoke", FabricParticleTypes.simple(true));

    static void initialize() {
        registrar.registerEntries();
    }

    static void registerFactories() {
        ParticleFactoryRegistry.getInstance().register(SNOWFLAKE, SnowflakeParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(GUNSHOT, FlashParticle.GunshotFactory::new);
        ParticleFactoryRegistry.getInstance().register(EXPLOSION, FlashParticle.ExplosionFactory::new);
        ParticleFactoryRegistry.getInstance().register(BIG_EXPLOSION, FlashParticle.BigExplosionFactory::new);
        ParticleFactoryRegistry.getInstance().register(POISON, PoisonParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(FAKE_POISON, FakePoisonParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(BLACK_SMOKE, BlackSmokeParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(SMOKING_SMOKE, SmokingSmokeParticle.Factory::new);
    }
}
