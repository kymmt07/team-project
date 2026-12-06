package usecase.plantflower;

public interface PlantFlowerOutputBoundary {
  void prepareSuccessView(PlantFlowerOutputData plantResult);

  void prepareFailView(String errorMessage);
}
