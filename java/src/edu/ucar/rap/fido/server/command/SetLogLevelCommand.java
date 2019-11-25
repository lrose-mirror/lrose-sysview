// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SetLogLevelCommand
//
//  $Id: SetLogLevelCommand.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.Msg;

/**
 *   This class handles the SetLogLevel command.
 */
public class SetLogLevelCommand implements IResponseCommand
{

  public SetLogLevelCommand()
  {
  }

  /**
   *  Handle the command.
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    Integer logLevel = (Integer)request.get( FIDOMsgConst.KEY_LOG_LEVEL );
    if( logLevel != null )
    {
      ServerLog.setLogLevel( logLevel.intValue() );
    }
    else
    {
      ServerLog.error( ServerLog.MODULE_COMMAND, "SetLogLevelCommand needs a KEY_LOG_LEVEL" );
      response.error( "SetLogLevelCommand needs a KEY_LOG_LEVEL", null );
    }
    int level = ServerLog.getLogLevel();
    response.put( FIDOMsgConst.KEY_LOG_LEVEL, new Integer( level ) );
    return true;
  }

}


