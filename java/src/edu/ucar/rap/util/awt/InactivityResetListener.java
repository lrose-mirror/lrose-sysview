// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:59:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * Created by dumont on Apr 11, 2007 
 */
package edu.ucar.rap.util.awt;

/**
 * Interface for classes which would like to be notified of inactivity on the application, so they
 * can reset aspects of the application that revert back after user inactivity.
 */
public interface InactivityResetListener {

  /**
   * Called to indicate that the application has been inactive for more than the time alloted in the
   * issuing InactivityResetTimer.
   *
   * @param source  the InactivityResetTimer which generated this event
   */
  public void reset( InactivityResetTimer source );
}


