// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:6 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  PollMeisterTask
//
//  $Id: PollMeisterTask.java,v 1.10 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.msg.*;

import edu.ucar.rap.msg.*;

/**
 *  This abstract class should be extended for the various
 *  data sources.
 */
public abstract class PollMeisterTask implements IPollMeisterTask
{
  /** The client to notify when new data is found. */
  private NotificationClient client;

  /** The FIDO data type that this task is looking for. */
  private String dataType;

  /**  The message id from the RegisterDataObserver request. */
  private String id;

  /**  The constraints from the request. */
  private Constraints queryConstraints;

  /**  True if no errors on last new data query. */
  private boolean aok = true;

  /**
   *  Create a new PollMeisterTask instance.
   */
  public PollMeisterTask( NotificationClient client  )
  {
    this.client = client;
    Msg request = client.getNotificationRequest();
    dataType = client.getDataType();
    id = (String)request.get( FIDOMsgConst.KEY_ID );
    queryConstraints = Constraints.getMsgConstraints( request );
  }

  /**
   *  Must be implemented by concrete poll meister tasks.
   */
  protected abstract boolean lookForNewData( boolean aok );

  /**
   *  Get the notification client.
   */
  public final NotificationClient getClient()
  {
    return client;
  }

  /**
   *  Get the data type.
   */
  public final String getDataType()
  {
    return dataType;
  }

  /**
   *  Get the message id.
   */
  public final String getId()
  {
    return id;
  }

  /**
   *  Get the data constraints.
   */
  public final Constraints getConstraints()
  {
    return queryConstraints;
  }

  /**
   *  Run the poll meister.
   */
  public void run()
  {
    try
    {
      ServerLog.verbose( ServerLog.MODULE_UPDATE, "Looking for new " + dataType + " data." );
      aok = lookForNewData( aok );
    }
    catch( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_UPDATE, "Unexpected Error", t );
    }
  }
}


