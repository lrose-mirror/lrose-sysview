// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:31:3 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.db;

import java.sql.*;
import java.util.StringTokenizer;
import java.io.PrintStream;

/**
 *
 * @author David Hahn
 * @date Wed Feb 14 13:13:04 MST 2001
 * @version $Id: SQLConnection.java,v 1.7 2012/09/25 16:51:57 gaydos Exp $
 */
public class SQLConnection
{
  /**
   *  The default driver class uses the MySQL JDBC driver.
   */
  static public final String DEFAULT_DRIVER_CLASS = "org.gjt.mm.mysql.Driver";


  /**
   *  This default connect string, connects to the development database,
   *  using the thin driver.
   */
  static public final String DEFAULT_CONNECT_STRING = "jdbc:mysql://atec-server.rap.ucar.edu/monitor";


  /**
   *  The default user.
   */
  static private final String DEFAULT_USER = "remote";


  /**
   *  The default password.
   */
  static private final String DEFAULT_PW = "remote";


  /**
   *  flag indicating whether debugging information should be printed.
   */
  static protected boolean debug = false;


  /**
   * Stream for debug information
   */
  static PrintStream debugStream = System.out;


  /**
   *  The name of the class which implements the JDBC driver.
   */
  protected String driverClass;


  /**
   *  The connection URL.
   */
  protected String connectString;


  /**
   *  User to connect as.
   */
  protected String user;


  /**
   *  password for the user.
   */
  protected String pw;


  /**
   *  The JDBC connection object.
   */
  protected Connection conn = null;


  /**
   *  Flag indicating whether the connection has been made.  This flag
   *  is checked by most methods to prevent NullPointer exceptions.
   */
  protected boolean connected = false;


  /**
   *  Flag indicating whether to connect to the database.  This can be
   *  set to true during development to test methods without connecting.
   */
  protected boolean noConnect = false;


  /**
   *  Creates a SQLConnection instance, using default values for the
   *  driver, connection string, user, and password.
   */
  public SQLConnection() throws ClassNotFoundException
  {
    this( DEFAULT_CONNECT_STRING, DEFAULT_USER, DEFAULT_PW );
  }


  /**
   *  Creates a SQLConnection instance, using user specified values for
   *  the connect string URL, user and password.
   */
  public SQLConnection(String connectString, String user, String pw) throws ClassNotFoundException
  {
    this.driverClass = DEFAULT_DRIVER_CLASS;

    //  If connectString is given, then use it.  Otherwise, use
    //  default value.
    if (connectString != null)
    {
      this.connectString = connectString;
    }
    else
    {
      this.connectString = DEFAULT_CONNECT_STRING;
    }

    //  If user is given, then use it.  Otherwise, use default value.
    if (user != null)
    {
      this.user = user;
    }
    else
    {
      this.user = DEFAULT_USER;
    }

    //  If pw is given, then use it.  Otherwise, use default value.
    if (pw != null)
    {
      this.pw = pw;
    }
    else
    {
      this.pw = DEFAULT_PW;
    }

    // Load the driver.
    Class.forName( driverClass );

    debugOutput( driverClass + " has been loaded" );
  }


  /**
   *  Connects to the database.
   */
  public void connect( ) throws SQLException
  {

    if( noConnect )
      return;

    if( !connected )
    {
      //  Connect to database
      conn = DriverManager.getConnection( connectString, user, pw );
      connected = true;
    }
  }


  /**
   *  Disconnects from the database.
   */
  public void disconnect( ) throws SQLException
  {
    if( noConnect )
      return;

    if( connected )
    {
      conn.close( );
      conn = null;
      connected = false;
    }
  }


  /**
   *  Commits transactions.
   */
  public void commit( ) throws SQLException
  {
    if( noConnect )
      return;

    if( connected )
    {
      conn.commit( );
    }
  }


  /**
   *  Rolls back transactions.
   */
  public void rollback( ) throws SQLException
  {
    if( noConnect )
      return;

    if( connected )
    {
      conn.rollback( );
    }
  }


  /**
   *  Returns the connection object.
   */
  protected Connection getConnection( )
  {
    if( connected )
      return conn;
    else
      return null;
  }


  /**
   *  Sets debug information output on or off.  Sets debug state
   *  for all instances.
   *
   *  @param d If true, turns debug info on.
   */
  static protected void setDebug( boolean d )
  {
    debug = d;
  }


  /**
   *  Returns value of debug flag.
   */
  static boolean getDebug( )
  {
    return debug;
  }


  /**
   *  Returns value of noConnect flag.
   */
  public boolean getNoConnect( )
  {
    return noConnect;
  }


  /**
   *  Sets the noConnect flag.
   *
   *  @param nc If set to true, then no database connection will be made.
   */
  public void setNoConnect( boolean nc )
  {
    this.noConnect = nc;
  }


  /**
   * Get a prepared statement with reference to the default database
   *
   * @param s PreparedStatement String
   * @returns Statement prepared with parameter s
   */
  public PreparedStatement getPreparedStatement(String s) throws SQLException
  {
    if (noConnect)
      return null;

    if (!connected)
      return null;

    return conn.prepareStatement(s);
  }


  /**
   *  Prints out current object state.  Useful for debugging.
   */
  public void printState( PrintStream s )
  {
    s.println("Debug: " + ((debug) ? "on" : "off"));
    s.println("NoConnect: " + ((noConnect) ? "true":"false"));
    if( !noConnect )
    {
      s.println("Connected: " + ((connected) ? "true" : "false"));
    }
    s.println("Connect String: " + connectString);
    s.println("User: " + user);
  }


  /**
   *  Sets the PrintStream where debugging information will be written.
   *
   *  @param ps The PrintStream.
   */
  static public void setDebugStream(PrintStream ps)
  {
    debugStream = ps;
  }


  /**
   *  This method prints debugging information to the debug PrintStream.
   *
   *  @param msg Debugging information message to print.
   */
  public void debugOutput( String msg )
  {
    if (debug)
    {
      debugStream.println(msg + " = (" + (connected?"Connected)":"Not Connected)"));
    }
  }


  /**
   *  Tests the class to see if it can connect to the database.
   */
  static public void main(String [] args)
  {
    String user, password;

    try
    {
      if (args.length != 0 && args.length != 1)
      {
        throw new IllegalArgumentException("Usage: java SQLConnection [user/password]");
      }

      if (args.length == 1)
      {
        StringTokenizer tokenizer = new StringTokenizer(args[0], "/");
        user = tokenizer.nextToken();
        if (!tokenizer.hasMoreTokens())
          throw new IllegalArgumentException("Usage: java SQLConnection [user/password]");

        password = tokenizer.nextToken();
      }
      else
      {
        user = DEFAULT_USER;
        password = DEFAULT_PW;
      }

      System.out.print("Attempting to load jdbc driver...");
      SQLConnection wconn = new SQLConnection(DEFAULT_CONNECT_STRING, user, password);
      System.out.println("Driver loaded");
      System.out.print("Attempting to connect to MySQL...");
      wconn.connect();
      System.out.println("Connected");
      System.out.print("Attempting to disconnect from MySQL...");
      wconn.disconnect();
      System.out.println("Disconnected");
    }
    catch( Exception e )
    {
      System.out.println();
      System.err.println(e);
    }
  }
}


