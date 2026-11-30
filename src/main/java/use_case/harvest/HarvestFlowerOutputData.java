package use_case.harvest;

public class HarvestFlowerOutputData {

    private final int plotID;
    private final String state;
    private final int harvestCount;

    public HarvestFlowerOutputData(int plotID, String state, int harvestCount) {
        this.plotID = plotID;
        this.state = state;
        this.harvestCount = harvestCount;
    }

    public int getPlotID() {
        return plotID;
    }

    public String getState() {
        return state;
    }

    public int getHarvestCount() {
        return harvestCount;
    }
}