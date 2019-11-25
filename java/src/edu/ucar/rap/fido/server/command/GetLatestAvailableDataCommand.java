// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  GetLatestAvailableDataCommand
//
//  $Id: GetLatestAvailableDataCommand.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.retriever.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.*;

/**
 *  This class implements the GET_LATEST_AVAILABLE_DATA command.
 */
public class GetLatestAvailableDataCommand implements IRMICommand
{

  /**
   *  Create a new GetLatestAvailableDataCommand instance.
   */
  public GetLatestAvailableDataCommand()
  {
  }

  /**
   *  Handle the command.
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    String dataType = (String)request.get( FIDOMsgConst.KEY_DATA_TYPE );

    if( dataType == null )
    {
      ServerLog.error( ServerLog.MODULE_COMMAND, "GetLatestAvailableDataCommand with no KEY_DATA_TYPE specified." );
      response.error( "GetLatestAvailableDataCommand with no KEY_DATA_TYPE specified.", null );
    }
    else
    {
      response.put( FIDOMsgConst.KEY_DATA_TYPE, dataType );
      IRetriever retriever = RetrieverFactory.createRetriever( dataType );
      if( retriever != null )
      {
        if( retriever instanceof ILatestAvailableDataRetriever )
        {
          ((ILatestAvailableDataRetriever)retriever).getLatestAvailableData( request, response );
          //maybeDecorateDataSet( request, response ); // postProcess()...
        }
        else
        {
          ServerLog.warning( ServerLog.MODULE_COMMAND, "Cannot get latest data for data type: " +
                             dataType + ".  Retriever is not an instance of ILatestAvailableDataRetriever" );
        }
      }
      else
      {
        ServerLog.error( ServerLog.MODULE_COMMAND, "Couldn't create retriever for data type: " + dataType );
        response.error( "Couldn't create retriever for data type: " + dataType, null );
      }
    }

    return true;
  }
}


