// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  WxdbSetup
//
//  $Id: WxdbSetup.java,v 1.16 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db;

import java.sql.*;
import edu.ucar.rap.util.db.*;
import edu.ucar.rap.util.log.*;

import edu.ucar.rap.xml.EnvironmentVariables;

/**
 *  This class implements DBSetup for the WXDB database.
 */
public class WxdbSetup extends DBSetup implements java.io.Serializable
{
  /** The default JDBC driver is for MySQL. */
  private static final String DEFAULT_DRIVER_CLASS = "org.gjt.mm.mysql.Driver";

  /** The default database host. */
  private static final String DEFAULT_HOST = "localhost";

  /** The default database user.  This user has read only privileges. */
  private static final String DEFAULT_USER = "remote";

  /** The password for the default database user. */
  private static final String DEFAULT_PW = "remote";

  /** The default database name. */
  private static final String DEFAULT_DB = "wxdb_global";

  /**
   *  Create a new WxdbSetup instance.
   */
  public WxdbSetup()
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
   *  Create a new WxdbSetup instance, using a specified JDBC driver class.
   *
   *  @param driver The database driver class.
   */
  public WxdbSetup( String driver )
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
   * Load environment variables
   */
  private void init()
  {
    dbHost = EnvironmentVariables.get( "WXDB_DB_HOST", DEFAULT_HOST );
    dbName = EnvironmentVariables.get( "WXDB_DB_NAME", DEFAULT_DB );
    dbUser = EnvironmentVariables.get( "WXDB_DB_USER", DEFAULT_USER );
    dbPassword = EnvironmentVariables.get( "WXDB_DB_PASSWORD", DEFAULT_PW );
    dbDriver = EnvironmentVariables.get( "WXDB_DB_DRIVER_CLASS", DEFAULT_DRIVER_CLASS );
  }

  /**
   *  Load the database driver.
   */
  private void loadDriver()
  {
    //  Load the driver class
    try
    {
      Class.forName( dbDriver );
    }
    catch ( Throwable t )
    {
      Log.getInstance().logItButNotToDB( "WxdbSetup - Couldn't load database driver: " + dbDriver, Severity.ERROR, t );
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
      conn = DriverManager.getConnection( dbConnectString, dbUser, dbPassword );
    }
    catch ( SQLException se )
    {
      Log.getInstance().logItButNotToDB( "Couldn't connect to database: " + dbConnectString, Severity.ERROR, se );
    }
    return conn;
  }
}


