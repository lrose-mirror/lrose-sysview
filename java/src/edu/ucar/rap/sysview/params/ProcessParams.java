// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:15:13 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
///////////////////////////////////////////////////////////////////////
//
// ProcessParams
//
// Parameters for process details
//
// Mike Dixon
//
// July 2005
//
////////////////////////////////////////////////////////////////////////

package edu.ucar.rap.sysview.params;
import edu.ucar.rap.jrp.*;
import java.awt.Color;

public class ProcessParams extends CollectionParameter
	    
{

  // public members - the parameters
  
  public ColorParameter outlineColor;
  public ColorParameter disabledColor;
  public ColorParameter okColor;
  public ColorParameter downColor;
  public ColorParameter lateRegColor;
  public ColorParameter statusInvalidColor;
  public IntegerParameter defaultWidth;
  public IntegerParameter defaultHeight;
  public IntegerParameter cornerRadius;
  public StringParameter fontName;
  public StringParameter procmapHost;
  public IntegerParameter procmapPort;
  // constructor
  
  public ProcessParams(String name, String label, int depth) {
    
    super(name, label, depth);
    
    // Outline color
    
    outlineColor = new ColorParameter("outlineColor");
    outlineColor.setLabel("Outline color");
    outlineColor.setDescription("Color of the process icon outlines");
    outlineColor.setInfo("Outline color for the process icons.");
    outlineColor.setValue("0x000000");
    add(outlineColor);

    // Disabled color
    
    disabledColor = new ColorParameter("disabledColor");
    disabledColor.setLabel("Disabled color");
    disabledColor.setDescription("Color for disabled processes");
    disabledColor.setInfo("In the diagram, some processes are not 'active', in the sense that there is no information available on their status. However, it may still be useful to show them in the diagram. In this case, the process icon is shown 'grayed' out, with this disabled color.");
    disabledColor.setValue("0x888888");
    add(disabledColor);

    // Ok color
    
    okColor = new ColorParameter("okColor");
    okColor.setLabel("Ok color");
    okColor.setDescription("Color for processes which are OK");
    okColor.setInfo("This is the color for processes which have registered within the required period.");
    okColor.setValue("0x00aa00");
    add(okColor);

    // Down color
    
    downColor = new ColorParameter("downColor");
    downColor.setLabel("Down color");
    downColor.setDescription("Color for processes which are DOWN");
    downColor.setInfo("This is the color for processes which have not registered. They are considered down.");
    downColor.setValue("0xcc0000");
    add(downColor);

    // Late Registration color
    
    lateRegColor = new ColorParameter("lateRegColor");
    lateRegColor.setLabel("Late reg color");
    lateRegColor.setDescription("Color for processes which are late in their registration");
    lateRegColor.setInfo("This is the color for processes which have not registered within the required period, but have registered within twice the required interval. They might be up but are having trouble completing their tasks before registering.");
    lateRegColor.setValue("0xffaa00");
    add(lateRegColor);

    // StatusInvalid color
    
    statusInvalidColor = new ColorParameter("statusInvalidColor");
    statusInvalidColor.setLabel("Status invalid color");
    statusInvalidColor.setDescription("Color for processes for which no valid status is known.");
    statusInvalidColor.setInfo("This is the color for processes which have never registered and for which no information is available.");
    statusInvalidColor.setValue("0xffafaf");
    add(statusInvalidColor);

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
    cornerRadius.setValue(40);
    add(cornerRadius);
    
    // font name

    fontName = new StringParameter("fontName");
    fontName.setLabel("Font name");
    fontName.setDescription("Font name for text");
    fontName.setInfo("Set the font name for the text in the text boxes.");
    fontName.setValue("Dialog-plain-12");
    add(fontName);

    procmapHost = new StringParameter("procmapHost");
    procmapHost.setLabel("Procmap Host");
    procmapHost.setDescription("Host where the procmap server is running");
    procmapHost.setInfo( "Host where the procmap server is running" );
    procmapHost.setValue("localhost");
    add(procmapHost);

    procmapPort = new IntegerParameter("procmapPort");
    procmapPort.setLabel("Procmap Port");
    procmapPort.setDescription("The port to connect to the procmapper");
    procmapPort.setInfo("The port that sysview will use to connect to the procmapper");
    procmapPort.setValue(5433);
    add(procmapPort);
     
    // copy the values to the defaults
    
    setDefaultFromValue();

  } 
    
}


