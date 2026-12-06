package interfaceadapter.loggedin;

import entity.WeatherCondition;
import java.util.HashMap;
import java.util.Map;

public class LoggedInState {

  private String username = "";
  private final Map<Integer, String> plotStates = new HashMap<>();
  private final Map<Integer, Integer> flowerVariants = new HashMap<>();
  private String plotError;
  private String growthMessage;
  private int harvestCount;
  private WeatherCondition weather = WeatherCondition.SUNNY;

  public String getUsername() {
    return this.username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getPlotState(int plotID) {
    return plotStates.getOrDefault(plotID, "EMPTY");
  }

  public void setPlotState(int plotID, String state) {
    plotStates.put(plotID, state);
  }

  public String getPlotError() {
    return plotError;
  }

  public void setPlotError(String plotError) {
    this.plotError = plotError;
  }

  public int getFlowerVariant(int plotID) {
    return flowerVariants.getOrDefault(plotID, 0);
  }

  public void setFlowerVariant(int plotID, int variant) {
    flowerVariants.put(plotID, variant);
  }

  public String getGrowthMessage() {
    return growthMessage;
  }

  public void setGrowthMessage(String growthMessage) {
    this.growthMessage = growthMessage;
  }

  public int getHarvestCount() {
    return harvestCount;
  }

  public void setHarvestCount(int harvestCount) {
    this.harvestCount = harvestCount;
  }

  public WeatherCondition getWeather() {
    return weather;
  }

  public void setWeather(WeatherCondition weather) {
    this.weather = weather;
  }

  public void clearPlots() {
    plotStates.clear();
    flowerVariants.clear();
  }

  public java.util.Set<Integer> getPlotIds() {
    return new java.util.HashSet<>(plotStates.keySet());
  }
}
