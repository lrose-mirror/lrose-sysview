// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:20 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.msg.command.ICommand;

/**
 *  This command handles data requests using the DAO framework.
 *
 */
public class DAOCommand implements ICommand
{
  
  public boolean handleCommand( Msg request, Msg response )
  {
    return false;
  }
}


