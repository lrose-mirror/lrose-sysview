// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.db;

/**
 * Title:        ATEC Java Developemnt
 * Description:
 * Company:      UCAR
 * @author Julien Chastang
 * @version 1.0
 */

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Iterator;


import edu.ucar.rap.util.db.DBSetup;
import edu.ucar.rap.util.db.JDBC_Connection;
import edu.ucar.rap.util.log.Log;

import edu.ucar.rap.util.geo.LonLatRect;

public class DBDomains implements IDBDataConst
{

  public static final String DOMAIN_1_ATC  = "atc_1";
  public static final String DOMAIN_2_ATC  = "atc_2";
  public static final String DOMAIN_3_ATC  = "atc_3";
  public static final String DOMAIN_4_ATC  = "atc_4";

  public static final String DOMAIN_1_CRTC = "crtc_1";
  public static final String DOMAIN_2_CRTC = "crtc_2";
  public static final String DOMAIN_3_CRTC = "crtc_3";
  public static final String DOMAIN_4_CRTC = "crtc_4";

  public static final String DOMAIN_1_DPG  = "dpg_1";
  public static final String DOMAIN_2_DPG  = "dpg_2";
  public static final String DOMAIN_3_DPG  = "dpg_3";
  public static final String DOMAIN_4_DPG  = "dpg_4";

  public static final String DOMAIN_1_WSMR = "wsmr_1";
  public static final String DOMAIN_2_WSMR = "wsmr_2";
  public static final String DOMAIN_3_WSMR = "wsmr_3";
  public static final String DOMAIN_4_WSMR = "wsmr_4";

  public static final String DOMAIN_1_YPG  = "ypg_1";
  public static final String DOMAIN_2_YPG  = "ypg_2";
  public static final String DOMAIN_3_YPG  = "ypg_3";
  public static final String DOMAIN_4_YPG  = "ypg_4";

  /** The DBSetup for the wxdb database. */
  private DBSetup dbSetup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME );

  static private DBDomains domains = null;

  private HashMap domainInfo = new HashMap();

  private static DBFields db_fields;

  private class DomainInfo
  {
    String name;
    double lat_south;
    double lat_north;
    double lon_east;
    double lon_west;
    String active;

    private DomainInfo( String name ) { this.name = name; }
  }

  static synchronized public DBDomains getInstance()
  {
    if( domains == null )
    {
      db_fields = DBFields.getInstance();
      domains = new DBDomains();
      domains.init();
    }
    return domains;
  }

  private DBDomains()
  {
  }

  private void init()
  {
    String sql = null;
    JDBC_Connection connection = null;
    Statement statement        = null;
    ResultSet rs               = null;

    int lat_scale = db_fields.getFieldScale(DB_LATITUDE);
    int lon_scale = db_fields.getFieldScale(DB_LONGITUDE);

    try
    {
      connection = new JDBC_Connection( dbSetup );
      sql = "select * from domain_boundaries";
      statement = connection.createStatement();
      if( statement.execute( sql ) )
      {
        rs = statement.getResultSet();

        while( rs.next() )
        {
          String name       = rs.getString( DB_DOMAIN_NAME );
          double lat_south  = (rs.getDouble( DB_LAT_SOUTH_DOMAIN_VALUE ))/lat_scale;
          double lat_north  = (rs.getDouble( DB_LAT_NORTH_DOMAIN_VALUE ))/lat_scale;
          double lon_east   = (rs.getDouble( DB_LON_EAST_DOMAIN_VALUE ))/lon_scale;
          double lon_west   = (rs.getDouble( DB_LON_WEST_DOMAIN_VALUE ))/lon_scale;
          String active     = rs.getString( DB_ACTIVE_DOMAIN_VALUE );
          addDomain( name,lat_south,lat_north,lon_east,lon_west,active );
        }
      }
      else
      {
        Log.warning( "DBDomain.init() - Couldn't execute statement: " + sql, null );
      }
    }
    catch( Throwable t )
    {
      Log.warning( "DBDomain.init() - Query Failed: " + sql, t);
    }
    finally
    {
      try
      {
  if( connection != null )
  {
    connection.close();
    connection = null;
  }
      }
      catch (Throwable t)
      {
  Log.error("Could not close database connection.",t);
      }

      try
      {
  if( statement != null )
  {
    statement.close();
    statement = null;
  }
      }
      catch (Throwable t)
      {
  Log.error("Could not close database statement.",t);
      }

      try
      {
  if( rs != null )
  {
    rs.close();
    rs = null;
  }
      }
      catch (Throwable t)
      {
  Log.error("Could not close result set.",t);
      }
    }
  }

  protected void addDomain( String name, double latsouth, double latnorth, double loneast, double lonwest, String act )
  {
    DomainInfo info = new DomainInfo( name );
    info.name       = name;
    info.lat_south  = latsouth;
    info.lat_north  = latnorth;
    info.lon_east   = loneast;
    info.lon_west   = lonwest;
    info.active     = act;
    domainInfo.put( name, info );
  }

  public String getActiveDomain()
  {
    Iterator iter = domainInfo.keySet().iterator();
    while( iter.hasNext() )
    {
      String name = (String) iter.next();
      DomainInfo info = (DomainInfo)domainInfo.get( name );
      if( info.active.equals("y"))
      {
        return info.name;
      }
    }
    return null;
  }

  public double getLatSouth( String desc )
  {
    Iterator iter = domainInfo.keySet().iterator();
    while( iter.hasNext() )
    {
      String name = (String) iter.next();
      DomainInfo info = (DomainInfo)domainInfo.get( name );
      if( name.equals(desc))
      {
        return info.lat_south;
      }
    }
    return -9999;
  }

  public double getLatNorth( String desc )
  {
    Iterator iter = domainInfo.keySet().iterator();
    while( iter.hasNext() )
    {
      String name = (String) iter.next();
      DomainInfo info = (DomainInfo)domainInfo.get( name );
      if( name.equals(desc))
      {
        return info.lat_north;
      }
    }
    return -9999;
  }

  public double getLonEast( String desc )
  {
    Iterator iter = domainInfo.keySet().iterator();
    while( iter.hasNext() )
    {
      String name = (String) iter.next();
      DomainInfo info = (DomainInfo)domainInfo.get( name );
      if( name.equals(desc))
      {
        return info.lon_east;
      }
    }
    return -9999;
  }

  public double getLonWest( String desc )
  {
    Iterator iter = domainInfo.keySet().iterator();
    while( iter.hasNext() )
    {
      String name = (String) iter.next();
      DomainInfo info = (DomainInfo)domainInfo.get( name );
      if( name.equals(desc))
      {
        return info.lon_west;
      }
    }
    return -9999;
  }

  public LonLatRect makeLonLatRect( String desc )
  {
    Iterator iter = domainInfo.keySet().iterator();
    while( iter.hasNext() )
    {
      String name = (String) iter.next();
      DomainInfo info = (DomainInfo)domainInfo.get( name );
      if( name.equals(desc))
      {
        double  blon = info.lon_west;
        double  elon = info.lon_east;
        double  blat = info.lat_north;
        double  elat = info.lat_south;
        return new LonLatRect(blon,elat,elon,blat);
      }
    }
    return null;
  }
}


