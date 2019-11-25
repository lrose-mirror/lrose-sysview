// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:51 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DelegateToFidoCommand
//
//  $Id: DelegateToFidoCommand.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.server.*;

/**
 * @deprecated Use DelegateToFIDOCommand.
 */
public class DelegateToFidoCommand implements IRMICommand
{
  /**
   *
   *  @deprecated Use DelegateToFIDOCommand.
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    Msg m = (Msg)request.get( FIDOMsgConst.KEY_SUB_MSG );
    IMsgHandler mh = new MsgHandlerProxy( m );
    Msg fidoResponse = mh.handleMsg( m );
    response.put( FIDOMsgConst.KEY_SUB_MSG, fidoResponse );
    return true;
  }
}


