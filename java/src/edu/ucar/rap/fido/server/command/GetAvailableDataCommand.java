// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:55 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  GetAvailableDataCommand
//
//  $Id: GetAvailableDataCommand.java,v 1.9 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.retriever.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.*;

/**
 *  This class handles the GetAvailableData command.
 */
public class GetAvailableDataCommand implements IResponseCommand
{
  /**
   *  Create a new GetAvailableDataCommand instance.
   */
  public GetAvailableDataCommand()
  {
  }

  /**
   *  Handle the GetAvailableData command, which determines
   *  the date range availabe for a given data type.
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    String dataType = (String)request.get( FIDOMsgConst.KEY_DATA_TYPE );
    if( dataType == null )
    {
      ServerLog.warning( ServerLog.MODULE_COMMAND, "Request has no KEY_DATA_TYPE specified." );
      response.error( "Request has no KEY_DATA_TYPE specified.", null );
    }
    else
    {
      IMetaRetriever metaRetriever = null;
      String retrieverClassName = "null";
      try
      {
        retrieverClassName = "edu.ucar.rap.fido.retriever." + dataType + "Retriever";
        Class c = Class.forName( retrieverClassName );
        metaRetriever = (IMetaRetriever) c.newInstance();
      }
      catch( Throwable t )
      {
        ServerLog.error( ServerLog.MODULE_COMMAND, "Could not create meta retriever for " + retrieverClassName, t );
        response.error( "Could not create meta retriever for " + retrieverClassName,  t );
      }
      if( metaRetriever != null )
      {
        metaRetriever.queryAvailable(request, response);
      }
    }

    return true;
  }

}


