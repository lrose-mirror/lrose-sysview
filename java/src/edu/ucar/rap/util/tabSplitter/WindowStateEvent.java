// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:10 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//package edu.ucar.rap.grmm5.client;
package edu.ucar.rap.util.tabSplitter;

//package edu.ucar.rap.datacanvas;


import java.lang.*;
import java.util.EventObject;

public class WindowStateEvent extends EventObject {


  public static final int NONE  = 0;
  public static final int OPEN  = 1;
  public static final int CLOSE = 2;
  private static final int _maxType = CLOSE;

  private int _type;

  WindowStateEvent(Object info) {
    super(info);

    _type = NONE;
  }

  public int getType() {
    return _type;
  }

  public void setType(int type) {
    if (type < NONE || type > _maxType) {
      System.err.println("Error: Unknown type passed to WindowStateEvent.setType()");
      type = NONE;
    }

    _type = type;
  }

}


