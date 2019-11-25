// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:31:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.db;

import java.sql.*;
import java.util.*;
import edu.ucar.rap.zudnik.monitor.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.db.*;

import org.jdom2.*;
import org.apache.xerces.parsers.*;
import org.jdom2.input.*;

import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.xml.EnvironmentVariables;

/**
 * This provides an interface to the monitor database.  The monitor database stores
 * the system history, e-mail history, user configured monitors, and a list of users.
 *
 *
 * @author David Hahn
 * @date Thu Feb 22 16:09:47 MST 2001
 * @version $Id: MonitorDatabase.java,v 1.43 2019/08/29 20:20:37 dumont Exp $
 */
public class MonitorDatabase
{
  /**
   * The database host
   */
  protected String host;


  /**
   * The database name
   */
  protected String database;


  /**
   * The database user
   */
  protected String user;


  /**
   * The database user's password
   */
  protected String password;


  /**
   * The DB Setup for the monitor database
   */
  protected DBSetup dbSetup;


  /**
   * Monitor DB Connection
   */
  protected JDBC_Connection monitorDB;

  /**
   * The connection to the database
   */
  protected SQLConnection connect;


  /**
   * Database configuration file
   */
  protected static String configurationFile = "/opt/4dwx/xml/zudnik/ZudnikDatabase.xml";


  /**
   * Map a column number to an item for the user table
   */
  protected int USER_USERNAME = 1;
  protected int USER_EMAIL    = 2;
  protected int USER_PASSWORD = 3;


  /**
   * Map a column number to an item for the user_config table
   */
  protected int USER_CONFIG_USERNAME                     = 1;
  protected int USER_CONFIG_DOMAIN                       = 2;
  protected int USER_CONFIG_APPLICATION                  = 3;
  protected int USER_CONFIG_TOPIC                        = 4;
  protected int USER_CONFIG_YELLOW_THRESHOLD             = 5;
  protected int USER_CONFIG_RED_THRESHOLD                = 6;
  protected int USER_CONFIG_LAST_STATE                   = 7;
  protected int USER_CONFIG_SEND_TRANSITION_TO_RED       = 8;
  protected int USER_CONFIG_SEND_TRANSITION_TO_YELLOW    = 9;
  protected int USER_CONFIG_SEND_TRANSITION_TO_GREEN     = 10;
  protected int USER_CONFIG_SEND_TRANSITION_TO_NO_REPORT = 11;
  protected int USER_CONFIG_SEND_RED                     = 12;
  protected int USER_CONFIG_SEND_YELLOW                  = 13;
  protected int USER_CONFIG_SEND_GREEN                   = 14;
  protected int USER_CONFIG_SEND_NO_REPORT               = 15;
  protected int USER_CONFIG_SEND_FREQUENCY               = 16;


  /**
   * Map a column number to an item for the history table
   */
  protected int HISTORY_DATETIME            = 1;
  protected int HISTORY_MONITOR_TYPE        = 2;
  protected int HISTORY_DOMAIN              = 3;
  protected int HISTORY_APPLICATION         = 4;
  protected int HISTORY_TOPIC               = 5;
  protected int HISTORY_FIREWALL            = 6;
  protected int HISTORY_GATEWAY             = 7;
  protected int HISTORY_HOST                = 8;
  protected int HISTORY_PARENT_DATETIME     = 9;
  protected int HISTORY_PARENT_MONITOR_TYPE = 10;
  protected int HISTORY_PARENT_HOST         = 11;
  protected int HISTORY_PARENT_TARGET       = 12;
  protected int HISTORY_TARGET              = 13;
  protected int HISTORY_VALUE               = 14;
  protected int HISTORY_EXPECTED            = 15;


  /**
   * Map a column number to an item for the e-mail table
   */
  protected int EMAIL_DATETIME    = 1;
  protected int EMAIL_RECIPIENT   = 2;
  protected int EMAIL_DOMAIN      = 3;
  protected int EMAIL_APPLICATION = 4;
  protected int EMAIL_TOPIC       = 5;
  protected int EMAIL_MESSAGE     = 6;


  /**
   * Map a column to an item for the app_error_log table
   */
  protected int APP_ERROR_LOG_DATETIME       = 1;
  protected int APP_ERROR_LOG_SEVERITY       = 2;
  protected int APP_ERROR_LOG_PRIMARY_INFO   = 3;
  protected int APP_ERROR_LOG_EXCEPTION_INFO = 4;
  protected int APP_ERROR_LOG_APPLICATION    = 5;
  protected int APP_ERROR_LOG_CLIENT_INFO    = 6;
  protected int APP_ERROR_LOG_NODE           = 7;


  /**
   * Construct a new interface to a default database instance
   */
  private MonitorDatabase( )
  {
    dbSetup   = new MonitorDBSetup();
    monitorDB = new JDBC_Connection( dbSetup );
  }


  /**
   * Construct a new interface to a database instance
   *
   * @param host Host with the monitor database
   * @param database Databaes name
   * @param username Database user
   * @param password Database password
   */
  public static MonitorDatabase makeMonitorDatabase( String host, String database, String username, String password )
  {
    try
    {
      MonitorDatabase db = new MonitorDatabase();

      db.host = host;
      db.database = database;
      db.user = username;
      db.password = password;

      return db;
    }
    catch( Throwable t )
    {
      Log.error( "Could not make monitor database", t );
      return null;
    }
  }


  /**
   * Construct a new interface to a database instance
   *
   * @param xmlFile The XML file containing the database information
   */
  public static MonitorDatabase makeMonitorDatabase( String xmlFile )
  {
    try
    {
      MonitorDatabase db          = new MonitorDatabase();
      DOMParser       parser      = new DOMParser();
      DOMBuilder      builder     = new DOMBuilder();
      Document        xmlDocument = null;
      List            children    = null;
      Element         e           = null;

      /* read the XML file */
      parser.parse( xmlFile );
      xmlDocument = builder.build( parser.getDocument() );
      children = xmlDocument.getRootElement().getChildren();
      e = (Element) children.get(0); // document should only have one database element

      /* set the database attributes */
      db.host = e.getAttribute("hostname").getValue();
      db.database = e.getAttribute("database").getValue();
      db.user = e.getAttribute("username").getValue();
      db.password = e.getAttribute("password").getValue();

      return db;
    }
    catch( Throwable t )
    {
      Log.error( "Can't make monitor DB", t );
    }
    return null;
  }


  /**
   * Create a monitor database connection with the default configuration file
   *
   * @return A monitor database connection
   */
  public static MonitorDatabase makeMonitorDatabase()
  {
    return makeMonitorDatabase(
      EnvironmentVariables.get("MONITOR_DB_HOST"),
      EnvironmentVariables.get("MONITOR_DB_NAME"),
      EnvironmentVariables.get("MONITOR_DB_USER"),
      EnvironmentVariables.get("MONITOR_DB_PASSWORD") );
  }


  /**
   * Set the default database configuration file
   *
   * @param The full path and file name of the XML config file for the database connection
   */
  public static void setConfigFile(String configFile)
  {
    MonitorDatabase.configurationFile = configFile;
  }


  /**
   * Return the host this database setup is using
   */
  public String getHostName()
  {
    return host;
  }


  /**
   * Change a users database password
   */
  public boolean changeUserPassword( String username, String oldPassword, String newPassword )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );

      if( ! verifyUser( username, oldPassword ) )
      {
        return false;
      }

      PreparedStatement updatePassword = dbConnection.prepareStatement( "UPDATE user SET password=password(?) WHERE username=? AND password=password(?)" );

      updatePassword.setString( 1, newPassword );
      updatePassword.setString( 2, username );
      updatePassword.setString( 3, oldPassword );
      updatePassword.execute();

      return true;
    }
    catch( Throwable t )
    {
      Log.error( "Could not change user password", t );
      return false;
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }

  /**
   * Get all the user config objects from the database
   *
   * @return A vector containing all the UserConfig objects from the user_config table
   */
  public Vector getUserConfig( )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement getUserConfigStatement = dbConnection.prepareStatement("SELECT * FROM user_config");
      ResultSet         results                = getUserConfigStatement.executeQuery();
      Vector            userConfigs            = new Vector();

      while( results.next() )
      {
        UserConfig uc = new UserConfig();

        uc.setUsername( results.getString( USER_CONFIG_USERNAME ) );
        uc.setEmail( getUserEmail( uc.getUsername() ) );
        uc.setDomain( results.getString( USER_CONFIG_DOMAIN ) );
        uc.setApplication( results.getString( USER_CONFIG_APPLICATION ) );
        uc.setTopic( results.getString( USER_CONFIG_TOPIC ) );
        uc.setThresholdYellow( results.getFloat( USER_CONFIG_YELLOW_THRESHOLD ) );
        uc.setThresholdRed( results.getFloat( USER_CONFIG_RED_THRESHOLD ) );
        uc.setLastState( results.getInt( USER_CONFIG_LAST_STATE ) );
        uc.setSendTransitionToRed( (results.getInt( USER_CONFIG_SEND_TRANSITION_TO_RED ) == 1) );
        uc.setSendTransitionToYellow( (results.getInt( USER_CONFIG_SEND_TRANSITION_TO_YELLOW ) == 1) );
        uc.setSendTransitionToGreen( (results.getInt( USER_CONFIG_SEND_TRANSITION_TO_GREEN ) == 1) );
        uc.setSendTransitionToNoReport( (results.getInt( USER_CONFIG_SEND_TRANSITION_TO_NO_REPORT ) == 1) );
        uc.setSendRed( (results.getInt( USER_CONFIG_SEND_RED ) == 1) );
        uc.setSendYellow( (results.getInt( USER_CONFIG_SEND_YELLOW ) == 1) );
        uc.setSendGreen( (results.getInt( USER_CONFIG_SEND_GREEN ) == 1) );
        uc.setSendNoReport( (results.getInt( USER_CONFIG_SEND_NO_REPORT ) == 1) );
        uc.setSendFrequency( results.getInt( USER_CONFIG_SEND_FREQUENCY ) );

        userConfigs.addElement(uc);
      }

      return userConfigs;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get user configurations", t );
      return new Vector();
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Get the user config objects for a given user from the database
   *
   * @return A vector containing all the UserConfig objects from the user_config table limited by username and domain
   */
  public Vector getUserConfig( String username, String domain )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      PreparedStatement getUserConfigStatement = dbConnection.prepareStatement("SELECT * FROM user_config WHERE username =? AND domain =?");
      ResultSet         results                = null;
      Vector            userConfigs            = new Vector();
      getUserConfigStatement.setString(1, username);
      getUserConfigStatement.setString(2, domain);
      results = getUserConfigStatement.executeQuery();

      while( results.next() )
      {
        UserConfig uc = new UserConfig();

        uc.setUsername( results.getString( USER_CONFIG_USERNAME ) );
        uc.setEmail( getUserEmail( uc.getUsername() ) );
        uc.setDomain( results.getString( USER_CONFIG_DOMAIN ) );
        uc.setApplication( results.getString( USER_CONFIG_APPLICATION ) );
        uc.setTopic( results.getString( USER_CONFIG_TOPIC ) );
        uc.setThresholdYellow( results.getFloat( USER_CONFIG_YELLOW_THRESHOLD ) );
        uc.setThresholdRed( results.getFloat( USER_CONFIG_RED_THRESHOLD ) );
        uc.setLastState( results.getInt( USER_CONFIG_LAST_STATE ) );
        uc.setSendTransitionToRed( (results.getInt( USER_CONFIG_SEND_TRANSITION_TO_RED ) == 1) );
        uc.setSendTransitionToYellow( (results.getInt( USER_CONFIG_SEND_TRANSITION_TO_YELLOW ) == 1) );
        uc.setSendTransitionToGreen( (results.getInt( USER_CONFIG_SEND_TRANSITION_TO_GREEN ) == 1) );
        uc.setSendTransitionToNoReport( (results.getInt( USER_CONFIG_SEND_TRANSITION_TO_NO_REPORT ) == 1) );
        uc.setSendRed( (results.getInt( USER_CONFIG_SEND_RED ) == 1) );
        uc.setSendYellow( (results.getInt( USER_CONFIG_SEND_YELLOW ) == 1) );
        uc.setSendGreen( (results.getInt( USER_CONFIG_SEND_GREEN ) == 1) );
        uc.setSendNoReport( (results.getInt( USER_CONFIG_SEND_NO_REPORT ) == 1) );
        uc.setSendFrequency( results.getInt( USER_CONFIG_SEND_FREQUENCY ) );

        userConfigs.addElement(uc);
      }

      return userConfigs;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get user configurations", t );
      return new Vector();
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Add a user to the database
   *
   * @param username The new user's username
   * @param email The new user's email address
   * @param password The new user's password
   * @param userID The new user's user id
   */
  public void addUser( String username, String email, String password )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement addUserStatement = dbConnection.prepareStatement("INSERT INTO user VALUES(?, ?, PASSWORD(?))");

      /* set the parameters */
      addUserStatement.setString(USER_USERNAME, username);
      addUserStatement.setString(USER_EMAIL, email );
      addUserStatement.setString(USER_PASSWORD, password );

      /* execute the statement */
      addUserStatement.execute();
    }
    catch( Throwable t )
    {
      Log.error( "Could not add new user", t );
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Remove a user from the database
   *
   * @param username The username to remove from the database
   */
  public void removeUser( String username )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement removeUserStatement = dbConnection.prepareStatement("DELETE FROM user WHERE username = ?");

      /* set the parameters */
      removeUserStatement.setString(USER_USERNAME, username);

      /* execute the statement */
      removeUserStatement.execute();
    }
    catch( Throwable t )
    {
      Log.error( "Could not remove user", t );
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Verify a username and password pair
   *
   * @param username The username
   * @param password The password of the user
   */
  public boolean verifyUser( String username, String password )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement verifyUserStatement = dbConnection.prepareStatement("SELECT * FROM user WHERE username = ? AND password = PASSWORD(?)");
      ResultSet         results             = null;

      /* set the parameters */
      verifyUserStatement.setString(1, username);
      verifyUserStatement.setString(2, password);

      /* execute the query */
      results = verifyUserStatement.executeQuery();

      /* if there is no next row, the user / password pair were not found */
      return results.next();
    }
    catch( Throwable t )
    {
      Log.error( "Could not verify user", t );
      return false;
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Get a list of users in the database
   *
   * @return A list of users from the database
   */
  public Vector getUsers( )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement getUserStatement = dbConnection.prepareStatement("SELECT * FROM user");
      ResultSet         results          = null;
      Vector            users            = new Vector( );

      /* execute the query */
      results = getUserStatement.executeQuery();

      /* extract all the usernames from the query results */
      while( results.next() )
      {
        users.addElement(results.getString(USER_USERNAME));
      }

      return users;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get list of users", t );
      return new Vector();
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Get a particular users e-mail address
   *
   * @param user The user name for which to retreive the e-mail address
   * @return The e-mail address for the specified user
   */
  public String getUserEmail( String user )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement getUserEmailStatement = dbConnection.prepareStatement("SELECT * FROM user WHERE username = ?");
      ResultSet         results               = null;
      String            email                 = null;

      /* set the statement parameters */
      getUserEmailStatement.setString(USER_USERNAME, user);

      /* execute the query */
      results = getUserEmailStatement.executeQuery();

      /* extract the e-mail address from the query */
      if( results.next() )
      {
        email = results.getString(USER_EMAIL);
      }
      else
      {
        email = "";
      }

      return email;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get e-mail address for user: " + user, t );
      return null;
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Add a monitor to the database
   *
   * @param uc The user configured setting
   */
  public void addUserConfig( UserConfig uc )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement addUserConfigStatement = dbConnection.prepareStatement("INSERT INTO user_config VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");

      addUserConfigStatement.setString( USER_CONFIG_USERNAME, uc.getUsername() );
      addUserConfigStatement.setString( USER_CONFIG_DOMAIN, uc.getDomain() );
      addUserConfigStatement.setString( USER_CONFIG_APPLICATION, uc.getApplication() );
      addUserConfigStatement.setString( USER_CONFIG_TOPIC, uc.getTopic() );
      addUserConfigStatement.setFloat( USER_CONFIG_YELLOW_THRESHOLD, uc.getThresholdYellow() );
      addUserConfigStatement.setFloat( USER_CONFIG_RED_THRESHOLD, uc.getThresholdRed() );
      addUserConfigStatement.setInt( USER_CONFIG_LAST_STATE, Monitor.NO_REPORT );
      addUserConfigStatement.setInt( USER_CONFIG_SEND_TRANSITION_TO_RED, (uc.getSendTransitionToRed()?1:0) );
      addUserConfigStatement.setInt( USER_CONFIG_SEND_TRANSITION_TO_YELLOW, (uc.getSendTransitionToYellow()?1:0) );
      addUserConfigStatement.setInt( USER_CONFIG_SEND_TRANSITION_TO_GREEN, (uc.getSendTransitionToGreen()?1:0) );
      addUserConfigStatement.setInt( USER_CONFIG_SEND_TRANSITION_TO_NO_REPORT, (uc.getSendTransitionToNoReport()?1:0) );
      addUserConfigStatement.setInt( USER_CONFIG_SEND_RED, (uc.getSendRed()?1:0) );
      addUserConfigStatement.setInt( USER_CONFIG_SEND_YELLOW, (uc.getSendYellow()?1:0) );
      addUserConfigStatement.setInt( USER_CONFIG_SEND_GREEN, (uc.getSendGreen()?1:0) );
      addUserConfigStatement.setInt( USER_CONFIG_SEND_NO_REPORT, (uc.getSendNoReport()?1:0) );
      addUserConfigStatement.setInt( USER_CONFIG_SEND_FREQUENCY, ((int)uc.getSendFrequency()) );

      /* execute the insertion */
      addUserConfigStatement.execute();
    }
    catch( Throwable t )
    {
      Log.error( "Could not add new user configuration", t );
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Get the most recent timestamp matching the description
   *
   * @param domain The domain of the monitor
   * @param application The application of the monitor
   * @param topic The topic of the monitor
   */
  public Calendar getLastEntryTime( String domain, String application, String topic )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement dateStatement  = dbConnection.prepareStatement("SELECT max(dt) FROM history WHERE domain=? AND application=? AND topic=?");
      ResultSet         dateResults    = null;
      Timestamp         timestamp      = null;
      Calendar 	  calendar	 = null;

      /* set the parameters */
      dateStatement.setString(1, domain);
      dateStatement.setString(2, application);
      dateStatement.setString(3, topic);

      /* execute the date query */
      dateResults = dateStatement.executeQuery();

      /* get the time stamp */
      if( dateResults.next() )
      {
        timestamp = dateResults.getTimestamp(1);
      }
      else
      {
        return null;
      }

      if( timestamp != null )
      {
        calendar = Calendar.getInstance(TimeZone.getTimeZone("GMT"), Locale.US);
        calendar.setTime(timestamp);
      }

      return calendar;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get last entry time", t );
      return null;
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Get the most recent entry matching the description
   *
   * @param domain The domain of the monitor
   * @param application The application of the monitor
   * @param topic The topic of the monitor
   * @return A vector of monitors
   */
  public Vector getLastEntry( String domain, String application, String topic )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement dateStatement  = dbConnection.prepareStatement("SELECT max(dt) FROM history WHERE domain=? AND application=? AND topic=?");
      PreparedStatement entryStatement = dbConnection.prepareStatement("SELECT * FROM history WHERE domain=? AND application=? AND topic=? AND dt > ?");
      ResultSet         dateResults    = null;
      ResultSet         entryResults   = null;
      Timestamp         timestamp      = null;
      Vector		  monitors       = new Vector();

      /* set the parameters */
      dateStatement.setString(1, domain);
      dateStatement.setString(2, application);
      dateStatement.setString(3, topic);

      /* execute the date query */
      dateResults = dateStatement.executeQuery();

      /* get the time stamp */
      if( dateResults.next() )
        timestamp = dateResults.getTimestamp(1);
      else
        return new Vector();

      /* if the timestamp is null, return an empty vector */
      if( timestamp == null )
        return new Vector();

      /* set the time stamp back 300 seconds */
      timestamp.setTime( timestamp.getTime() - 300000 );

      /* set the parameters */
      entryStatement.setString(1, domain);
      entryStatement.setString(2, application);
      entryStatement.setString(3, topic);
      entryStatement.setTimestamp(4, timestamp);

      /* execute the entry query */
      entryResults = entryStatement.executeQuery();

      /* get the historical monitor */
      while( entryResults.next() )
      {
        Monitor monitor = createMonitor( entryResults.getString(HISTORY_MONITOR_TYPE), entryResults.getString(HISTORY_TARGET) );

        monitor.setTimestamp( entryResults.getTimestamp(HISTORY_DATETIME) );
        monitor.setDomain( entryResults.getString(HISTORY_DOMAIN) );
        monitor.setApplication( entryResults.getString(HISTORY_APPLICATION) );
        monitor.setTopic( entryResults.getString(HISTORY_TOPIC) );
        monitor.setFirewall( entryResults.getString(HISTORY_FIREWALL) );
        monitor.setGateway( entryResults.getString(HISTORY_GATEWAY) );
        monitor.setHost( entryResults.getString(HISTORY_HOST) );
        monitor.setTarget( entryResults.getString(HISTORY_TARGET) );
        monitor.setValue( entryResults.getObject(HISTORY_VALUE) );
        monitor.setExpectedValue( entryResults.getObject(HISTORY_EXPECTED) );

        /* if this is a composite monitor, get all of the children monitors */
        if( monitor instanceof CompositeMonitor )
        {
          ((CompositeMonitor) monitor).addMonitors( getLastEntry( entryResults.getTimestamp( HISTORY_DATETIME ),
                                                                  entryResults.getString( HISTORY_MONITOR_TYPE ),
                                                                  entryResults.getString( HISTORY_HOST ),
                                                                  entryResults.getString( HISTORY_TARGET ) ) );
        }

        monitors.addElement(monitor);
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get last entries", t );
      return new Vector();
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Get the most recent entry matching the description
   *
   * @param domain The domain of the monitor
   * @param application The application of the monitor
   * @param topic The topic of the monitor
   * @return A vector of monitors
   */
  public Vector getLastEntry( Timestamp parentDatetime, String parentMonitorType, String parentHost, String parentTarget )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement dateStatement  = dbConnection.prepareStatement("SELECT max(dt) FROM history WHERE parent_dt=? AND parent_monitor_type=? AND parent_host=? AND parent_target=?");
      PreparedStatement entryStatement = dbConnection.prepareStatement("SELECT * FROM history WHERE parent_dt=? AND parent_monitor_type=? AND parent_host=? AND parent_target=?");
      ResultSet         dateResults    = null;
      ResultSet         entryResults   = null;
      Timestamp         timestamp      = null;
      Vector		  monitors       = new Vector();

      /* set the parameters */
      dateStatement.setTimestamp( 1, parentDatetime );
      dateStatement.setString( 2, parentMonitorType );
      dateStatement.setString( 3, parentHost );
      dateStatement.setString( 4, parentTarget );

      /* execute the date query */
      dateResults = dateStatement.executeQuery();

      /* get the time stamp */
      if( dateResults.next() )
      {
        timestamp = dateResults.getTimestamp(1);
      }
      else
      {
        return new Vector();
      }

      /* if the timestamp is null, return an empty vector */
      if( timestamp == null )
        return new Vector();

      /* set the time stamp back 300 seconds */
      timestamp.setTime( timestamp.getTime() - 300000 );

      /* set the parameters */
      entryStatement.setTimestamp( 1, parentDatetime );
      entryStatement.setString( 2, parentMonitorType );
      entryStatement.setString( 3, parentHost );
      entryStatement.setString( 4, parentTarget );

      /* execute the entry query */
      entryResults = entryStatement.executeQuery();

      /* get the historical monitor */
      while( entryResults.next() )
      {
        Monitor monitor = createMonitor( entryResults.getString(HISTORY_MONITOR_TYPE), entryResults.getString(HISTORY_TARGET) );

        monitor.setTimestamp(entryResults.getTimestamp(HISTORY_DATETIME));
        monitor.setDomain(entryResults.getString(HISTORY_DOMAIN));
        monitor.setApplication(entryResults.getString(HISTORY_APPLICATION));
        monitor.setTopic(entryResults.getString(HISTORY_TOPIC));
        monitor.setFirewall(entryResults.getString(HISTORY_FIREWALL));
        monitor.setGateway(entryResults.getString(HISTORY_GATEWAY));
        monitor.setHost(entryResults.getString(HISTORY_HOST));
        monitor.setTarget(entryResults.getString(HISTORY_TARGET));
        monitor.setValue(entryResults.getObject(HISTORY_VALUE));
        monitor.setExpectedValue(entryResults.getObject(HISTORY_EXPECTED));

        monitors.addElement(monitor);
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get last entries", t );
      return new Vector();
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Write a monitor object into the database to keep track of the history of the system
   *
   * @param monitor The monitor to write into the database
   */
  public void saveHistory( Monitor m, Monitor parent )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement historyStatement   = dbConnection.prepareStatement("INSERT INTO history VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
      PreparedStatement archiveStatement   = dbConnection.prepareStatement("INSERT INTO history_archive VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
      CalendarWrapper   cal                = m.getTimestamp();
      Timestamp         date               = new Timestamp(0);
      String		        domain	           = m.getDomain();
      String		        application        = m.getApplication();
      String		        topic              = m.getTopic();
      String            firewall	         = m.getFirewall();
      String            gateway            = m.getGateway();
      String            host               = m.getHost();
      String            target             = m.getTarget();
      Object            expected           = m.getExpectedValue();
      Object		        value	      	     = m.getValue();
      String            monitorType        = m.getClass().getName();
      CalendarWrapper   parentCalendar     = (parent == null ? null : parent.getTimestamp());
      Timestamp         parentDatetime     = (parent == null ? null : parentCalendar.getTimestamp());
      String            parentMonitorType  = (parent == null ? null : parent.getClass().getName());
      String            parentHost         = (parent == null ? null : parent.getHost());
      String            parentTarget       = (parent == null ? null : parent.getTarget());

      /* make sure that some values are not null */
      if( gateway == null ) gateway = "";
      if( firewall == null ) firewall = "";
      if( value == null ) value = "";

      /* make sure that there are no future dates saved in the database */
      if( (cal != null) && (cal.getTime() > ( CalendarWrapper.now().getTime() ) ) )
      {
        cal = CalendarWrapper.now();
      }

      /* set the current time */
      if( cal == null )
      {
        date = CalendarWrapper.now().getTimestamp();
      }
      else
      {
        date = cal.getTimestamp();
      }

      /* set the parameters */
      historyStatement.setTimestamp(HISTORY_DATETIME, date);
      historyStatement.setString(HISTORY_MONITOR_TYPE, monitorType);
      historyStatement.setString(HISTORY_DOMAIN, domain);
      historyStatement.setString(HISTORY_APPLICATION, application);
      historyStatement.setString(HISTORY_TOPIC, topic);
      historyStatement.setString(HISTORY_FIREWALL, firewall);
      historyStatement.setString(HISTORY_GATEWAY, gateway);
      historyStatement.setString(HISTORY_HOST, host);
      historyStatement.setString(HISTORY_TARGET, target);
      historyStatement.setTimestamp(HISTORY_PARENT_DATETIME, parentDatetime );
      historyStatement.setString(HISTORY_PARENT_MONITOR_TYPE, parentMonitorType );
      historyStatement.setString(HISTORY_PARENT_HOST, parentHost );
      historyStatement.setString(HISTORY_PARENT_TARGET, parentTarget );
      historyStatement.setObject(HISTORY_VALUE, value);
      historyStatement.setObject(HISTORY_EXPECTED, expected);
      archiveStatement.setTimestamp(HISTORY_DATETIME, date);
      archiveStatement.setString(HISTORY_MONITOR_TYPE, monitorType);
      archiveStatement.setString(HISTORY_DOMAIN, domain);
      archiveStatement.setString(HISTORY_APPLICATION, application);
      archiveStatement.setString(HISTORY_TOPIC, topic);
      archiveStatement.setString(HISTORY_FIREWALL, firewall);
      archiveStatement.setString(HISTORY_GATEWAY, gateway);
      archiveStatement.setString(HISTORY_HOST, host);
      archiveStatement.setTimestamp(HISTORY_PARENT_DATETIME, parentDatetime );
      archiveStatement.setString(HISTORY_PARENT_MONITOR_TYPE, parentMonitorType );
      archiveStatement.setString(HISTORY_PARENT_HOST, parentHost );
      archiveStatement.setString(HISTORY_PARENT_TARGET, parentTarget );
      archiveStatement.setString(HISTORY_TARGET, target);
      archiveStatement.setObject(HISTORY_VALUE, value);
      archiveStatement.setObject(HISTORY_EXPECTED, expected);

      /* try to catch an exception on the insertion */
      try
      {
        /* execute the insertion */
        historyStatement.execute();
        archiveStatement.execute();
      }
      catch( SQLException sqlx )
      {
        Log.error( "Could not insert row into history table", sqlx );
      }

      /* if this is a composite monitor, save all of its children */
      if( m instanceof CompositeMonitor )
      {
        Vector children = ((CompositeMonitor) m).getCollection();

        if( children != null )
        {
          for( int i = 0; i < children.size(); i++ )
          {
            saveHistory( (Monitor) children.elementAt(i), m );
          }
        }
        else
        {
          Log.info( "CompositeMonitor has no children: " + m.getDomain() + " - " + m.getApplication() + " - " + m.getTopic() + " - " + m.getHost() );
        }
      }
    }
    catch( Throwable t )
    {
      Log.error( "Could not save history", t );
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Write an e-mail message to the database including the recipient
   *
   * @param recipient The recipient of the message
   * @param domain The domain of the application
   * @param application The application being monitored
   * @param topic The topic of the application
   * @param message The message being sent
   */
  public void saveEmail( String recipient, String domain, String application, String topic, String message)
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement emailStatement = dbConnection.prepareStatement("INSERT INTO email VALUES(?, ?, ?, ?, ?, ?)" );
      Timestamp         date           = new Timestamp(0);
      Calendar          currentTime    = Calendar.getInstance(TimeZone.getTimeZone("GMT"), Locale.US);

      /* get the current time */
      date.setTime(currentTime.getTime().getTime());

      /* set the parameters */
      emailStatement.setTimestamp(1, date);
      emailStatement.setString(2, recipient);
      emailStatement.setString(3, domain);
      emailStatement.setString(4, application);
      emailStatement.setString(5, topic);
      emailStatement.setObject(6, message);

      /* execute the insertion */
      emailStatement.execute();
    }
    catch( Throwable t )
    {
      Log.error( "Could not save e-mail message", t );
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Create a monitor from the parameters
   *
   * @param monitorType The type of monitor (disk/file_date/file_size/load/...)
   * @param target The target to monitor
   * @return A monitor described by the current row of the result set
   */
  protected Monitor createMonitor( String monitorType, String target )
  {
    Monitor monitor     = null;

    /* create a monitor of the correct type */
    try
    {
      Class className = Class.forName(monitorType);

      monitor = (Monitor) className.newInstance( );
      monitor.setTarget( target );
    }
    catch( ClassNotFoundException CNFx )
    {
      Log.error( "Could not load monitor class", CNFx );
    }
    catch( InstantiationException Ix )
    {
      Log.error( "Instantiation Exception: ", Ix );
    }
    catch( IllegalAccessException IAx )
    {
      Log.error( "Illegal Access: ", IAx );
    }
    catch( Throwable t )
    {
      Log.error( "Could not create monitor", t );
    }

    return monitor;
  }


  /**
   * Get the time that the last message described by this monitor was sent
   *
   * @param monitor The monitor describing the message
   */
  public CalendarWrapper getLastMessageTime( UserConfig config )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement statement   = dbConnection.prepareStatement("SELECT max(dt) FROM email WHERE recipient = ? AND domain = ? AND application = ? AND topic = ?");
      ResultSet         results     = null;
      CalendarWrapper   calendar    = null;

      /* set the parameters */
      statement.setString( 1, config.getEmail() );
      statement.setString( 2, config.getDomain() );
      statement.setString( 3, config.getApplication() );
      statement.setString( 4, config.getTopic() );

      /* execute the query */
      results = statement.executeQuery();

      /* if there were no results, return a really old timestamp */
      if( results == null )
      {
        return new CalendarWrapper( 0 );
      }

      /* check the results */
      if( results.next() )
      {
        Timestamp ts = results.getTimestamp(1);

        if( ts != null )
        {
          calendar = new CalendarWrapper( ts.getTime() / 1000 );

          return calendar;
        }
      }

      /* if there were no results, return a really old timestamp */
      calendar = new CalendarWrapper( 0 );

      return calendar;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get last message time", t );
      return null;
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Update the send_red column of a row with a specific topic
   *
   * @param topic The topic to update
   * @param user The user to update the information for
   * @param send A boolean to indicate whether or not the message should be sent
   */
  public void updateSend( String topic, String user, boolean send )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement updateStatement = dbConnection.prepareStatement("UPDATE user_config SET send_red = " + (send?"1":"0") + " WHERE topic = ? AND username = ?");

      /* set the parameters */
      updateStatement.setString(1, topic);
      updateStatement.setString(2, user);

      /* execute the statement */
      updateStatement.execute();
    }
    catch( Throwable t )
    {
      Log.error( "Could not update send", t );
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Update the red_threshold column of a row with a specific topic
   *
   * @param topic The topic to update
   * @param user  The user to update the information for
   * @param monitorType Update rows only with this type of monitor
   * @param threshold The red threshold of this topic
   */
  public void updateThreshold( String topic, String user, String monitorType, float threshold )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement updateStatement = dbConnection.prepareStatement("UPDATE user_config SET red_threshold = ? WHERE TOPIC = ? AND username = ? AND monitor_type = ?");

      /* set the parameters */
      updateStatement.setFloat(1, threshold);
      updateStatement.setString(2, topic);
      updateStatement.setString(3, user);
      updateStatement.setString(4, monitorType);

      /* execute the statement */
      updateStatement.execute();
    }
    catch( Throwable t )
    {
      Log.error( "Could not update threshold", t );
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Update the red_threhold column of a row with a specific topic and hostname
   *
   * @param topic The topic to update
   * @param user  The user to update the information for
   * @param hostname Update rows only with this hostname
   * @param monitorType Update rows only with this type of monitor
   * @param threshold The red threshold of this topic
   */
  public void updateThreshold( String topic, String user, String hostname, String monitorType, float threshold )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement updateStatement = dbConnection.prepareStatement("UPDATE user_config SET red_threshold = ? WHERE TOPIC = ? AND username = ? AND monitor_type = ? AND hostname like ?");

      /* set the parameters */
      updateStatement.setFloat(1, threshold);
      updateStatement.setString(2, topic);
      updateStatement.setString(3, user);
      updateStatement.setString(4, monitorType);
      updateStatement.setString(5, hostname + "%");

      /* execute the statement */
      updateStatement.execute();
    }
    catch( Throwable t )
    {
      Log.error( "Could not update threshold", t );
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Get a list of comma separated e-mail addresses that subscribe to this domain, application, and topic
   *
   * @param domain The domain of the monitor
   * @param application The application of the monitor
   * @param topic The topic of the monitor
   * @return A comma separated list of e-mail addresses that subscribe to the domain, application, and topic
   */
  public String getSubscriberList( String domain, String application, String topic )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement usernameStatement = dbConnection.prepareStatement("SELECT username FROM user_config WHERE domain = ? AND application = ? AND topic = ?");
      PreparedStatement emailStatement    = dbConnection.prepareStatement("SELECT email FROM user WHERE username = ?");
      Vector usernameList                 = new Vector();
      Vector emailList                    = new Vector();
      ResultSet usernameResults           = null;
      ResultSet emailResults              = null;

      /* perform the username query */
      usernameStatement.setString(1, domain);
      usernameStatement.setString(2, application);
      usernameStatement.setString(3, topic);
      usernameResults = usernameStatement.executeQuery();

      /* add the results to a list */
      while(usernameResults.next())
      {
        usernameList.addElement(usernameResults.getString(1));
      }

      /* perform the email queries */
      for(int i=0; i < usernameList.size(); i++)
      {
        String username = (String) usernameList.elementAt(i);

        emailStatement.setString(1, username);
        emailResults = emailStatement.executeQuery();

        while(emailResults.next())
        {
          emailList.addElement(emailResults.getString(1));
        }
      }

      /* turn the list of e-mail addresses into a String */
      String list = "";
      for(int i=0; i < emailList.size(); i++)
      {
        list += (String) emailList.elementAt(i);

        /* include a comma, if this is not the last entry */
        if( i < emailList.size() - 1 ) list += ", ";
      }

      return list;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get subscriber list", t );
      return null;
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Get all the application errors since the last time it was checked (the last time checked is stored in
   * the database table, misc_information, in the column, last_datetime_app_error_log_checked.
   *
   * @return A Vector of AppError objects that are new since the last time they were checked
   */
  public Vector getAppErrors( )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement  getMinDtStatement    = dbConnection.prepareStatement( "SELECT last_datetime_app_error_log_checked FROM misc_information" );
      PreparedStatement  getAppErrorStatement = dbConnection.prepareStatement( "SELECT * FROM app_error_log WHERE dt > ? AND dt <= ?" );
      PreparedStatement  updateDtStatement    = dbConnection.prepareStatement( "UPDATE misc_information SET last_datetime_app_error_log_checked = ?" );
      ResultSet          minDtResults         = null;
      ResultSet          appErrorResults      = null;
      java.sql.Timestamp minDt                = null;
      java.sql.Timestamp maxDt                = new java.sql.Timestamp( new java.util.Date().getTime() );
      Vector             appErrors            = new Vector();

      /* get the minDt value from the database */
      minDtResults = getMinDtStatement.executeQuery();
      if( minDtResults.next() )
      {
        minDt = minDtResults.getTimestamp( 1 );
      }

      /* get the app errors since the last time checked */
      getAppErrorStatement.setTimestamp( 1, minDt );
      getAppErrorStatement.setTimestamp( 2, maxDt );
      appErrorResults = getAppErrorStatement.executeQuery();
      while( appErrorResults.next() )
      {
        AppError ae = new AppError();

        ae.setDatetime( new CalendarWrapper( appErrorResults.getTimestamp( APP_ERROR_LOG_DATETIME ) ) );
        ae.setSeverity( appErrorResults.getInt( APP_ERROR_LOG_SEVERITY ) );
        ae.setPrimaryInfo( appErrorResults.getString( APP_ERROR_LOG_PRIMARY_INFO ) );
        ae.setExceptionInfo( appErrorResults.getString( APP_ERROR_LOG_EXCEPTION_INFO ) );
        ae.setApplication( appErrorResults.getString( APP_ERROR_LOG_APPLICATION ) );
        ae.setClientInfo( appErrorResults.getString( APP_ERROR_LOG_CLIENT_INFO ) );
        ae.setHostname( appErrorResults.getString( APP_ERROR_LOG_NODE ) );

        appErrors.addElement( ae );
      }

      /* update the last date/time checked */
      updateDtStatement.setTimestamp( 1, maxDt );
      updateDtStatement.executeQuery();
      return appErrors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get application errors", t );
      return new Vector();
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Returns a list of distinct domains
   *
   * @return A Vector of String objects which are distinct domains
   */
  public Vector getDistinctDomains()
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      CalendarWrapper   now             = CalendarWrapper.now();
      PreparedStatement domainStatement = dbConnection.prepareStatement("SELECT DISTINCT(domain) FROM history WHERE dt > ?");
      ResultSet         results         = null;
      Vector            domains         = new Vector();

      now.add(Calendar.HOUR, -3);
      domainStatement.setTimestamp( 1, now.getTimestamp() );
      results = domainStatement.executeQuery();

      while(results.next())
      {
        domains.addElement(results.getString(1));
      }

      return domains;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get distinct domains", t );
      return new Vector();
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Returns a list of distinct applications for a domain
   *
   * @param domain The domain value
   * @return A Vector of String objects which are application titles under the domain
   */
  public Vector getDistinctApplications(String domain)
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      CalendarWrapper   now                  = CalendarWrapper.now();
      PreparedStatement applicationStatement = dbConnection.prepareStatement("SELECT DISTINCT(application) FROM history WHERE domain = ? AND dt > ?");
      ResultSet         results              = null;
      Vector            applications         = new Vector();

      now.add( Calendar.HOUR, -3 );
      applicationStatement.setString( 1, domain );
      applicationStatement.setTimestamp( 2, now.getTimestamp() );
      results = applicationStatement.executeQuery();

      while(results.next())
      {
        applications.addElement(results.getString(1));
      }

      return applications;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get distinct applications", t );
      return new Vector();
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Returns a list of distinct topics for a domain and application
   *
   * @param domain The domain value
   * @param application The application value
   * @return A vector of String objects which are topics for a give domain and application
   */
  public Vector getDistinctTopics(String domain, String application)
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      CalendarWrapper   now            = CalendarWrapper.now();
      PreparedStatement topicStatement = dbConnection.prepareStatement("SELECT DISTINCT(topic) FROM history WHERE domain = ? AND application = ? AND dt > ?");
      ResultSet         results        = null;
      Vector            topics         = new Vector();

      now.add( Calendar.HOUR, -3 );
      topicStatement.setString( 1, domain );
      topicStatement.setString( 2, application );
      topicStatement.setTimestamp( 3, now.getTimestamp() );
      results = topicStatement.executeQuery();

      while( results.next() )
      {
        topics.addElement( results.getString( 1 ) );
      }

      return topics;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get distinct topics", t );
      return new Vector();
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Delete entries in the history table that are older than 24 hours
   */
  public void scrubHistoryTable( )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement scrubStatement    = dbConnection.prepareStatement("DELETE FROM history WHERE dt < SUBDATE( now(), INTERVAL 24 HOUR ) OR dt > now()");
      PreparedStatement optimizeStatement = dbConnection.prepareStatement("OPTIMIZE TABLE history");

      scrubStatement.execute();
      optimizeStatement.execute();
    }
    catch( SQLException sqlx )
    {
      Log.error( "Could not scrub history table", sqlx );
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Update the last state in the user config table
   *
   * @param userConfig The user config entry to update
   */
  public void updateLastState( UserConfig userConfig )
  {
    if( userConfig.getState() == 0 ) return;

    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement updateStatement = dbConnection.prepareStatement("UPDATE user_config SET last_state=? WHERE username=? AND domain=? AND application=? AND topic=?");

      updateStatement.setInt( 1, userConfig.getState() );
      updateStatement.setString( 2, userConfig.getUsername() );
      updateStatement.setString( 3, userConfig.getDomain() );
      updateStatement.setString( 4, userConfig.getApplication() );
      updateStatement.setString( 5, userConfig.getTopic() );

      updateStatement.execute();
    }
    catch( Throwable t )
    {
      Log.error( "Could not update last state in user_config table", t );
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Update the user config
   */
  public void updateUserConfig( UserConfig uc )
  {
    JDBC_Connection dbConnection = null;

    try
    {
      dbConnection = new JDBC_Connection( dbSetup );
      PreparedStatement updateStatement = dbConnection.prepareStatement( "UPDATE user_config SET red_threshold=?, yellow_threshold=?, send_transition_to_red=?, send_transition_to_yellow=?, send_transition_to_green=?, send_transition_to_no_report=? WHERE username=? AND domain=? AND application=? AND topic=?" );
      String username = uc.getUsername();
      String domain = uc.getDomain();
      String application = uc.getApplication();
      String topic = uc.getTopic();

      updateStatement.setFloat( 1, uc.getThresholdRed() );
      updateStatement.setFloat( 2, uc.getThresholdYellow() );
      updateStatement.setInt( 3, uc.getSendTransitionToRed() ? 1 : 0 );
      updateStatement.setInt( 4, uc.getSendTransitionToYellow() ? 1 : 0 );
      updateStatement.setInt( 5, uc.getSendTransitionToGreen() ? 1 : 0 );
      updateStatement.setInt( 6, uc.getSendTransitionToNoReport() ? 1 : 0 );
      updateStatement.setString( 7, username );
      updateStatement.setString( 8, domain );
      updateStatement.setString( 9, application );
      updateStatement.setString( 10, topic );

      updateStatement.execute();
    }
    catch( Throwable t )
    {
      Log.warning( "Could not update user config", t );
    }
    finally
    {
      if( dbConnection != null )
      {
        dbConnection.close();
      }
    }
  }


  /**
   * Test the functionality of this class
   *
   * @param args See usage statement below
   */
  public static void main( String[] args )
  {
    try
    {
      EnvironmentVariables.init( args );
      MonitorDatabase db = MonitorDatabase.makeMonitorDatabase( );

      Vector users = db.getUsers();
      for( int i = 0; i < users.size(); i++ )
      {
        System.out.println( "CLASSTYPE: " + users.elementAt( i ) );
      }
    }
    catch( Throwable t )
    {
      t.printStackTrace();
    }
  }
}


