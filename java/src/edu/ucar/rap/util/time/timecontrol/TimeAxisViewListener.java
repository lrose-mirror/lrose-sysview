// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:56:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * Created by dumont on Jan 24, 2007 
 */
package edu.ucar.rap.util.time.timecontrol;

/**
 * Interface for objects which would like to be notified of changes to the TimeAxisView. Presumably,
 * any of those objects would want to re-render themselves whenever the TimeAxisView they are aligned
 * with is redrawn.
 */
public interface TimeAxisViewListener {

  /**
   * Notifies the implementation of this interface that the TimeAxisView has somehow changed. The
   * nature of the change is not so important, because any change to the time start, time end, width,
   * or margins, will require a re-rendering of all components aligned with the TimeAxisView.
   */
  public void TimeAxisViewChanged();
}


