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

package dev.galacticraft.mod.world.gen.spawner;

import net.minecraft.world.attribute.EnvironmentAttributes;
import dev.galacticraft.api.universe.celestialbody.CelestialBody;
import dev.galacticraft.mod.content.GCEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public class EvolvedPillagerSpawner implements CustomSpawner {
    private int ticksUntilNextSpawn;

    @Override
    public void tick(ServerLevel level, boolean spawnMonsters) {
        if (!spawnMonsters || !level.getGameRules().get(GameRules.SPAWN_PATROLS) || --this.ticksUntilNextSpawn > 0) {
            return;
        }

        RandomSource random = level.getRandom();
        this.ticksUntilNextSpawn += 10000 + random.nextInt(1000);
        Holder<CelestialBody<?, ?>> body = level.galacticraft$getCelestialBody();
        long dayLength = body != null ? body.value().dayLength() : 24000;
        long elapsedDays = level.getOverworldClockTime() / dayLength;
        if (elapsedDays < 5 || !level.isBrightOutside() || random.nextInt(5) != 0 || level.players().isEmpty()) {
            return;
        }

        Player player = level.players().get(random.nextInt(level.players().size()));
        if (player.isSpectator() || level.isCloseToVillage(player.blockPosition(), 2)) {
            return;
        }
        int dx = (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
        int dz = (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
        BlockPos.MutableBlockPos pos = player.blockPosition().mutable().move(dx, 0, dz);
        if (!level.hasChunksAt(pos.getX() - 10, pos.getZ() - 10, pos.getX() + 10, pos.getZ() + 10)
                || !level.environmentAttributes().getValue(EnvironmentAttributes.CAN_PILLAGER_PATROL_SPAWN, pos)) {
            return;
        }

        int groupSize = (int) Math.ceil(level.getCurrentDifficultyAt(pos).getEffectiveDifficulty()) + 1;
        for (int member = 0; member < groupSize; member++) {
            pos.setY(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos).getY());
            if (!this.spawnPillager(level, pos, random, member == 0) && member == 0) {
                break;
            }
            pos.setX(pos.getX() + random.nextInt(5) - random.nextInt(5));
            pos.setZ(pos.getZ() + random.nextInt(5) - random.nextInt(5));
        }
    }

    /**
     * @param captain whether the pillager is the captain of a patrol
     */
    private boolean spawnPillager(ServerLevel level, BlockPos pos, RandomSource random, boolean captain) {
        BlockState blockState = level.getBlockState(pos);
        if (!NaturalSpawner.isValidEmptySpawnBlock(level, pos, blockState, blockState.getFluidState(), GCEntityTypes.EVOLVED_PILLAGER)) {
            return false;
        } else if (!PatrollingMonster.checkPatrollingMonsterSpawnRules(GCEntityTypes.EVOLVED_PILLAGER, level, EntitySpawnReason.PATROL, pos, random)) {
            return false;
        } else {
            PatrollingMonster patrolEntity = GCEntityTypes.EVOLVED_PILLAGER.create(level, EntitySpawnReason.PATROL);
            if (patrolEntity != null) {
                if (captain) {
                    patrolEntity.setPatrolLeader(true);
                    patrolEntity.findPatrolTarget();
                }

                patrolEntity.setPos(pos.getX(), pos.getY(), pos.getZ());
                patrolEntity.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
                level.addFreshEntityWithPassengers(patrolEntity);
                return true;
            } else {
                return false;
            }
        }
    }
}
