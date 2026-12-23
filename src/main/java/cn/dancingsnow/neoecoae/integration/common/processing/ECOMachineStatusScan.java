package cn.dancingsnow.neoecoae.integration.common.processing;

import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.AEKey;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import cn.dancingsnow.neoecoae.api.me.diagnostics.ECOProcessingStatusReader;
import cn.dancingsnow.neoecoae.api.me.diagnostics.ECOProcessingStatusRegistry;
import cn.dancingsnow.neoecoae.api.me.diagnostics.ECOProcessingTargetProvider;
import cn.dancingsnow.neoecoae.api.me.diagnostics.ECOProcessingTargetProvider.Target;
import cn.dancingsnow.neoecoae.blocks.entity.ECOLargeIntegratedWorkingStationBlockEntity;
import cn.dancingsnow.neoecoae.grid.crafting.display.processing.ECOFxProcessingStatus;
import cn.dancingsnow.neoecoae.grid.crafting.display.processing.ECOProcessingProgress.Machine;
import cn.dancingsnow.neoecoae.grid.crafting.display.processing.ECOProcessingProgress.State;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.slf4j.LoggerFactory;

/** Incremental, read-only traversal. Completion has no machine-count limit; the caller budgets each step. */
public final class ECOMachineStatusScan {
    private static final List<ECOProcessingStatusReader> BUILTINS = List.of(new ECOFxProcessingStatus());
    private static final Set<Class<?>> FAILED_READERS = ConcurrentHashMap.newKeySet();

    private final ArrayDeque<Target> pending = new ArrayDeque<>();
    private final HashSet<Target> visited = new HashSet<>();
    private final LinkedHashMap<String, Machine> machines = new LinkedHashMap<>();
    private final LinkedHashSet<Target> machineTargets = new LinkedHashSet<>();
    private final AEKey output;
    private final UUID jobId;

    public ECOMachineStatusScan(Iterable<Target> roots, AEKey output, UUID jobId) {
        for (var root : roots) pending.add(root);
        this.output = output;
        this.jobId = jobId;
    }

    public static List<Target> targets(ICraftingProvider provider) {
        Object current = provider;
        if (!(current instanceof ECOProcessingTargetProvider) && current instanceof PatternProviderLogicHost host) {
            current = host.getLogic();
        }
        if (!(current instanceof ECOProcessingTargetProvider traced)) return List.of();
        Target target = traced.neoecoae$getProcessingTarget();
        return target == null ? List.of() : List.of(target);
    }

    public boolean complete() { return pending.isEmpty(); }
    public List<Machine> machines() { return new ArrayList<>(machines.values()); }
    public List<Target> machineTargets() { return List.copyOf(machineTargets); }
    public void addRoot(Target target) { if (!visited.contains(target)) pending.addLast(target); }

    /** One step visits at most one coordinate, including duplicate and unavailable coordinates. */
    public void step(Level context) {
        if (pending.isEmpty() || context == null || context.isClientSide || context.getServer() == null) return;
        Target target = pending.removeFirst();
        if (!visited.add(target)) return;
        Level level = context.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, target.dimension()));
        if (level == null || !level.hasChunkAt(target.position())) {
            machines.put(location(target), new Machine(Component.translatable("gui.neoecoae.processing.machine"),
                location(target), "", 0, 0, 0, State.UNAVAILABLE,
                Component.translatable("gui.neoecoae.processing.unloaded")));
            return;
        }
        var be = level.getBlockEntity(target.position());
        if (be == null || be.isRemoved()) return;
        var contextInfo = new ECOProcessingStatusReader.Context(output, jobId);
        for (var reader : ECOProcessingStatusRegistry.readers()) {
            if (read(reader, be, target, contextInfo)) return;
        }
        if (be instanceof ECOLargeIntegratedWorkingStationBlockEntity workstation) {
            machineTargets.add(target);
            machines.put(location(target), workstation.getProcessingStatus(output));
            return;
        }
        for (var reader : BUILTINS) {
            if (read(reader, be, target, contextInfo)) return;
        }
    }

    private boolean read(ECOProcessingStatusReader reader, BlockEntity machine, Target target,
            ECOProcessingStatusReader.Context context) {
        try {
            if (!reader.supports(machine)) return false;
            var observation = reader.read(machine, context);
            if (observation.sample() != null) {
                machineTargets.add(target);
                machines.put(location(target), observation.sample());
            }
            for (var link : observation.links()) addRoot(link);
            return true;
        } catch (RuntimeException | LinkageError incompatible) {
            if (FAILED_READERS.add(reader.getClass())) LoggerFactory.getLogger("neoecoae").warn(
                "Processing reader {} could not observe {}; crafting is unaffected", reader.getClass().getName(), target, incompatible);
            return false;
        }
    }

    private static String location(Target target) {
        return target.dimension() + " [" + target.position().toShortString() + "]";
    }
}
