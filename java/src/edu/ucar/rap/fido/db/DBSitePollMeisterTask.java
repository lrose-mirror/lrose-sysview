// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBSitePollMeisterTask
//
//  $Id: DBSitePollMeisterTask.java,v 1.8 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *  This class implements a poll meister task for new
 *  data for a site.  This task will look for new data for
 *  a site, without any constraints.
 */
public class DBSitePollMeisterTask extends DBPollMeisterTask
{
  /** The site. */
  String siteCode;
  /** The timestamp for the last data arrival for the site. */
  CalendarWrapper latestTimestamp;

  /**
   *  Create a new DBSitePollMeisterTask instance.
   *
   * @param client
   */
  public DBSitePollMeisterTask( NotificationClient client )
  {
    super( client );
    Msg m = client.getNotificationRequest();
    siteCode = (String)m.get( FIDOMsgConst.KEY_SITE_UPDATE );
  }

  /**
   *  Look for new data in the site latest data table.
   *
   * @param aok
   * @return
   */
  public boolean lookForNewData( boolean aok )
  {
    ServerLog.verbose( ServerLog.MODULE_UPDATE, "Looking for latest data for: " + siteCode );
    CalendarWrapper cw = DBSiteLatestData.getInstance().getLatestTimestamp( siteCode );
    if( cw != null )
    {
      ServerLog.verbose( ServerLog.MODULE_UPDATE, "Latest data for " + siteCode + " is: " + cw +
                       " (previous latest data was: " + latestTimestamp + ")" );
      //
      //  If the timestamp received from the DBSiteLatestData is new than the lastest known
      //  timestamp, then new data has arrived.
      //
      if( ( latestTimestamp == null ) || ( cw.getTime() > latestTimestamp.getTime() ) )
      {
        latestTimestamp = cw;
        NotificationMgr nm = NotificationMgr.getInstance();
        nm.newData( this );
      }
      aok = true;
    }
    else
    {
      aok = false;
    }
    return aok;
  }
}


