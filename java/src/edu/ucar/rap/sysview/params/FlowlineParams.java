// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:15:54 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
///////////////////////////////////////////////////////////////////////
//
// FlowlineParams
//
// Parameters for flowline details
//
// Mike Dixon
//
// July 2005
//
////////////////////////////////////////////////////////////////////////

package edu.ucar.rap.sysview.params;
import edu.ucar.rap.jrp.*;
import java.awt.Color;

public class FlowlineParams extends CollectionParameter
	    
{

  // public members - the parameters
  
  public ColorParameter lineColor;
  public ColorParameter outlineColor;
  public BooleanParameter fillArrowHead;
  public DoubleParameter arrowHeadAngle;
  public IntegerParameter arrowHeadLength;

  // constructor
  
  public FlowlineParams(String name, String label, int depth) {
    
    super(name, label, depth);
    
    // Line color
    
    lineColor = new ColorParameter("lineColor");
    lineColor.setLabel("Line color");
    lineColor.setDescription("Color of the flow lines");
    lineColor.setInfo("Flow lines indicate the logical flow of data or information through the diagram. This is the color of the flow lines");
    lineColor.setValue("0xa52a2a");
    add(lineColor);
    
    // Outline color
    
    outlineColor = new ColorParameter("outlineColor");
    outlineColor.setLabel("Outline color");
    outlineColor.setDescription("Color of the flow outlines");
    outlineColor.setInfo("Flow lines indicate the logical flow of data or information through the diagram. This is the outline color of the flow lines");
    outlineColor.setValue("0x000000");
    add(outlineColor);

    // fill arrowhead?

    fillArrowHead = new BooleanParameter("fillArrowHead");
    fillArrowHead.setLabel("Fill arrow head?");
    fillArrowHead.setDescription("Set to true for solid arrow heads");
    fillArrowHead.setInfo("Flow lines indicate the logical flow of data or information through the diagram. The lines optionally have arrowheads on the ends indicating the direction of information flow. If this is set true, the heads will be solid. If not, they will be open.");
    fillArrowHead.setValue(true);
    add(fillArrowHead);
    
    // arrow head angle
    
    arrowHeadAngle = new DoubleParameter("arrowHeadAngle");
    arrowHeadAngle.setLabel("Arrow head angle");
    arrowHeadAngle.setDescription("Arrow head angle (degrees)");
    arrowHeadAngle.setInfo("Flow lines indicate the logical flow of data or information through the diagram. The lines optionally have arrowheads on the ends indicating the direction of information flow. This is the angle of the arrowhead, in degrees.");
    arrowHeadAngle.setValue(30.0);
    add(arrowHeadAngle);
    
    // arrow head length
    
    arrowHeadLength = new IntegerParameter("arrowHeadLength");
    arrowHeadLength.setLabel("Arrow head length");
    arrowHeadLength.setDescription("Arrow head length (pixels)");
    arrowHeadLength.setInfo("Flow lines indicate the logical flow of data or information through the diagram. The lines optionally have arrowheads on the ends indicating the direction of information flow. This is the length of the arrowhead, in pixels.");
    arrowHeadLength.setValue(10);
    add(arrowHeadLength);
    
    // copy the values to the defaults
    
    setDefaultFromValue();

  } 
    
}


