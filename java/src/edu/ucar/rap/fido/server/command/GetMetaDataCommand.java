// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  GetMetaDataCommand
//
//  $Id: GetMetaDataCommand.java,v 1.6 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.retriever.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.*;

/**
 *  This class handles the GetMetaData command.
 */
public class GetMetaDataCommand implements IResponseCommand
{
  /**
   *  Create a new GetMetaDataCommand instance.
   */
  public GetMetaDataCommand()
  {
  }

  /**
   *   Handle the command.
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    String dataType = (String)request.get( FIDOMsgConst.KEY_DATA_TYPE );
    if( dataType == null )
    {
      ServerLog.error( ServerLog.MODULE_COMMAND, "Request has no KEY_DATA_TYPE specified." );
      response.error( "Request has no KEY_DATA_TYPE specified.", null );
    }
    else
    {
      ServerLog.debug( ServerLog.MODULE_COMMAND, "Getting meta data for " + dataType );
      IMetaRetriever metaRetriever = RetrieverFactory.createMetaRetriever( dataType );
      if( metaRetriever != null )
      {
        metaRetriever.retrieveMeta( request, response );
      }
      else
      {
        ServerLog.error( ServerLog.MODULE_COMMAND, "Couldn't create meta retriever for data type: " + dataType );
        response.error( "Couldn't create meta retriever for data type: " + dataType, null );
      }
    }
    return true;
  }
}


