// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  RegisterDataObserverCommand
//
//  $Id: RegisterDataObserverCommand.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.*;

/**
 *  This class implements the REGISTER_DATA_OBSERVER command.
 */
public class RegisterDataObserverCommand implements IMsgSenderCommand
{
  /** The message sender to send update notifications to. */
  private IMsgSender sender;

  public RegisterDataObserverCommand()
  {
  }

  /**
   *  Handle the command.
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    ServerLog.debug( ServerLog.MODULE_COMMAND, "Registering update request." );
    NotificationMgr nm = NotificationMgr.getInstance();
    NotificationClient nc = new NotificationClient( sender, request );
    nm.registerClient( nc );
    return true;
  }

  public void setSender( IMsgSender sender )
  {
    this.sender = sender;
  }
}


