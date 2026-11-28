package at.petrak.hexcasting.forge;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.client.particles.ConjureParticle;
import at.petrak.hexcasting.common.lib.HexParticles;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import at.petrak.hexcasting.client.ClientTickCounter;
import at.petrak.hexcasting.client.render.IotaTintSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

@EventBusSubscriber(modid = HexAPI.MOD_ID, value = Dist.CLIENT)
public final class ForgeHexClientInitializer {
    private static boolean guideOpenRequested;

    @SubscribeEvent public static void openNativeGuidebook(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel().isClientSide() && event.getItemStack().is(at.petrak.hexcasting.common.lib.HexItems.GUIDEBOOK.get())) {
            guideOpenRequested = true;
            event.setCancellationResult(net.minecraft.world.InteractionResult.CONSUME);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent public static void openRequestedGuidebook(ClientTickEvent.Post event) {
        if (!guideOpenRequested) return;
        guideOpenRequested = false;
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        if (minecraft.player != null && minecraft.gui.screen() == null) openHexGuidebook();
    }

    private static void openHexGuidebook() {
        if (net.neoforged.fml.ModList.get().isLoaded("modonomicon")
            && at.petrak.hexcasting.interop.modonomicon.HexGuideClient.openBook()) return;
        at.petrak.hexcasting.client.guidebook.HexGuidebookScreen.open();
    }

    @SubscribeEvent public static void registerOptionalGuide(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        if (net.neoforged.fml.ModList.get().isLoaded("modonomicon")) {
            event.enqueueWork(at.petrak.hexcasting.interop.modonomicon.HexGuideClient::register);
        }
    }

    @SubscribeEvent public static void checkOptionalGuideReload(ClientTickEvent.Post event) {
        if (net.neoforged.fml.ModList.get().isLoaded("modonomicon")) {
            at.petrak.hexcasting.interop.modonomicon.HexGuideClient.closeOnBookReplacement();
            at.petrak.hexcasting.interop.modonomicon.HexGuideClient.refreshTranslatedBook();
        }
    }

    @SubscribeEvent public static void resetGuideConnection(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        guideOpenRequested = false;
        at.petrak.hexcasting.forge.network.MsgGuideVisibilityS2C.clear();
        at.petrak.hexcasting.forge.network.MsgGuideRecentEntriesS2C.clear();
        at.petrak.hexcasting.client.guidebook.GuidebookRecipeCache.replace(java.util.Map.of());
    }
    @SubscribeEvent public static void registerEntities(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        at.petrak.hexcasting.client.render.ScryingLensOverlays.register();
        if (net.neoforged.fml.ModList.get().isLoaded("curios")) {
            at.petrak.hexcasting.interop.curios.CuriosLensClientInterop.registerRenderers(event);
        }
        event.registerEntityRenderer(at.petrak.hexcasting.common.entities.HexEntities.WALL_SCROLL.get(),at.petrak.hexcasting.client.entity.WallScrollRenderer::new);
        event.registerBlockEntityRenderer(at.petrak.hexcasting.common.lib.HexBlockEntities.SLATE_TILE.get(),at.petrak.hexcasting.client.render.be.BlockEntitySlateRenderer::new);
        event.registerBlockEntityRenderer(at.petrak.hexcasting.common.lib.HexBlockEntities.AKASHIC_BOOKSHELF_TILE.get(),at.petrak.hexcasting.client.render.be.BlockEntityAkashicBookshelfRenderer::new);
        event.registerBlockEntityRenderer(at.petrak.hexcasting.common.lib.HexBlockEntities.QUENCHED_ALLAY_TILE.get(),at.petrak.hexcasting.client.render.be.BlockEntityQuenchedAllayRenderer::new);
        event.registerBlockEntityRenderer(at.petrak.hexcasting.common.lib.HexBlockEntities.QUENCHED_ALLAY_TILES_TILE.get(),at.petrak.hexcasting.client.render.be.BlockEntityQuenchedAllayRenderer::new);
        event.registerBlockEntityRenderer(at.petrak.hexcasting.common.lib.HexBlockEntities.QUENCHED_ALLAY_BRICKS_TILE.get(),at.petrak.hexcasting.client.render.be.BlockEntityQuenchedAllayRenderer::new);
        event.registerBlockEntityRenderer(at.petrak.hexcasting.common.lib.HexBlockEntities.QUENCHED_ALLAY_BRICKS_SMALL_TILE.get(),at.petrak.hexcasting.client.render.be.BlockEntityQuenchedAllayRenderer::new);
    }
    @SubscribeEvent public static void registerTooltips(net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(at.petrak.hexcasting.common.misc.PatternTooltip.class,at.petrak.hexcasting.client.gui.PatternTooltipComponent::new);
    }
    @SubscribeEvent public static void registerKeys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        event.registerCategory(at.petrak.hexcasting.client.Keybinds.CATEGORY);
        at.petrak.hexcasting.client.Keybinds.ALL_BINDS.forEach(event::register);
    }
    @SubscribeEvent public static void registerClientCommands(net.neoforged.neoforge.client.event.RegisterClientCommandsEvent event) {
        at.petrak.hexcasting.client.command.PatternRenderDebugCommands.register(event);
    }
    @SubscribeEvent public static void registerAltioraModel(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(at.petrak.hexcasting.client.model.HexModelLayers.ALTIORA,net.minecraft.client.model.object.equipment.ElytraModel::createLayer);
        if (net.neoforged.fml.ModList.get().isLoaded("curios")) {
            at.petrak.hexcasting.interop.curios.CuriosLensClientInterop.registerLayers(event);
        }
    }
    @SubscribeEvent public static void addAltioraLayer(net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers event) {
        for(var skin:event.getSkins()) {
            var renderer=event.getPlayerRenderer(skin);
            if(renderer!=null)renderer.addLayer(new at.petrak.hexcasting.client.model.AltioraLayer(renderer,event.getEntityModels()));
        }
    }
    @SubscribeEvent public static void extractAltiora(net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier() {
            @Override public <T extends net.minecraft.world.entity.Avatar & net.minecraft.client.entity.ClientAvatarEntity> void accept(T avatar,net.minecraft.client.renderer.entity.state.AvatarRenderState state) {
                state.setRenderData(at.petrak.hexcasting.client.model.AltioraLayer.ACTIVE,
                    avatar instanceof net.minecraft.world.entity.player.Player player && at.petrak.hexcasting.forge.casting.CastingPlayerData.getAltiora(player)!=null);
            }
        });
    }
    @SubscribeEvent public static void registerMediaProperties(net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(HexAPI.modLoc("variant"),at.petrak.hexcasting.client.render.GaslightingModelProperty.CODEC);
        event.register(at.petrak.hexcasting.common.items.ItemStaff.FUNNY_LEVEL_PREDICATE,at.petrak.hexcasting.client.render.FunnyStaffModelProperty.CODEC);
        event.register(HexAPI.modLoc("book_overlay"),at.petrak.hexcasting.client.render.SpellbookOverlayProperty.CODEC);
        event.register(HexAPI.modLoc("media"),at.petrak.hexcasting.client.render.MediaModelProperty.MEDIA);
        event.register(HexAPI.modLoc("max_media"),at.petrak.hexcasting.client.render.MediaModelProperty.MAX_MEDIA);
    }
    @SubscribeEvent public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(ConjureParticle.CONJURE_PIPELINE);
        event.registerPipeline(at.petrak.hexcasting.client.render.WorldSpiralRenderer.PIPELINE);
        event.registerPipeline(at.petrak.hexcasting.client.render.GuiPatternMesh.PIPELINE);
        event.registerPipeline(at.petrak.hexcasting.client.render.SentinelRenderer.PIPELINE);
    }
    @SubscribeEvent public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(HexParticles.CONJURE_PARTICLE.get(), ConjureParticle.Provider::new);
    }
    @SubscribeEvent public static void registerTints(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(HexAPI.modLoc("iota"), IotaTintSource.CODEC);
    }
    @SubscribeEvent public static void registerBookcaseTint(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(java.util.List.of(new net.minecraft.client.color.block.BlockTintSource() {
            @Override public int color(net.minecraft.world.level.block.state.BlockState state) { return 0xffffffff; }
            @Override public int colorInWorld(net.minecraft.world.level.block.state.BlockState state,
                net.minecraft.client.renderer.block.BlockAndTintGetter level, net.minecraft.core.BlockPos pos) {
                if (level.getBlockEntity(pos) instanceof at.petrak.hexcasting.common.blocks.akashic.BlockEntityAkashicBookshelf shelf
                    && shelf.getIota() != null) return shelf.getIota().getType().color();
                return 0xffffffff;
            }
        }), at.petrak.hexcasting.common.lib.HexBlocks.AKASHIC_BOOKSHELF.get());
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        ClientTickCounter.clientTickEnd();
        at.petrak.hexcasting.client.casting.ClientCastingData.tick();
    }
    @SubscribeEvent public static void renderTick(RenderFrameEvent.Pre event) {
        ClientTickCounter.renderTickStart(event.getPartialTick().getGameTimeDeltaPartialTick(false));
    }
}
