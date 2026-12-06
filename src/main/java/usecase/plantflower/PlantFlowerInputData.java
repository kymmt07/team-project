package usecase.plantflower;

import entity.WeatherCondition;

public class PlantFlowerInputData {
  private final int plotID;
  private final int flowerVariant;
  private final WeatherCondition weather;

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
