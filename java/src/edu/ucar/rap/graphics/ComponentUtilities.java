// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:0:46 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
// ComponentUtilities.java
//
// General utilities for dealing with components.
//
// From "Java AWT Reference" by John Zukowski, pg. 221.
//

package edu.ucar.rap.graphics;

import java.awt.Component;
import java.awt.Frame;

public class ComponentUtilities
{
  public static Frame getTopLevelParent(Component component)
  {
    Component c = component;
    
    while (c.getParent() != null)
      c = c.getParent();
    
    if (c instanceof Frame)
      return (Frame)c;
    else
      return null;
  }
}
