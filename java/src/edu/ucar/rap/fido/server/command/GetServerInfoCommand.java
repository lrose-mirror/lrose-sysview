// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  GetServerInfo
//
//  $Id: GetServerInfoCommand.java,v 1.9 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server.command;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.db.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.server.*;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import java.util.*;

/**
 *  This class handles the GetServerInfo command
 */
public class GetServerInfoCommand implements IResponseCommand
{

  /**
   *  Create a GetServerInfo instance.
   */
  public GetServerInfoCommand()
  {
  }

  /**
   *  Handle the commnad.
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    String infoType = (String)request.get( FIDOMsgConst.KEY_SERVER_INFO_TYPE );
    if( infoType == null )
    {
      response.error( "GetServerInfoCommand needs KEY_SERVER_INFO.", null );
      ServerLog.warning( ServerLog.MODULE_COMMAND, "Received message with no KEY_SERVER_INFO." );
    }
    else
    {
      if( infoType.equals( FIDOMsgConst.VALUE_SERVER_INFO_TYPE_CONFIG ) )
      {
        ServerLog.debug( ServerLog.MODULE_COMMAND, "Getting server config info." );
        String strConfig = ServerSettings.getConfiguration();
        response.put( FIDOMsgConst.KEY_SERVER_INFO, strConfig );
      }
      else if( infoType.equals( FIDOMsgConst.VALUE_SERVER_INFO_TYPE_MEMSTATS ) )
      {
        ServerLog.debug( ServerLog.MODULE_COMMAND, "Getting server memory statistics." );

        //  Get the memory statistics
        long heapSize = Runtime.getRuntime().totalMemory();
        long heapMaxSize = Runtime.getRuntime().maxMemory();
        long heapFreeSize = Runtime.getRuntime().freeMemory();

        String strStats = "heap size: " + heapSize + "\nmaximum heap size: "
                           + heapMaxSize + "\nfree memory: " + heapFreeSize;
        response.put( FIDOMsgConst.KEY_SERVER_INFO, strStats );
      }
      else if( infoType.equals( FIDOMsgConst.VALUE_SERVER_INFO_TYPE_THREADSTATS ) )
      {
        ServerLog.debug( ServerLog.MODULE_COMMAND, "Getting thread statistics." );

        Thread thisThread = Thread.currentThread();
        ThreadGroup group = thisThread.getThreadGroup();
        ThreadGroup parentGroup = null;
        try
        {
          while( ( parentGroup = group.getParent() ) != null )
          {
            group = parentGroup;
            ServerLog.debug( ServerLog.MODULE_COMMAND, "Found parent thread group" );
          }
        }
        catch( SecurityException se)
        {
          ServerLog.warning( ServerLog.MODULE_COMMAND, "Can't get parent thread group", se );
        }
        int activeCount = group.activeCount();
        int activeGroupCount = group.activeGroupCount();
        //Thread [] threads = new Thread[ activeCount + 10 ];
        ThreadGroup [] groups = new ThreadGroup[ activeGroupCount +1 ];
        //int numThreads = group.enumerate( threads );
        int numGroups = group.enumerate( groups );
        StringBuffer threadStats = new StringBuffer();
        threadStats.append( "Number of thread groups: " + ( numGroups + 1 ) + "\n" );
        ServerLog.debug( ServerLog.MODULE_COMMAND, "Found " + ( numGroups + 1 ) + " thread groups." );
        for( int i = -1; i < numGroups; i++ )
        {
          ThreadGroup g = null;

          if( i == -1 )
          {
            g = group;
          }
          else
          {
            g = groups[ i ];
          }
          activeCount = g.activeCount();
          ServerLog.debug( ServerLog.MODULE_COMMAND, "Found thread group " + g.getName() + " with " + activeCount + " threads." );
          Thread [] threads = new Thread[ activeCount ];
          int numThreads = g.enumerate( threads, false );
          threadStats.append( "  Thread Group: " + g.getName() + "\n" );
          threadStats.append( "  Number of threads: " + numThreads + "\n" );
          for( int j = 0; j < numThreads; j++ )
          {
            Thread t = threads[ j ];
            threadStats.append( "    Thread: " + t.getName() + "\n" );
            ServerLog.debug( ServerLog.MODULE_COMMAND, "Found thread: " + t );
          }
        }
        response.put( FIDOMsgConst.KEY_SERVER_INFO, threadStats.toString() );
      }
      else if( infoType.equals( FIDOMsgConst.VALUE_SERVER_INFO_TYPE_DATA ) )
      {
        //  Get latest lightning, and number of lightning in last 6 hours
        String [] dataTypes =
        {
          FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING,
          FIDOMsgConst.VALUE_DATA_TYPE_RANGESURFACE,
          FIDOMsgConst.VALUE_DATA_TYPE_SURFACE,
        };

        String infoString = null;

        for( int i = 0; i < dataTypes.length; i++ )
        {
          String dataType = dataTypes[ i ];

          //  Create a message to get the latest data for the data type
          Msg req = new Msg( "GetServerInfoCommand", FIDOMsgConst.COMMAND_GET_LATEST_DATA );
          req.put( FIDOMsgConst.KEY_DATA_TYPE, dataType );
          MsgHandlerProxy mh = new MsgHandlerProxy( req );
          Msg res = mh.handleMsg( req );

          //  Get the latest timestamp
          DataSet ds = (DataSet)res.get( FIDOMsgConst.KEY_DATA );
          Variable var = ds.findVariable( IDBDataConst.DB_TIMESTAMP );
          long [] time = (long [])var.getData();
          CalendarWrapper cw = new CalendarWrapper( time[ 0 ] );

          infoString = "Latest data for " + dataType + ": " + cw;

          //  Create a message to get the last 6 hours of data for the data type
          req = new Msg( "GetServerInfoCommand", FIDOMsgConst.COMMAND_GET_DATA );
          req.put( FIDOMsgConst.KEY_DATA_TYPE, dataType );
          Constraints c = new Constraints();
          AgeConstraint ac = new AgeConstraint( IDBDataConst.DB_TIMESTAMP, Calendar.HOUR, 6 );
          res = mh.handleMsg( req );

          //  Get the count of samples
          ds = (DataSet)res.get( FIDOMsgConst.KEY_DATA );
          var = ds.findVariable( IDBDataConst.DB_TIMESTAMP );
          time = (long [])var.getData();
          int count = time.length;

          infoString = "Number of samples in last 6 hours for " + dataType + ": " + count;
          response.put( FIDOMsgConst.KEY_SERVER_INFO, infoString );
        }
      }
      else
      {
        response.error( "Unrecognized value for KEY_SERVER_INFO (" + infoType + ").", null );
        ServerLog.error( ServerLog.MODULE_COMMAND, "Received message with unrecognized value for KEY_SERVER_INFO ("
                                                   + infoType + ")." );
      }
    }
    return true;
  }
}


