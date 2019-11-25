// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:42 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FilePollMeister
//
//  $Id: FilePollMeisterTask.java,v 1.12 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.file;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.retriever.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.fido.data.Constraints;
import edu.ucar.rap.msg.*;

/**
 *  This class implements PollMeisterTask for file sources.  It looks for
 *  new data files arriving in the data directory, and notifies
 *  the NotificationMgr when new data arrives.
 */
public class FilePollMeisterTask extends PollMeisterTask
{
  /**
   *  Message handler for directory list requests.
   */
  private IMsgHandler msgHandler;

  /**
   *  Name of latest data file.
   */
  private String latestFilename;

  /**
   *  Message for DIR_LIST command.
   */
  private Msg dirRequest;

  /**
   *  Create a new FilePollMeisterTask instance.
   */
  public FilePollMeisterTask( NotificationClient client  )
  {
    super( client );

    Msg m = client.getNotificationRequest();

    //  Create the request message.  This will be used for all requests.
    dirRequest = new Msg( "DirRequest", FIDOMsgConst.COMMAND_GET_LATEST_FILENAME );
    String strDirectory = (String)m.get( FIDOMsgConst.KEY_DIR_NAME );
    Object filenameFilter = m.get( FIDOMsgConst.KEY_FILENAME_FILTER );
    String dataType = (String)m.get( FIDOMsgConst.KEY_DATA_TYPE );

    if( dataType != null )
    {
      dirRequest.put( FIDOMsgConst.KEY_DATA_TYPE, dataType );
    }

    if( strDirectory == null )
    {
      //  Get the string from configuration.  The easiest way to do this is to get the constriaints from the
      //  message and use a FileRetriever to get the directory.  If the dataType is null then there is no way
      //  to know which directory to look in.
      if( dataType != null )
      {
        Constraints c = Constraints.getMsgConstraints( m );
        IRetriever retriever = RetrieverFactory.createRetriever( dataType );

        if( retriever != null && retriever instanceof FileRetriever )
        {
          try
          {
            strDirectory = ((FileRetriever)retriever).getDirectory( c );
          }
          catch( Throwable t )
          {
          }
        }
      }
    }

    if( strDirectory != null )
    {
      dirRequest.put( FIDOMsgConst.KEY_DIR_NAME, strDirectory );
    }
    if( filenameFilter != null )
    {
      dirRequest.put( FIDOMsgConst.KEY_FILENAME_FILTER, filenameFilter );
    }

    msgHandler = new MsgHandlerProxy( dirRequest );
  }

  /**
   *  Get the name of the latest data file.
   */
  public String getLatestDataFile()
  {
    return latestFilename;
  }

  /**
   *  Determine if new data has arrived.
   */
  protected boolean lookForNewData( boolean aok )
  {
    Msg response = null;
    try
    {
      ServerLog.debug( ServerLog.MODULE_UPDATE, "Sending GET_LATEST_FILENAME request: " + dirRequest );
      response = msgHandler.handleMsg( dirRequest );
    }
    catch( Throwable t )
    {
      ServerLog.warning( ServerLog.MODULE_UPDATE, "Couldn't handle GET_LATEST_FILENAME request: " + dirRequest, t );
      return false;
    }

    String latest = (String)response.get( FIDOMsgConst.KEY_FILE_NAME );
    if( latest == null )
    {
      //  This may or may not be an error, need to revisit when more data types are added
      ServerLog.debug( ServerLog.MODULE_UPDATE, "No files found for GET_LATEST_FILENAME request: " + dirRequest );
      return false;
    }

    if( ! ( latest.equals( latestFilename ) ) )
    {
      //  New Data...
      latestFilename = latest;
      ServerLog.debug( ServerLog.MODULE_UPDATE, "New file(s) found for " + getDataType() + " data..." );
      NotificationMgr nm = NotificationMgr.getInstance();
      nm.newData( this );
      nm = null;
    }

    return true;
  }

}


