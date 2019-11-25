// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:4:24 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IMsgHandlerRMI
//
//  $Id: IMsgHandlerRMI.java,v 1.2 2012/09/20 22:47:29 gaydos Exp $
//
package edu.ucar.rap.msg;

import java.rmi.*;

/**
 *  This interface should be implemented by RMI services
 *  which handle messages.
 */
public interface IMsgHandlerRMI extends edu.ucar.rap.msg.IMonitorableRMIService
{
  /**
   *  The name of the RMI message handling service.
   */
  public static final String SERVICE_NAME = "MsgHandlerRMI";


  /**
   *  Handle a message.
   *
   *  @param m The request message.
   *  @return The response message.
   */
  public Msg handleMsg( Msg m ) throws RemoteException;
}


