package usecase.harvest;

import dataaccess.PlotDataAccessInterface;
import entity.FlowerPlot;
import entity.GalleryRecord;
import entity.HarvestRecord;
import usecase.gallery.GalleryRecordDataAccessInterface;

/** Harvests a big flower, updates the harvest count and adds the flower to the gallery. */
public class HarvestFlowerInteractor implements HarvestFlowerInputBoundary {

  private final PlotDataAccessInterface plotDataAccess;
  private final HarvestRecordDataAccessInterface recordDataAccess;
  private final HarvestFlowerOutputBoundary harvestPresenter;
  private final GalleryRecordDataAccessInterface galleryDataAccess;

  /**
   * Creates the interactor that harvests a big flower and records the harvest.
   *
   * @param plotDataAccess the plots of the garden
   * @param recordDataAccess the harvest counts
   * @param harvestPresenter shows the result to the player
   * @param galleryDataAccess the gallery that receives the harvested flower
   */
  public HarvestFlowerInteractor(
      PlotDataAccessInterface plotDataAccess,
      HarvestRecordDataAccessInterface recordDataAccess,
      HarvestFlowerOutputBoundary harvestPresenter,
      GalleryRecordDataAccessInterface galleryDataAccess) {

    this.plotDataAccess = plotDataAccess;
    this.recordDataAccess = recordDataAccess;
    this.harvestPresenter = harvestPresenter;
    this.galleryDataAccess = galleryDataAccess;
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

    HarvestRecord record = recordDataAccess.get(username);
    if (record == null) {
      record = new HarvestRecord(username);
    }

    // Retrieve the flower variant before harvesting.
    final int flowerVariant = record.getFlowerVariant(plotID);

    plot.harvest();
    plotDataAccess.savePlot(plot);

    record.incrementHarvestCount();
    recordDataAccess.save(record);

    // Record the harvested flower in the player's gallery.
    GalleryRecord galleryRecord = galleryDataAccess.get(username);
    if (galleryRecord == null) {
      galleryRecord = new GalleryRecord(username);
    }

    galleryRecord.addFlower(flowerVariant);
    galleryDataAccess.save(galleryRecord);

    harvestPresenter.prepareSuccessView(
        new HarvestFlowerOutputData(plotID, plot.getState(), record.getHarvestCount()));
  }
}
