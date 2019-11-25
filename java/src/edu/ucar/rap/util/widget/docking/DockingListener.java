// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:52:52 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget.docking;

import java.awt.Component;

/**
 * <p> </p>
 * <p> </p>
 * <p>Company: UCAR/NCAR/RAL</p>
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public interface DockingListener
{
  public void componentDocked( Component c );

  public void componentUndocked( Component c );
}


