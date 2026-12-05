/*
 * Copyright (c) 2019-2026 Team Galacticraft
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package dev.galacticraft.mod;

import dev.galacticraft.api.client.tabs.InventoryTabRegistry;
import dev.galacticraft.mod.client.ClientCapeLoginSync;
import dev.galacticraft.mod.client.GCKeyBinds;
import dev.galacticraft.mod.client.gui.screen.ingame.*;
import dev.galacticraft.mod.client.model.FluidCanisterFillLevel;
import dev.galacticraft.mod.client.model.GCItemTints;
import dev.galacticraft.mod.client.model.GCModelLoader;
import dev.galacticraft.mod.client.model.GCBlockGeometry;
import dev.galacticraft.mod.client.model.GCRenderTypes;
import dev.galacticraft.mod.client.model.types.UnbakedObjModel;
import dev.galacticraft.mod.client.network.GCClientPacketReceiver;
import dev.galacticraft.mod.client.particle.*;
import dev.galacticraft.mod.client.render.block.entity.GCBlockEntityRenderer;
import dev.galacticraft.mod.client.render.entity.*;
import dev.galacticraft.mod.client.render.entity.feature.*;
import dev.galacticraft.mod.client.render.entity.model.GCEntityModelLayer;
import dev.galacticraft.mod.client.render.entity.rocket.RocketEntityRenderer;
import dev.galacticraft.mod.client.render.item.FlagItemRenderer;
import dev.galacticraft.mod.client.render.item.RocketItemRenderer;
import dev.galacticraft.mod.client.render.rocket.GalacticraftRocketPartRenderers;
import dev.galacticraft.mod.content.*;
import dev.galacticraft.mod.content.block.environment.FallenMeteorBlock;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.events.ClientEventHandler;
import dev.galacticraft.mod.misc.cape.CapeRegistry;
import dev.galacticraft.mod.misc.cape.CapesClientRole;
import dev.galacticraft.mod.misc.cape.CapesLoader;
import dev.galacticraft.mod.network.c2s.OpenGcInventoryPayload;
import dev.galacticraft.mod.network.c2s.OpenRocketPayload;
import dev.galacticraft.mod.particle.GCParticleTypes;
import dev.galacticraft.mod.screen.GCMenuTypes;
import dev.galacticraft.mod.screen.GCPlayerInventoryMenu;
import dev.galacticraft.mod.screen.RocketMenu;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.client.particle.SplashParticle;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.ParrotRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.server.packs.PackType;
import dev.galacticraft.mod.api.block.BlockItemTooltip;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.world.item.BlockItem;

import java.util.List;
import java.util.Set;



@Environment(EnvType.CLIENT)
public class GalacticraftClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        long startInitTime = System.currentTimeMillis();
        Constant.LOGGER.info("Starting client initialization.");
        ClientEventHandler.init();
        ClientCapeLoginSync.init();
        CapesClientRole.ensureLoadedAsync();
        CapeRegistry.bootstrap();
        CapesLoader.loadAsync();

        MenuScreens.register(GCMenuTypes.BASIC_SOLAR_PANEL, BasicSolarPanelScreen::new);
        MenuScreens.register(GCMenuTypes.ADVANCED_SOLAR_PANEL, AdvancedSolarPanelScreen::new);
        MenuScreens.register(GCMenuTypes.COAL_GENERATOR, CoalGeneratorScreen::new);
        MenuScreens.register(GCMenuTypes.CIRCUIT_FABRICATOR, CircuitFabricatorScreen::new);
        MenuScreens.register(GCMenuTypes.REFINERY, RefineryScreen::new);
        MenuScreens.register(GCMenuTypes.ELECTRIC_FURNACE, ElectricFurnaceScreen::new);
        MenuScreens.register(GCMenuTypes.ELECTRIC_ARC_FURNACE, ElectricArcFurnaceScreen::new);
        MenuScreens.register(GCMenuTypes.COMPRESSOR, CompressorScreen::new);
        MenuScreens.register(GCMenuTypes.ELECTRIC_COMPRESSOR, ElectricCompressorScreen::new);
        MenuScreens.register(GCMenuTypes.ENERGY_STORAGE_MODULE, EnergyStorageModuleScreen::new);
        MenuScreens.register(GCMenuTypes.OXYGEN_COLLECTOR, OxygenCollectorScreen::new);
        MenuScreens.register(GCMenuTypes.OXYGEN_DETECTOR, OxygenDetectorScreen::new);
        MenuScreens.register(GCMenuTypes.OXYGEN_COMPRESSOR, OxygenCompressorScreen::new);
        MenuScreens.register(GCMenuTypes.FOOD_CANNER, FoodCannerScreen::new);
        MenuScreens.register(GCMenuTypes.OXYGEN_DECOMPRESSOR, OxygenDecompressorScreen::new);
        MenuScreens.register(GCMenuTypes.PLAYER_INV_GC, GCPlayerInventoryScreen::new);
        MenuScreens.register(GCMenuTypes.PET_INV_GC, GCPetInventoryScreen::new);
        MenuScreens.register(GCMenuTypes.OXYGEN_BUBBLE_DISTRIBUTOR, OxygenBubbleDistributorScreen::new);
        MenuScreens.register(GCMenuTypes.OXYGEN_STORAGE_MODULE, OxygenStorageModuleScreen::new);
        MenuScreens.register(GCMenuTypes.OXYGEN_SEALER, OxygenSealerScreen::new);
        MenuScreens.register(GCMenuTypes.FUEL_LOADER, FuelLoaderScreen::new);
        MenuScreens.register(GCMenuTypes.AIRLOCK_CONTROLLER_MENU, AirlockControllerScreen::new);
        MenuScreens.register(GCMenuTypes.MAGNETIC_CRAFTING_TABLE, MagneticCraftingScreen::new);
        MenuScreens.register(GCMenuTypes.ROCKET_WORKBENCH, RocketWorkbenchScreen::new);
        MenuScreens.register(GCMenuTypes.ROCKET, RocketInventoryScreen::new);
        MenuScreens.register(GCMenuTypes.PARACHEST, ParachestScreen::new);

        EntityRendererRegistry.register(GCEntityTypes.MOON_VILLAGER, MoonVillagerRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_ZOMBIE, EvolvedZombieEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_CREEPER, EvolvedCreeperEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_SKELETON, EvolvedSkeletonEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_SPIDER, EvolvedSpiderEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_ENDERMAN, EvolvedEndermanEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_WITCH, EvolvedWitchEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_EVOKER, EvolvedEvokerEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_PILLAGER, EvolvedPillagerEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.EVOLVED_VINDICATOR, EvolvedVindicatorEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.GAZER, GazerEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.RUMBLER, RumblerEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.COMET_CUBE, CometCubeEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.OLI_GRUB, OliGrubEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.GREY, GreyEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.ARCH_GREY, GreyEntityRenderer::arch);
        EntityRendererRegistry.register(GCEntityTypes.FALLING_METEOR, FallingMeteorRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.BUBBLE, BubbleEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.ROCKET, RocketEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.LANDER, LanderEntityRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.BUGGY, BuggyRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.PARACHEST, ParachestRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.THROWABLE_METEOR_CHUNK, ThrownItemRenderer::new);
        EntityRendererRegistry.register(GCEntityTypes.SKELETON_BOSS, EvolvedSkeletonBossRenderer::new);

        GCBlockEntityRenderer.register();
        GCClientPacketReceiver.register();
        GCEntityModelLayer.register();
        registerFeatureRenderers();
        GalacticraftRocketPartRenderers.register();
        GCKeyBinds.register();



        ParticleProviderRegistry.getInstance().register(GCParticleTypes.DRIPPING_CRUDE_OIL, DrippingCrudeOilProvider::new);
        ParticleProviderRegistry.getInstance().register(GCParticleTypes.FALLING_CRUDE_OIL, FallingCrudeOilProvider::new);
        ParticleProviderRegistry.getInstance().register(GCParticleTypes.DRIPPING_FUEL, DrippingFuelProvider::new);
        ParticleProviderRegistry.getInstance().register(GCParticleTypes.FALLING_FUEL, FallingFuelProvider::new);
        ParticleProviderRegistry.getInstance().register(GCParticleTypes.DRIPPING_SULFURIC_ACID, DrippingSulfuricAcidProvider::new);
        ParticleProviderRegistry.getInstance().register(GCParticleTypes.FALLING_SULFURIC_ACID, FallingSulfuricAcidProvider::new);
        ParticleProviderRegistry.getInstance().register(GCParticleTypes.CRYOGENIC_PARTICLE, CryoFreezeParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(GCParticleTypes.LANDER_FLAME_PARTICLE, LanderParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(GCParticleTypes.SPARK_PARTICLE, SparksParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(GCParticleTypes.LAUNCH_SMOKE_PARTICLE, LaunchSmokeParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(GCParticleTypes.LAUNCH_FLAME, LaunchFlameParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(GCParticleTypes.LAUNCH_FLAME_LAUNCHED, LaunchFlameParticle.LaunchedProvider::new);
        ParticleProviderRegistry.getInstance().register(GCParticleTypes.ACID_VAPOR_PARTICLE, AcidVaporParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(GCParticleTypes.SPLASH_VENUS, SplashParticle.Provider::new);

        FluidRenderingRegistry.register(GCFluids.CRUDE_OIL, GCFluids.FLOWING_CRUDE_OIL, fluidModel(
                Constant.Fluid.CRUDE_OIL_STILL, Constant.Fluid.CRUDE_OIL_FLOWING, false));
        FluidRenderingRegistry.register(GCFluids.FUEL, GCFluids.FLOWING_FUEL, fluidModel(
                Constant.Fluid.FUEL_STILL, Constant.Fluid.FUEL_FLOWING, true));
        FluidRenderingRegistry.register(GCFluids.SULFURIC_ACID, GCFluids.FLOWING_SULFURIC_ACID, fluidModel(
                Constant.Fluid.SULFURIC_ACID_STILL, Constant.Fluid.SULFURIC_ACID_FLOWING, true));
        FluidRenderingRegistry.register(GCFluids.LIQUID_OXYGEN, fluidModel(
                Constant.Fluid.LIQUID_OXYGEN, Constant.Fluid.LIQUID_OXYGEN, false));
        BlockColorRegistry.register(List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return FallenMeteorBlock.colorMultiplier(state);
            }

            @Override
            public Set<Property<?>> relevantProperties() {
                return Set.of(FallenMeteorBlock.HEAT);
            }
        }), GCBlocks.FALLEN_METEOR);
        GCItemTints.register();
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof BlockItemTooltip tooltip) {
                tooltip.appendHoverText(stack, context, lines, flag);
            }
        });
        FluidCanisterFillLevel.register();

        ItemModels.ID_MAPPER.put(Constant.id("rocket"), RocketItemRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Constant.id("flag"), FlagItemRenderer.Unbaked.CODEC);

        InventoryTabRegistry.INSTANCE.register(GCItems.OXYGEN_MASK.getDefaultInstance(), () -> ClientPlayNetworking.send(new OpenGcInventoryPayload()), GCPlayerInventoryMenu.class);
        InventoryTabRegistry.INSTANCE.register(GCItems.ROCKET.getDefaultInstance(), () -> ClientPlayNetworking.send(new OpenRocketPayload()), player -> player.getVehicle() instanceof RocketEntity, RocketMenu.class);

        GCRenderTypes.init();
        CustomUnbakedBlockStateModel.register(GCBlockGeometry.ID, GCBlockGeometry.CODEC);

        net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback.EVENT.register(data -> {
            if (data instanceof CannedFoodTooltip canned) {
                return new ClientCannedFoodTooltip(canned);
            }
            return null;
        });

        Constant.LOGGER.info("Client initialization complete. (Took {}ms.)", System.currentTimeMillis() - startInitTime);
    }

    /**
     * Called after GL render context has been created
     * should be safe to do general initialization here.
     */
    public static void init() {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(GCModelLoader.MODEL_LOADER_ID, GCModelLoader.INSTANCE);
        GCModelLoader.registerModelType(UnbakedObjModel.TYPE);

    }

    @SuppressWarnings("unchecked")
    private static FluidModel.Unbaked fluidModel(String still, String flowing, boolean translucent) {
        return new FluidModel.Unbaked(
                new Material(Constant.Fluid.fluidId(still), translucent),
                new Material(Constant.Fluid.fluidId(flowing), translucent),
                null, null);
    }

    private static void registerFeatureRenderers() {
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, registration, context) -> {
            if (renderer instanceof AvatarRenderer<?> player) {
                registration.register(new OxygenMaskRenderLayer<>(player));
                registration.register(new OxygenTanksRenderLayer<>(player));
            } else if (renderer instanceof WolfRenderer wolf) {
                registration.register(new PetOxygenMaskRenderLayer<>(wolf));
                registration.register(new PetOxygenTanksRenderLayer<>(wolf));
            } else if (renderer instanceof CatRenderer cat) {
                registration.register(new PetOxygenMaskRenderLayer<>(cat));
                registration.register(new PetOxygenTanksRenderLayer<>(cat));
            } else if (renderer instanceof ParrotRenderer parrot) {
                registration.register(new ParrotOxygenGearRenderLayer(parrot));
            }
        });
    }
}
