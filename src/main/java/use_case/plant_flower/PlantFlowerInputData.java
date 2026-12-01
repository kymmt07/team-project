package use_case.plant_flower;

public class PlantFlowerInputData {
    private final int plotID;
    private final int flowerVariant;

    public PlantFlowerInputData(int plotID, int flowerVariant) {
        this.plotID = plotID;
        this.flowerVariant = flowerVariant;
    }

    public int getPlotID() {return plotID;}

    public int getFlowerVariant() {return flowerVariant;}
}
