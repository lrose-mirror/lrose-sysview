// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:50 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.db;

import junit.framework.TestCase;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.db.*;

public class DBSitesTest extends TestCase
{
  private DBSites dbSites;

  public DBSitesTest( String name )
  {
    super( name );
  }

  public void setUp()
  {
    dbSites = DBSites.getInstance();
  }

  public void test01_GetLocation()
  {
    //  Get locations for known sites.
    String [] sites = { "dpg_s1", "dpg_P1", "wsmr_s1", "wsmr_hms" };
    for( int i = 0; i < sites.length; i++ )
    {
      Location loc = dbSites.getLocation( sites[ i ] );
      assertTrue( loc != null );
      System.out.println( sites[ i ] + " " + loc );
    }

    //  Get location for a bogus site
    String site = "BOGUS";
    Location loc = dbSites.getLocation( site );
    assertTrue( loc == null );
  }

  public void test02_GetSiteType()
  {
    String [] sites = { "dpg_s1", "dpg_P1", "wsmr_s1", "wsmr_hms" };
    for( int i = 0; i < sites.length; i++ )
    {
      String type = dbSites.getSiteType( sites[ i ] );
      assertTrue( type != null );
      System.out.println( sites[ i ] + " " + type );
    }
    //  Get location for a bogus site
    String site = "BOGUS";
    String type = dbSites.getSiteType( site );
    assertTrue( type == null );
  }

  public void test03_GetSiteDesc()
  {
    String [] sites = { "dpg_s1", "dpg_P1", "wsmr_s1", "wsmr_hms" };
    for( int i = 0; i < sites.length; i++ )
    {
      String desc = dbSites.getSiteDesc( sites[ i ] );
      assertTrue( desc != null );
      System.out.println( sites[ i ] + " " + desc );
    }
    //  Get location for a bogus site
    String site = "BOGUS";
    String desc = dbSites.getSiteType( site );
    assertTrue( desc == null );
  }

}


