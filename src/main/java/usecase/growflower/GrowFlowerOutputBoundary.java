package usecase.growflower;

public interface GrowFlowerOutputBoundary {
  void prepareSuccessView(GrowFlowerOutputData growResult);

  void prepareFailView(String errorMessage);

  void prepareRainGrowthView(int grownCount);
}
