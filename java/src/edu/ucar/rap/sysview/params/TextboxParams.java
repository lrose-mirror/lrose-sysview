// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:15:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
///////////////////////////////////////////////////////////////////////
//
// TextboxParams
//
// Parameters for textbox details
//
// Mike Dixon
//
// July 2005
//
////////////////////////////////////////////////////////////////////////

package edu.ucar.rap.sysview.params;
import edu.ucar.rap.jrp.*;
import java.awt.Color;

public class TextboxParams extends CollectionParameter
	    
{

  // public members - the parameters
  
  public IntegerParameter defaultWidth;
  public IntegerParameter defaultHeight;
  public IntegerParameter cornerRadius;
  public ColorParameter outlineColor;
  public ColorParameter fillColor;
  public StringParameter fontName;

  // constructor
  
  public TextboxParams(String name, String label, int depth) {
    
    super(name, label, depth);
    
    // default width
    
    defaultWidth = new IntegerParameter("defaultWidth");
    defaultWidth.setLabel("Default width");
    defaultWidth.setDescription("Default width of a text box (pixels)");
    defaultWidth.setInfo("When a text box is created, it will have this width by default. You can then resize the box by entering a different value in the edit dialog.");
    defaultWidth.setValue(100);
    add(defaultWidth);
    
    // default height
    
    defaultHeight = new IntegerParameter("defaultHeight");
    defaultHeight.setLabel("Default height");
    defaultHeight.setDescription("Default height of a text box (pixels)");
    defaultHeight.setInfo("When a text box is created, it will have this height by default. You can then resize the box by entering a different value in the edit dialog.");
    defaultHeight.setValue(50);
    add(defaultHeight);
    
    // corner radius
    
    cornerRadius = new IntegerParameter("cornerRadius");
    cornerRadius.setLabel("Corner radius");
    cornerRadius.setDescription("Radius of the corner arc (pixels)");
    cornerRadius.setInfo("The corners of the text box may optionally be rounded by a corner arc of this radius. Value is in pixels.");
    cornerRadius.setValue(10);
    add(cornerRadius);
    
    // Outline color
    
    outlineColor = new ColorParameter("outlineColor");
    outlineColor.setLabel("Outline color");
    outlineColor.setDescription("Color of the flow outlines");
    outlineColor.setInfo("Outline color for the text boxes.");
    outlineColor.setValue("0x000000");
    add(outlineColor);

    // Fill color
    
    fillColor = new ColorParameter("fillColor");
    fillColor.setLabel("Fill color");
    fillColor.setDescription("Color of the flow fills");
    fillColor.setInfo("Fill color for the text boxes.");
    fillColor.setValue("0x4090a0");
    add(fillColor);

    // font name

    fontName = new StringParameter("fontName");
    fontName.setLabel("Font name");
    fontName.setDescription("Font name for text");
    fontName.setInfo("Set the font name for the text in the text boxes.");
    fontName.setValue("Dialog-plain-14");
    add(fontName);
    
    // copy the values to the defaults
    
    setDefaultFromValue();

  } 
    
}


