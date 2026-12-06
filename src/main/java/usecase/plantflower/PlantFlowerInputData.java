package usecase.plantflower;

import entity.WeatherCondition;

public class PlantFlowerInputData {
  private final int plotID;
  private final int flowerVariant;
  private final WeatherCondition weather;

  /**
   * Creates a PlantFlowerInputData that will be passed to the PlantFlowerInteractor
   *
   * @param plotID The ID of the plot selected by the player
   * @param flowerVariant The flower color selected by the player
   * @param weather The current weather displayed to the player
   */
  public PlantFlowerInputData(int plotID, int flowerVariant, WeatherCondition weather) {
    this.plotID = plotID;
    this.flowerVariant = flowerVariant;
    this.weather = weather;
  }

  public int getPlotID() {
    return plotID;
  }

  public int getFlowerVariant() {
    return flowerVariant;
  }

  public WeatherCondition getWeather() {
    return weather;
  }
}
