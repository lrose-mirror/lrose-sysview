// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ServerMsgHandler
//
//  $Id: ServerMsgHandler.java,v 1.9 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import edu.ucar.rap.msg.Msg;


/**
 *
 */
public class ServerMsgHandler
{
  /** Message sender. */
  protected IMsgSender sender;

  /**
   *  Create a new MsgHandler instance.
   */
  public ServerMsgHandler( IMsgSender sender )
  {
    this.sender = sender;
  }

  /**
   *  Handle a request message.
   */
  public void handleMsg( Msg request )
  {
    IMsgHandler mh = new MsgHandlerProxy( request, sender );

    Msg response = mh.handleMsg( request );

    //
    // Some commands require a response...
    if( mh.isResponseCommand() )
    {
      sender.sendMsg( response );
    }

  }
}


