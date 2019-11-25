// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IMsgHandler
//
//  $Id: IMsgHandler.java,v 1.7 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import edu.ucar.rap.msg.*;

/**
 *  This interface is implemented by message handlers
 *  which handle FIDO messages locally.
 */
public interface IMsgHandler
{
  /**
   *  Handle a message.
   *
   *  @param m The request message.
   *  @return The response message.
   */
  public Msg handleMsg( Msg m );

  /**
   *  Determine if this message requires a response.
   */
  public boolean isResponseCommand();

}


