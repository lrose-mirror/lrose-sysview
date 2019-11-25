// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:32 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  TimestampFilePollmeisterTask
//
//  $Id: TimestampFilePollmeisterTask.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.file;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.*;
import java.io.*;

/**
 *  This class checks a timestamp file for new data arrivals.
 */
public class TimestampFilePollmeisterTask extends FilePollMeisterTask
{
  private static final String FILE_SUFFIX = "timestamp";

  String directory;
  String typeString;
  long timestamp = 0;

  public TimestampFilePollmeisterTask( NotificationClient client )
  {
    super( client );
    Msg m = client.getNotificationRequest();
    String dataType = (String)m.get( FIDOMsgConst.KEY_DATA_TYPE );
    FileLocations loc = FileLocations.getInstance();
    this.directory = loc.getLocation( dataType, null );
    if( directory == null )
    {
      ServerLog.error( ServerLog.MODULE_UPDATE, "Couldn't find location for file data: " + dataType );
    }
    Constraints constraints = (Constraints)m.get( FIDOMsgConst.KEY_CONSTRAINTS );
    this.typeString = "final";
    if( constraints != null )
    {
      DataConstraint typeConstraint = constraints.getConstraint( ValueConstraint.class, IConstraintTypeConst.CONSTRAINT_FDDATYPE );
      if( typeConstraint != null )
      {
        this.typeString = (String)((ValueConstraint)typeConstraint).getValue();
      }
    }
    ServerLog.debug( ServerLog.MODULE_UPDATE, "TimestampFilePollmesterTask created for " + dataType + " (" + directory + ", " + typeString + ")" );
  }

  protected boolean lookForNewData(boolean aok)
  {
    ServerLog.debug( ServerLog.MODULE_UPDATE, "Looking for new Rong MM5 data." );
    String tsFile = typeString + "." + FILE_SUFFIX;
    File file = new File( directory, tsFile );
    long ts = file.lastModified();
    if( ts == 0 )
    {
      ServerLog.warning( ServerLog.MODULE_UPDATE, "Couldn't read timestamp file: " + tsFile );
    }
    if( ts > timestamp )
    {
      timestamp = ts;
      ServerLog.debug( ServerLog.MODULE_UPDATE, "New data found for " + getDataType() + " data..." );
      NotificationMgr nm = NotificationMgr.getInstance();
      nm.newData( this );
    }
    return true;
  }
}


