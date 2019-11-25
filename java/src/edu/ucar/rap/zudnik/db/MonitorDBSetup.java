// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:31:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.db;

import java.sql.*;
import edu.ucar.rap.util.db.*;
import edu.ucar.rap.util.log.*;

import edu.ucar.rap.xml.EnvironmentVariables;
/**
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: MonitorDBSetup.java,v 1.7 2012/09/25 16:51:57 gaydos Exp $
 */
public class MonitorDBSetup extends DBSetup
{
  /**
   * Default constructor
   */
  public MonitorDBSetup()
  {
    this(
        EnvironmentVariables.get( "MONITOR_DB_HOST" ),
        EnvironmentVariables.get( "MONITOR_DB_NAME" ),
        EnvironmentVariables.get( "MONITOR_DB_USER" ),
        EnvironmentVariables.get( "MONITOR_DB_PASSWORD" ),
        EnvironmentVariables.get( "MONITOR_DB_DRIVER_CLASS" )
    );
  }


  /**
   * Constructor with parameters
   *
   * @param dbHost The database host
   * @param dbName The database name
   * @param dbUser Connect to the database as this user
   * @param dbPassword With this password
   * @param dbDriver The database driver classname
   */
  public MonitorDBSetup( String dbHost, String dbName, String dbUser, String dbPassword, String dbDriver )
  {
    this.dbHost     = dbHost;
    this.dbName     = dbName;
    this.dbUser     = dbUser;
    this.dbPassword = dbPassword;
    this.dbDriver   = dbDriver;
  }


  /**
   * Set the driver class
   *
   * @param driverClass
   */
  public void setDatabaseDriver( String driverClass )
  {
    this.dbDriver = driverClass;
  }


  /**
   * Get the connection
   *
   * @return A connection to the monitor database
   */
  public Connection getConnection( )
  {
    try
    {
      Driver     driverObject = (Driver) getClass().forName( dbDriver ).newInstance();
      Connection connection   = null;

      DriverManager.registerDriver( driverObject );
      connection = DriverManager.getConnection( connectionString(), dbUser, dbPassword );

      return connection;
    }
    catch( Throwable t )
    {
      Log.error( "Could not make connection to the monitor database", t );
      return null;
    }
  }


  /**
   * Get the connection string
   *
   * @return The connection string for the monitor database
   */
  public String connectionString()
  {
    return "jdbc:mysql://" + dbHost + "/" + dbName;
  }
}


