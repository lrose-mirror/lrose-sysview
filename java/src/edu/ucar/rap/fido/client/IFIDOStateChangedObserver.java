// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:39:6 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IFIDOStateChangeObserver
//
//  $Id: IFIDOStateChangedObserver.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.client;

/**
 *  This interface is implemented by client classes which
 *  need to monitor the state of the connection to the
 *  FIDO server.
 */
public interface IFIDOStateChangedObserver
{
  /** Connected to FIDO server. */
  static final int FIDO_STATE_AVAILABLE    = 1;
  /** Not connected to FIDO server. */
  static final int FIDO_STATE_UNAVAILABLE  = 2;

  /**
   * This method is called when the connection state changes.
   *
   *  @param newState The connection state.
   */
  void fidoStateChanged( int newState );
}


