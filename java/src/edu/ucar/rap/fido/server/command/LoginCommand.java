// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:18 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  LoginCommand
//
//  $Id: LoginCommand.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.*;

/**
 *  This class handles the LOGIN command.
 */
public class LoginCommand implements IResponseCommand
{

  public LoginCommand()
  {
  }

  /**
   *  Handle the command.
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    String clientName = (String)request.get( FIDOMsgConst.KEY_CLIENT_NAME );
    ServerLog.info( ServerLog.MODULE_COMMAND, "Client " + clientName + " has logged in. " );
    return true;
  }
}


