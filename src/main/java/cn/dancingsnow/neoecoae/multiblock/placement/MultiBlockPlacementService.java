package cn.dancingsnow.neoecoae.multiblock.placement;

import cn.dancingsnow.neoecoae.multiblock.definition.MultiBlockDefinition;
import cn.dancingsnow.neoecoae.multiblock.network.NENetworkSwitchUtil;
import cn.dancingsnow.neoecoae.blocks.entity.crafting.ECOCraftingSystemBlockEntity;
import cn.dancingsnow.neoecoae.blocks.entity.computation.ECOComputationSystemBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import com.google.common.collect.Iterables;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public final class MultiBlockPlacementService {
    private static final int PLACEMENT_DELAY_TICKS = 1;
    public enum PlacementTickResult {
        WAITING,
        ADVANCED,
        COMPLETED,
        MISSING_ITEMS,
        BLOCKED
    }

    private MultiBlockPlacementService() {
    }
    /** Terminal dismantling uses ordinary block loot/removal so packed recovery and addons keep their hooks. */
    public static boolean dismantle(ServerLevel level,cn.dancingsnow.neoecoae.multiblock.INEMultiblockBuildHost host,ServerPlayer player){
        if(!(host instanceof cn.dancingsnow.neoecoae.blocks.entity.NEBlockEntity<?,?> controller)||controller.getCluster()==null)return false;
        var positions=new ArrayList<BlockPos>();controller.getCluster().getBlockEntities().forEachRemaining(be->{if(!be.getBlockPos().equals(host.getHostPos()))positions.add(be.getBlockPos().immutable());});
        for(var pos:positions)if(!level.hasChunkAt(pos)||!level.mayInteract(player,pos))return false;
        boolean changed=false;
        for(var pos:positions){
            if(!PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(level,player,pos,level.getBlockState(pos),level.getBlockEntity(pos)))continue;
            var before=java.util.Collections.newSetFromMap(new IdentityHashMap<net.minecraft.world.entity.item.ItemEntity,Boolean>());
            var box=new net.minecraft.world.phys.AABB(pos).inflate(1);
            before.addAll(level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,box));
            if(level.destroyBlock(pos,true,player)){
                changed=true;
                for(var entity:level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,box))if(!before.contains(entity)){
                    var stack=entity.getItem();player.getInventory().add(stack);if(stack.isEmpty())entity.discard();else entity.setItem(stack);
                }
            }
        }
        controller.rebuildMultiblock();return changed;
    }

    public static MultiBlockPlacementPlan preview(
        Level level,
        BlockPos controllerPos,
        BlockState controllerState,
        MultiBlockDefinition definition,
        int repeats,
        boolean mirrored
    ) {
        Direction facing = controllerState.getOptionalValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
            .orElse(Direction.NORTH);
        MultiBlockPlanContext context = new MultiBlockPlanContext(repeats);
        definition.createLevel(context);

        List<WorldPlannedBlock> allBlocks = new ArrayList<>();
        List<WorldPlannedBlock> missingBlocks = new ArrayList<>();
        List<BlockPos> conflictPositions = new ArrayList<>();
        List<RequiredItem> requiredItems = new ArrayList<>();
        int reusedBlockCount = 0;
        var controller = level.getBlockEntity(controllerPos);
        boolean acceptsSwitch = (controller instanceof ECOCraftingSystemBlockEntity crafting
                && NENetworkSwitchUtil.canUseNetworkSwitch(crafting.getTier()))
            || (controller instanceof ECOComputationSystemBlockEntity computation
                && NENetworkSwitchUtil.canUseNetworkSwitch(computation.getTier()));
        BlockPos switchPos = acceptsSwitch
            ? NENetworkSwitchUtil.switchPosition(controllerPos, controllerState, mirrored) : null;

        for (PlannedBlock plannedBlock : context.getPlannedBlocks()) {
            if (plannedBlock.relativePos().equals(MultiBlockRotation.CONTROLLER_ANCHOR)) {
                continue;
            }
            BlockPos worldPos = MultiBlockRotation.localToWorld(plannedBlock.relativePos(), controllerPos, facing, mirrored);
            BlockState targetState = MultiBlockRotation.rotateState(plannedBlock.targetState(), facing, mirrored);
            WorldPlannedBlock worldBlock = new WorldPlannedBlock(worldPos, targetState, plannedBlock.requiredItem().copy());
            allBlocks.add(worldBlock);

            if (!isBuildPositionAvailable(level, worldPos)) {
                conflictPositions.add(worldPos);
                continue;
            }
            BlockState existingState = level.getBlockState(worldPos);
            if (existingState.equals(targetState)
                    || (acceptsSwitch && worldPos.equals(switchPos)
                        && NENetworkSwitchUtil.isCompatibleSwitch(existingState, targetState))) {
                reusedBlockCount++;
                continue;
            }
            if (existingState.isAir() || existingState.canBeReplaced()) {
                missingBlocks.add(worldBlock);
                mergeItem(requiredItems, worldBlock.requiredItem());
                continue;
            }
            conflictPositions.add(worldPos);
        }

        return new MultiBlockPlacementPlan(allBlocks, missingBlocks, conflictPositions, requiredItems, reusedBlockCount);
    }

    public static boolean buildInstant(ServerLevel level, MultiBlockPlacementPlan plan, ServerPlayer player) {
        if (!plan.getConflictPositions().isEmpty()
            || (!player.isCreative() && !hasRequiredItems(player, plan.getRequiredItems()))) {
            return false;
        }
        for (WorldPlannedBlock worldBlock : plan.getMissingBlocks()) {
            if (!placeBuildBlock(level, worldBlock, player)) return false;
        }
        return true;
    }

    public static MultiBlockBuildSession createBuildSession(ServerLevel level, MultiBlockPlacementPlan plan) {
        return new MultiBlockBuildSession(plan.getMissingBlocks(), PLACEMENT_DELAY_TICKS);
    }

    public static PlacementTickResult tickBuild(ServerLevel level, MultiBlockBuildSession session, ServerPlayer player) {
        if (session == null || session.isFinished()) {
            return PlacementTickResult.COMPLETED;
        }
        if (!session.tickDelay()) {
            return PlacementTickResult.WAITING;
        }

        WorldPlannedBlock current = session.getCurrentBlock();
        if (!isBuildPositionAvailable(level, current.worldPos()) || !level.mayInteract(player, current.worldPos())) {
            return PlacementTickResult.BLOCKED;
        }
        if (!player.isCreative() && !level.getBlockState(current.worldPos()).equals(current.targetState())
                && countMatchingItems(player, current.requiredItem()) < current.requiredItem().getCount()) {
            return PlacementTickResult.MISSING_ITEMS;
        }
        if (!placeBuildBlock(level, current, player)) {
            return PlacementTickResult.BLOCKED;
        }
        session.advance(PLACEMENT_DELAY_TICKS);
        return session.isFinished() ? PlacementTickResult.COMPLETED : PlacementTickResult.ADVANCED;
    }

    private static boolean placeBuildBlock(ServerLevel level, WorldPlannedBlock worldBlock, ServerPlayer player) {
        if (!isBuildPositionAvailable(level, worldBlock.worldPos())
            || !level.mayInteract(player, worldBlock.worldPos())) return false;
        BlockState existingState = level.getBlockState(worldBlock.worldPos());
        if (existingState.equals(worldBlock.targetState())) return true;
        if (!(existingState.isAir() || existingState.canBeReplaced())) return false;
        if (!placeWithPermissionCheck(level, worldBlock, player)) return false;
        if (!player.isCreative() && !consumeRequiredItem(player, worldBlock.requiredItem())) {
            level.setBlock(worldBlock.worldPos(), existingState, Block.UPDATE_ALL);
            return false;
        }
        playPlacementSound(level, worldBlock);
        return true;
    }

    private static boolean isBuildPositionAvailable(Level level, BlockPos pos) {
        return level.hasChunkAt(pos) && !level.isOutsideBuildHeight(pos)
            && level.getWorldBorder().isWithinBounds(pos);
    }

    public static boolean hasRequiredItems(Player player, List<RequiredItem> requiredItems) {
        for (RequiredItem requiredItem : requiredItems) {
            if (countMatchingItems(player, requiredItem.stack()) < requiredItem.count()) {
                return false;
            }
        }
        return true;
    }

    /** Uses the same lookup as admission and consumption. */
    public static Component missingItemsMessage(Player player, List<RequiredItem> requiredItems) {
        var missing = Component.empty();
        for (RequiredItem required : requiredItems) {
            int shortage = required.count() - countMatchingItems(player, required.stack());
            if (shortage <= 0) continue;
            if (!missing.getSiblings().isEmpty()) missing.append(Component.literal(", "));
            missing.append(Component.translatable("gui.neoecoae.multiblock.build_missing_item",
                required.stack().getHoverName(), shortage));
        }
        return Component.translatable("gui.neoecoae.multiblock.status.not_enough_items")
            .append(Component.literal(": ")).append(missing);
    }

    /** Shared interruption feedback for the host UI and retained terminal build route. */
    public static Component placementFailureMessage(Player player, PlacementTickResult result, WorldPlannedBlock block) {
        if (result == PlacementTickResult.MISSING_ITEMS) {
            return missingItemsMessage(player, List.of(new RequiredItem(block.requiredItem(), block.requiredItem().getCount())));
        }
        BlockPos pos = block.worldPos();
        return Component.translatable("gui.neoecoae.multiblock.build_space_blocked", pos.getX(), pos.getY(), pos.getZ());
    }

    /** Fabric has no lookup for inventories nested inside items, so only the player's own slots count. */
    public static int countMatchingItems(Player player, ItemStack target) {
        int count = 0;
        for (ItemStack stack : carriedStacks(player)) {
            if (ItemStack.isSameItemSameTags(stack, target)) count += stack.getCount();
        }
        return count;
    }

    private static boolean consumeRequiredItem(Player player, ItemStack requiredItem) {
        int remaining = requiredItem.getCount();
        for (ItemStack stack : carriedStacks(player)) {
            if (remaining <= 0) break;
            if (!ItemStack.isSameItemSameTags(stack, requiredItem)) continue;
            int taken = Math.min(stack.getCount(), remaining);
            stack.shrink(taken);
            remaining -= taken;
        }
        if (remaining > 0) {
            return false;
        }
        player.getInventory().setChanged();
        return true;
    }

    private static Iterable<ItemStack> carriedStacks(Player player) {
        return Iterables.concat(player.getInventory().items, player.getInventory().offhand);
    }

    private static void mergeItem(List<RequiredItem> requiredItems, ItemStack toAdd) {
        for (int i = 0; i < requiredItems.size(); i++) {
            RequiredItem requiredItem = requiredItems.get(i);
            if (ItemStack.isSameItemSameTags(requiredItem.stack(), toAdd)) {
                requiredItems.set(i, requiredItem.grow(toAdd.getCount()));
                return;
            }
        }
        requiredItems.add(new RequiredItem(toAdd, toAdd.getCount()));
    }

    private static boolean placeWithPermissionCheck(ServerLevel level, WorldPlannedBlock worldBlock, ServerPlayer player) {
        BlockPos pos = worldBlock.worldPos();
        // Fabric has no cancellable placement event; this covers spawn protection, the world border and mods hooking it.
        return level.mayInteract(player, pos) && level.setBlock(pos, worldBlock.targetState(), Block.UPDATE_ALL);
    }

    private static void playPlacementSound(ServerLevel level, WorldPlannedBlock worldBlock) {
        SoundType soundType = worldBlock.targetState().getSoundType();
        level.playSound(
            null,
            worldBlock.worldPos(),
            soundType.getPlaceSound(),
            SoundSource.BLOCKS,
            (soundType.getVolume() + 1.0F) / 2.0F,
            soundType.getPitch() * 0.8F
        );
    }
}
