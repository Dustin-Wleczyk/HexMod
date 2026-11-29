package at.petrak.hexcasting.forge;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.advancements.HexAdvancementTriggers;
import at.petrak.hexcasting.forge.network.ForgePacketHandler;
import at.petrak.hexcasting.api.casting.iota.EntityIota;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import at.petrak.hexcasting.common.lib.HexAttributes;
import at.petrak.hexcasting.common.lib.HexMobEffects;
import at.petrak.hexcasting.common.lib.HexPotions;
import at.petrak.hexcasting.common.lib.HexParticles;
import net.minecraft.world.entity.EntityTypes;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import at.petrak.hexcasting.forge.cap.ForgeCapabilityHandler;
import at.petrak.hexcasting.api.casting.math.HexAngle;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;
import at.petrak.hexcasting.common.lib.HexSounds;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.common.lib.HexCreativeTabs;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds;
import at.petrak.hexcasting.common.lib.hex.HexIotaTypes;
import at.petrak.hexcasting.common.lib.hex.HexImageComponents;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import at.petrak.hexcasting.api.mod.HexConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(HexAPI.MOD_ID)
public class ForgeHexInitializer {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ForgeHexInitializer.class);

    public ForgeHexInitializer(IEventBus modBus, ModContainer container) {
        // TestFramework is optional and the bootstrap class exists only in the
        // castingSmoke source set. Keep the production mod free of a hard link
        // to NeoForge's test-only API.
        if (Boolean.getBoolean("hexcasting.smoke.gameTestFramework")) {
            try {
                Class.forName("at.petrak.hexcasting.smoke.CastingSmokeTestFramework")
                        .getMethod("initialize", IEventBus.class, ModContainer.class)
                        .invoke(null, modBus, container);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Could not initialize Hex Casting smoke GameTests", exception);
            }
        }
        initConfig(container);
        ForgePacketHandler.init(modBus);
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) -> event.enqueueWork(at.petrak.hexcasting.common.lib.HexItemHolderHandlers::init));
        if (net.neoforged.fml.ModList.get().isLoaded("modonomicon")) {
            modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) ->
                event.enqueueWork(at.petrak.hexcasting.interop.modonomicon.HexModonomicon::register));
        }

        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            if (net.neoforged.fml.ModList.get().isLoaded("curios")) at.petrak.hexcasting.interop.curios.CuriosLensInterop.register();
        }));
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) -> event.enqueueWork(at.petrak.hexcasting.common.misc.RegisterMisc::register));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) -> {
            if(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
                at.petrak.hexcasting.common.casting.actions.spells.OpFlight.tickDownFlight(player);
                at.petrak.hexcasting.common.casting.actions.spells.great.OpAltiora.checkPlayerCollision(player);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) -> {
            if (event.getLevel() instanceof net.minecraft.server.level.ServerLevel level) at.petrak.hexcasting.common.misc.PlayerPositionRecorder.updateAllPlayers(level);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.TagsUpdatedEvent event) -> {
            if (event.shouldUpdateStaticData()) {
                var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
                at.petrak.hexcasting.common.casting.PatternRegistryManifest.processRegistry(server == null ? null : server.overworld());
            }
        });
        var existingLevel = new java.util.concurrent.atomic.AtomicBoolean();
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerAboutToStartEvent event) -> {
            var server = event.getServer();
            // The dedicated launcher can create level.dat before this event even for a new world.
            var root = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
            existingLevel.set(java.nio.file.Files.isRegularFile(
                server.getWorldPath(net.minecraft.world.level.storage.LevelResource.OLD_LEVEL_DATA_FILE))
                || java.nio.file.Files.isDirectory(root.resolve("dimensions/minecraft/overworld/region"))
                || java.nio.file.Files.isDirectory(root.resolve("region")));
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartingEvent event) -> {
            var overworld = event.getServer().overworld();
            at.petrak.hexcasting.common.casting.PatternRegistryManifest.processRegistry(overworld);
            at.petrak.hexcasting.common.casting.PatternRegistryManifest.reconcilePerWorldDrawings(overworld, existingLevel.get());
        });
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> EntityIota.initPlayerUUIDs(event.getServer()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.OnDatapackSyncEvent event) -> {
            if (event.getPlayer() == null) {
                var overworld = event.getPlayerList().getServer().overworld();
                at.petrak.hexcasting.common.casting.PatternRegistryManifest.processRegistry(overworld);
                at.petrak.hexcasting.common.casting.PatternRegistryManifest.reconcilePerWorldDrawings(overworld, true);
            }
            event.sendRecipes(at.petrak.hexcasting.common.recipe.HexRecipeStuffRegistry.BRAINSWEEP_TYPE.get());
            var recipeManager = event.getPlayerList().getServer().getRecipeManager();
            var guidebookRecipes = new java.util.HashMap<net.minecraft.resources.Identifier, net.minecraft.world.item.crafting.Recipe<?>>();
            for (var holder : recipeManager.getRecipes()) {
                if (holder.id().identifier().getNamespace().equals(at.petrak.hexcasting.api.HexAPI.MOD_ID)) {
                    guidebookRecipes.put(holder.id().identifier(), holder.value());
                }
            }
            var payload = new at.petrak.hexcasting.forge.network.MsgGuidebookRecipesS2C(guidebookRecipes);
            event.getRelevantPlayers().forEach(player -> net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, payload));
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.RegisterCommandsEvent event) ->
            at.petrak.hexcasting.common.lib.HexCommands.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.register(at.petrak.hexcasting.forge.cap.CapSyncers.class);
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) -> event.enqueueWork(at.petrak.hexcasting.common.blocks.behavior.HexStrippables::init));
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) -> event.enqueueWork(at.petrak.hexcasting.common.misc.AkashicTreeGrower::init));
        // Original stripping mappings are restored through target native transformable data maps.
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> EntityIota.addPlayerUUID(event.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.BreakSpeed event) -> event.getPosition().ifPresent(pos ->
            event.setCanceled(at.petrak.hexcasting.common.items.ItemJewelerHammer.shouldFailToBreak(event.getEntity(), event.getState(), pos))));
        modBus.addListener(ForgeCapabilityHandler::registerCaps);
        HexAttributes.register(modBus);
        HexMobEffects.register(modBus);
        HexPotions.register(modBus);
        HexParticles.register(modBus);
        modBus.addListener((EntityAttributeModificationEvent event) -> {
            event.add(EntityTypes.PLAYER, HexAttributes.GRID_ZOOM);
            event.add(EntityTypes.PLAYER, HexAttributes.SCRY_SIGHT);
            event.add(EntityTypes.PLAYER, HexAttributes.FEEBLE_MIND);
            event.add(EntityTypes.PLAYER, HexAttributes.MEDIA_CONSUMPTION_MODIFIER);
            event.add(EntityTypes.PLAYER, HexAttributes.AMBIT_RADIUS);
            event.add(EntityTypes.PLAYER, HexAttributes.SENTINEL_RADIUS);
        });
        HexAdvancementTriggers.register(modBus);
        at.petrak.hexcasting.forge.lib.ForgeHexArgumentTypeRegistry.register(modBus);
        at.petrak.hexcasting.api.mod.HexStatistics.register(modBus);
        at.petrak.hexcasting.common.lib.HexBlocks.register(modBus);
        at.petrak.hexcasting.common.lib.HexLootFunctions.register(modBus);
        at.petrak.hexcasting.common.lib.HexBlockEntities.register(modBus);
        at.petrak.hexcasting.common.lib.HexBlockSetTypes.registerBlocks(net.minecraft.world.level.block.state.properties.BlockSetType::register);
        HexItems.register(modBus);
        at.petrak.hexcasting.common.lib.HexStateIngredients.register(modBus);
        at.petrak.hexcasting.common.lib.HexBrainsweepeeIngredients.register(modBus);
        at.petrak.hexcasting.common.entities.HexEntities.register(modBus);
        at.petrak.hexcasting.common.recipe.HexRecipeStuffRegistry.register(modBus);
        HexCreativeTabs.register(modBus);
        at.petrak.hexcasting.forge.lib.ForgeHexLootMods.register(modBus);
        HexDataComponents.register(modBus);
        HexSounds.register(modBus);
        HexEvalSounds.register(modBus);
        HexIotaTypes.register(modBus);
        at.petrak.hexcasting.common.lib.hex.HexArithmetics.register(modBus);
        at.petrak.hexcasting.common.lib.hex.HexSpecialHandlers.register(modBus);
        at.petrak.hexcasting.common.lib.hex.HexActions.register(modBus);
        modBus.addListener(at.petrak.hexcasting.common.lib.HexCreativeTabs::addScrollEntries);
        HexImageComponents.register(modBus);
        at.petrak.hexcasting.common.lib.hex.HexContinuationTypes.register(modBus);
        LOGGER.debug("Loaded {} Hex Casting pattern angles", HexAngle.getEntries().size());
        LOGGER.info("Hex Casting 26.3 port initialized successfully!");
    }
    private static void initConfig(ModContainer container) {
        var common = new ModConfigSpec.Builder().configure(ForgeHexConfig::new);
        var client = new ModConfigSpec.Builder().configure(ForgeHexConfig.Client::new);
        var server = new ModConfigSpec.Builder().configure(ForgeHexConfig.Server::new);
        HexConfig.setCommon(common.getLeft());
        HexConfig.setClient(client.getLeft());
        HexConfig.setServer(server.getLeft());
        container.registerConfig(ModConfig.Type.LOCAL, common.getRight(), "hexcasting-common.toml");
        container.registerConfig(ModConfig.Type.CLIENT, client.getRight());
        container.registerConfig(ModConfig.Type.SYNCED, server.getRight(), "hexcasting-server.toml");
    }
}
