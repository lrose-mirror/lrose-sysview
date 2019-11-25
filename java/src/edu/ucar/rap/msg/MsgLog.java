// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 14:50:34 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg;

import edu.ucar.rap.util.log.*;

import java.util.Hashtable;

public class MsgLog implements ILog
{
  private String urlString = "localhost";

  public MsgLog() { }

  public void setLogToMsg( boolean f )
  {
  }

  public void setMsgServletURL( String url )
  {
    urlString = url;
  }

  public synchronized void logItButNotToDB( String msg, int severity, Throwable t )
  {
    logIt( msg, severity, t );
  }

  public synchronized void logIt( String text, int severity, Throwable t )
  {
    Hashtable h = new Hashtable();

    h.put(ILog.LOG_SEVERITY,new Integer(severity));
    if( t != null )
    {
      h.put(ILog.LOG_EXCEPTION_INFO,t);
    }
    h.put(ILog.LOG_PRIMARY_INFO,text);

    logIt( h );
  }

  public synchronized void logIt( Hashtable h )
  {
    try
    {
      Msg m = new Msg( IdGenerator.getId(), IMsgConst.COMMAND_LOG );
      m.put( IMsgConst.KEY_LOG_INFO, h );
      Msg reply = ServletProxy.sendMsg( m, urlString );
      System.out.println( "MsgLog.logit() - Log Msg sent.  Reply = " + reply );
    }
    catch( Throwable t )
    {
      System.out.println( " ERROR sending log msg: " + h );
    }
  }

  public void setLogLevel( int ll )
  {
    // ignore.  Use Log's
  }

  public void setFilePath( String path )
  {
  }

  public void setFileNamePrefix( String path )
  {
  }

  public void setAppName( String path )
  {
  }

  public void setLogToDB( boolean f )
  {
  }

  public void setLogToFile( boolean f )
  {
  }

  public void setLogToScreen( boolean f )
  {
  }
}


