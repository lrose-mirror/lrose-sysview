// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//////////////////////////////////////////////////////////////////////////////
// File: javaUtils.log.FileLog.java
// By David Leberknight
// This code may be freely distributed and reused by anyone, anytime.
// Log to a file.

package edu.ucar.rap.util.log;

import edu.ucar.rap.util.time.CalendarWrapper;
import java.io.FileOutputStream;
import java.util.Hashtable;
import java.util.*;


public class FileLog implements ILog
{
  public final static String NEWLINE_SEPARATOR = System.getProperty( "line.separator" );// "\n"; // On windows use "\r\n".
  public final static String FILE_SEPARATOR = System.getProperty( "file.separator" );// "\n"; // On windows use "\r\n".
  private static boolean firstTimeLoggingBogusPathError = false;
  // The file logging system will construct one unique file name, per day.
  // Example: myLog_2001_05_13.log  You supply "myLog" as the name base.
  private static Hashtable fileCalendarWrappersForNameBase = new Hashtable();
  private static Hashtable fileNamesForToday = new Hashtable();
  private static final String sep =
  "- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -";
  private static String defaultLogFileNameBase = "Log";
  private String logFileNameBase = defaultLogFileNameBase;
  private String logFilePath = "./";

  public FileLog() { }

  public void setFileNamePrefix( String prefix )
  {
    logFileNameBase = prefix;
  }

  public void setFilePath( String path )
  {
    if( ( path == null ) || ( path.trim().length() == 0 ))
    {
      logFilePath = "";
      return;
    }
    //String pathSeparator = System.getProperty( "file.separator" );
    char separator = FILE_SEPARATOR.charAt( 0 );
    path = path.replace( '/', separator );
    path = path.replace( '\\', separator );
    if( path.charAt( path.length() -1 ) != separator )
    {
      path = path + separator;
    }
    logFilePath = path;
  }

  public synchronized void logItButNotToDB( String msg, int severity, Throwable t )
  {
    logIt( msg, severity, t );
  }

  public void setAppName( String app )
  {
  }

  public synchronized void logIt( String text, int severity, Throwable t )
  {
//    String message = text;
//
//    if( text == null )
//    {
//      message = "(null text)";
//    }
//
//    if( t != null )
//    {
//      message += " : " + ExceptionToString.toString( t );
//    }

    Hashtable h = new Hashtable();

    h.put(ILog.LOG_SEVERITY,new Integer(severity));
    if( t != null )
    {
      h.put(ILog.LOG_EXCEPTION_INFO,t);
    }
    h.put(ILog.LOG_PRIMARY_INFO,text);

    //logIt( Log.timestamp(), severity, message );
    logIt( h );
  }

  public synchronized void logIt( Hashtable h )
  {
//    Integer sevObject = (Integer) h.get( LOG_SEVERITY );
//    int severity = sevObject.intValue();
//
//    String text = (String)(h.get(LOG_PRIMARY_INFO));
//    Throwable t = (Throwable)(h.get(LOG_EXCEPTION_INFO));
//
//    String message = text;
//
//    if( text == null )
//    {
//      message = "(null text)";
//    }
//
//    if( t != null )
//    {
//      message += " : " + ExceptionToString.toString( t );
//    }

    logIt( Log.timestamp(), h );//severity, message );
  }

  private synchronized String newLine()
  {
    StringBuffer sb = new StringBuffer();
    sb.append( "\r\n" );
    return sb.toString();
  }

  // Format the message by changing new lines
  private synchronized String formatMsg( String msg )
  {
    msg = msg.replace( '\r', ' ' );
    String newString = "";
    String tString = "";
    String rString = msg;
    int i = rString.indexOf( '\n' );
    boolean atLeastOne = false;
    while( i > -1 )
    {
      atLeastOne = true;
      tString += rString.substring( 0, i );
      tString += newLine();
      i++;
      rString = rString.substring( i );
      i = rString.indexOf( '\n' );
    }
    tString += rString;
    if( ! atLeastOne )
    {
      newString = msg;
    }
    else
    {
      newString = tString;
    }
    return newString;
  }

  public synchronized String dateStamp()
  {
    String dateStamp = "";
    CalendarWrapper today = CalendarWrapper.now();
    String yyyy_mm_dd_time = "" + today;
    String yyyy_mm_dd = yyyy_mm_dd_time.substring( 0, 10 );
    dateStamp += yyyy_mm_dd;
    int indexOfComma = dateStamp.indexOf( "," );
    if( indexOfComma != -1 )
    {
      String dateStampSansComma = dateStamp.substring( 0, indexOfComma );
      dateStamp = dateStampSansComma;
    }
    return dateStamp;
  }

  public synchronized String generateUniqueLogFileName( String nameBase )
  {
    String fileName;
    fileName = nameBase + "_" + dateStamp() + ".log";
    fileName = generateFileName( fileName );
    fileName = logFilePath + fileName;
    return fileName;
  }

  protected synchronized String getTodaysLogFileName( String nameBase )
  {
    CalendarWrapper lastCalendarWrapperForThisNameBase =
      (CalendarWrapper) fileCalendarWrappersForNameBase.get( nameBase );
    CalendarWrapper today = CalendarWrapper.now();

    String fileName = defaultLogFileNameBase + ".log";

    if( lastCalendarWrapperForThisNameBase == null )
    {
      fileCalendarWrappersForNameBase.put( nameBase, today );
      fileName = generateUniqueLogFileName( nameBase );
      fileNamesForToday.put( nameBase, fileName );
    }
    else if( ! today.equals( lastCalendarWrapperForThisNameBase ) )
    {
      fileCalendarWrappersForNameBase.remove( nameBase );
      fileNamesForToday.remove( nameBase );
      fileCalendarWrappersForNameBase.put( nameBase, today );
      fileName = generateUniqueLogFileName( nameBase );
      fileNamesForToday.put( nameBase, fileName );
    }
    else
    {
      fileName = (String) fileNamesForToday.get( nameBase );
    }
    return fileName;
  }

  private String generateFileName( String fileName )
  {
   // Change illegal characters (for a file name) to under_scores:
    fileName = fileName.replace( ',', '_' );
    fileName = fileName.replace( '-', '_' );
    fileName = fileName.replace( ':', '_' );
    fileName = fileName.replace( ' ', '_' );
    fileName = fileName.replace( '/', '_' );
    fileName = fileName.replace( '<', '_' );
    fileName = fileName.replace( '>', '_' );
    fileName = fileName.replace( '\\', '_' );
    fileName = fileName.replace( '&', '_' );
    fileName = fileName.replace( '!', '_' );
    fileName = fileName.replace( '@', '_' );
    fileName = fileName.replace( '#', '_' );
    fileName = fileName.replace( '$', '_' );
    fileName = fileName.replace( '%', '_' );
    fileName = fileName.replace( '^', '_' );
    fileName = fileName.replace( '*', '_' );
    fileName = fileName.replace( '(', '_' );
    fileName = fileName.replace( ')', '_' );
    fileName = fileName.replace( '+', '_' );
    fileName = fileName.replace( '=', '_' );
    fileName = fileName.replace( '|', '_' );
    fileName = fileName.replace( '[', '_' );
    fileName = fileName.replace( ']', '_' );
    fileName = fileName.replace( '{', '_' );
    fileName = fileName.replace( '}', '_' );
    fileName = fileName.replace( '~', '_' );
    fileName = fileName.replace( '`', '_' );
    fileName = fileName.replace( '\"', '_' );
    fileName = fileName.replace( '\'', '_' );
    fileName = fileName.replace( ';', '_' );
    fileName = fileName.replace( '?', '_' );
    fileName = fileName.replace( '_', '_' );

    return fileName;
  }


  //protected synchronized void logIt( String timestamp, int sev, String msg )
  protected synchronized void logIt( String timestamp, Hashtable h )
  {
    boolean pathOK = true;
    boolean AOK = true;
    String oldPath = logFilePath;
    String bogusPathErrorInfo = "";
    String msg = "";
    int sev = 0;
    try
    {
      Integer sevObject = (Integer) h.get( LOG_SEVERITY );
      sev = sevObject.intValue();

      //String text = (String)(h.get(LOG_PRIMARY_INFO));
      Throwable t = (Throwable)(h.get(LOG_EXCEPTION_INFO));

      //String msg = "";//text;

      msg = timestamp + " " + Severity.asText( sev );// + " " + formatMsg( msg );

//      if( text == null )
//      {
//        msg = "(null text)";
//      }

      if( t != null )
      {
        msg += " : " + ExceptionToString.toString( t );
      }

      Enumeration msgKeys = h.keys();
      while( msgKeys.hasMoreElements() )
      {
        String key = (String)msgKeys.nextElement();
        // 2 special cases: Severity and Throwable
        if( ! key.equals( ILog.LOG_SEVERITY ) && ! key.equals( ILog.LOG_EXCEPTION_INFO ) )
        {
          msg += " : " + h.get( key ).toString();
        }
      }

      msg = formatMsg( msg );

      String fileName = defaultLogFileNameBase + ".log";
      if( logFileNameBase == null )
      {
        logFileNameBase = "Log";
      }
      fileName = getTodaysLogFileName( logFileNameBase );

//      String logString = timestamp + " " +
//        Severity.asText( sev ) + " " + formatMsg( msg );

      FileOutputStream ostream;
      try
      {
        ostream = new FileOutputStream( fileName, true );
      }
      catch( Throwable t2 )
      {
        pathOK = false;
        setFilePath( "" );
        bogusPathErrorInfo = ExceptionToString.toString( t2 );
        fileName = stripPath( fileName );
        ostream = new FileOutputStream( fileName, true );
      }
      ostream.write( ( new String( msg + NEWLINE_SEPARATOR ) ).getBytes() );
      //ostream.write( ( new String( logString + NEWLINE_SEPARATOR ) ).getBytes() );
      ostream.write( ( sep + NEWLINE_SEPARATOR ).getBytes() );
      ostream.close();
    }
    catch( Throwable t )
    {
      AOK = false;
      System.out.println( sep );
      if( ! pathOK )
      {
        msg +=  " : Already tried setting path to null : ";
      }
      System.out.println( timestamp + " ERROR writing log file: " +
        Severity.asText( sev ) + " : " + msg +
        " : " + ExceptionToString.toString( t ) );
    }
    if( ! pathOK && AOK )
    {
      if( ! firstTimeLoggingBogusPathError )
      {
        // Only log this once, else get it for every log message until path problem fixerd!
        firstTimeLoggingBogusPathError = true;
        Log.error( "Bogus path: " + oldPath + " ... but was able to log by toasting path.", null );
      }
    }
  }

  private String stripPath( String fileName )
  {
    if( fileName.indexOf( FILE_SEPARATOR ) != -1 )
    {
      int index = fileName.lastIndexOf( FILE_SEPARATOR );
      fileName = fileName.substring( index + 1 );
    }
    return fileName;
  }

  public void setLogLevel( int ll )
  {
    // ignore.  Use Log's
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

  public void setLogToMsg( boolean f )
  {
  }

  public void setMsgServletURL( String url )
  {
  }
}


