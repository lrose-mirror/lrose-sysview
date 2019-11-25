// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IPollMeister
//
//  $Id: IPollMeisterTask.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

/**
 *  This interface should be implemented by all poll meisters.
 */
public interface IPollMeisterTask extends Runnable
{
  /**
   *  Get the notification client.
   */
  public NotificationClient getClient();

  /**
   *  Get the data type.
   */
  public String getDataType();

  /**
   *  Get the message id.
   */
  public String getId();
}


