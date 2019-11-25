// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:1 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//////////////////////////////////////////////////////////////////////////////
// File: javaUtils.db.JDBC_Connection.java
// By David Leberknight
// This code may be freely distributed and reused by anyone, anytime.
// Service which encapsulates some JDBC details & implements a Connection Pool
// for performance, using the "Object Pool" design pattern.

package edu.ucar.rap.util.db;

import edu.ucar.rap.util.log.*;
import java.sql.*;
import java.util.Vector;
import java.util.Hashtable;

public class JDBC_Connection
{
  // There is an important convention for using this class !!!
  // When you are done, you must invoke close() !!!
  // You should not hold onto a direct reference to the underlying
  // instance of the JDBC class, java.sql.Connection.
  // Note: The begin/commitTransaction() is not needed for read only queries.
  //
  // Typical usage:
  //
  // JDBC_Connection jc = null;
  // try
  // {
  //   MyDBSetup setup = new MyDBSetup();
  //   jc = new JDBC_Connection( setup );
  //   jc.beginTransaction();
  //   jc.*** Update Database ***;
  //   jc.*** Update Database ***;
  //   // Go ahead and call close() on the ResultSet and Statement objects, etc.
  //   // that you may create, to ensure proper resource management, but never
  //   // call close on the java.sql.Connection.  Instead, call close() on the
  //   // javaUtils.db.JDBC_Connection, to keep it alive in the pool.
  //   jc.commitTransaction();
  //   jc.close();
  //   jc = null;
  // }
  // catch( Throwable t )
  // {
  //   /* Log The Error here...*/
  //   Log.getInstance().logIt( "Failed Transaction!", Severity.ERROR, t );
  //
  //   if( jc != null )
  //   {
  //     jc.rollbackTransaction();
  //   }
  // }
  // finally
  // {
  //   if( jc != null ) // Will be null if all is OK.
  //   {
  //     jc.close();
  //     jc = null;
  //   }
  // }

  private DBSetup setup = null;
  private ConnectionImpl conn = null;
  public static final boolean dbSupportsTransactions = false; // MySQL does NOT support transactions

  private final static ConnectionImpl.ConnectionPool connPool
    = ConnectionImpl.ConnectionPool.getInstance();

  public JDBC_Connection( DBSetup _setup )
  {
    setup = _setup;
  }

  private Connection getConn( )
  {
    if( conn == null )
    {
      conn = connPool.aquireConn( setup ); // Get a ConnectionImpl
    }
    return conn.getConn(); // Return the underlying java.sql.Connection
  }

  public Statement createStatement() throws SQLException
  {
    Statement statement = null;
    Connection connection = getConn();
    if( connection != null ) {
      statement = connection.createStatement();
      if (null == statement) {
        throw new SQLException("Can't create Statement. Check if Database is running...");
      }
    }
    return statement;
  }

  public PreparedStatement prepareStatement( String s ) throws SQLException
  {
    PreparedStatement statement = null;
    Connection connection = getConn();
    if( connection != null ) {
      statement = connection.prepareStatement( s );
      if (null == statement) {
        throw new SQLException("Can't create PreparedStatement. Maybe database error");
      }
    }
    return statement;
  }

  public PreparedStatement prepareStatementWithResultSet( String s ) throws SQLException
  {
    PreparedStatement statement = null;
    Connection connection = getConn();
    if( connection != null ) {
      statement = connection.prepareStatement( s );
      if (null == statement) {
        throw new SQLException("Can't create PreparedStatement. Maybe database error");
      }
    }
    return statement;
  }

  public CallableStatement prepareCall( String s ) throws SQLException
  {
    CallableStatement statement = null;
    Connection connection = getConn();
    if( connection != null ) {
      statement = connection.prepareCall( s );
      if (null == statement) {
        throw new SQLException("Can't create CallableStatement. Maybe database error");
      }
    }
    return statement;
  }

  public DatabaseMetaData getMetaData() throws SQLException
  {
    Connection connection = getConn();
    if( connection == null )
      return null;
    else
      return connection.getMetaData();
  }

  public void close()
  {
    // Don't really close the connection; it stays alive in the pool.
    if( conn == null )
    {
      return;
    }
    if( conn.getConn() == null )
    {
      return;
    }

    try
    {
      if( dbSupportsTransactions )
      {
        conn.getConn().commit();
      }
      conn.getConn().setAutoCommit( true );
      connPool.releaseConn( conn );
    }
    catch( Throwable t )
    {
      Log.getInstance().logItButNotToDB( "Failed JDBC_Connection.close().",
        Severity.ERROR, t );
    }
    finally
    {
      conn = null;
    }
  }

  public void beginTransaction( ) throws SQLException
  {
    if (!( dbSupportsTransactions ))
    {
      return;
    }

    if( conn == null )
    {
      conn = connPool.aquireConn( setup );
    }
    conn.getConn().setAutoCommit( false );
  }

  public void commitTransaction( ) throws SQLException
  {
    if (!( dbSupportsTransactions ))
    {
      return;
    }

    if( conn == null )
    {
      String reason = new String(
        "Attempt to commit transaction without a Connection." );
      Log.getInstance().logItButNotToDB( reason, Severity.ERROR, null );
      return;
    }

    conn.getConn().commit();
    conn.getConn().setAutoCommit( true );
    connPool.releaseConn( conn );
    conn = null;
  }

  public void rollbackTransaction( )
  {
    if (!( dbSupportsTransactions ))
    {
      return;
    }

    try
    {
      if( conn == null )
      {
        String reason = new String( "Rollback transaction without a connection." );
        Log.getInstance().logItButNotToDB( reason, Severity.ERROR, null );
        return;
      }
      conn.getConn().rollback();
      conn.getConn().setAutoCommit( true );
      connPool.releaseConn( conn );

      Log.getInstance().logItButNotToDB(
        "Rolling back a transaction!", Severity.WARNING, null );
    }
    catch( Throwable t )
    {
      Log.getInstance().logItButNotToDB(
        "JDBC_Connection.rollbackTransaction() failed.", Severity.ERROR, t );
    }
    conn = null;
  }

  protected void finalize()
  {
    if( conn != null )
    {
      connPool.releaseConn( conn );
    }
  }
} // public class JDBC_Connection

///////////////////////////////////////////////////////////////////////////////
// Note: not public
class ConnectionImpl
{
  private Connection conn = null;
  private boolean initialized = true;
  private DBSetup setup;
  private static Hashtable numConnectionsPerSetup = new Hashtable();

  // Instances get created only by the ConnectionPool class.
  private ConnectionImpl( ) {} // Disallow.

  protected ConnectionImpl( DBSetup _setup )
  {
    initialized = true;
    setup = _setup;

    try
    {
      conn = setup.getConnection();
      if( conn == null )
      {
        // DB problem
        initialized = false;
        return;
//        String reason = new String( "Can't connect to database server." );
//        Log.getInstance().logItButNotToDB( reason, Severity.ERROR, null );
      }
      incrementNumConnections( setup.connectionString() );
    }
    catch( Throwable t )
    {
      initialized = false;
      String reason = new String( "Unable to connect to database server." );
      Log.getInstance().logItButNotToDB( reason, Severity.ERROR, t );
      return;
    }
  }

  protected Connection getConn()
  {
    // This method can be called by JDBC_Connection.
    // Return the real java.sql.Connection.
    if( conn == null && initialized )
    {
      String reason = new String( "Connection not initialized." );
      Log.getInstance().logItButNotToDB( reason, Severity.ERROR, null );
    }
    // else if not initialized, problem already logged
    return conn;
  }

  private DBSetup getSetup()
  {
    return setup;
  }

  protected static void incrementNumConnections( String connectionString )
  {
    String info = "";
    synchronized( numConnectionsPerSetup )
    {
      // Sys. Admin. Info.
      IntWrapper numConnections = (IntWrapper)
          numConnectionsPerSetup.get( connectionString );
      int numConns = 0;
      if( numConnections == null )
      {
        numConnections = new IntWrapper( 1 );
        numConnectionsPerSetup.put( connectionString, numConnections );
        numConns = 1;
      }
      else
      {
        numConns = numConnections.getValue() + 1;
        numConnections.setValue( numConns );
      }
      info = new String( "Number of database connections for " );
      info += connectionString;
      info += " has increased to " + numConns + ".";
    }
    Log.getInstance().logItButNotToDB( info, Severity.DEBUG, null );
  }

  protected static void decrementNumConnections( String connectionString )
  {
    String info = "";
    synchronized( numConnectionsPerSetup )
    {
      // Sys. Admin. Info.
      IntWrapper numConnections = (IntWrapper) numConnectionsPerSetup.get(
           connectionString );

      if( numConnections == null )
      {
        return;
      }
      int numConns = 0;
      numConns = numConnections.getValue() - 1;
      numConnections.setValue( numConns );

      if( numConns < 0 )
      {
        Log.getInstance().logItButNotToDB( "Number of connections is negative.  This is probably due to JDBC_Connections not being properly closed.",
                                           Severity.ERROR, null );
      }
      info = new String( "Number of database connections for " );
      info += connectionString;
      info += " has decreased to " + numConns + ".";
    }
    Log.getInstance().logItButNotToDB( info, Severity.DEBUG, null );
  }

  protected void finalize()
  {
    try
    {
      if( conn != null )
      {
        decrementNumConnections( setup.connectionString() );
        conn.close();
      }
    }
    catch( Throwable t )
    {
      String reason = new String( "Unable to close Connection to database !" );
      Log.getInstance().logItButNotToDB( reason, Severity.WARNING, t );
    }
  }

  // Nested *top-level* class:
  // This class is strictly part of the implementation of ConnectionImpl.
  static class ConnectionPool
  {
    // Singleton.
    private static ConnectionPool thePool = new ConnectionPool();
    private Hashtable poolDictionary = new Hashtable();

    private ConnectionPool()
    {
      Log.getInstance().logItButNotToDB( "Creating JDBC Connection Pool.",
        Severity.INFO, null );
    }

    protected void finalize()
    {
      poolDictionary = null;
      Log.getInstance().logItButNotToDB( "Destroying JDBC Connection Pool.",
        Severity.INFO, null  );
    }

    public static ConnectionPool getInstance()
    {
      return thePool;
    }

    public void releaseConn( ConnectionImpl conn )
    {
      ILog log = Log.getInstance();
      synchronized( log )
      {
        Vector pool = (Vector) poolDictionary.get( conn.getSetup().connectionString() );
        if( pool == null )
        {
          pool = new Vector();
          poolDictionary.put( conn.getSetup().connectionString(), pool );
        }
        pool.addElement( conn );
      }
    }

    public ConnectionImpl aquireConn( DBSetup setup )
    {
      // Must synchronize on this object or else DANGER of DEADLOCK.
      ILog log = Log.getInstance();
      synchronized( log )
      {
        Vector pool = (Vector) poolDictionary.get( setup.connectionString() );
        if( pool != null )
        {
          int size = pool.size();

          while( size > 0 )
          {
            ConnectionImpl ci = (ConnectionImpl) pool.elementAt( size - 1 );
            pool.removeElementAt( size - 1 );

            // Must check if the connection is still valid.
            // It might have been timed out or closed...
            try
            {
              // This will throw if the connection is no longer valid.
              if( ! ci.getConn().isClosed() )
              {
                ci.getConn().setAutoCommit( true ); // might throw.
                return ci;
              }
            }
            catch( Exception e )
            {
              log.logItButNotToDB( "Database connection has timed out.",
                Severity.DEBUG, null );
            }
            ci.conn = null;
            ConnectionImpl.decrementNumConnections( setup.connectionString() );
            size--;
          }
        }

        // Pool has no ConnectionImpls; create one.
        // Should really have an upper limit to the number of connections.
        // And block if we're at the limit until one becomes available.
        return new ConnectionImpl( setup );
      }
    }
  } // class ConnectionPool
} // class ConnectionImpl


