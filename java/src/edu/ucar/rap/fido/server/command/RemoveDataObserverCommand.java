// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  RemoveDataObserverCommand
//
//  $Id: RemoveDataObserverCommand.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.*;

/**
 *  This class implements the RemoveDataObserver command.
 */
public class RemoveDataObserverCommand implements IMsgSenderCommand
{
  private IMsgSender sender;

  public RemoveDataObserverCommand()
  {
  }

  public void setSender( IMsgSender sender )
  {
    this.sender = sender;
  }

  /**
   *  Handle the command.  The request message must have the
   *  same id as the original RegisterDataObserver request.
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    ServerLog.debug( ServerLog.MODULE_COMMAND, "Removing notification request." );
    NotificationMgr nm = NotificationMgr.getInstance();
    String id = (String) request.get( IMsgConst.KEY_ID );
    nm.quit( sender, id );
    return true;
  }

}


