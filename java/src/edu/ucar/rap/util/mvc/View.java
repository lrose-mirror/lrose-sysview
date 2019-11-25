// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:32 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.mvc;

import java.awt.Panel;

/**
 * Title:
 * Description:
 * Company:
 * @author
 * @version 1.0
 */

public abstract class View extends Panel
{
  protected Controller controller = null;

  public View()
  {
  }

  public void setController( Controller c )
  {
    controller = c;
  }

  public Controller getController()
  {
    return controller;
  }

  public Model getModel()
  {
    return getController().getModel();
  }

  public abstract void init(); // system start up
  public abstract void updateYourself( ); // for LoadProject support
  public void prepareToBecomeVisible() {} // maybe update self from model data
  public void prepareToBecomeInvisible() {} // stop any animation threads
}


