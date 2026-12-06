package dataaccess;

import entity.FlowerPlot;

public interface PlotDataAccessInterface {

  FlowerPlot getPlot(int plotID);

  void savePlot(FlowerPlot plot);
}
