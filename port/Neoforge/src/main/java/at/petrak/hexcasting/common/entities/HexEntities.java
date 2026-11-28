package at.petrak.hexcasting.common.entities;

import at.petrak.hexcasting.api.HexAPI;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HexEntities {
    private static final DeferredRegister<EntityType<?>> REGISTER=DeferredRegister.create(Registries.ENTITY_TYPE,HexAPI.MOD_ID);
    public static final Supplier<EntityType<EntityWallScroll>> WALL_SCROLL=REGISTER.register("wall_scroll",()->
        EntityType.Builder.<EntityWallScroll>of(EntityWallScroll::new,MobCategory.MISC)
            .sized(.5f,.5f).clientTrackingRange(10).updateInterval(Integer.MAX_VALUE)
            .build(ResourceKey.create(Registries.ENTITY_TYPE,HexAPI.modLoc("wall_scroll"))));
    public static void register(IEventBus bus){REGISTER.register(bus);}
}
