// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:42 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IMsgSender
//
//  $Id: IMsgSender.java,v 1.6 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import edu.ucar.rap.msg.Msg;

/**
 *  The IMsgSender interface defines the operations
 *  required to send asynchronous messages.
 */
public interface IMsgSender
{
  /**
   *   Send an asynchronous message.
   */
  public boolean sendMsg( Msg m );
}


