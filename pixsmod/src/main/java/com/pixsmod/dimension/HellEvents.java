package com.pixsmod.dimension;

import com.pixsmod.PixsMod;
import com.pixsmod.blocks.BlockMineableBedrock;
import com.pixsmod.world.InvasionData;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.common.DimensionManager;

/** The mineable bedrock layer is the only Earth/Hell entrance and Hell exit. */
@Mod.EventBusSubscriber(modid = PixsMod.MODID, value = Side.SERVER)
public final class HellEvents {
    private HellEvents() { }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        World world = event.getWorld();
        if (world.isRemote) return;
        Chunk chunk = event.getChunk();
        int dimension = world.provider.getDimension();
        if (dimension != 0 && dimension != HellDimension.ID) return;

        int minY = dimension == 0 ? 0 : 120;
        int maxY = dimension == 0 ? 5 : 128;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = minY; y < maxY; y++) {
                    BlockPos pos = new BlockPos((chunk.x << 4) + x, y, (chunk.z << 4) + z);
                    if (chunk.getBlockState(pos).getBlock() == Blocks.BEDROCK) {
                        chunk.setBlockState(pos, com.pixsmod.init.ModBlocks.MINEABLE_BEDROCK.getDefaultState());
                    }
                }
            }
        }

        if (dimension == HellDimension.ID) {
            // Hell is deliberately light-starved: remove the Nether's bright lava and
            // glowstone pockets, replacing ordinary fire with our faint blue sulfur flame.
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    for (int y = 0; y < 128; y++) {
                        BlockPos pos = new BlockPos((chunk.x << 4) + x, y, (chunk.z << 4) + z);
                        net.minecraft.block.Block block = chunk.getBlockState(pos).getBlock();
                        if (block == Blocks.GLOWSTONE || block == Blocks.LAVA || block == Blocks.FLOWING_LAVA) {
                            chunk.setBlockState(pos, Blocks.NETHERRACK.getDefaultState());
                        } else if (block == Blocks.FIRE) {
                            chunk.setBlockState(pos, com.pixsmod.init.ModBlocks.SULFUR_FIRE.getDefaultState());
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onBedrockBreak(BlockEvent.BreakEvent event) {
        World world = event.getWorld();
        if (world.isRemote || !(event.getState().getBlock() instanceof BlockMineableBedrock)) return;
        EntityPlayer player = event.getPlayer();
        if (!(player instanceof EntityPlayerMP)) return;
        EntityPlayerMP serverPlayer = (EntityPlayerMP) player;
        int dimension = world.provider.getDimension();

        if (dimension == 0 && event.getPos().getY() == 0) {
            InvasionData.get(world).connectHell(world.getTotalWorldTime());
            DimensionManager.initDimension(HellDimension.ID);
            WorldServer hell = serverPlayer.getServer().getWorld(HellDimension.ID);
            int x = event.getPos().getX();
            int z = event.getPos().getZ();
            int y = 64;
            prepareRespawnPocket(hell, x, y, z);
            serverPlayer.changeDimension(HellDimension.ID,
                    new HellTeleporter(hell, x, y, z));
        } else if (dimension == HellDimension.ID && event.getPos().getY() >= 123) {
            WorldServer overworld = serverPlayer.getServer().getWorld(0);
            int x = event.getPos().getX();
            int z = event.getPos().getZ();
            BlockPos surface = overworld.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));
            serverPlayer.changeDimension(0,
                    new HellTeleporter(overworld, x, surface.getY() + 1, z));
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerRespawnEvent event) {
        if (event.player.world.isRemote || !(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        DimensionManager.initDimension(HellDimension.ID);
        WorldServer hell = player.getServer().getWorld(HellDimension.ID);
        WorldServer overworld = player.getServer().getWorld(0);
        BlockPos spawn = overworld.getSpawnPoint();
        double angle = hell.rand.nextDouble() * Math.PI * 2.0D;
        double distance = hell.rand.nextDouble() * 2000.0D;
        int x = spawn.getX() + (int)(Math.cos(angle) * distance);
        int z = spawn.getZ() + (int)(Math.sin(angle) * distance);
        double y = 48 + hell.rand.nextInt(32);
        prepareRespawnPocket(hell, x, (int)y, z);
        if (player.dimension == HellDimension.ID) {
            player.setPositionAndUpdate(x + 0.5D, y, z + 0.5D);
        } else {
            player.changeDimension(HellDimension.ID, new HellTeleporter(hell, x, y, z));
        }
    }

    private static void prepareRespawnPocket(WorldServer world, int x, int y, int z) {
        // A stable 3x3 netherrack footing prevents lava/void spawns but leaves the player
        // enclosed by the natural Hell cave system rather than handing out an escape portal.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos floor = new BlockPos(x + dx, y - 1, z + dz);
                world.setBlockState(floor, Blocks.NETHERRACK.getDefaultState(), 2);
                world.setBlockToAir(floor.up());
                world.setBlockToAir(floor.up(2));
            }
        }
    }
}
