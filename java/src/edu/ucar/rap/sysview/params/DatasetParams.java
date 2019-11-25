// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:16:3 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
///////////////////////////////////////////////////////////////////////
//
// DatasetParams
//
// Parameters for dataset details
//
// Mike Dixon
//
// July 2005
//
////////////////////////////////////////////////////////////////////////

package edu.ucar.rap.sysview.params;
import javax.swing.*;

import edu.ucar.rap.jrp.BooleanParameter;
import edu.ucar.rap.jrp.CollectionParameter;
import edu.ucar.rap.jrp.ColorParameter;
import edu.ucar.rap.jrp.IntegerParameter;
import edu.ucar.rap.jrp.OptionParameter;
import edu.ucar.rap.jrp.StringParameter;
import edu.ucar.rap.sysview.extensions.IMapInfoConst;
import edu.ucar.rap.sysview.extensions.IMapInfoConstListCellRenderer;

public class DatasetParams extends CollectionParameter
	    
{

  // public members - the parameters
  
  public ColorParameter outlineColor;
  public ColorParameter disabledColor;
  public ColorParameter okColor;
  public ColorParameter downColor;
  public ColorParameter noDataColor;
  public ColorParameter lateColor;
  public ColorParameter veryLateColor;
  public ColorParameter statusInvalidColor;
  public OptionParameter defaultLateReference;
  public IntegerParameter defaultLateSecs;
  public IntegerParameter defaultVeryLateSecs;
  public IntegerParameter defaultWidth;
  public IntegerParameter defaultHeight;
  public IntegerParameter cornerRadius;
  public StringParameter fontName;
  public StringParameter datamapHost;
  public IntegerParameter datamapPort;
  public BooleanParameter displayHostName;
  
  // constructor
  
  public DatasetParams(String name, String label, int depth) {
    
    super(name, label, depth);
    
    // Outline color
    
    outlineColor = new ColorParameter("outlineColor");
    outlineColor.setLabel("Outline color");
    outlineColor.setDescription("Color of the dataset icon outlines");
    outlineColor.setInfo("Outline color for the dataset icons.");
    outlineColor.setValue("0x000000");
    add(outlineColor);

    // Disabled color
    
    disabledColor = new ColorParameter("disabledColor");
    disabledColor.setLabel("Disabled color");
    disabledColor.setDescription("Color for disabled datasets");
    disabledColor.setInfo("In the diagram, some datasets are not 'active', in the sense that there is no information available on their status. However, it may still be useful to show them in the diagram. In this case, the dataset icon is shown 'grayed' out, with this disabled color.");
    disabledColor.setValue("0x888888");
    add(disabledColor);

    // Ok color
    
    okColor = new ColorParameter("okColor");
    okColor.setLabel("Ok color");
    okColor.setDescription("Color for datasets which are OK");
    okColor.setInfo("This is the color for datasets which have registered within the required period.");
    okColor.setValue("0x00aa00");
    add(okColor);

    // Down color
    
    downColor = new ColorParameter("downColor");
    downColor.setLabel("Down color");
    downColor.setDescription("Color for datasets which are DOWN");
    downColor.setInfo("This is the color for datasets which have not registered. They are considered down.");
    downColor.setValue("0xaa0000");
    add(downColor);

    // No data available color
    
    noDataColor = new ColorParameter("noDataColor");
    noDataColor.setLabel("No data color");
    noDataColor.setDescription("Color for datasets for which no data is available");
    noDataColor.setInfo("This is the color for datasets for which there is no data available.");
    noDataColor.setValue("0x888888");
    add(noDataColor);

    // Data late color
    
    lateColor = new ColorParameter("lateColor");
    lateColor.setLabel("Data late color");
    lateColor.setDescription("Color for datasets for which data is late");
    lateColor.setInfo("This is the color for datasets for which data has not come in within the late period.");
    lateColor.setValue("0xffcc00");
    add(lateColor);

    // Data very late color
    
    veryLateColor = new ColorParameter("veryLateColor");
    veryLateColor.setLabel("Data very late color");
    veryLateColor.setDescription("Color for datasets for which data is very late");
    veryLateColor.setInfo("This is the color for datasets for which data has not come in within the very late period.");
    veryLateColor.setValue("0xdd0000");
    add(veryLateColor);

    // StatusInvalid color
    
    statusInvalidColor = new ColorParameter("statusInvalidColor");
    statusInvalidColor.setLabel("Status invalid color");
    statusInvalidColor.setDescription("Color for datasets for which no valid status is known.");
    statusInvalidColor.setInfo("This is the color for datasets which have never registered and for which no information is available.");
    statusInvalidColor.setValue("0x00ffff");
    add(statusInvalidColor);

    // late reference

    defaultLateReference = new OptionParameter("defaultLateReference");
    defaultLateReference.setLabel( "Default reference time");
    defaultLateReference.setDescription( "Time stamp from which to measure late and very late offsets.");
    defaultLateReference.setInfo( "Determines which time is used to evaluate timeliness.");
    defaultLateReference.setOptions( new String[]{ IMapInfoConst.KEY_LAST_REG_TIME,
                                                   IMapInfoConst.KEY_LATEST_TIME,
                                                   IMapInfoConst.KEY_FILE_TIME,
                                                   IMapInfoConst.KEY_END_TIME } );
    defaultLateReference.setValue( IMapInfoConst.KEY_LAST_REG_TIME );
    ( (JComboBox)( defaultLateReference.getView().getEditor() ) ).setRenderer(
        new IMapInfoConstListCellRenderer() );
    add(defaultLateReference);

    // default late secs
    
    defaultLateSecs = new IntegerParameter("defaultLateSecs");
    defaultLateSecs.setLabel("Default late period");
    defaultLateSecs.setDescription("Default late period - in secs");
    defaultLateSecs.setInfo("If data has not come in within the late secs period, it will be considered late. This is the default value for the late secs period which is assigned to a new data set. The value may then be edited on a dataset by dataset basis.");
    defaultLateSecs.setValue(1800);
    add(defaultLateSecs);
    
    // default very late secs
    
    defaultVeryLateSecs = new IntegerParameter("defaultVeryLateSecs");
    defaultVeryLateSecs.setLabel("Default very late period");
    defaultVeryLateSecs.setDescription("Default very late period - in secs");
    defaultVeryLateSecs.setInfo("If data has not come in within the very late secs period, it will be considered very late. This is the default value for the very late secs period which is assigned to a new data set. The value may then be edited on a dataset by dataset basis.");
    defaultVeryLateSecs.setValue(3600);
    add(defaultVeryLateSecs);
    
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
    cornerRadius.setValue(1);
    add(cornerRadius);
    
    // font name

    fontName = new StringParameter("fontName");
    fontName.setLabel("Font name");
    fontName.setDescription("Font name for text");
    fontName.setInfo("Set the font name for the text in the text boxes.");
    fontName.setValue("Dialog-plain-12");
    add(fontName);

    datamapHost = new StringParameter("datamapHost");
    datamapHost.setLabel("Datamap Host");
    datamapHost.setDescription("Host where the datamap server is running");
    datamapHost.setInfo( "Host where the datamap server is running" );
    datamapHost.setValue("localhost");
    add(datamapHost);

    datamapPort = new IntegerParameter("datamapPort");
    datamapPort.setLabel("Datamap Port");
    datamapPort.setDescription("The port to connect to the datamapper");
    datamapPort.setInfo("The port that sysview will use to connect to the datamapper");
    datamapPort.setValue(5434);
    add(datamapPort);
       
    // display host name flag
    
    displayHostName = new BooleanParameter("displayHostName");
    displayHostName.setLabel("Display host name?");
    displayHostName.setDescription("Flag indicating whether to display the host name in the dataset object");
    displayHostName.setInfo("The host name will only be displayed in the dataset object if this parameter is set to true.");
    displayHostName.setValue(false);
    add(displayHostName);
    
    // copy the values to the defaults
    
    setDefaultFromValue();

  } 
    
}


