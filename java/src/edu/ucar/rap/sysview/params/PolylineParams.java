// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:14:42 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
///////////////////////////////////////////////////////////////////////
//
// PolylineParams
//
// Parameters for polyline details
//
// Mike Dixon
//
// July 2005
//
////////////////////////////////////////////////////////////////////////

package edu.ucar.rap.sysview.params;
import edu.ucar.rap.jrp.*;
import java.awt.Color;

class PolylineParams extends CollectionParameter
	    
{

  // public members - the parameters
  
  public ColorParameter lineColor;
  public ColorParameter outlineColor;

  // constructor
  
  public PolylineParams(String name, String label, int depth) {
    
    super(name, label, depth);
    
    // Line color
    
    lineColor = new ColorParameter("lineColor");
    lineColor.setLabel("Line color");
    lineColor.setDescription("Color of the poly lines");
    lineColor.setInfo("Poly lines are arbitrary multi-point lines used to help organize the information on the diagram. This is the color of the poly lines");
    lineColor.setValue("0x000000");
    add(lineColor);
    
    // Outline color
    
    outlineColor = new ColorParameter("outlineColor");
    outlineColor.setLabel("Outline color");
    outlineColor.setDescription("Color of the poly outlines");
    outlineColor.setInfo("Poly lines are arbitrary multi-point lines used to help organize the information on the diagram. This is the outline color of the poly lines");
    outlineColor.setValue("0x000000");
    add(outlineColor);

    // copy the values to the defaults
    
    setDefaultFromValue();

  } 
    
}


