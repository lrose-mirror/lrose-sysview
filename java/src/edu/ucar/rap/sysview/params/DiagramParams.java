// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:14:17 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
///////////////////////////////////////////////////////////////////////
//
// DiagramParams
//
// Parameters for diagram details
//
// Mike Dixon
//
// July 2005
//
////////////////////////////////////////////////////////////////////////

package edu.ucar.rap.sysview.params;
import edu.ucar.rap.jrp.*;
import java.awt.Color;

public class DiagramParams extends CollectionParameter
	    
{

  // public members - the parameters
  
  public IntegerParameter gridRes;
  public ColorParameter gridColor;
  public StringParameter labelFontName;
  public ColorParameter labelColor;
  public IntegerParameter lastQueryTimeX;
  public IntegerParameter lastQueryTimeY;
  public BooleanParameter displayLastQueryTime;
  public StringParameter lastQueryTimeFont;
  public IntegerParameter windowX;
  public IntegerParameter windowY;
  public IntegerParameter windowWidth;
  public IntegerParameter windowHeight;

 // constructor
  
  public DiagramParams(String name, String label, int depth) {

    super(name, label, depth);
    
    // Grid resolution
    
    gridRes = new IntegerParameter("gridRes");
    gridRes.setLabel("Grid resolution");
    gridRes.setDescription("Grid resolution (pixels)");
    gridRes.setInfo("A grid is placed on the canvas to aid in drawing. This is the resolution of the grid in pixels.");
    gridRes.setValue(50);
    add(gridRes);
    
    // Grid color
    
    gridColor = new ColorParameter("gridColor");
    gridColor.setLabel("Grid color");
    gridColor.setDescription("Color of the grid lines");
    gridRes.setInfo("A grid is placed on the canvas to aid in drawing. This is the color of the grid lines.");
    gridColor.setValue(Color.blue);
    add(gridColor);
    
    // label font name

    labelFontName = new StringParameter("labelFontName");
    labelFontName.setLabel("Font name");
    labelFontName.setDescription("Font name for labels");
    labelFontName.setInfo("Set the font name for the labels in the diagram.");
    labelFontName.setValue("Dialog-plain-12");
    add(labelFontName);
    
    // Label color
    
    labelColor = new ColorParameter("labelColor");
    labelColor.setLabel("Label color");
    labelColor.setDescription("Color of the labels");
    labelColor.setInfo("Label color for the text in the diagram.");
    labelColor.setValue("0x000000");
    add(labelColor);

    // x and y location for last query time label
    displayLastQueryTime = new BooleanParameter("displayLastQueryTime");
    displayLastQueryTime.setLabel("Display last query time?");
    displayLastQueryTime.setDescription("Should the last query time be shown on sysview?");
    displayLastQueryTime.setInfo("If this is true, the last query time will be displayed");
    displayLastQueryTime.setValue(true);
    add(displayLastQueryTime);

    lastQueryTimeFont = new StringParameter("lastQueryTimeFont");
    lastQueryTimeFont.setLabel("Font for last query time");
    lastQueryTimeFont.setDescription("Which Font to use for the last query time.");
    lastQueryTimeFont.setInfo("This is the font which will be used when the last query time is displayed");
    lastQueryTimeFont.setValue("Helvetica-bold-12");
    add(lastQueryTimeFont);

    lastQueryTimeX = new IntegerParameter("lastQueryTimeX");
    lastQueryTimeX.setLabel("X for last query time");
    lastQueryTimeX.setDescription("X location for last query time label");
    lastQueryTimeX.setInfo("X location, in pixels from left margin, for last query time label.");
    lastQueryTimeX.setValue(10);
    add(lastQueryTimeX);
    
    lastQueryTimeY = new IntegerParameter("lastQueryTimeY");
    lastQueryTimeY.setLabel("Y for last query time");
    lastQueryTimeY.setDescription("Y location for last query time label");
    lastQueryTimeY.setInfo("Y location, in pixels from left margin, for last query time label.");
    lastQueryTimeY.setValue(10);
    add(lastQueryTimeY);
    
    // WINDOW PARAMETERS
    
    windowX = new IntegerParameter("windowX");
    windowX.setLabel("X location of window");
    windowX.setDescription("The window X offset from the top-left of screen");
    windowX.setValue(0);
    windowX.setHidden(true);
    add(windowX);
    
    windowY = new IntegerParameter("windowY");
    windowY.setLabel("Y location of window");
    windowY.setDescription("The window Y offset from the top-left of screen");
    windowY.setValue(0);
    windowY.setHidden(true);
    add(windowY);
    
    windowWidth = new IntegerParameter("windowWidth");
    windowWidth.setLabel("Window width");
    windowWidth.setDescription("The window width in pixels");
    windowWidth.setValue(800);
    windowWidth.setHidden(true);
    add(windowWidth);
    
    windowHeight = new IntegerParameter("windowHeight");
    windowHeight.setLabel("Window height");
    windowHeight.setDescription("The window height in pixels");
    windowHeight.setValue(600);
    windowHeight.setHidden(true);
    add(windowHeight);
    
    // copy the values to the defaults
    
    setDefaultFromValue();

  } 
    
}


