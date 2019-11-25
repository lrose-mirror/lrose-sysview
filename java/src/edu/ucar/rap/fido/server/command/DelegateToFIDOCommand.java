// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:15 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DelegateToFIDOCommand
//
//  $Id: DelegateToFIDOCommand.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import java.util.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.server.*;

public class DelegateToFIDOCommand implements IRMICommand
{
  private Msg delegate( Msg request )
  {
    IMsgHandler mh = new MsgHandlerProxy( request );
    Msg response = mh.handleMsg( request );
    return response;
  }

  public boolean handleCommand( Msg request, Msg response )
  {
    Object m = request.get( FIDOMsgConst.KEY_SUB_MSG );
    if( m instanceof Msg )
    {
      Msg fidoResponse = delegate( (Msg)m );
      response.put( FIDOMsgConst.KEY_SUB_MSG, fidoResponse );
    }
    else if( m instanceof Vector )
    {
      Vector vecResponse = new Vector();
      Enumeration enumeration = ((Vector)m).elements();
      while( enumeration.hasMoreElements() )
      {
        Msg fidoRequest = (Msg)enumeration.nextElement();
        Msg fidoResponse = delegate( fidoRequest );
        vecResponse.add( fidoResponse );
      }
      response.put( FIDOMsgConst.KEY_SUB_MSG, vecResponse );
    }
    else if( m instanceof List )
    {
      ArrayList listResponse = new ArrayList();
      Iterator iter = ((List)m).iterator();
      while( iter.hasNext() )
      {
        Msg fidoRequest = (Msg)iter.next();
        Msg fidoResponse = delegate( fidoRequest );
        listResponse.add( fidoResponse );
      }
      response.put( FIDOMsgConst.KEY_SUB_MSG, listResponse );
    }
    return true;
  }
}


