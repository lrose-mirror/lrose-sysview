// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:30:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik;

import edu.ucar.rap.util.db.DBLog;
import edu.ucar.rap.util.db.LogDBSetup;
import java.util.*;
import edu.ucar.rap.zudnik.factory.*;
import edu.ucar.rap.zudnik.monitor.*;
import edu.ucar.rap.zudnik.db.*;

import edu.ucar.rap.util.log.*;
import edu.ucar.rap.xml.EnvironmentVariables;
import edu.ucar.rap.util.io.ArgumentParser;

/**
 *
 *
 * @author David Hahn
 * @date Wed Feb 14 15:47:59 MST 2001
 * @version $Id: Director.java,v 1.37 2012/09/25 16:51:57 gaydos Exp $
 */
public class Director
{
  /**
   * The default time (in seconds) for the RMI connection to "time out"
   */
  public static final int DEFAULT_RMI_TIME_OUT = 30;


  /**
   * The time out we will use
   */
  public static int RMI_TIME_OUT = DEFAULT_RMI_TIME_OUT;


  /**
   * Set this parameter to true to print out debugging information
   */
  protected static boolean DEBUG = true;


  /**
   * Hashtable to store remote object interfaces, remote objects are keyed by hostname
   */
  protected static Hashtable remote = new Hashtable(); // contains MessageHandlingInterface


  /**
   * Pass each monitor to its host to set its internal parameters
   *
   * @param monitors A vector containing the monitors to be checked
   */
  protected static Vector checkMonitors( Vector monitors )
  {
    Vector set = new Vector();

    for( int i = 0; i < monitors.size(); i++ )
    {

      Monitor m   = (Monitor) monitors.elementAt(i);

      m.sendOut();
      set.addElement(m);
    }

    return set;
  }


  /**
   * Search a list of monitors and find a monitors which monitors the same thing described by the monitor parameter
   *
   * @param monitor Search for a monitor checking the exact same things as this monitor
   * @param list A list of monitors
   * @return A monitor from the list which matches the monitor parameter
   */
  protected static Monitor findMonitor( Monitor monitor, Vector list )
  {
    /* check the entire list until a match is found */
    for( int i = 0; i < list.size(); i++ )
    {
      Monitor m = (Monitor) list.elementAt(i);

      /* if the parameter is equal to the monitor in the list, return the monitor in the list */
      if( m.equals(monitor) )
      {
        return m;
      }
    }

    /* the monitor was not found, return null */
    return null;
  }


  /**
   * Call the scrubHistory method with the database
   */
  public static void scrubHistoryTable( String dbConfig )
  {
    MonitorDatabase database = null;

    if( dbConfig == null )
    {
      database = MonitorDatabase.makeMonitorDatabase();
    }
    else
    {
      database = MonitorDatabase.makeMonitorDatabase( dbConfig );
    }

    /* scrub the history table */
    database.scrubHistoryTable();
  }


  /**
   *
   */
  private static void configureLogging()
   {
     String logToScreen = EnvironmentVariables.get("LOG_TO_SCREEN", "true" );
     String logToFile = EnvironmentVariables.get("LOG_TO_FILE", "true" );
     String logToDB = EnvironmentVariables.get("LOG_TO_DB", "true" );
     String logLevel = EnvironmentVariables.get("LOG_LEVEL", "INFO" );

     int severity = Severity.asInt( logLevel );
     Log.getInstance().setLogLevel( severity );

     boolean logToScreenB = true;
     boolean logToFileB = true;
     boolean logToDBB = true;
     try
     {
       logToScreenB =  new Boolean( logToScreen ).booleanValue();
       logToFileB = new Boolean( logToFile ).booleanValue();
       logToDBB = new Boolean( logToDB ).booleanValue();
     }
     catch( Throwable ignore ){}
     Log.getInstance().setLogToScreen( logToScreenB );
     Log.getInstance().setLogToFile( logToFileB );
     Log.getInstance().setAppName( "Zudnik" );
     Log.getInstance().setFileNamePrefix( "Zudnik" );
     Log.getInstance().setFilePath( EnvironmentVariables.get("LOG_DIR", "." ) );
     Log.getInstance().setLogToDB( logToDBB );
     Log.getInstance().setDBLog( new DBLog( new LogDBSetup() ) );
   }


  /**
   * Test the functionality of this class.
   *
   * @param args -db_config=<xml database config file> -factory_config=<xml composite factory config file> -h
   */
  public static void main( String[] args )
  {
    try
    {
      //EnvironmentVariables.setXmlFilePath("/opt/4dwx/xml");
      EnvironmentVariables.init(args);
      ArgumentParser ap = new ArgumentParser( args );
      if( ap.hasOption( "-help" ) || ap.hasOption( "-h" ) || ap.hasOption( "h" ) || ap.hasOption( "help" ))
      {
        System.out.println("Usage: \n   java edu.ucar.rap.zudnik.Director -db_config=<xml database config>");
        System.out.println("                                     -factory_config=<xml factory config>");
        System.out.println("                                     -h  (show this message)");
        System.out.println("                                     -scrub_history (scrub the history table and exit)");
        System.out.println("                                     -concurrentRun=[true/false]");
        System.exit(0);
      }

      /* set logging preferences */
      configureLogging();

      /* check run mode */
      if( ap.hasOption("scrub_history") )
      {
        String dbConfig = ap.getOption("db_config");

        Log.info( "Zudnik called with scrub_history option" );
        scrubHistoryTable( dbConfig );
        System.exit(0);
      }

      /* parse the command line options */
      String dbConfig      = ap.getOption( "db_config" );
      String factoryConfig = ap.getOption( "factory_config" );

      /* set the configuration files */
      if(dbConfig != null) MonitorDatabase.setConfigFile(dbConfig);
      if(factoryConfig != null) CompositeMonitorFactory.setConfigFile(factoryConfig);

      /* create the vendor and get the monitors */
      MonitorFactory factory = new CompositeMonitorFactory( factoryConfig );

      /* check things */
      try
      {
        factory.start();
        factory.join();
      }
      catch( Throwable t )
      {
        Log.error( "Could not run all factory methods", t );
      }

      /* make sure we exit!!! */
      System.exit(0);
    }
    catch(Throwable t)
    {
      Log.error("Error while running Zudnik", t);
    }
  }
}


