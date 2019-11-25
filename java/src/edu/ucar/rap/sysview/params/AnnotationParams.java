// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:14:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
///////////////////////////////////////////////////////////////////////
//
// AnnotationParams
//
// Parameters for annotation details
//
// Mike Dixon
//
// July 2005
//
////////////////////////////////////////////////////////////////////////

package edu.ucar.rap.sysview.params;
import edu.ucar.rap.jrp.*;
import java.awt.Color;

public class AnnotationParams extends CollectionParameter
	    
{

  // public members - the parameters
  
  public ColorParameter textColor;
  public StringParameter fontName;

  // constructor
  
  public AnnotationParams(String name, String label, int depth) {
    
    super(name, label, depth);
    
    // Text color
    
    textColor = new ColorParameter("textColor");
    textColor.setLabel("Text color");
    textColor.setDescription("Color of the annotation text");
    textColor.setValue("0x00fa00");
    add(textColor);

    // font name

    fontName = new StringParameter("fontName");
    fontName.setLabel("Font name");
    fontName.setDescription("Font name for annotation text");
    fontName.setValue("Dialog-plain-14");
    add(fontName);
    
    // copy the values to the defaults
    
    setDefaultFromValue();

  } 
    
}


