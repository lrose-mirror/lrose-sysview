// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.db;

import edu.ucar.rap.fido.db.*;
import junit.framework.TestCase;

public class WxdbSetupFactoryTest extends TestCase
{
  String newHost = "dbhost";
  String newUser = "dbuser";
  String newPassword = "dbpassword";
  String newArchiveHost = "dbarchivehost";
  String newArchiveUser = "dbarchiveuser";
  String newArchivePassword = "dbarchivepassword";


  public WxdbSetupFactoryTest( String name )
  {
    super( name );
  }

  public void setUp()
  {
    WxdbSetupFactory.setHost( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME, newHost );
    WxdbSetupFactory.setUser( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME, newUser );
    WxdbSetupFactory.setPassword( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME, newPassword );
    WxdbSetupFactory.setHost( WxdbSetupFactory.WXDB_DATABASE_ARCHIVE, newArchiveHost );
    WxdbSetupFactory.setUser( WxdbSetupFactory.WXDB_DATABASE_ARCHIVE, newArchiveUser );
    WxdbSetupFactory.setPassword( WxdbSetupFactory.WXDB_DATABASE_ARCHIVE, newArchivePassword );
  }

  public void testSetRealTime()
  {
    WxdbSetup setup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME );
    assertTrue( setup.getHost().equals( newHost ) );
    assertTrue( setup.getUser().equals( newUser ) );
    assertTrue( setup.getPassword().equals( newPassword ) );
  }

  public void testSetArchive()
  {
    WxdbSetup setup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_ARCHIVE );
    assertTrue( setup.getHost().equals( newArchiveHost ) );
    assertTrue( setup.getUser().equals( newArchiveUser ) );
    assertTrue( setup.getPassword().equals( newArchivePassword ) );
  }

  public void testSetDatabase()
  {
    String newDatabaseName = "testdb";
    WxdbSetupFactory.setDatabase( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME, newDatabaseName );

    WxdbSetup setup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME );
    System.out.println( "Real-time connection: " + setup.connectionString() );
    assertTrue( setup.getDatabase().equals( newDatabaseName ) );
  }

  public void testSetArchiveDatabase()
  {
    String newDatabaseName = "testdb_archive";
    WxdbSetupFactory.setDatabase( WxdbSetupFactory.WXDB_DATABASE_ARCHIVE, newDatabaseName );

    WxdbSetup setup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_ARCHIVE );
    System.out.println( "Archive connection: " + setup.connectionString() );
    assertTrue( setup.getDatabase().equals( newDatabaseName ) );
  }
}


