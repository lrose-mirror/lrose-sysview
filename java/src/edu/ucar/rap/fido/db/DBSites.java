// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:7 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBSites
//
//  $Id: DBSites.java,v 1.23 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db;

import java.sql.*;
import java.util.*;
import edu.ucar.rap.util.db.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.fido.data.*;

/**
 *  This class gets information about the sites from the database.  This class always uses the
 *  archive database.
 */
public class DBSites implements IDBDataConst
{
  /** Database table for site information. */
  private static final String DB_DATATABLE = "site_location";

  /**  Defined here but should really be obtained from the
   *  wxdb_datatype table. To do later.*/
  private static final int SAMS_DATATYPE_ID      = 2;
  private static final int SOUNDING_DATATYPE_ID  = 5;
  private static final int PROFILER_DATATYPE_ID  = 6;
  private static final int NOAAPORT_SITE_TYPE_ID = 700;

  /** Singleton instance. */
  private static DBSites dbSites;

  /** The DBSetup for the wxdb database. */
  private WxdbSetup dbSetup;

  /** Site information table. */
  private HashMap siteInfo = new HashMap();

  private DBFields dbFields;
  private DBDomains dbDomains;

  private static boolean serverRunning = false;
  static
  {
    //  Determine if this is the FIDO server
    String config = System.getProperty( "fido.config" );
    if( config != null )
    {
      serverRunning = true;
    }
  }

  /**
   *  Database Site Information.
   */
  private class SiteInfo
  {
    private double currentLatitude  = -9999.0;
    private double currentLongitude = -9999.0;
    private int currentElevation    = -9999;
    private int wmoCode;
    private String siteDesc;
    private String siteType;
    private String siteState;
    private String siteCountry;
    private String products;
  }

  /**
   *  Get the DBSites instance.
   */
  public static synchronized DBSites getInstance()
  {
    if( dbSites == null )
    {
      dbSites = new DBSites();
      dbSites.init();
    }
    return dbSites;
  }

  /**
   *  DBSites is a singleton.
   */
  private DBSites()
  {
  }

  /**
   *  Initialize the DBSites instance.
   */
  protected void init()
  {
    // Use the archive database.
    dbSetup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_ARCHIVE );

    dbFields = DBFields.getInstance();
    dbDomains = DBDomains.getInstance();
  }

  /**
   *  Get information about a site.
   */
  private SiteInfo getSiteInfo( String siteCode )
  {
    //  First look in the hashtable to see if the site information
    //  has already been read from the database.
    SiteInfo info = (SiteInfo)siteInfo.get( siteCode );

    //  If the info hasn't been loaded yet, read from the database.
    if( info == null )
    {
      info = readInfo( siteCode );
      if( info != null )
      {
        //  Cache the info for future lookups.
        siteInfo.put( siteCode, info );
      }
    }
    return info;
  }

  /**
   *  Read site information from the database for a given site.
   */
  private SiteInfo readInfo( String siteCode )
  {
    SiteInfo info              = null;
    JDBC_Connection connection = null;
    Statement statement        = null;
    ResultSet rs               = null;

    String sql = "select * from " + DB_DATATABLE + " where " + DB_SITE_CODE + " = '" + siteCode + "'";

    try
    {
      connection = new JDBC_Connection( dbSetup );
      statement = connection.createStatement();
      if( statement.execute( sql ) )
      {
        rs = statement.getResultSet();
        while( rs.next() )
        {
          //  Should be at most one record in the result set.
          info = new SiteInfo();
          info.currentLatitude = dbFields.getFieldScaledDouble( DB_CURRENT_LATITUDE, rs );
          info.currentLongitude = dbFields.getFieldScaledDouble( DB_CURRENT_LONGITUDE, rs );
          info.currentElevation = rs.getInt( DB_CURRENT_ELEVATION );
          info.wmoCode = rs.getInt( DB_WMO_CODE );
          info.siteDesc = rs.getString( DB_SITE_DESC );
          info.siteType = rs.getString( DB_SITE_TYPE );
          info.siteState = rs.getString( DB_SITE_STATE );
          info.siteCountry = rs.getString( DB_SITE_CNTRY );
          info.products = rs.getString( DB_PRODUCTS );
        }
      }
      else
      {
        Log.warning( "DBSites.readInfo() - Couldn't execute statement: " + sql, null );
      }

    }
    catch( Throwable t )
    {
      Log.error( "DBSites.readInfo() - Caught Exception.", t );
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
      catch( Throwable t )
      {
	Log.error( "Could not close database connection.", t );
      }

      try
      {
        if( statement != null )
        {
          statement.close();
          statement = null;
        }
      }
      catch( Throwable t )
      {
	Log.error( "Could not close database statement.", t );
      }

      try
      {
        if( rs != null )
        {
          rs.close();
          rs = null;
        }
      }
      catch( Throwable t )
      {
	Log.error( "Could not close result set.", t );
      }
    }

    return info;
  }

  /**
   *  Get the location for a given site.
   */
  public Location getLocation( String siteCode )
  {
    Location loc = null;
    SiteInfo info = getSiteInfo( siteCode );
    if( info != null )
    {
      loc = new Location( info.currentLatitude, info.currentLongitude, info.currentElevation );
    }
    return loc;
  }

  /**
   *  Get the WMO code for the given site.
   */
  public int getWmoCode( String siteCode )
  {
    int wmoCode = -9999;
    SiteInfo info = getSiteInfo( siteCode );
    if( info != null )
    {
      wmoCode = info.wmoCode;
    }
    return wmoCode;
  }

  /**
   *  Get the site description for the given site.
   */
  public String getSiteDesc( String siteCode )
  {
    String siteDesc = null;
    SiteInfo info = getSiteInfo( siteCode );
    if( info != null )
    {
      siteDesc = info.siteDesc;
    }
    return siteDesc;
  }

  /**
   *  Get the site type for the given site.
   */
  public String getSiteType( String siteCode )
  {
    String siteType = null;
    SiteInfo info = getSiteInfo( siteCode );
    if( info != null )
    {
      siteType = info.siteType;
    }
    return siteType;
  }

  /**
   *  Get the site type for the given site.
   */
  public String getSiteCountry( String siteCode )
  {
    String siteCountry = null;
    SiteInfo info = getSiteInfo( siteCode );
    if( info != null )
    {
      siteCountry = info.siteCountry;
    }
    return siteCountry;
  }

  /**
   *  Get the site type for the given site.
   */
  public String getSiteState( String siteCode )
  {
    String siteState = null;
    SiteInfo info = getSiteInfo( siteCode );
    if( info != null )
    {
      siteState = info.siteState;
    }
    return siteState;
  }

  /**
   *  Load a list of sites from the database.
   */
  public void loadSites( String [] sites )
  {
    try
    {
      JDBC_Connection connection = new JDBC_Connection( dbSetup );

      for( int i = 0; i < sites.length; i++ )
      {
        String siteCode = sites[ i ];
        SiteInfo info = (SiteInfo)siteInfo.get( siteCode );

        //  If the info hasn't been loaded yet, read from the database.
        if( info == null )
        {
          info = this.getSiteInfo(siteCode);
        }
        if( info == null )
        {
          Log.debug( "DBSites.readInfo() - Couldn't get info for site: " + siteCode );
          info = new SiteInfo();
          siteInfo.put( siteCode, info );
        }
      }
    }
    catch( Throwable t )
    {
      Log.error( "DBSites.loadSites() - Unexpected exception.", t );
    }
  }

  /**
   *  Load the sites from the active domain.
   */
  public void loadSites()
  {
    String domain = dbDomains.getActiveDomain();

    if (domain != null)
    {

      double lat_north = dbDomains.getLatNorth(domain);
      double lat_south = dbDomains.getLatSouth(domain);
      double lon_east  = dbDomains.getLonEast(domain);
      double lon_west  = dbDomains.getLonWest(domain);

      loadSites(lat_north,lat_south,lon_east,lon_west);
    }
    else
    {
      loadAllSites();
    }
  }

  /**
   *  Load the sites from a given domain.
   */
  public void loadSites(String domain)
  {
    double lat_north = dbDomains.getLatNorth(domain);
    double lat_south = dbDomains.getLatSouth(domain);
    double lon_east  = dbDomains.getLonEast(domain);
    double lon_west  = dbDomains.getLonWest(domain);

    loadSites(lat_north,lat_south,lon_east,lon_west);
  }

  /**
   *  Load a list of all sites from the database.
   */
  public void loadSites( double latNorth, double latSouth, double lonEast, double lonWest )
  {
    //  Hopefully nobody is calling this method in a multi-threaded application...
    if( serverRunning )
    {
      Log.error( "Do not call DBSites.loadSites( double latNorth, double latSouth, double lonEast, double lonWest ).", null );
    }

    int lat_scale = dbFields.getFieldScale(IDBDataConst.DB_LATITUDE);
    int lon_scale = dbFields.getFieldScale(IDBDataConst.DB_LONGITUDE);

    int lat_north = (int)(latNorth*lat_scale);
    int lat_south = (int)(latSouth*lat_scale);
    int lon_east  = (int)(lonEast*lon_scale);
    int lon_west  = (int)(lonWest*lon_scale);

    String sql = "select * from " + DB_DATATABLE + " where current_latitude <= " + lat_north + " and current_latitude >= " + lat_south + " and current_longitude <= " + lon_east + " and current_longitude >= " + lon_west + " ORDER BY site_code";

    //Clear out data from hashmap.
    siteInfo.clear();

    loadData(sql);
  }

  public void loadData(String sql)
  {
    JDBC_Connection connection = null;
    Statement statement        = null;
    ResultSet rs               = null;

    try
    {
      connection = new JDBC_Connection( dbSetup );

      SiteInfo info = null;

      //  If the info hasn't been loaded yet, read from the database.
      try
      {
        statement = connection.createStatement();
        if( statement.execute( sql ) )
        {
          rs = statement.getResultSet();
          while( rs.next() )
          {
            //  Should be at most one record in the result set.
            info = new SiteInfo();
            String siteCode = rs.getString(DB_SITE_CODE);
            info.currentLatitude = dbFields.getFieldScaledDouble( DB_CURRENT_LATITUDE, rs );
            info.currentLongitude = dbFields.getFieldScaledDouble( DB_CURRENT_LONGITUDE, rs );
            info.currentElevation = rs.getInt( DB_CURRENT_ELEVATION );
            info.wmoCode = rs.getInt( DB_WMO_CODE );
            info.siteDesc = rs.getString( DB_SITE_DESC );
            info.siteType = rs.getString( DB_SITE_TYPE );
            info.siteState = rs.getString( DB_SITE_STATE );
            info.siteCountry = rs.getString( DB_SITE_CNTRY );
            info.products = rs.getString( DB_PRODUCTS );
            siteInfo.put( siteCode, info );
          }
        }
        else
        {
          Log.warning( "DBSites.readInfo() - Couldn't execute statement: " + sql, null );
        }
      }
      catch( Throwable t )
      {
        Log.error( "DBSites.readInfo() - Caught Exception.", t );
      }
      if( info == null )
      {
        Log.debug( "DBSites.readInfo() - Couldn't get info for db sites." );
      }
    }
    catch( Throwable t )
    {
      Log.error( "DBSites.loadSites() - Unexpected exception.", t );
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

  /**
   *  Load a list of all sites from the database.
   */
  public void loadAllSites()
  {
    String sql = "select * from " + DB_DATATABLE + " ORDER BY site_code";
    loadData(sql);
  }

  /**
   *  Get the site type for the given site.
   */
  public String getProducts( String siteCode )
  {
    String products = null;
    SiteInfo info = getSiteInfo( siteCode );
    if( info != null )
    {
      products = info.products;
    }
    return products;
  }

  /**
   *  Determine if site is a profiler site.
   */

  public boolean isProfiler( String siteCode )
  {
    String products = null;
    SiteInfo info = getSiteInfo( siteCode );

    if( info == null ) { return false; }

    products = info.products;

    if (products == null) { return false; }

    StringTokenizer productsTok = new StringTokenizer( products );
    while( productsTok.hasMoreTokens() )
    {
      int product;
      try
      {
        product = Integer.parseInt( productsTok.nextToken() );
      }
      catch (NumberFormatException e)
      {
        return false;
      }
      if( product % 100 == PROFILER_DATATYPE_ID )
      {
        return true;
      }
    }
    return false;
  }

  /**
   *  Determine if site is a range profiler site.
   */

  public boolean isRangeProfiler( String siteCode )
  {
    String products = null;
    SiteInfo info = getSiteInfo( siteCode );

    if( info == null ) { return false; }

    products = info.products;

    if (products == null) { return false; }

    StringTokenizer productsTok = new StringTokenizer( products );
    while( productsTok.hasMoreTokens() )
    {
      int product;
      try
      {
        product = Integer.parseInt( productsTok.nextToken() );
      }
      catch (NumberFormatException e)
      {
        return false;
      }
      if( product % 100 == PROFILER_DATATYPE_ID && (((product/100)*100) != NOAAPORT_SITE_TYPE_ID))
      {
        return true;
      }
    }
    return false;
  }


  /**
   *  Determine if site is a sounding site.
   */

  public boolean isSounding( String siteCode )
  {
    String products = null;
    SiteInfo info = getSiteInfo( siteCode );
    if( info == null )
    {
      return false;
    }

    products = info.products;

    if (products == null)
    {
      return false;
    }

    StringTokenizer productsTok = new StringTokenizer( products );
    while( productsTok.hasMoreTokens() )
    {
      int product;
      try
      {
        product = Integer.parseInt( productsTok.nextToken() );
      }
      catch (NumberFormatException e)
      {
        return false;
      }
      if( product % 100 == SOUNDING_DATATYPE_ID )
      {
        return true;
      }
    }
    return false;
  }

  /**
   *  Determine if site is a sounding site.
   */

  public boolean isSams( String siteCode )
  {
    String products = null;
    SiteInfo info = getSiteInfo( siteCode );
    if( info == null )
    {
      return false;
    }

    products = info.products;

    if (products == null)
    {
      return false;
    }

    StringTokenizer productsTok = new StringTokenizer( products );
    while( productsTok.hasMoreTokens() )
    {
      int product;
      try
      {
        product = Integer.parseInt( productsTok.nextToken() );
      }
      catch (NumberFormatException e)
      {
        return false;
      }
      if( product % 100 == SAMS_DATATYPE_ID )
      {
        return true;
      }
    }
    return false;
  }


  /**
   *  Get all the sites.
   */
  public Vector getSites()
  {
    Vector sites = new Vector();

    Iterator it = siteInfo.keySet().iterator();

    while(it.hasNext())
    {
      String s = (String)it.next();
      sites.add(s);
    }
    return sites;
  }

  /**
   *  Get all the profiler sites.
   */
  public Vector getProfilerSites()
  {
    Vector sites = new Vector();

    Iterator it = siteInfo.keySet().iterator();

    while(it.hasNext())
    {
      String s = (String)it.next();
      if (isProfiler(s)) { sites.add(s); }
    }
    return sites;
  }

  /**
   *  Get all the profiler sites.
   */
  public Vector getRangeProfilerSites()
  {
    Vector sites = new Vector();

    Iterator it = siteInfo.keySet().iterator();

    while(it.hasNext())
    {
      String s = (String)it.next();
      if (isRangeProfiler(s)) { sites.add(s); }
    }
    return sites;
  }

  /**
   *  Get all the sounding sites.
   */

  public Vector getSoundingSites()
  {
    Vector sites = new Vector();

    Iterator it = siteInfo.keySet().iterator();

    while(it.hasNext())
    {
      String s = (String)it.next();
      if (isSounding(s))
      {
        sites.add(s);
      }
    }
    return sites;
  }

  /**
   *  Get all the sounding sites.
   */
  public Vector getSamsSites()
  {
    Vector sites = new Vector();

    Iterator it = siteInfo.keySet().iterator();

    while(it.hasNext())
    {
      String s = (String)it.next();
      if (isSams(s))
      {
        sites.add(s);
      }
    }
    return sites;
  }

  public static void main( String [] args )
  {
    WxdbSetupFactory.setHost( WxdbSetupFactory.WXDB_DATABASE_ARCHIVE, "4dwx-ingest-atec.rap.ucar.edu" );
    WxdbSetupFactory.setHost( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME, "4dwx-ingest-atec.rap.ucar.edu" );
    DBSites dbSites = DBSites.getInstance();

    try
    {
      dbSites.loadSites( 50.0, 30.0, -104, -106 );
      System.out.println( "Loaded sites." );
    }
    catch( Exception e )
    {
      System.err.println( "Error loading sites: " + e );
    }
  }
}


