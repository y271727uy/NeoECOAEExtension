package cn.dancingsnow.neoecoae.blocks.entity.crafting;

import cn.dancingsnow.neoecoae.gui.common.FluidHatchUI;
import cn.dancingsnow.neoecoae.multiblock.cluster.NECraftingCluster;
import cn.dancingsnow.neoecoae.platform.ui.NEBlockEntityUI;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import cn.dancingsnow.neoecoae.util.AdjacentFluidStorages;
import cn.dancingsnow.neoecoae.util.NEFluidTank;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

public class ECOFluidOutputHatchBlockEntity extends cn.dancingsnow.neoecoae.blocks.entity.NEBlockEntity<cn.dancingsnow.neoecoae.multiblock.cluster.NECraftingCluster, ECOFluidOutputHatchBlockEntity> implements NEBlockEntityUI {

    public final NEFluidTank tank = new NEFluidTank(NECraftingCluster.fluidHatchCapacity(null)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            markForUpdate();
        }
    };

    public ECOFluidOutputHatchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState, cn.dancingsnow.neoecoae.multiblock.calculator.NECraftingClusterCalculator::new);
    }

    /** Stable addon handler view, matching the 1.21.1 accessor. */
    public NEFluidTank getFluidTankHandler() { return tank; }

    @Override
    public void updateCluster(@Nullable NECraftingCluster cluster) {
        tank.setCapacity(NECraftingCluster.fluidHatchCapacity(cluster));
        super.updateCluster(cluster);
    }

    @Override
    public void saveAdditional(CompoundTag data) {
        super.saveAdditional(data);
        tank.writeToNBT(data);
    }

    @Override
    public void loadTag(CompoundTag data) {
        super.loadTag(data);
        tank.readFromNBT(data);
    }

    private final AdjacentFluidStorages neighbours = new AdjacentFluidStorages();

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (!(level instanceof ServerLevel serverLevel) || tank.isEmpty()) return;
        for (Direction face : Direction.values()) {
            if (neighbours.push(serverLevel, pos, face, tank)) return;
        }
    }

    public ModularUI createUI(Player player) {
        return FluidHatchUI.createFluidHatchUI(this, player, tank, "block.neoecoae.output_hatch", false, true);
    }

}
