package interface_adapter.plant_flower;

import use_case.plant_flower.PlantFlowerInputBoundary;
import use_case.plant_flower.PlantFlowerInputData;

public class PlantController {

    private final PlantFlowerInputBoundary plantFlowerUseCase;

    public PlantController(PlantFlowerInputBoundary plantFlowerUseCase) {
        this.plantFlowerUseCase = plantFlowerUseCase;
    }

    public void execute(int plotID, int flowerVariant) {
        PlantFlowerInputData plantRequest = new PlantFlowerInputData(plotID, flowerVariant);
        plantFlowerUseCase.execute(plantRequest);
    }
}
