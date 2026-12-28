package server;

import data.BlackGokuManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import managers.ConsignShopManager;
import network.Network;
import player.Service.ClanService;
import server.Client.ClientShutdownResult;
import services.func.TransactionService;
import utils.Logger;

/**
 * Coordinates single-shot graceful server maintenance shutdown: stops new connections/trades,
 * flushes all player, clan, and consign snapshots, tracks failed IDs, closes sockets/pool,
 * and exits non-zero if any persistence step failed.
 */
public final class ShutdownCoordinator {

    public record ShutdownReport(
            boolean duplicateCall,
            int playersAttempted,
            int playersSaved,
            List<Long> failedPlayerIds,
            boolean clansSaved,
            List<Integer> failedClanIds,
            boolean consignSaved,
            List<String> errors) {

        public boolean allSucceeded() {
            return !duplicateCall
                    && failedPlayerIds.isEmpty()
                    && clansSaved
                    && failedClanIds.isEmpty()
                    && consignSaved
                    && errors.isEmpty();
        }

        public int recommendedExitCode() {
            return allSucceeded() ? 0 : 1;
        }

        public String formatSummary() {
            if (duplicateCall) {
                return "Shutdown already in progress or completed.";
            }
            return "playersSaved=" + playersSaved + "/" + playersAttempted
                    + ", failedPlayerIds=" + failedPlayerIds
                    + ", clansSaved=" + clansSaved
                    + ", failedClanIds=" + failedClanIds
                    + ", consignSaved=" + consignSaved
                    + ", errors=" + errors;
        }
    }

    private final AtomicBoolean started = new AtomicBoolean(false);
    private final Runnable markStoppingAction;
    private final Runnable cancelTradesAction;
    private final Supplier<ClientShutdownResult> savePlayersAction;
    private final Supplier<List<Integer>> saveClansAction;
    private final BooleanSupplier saveConsignAction;
    private final Runnable closeNetworkAndPoolAction;
    private final IntConsumer exitAction;
    private volatile ShutdownReport lastReport;

    public ShutdownCoordinator(
            Runnable markStoppingAction,
            Runnable cancelTradesAction,
            Supplier<ClientShutdownResult> savePlayersAction,
            Supplier<List<Integer>> saveClansAction,
            BooleanSupplier saveConsignAction,
            Runnable closeNetworkAndPoolAction,
            IntConsumer exitAction) {
        this.markStoppingAction = markStoppingAction != null ? markStoppingAction : () -> {};
        this.cancelTradesAction = cancelTradesAction != null ? cancelTradesAction : () -> {};
        this.savePlayersAction = savePlayersAction != null
                ? savePlayersAction
                : () -> new ClientShutdownResult(0, 0, List.of());
        this.saveClansAction = saveClansAction != null ? saveClansAction : List::of;
        this.saveConsignAction = saveConsignAction != null ? saveConsignAction : () -> true;
        this.closeNetworkAndPoolAction = closeNetworkAndPoolAction != null ? closeNetworkAndPoolAction : () -> {};
        this.exitAction = exitAction != null ? exitAction : code -> {};
    }

    public static ShutdownCoordinator createDefault() {
        return new ShutdownCoordinator(
                () -> {
                    Maintenance.isRunning = true;
                    ServerManager.isRunning = false;
                    AutoSaveService activeSaver = AutoSaveService.ACTIVE;
                    if (activeSaver != null) {
                        activeSaver.stop();
                    }
                    Network.gI().closeWithoutCallback();
                },
                () -> TransactionService.gI().cancelAllTrades(),
                () -> Client.gI().closeWithReport(),
                () -> ClanService.gI().saveAllWithReport(),
                () -> ConsignShopManager.gI().trySave(),
                () -> {
                    TaskScheduler.DEFAULT.shutdown();
                    ServerControlFrame.disposeIfOpen();
                    BlackGokuManager.close();
                },
                System::exit);
    }

    /** Executes the ordered shutdown sequence once; subsequent calls immediately return a duplicate report. */
    public ShutdownReport execute() {
        if (!started.compareAndSet(false, true)) {
            return new ShutdownReport(true, 0, 0, List.of(), false, List.of(), false, List.of("duplicate-shutdown"));
        }

        List<String> errors = new ArrayList<>();
        runStep("stop-accepting", markStoppingAction, errors);
        runStep("cancel-trades", cancelTradesAction, errors);

        ClientShutdownResult playerResult = new ClientShutdownResult(0, 0, List.of());
        try {
            ClientShutdownResult res = savePlayersAction.get();
            if (res != null) {
                playerResult = res;
            }
        } catch (Exception e) {
            errors.add("save-players:" + e.getMessage());
            Logger.logException(ShutdownCoordinator.class, e, "Player flush failed during shutdown");
        }

        List<Integer> failedClanIds = new ArrayList<>();
        boolean clansSaved = true;
        try {
            List<Integer> res = saveClansAction.get();
            if (res != null && !res.isEmpty()) {
                failedClanIds.addAll(res);
                clansSaved = false;
            }
        } catch (Exception e) {
            clansSaved = false;
            errors.add("save-clans:" + e.getMessage());
            Logger.logException(ShutdownCoordinator.class, e, "Clan flush failed during shutdown");
        }

        boolean consignSaved = false;
        try {
            consignSaved = saveConsignAction.getAsBoolean();
        } catch (Exception e) {
            errors.add("save-consign:" + e.getMessage());
            Logger.logException(ShutdownCoordinator.class, e, "Consign flush failed during shutdown");
        }

        runStep("close-resources", closeNetworkAndPoolAction, errors);

        ShutdownReport report = new ShutdownReport(
                false,
                playerResult.attempted(),
                playerResult.saved(),
                Collections.unmodifiableList(new ArrayList<>(playerResult.failedPlayerIds())),
                clansSaved,
                Collections.unmodifiableList(failedClanIds),
                consignSaved,
                Collections.unmodifiableList(errors));
        this.lastReport = report;

        if (report.allSucceeded()) {
            Logger.success("SUCCESSFULLY MAINTENANCE! " + report.formatSummary() + "\n");
        } else {
            Logger.error("MAINTENANCE FAILED TO SAVE ALL DATA (retry required before restart): "
                    + report.formatSummary() + "\n");
        }
        exitAction.accept(report.recommendedExitCode());
        return report;
    }

    public ShutdownReport getLastReport() {
        return lastReport;
    }

    private static void runStep(String label, Runnable step, List<String> errors) {
        try {
            step.run();
        } catch (Exception e) {
            errors.add(label + ":" + e.getMessage());
            Logger.logException(ShutdownCoordinator.class, e, "Shutdown step failed: " + label);
        }
    }
}
