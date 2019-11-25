// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:31:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.db;

import java.io.*;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 * Stores information for a particular Application Error
 *
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: AppError.java,v 1.6 2012/09/25 16:51:57 gaydos Exp $
 */
public class AppError implements java.io.Serializable
{
  private CalendarWrapper datetime;
  private int severity;
  private String primaryInfo;
  private String exceptionInfo;
  private String application;
  private String clientInfo;
  private String hostname;

  public AppError()
  {
  }

  public String toString( )
  {
    return datetime.toString() + " - " + severity + " - " + application + " - " + hostname;
  }

  public void setDatetime( CalendarWrapper newDatetime )
  {
    datetime = newDatetime;
  }

  public edu.ucar.rap.util.time.CalendarWrapper getDatetime()
  {
    return datetime;
  }

  public void setSeverity( int newSeverity )
  {
    severity = newSeverity;
  }

  public int getSeverity()
  {
    return severity;
  }

  public void setPrimaryInfo( String newPrimaryInfo )
  {
    primaryInfo = newPrimaryInfo;
  }

  public String getPrimaryInfo()
  {
    return primaryInfo;
  }

  public void setExceptionInfo( String newExceptionInfo )
  {
    exceptionInfo = newExceptionInfo;
  }

  public String getExceptionInfo()
  {
    return exceptionInfo;
  }

  public void setApplication( String newApplication )
  {
    application = newApplication;
  }

  public String getApplication()
  {
    return application;
  }

  public void setClientInfo( String newClientInfo )
  {
    clientInfo = newClientInfo;
  }

  public String getClientInfo()
  {
    return clientInfo;
  }

  public void setHostname( String newHostname )
  {
    hostname = newHostname;
  }

  public String getHostname()
  {
    return hostname;
  }
}


