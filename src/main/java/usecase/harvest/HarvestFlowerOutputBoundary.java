package usecase.harvest;

public interface HarvestFlowerOutputBoundary {
  void prepareSuccessView(HarvestFlowerOutputData harvestResult);

  void prepareFailView(String errorMessage);
}
