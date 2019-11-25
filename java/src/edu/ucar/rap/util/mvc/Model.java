// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:22 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.mvc;

/**
 * Title:
 * Description:
 * Company:
 * @author
 * @version 1.0
 */

public abstract class Model extends java.util.Hashtable implements java.io.Serializable
{
  protected transient Controller controller = null;

  public void setController( Controller c )
  {
    controller = c;
  }

  public abstract void init();
  public abstract void updateYourself( Model m );//ProjectLoad support

  public Controller getController()
  {
    return controller;
  }
}


