// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  PingCommand
//
//  $Id: PingCommand.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.Msg;

/**
 *  This class implements the PING command.
 */
public class PingCommand implements IResponseCommand
{

  public PingCommand()
  {
  }

  /**
   *  Handle the ping command.
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    ServerLog.verbose( ServerLog.MODULE_COMMAND, "Ping." );
    return true;
  }

}


