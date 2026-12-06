package interfaceadapter.harvest;

import usecase.harvest.HarvestFlowerInputBoundary;
import usecase.harvest.HarvestFlowerInputData;
/** Starts the harvest use case when the player harvests a flower. */
public class HarvestController {

  private final HarvestFlowerInputBoundary harvestUseCase;

  /**
   * Creates the controller for harvesting.
   *
   * @param harvestUseCase the harvest use case to start
   */
  public HarvestController(HarvestFlowerInputBoundary harvestUseCase) {
    this.harvestUseCase = harvestUseCase;
  }

  /**
   * Harvests the flower in a plot.
   *
   * @param plotID the plot to harvest
   * @param username the player who is harvesting
   */
  public void execute(int plotID, String username) {
    harvestUseCase.execute(new HarvestFlowerInputData(plotID, username));
  }
}
