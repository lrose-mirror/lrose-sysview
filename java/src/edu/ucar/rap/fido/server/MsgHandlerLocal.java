// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgHandlerLocal
//
//  $Id: MsgHandlerLocal.java,v 1.13 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;


import edu.ucar.rap.msg.*;
import edu.ucar.rap.msg.command.*;
import edu.ucar.rap.fido.server.command.*;

/**
 *  This class handles messages which contain commands that need to be
 *  run in the same space as the server.
 */
public class MsgHandlerLocal implements IMsgHandler
{
  /** Message sender. */
  private IMsgSender sender;

  /** True if the message requires a response. */
  private boolean responseCommand = false;

  /**
   *  Create a new MsgHandlerLocal instance.
   *
   *  @param sender The message sender for commands which need to send
   *                asynchronous messages.
   */
  public MsgHandlerLocal( IMsgSender sender )
  {
    this.sender = sender;
  }

  /**
   *  Handle a message.
   *
   *  @param request The message.
   */
  public Msg handleMsg( Msg request )
  {
    Msg response = request.createResponse();
    ICommand cmd = getCommand( request, response );
    if ( cmd != null)
    {
      cmd.handleCommand( request, response );
    }

    responseCommand = false;
    if( cmd instanceof IResponseCommand )
    {
      responseCommand = true;
    }
    return response;
  }


  /**
   *   Get the appropriate command handler for the given request message.
   */
  protected ICommand getCommand( Msg request, Msg response )
  {
    String commandName = (String)request.get( Msg.KEY_COMMAND );
    ServerLog.debug( ServerLog.MODULE_MSG_HANDLER, "Attempting to load command class: " + commandName );
    ICommand cmd = null;
    try
    {
      Class c = Class.forName( commandName );
      cmd = (ICommand)c.newInstance();
      //
      //  Some commands need a reference to the sender...
      if( cmd instanceof IMsgSenderCommand )
      {
        ((IMsgSenderCommand)cmd).setSender( sender );
      }
      ServerLog.debug( ServerLog.MODULE_MSG_HANDLER, "Successfully loaded command class: " + commandName );
    }
    catch ( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_MSG_HANDLER, "Couldn't load command class: " + commandName, t );
      response.error( "Unable to create command handler for: " + commandName,  t  );
    }
    return cmd;
  }

  /**
   *  Determine if this command requires a response.
   *  This value is only correct after handleMsg()
   *  has been called.
   */
  public boolean isResponseCommand()
  {
    return responseCommand;
  }
}


