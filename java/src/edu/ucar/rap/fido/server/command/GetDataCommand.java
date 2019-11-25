// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:23 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  GetDataCommand
//
//  $Id: GetDataCommand.java,v 1.12 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.decorator.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.retriever.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.*;
import java.util.*;

/**
 *   This class handles the GetData command.
 */
public class GetDataCommand implements IRMICommand
{
  /**
   *  Create a new GetDataCommand instance.
   */
  public GetDataCommand()
  {
  }

  /**
   *  Handle the command.
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    String dataType = (String)request.get( FIDOMsgConst.KEY_DATA_TYPE );
    response.put( FIDOMsgConst.KEY_DATA_TYPE, dataType );

    if( dataType == null )
    {
      ServerLog.error( ServerLog.MODULE_COMMAND, "GetDataCommand with no KEY_DATA_TYPE specified." );
      response.error( "GetDataCommand with no KEY_DATA_TYPE specified.", null );
    }
    else
    {
      String retrieverClassName = (String)request.get( FIDOMsgConst.KEY_RETRIEVER );
      IRetriever retriever = null;
      if( retrieverClassName != null )
      {
        retriever = RetrieverFactory.createRetrieverByClassName( retrieverClassName );
      }
      else
      {
        retriever = RetrieverFactory.createRetriever( dataType );
      }
      if( retriever != null )
      {
        retriever.retrieve( request, response );
        maybeDecorateDataSet( request, response ); // postProcess()...
      }
      else
      {
        ServerLog.error( ServerLog.MODULE_COMMAND, "Couldn't create retriever for data type: " + dataType );
        response.error( "Couldn't create retriever for data type: " + dataType, null );
      }
    }
    return true;
  }


  /**
   *  Process any decorators specified in the request message.
   *
   */
  protected void maybeDecorateDataSet( Msg request, Msg response )
  {
    if( request.hasa( FIDOMsgConst.KEY_DECORATOR ) )
    {
      ServerLog.debug( ServerLog.MODULE_COMMAND, "Decorating data set." );
      String dataClass = (String) response.get( FIDOMsgConst.KEY_DATA_CLASS );

      if (dataClass == null)
      {
	ServerLog.error( ServerLog.MODULE_COMMAND, "Could not decorate dataset. Retriever likely encountered errors." );
      }
      else if( dataClass.equals( FIDOMsgConst.VALUE_DATA_CLASS_DATASET ))
      {
        DataSet concreteDataSet = (DataSet)response.get( FIDOMsgConst.KEY_DATA );
        Object decorators = request.get( FIDOMsgConst.KEY_DECORATOR );
        HashMap decHashMap = null;
        if( decorators instanceof Hashtable )
        {
          Hashtable decHashtable = (Hashtable)decorators;
          decHashMap = new HashMap();
          Enumeration enumeration = decHashtable.keys();
          while( enumeration.hasMoreElements() )
          {
            Object key = enumeration.nextElement();
            Object value = decHashtable.get( key );
            decHashMap.put( key, value );
          }
        }
        else if( decorators instanceof HashMap )
        {
          decHashMap = (HashMap)decorators;
        }
        else
        {
          ServerLog.error( ServerLog.MODULE_COMMAND, "Decorators should be instance of HashMap" );
        }
        if( decHashMap != null )
        {
          DataSetDecorator.decorateDataSet( concreteDataSet, decHashMap, response );
        }
      }
    }
  }
}


