// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IQueueHandler
//
//  $Id: IQueueHandler.java,v 1.2 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.util;

/**
 *  This interface is implemented by the class which will handle
 *  objects removed from the queue.
 */
public interface IQueueHandler
{
  /**
   * Handle a object from the queue.
   *
   * @param o The object from the queue.
   */
  public void handleQueueObject( Object o );
}
