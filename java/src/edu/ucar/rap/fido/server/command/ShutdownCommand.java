// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:10 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ShutdownCommand
//
//  $Id: ShutdownCommand.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.msg.*;

/**
 *  This class handles the SHUTDOWN command.
 */
public class ShutdownCommand implements IResponseCommand
{

  /**
   *  Create a new ShutdownCommand instance.
   */
  public ShutdownCommand()
  {
  }

  /**
   *  Handle the shutdown command.
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    return true;
  }
}


