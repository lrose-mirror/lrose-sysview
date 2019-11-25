// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:18 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MonitorDBSetup
//
package edu.ucar.rap.fido.db;

import java.sql.*;
import edu.ucar.rap.util.log.*;

/**
 *  This class implements DBSetup for the MOnitor database.
 */
public class MonitorDBSetup extends edu.ucar.rap.util.db.DBSetup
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


  /**
   *  Create a new MonitorDBSetup instance.
   */
  public MonitorDBSetup()
  {
    this.dbHost = DEFAULT_HOST;
    this.dbName = DEFAULT_DB;
    this.dbUser = DEFAULT_USER;
    this.dbPassword = DEFAULT_PW;
    this.dbDriver = DEFAULT_DRIVER_CLASS;

    loadDriver();
  }

  /**
   *  Create a new MonitorDBSetup instance, using a specified JDBC driver class.
   *
   *  @param driver The database driver class.
   */
  public MonitorDBSetup( String driver )
  {
    this.dbHost = DEFAULT_HOST;
    this.dbName = DEFAULT_DB;
    this.dbUser = DEFAULT_USER;
    this.dbPassword = DEFAULT_PW;
    this.dbDriver = DEFAULT_DRIVER_CLASS;

    dbDriver = driver;
    loadDriver();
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
      Log.getInstance().logItButNotToDB( "MonitorDBSetup - Couldn't load database driver: " + dbDriver, Severity.ERROR, t );
    }
  }

  /**
   *  Set the database host.
   */
  public void setHost( String host )
  {
    dbHost = host;
  }

  /**
   *  Get the database host.
   */
  public String getHost()
  {
    return dbHost;
  }

  /**
   *  Set the database user.
   */
  public void setUser( String user )
  {
    dbUser = user;
  }

  /**
   *  Get the database user.
   */
  public String getUser()
  {
    return dbUser;
  }

  /**
   *  Set the database password.
   */
  public void setPassword( String password )
  {
    dbPassword = password;
  }

  /**
   *  Get the database password.
   */
  public String getPassword()
  {
    return dbPassword;
  }

  /**
   *  Set the database name.
   */
  public void setDatabase( String name )
  {
    dbName = name;
  }

  /**
   *  Get the database name.
   */
  public String getDatabase()
  {
    return dbName;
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
      conn = DriverManager.getConnection( dbConnectString, dbUser, dbPassword );
    }
    catch ( SQLException se )
    {
      Log.getInstance().logItButNotToDB( "Couldn't connect to database: " + dbConnectString, Severity.ERROR, se );
    }
    return conn;
  }
}


