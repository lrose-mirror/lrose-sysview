// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:52 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.db;

import junit.framework.TestCase;
import edu.ucar.rap.fido.db.*;

public class DBFieldsTest extends TestCase
{
  private DBFields dbFields = null;
  String [] names = null;

  public DBFieldsTest( String name )
  {
    super( name );
  }

  public void setUp()
  {
    dbFields = DBFields.getInstance();
    if( dbFields != null )
    {
      names = dbFields.getFieldNames();
    }
  }

  public void test01_Setup()
  {
    assertTrue( dbFields != null );
    assertTrue( names != null );
  }

  public void test02_GetFieldNames()
  {
    //  This test will fail if more fields are added
    //  to the database.
    System.out.println( "Number of fields: " + names.length );
    assertTrue( names.length == 30 );
  }

  public void test03_GetFieldUnit()
  {
    //  These tests will fail if the default units change
    //  in the database.
    assertTrue( dbFields.getFieldUnit( "pmsl" ) == 600 );
    assertTrue( dbFields.getFieldUnit( "altm" ) == 600 );
    assertTrue( dbFields.getFieldUnit( "pres" ) == 600 );
    assertTrue( dbFields.getFieldUnit( "tmpc" ) == 101 );
    assertTrue( dbFields.getFieldUnit( "dwpc" ) == 101 );
    assertTrue( dbFields.getFieldUnit( "hght" ) == 201 );
    assertTrue( dbFields.getFieldUnit( "selv" ) == 201 );
    assertTrue( dbFields.getFieldUnit( "vsbk" ) == 203 );
    assertTrue( dbFields.getFieldUnit( "uwnd" ) == 400 );
    assertTrue( dbFields.getFieldUnit( "vwnd" ) == 400 );
    assertTrue( dbFields.getFieldUnit( "wwnd" ) == 400 );
    assertTrue( dbFields.getFieldUnit( "ampl" ) == 1000 );
  }

  public void test04_GetFieldBadValue()
  {
    for( int i = 0; i < names.length; i++ )
    {
      //System.out.println( "Testing: " + names[ i ] );
      assertTrue( dbFields.getFieldBadValue( names[ i ] )  == -9999 );
    }
  }

  public void test05_GetFieldScale()
  {
    assertTrue( dbFields.getFieldScale( "latitude" ) == 10000 );
    assertTrue( dbFields.getFieldScale( "longitude" ) == 10000 );
    assertTrue( dbFields.getFieldScale( "wwnd" ) == 10 );
    assertTrue( dbFields.getFieldScale( "selv" ) == 1 );
  }

  public void test06_GetFieldDesc()
  {
    for( int i = 0; i < names.length; i++ )
    {
      assertTrue( dbFields.getFieldDesc( names[ i ] ) != null );
    }
  }


}


