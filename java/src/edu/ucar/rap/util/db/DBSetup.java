// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:5 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 


//////////////////////////////////////////////////////////////////////////////
// File: javaUtils.db.DBSetup.java
// By David Leberknight
// This code may be freely distributed and reused by anyone, anytime.
// An interface outlining the responsibilities of a database setup object.

package edu.ucar.rap.util.db;

import java.sql.*;
import java.util.*;

public abstract class DBSetup
{
  /** The database host. */
  protected String dbHost;

  /** The database name. */
  protected String dbName;

  /** The database user. */
  protected String dbUser;

  /** The password for the database user. */
  protected String dbPassword;

  /** The JDBC driver class.  This must be set in the constructor, and cannot be changed. */
  protected String dbDriver;


  /**
   *
   * @return
   */
  public abstract String connectionString();


  /**
   *
   * @return
   */
  public abstract Connection getConnection();


  /**
   *
   * @param dsn
   */
  public void setDSN( String dsn )
  {
  }


  /**
   * Get the value of this DB setup as a String
   *
   * @return The value of this DB setup as a String
   */
  public String toString()
  {
    return "dbHost=" + dbHost + " dbName=" + dbName + " dbUser=" + dbUser + " dbPassword=" + dbPassword + " dbDriver=" + dbDriver;
  }


  /**
   * Configure this DB setup from a String
   *
   * @param config The DB setup configuration
   */
  public void fromString( String config )
  {
    StringTokenizer configTokenizer = new StringTokenizer( config );

    while( configTokenizer.hasMoreTokens() )
    {
      StringTokenizer nameValueTokenizer = new StringTokenizer( configTokenizer.nextToken(), "=" );
      String          name               = nameValueTokenizer.nextToken();
      String          value              = nameValueTokenizer.nextToken();

      if( name.equals( "dbHost" ) )
      {
        this.dbHost = value;
      }
      else if( name.equals( "dbName" ) )
      {
        this.dbName = value;
      }
      else if( name.equals( "dbUser" ) )
      {
        this.dbUser = value;
      }
      else if( name.equals( "dbPassword" ) )
      {
        this.dbPassword = value;
      }
      else if( name.equals( "dbDriver" ) )
      {
        this.dbDriver = value;
      }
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
}


