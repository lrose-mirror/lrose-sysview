// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  LogDBSetup
//
package edu.ucar.rap.util.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.util.log.Severity;

/**
 *  This class implements DBSetup for the Monitor (Log) database.
 */
public class LogDBSetup extends DBSetup implements java.io.Serializable
{
  /** The default JDBC driver is for MySQL. */
  private static final String DEFAULT_DRIVER_CLASS = "org.gjt.mm.mysql.Driver";

  /** The default database host. */
  private static final String DEFAULT_HOST = "localhost";

  /** The default database user.  This user has read only privileges. */
  private static final String DEFAULT_USER = "zudnik";

  /** The password for the default database user. */
  private static final String DEFAULT_PW = "zud%nik";

  /** The default database name. */
  private static final String DEFAULT_DB = "monitor";

  private static boolean ableToLoadDriver = true;

  /**
   *  Create a new MonitorDBSetup instance.
   */
  public LogDBSetup()
  {
    this.dbHost = DEFAULT_HOST;
    this.dbName = DEFAULT_DB;
    this.dbUser = DEFAULT_USER;
    this.dbPassword = DEFAULT_PW;
    this.dbDriver = DEFAULT_DRIVER_CLASS;

    init();
    loadDriver();
  }


  /**
   *  Create a new LogDBSetup instance, using a specified JDBC driver class.
   *
   *  @param driver The database driver class.
   */
  public LogDBSetup( String driver )
  {
    this.dbHost = DEFAULT_HOST;
    this.dbName = DEFAULT_DB;
    this.dbUser = DEFAULT_USER;
    this.dbPassword = DEFAULT_PW;
    this.dbDriver = DEFAULT_DRIVER_CLASS;

    init();
    dbDriver = driver;
    loadDriver();
  }


  /**
   *
   * @param key
   * @param def
   * @return
   */
  private String getEnvironmentVariable( String key, String def )
  {
    try
    {
      Class  c = Class.forName( "edu.ucar.rap.xml.EnvironmentVariables" );
      java.lang.reflect.Method m = c.getDeclaredMethod( "get", new Class[] { String.class, String.class } );
      return (String) m.invoke( c, new Object[] { key, def } );
    }
    catch( Throwable ignore )
    {
      // ignore
    }

    return def;
  }


  /**
   * Load environment variables
   */
  private void init()
  {
    dbHost = getEnvironmentVariable( "MONITOR_DB_HOST", DEFAULT_HOST );
    dbName = getEnvironmentVariable( "MONITOR_DB_NAME", DEFAULT_DB );
    dbUser = getEnvironmentVariable( "MONITOR_DB_USER", DEFAULT_USER );
    dbPassword = getEnvironmentVariable( "MONITOR_DB_PASSWORD", DEFAULT_PW );
    dbDriver = getEnvironmentVariable( "MONITOR_DB_DRIVER_CLASS", DEFAULT_DRIVER_CLASS );
  }


  /**
   *  Load the database driver.
   */
  private void loadDriver()
  {
    if( ! ableToLoadDriver )
    {
      return;
    }
    //  Load the driver class
    try
    {
      Class.forName( dbDriver );
    }
    catch ( Throwable t )
    {
      Log.getInstance().logItButNotToDB( "LogDBSetup - Couldn't load database driver: " + dbDriver, Severity.ERROR, t );
      ableToLoadDriver = false;
    }
  }

  /**
   *  Get the connection string.
   */
  public String connectionString()
  {
    return "jdbc:mysql://" + dbHost + "/" + dbName;
  }

  /**
   *  Get a connection to the database.
   */
  public Connection getConnection()
  {
    Connection conn = null;
    String dbConnectString = connectionString();
    try
    {
      loadDriver();
      if( ableToLoadDriver )
      {
        conn = DriverManager.getConnection( dbConnectString, dbUser, dbPassword );
      }
    }
    catch ( SQLException se )
    {
      Log.getInstance().logItButNotToDB( "Couldn't connect to database: " + dbConnectString, Severity.ERROR, se );
    }
    return conn;
  }
}


