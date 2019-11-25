// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  NotificationMgr
//
//  $Id: NotificationMgr.java,v 1.21 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import java.util.*;

import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.db.*;
import edu.ucar.rap.fido.file.*;

/**
 *  This class manages the update notification requests.
 */
public class NotificationMgr
{
  /** Database data source. */
  public static final String DATA_SOURCE_DB = "DB";
  /** File data source. */
  public static final String DATA_SOURCE_FILE = "FILE";

  /** The singleton NotificationMgr instance. */
  private static NotificationMgr instance;
  /** map of senders to list of pollmeisters. */
  private HashMap senderToPollMeisterMap = new HashMap();
  /** Map of data types to sources. */
  private static HashMap dataSources = new HashMap();
  /** The poll meister thread. */
  private PollMeisterThread pollMeisterThread;

  /**
   *  Create the singleton instance.
   */
  private NotificationMgr()
  {
    Log.warning( "Old notification manager is being created.  This should not be used anymore.", null );
    try
    {
      //  Start the poll meister thread.
      pollMeisterThread = PollMeisterThread.getInstance();
      Thread t = new Thread( pollMeisterThread );
      t.setName( "PollMeisterThread" );
      t.start();
    }
    catch( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_UPDATE, "Couldn't create poll meister thread.", t );
    }
  }

  /**
   *  Get the singleton instance.
   */
  public static NotificationMgr getInstance()
  {
    if( instance == null )
    {
      instance = new NotificationMgr();
    }
    return instance;
  }

  /**
   *  Register a notification client.
   */
  public void registerClient( NotificationClient client )
  {
    // Create a new poll meister task for the data type.
    IPollMeisterTask task = getPollMeisterTask( client );
    IMsgSender sender = client.getSender();
    ArrayList al = null;
    synchronized( senderToPollMeisterMap )
    {
      al = (ArrayList) senderToPollMeisterMap.get( sender );
      if( al == null )
      {
        al = new ArrayList();
        senderToPollMeisterMap.put( sender, al );
      }
      al.add( task );
    }
    //pollMeisters.add( task );
    pollMeisterThread.addTask( task );
  }

  /**
   *  Create the appropriate poll meister task, depending on the data source.
   */
  private IPollMeisterTask getPollMeisterTask( NotificationClient client )
  {
    String dataType = client.getDataType();
    String source = (String)dataSources.get( dataType );
    if( source == null )
    {
      ServerLog.warning( ServerLog.MODULE_UPDATE, "No data source found for data type: " + dataType, null );
      return null;
    }
    IPollMeisterTask task = null;
    if( client.getNotificationRequest().hasa( FIDOMsgConst.KEY_SITE_UPDATE ) )
    {
      task = new DBSitePollMeisterTask( client );
      ServerLog.debug( ServerLog.MODULE_UPDATE, "Created new DBSitePollMeisterTask for " + dataType + " data." );
    }
    else if( source.equals( DATA_SOURCE_DB ) )
    {
      task = new DBPollMeisterTask( client );
      ServerLog.debug( ServerLog.MODULE_UPDATE, "Created new DBPollMeisterTask for " + dataType + " data." );
    }
    else if( source.equals( DATA_SOURCE_FILE ) )
    {
      //  For now, Rong MM5 data is the only data to use the TimstampFilePollMeisterTask, hopefully someday
      //  all file data will use it.
      if( dataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_VMET_MM5 ) )
      {
        task = new TimestampFilePollmeisterTask( client );
        ServerLog.debug( ServerLog.MODULE_UPDATE, "Created new TimestampFilePollMeisterTask for " + dataType + " data." );
      }
      else
      {
        task = new FilePollMeisterTask( client );
        ServerLog.debug( ServerLog.MODULE_UPDATE, "Created new FilePollMeisterTask for " + dataType + " data." );
      }
    }
    return task;
  }

  /**
   *  Send a message to the client that new data has been found.
   */
  public void newData( IPollMeisterTask task )
  {
    NotificationClient client = task.getClient();

    Msg origRequest = client.getNotificationRequest();
    Msg response = origRequest.createResponse();
    response.put( IMsgConst.KEY_COMMAND, FIDOMsgConst.COMMAND_NEW_DATA_NOTIFICATION );

    /**
     *  Alert updates require the latest data.
     */
    if( origRequest.hasa( FIDOMsgConst.KEY_ALERT_UPDATE ) )
    {
      Msg latestDataRequest = origRequest.createResponse();
      latestDataRequest.put( IMsgConst.KEY_COMMAND, FIDOMsgConst.COMMAND_GET_LATEST_DATA );
      IMsgHandler msgHandler = new MsgHandlerProxy( latestDataRequest );
      Msg latestDataResponse = msgHandler.handleMsg( latestDataRequest );
      DataSet ds = (DataSet)latestDataResponse.get( FIDOMsgConst.KEY_DATA );
      if( ds != null )
      {
        response.put( FIDOMsgConst.KEY_DATA, ds );
      }
    }

    boolean ok = client.sendMsg( response );
    if( ! ok )
    {
      killPollMeisterTask( task ); // Client went bye-bye
    }
  }

  /**
   *  Remove all of the tasks registered by a client.
   */
  public void quit( IMsgSender sender )
  {
    synchronized( senderToPollMeisterMap )
    {
      ArrayList al = (ArrayList) senderToPollMeisterMap.get( sender );
      if( al == null ) return;
      Iterator iter = al.iterator();
      while( iter.hasNext() )
      {
        IPollMeisterTask task = (IPollMeisterTask) iter.next();
        killPollMeisterTask( task );
      }
      senderToPollMeisterMap.remove( sender );
    }
  }

  /**
   *  Remove the task registered by a client with the given message id.
   */
  public void quit( IMsgSender sender, String id )
  {
    synchronized( senderToPollMeisterMap )
    {
      ArrayList deadPolls = new ArrayList();
      ArrayList al = (ArrayList) senderToPollMeisterMap.get( sender );
      if( al == null ) return;
      Iterator iter = al.iterator();
      while( iter.hasNext() )
      {
        IPollMeisterTask task = (IPollMeisterTask) iter.next();
        if( id.equals( task.getId() ) )
        {
          killPollMeisterTask( task );
          deadPolls.add( task );
        }
      }
      for (int i = 0; i < deadPolls.size(); i++)
      {
        IPollMeisterTask task = (IPollMeisterTask)deadPolls.get( i );
        al.remove( task );
      }
    }
  }

  /**
   *  Kill a poll meister task.
   */
  private void killPollMeisterTask( IPollMeisterTask task )
  {
    try
    {
      pollMeisterThread.removeTask( task );
      //pollMeisters.remove( task );
    }
    catch( Throwable ignore ){}
  }

  /**
   *  Clear the data sources.
   */
  public void clearDataSources()
  {
    dataSources.clear();
  }

  /**
   *  Add data source.
   */
  public void addDataSource( String dataType, String dataSource )
  {
    dataSources.put( dataType, dataSource );
  }
}


