package use_case.harvest;

import data_access.PlotDataAccessInterface;
import entity.FlowerPlot;
import entity.HarvestRecord;

public class HarvestFlowerInteractor implements HarvestFlowerInputBoundary {

    private final PlotDataAccessInterface plotDataAccess;
    private final HarvestRecordDataAccessInterface recordDataAccess;
    private final HarvestFlowerOutputBoundary harvestPresenter;

    public HarvestFlowerInteractor(PlotDataAccessInterface plotDataAccess,
                                   HarvestRecordDataAccessInterface recordDataAccess,
                                   HarvestFlowerOutputBoundary harvestPresenter) {
        this.plotDataAccess = plotDataAccess;
        this.recordDataAccess = recordDataAccess;
        this.harvestPresenter = harvestPresenter;
    }

    @Override
    public void execute(HarvestFlowerInputData harvestRequest) {
        final int plotID = harvestRequest.getPlotID();
        final String username = harvestRequest.getUsername();

        if (username == null || username.isEmpty()) {
            harvestPresenter.prepareFailView("You must be logged in to harvest.");
            return;
        }

        final FlowerPlot plot = plotDataAccess.getPlot(plotID);
        if (plot == null) {
            harvestPresenter.prepareFailView("The selected plot does not exist.");
            return;
        }
        if (!FlowerPlot.BIG.equals(plot.getState())) {
            harvestPresenter.prepareFailView("Only a big flower can be harvested.");
            return;
        }

        plot.harvest();
        plotDataAccess.savePlot(plot);

        HarvestRecord record = recordDataAccess.get(username);
        if (record == null) {
            record = new HarvestRecord(username);
        }
        record.incrementHarvestCount();
        recordDataAccess.save(record);

        harvestPresenter.prepareSuccessView(new HarvestFlowerOutputData(
                plotID, plot.getState(), record.getHarvestCount()));
    }
}