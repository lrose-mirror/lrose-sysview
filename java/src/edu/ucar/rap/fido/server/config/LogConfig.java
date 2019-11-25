// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  LogConfig
//
//  $Id: LogConfig.java,v 1.14 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.server.config;

import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.util.log.*;

import edu.ucar.rap.xml.EnvironmentVariables;
import java.util.*;
import org.jdom2.*;

/**
 *  This class configures the log parameters from an XML document.
 */
public class LogConfig extends AbstractServerConfig
{
  private static final String ENV_LOG_DIR = "LOG_DIR";
  private static final String DEFAULT_LOG_DIR = ".";
  private static final String FILENAME_PREFIX = "FIDOServer";

  private static final String LOG_LEVEL_VERBOSE = "VERBOSE";
  private static final String LOG_LEVEL_DEBUG = "DEBUG";
  private static final String LOG_LEVEL_INFO = "INFO";
  private static final String LOG_LEVEL_WARNING = "WARNING";
  private static final String LOG_LEVEL_ERROR = "ERROR";
  private static final String LOG_LEVEL_FATAL = "FATAL";

  private static final String LOG_TO_SCREEN = "SCREEN";
  private static final String LOG_TO_FILE = "FILE";
  private static final String LOG_TO_DB = "DB";

  /**
   *  Create a new LogConfig instance.
   */
  public LogConfig()
  {
    super( XML_ELEMENT_FIDO_LOG );
  }

  /**
   *  Configure the log.
   */
  protected void configure( Element logElement )
  {
    //  Set the log directory and file prefix
    String logDir = EnvironmentVariables.get( ENV_LOG_DIR, DEFAULT_LOG_DIR );
    ServerLog.setFilePath( logDir );
    ServerLog.setFilenamePrefix( FILENAME_PREFIX );

    //  Set the log level, if there is a tag in the configuration document.
    Element logLevelElement = logElement.getChild( XML_ELEMENT_FIDO_LOG_LEVEL );
    if( logLevelElement != null )
    {
      String logLevelString = logLevelElement.getTextNormalize();
      setLogLevel( logLevelString );
    }

    //  Set the lot to destinations.
    List logToElements = logElement.getChildren( XML_ELEMENT_FIDO_LOG_TO );
    if( logToElements.size() > 0 ) {
      //  First set all destinations to false.
      ServerLog.setLogToScreen( false );
      ServerLog.setLogToFile( false );
      ServerLog.setLogToDB( false );

      //  Now set each destination named in the config document.
      Iterator iter = logToElements.iterator();
      while ( iter.hasNext() )
      {
        Element logToElement = (Element)iter.next();
        String logToString = logToElement.getTextNormalize();
        setLogTo( logToString );
      }
    }

    //  Now configure the module debugging.
    List moduleElements = logElement.getChildren( XML_ELEMENT_FIDO_LOG_MODULE );
    Iterator iter = moduleElements.iterator();
    while( iter.hasNext() )
    {
      Element moduleElement = (Element)iter.next();
      String module = moduleElement.getAttributeValue( XML_ATTRIBUTE_FIDO_LOG_MODULE_NAME );
      String modLevel = moduleElement.getAttributeValue( XML_ATTRIBUTE_FIDO_LOG_MODULE_LEVEL );
      int level = getLogLevel( modLevel );
      ServerLog.setLogLevel( module, level );
    }
  }

  /**
   *  Set a log-to destination to true.
   */
  protected void setLogTo( String logToString )
  {
    String uLogToString = logToString.toUpperCase();
    if( uLogToString.equals( LOG_TO_SCREEN ) )
    {
      ServerLog.setLogToScreen( true );
      System.out.println( "Enabling logging to screen." );
    }
    else if( uLogToString.equals( LOG_TO_FILE ) )
    {
      ServerLog.setLogToFile( true );
      System.out.println( "Enabling logging to file." );
    }
    else if( uLogToString.equals( LOG_TO_DB ) )
    {
      ServerLog.setLogToDB( true );
      System.out.println( "Enabling logging to database." );
    }
  }

  /**
   *  Get the severity level for a string.  If the string is not
   *  one of "VERBOSE", "DEBUG", "INFO", "WARNING", "ERROR", or "FATAL",
   *  then this method returns Severity.INFO.
   *
   *  @param levelString The level string.
   */
  protected int getLogLevel( String levelString )
  {
    String uLevelString = levelString.toUpperCase();
    int logLevel = Severity.INFO;
    if( uLevelString.equals( LOG_LEVEL_VERBOSE ) )
    {
      logLevel = Severity.VERBOSE_DEBUG;
    }
    else if( uLevelString.equals( LOG_LEVEL_DEBUG ) )
    {
      logLevel = Severity.DEBUG;
    }
    else if( uLevelString.equals( LOG_LEVEL_INFO ) )
    {
      logLevel = Severity.INFO;
    }
    else if( uLevelString.equals( LOG_LEVEL_WARNING ) )
    {
      logLevel = Severity.WARNING;
    }
    else if( uLevelString.equals( LOG_LEVEL_ERROR ) )
    {
      logLevel = Severity.ERROR;
    }
    else if( uLevelString.equals( LOG_LEVEL_FATAL ) )
    {
      logLevel = Severity.FATAL;
    }
    return logLevel;
  }

  /**
   *  Set the log level for a string.
   */
  protected void setLogLevel( String levelString )
  {
    String uLevelString = levelString.toUpperCase();
    int logLevel = Severity.INFO;
    if( uLevelString.equals( LOG_LEVEL_VERBOSE ) )
    {
      logLevel = Severity.VERBOSE_DEBUG;
    }
    else if( uLevelString.equals( LOG_LEVEL_DEBUG ) )
    {
      logLevel = Severity.DEBUG;
    }
    else if( uLevelString.equals( LOG_LEVEL_INFO ) )
    {
      logLevel = Severity.INFO;
    }
    else if( uLevelString.equals( LOG_LEVEL_WARNING ) )
    {
      logLevel = Severity.WARNING;
    }
    else if( uLevelString.equals( LOG_LEVEL_ERROR ) )
    {
      logLevel = Severity.ERROR;
    }
    else if( uLevelString.equals( LOG_LEVEL_FATAL ) )
    {
      logLevel = Severity.FATAL;
    }
    System.out.println( "Setting log level to " + Severity.asText( logLevel ) );
    ServerLog.setLogLevel( logLevel );
  }

}


