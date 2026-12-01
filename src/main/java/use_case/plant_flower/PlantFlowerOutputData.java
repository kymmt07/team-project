package use_case.plant_flower;

public class PlantFlowerOutputData {

    private final int plotID;
    private final String state;
    private final int flowerVariant;

    public PlantFlowerOutputData(int plotID, String state, int flowerVariant) {
        this.plotID = plotID;
        this.state = state;
        this.flowerVariant = flowerVariant;
    }

    public int getPlotID() {
        return plotID;
    }

    public String getState() {
        return state;
    }

    public int getFlowerVariant() { return flowerVariant;}
}
