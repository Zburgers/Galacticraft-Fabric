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

package dev.galacticraft.mod.data.model;

import dev.galacticraft.machinelib.api.data.model.MachineModelGenerator;
import dev.galacticraft.machinelib.client.api.model.MachineTextureBase;
import dev.galacticraft.machinelib.client.api.model.TextureProvider;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.GCBlockRegistry;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.block.decoration.FlagBlock;
import dev.galacticraft.mod.client.model.GCBlockGeometry;
import dev.galacticraft.mod.client.render.item.FlagItemRenderer;
import net.minecraft.client.renderer.item.properties.select.ComponentContents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher;
import net.minecraft.client.renderer.block.dispatch.multipart.Selector;
import dev.galacticraft.mod.content.block.decoration.IronGratingBlock;
import dev.galacticraft.mod.content.block.environment.CavernousVines;
import dev.galacticraft.mod.content.block.environment.MoonTangleBlock;
import dev.galacticraft.mod.content.block.machine.FuelLoaderBlock;
import dev.galacticraft.mod.content.block.machine.ResourceStorageBlock;
import dev.galacticraft.mod.content.block.special.ParachestBlock;
import dev.galacticraft.mod.content.block.special.RocketWorkbench;
import dev.galacticraft.mod.content.block.special.launchpad.AbstractLaunchPad;
import dev.galacticraft.mod.client.model.FluidCanisterFillLevel;
import dev.galacticraft.mod.client.model.GCItemTints;
import dev.galacticraft.mod.content.item.GCItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.BlockFamily;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.client.data.models.blockstates.*;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Contract;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static net.minecraft.client.data.models.BlockModelGenerators.*;

public class GCModelProvider extends FabricModelProvider {
    private static final TexturedModel.Provider DETAILED_DECORATION = TexturedModel.createDefault(GCModelProvider::detailedTexture, ModelTemplates.CUBE_BOTTOM_TOP);

    public GCModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generator) {
        // GENERATE ALL GCBlockFamilies
        List<GCBlockRegistry.DecorationSet> decorations = GCBlocks.BLOCKS.getDecorations();
        Map<Block, TexturedModel> models = new HashMap<>();
        Set<Block> detailedWalls = new HashSet<>();
        for (GCBlockRegistry.DecorationSet decoration : decorations) {
            models.put(decoration.detailedBlock(), DETAILED_DECORATION.get(decoration.detailedBlock()));
            detailedWalls.add(decoration.detailedWall());
        }

        GCBlockFamilies.getAllFamilies()
                .filter(BlockFamily::shouldGenerateModel)
                .forEach(family -> {
                    Block base = family.getBaseBlock();
                    BlockModelGenerators.BlockFamilyProvider provider;
                    if (base == GCBlocks.LUNASLATE) {
                        TexturedModel model = TexturedModel.COLUMN_WITH_WALL.get(base);
                        var columnGenerator = new BlockModelGenerators(definition -> {
                            if (definition.block() == base) {
                                generator.blockStateOutput.accept(createMirroredColumnGenerator(base,
                                        plainModel(ModelLocationUtils.getModelLocation(base)), model.getMapping(), generator.modelOutput));
                            } else {
                                generator.blockStateOutput.accept(definition);
                            }
                        }, generator.itemModelOutput, generator.modelOutput);
                        provider = columnGenerator.new BlockFamilyProvider(model.getMapping()).fullBlock(base, model.getTemplate());
                    } else if (models.containsKey(base)) {
                        TexturedModel model = models.get(base);
                        provider = generator.new BlockFamilyProvider(model.getMapping()).fullBlock(base, model.getTemplate());
                    } else {
                        provider = generator.family(base);
                    }
                    provider.skipGeneratingModelsFor.addAll(detailedWalls);
                    provider.generateFor(family);
                });

        // DETAILED WALL - Special case!
        for (GCBlockRegistry.DecorationSet decorationSet : decorations) {
            this.detailedWall(generator, decorationSet.detailedBlock(), decorationSet.detailedWall());
        }

        // TORCHES
        generator.createNormalTorch(GCBlocks.GLOWSTONE_TORCH, GCBlocks.GLOWSTONE_WALL_TORCH);
        generator.createNormalTorch(GCBlocks.UNLIT_TORCH, GCBlocks.UNLIT_WALL_TORCH);
        generator.createNormalTorch(GCBlocks.UNLIT_SOUL_TORCH, GCBlocks.UNLIT_SOUL_WALL_TORCH);

        // LANTERNS
        generator.createLantern(GCBlocks.GLOWSTONE_LANTERN);
        generator.createLantern(GCBlocks.UNLIT_LANTERN);
        generator.createLantern(GCBlocks.UNLIT_SOUL_LANTERN);

        // MOON NATURAL
        this.createMoonTurf(generator);
        generator.createTrivialCube(GCBlocks.MOON_DIRT);
        createRotatedDelegate(generator, GCBlocks.MOON_DIRT_PATH);
        generator.createTrivialCube(GCBlocks.MOON_DUNGEON_BRICK);
        generator.createTrivialCube(GCBlocks.CHISELED_MOON_ROCK_BRICK);
        generator.createAxisAlignedPillarBlock(GCBlocks.MOON_ROCK_PILLAR, TexturedModel.COLUMN);
        generator.createAxisAlignedPillarBlock(GCBlocks.OLIVINE_BLOCK, TexturedModel.COLUMN);
        generator.createTrivialCube(GCBlocks.BUDDING_OLIVINE);

        // MARS NATURAL
        generator.createTrivialCube(GCBlocks.MARS_SURFACE_ROCK);
        generator.createTrivialCube(GCBlocks.MARS_SUB_SURFACE_ROCK);

        // ASTEROID NATURAL
        generator.createTrivialCube(GCBlocks.ASTEROID_ROCK);
        generator.createTrivialCube(GCBlocks.ASTEROID_ROCK_1);
        generator.createTrivialCube(GCBlocks.ASTEROID_ROCK_2);
        generator.createTrivialCube(GCBlocks.DENSE_ICE);

        // VENUS NATURAL
        generator.createTrivialCube(GCBlocks.SOFT_VENUS_ROCK);
        generator.createTrivialCube(GCBlocks.HARD_VENUS_ROCK);
        generator.createTrivialCube(GCBlocks.SCORCHED_VENUS_ROCK);
        generator.createTrivialCube(GCBlocks.VOLCANIC_ROCK);
        generator.createTrivialCube(GCBlocks.PUMICE);
        this.createVaporSpout(generator);

        // MISC DECOR
        generator.createNonTemplateHorizontalBlock(GCBlocks.TIN_LADDER);
        generator.registerSimpleFlatItemModel(GCBlocks.TIN_LADDER);
        this.createIronGrating(generator);

        // SPECIAL
        createWalkway(generator, GCBlocks.WALKWAY, Constant.id("block/walkway_connector"), 0.125F, Constant.id("block/walkway"));
        createWalkway(generator, GCBlocks.FLUID_PIPE_WALKWAY, ModelLocationUtils.getModelLocation(GCBlocks.GLASS_FLUID_PIPE), 0.125F, Constant.id("block/walkway"));
        createWalkway(generator, GCBlocks.WIRE_WALKWAY, ModelLocationUtils.getModelLocation(GCBlocks.ALUMINUM_WIRE), 0.125F, Constant.id("block/walkway"));
        createWalkway(generator, GCBlocks.HEAVY_WIRE_WALKWAY, ModelLocationUtils.getModelLocation(GCBlocks.HEAVY_ALUMINUM_WIRE), 0.1875F,
                Constant.id("block/heavy_wire_walkway"));
        createGeometryModel(generator, GCBlocks.ALUMINUM_WIRE, GCBlockGeometry.pipe(ModelLocationUtils.getModelLocation(GCBlocks.ALUMINUM_WIRE), 0.125F));
        createGeometryModel(generator, GCBlocks.HEAVY_ALUMINUM_WIRE, GCBlockGeometry.pipe(ModelLocationUtils.getModelLocation(GCBlocks.HEAVY_ALUMINUM_WIRE), 0.1875F));
        createGeometryModel(generator, GCBlocks.CANNED_FOOD, GCBlockGeometry.cannedFood());

        for (Block flag : GCBlocks.FLAGS.colorMap().values()) {
            generator.blockStateOutput.accept(
                    MultiVariantGenerator.dispatch(flag).with(
                            PropertyDispatch.initial(FlagBlock.SECTION)
                                    .select(FlagBlock.Section.BOTTOM, plainVariant(Constant.id("block/flagpole_bottom")))
                                    .select(FlagBlock.Section.MIDDLE, plainVariant(Constant.id("block/flagpole_middle")))
                                    .select(FlagBlock.Section.TOP, plainVariant(Constant.id("block/flagpole_top")))
                    )
            );
        }

        for (Block pipe : GCBlocks.GLASS_FLUID_PIPES.values()) {
            createGeometryModel(generator, pipe, GCBlockGeometry.pipe(ModelLocationUtils.getModelLocation(pipe), 0.125F));

        }


        generator.createTrivialCube(GCBlocks.SEALABLE_ALUMINUM_WIRE);
        generator.createTrivialCube(GCBlocks.HEAVY_SEALABLE_ALUMINUM_WIRE);
        for (Block pipe : GCBlocks.SEALABLE_FLUID_PIPES.values()) {
            generator.createTrivialCube(pipe);
        }
        createLaunchPadBlock(GCBlocks.FUELING_PAD, generator);
        createLaunchPadBlock(GCBlocks.ROCKET_LAUNCH_PAD, generator);
        this.createMagneticCraftingTable(generator);
        this.createRocketWorkbench(generator);
        generator.createNonTemplateModelBlock(GCBlocks.FALLEN_METEOR);
        generator.createNonTemplateModelBlock(GCBlocks.BOSS_SPAWNER, Blocks.SPAWNER);
        generator.registerSimpleItemModel(GCBlocks.BOSS_SPAWNER, ModelLocationUtils.getModelLocation(Blocks.SPAWNER));

        // VACUUM GLASS
        createGeometryModel(generator, GCBlocks.VACUUM_GLASS, GCBlockGeometry.vacuumGlass());
        createGeometryModel(generator, GCBlocks.CLEAR_VACUUM_GLASS, GCBlockGeometry.vacuumGlass());
        createGeometryModel(generator, GCBlocks.STRONG_VACUUM_GLASS, GCBlockGeometry.vacuumGlass());

        // MOON GLASS
        generator.createGlassBlocks(GCBlocks.OLIVINE_GLASS, GCBlocks.OLIVINE_GLASS_PANE);
        generator.createGlassBlocks(GCBlocks.MOON_GLASS, GCBlocks.MOON_GLASS_PANE);

        // ORES
        generator.createTrivialCube(GCBlocks.MARS_IRON_ORE);
        generator.createTrivialCube(GCBlocks.ASTEROID_IRON_ORE);

        generator.createTrivialCube(GCBlocks.MOON_COPPER_ORE);
        generator.createTrivialCube(GCBlocks.LUNASLATE_COPPER_ORE);
        generator.createTrivialCube(GCBlocks.MARS_COPPER_ORE);
        generator.createTrivialCube(GCBlocks.VENUS_COPPER_ORE);

        generator.createTrivialCube(GCBlocks.SILICON_ORE);
        generator.createTrivialCube(GCBlocks.DEEPSLATE_SILICON_ORE);
        generator.createTrivialCube(GCBlocks.ASTEROID_SILICON_ORE);

        generator.createTrivialCube(GCBlocks.TIN_ORE);
        generator.createTrivialCube(GCBlocks.DEEPSLATE_TIN_ORE);
        generator.createTrivialCube(GCBlocks.MOON_TIN_ORE);
        generator.createTrivialCube(GCBlocks.LUNASLATE_TIN_ORE);
        generator.createTrivialCube(GCBlocks.MARS_TIN_ORE);
        generator.createTrivialCube(GCBlocks.VENUS_TIN_ORE);

        generator.createTrivialCube(GCBlocks.ALUMINUM_ORE);
        generator.createTrivialCube(GCBlocks.DEEPSLATE_ALUMINUM_ORE);
        generator.createTrivialCube(GCBlocks.ASTEROID_ALUMINUM_ORE);
        generator.createTrivialCube(GCBlocks.VENUS_ALUMINUM_ORE);

        generator.createTrivialCube(GCBlocks.MOON_CHEESE_ORE);

        generator.createTrivialCube(GCBlocks.LUNAR_SAPPHIRE_ORE);

        generator.createTrivialCube(GCBlocks.DESH_ORE);

        generator.createTrivialCube(GCBlocks.ILMENITE_ORE);

        generator.createTrivialCube(GCBlocks.GALENA_ORE);

        generator.createTrivialCube(GCBlocks.SOLAR_ORE);

        this.createOlivineCluster(generator, GCBlocks.OLIVINE_CLUSTER);
        generator.registerSimpleFlatItemModel(GCBlocks.OLIVINE_CLUSTER, "_vertical");
        generator.createTrivialCube(GCBlocks.OLIVINE_BASALT);
        generator.createTrivialCube(GCBlocks.RICH_OLIVINE_BASALT);

        // COMPACT MINERAL BLOCKS
        generator.createTrivialCube(GCBlocks.SILICON_BLOCK);
        generator.createTrivialCube(GCBlocks.METEORIC_IRON_BLOCK);
        generator.createTrivialCube(GCBlocks.DESH_BLOCK);
        generator.createTrivialCube(GCBlocks.ALUMINUM_BLOCK);
        generator.createTrivialCube(GCBlocks.TIN_BLOCK);
        generator.createTrivialCube(GCBlocks.TITANIUM_BLOCK);
        generator.createTrivialCube(GCBlocks.LEAD_BLOCK);
        generator.createTrivialCube(GCBlocks.LUNAR_SAPPHIRE_BLOCK);
        generator.createTrivialCube(GCBlocks.RAW_METEORIC_IRON_BLOCK);
        generator.createTrivialBlock(GCBlocks.RAW_DESH_BLOCK,
                TexturedModel.createDefault(block -> TextureMapping.cube(Blocks.RAW_GOLD_BLOCK), ModelTemplates.CUBE_ALL));
        generator.createTrivialBlock(GCBlocks.RAW_ALUMINUM_BLOCK,
                TexturedModel.createDefault(block -> TextureMapping.cube(Blocks.RAW_IRON_BLOCK), ModelTemplates.CUBE_ALL));
        generator.createTrivialBlock(GCBlocks.RAW_TIN_BLOCK,
                TexturedModel.createDefault(block -> TextureMapping.cube(Blocks.RAW_IRON_BLOCK), ModelTemplates.CUBE_ALL));
        generator.createTrivialBlock(GCBlocks.RAW_TITANIUM_BLOCK,
                TexturedModel.createDefault(block -> TextureMapping.cube(Blocks.RAW_IRON_BLOCK), ModelTemplates.CUBE_ALL));
        generator.createTrivialBlock(GCBlocks.RAW_LEAD_BLOCK,
                TexturedModel.createDefault(block -> TextureMapping.cube(Blocks.RAW_COPPER_BLOCK), ModelTemplates.CUBE_ALL));

        // CHEESE BLOCKS
        generator.createTrivialCube(GCBlocks.MOON_CHEESE_BLOCK);
        generator.createAxisAlignedPillarBlock(GCBlocks.MOON_CHEESE_LOG, TexturedModel.COLUMN);
        generator.createTrivialCube(GCBlocks.MOON_CHEESE_LEAVES);

        this.createCheeseWheel(generator);
        this.createCandleCheeseWheel(generator, Blocks.CANDLE, GCBlocks.CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.WHITE), GCBlocks.WHITE_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.ORANGE), GCBlocks.ORANGE_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.MAGENTA), GCBlocks.MAGENTA_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.LIGHT_BLUE), GCBlocks.LIGHT_BLUE_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.YELLOW), GCBlocks.YELLOW_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.LIME), GCBlocks.LIME_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.PINK), GCBlocks.PINK_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.GRAY), GCBlocks.GRAY_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.LIGHT_GRAY), GCBlocks.LIGHT_GRAY_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.CYAN), GCBlocks.CYAN_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.PURPLE), GCBlocks.PURPLE_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.BLUE), GCBlocks.BLUE_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.BROWN), GCBlocks.BROWN_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.GREEN), GCBlocks.GREEN_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.RED), GCBlocks.RED_CANDLE_MOON_CHEESE_WHEEL);
        this.createCandleCheeseWheel(generator, Blocks.DYED_CANDLE.pick(DyeColor.BLACK), GCBlocks.BLACK_CANDLE_MOON_CHEESE_WHEEL);

        // MOON VILLAGER SPECIAL
        Identifier cartographyTable = ModelLocationUtils.getModelLocation(Blocks.CARTOGRAPHY_TABLE);
        generator.blockStateOutput.accept(MultiVariantGenerator.dispatch(GCBlocks.LUNAR_CARTOGRAPHY_TABLE, plainVariant(cartographyTable)));
        generator.registerSimpleItemModel(GCBlocks.LUNAR_CARTOGRAPHY_TABLE, cartographyTable);

        // MISC WORLD GEN
        this.createCavernousVines(generator);
        this.createMoonShrubs(generator);
        this.createMoonWeed(generator);
        this.createMoonTangle(generator);
        generator.createTrivialCube(GCBlocks.MOON_MOSS);
        var door = GCBlocks.METEORIC_IRON_DOOR;
        var ironDoor = Blocks.IRON_DOOR;
        generator.blockStateOutput.accept(createDoor(door,
                plainVariant(ModelTemplates.DOOR_BOTTOM_LEFT.getDefaultModelLocation(ironDoor)),
                plainVariant(ModelTemplates.DOOR_BOTTOM_LEFT_OPEN.getDefaultModelLocation(ironDoor)),
                plainVariant(ModelTemplates.DOOR_BOTTOM_RIGHT.getDefaultModelLocation(ironDoor)),
                plainVariant(ModelTemplates.DOOR_BOTTOM_RIGHT_OPEN.getDefaultModelLocation(ironDoor)),
                plainVariant(ModelTemplates.DOOR_TOP_LEFT.getDefaultModelLocation(ironDoor)),
                plainVariant(ModelTemplates.DOOR_TOP_LEFT_OPEN.getDefaultModelLocation(ironDoor)),
                plainVariant(ModelTemplates.DOOR_TOP_RIGHT.getDefaultModelLocation(ironDoor)),
                plainVariant(ModelTemplates.DOOR_TOP_RIGHT_OPEN.getDefaultModelLocation(ironDoor))));
        generator.registerSimpleFlatItemModel(door.asItem());

        // DUMMY
        generator.createAirLikeBlock(GCBlocks.SOLAR_PANEL_PART, GCItems.BLUE_SOLAR_WAFER);

        // MISC MACHINES
//        generator.createNonTemplateModelBlock(GCBlocks.CRYOGENIC_CHAMBER);
        generator.createNonTemplateModelBlock(GCBlocks.PLAYER_TRANSPORT_TUBE);

        //todo gen models (not just blockstates)
        MachineModelGenerator.setupMachineBaseTextures(generator, Constant.MOD_ID, MachineTextureBase.prefixed(Constant.MOD_ID, "block/machine"));

        createTrivialFrontFaceMachine(generator, GCBlocks.ELECTRIC_ARC_FURNACE);
        createTrivialFrontFaceMachine(generator, GCBlocks.ELECTRIC_FURNACE);

        createSolarPanel(generator, GCBlocks.BASIC_SOLAR_PANEL);
        createSolarPanel(generator, GCBlocks.ADVANCED_SOLAR_PANEL);

        MachineModelGenerator.createTrivialMachine(generator, GCBlocks.REFINERY, TextureProvider.builder(Constant.MOD_ID)
                .sides("block/machine_side")
                .front("block/refinery_front")
                .back("block/refinery_back")
                .build()
        );

        createFuelLoader(generator, GCBlocks.FUEL_LOADER);

        createOxygenCompressor(generator, GCBlocks.OXYGEN_COMPRESSOR);
        createOxygenCompressor(generator, GCBlocks.OXYGEN_DECOMPRESSOR);

        createResourceStorageBlock(generator, GCBlocks.OXYGEN_STORAGE_MODULE);
        createResourceStorageBlock(generator, GCBlocks.ENERGY_STORAGE_MODULE);

        createActiveMachine(generator, GCBlocks.CIRCUIT_FABRICATOR,
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/circuit_fabricator_active")
                        .build(),
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/circuit_fabricator")
                        .build()
        );

        createFoodCanner(generator, GCBlocks.FOOD_CANNER,
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/food_canner_active")
                        .build(),
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/food_canner")
                        .build(),
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/food_canner_empty")
                        .build()
        );

        createCoalGenerator(generator, GCBlocks.COAL_GENERATOR,
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/coal_generator_active")
                        .build(),
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/coal_generator")
                        .build(),
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/coal_generator_cooling")
                        .build(),
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/coal_generator_warming")
                        .build()
        );

        createCompressor(generator, GCBlocks.COMPRESSOR,
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/compressor_active")
                        .build(),
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/compressor")
                        .build(),
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/compressor_lit")
                        .build()
        );

        createActiveMachine(generator, GCBlocks.ELECTRIC_COMPRESSOR,
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/electric_compressor_active")
                        .build(),
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .front("block/electric_compressor")
                        .build()
        );

        createActiveMachine(generator, GCBlocks.OXYGEN_SEALER,
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .top("block/oxygen_sealer_top_active")
                        .build(),
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/machine_side")
                        .top("block/oxygen_sealer_top")
                        .build()
        );

        createFullCubeActiveMachine(generator, GCBlocks.OXYGEN_COLLECTOR);
        createFullCubeActiveMachine(generator, GCBlocks.OXYGEN_BUBBLE_DISTRIBUTOR);

        createActiveMachine(generator, GCBlocks.OXYGEN_DETECTOR,
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/oxygen_detector_side_active")
                        .top("block/oxygen_detector_top_active")
                        .bottom("block/oxygen_detector_top_active")
                        .build(),
                TextureProvider.builder(Constant.MOD_ID)
                        .sides("block/oxygen_detector_side")
                        .top("block/oxygen_detector_top")
                        .bottom("block/oxygen_detector_top")
                        .build()
        );

        generator.createNonTemplateModelBlock(GCBlocks.CRUDE_OIL);
        generator.createNonTemplateModelBlock(GCBlocks.FUEL);
        generator.createNonTemplateModelBlock(GCBlocks.SULFURIC_ACID);

        generator.createTrivialCube(GCBlocks.AIR_LOCK_FRAME);
        this.createAirLockController(generator);

        this.createParachests(generator);
    }

    private static void createFullCubeActiveMachine(BlockModelGenerators generator, Block block) {
        createActiveMachine(generator, block,
                TextureProvider.all(TextureMapping.getBlockTexture(block, "_active")),
                TextureProvider.all(TextureMapping.getBlockTexture(block))
        );
    }

    private static void createCoalGenerator(BlockModelGenerators generator, Block block, TextureProvider activeTex, TextureProvider inactiveTex, TextureProvider coolingTex, TextureProvider warmingTex) {
        Identifier inactive = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block), inactiveTex);
        Identifier active = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, "_active"), activeTex);
        Identifier cooling = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, "_cooling"), coolingTex);
        Identifier warming = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, "_warming"), warmingTex);

        MachineModelGenerator.generateMachineDefinition(generator, block, Map.of(
                "hot=false,lit=false", inactive,
                "hot=false,lit=true", warming,
                "hot=true,lit=false", cooling,
                "hot=true,lit=true", active
        ), inactive);
    }

    private static void createCompressor(BlockModelGenerators generator, Block block, TextureProvider activeTex, TextureProvider inactiveTex, TextureProvider litTex) {
        Identifier inactive = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block), inactiveTex);
        Identifier active = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, "_active"), activeTex);
        Identifier lit = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, "_lit"), litTex);

        MachineModelGenerator.generateMachineDefinition(generator, block, Map.of(
                "active=false,lit=false", inactive,
                "active=true,lit=false", inactive,
                "active=false,lit=true", lit,
                "active=true,lit=true", active
        ), inactive);
    }

    private static void createFuelLoader(BlockModelGenerators generator, Block block) {
        Identifier[] ids = new Identifier[10];
        for (int i = 0; i < 10; i++) {
            ids[i] = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, i == 9 ? "" : "_" + i), TextureProvider.builder(Constant.MOD_ID)
                    .front(TextureMapping.getBlockTexture(block, "_" + i))
                    .back(TextureMapping.getBlockTexture(block, "_" + i))
                    .build()
            );
        }
        Map<String, Identifier> variants = new LinkedHashMap<>();
        for (int i = 0; i < ids.length; i++) {
            variants.put(FuelLoaderBlock.AMOUNT.getName() + "=" + i, ids[i]);
        }
        MachineModelGenerator.generateMachineDefinition(generator, block, variants, ids[9]);
    }

    private static void createFoodCanner(BlockModelGenerators generator, Block block, TextureProvider activeTex, TextureProvider canTex, TextureProvider emptyTex) {
        Identifier can = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block), canTex);
        Identifier active = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, "_active"), activeTex);
        Identifier empty = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, "_empty"), emptyTex);

        MachineModelGenerator.generateMachineDefinition(generator, block, Map.of(
                "active=false,can=false", empty,
                "active=true,can=false", empty,
                "active=false,can=true", can,
                "active=true,can=true", active
        ), can);
    }

    private static void createResourceStorageBlock(BlockModelGenerators generator, Block block) {
        Identifier[] ids = new Identifier[9];
        for (int i = 0; i < 9; i++) {
            ids[i] = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, i == 8 ? "" : "_" + i), TextureProvider.builder(Constant.MOD_ID)
                    .front(TextureMapping.getBlockTexture(block, "_" + i))
                    .back(TextureMapping.getBlockTexture(block, "_" + i))
                    .build()
            );
        }
        Map<String, Identifier> variants = new LinkedHashMap<>();
        for (int i = 0; i < ids.length; i++) {
            variants.put(ResourceStorageBlock.AMOUNT.getName() + "=" + i, ids[i]);
        }
        MachineModelGenerator.generateMachineDefinition(generator, block, variants, ids[8]);
    }

    private static void createActiveMachine(BlockModelGenerators generator, Block block, TextureProvider activeTex, TextureProvider inactiveTex) {
        Identifier inactive = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block), inactiveTex);
        Identifier active = MachineModelGenerator.generateMachineModel(generator, MachineModelGenerator.getMachineModelLocation(block, "_active"), activeTex);

        MachineModelGenerator.generateMachineDefinition(generator, block, Map.of(
                "active=false", inactive,
                "active=true", active
        ), inactive);
    }

    private static void createWalkway(BlockModelGenerators generator, Block walkway, Identifier texture, float radius,
                                      Identifier walkwayPlatform) {
        MultiPartGenerator blockState = MultiPartGenerator.multiPart(walkway)
                .with(condition().term(BlockStateProperties.FACING, Direction.UP), plainVariant(walkwayPlatform))
                .with(condition().term(BlockStateProperties.FACING, Direction.DOWN), plainVariant(walkwayPlatform).with(X_ROT_180))
                .with(condition().term(BlockStateProperties.FACING, Direction.NORTH), plainVariant(walkwayPlatform).with(X_ROT_90))
                .with(condition().term(BlockStateProperties.FACING, Direction.SOUTH), plainVariant(walkwayPlatform).with(X_ROT_270))
                .with(condition().term(BlockStateProperties.FACING, Direction.EAST), plainVariant(walkwayPlatform).with(Y_ROT_90).with(X_ROT_90))
                .with(condition().term(BlockStateProperties.FACING, Direction.WEST), plainVariant(walkwayPlatform).with(Y_ROT_90).with(X_ROT_270));
        var parts = new java.util.ArrayList<Selector>();
        parts.add(new Selector(java.util.Optional.empty(), GCBlockGeometry.pipe(texture, radius)));
        parts.add(new Selector(java.util.Optional.empty(), GCBlockGeometry.walkwayCenter(texture, radius)));
        parts.addAll(blockState.create().multiPart().orElseThrow().selectors());
        var definition = new BlockStateModelDispatcher(java.util.Optional.empty(),
                java.util.Optional.of(new BlockStateModelDispatcher.MultiPartDefinition(parts)));
        addBlockModelDefinition(generator, walkway, definition);
    }

    private static void createGeometryModel(BlockModelGenerators generator, Block block, GCBlockGeometry geometry) {
        var variants = new BlockStateModelDispatcher.SimpleModelSelectors(java.util.Map.of("", geometry));
        addBlockModelDefinition(generator, block, new BlockStateModelDispatcher(java.util.Optional.of(variants), java.util.Optional.empty()));
    }

    private static void addBlockModelDefinition(BlockModelGenerators generator, Block block, BlockStateModelDispatcher definition) {
        generator.blockStateOutput.accept(new BlockModelDefinitionGenerator() {
            @Override
            public Block block() {
                return block;
            }

            @Override
            public BlockStateModelDispatcher create() {
                return definition;
            }
        });
    }

    private static void createOxygenCompressor(BlockModelGenerators generator, Block compressor) {
        MachineModelGenerator.createTrivialMachine(generator, compressor, TextureProvider.builder(Constant.MOD_ID)
                .sides("block/machine_side")
                .front(TextureMapping.getBlockTexture(compressor))
                .back("block/oxygen_compressor_back")
                .build()
        );
    }

    private static void createTrivialFrontFaceMachine(BlockModelGenerators generator, Block block) {
        MachineModelGenerator.createTrivialMachine(generator, block, TextureProvider.builder(Constant.MOD_ID)
                .sides("block/machine_side")
                .front(TextureMapping.getBlockTexture(block))
                .build()
        );
    }

    private static void createSolarPanel(BlockModelGenerators generator, Block block) {
        MachineModelGenerator.createTrivialMachine(generator, block, TextureProvider.builder(Constant.MOD_ID)
                .sides("block/machine_side")
                .topOverride("block/solar_panel")
                .front(TextureMapping.getBlockTexture(block))
                .build()
        );
    }

    private static VariantMutator getRotationFromDirection(Direction direction) {
        return switch (direction) {
            case DOWN, UP, NORTH -> NOP;
            case SOUTH -> Y_ROT_180;
            case WEST -> Y_ROT_270;
            case EAST -> Y_ROT_90;
        };
    }

    private void createMoonTurf(BlockModelGenerators generator) {
        var block = GCBlocks.MOON_TURF;
        var textureMapping = new TextureMapping()
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(GCBlocks.MOON_DIRT))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_block_top"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_block_side"));
        createAutoGeneratedModel(generator, block, ModelTemplates.CUBE_BOTTOM_TOP.create(block, textureMapping, generator.modelOutput));
    }

    private void createVaporSpout(BlockModelGenerators generator) {
        var textureMapping = new TextureMapping().put(TextureSlot.SIDE, TextureMapping.getBlockTexture(GCBlocks.SOFT_VENUS_ROCK)).put(TextureSlot.TOP, TextureMapping.getBlockTexture(GCBlocks.VAPOR_SPOUT, "_top"));
        Block block = GCBlocks.VAPOR_SPOUT;
        createAutoGeneratedModel(generator, block, ModelTemplates.CUBE_TOP.create(block, textureMapping, generator.modelOutput));
    }

    private void createAirLockController(BlockModelGenerators generator) {
        var block = GCBlocks.AIR_LOCK_CONTROLLER;
        var textureMapping = TextureMapping.column(TextureMapping.getBlockTexture(block), TextureMapping.getBlockTexture(GCBlocks.AIR_LOCK_FRAME));
        createAutoGeneratedModel(generator, block, ModelTemplates.CUBE_COLUMN.create(block, textureMapping, generator.modelOutput));
    }

    private void createMagneticCraftingTable(BlockModelGenerators generator) {
        var block = GCBlocks.MAGNETIC_CRAFTING_TABLE;
        Identifier model = ModelTemplates.CUBE_BOTTOM_TOP.create(block, TextureMapping.cubeBottomTop(block), generator.modelOutput);

        generator.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(block, plainVariant(model))
                        .with(ROTATIONS_COLUMN_WITH_FACING)
        );
    }

    private void createRocketWorkbench(BlockModelGenerators generator) {
        var block = GCBlocks.ROCKET_WORKBENCH;
        var textureMapping = new TextureMapping()
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(block, "_bottom"))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_top"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_side"));
        Identifier resourceLocation = ModelTemplates.CUBE_BOTTOM_TOP.create(block, textureMapping, generator.modelOutput);

        generator.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(PropertyDispatch.initial(RocketWorkbench.FACING)
                .generate(dir -> plainVariant(resourceLocation).with(getRotationFromDirection(dir)))
        ));

    }

    private void createParachests(BlockModelGenerators generator) {
        var para = MultiPartGenerator.multiPart(GCBlocks.PARACHEST);
        Direction.Plane.HORIZONTAL.forEach(state -> {
            para.with(condition().term(ParachestBlock.FACING, state), plainVariant(Identifier.parse("galacticraft:block/parachest/parachest")).with(getRotationFromDirection(state)));
        });
        GCBlocks.PARACHEST.getStateDefinition().getPossibleStates().forEach(state -> {
            para.with(condition().term(ParachestBlock.FACING, state.getValue(ParachestBlock.FACING)).term(ParachestBlock.COLOR, state.getValue(ParachestBlock.COLOR)), plainVariant(Identifier.parse("galacticraft:block/parachest/" + state.getValue(ParachestBlock.COLOR) + "_chute")).with(getRotationFromDirection(state.getValue(ParachestBlock.FACING))));
        });
        generator.blockStateOutput.accept(para);
    }

    private void createAutoGeneratedModel(BlockModelGenerators generator, Block block, Identifier id) {
        generator.blockStateOutput.accept(createSimpleBlock(block, plainVariant(id)));
    }

    private void createIronGrating(BlockModelGenerators generator) {
        var block = GCBlocks.IRON_GRATING;
        generator.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
                .with(PropertyDispatch.initial(IronGratingBlock.STATE)
                        .select(IronGratingBlock.State.LOWER, plainVariant(ModelLocationUtils.getModelLocation(block, "_lower")))
                        .select(IronGratingBlock.State.UPPER, plainVariant(ModelLocationUtils.getModelLocation(block, "_upper")))));
        generator.registerSimpleItemModel(block, ModelLocationUtils.getModelLocation(block, "_lower"));
    }

    private void detailedWall(BlockModelGenerators generator, Block base, Block wall) {
        // TODO: unique textures for the top and bottom of walls rather than using the base block textures?
        var mapping = GCModelProvider.detailedTexture(base);
        var wallPost = GCModelTemplates.DETAILED_WALL_POST.create(wall, mapping, generator.modelOutput);
        var wallLowSide = GCModelTemplates.DETAILED_WALL_LOW_SIDE.create(wall, mapping, generator.modelOutput);
        var wallTallSide = GCModelTemplates.DETAILED_WALL_TALL_SIDE.create(wall, mapping, generator.modelOutput);
        generator.blockStateOutput.accept(createWall(wall, plainVariant(wallPost), plainVariant(wallLowSide), plainVariant(wallTallSide)));
        var wallInventory = GCModelTemplates.DETAILED_WALL_INVENTORY.create(wall, mapping, generator.modelOutput);
        generator.registerSimpleItemModel(wall, wallInventory);
    }

    private static void createRotatedDelegate(BlockModelGenerators generator, Block block) {
        generator.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, rotatedVariants(ModelLocationUtils.getModelLocation(block))));
    }

    @Override
    public void generateItemModels(ItemModelGenerators generator) {
        // MATERIALS
        generator.generateFlatItem(GCItems.SILICON, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.RAW_METEORIC_IRON, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.METEORIC_IRON_INGOT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.METEORIC_IRON_NUGGET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_METEORIC_IRON, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.RAW_DESH, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.DESH_INGOT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.DESH_NUGGET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_DESH, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.RAW_LEAD, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.LEAD_INGOT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.LEAD_NUGGET, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.RAW_ALUMINUM, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ALUMINUM_INGOT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ALUMINUM_NUGGET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_ALUMINUM, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.RAW_TIN, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TIN_INGOT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TIN_NUGGET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_TIN, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.RAW_TITANIUM, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TITANIUM_INGOT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TITANIUM_NUGGET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_TITANIUM, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.COMPRESSED_BRONZE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_COPPER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_IRON, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.COMPRESSED_STEEL, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.LUNAR_SAPPHIRE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.OLIVINE_SHARD, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.DESH_STICK, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.CARBON_FRAGMENTS, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.SOLAR_DUST, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BASIC_WAFER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ADVANCED_WAFER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BEAM_CORE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.CANVAS, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.FLUID_MANIPULATOR, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.OXYGEN_CONCENTRATOR, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.OXYGEN_FAN, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.OXYGEN_VENT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.SENSOR_LENS, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BLUE_SOLAR_WAFER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.SINGLE_SOLAR_MODULE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.FULL_SOLAR_PANEL, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.SOLAR_ARRAY_WAFER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.SOLAR_ARRAY_PANEL, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.STEEL_POLE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.COPPER_CANISTER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TIN_CANISTER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.THERMAL_CLOTH, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ISOTHERMAL_FABRIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ORION_DRIVE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ATMOSPHERIC_VALVE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.AMBIENT_THERMAL_CONTROLLER, ModelTemplates.FLAT_ITEM);

        for (Item flag : GCItems.FLAGS.colorMap().values()) {
            generator.itemModelOutput.accept(flag, ItemModelUtils.specialModel(
                    Constant.id("item/template_flag"), FlagItemRenderer.Unbaked.INSTANCE));
        }

        var chuteCases = java.util.Arrays.stream(DyeColor.values()).map(color ->
                ItemModelUtils.when(color, ItemModelUtils.plainModel(Constant.id("block/parachest/" + color.getName() + "_chute"))))
                .toList();
        generator.itemModelOutput.accept(GCBlocks.PARACHEST.asItem(), ItemModelUtils.composite(
                ItemModelUtils.plainModel(Constant.id("block/parachest/parachest")),
                ItemModelUtils.select(new ComponentContents<>(DataComponents.BASE_COLOR),
                        ItemModelUtils.plainModel(Constant.id("block/parachest/white_chute")), chuteCases)));
        generator.itemModelOutput.accept(GCBlocks.ALUMINUM_WIRE.asItem(), ItemModelUtils.plainModel(
                GCModelTemplates.PIPE_INVENTORY.create(ModelLocationUtils.getModelLocation(GCBlocks.ALUMINUM_WIRE.asItem()), TextureMapping.layer0(GCBlocks.ALUMINUM_WIRE), generator.modelOutput)));
        generator.itemModelOutput.accept(GCBlocks.HEAVY_ALUMINUM_WIRE.asItem(), ItemModelUtils.plainModel(
                GCModelTemplates.HEAVY_PIPE_INVENTORY.create(ModelLocationUtils.getModelLocation(GCBlocks.HEAVY_ALUMINUM_WIRE.asItem()), TextureMapping.layer0(GCBlocks.HEAVY_ALUMINUM_WIRE), generator.modelOutput)));
        for (Block pipe : GCBlocks.GLASS_FLUID_PIPES.values()) {
            generator.itemModelOutput.accept(pipe.asItem(), ItemModelUtils.plainModel(
                    GCModelTemplates.PIPE_INVENTORY.create(ModelLocationUtils.getModelLocation(pipe.asItem()), TextureMapping.layer0(pipe), generator.modelOutput)));
        }

        generator.itemModelOutput.accept(GCBlocks.WALKWAY.asItem(), ItemModelUtils.plainModel(
                GCModelTemplates.WALKWAY_INVENTORY.create(ModelLocationUtils.getModelLocation(GCBlocks.WALKWAY.asItem()), TextureMapping.defaultTexture(new Material(Constant.id("block/walkway_connector"))), generator.modelOutput)));
        generator.itemModelOutput.accept(GCBlocks.FLUID_PIPE_WALKWAY.asItem(), ItemModelUtils.plainModel(
                GCModelTemplates.WALKWAY_INVENTORY.create(ModelLocationUtils.getModelLocation(GCBlocks.FLUID_PIPE_WALKWAY.asItem()), TextureMapping.defaultTexture(new Material(Constant.id("block/glass_fluid_pipe"))), generator.modelOutput)));
        generator.itemModelOutput.accept(GCBlocks.WIRE_WALKWAY.asItem(), ItemModelUtils.plainModel(
                GCModelTemplates.WALKWAY_INVENTORY.create(ModelLocationUtils.getModelLocation(GCBlocks.WIRE_WALKWAY.asItem()), TextureMapping.defaultTexture(new Material(Constant.id("block/aluminum_wire"))), generator.modelOutput)));
        generator.itemModelOutput.accept(GCBlocks.HEAVY_WIRE_WALKWAY.asItem(), ItemModelUtils.plainModel(
                GCModelTemplates.HEAVY_WALKWAY_INVENTORY.create(ModelLocationUtils.getModelLocation(GCBlocks.HEAVY_WIRE_WALKWAY.asItem()), TextureMapping.defaultTexture(new Material(Constant.id("block/heavy_aluminum_wire"))), generator.modelOutput)));

        createFlatItemFromTexture(generator, GCBlocks.VACUUM_GLASS.asItem(), Constant.id("block/vacuum_glass_inventory"));
        createFlatItemFromTexture(generator, GCBlocks.CLEAR_VACUUM_GLASS.asItem(), Constant.id("block/vacuum_glass_clear_inventory"));
        createFlatItemFromTexture(generator, GCBlocks.STRONG_VACUUM_GLASS.asItem(), Constant.id("block/vacuum_glass_strong"));

        // FOOD
        generator.generateFlatItem(GCItems.MOON_CHEESE_CURD, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.MOON_CHEESE_SLICE, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.CRACKER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.CHEESE_CRACKER, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.BURGER_BUN, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.GROUND_BEEF, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BEEF_PATTY, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.CHEESEBURGER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.MOON_TANGLE_FRUIT, ModelTemplates.FLAT_ITEM);

        // ROCKET PLATES
        generator.generateFlatItem(GCItems.TIER_1_HEAVY_DUTY_PLATE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TIER_2_HEAVY_DUTY_PLATE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TIER_3_HEAVY_DUTY_PLATE, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.THROWABLE_METEOR_CHUNK, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.HOT_THROWABLE_METEOR_CHUNK, ModelTemplates.FLAT_ITEM);

        // ARMOR
        for (var item : BuiltInRegistries.ITEM.stream().filter(value -> BuiltInRegistries.ITEM.getKey(value).getNamespace().equals(Constant.MOD_ID)).toList()) {
            if (item == GCItems.SENSOR_GLASSES) {
                continue;
            }
            Equippable equippable = item.components().get(DataComponents.EQUIPPABLE);
            if (equippable == null || equippable.assetId().isEmpty()) {
                continue;
            }
            Identifier trim = switch (equippable.slot()) {
                case HEAD -> ItemModelGenerators.TRIM_PREFIX_HELMET;
                case CHEST -> ItemModelGenerators.TRIM_PREFIX_CHESTPLATE;
                case LEGS -> ItemModelGenerators.TRIM_PREFIX_LEGGINGS;
                case FEET -> ItemModelGenerators.TRIM_PREFIX_BOOTS;
                default -> null;
            };
            if (trim != null) {
                generator.generateTrimmableItem(item, equippable.assetId().orElseThrow(), trim, false);
            }
        }

        generator.generateFlatItem(GCItems.SENSOR_GLASSES, ModelTemplates.FLAT_ITEM);

        // TOOLS + WEAPONS
        generator.generateFlatItem(GCItems.HEAVY_DUTY_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_DUTY_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_DUTY_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_DUTY_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_DUTY_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);

        generator.generateFlatItem(GCItems.DESH_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.DESH_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.DESH_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.DESH_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.DESH_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);

        generator.generateFlatItem(GCItems.TITANIUM_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.TITANIUM_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.TITANIUM_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.TITANIUM_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        generator.generateFlatItem(GCItems.TITANIUM_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);

        generator.generateFlatItem(GCItems.STANDARD_WRENCH, ModelTemplates.FLAT_HANDHELD_ITEM);

        this.generateFluidCanisterModels(generator);

        // SMITHING TEMPLATES
        generator.itemModelOutput.accept(GCItems.TITANTIUM_UPGRADE_SMITHING_TEMPLATE,
                ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)));

        // BATTERIES
        generator.generateFlatItem(GCItems.BATTERY, ModelTemplates.FLAT_ITEM);
        this.createLayeredItem(generator, GCItems.INFINITE_BATTERY, Constant.Item.INFINITE_INDICATOR);

        // FLUID BUCKETS
        generator.generateFlatItem(GCItems.CRUDE_OIL_BUCKET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.FUEL_BUCKET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.SULFURIC_ACID_BUCKET, ModelTemplates.FLAT_ITEM);

        // GALACTICRAFT INVENTORY
        generator.generateFlatItem(GCItems.PARACHUTE, ModelTemplates.FLAT_ITEM);
        GCItems.DYED_PARACHUTES.colorMap().forEach((color, parachute) -> generator.generateFlatItem(parachute, ModelTemplates.FLAT_ITEM));

        generator.generateFlatItem(GCItems.OXYGEN_MASK, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.OXYGEN_GEAR, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.SMALL_OXYGEN_TANK, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.MEDIUM_OXYGEN_TANK, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.LARGE_OXYGEN_TANK, ModelTemplates.FLAT_ITEM);
        this.createLayeredItem(generator, GCItems.INFINITE_OXYGEN_TANK, Constant.Item.INFINITE_INDICATOR);

        generator.generateFlatItem(GCItems.SHIELD_CONTROLLER, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.FREQUENCY_MODULE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.EMERGENCY_KIT, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.THERMAL_PADDING_HELMET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.THERMAL_PADDING_CHESTPIECE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.THERMAL_PADDING_LEGGINGS, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.THERMAL_PADDING_BOOTS, ModelTemplates.FLAT_ITEM);

        generator.generateFlatItem(GCItems.ISOTHERMAL_PADDING_HELMET, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ISOTHERMAL_PADDING_CHESTPIECE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ISOTHERMAL_PADDING_LEGGINGS, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ISOTHERMAL_PADDING_BOOTS, ModelTemplates.FLAT_ITEM);

        // ROCKETS PARTS
        generator.generateFlatItem(GCItems.NOSE_CONE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_NOSE_CONE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ROCKET_FIN, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_ROCKET_FIN, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ROCKET_ENGINE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.HEAVY_ROCKET_ENGINE, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ROCKET_BOOSTER, ModelTemplates.FLAT_ITEM);

        // BUGGY PARTS
        generator.generateFlatItem(GCItems.BUGGY_WHEEL, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BUGGY_SEAT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.BUGGY_STORAGE, ModelTemplates.FLAT_ITEM);

        // SCHEMATICS
        createFlatItemFromTexture(generator, GCItems.BASIC_ROCKET_BODY_SCHEMATIC, Constant.id("item/tier_2_rocket_schematic"));
        createFlatItemFromTexture(generator, GCItems.BASIC_ROCKET_ENGINE_SCHEMATIC, Constant.id("item/tier_2_rocket_schematic"));
        createFlatItemFromTexture(generator, GCItems.BASIC_ROCKET_CONE_SCHEMATIC, Constant.id("item/tier_2_rocket_schematic"));
        createFlatItemFromTexture(generator, GCItems.BASIC_ROCKET_FINS_SCHEMATIC, Constant.id("item/tier_2_rocket_schematic"));
        generator.generateFlatItem(GCItems.TIER_2_ROCKET_SCHEMATIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.CARGO_ROCKET_SCHEMATIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.MOON_BUGGY_SCHEMATIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.TIER_3_ROCKET_SCHEMATIC, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.ASTRO_MINER_SCHEMATIC, ModelTemplates.FLAT_ITEM);

        // LEGACY MUSIC DISCS
        generator.generateFlatItem(GCItems.LEGACY_MUSIC_DISC_MARS, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.LEGACY_MUSIC_DISC_MIMAS, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.LEGACY_MUSIC_DISC_ORBIT, ModelTemplates.FLAT_ITEM);
        generator.generateFlatItem(GCItems.LEGACY_MUSIC_DISC_SPACERACE, ModelTemplates.FLAT_ITEM);

        // CANNED FOOD
        generator.generateFlatItem(GCItems.EMPTY_CAN, ModelTemplates.FLAT_ITEM);
        this.createLayeredItem(generator, GCItems.CANNED_FOOD, Constant.Item.CANNED_FOOD_LABEL);

        // SPAWN EGGS
        reuseItemModel(generator, GCItems.MOON_VILLAGER_SPAWN_EGG, Items.VILLAGER_SPAWN_EGG);
        reuseItemModel(generator, GCItems.EVOLVED_ZOMBIE_SPAWN_EGG, Items.ZOMBIE_SPAWN_EGG);
        reuseItemModel(generator, GCItems.EVOLVED_CREEPER_SPAWN_EGG, Items.CREEPER_SPAWN_EGG);
        reuseItemModel(generator, GCItems.EVOLVED_SKELETON_SPAWN_EGG, Items.SKELETON_SPAWN_EGG);
        reuseItemModel(generator, GCItems.EVOLVED_SPIDER_SPAWN_EGG, Items.SPIDER_SPAWN_EGG);
        reuseItemModel(generator, GCItems.EVOLVED_ENDERMAN_SPAWN_EGG, Items.ENDERMAN_SPAWN_EGG);
        reuseItemModel(generator, GCItems.EVOLVED_WITCH_SPAWN_EGG, Items.WITCH_SPAWN_EGG);
        reuseItemModel(generator, GCItems.EVOLVED_PILLAGER_SPAWN_EGG, Items.PILLAGER_SPAWN_EGG);
        reuseItemModel(generator, GCItems.EVOLVED_EVOKER_SPAWN_EGG, Items.EVOKER_SPAWN_EGG);
        reuseItemModel(generator, GCItems.EVOLVED_VINDICATOR_SPAWN_EGG, Items.VINDICATOR_SPAWN_EGG);
        reuseItemModel(generator, GCItems.GAZER_SPAWN_EGG, Items.ENDERMITE_SPAWN_EGG);
        reuseItemModel(generator, GCItems.RUMBLER_SPAWN_EGG, Items.RAVAGER_SPAWN_EGG);
        reuseItemModel(generator, GCItems.COMET_CUBE_SPAWN_EGG, Items.SLIME_SPAWN_EGG);
        reuseItemModel(generator, GCItems.OLI_GRUB_SPAWN_EGG, Items.SILVERFISH_SPAWN_EGG);
        reuseItemModel(generator, GCItems.GREY_SPAWN_EGG, Items.HUSK_SPAWN_EGG);
        reuseItemModel(generator, GCItems.ARCH_GREY_SPAWN_EGG, Items.STRAY_SPAWN_EGG);
    }

    private static void createFlatItemFromTexture(ItemModelGenerators generator, Item item, Identifier texture) {
        Identifier model = ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(item),
                TextureMapping.layer0(new Material(texture)), generator.modelOutput);
        generator.itemModelOutput.accept(item, ItemModelUtils.plainModel(model));
    }

    private static void reuseItemModel(ItemModelGenerators generator, Item item, Item donor) {
        generator.itemModelOutput.accept(item, ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(donor)));
    }

    private void createLayeredItem(ItemModelGenerators generator, Item item, String overlay) {
        Identifier model = generator.generateLayeredItem(item, TextureMapping.getItemTexture(item),
                new Material(Constant.id(overlay).withPrefix("item/")));
        generator.itemModelOutput.accept(item, ItemModelUtils.tintedModel(model, ItemModelUtils.constantTint(-1),
                item == GCItems.CANNED_FOOD ? GCItemTints.CANNED_FOOD : GCItemTints.RAINBOW));
    }

    @Contract("_ -> new")
    private static TextureMapping detailedTexture(Block block) {
        return new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_side"))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_top"))
                .put(TextureSlot.BOTTOM, new Material(TextureMapping.getBlockTexture(block).sprite().withPath(path -> path.replace("detailed_", ""))));
    }

    private void createCheeseWheel(BlockModelGenerators generators) {
        var block = GCBlocks.MOON_CHEESE_WHEEL;
        generators.registerSimpleFlatItemModel(GCItems.MOON_CHEESE_WHEEL); // Must be from GCItems as this is a special case
        generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(PropertyDispatch.initial(BlockStateProperties.BITES)
                .select(0, plainVariant(ModelLocationUtils.getModelLocation(block)))
                .select(1, plainVariant(ModelLocationUtils.getModelLocation(block, "_slice1")))
                .select(2, plainVariant(ModelLocationUtils.getModelLocation(block, "_slice2")))
                .select(3, plainVariant(ModelLocationUtils.getModelLocation(block, "_slice3")))
                .select(4, plainVariant(ModelLocationUtils.getModelLocation(block, "_slice4")))
                .select(5, plainVariant(ModelLocationUtils.getModelLocation(block, "_slice5")))
                .select(6, plainVariant(ModelLocationUtils.getModelLocation(block, "_slice6")))
        ));

    }

    private void createCandleCheeseWheel(BlockModelGenerators generators, Block candle, Block cheese) {
        var cheeseCake = ModelTemplates.CANDLE_CAKE.create(cheese, candleCheeseWheel(candle, false), generators.modelOutput);
        var litCheeseCake = ModelTemplates.CANDLE_CAKE.createWithSuffix(cheese, "_lit", candleCheeseWheel(candle, true), generators.modelOutput);
        generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(cheese).with(createBooleanModelDispatch(BlockStateProperties.LIT, plainVariant(litCheeseCake), plainVariant(cheeseCake))));
    }

    private void createLaunchPadBlock(Block pad, BlockModelGenerators generator) {
        var centerModel = ModelLocationUtils.getModelLocation(pad, "_center");
        var corner = GCModelTemplates.ROCKET_LAUNCH_PAD_PART.createWithSuffix(pad, "_corner", rocketLaunchPadPart(pad, "_corner"), generator.modelOutput);
        var side = GCModelTemplates.ROCKET_LAUNCH_PAD_PART.createWithSuffix(pad, "_side", rocketLaunchPadPart(pad, "_side"), generator.modelOutput);
        var defaultModel = plainVariant(centerModel);

        generator.blockStateOutput.accept(MultiVariantGenerator.dispatch(pad).with(PropertyDispatch.initial(AbstractLaunchPad.PART)
                .select(AbstractLaunchPad.Part.NONE, defaultModel)
                .select(AbstractLaunchPad.Part.CENTER, defaultModel)
                .select(AbstractLaunchPad.Part.NORTH_WEST, plainVariant(corner))
                .select(AbstractLaunchPad.Part.NORTH_EAST, plainVariant(corner).with(Y_ROT_90))
                .select(AbstractLaunchPad.Part.SOUTH_WEST, plainVariant(corner).with(Y_ROT_270))
                .select(AbstractLaunchPad.Part.SOUTH_EAST, plainVariant(corner).with(Y_ROT_180))
                .select(AbstractLaunchPad.Part.NORTH, plainVariant(side))
                .select(AbstractLaunchPad.Part.WEST, plainVariant(side).with(Y_ROT_270))
                .select(AbstractLaunchPad.Part.SOUTH, plainVariant(side).with(Y_ROT_180))
                .select(AbstractLaunchPad.Part.EAST, plainVariant(side).with(Y_ROT_90))
        ));
        generator.registerSimpleItemModel(pad, centerModel);
    }

    private void createCavernousVines(BlockModelGenerators generator) {
        var cavernousVines = GCBlocks.CAVERNOUS_VINES;
        var cavernousVinesPlant = GCBlocks.CAVERNOUS_VINES_PLANT;

        generator.registerSimpleFlatItemModel(cavernousVines, "_plant");
        var resourceLocation = generator.createSuffixedVariant(cavernousVines, "", ModelTemplates.CROSS, TextureMapping::cross);
        var resourceLocation2 = generator.createSuffixedVariant(cavernousVines, "_poisonous", ModelTemplates.CROSS, TextureMapping::cross);
        generator.blockStateOutput.accept(MultiVariantGenerator.dispatch(cavernousVines).with(createBooleanModelDispatch(CavernousVines.POISONOUS, plainVariant(resourceLocation2), plainVariant(resourceLocation))));
        var resourceLocation3 = generator.createSuffixedVariant(cavernousVinesPlant, "", ModelTemplates.CROSS, TextureMapping::cross);
        var resourceLocation4 = generator.createSuffixedVariant(cavernousVinesPlant, "_poisonous", ModelTemplates.CROSS, TextureMapping::cross);
        generator.blockStateOutput.accept(MultiVariantGenerator.dispatch(cavernousVinesPlant).with(createBooleanModelDispatch(CavernousVines.POISONOUS, plainVariant(resourceLocation4), plainVariant(resourceLocation3))));
    }

    public final void createOlivineCluster(BlockModelGenerators generator, Block block) {
        Identifier verticalModel = ModelTemplates.CROSS.createWithSuffix(block, "_vertical", TextureMapping.cross(TextureMapping.getBlockTexture(block, "_vertical")), generator.modelOutput);
        Identifier horizontalModel = ModelTemplates.CROSS.createWithSuffix(block, "_horizontal", TextureMapping.cross(TextureMapping.getBlockTexture(block, "_horizontal")), generator.modelOutput);

        generator.blockStateOutput
                .accept(
                        MultiVariantGenerator.dispatch(block)
                                .with(PropertyDispatch.initial(BlockStateProperties.FACING)
                                        .select(Direction.DOWN, plainVariant(verticalModel).with(X_ROT_180))
                                        .select(Direction.UP, plainVariant(verticalModel))
                                        .select(Direction.NORTH, plainVariant(horizontalModel).with(X_ROT_90))
                                        .select(
                                                Direction.SOUTH,
                                                plainVariant(horizontalModel).with(X_ROT_90).with(Y_ROT_180))
                                        .select(
                                                Direction.WEST,
                                                plainVariant(horizontalModel).with(X_ROT_90).with(Y_ROT_270))
                                        .select(
                                                Direction.EAST,
                                                plainVariant(horizontalModel).with(X_ROT_90).with(Y_ROT_90))
                                )
                );
    }

    private void generateFluidCanisterModels(ItemModelGenerators generator) {
        var item = GCItems.FLUID_CANISTER;
        Identifier model = ModelLocationUtils.getModelLocation(item);
        Material base = new Material(model.withSuffix("_base"));
        ModelTemplates.FLAT_ITEM.create(model, TextureMapping.layer0(base), generator.modelOutput);
        var entries = new ArrayList<RangeSelectItemModel.Entry>();
        for (int i = 1; i <= 6; i++) {
            Identifier filledModel = generator.generateLayeredItem(
                    model.withSuffix("_" + i), base, new Material(model.withSuffix("_overlay_" + i)));
            entries.add(ItemModelUtils.override(ItemModelUtils.tintedModel(filledModel,
                    ItemModelUtils.constantTint(-1), GCItemTints.FLUID), i));
        }
        generator.itemModelOutput.accept(item, ItemModelUtils.rangeSelect(
                new FluidCanisterFillLevel(), ItemModelUtils.plainModel(model), entries));
    }

    private void createMoonWeed(BlockModelGenerators generator) {
        Identifier weedModel = ModelTemplates.CROSS.create(
                GCBlocks.MOON_WEED,
                TextureMapping.cross(TextureMapping.getBlockTexture(GCBlocks.MOON_WEED)),
                generator.modelOutput
        );

        generator.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(GCBlocks.MOON_WEED, rotatedVariants(weedModel))
        );

        generator.registerSimpleFlatItemModel(GCBlocks.MOON_WEED);
    }

    private void createMoonShrubs(BlockModelGenerators generator) {
        Identifier shrubsModel = ModelLocationUtils.getModelLocation(GCBlocks.MOON_SHRUBS);

        generator.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(GCBlocks.MOON_SHRUBS, rotatedVariants(shrubsModel))
        );

        generator.registerSimpleItemModel(GCBlocks.MOON_SHRUBS, shrubsModel);
    }

    private void createMoonTangle(BlockModelGenerators generator) {
        Block vine = GCBlocks.MOON_TANGLE;
        Identifier midModel = ModelTemplates.CROSS.createWithSuffix(
                vine, "_middle", TextureMapping.cross(TextureMapping.getBlockTexture(vine, "_middle")), generator.modelOutput);
        Identifier endModel = ModelTemplates.CROSS.createWithSuffix(
                vine, "_end", TextureMapping.cross(TextureMapping.getBlockTexture(vine, "_end")), generator.modelOutput);
        Identifier fruitTopModel = ModelTemplates.CROSS.createWithSuffix(
                vine, "_fruit_top", TextureMapping.cross(TextureMapping.getBlockTexture(vine, "_fruit_top")), generator.modelOutput);
        Identifier fruitBottomModel = ModelTemplates.CROSS.createWithSuffix(
                vine, "_fruit_bottom", TextureMapping.cross(TextureMapping.getBlockTexture(vine, "_fruit_bottom")), generator.modelOutput);

        generator.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(vine).with(
                        PropertyDispatch.initial(MoonTangleBlock.PART)
                                .select(MoonTangleBlock.Part.MIDDLE, rotatedVariants(midModel))
                                .select(MoonTangleBlock.Part.END, rotatedVariants(endModel))
                                .select(MoonTangleBlock.Part.FRUIT_TOP, rotatedVariants(fruitTopModel))
                                .select(MoonTangleBlock.Part.FRUIT_BOTTOM, rotatedVariants(fruitBottomModel))
                )
        );

        generator.registerSimpleFlatItemModel(vine, "_middle");
    }

    private static MultiVariant rotatedVariants(Identifier model) {
        return variants(
                plainModel(model).with(UV_LOCK),
                plainModel(model).with(UV_LOCK).with(Y_ROT_90),
                plainModel(model).with(UV_LOCK).with(Y_ROT_180),
                plainModel(model).with(UV_LOCK).with(Y_ROT_270)
        );
    }

    private static TextureMapping rocketLaunchPadPart(Block block, String suffix) {
        return new TextureMapping()
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(block, suffix))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, suffix))
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(block))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block));
    }

    private static TextureMapping candleCheeseWheel(Block candle, boolean lit) {
        return new TextureMapping()
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(GCBlocks.MOON_CHEESE_WHEEL, "_side"))
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(GCBlocks.MOON_CHEESE_WHEEL, "_bottom"))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(GCBlocks.MOON_CHEESE_WHEEL, "_top"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(GCBlocks.MOON_CHEESE_WHEEL, "_side"))
                .put(TextureSlot.CANDLE, TextureMapping.getBlockTexture(candle, lit ? "_lit" : ""));
    }

    private static TextureMapping color(Identifier resourceLocation) {
        return new TextureMapping().put(GCTextureSlot.COLOR, new Material(resourceLocation));
    }
}