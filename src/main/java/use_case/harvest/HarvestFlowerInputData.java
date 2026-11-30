package use_case.harvest;

public class HarvestFlowerInputData {

    private final int plotID;
    private final String username;

    public HarvestFlowerInputData(int plotID, String username) {
        this.plotID = plotID;
        this.username = username;
    }

    public int getPlotID() {
        return plotID;
    }

    public String getUsername() {
        return username;
    }
}