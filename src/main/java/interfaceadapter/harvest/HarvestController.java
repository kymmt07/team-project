package interfaceadapter.harvest;

import usecase.harvest.HarvestFlowerInputBoundary;
import usecase.harvest.HarvestFlowerInputData;

public class HarvestController {

  private final HarvestFlowerInputBoundary harvestUseCase;

  public HarvestController(HarvestFlowerInputBoundary harvestUseCase) {
    this.harvestUseCase = harvestUseCase;
  }

  public void execute(int plotID, String username) {
    harvestUseCase.execute(new HarvestFlowerInputData(plotID, username));
  }
}
