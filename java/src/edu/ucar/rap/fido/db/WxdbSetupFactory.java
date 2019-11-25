// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:14 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  WxdbSetupFactory
//
//  $Id: WxdbSetupFactory.java,v 1.8 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db;

import edu.ucar.rap.util.db.*;
import java.sql.*;
import java.util.*;

/**
 *
 */
public class WxdbSetupFactory
{
  /**  The name of the wxdb real-time database. */
  public static final String WXDB_DATABASE_REAL_TIME = "real-time";
  /**  The name of the wxdb archive database. */
  public static final String WXDB_DATABASE_ARCHIVE = "archive";

  /**  Default name for the archive database. */
  public static final String DEFAULT_REAL_TIME_DATABASE_NAME = "wxdb_global";

  /**  Default name for the archive database. */
  public static final String DEFAULT_ARCHIVE_DATABASE_NAME = "wxdb_global_archive";

  /** The singleton instance of this factory. */
  private static WxdbSetupFactory factory = new WxdbSetupFactory();

  /**  Hash containing all wxdb database setups. */
  private HashMap dbSetups = new HashMap();

  /**
   *  Create a WxdbSetupFactory instance.
   */
  private WxdbSetupFactory()
  {
    WxdbSetup realTimeSetup = new WxdbSetup();
    WxdbSetup archiveSetup = new WxdbSetup();
    archiveSetup.setDatabase( DEFAULT_ARCHIVE_DATABASE_NAME );
    dbSetups.put( WXDB_DATABASE_REAL_TIME, realTimeSetup );
    dbSetups.put( WXDB_DATABASE_ARCHIVE, archiveSetup );
  }

  /**
   *   Get the WxdbSetup for the wxdb database identified with the given name.
   */
  public static WxdbSetup getWxdbSetup( String name )
  {
    WxdbSetup dbSetup = (WxdbSetup)factory.dbSetups.get( name );
    if( dbSetup == null )
    {
      dbSetup = new WxdbSetup();
      factory.dbSetups.put( name, dbSetup );
    }
    return dbSetup;
  }

  /**
   *  Set the user for a wxdb database.
   */
  public static void setUser( String name, String user )
  {
    WxdbSetup dbSetup = getWxdbSetup( name );
    dbSetup.setUser( user );
  }

  /**
   *  Set the password for a wxdb database.
   */
  public static void setPassword( String name, String password )
  {
    WxdbSetup dbSetup = getWxdbSetup( name );
    dbSetup.setPassword( password );
  }

  /**
   *  Set the host for a wxdb database.
   */
  public static void setHost( String name, String host )
  {
    WxdbSetup dbSetup = getWxdbSetup( name );
    dbSetup.setHost( host );
  }

  /**
   *  Set the database name for a wxdb database.
   */
  public static void setDatabase( String name, String dbName )
  {
    WxdbSetup dbSetup = getWxdbSetup( name );
    dbSetup.setDatabase( dbName );
  }

}


