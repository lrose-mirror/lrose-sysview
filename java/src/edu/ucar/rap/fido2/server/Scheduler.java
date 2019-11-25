// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:25 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  Scheduler
//
//  $Id: Scheduler.java,v 1.3 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.server;

/**
 *  This interface is implemented by class that schedule FIDO tasks.
 */
public interface Scheduler
{
  /** Schedule a task. */
  public void scheduleTask( TaskRunner taskRunner );
}


