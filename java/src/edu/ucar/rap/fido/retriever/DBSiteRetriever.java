// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:11 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBSiteRetriever
//
//  $Id: DBSiteRetriever.java,v 1.20 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;

import edu.ucar.rap.fido.data.Constraints;
import edu.ucar.rap.fido.data.Dimension;
import edu.ucar.rap.fido.data.IDataConst;
import edu.ucar.rap.fido.data.IMetaDataConst;
import edu.ucar.rap.fido.data.Location;
import edu.ucar.rap.fido.data.Variable;
import edu.ucar.rap.fido.data.constraint.ConstraintType;
import edu.ucar.rap.fido.data.constraint.MinMaxConstraint;
import edu.ucar.rap.fido.data.constraint.OrderByConstraint;
import edu.ucar.rap.fido.data.DataSet;
import edu.ucar.rap.fido.db.DBFields;
import edu.ucar.rap.fido.db.DBSites;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.fido.db.WxdbSetup;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.db.JDBC_Connection;

/**
 *  This abstract class overrides retrieveMeta() for
 *  data types which need to have site code information
 *  in the meta data.
 */
abstract public class DBSiteRetriever extends DBRetriever implements IMetaDataConst, ISiteAvailableDataRetriever
{
  private static HashMap siteDataTypeIdMap;
  static
  {
    siteDataTypeIdMap = new HashMap();
    siteDataTypeIdMap.put( FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING, "products like '%01%'" );
    siteDataTypeIdMap.put( FIDOMsgConst.VALUE_DATA_TYPE_RANGESURFACE, "products like '%02%'" );
    siteDataTypeIdMap.put( FIDOMsgConst.VALUE_DATA_TYPE_SURFACE, "products like '%03%'" );
    siteDataTypeIdMap.put( FIDOMsgConst.VALUE_DATA_TYPE_SOUNDING, "products like '%05%'" );
    siteDataTypeIdMap.put( FIDOMsgConst.VALUE_DATA_TYPE_PROFILER, "products like '%06%'" );
    siteDataTypeIdMap.put( FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_SURFACE, "products like '%13%' or products like '%17%' or products like '%15%'" );
    siteDataTypeIdMap.put( FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_PROFILER, "products like '%14%' or products like '%18%'" );
  }

  /**
   *  Create a new DBSiteRetriever instance.
   */
  public DBSiteRetriever( String dbDataType, String dbDataTable, String fidoDataType )
  {
    super( dbDataType, dbDataTable, fidoDataType );
  }

  /**
   *  Get the meta data requested, and put it in the response.
   */
  public void retrieveMeta( Msg request, Msg response )
  {

    DataSet metaData = new DataSet();

    try
    {
      Constraints constraints = getConstraints( request, response );

      metaData.setDataType( getFIDODataType() );
      metaData.setMetaData( true );

      // Get the site codes...
      String [] siteCodes = getSiteCodes( constraints, response );
      DBSites dbSites = DBSites.getInstance();
      dbSites.loadSites( siteCodes );
      if( siteCodes != null )
      {
        int numSites = siteCodes.length;
        Dimension dimSite = new Dimension( IDataConst.DIM_SITE, numSites );
        Dimension[] dims = { dimSite };
        Variable varSiteCode = new Variable( META_SITE_CODE, dims, siteCodes );
        metaData.addVariable( varSiteCode );

        //  Get the locations of the sites
        double [] latitude = new double[ numSites ];
        double [] longitude = new double[ numSites ];
        int [] elevation = new int[ numSites ];
        String [] siteType = new String[ numSites ];
        String [] siteDesc = new String[ numSites ];
        String [] siteCountry = new String[ numSites ];
        String [] siteState = new String[ numSites ];
        String [] products = new String[ numSites ];
        for( int i = 0; i < numSites; i++ )
        {
          Location loc = dbSites.getLocation( siteCodes[ i ] );
          if( loc != null )
          {
            latitude[ i ] = loc.getLatitude();
            longitude[ i ] = loc.getLongitude();
            elevation[ i ] = loc.getElevation();
          }
          else
          {
            latitude[ i ] = -9999;
            longitude[ i ] = -9999;
            elevation[ i ] = -9999;
          }
          siteType[ i ] = dbSites.getSiteType( siteCodes[ i ] );
          siteDesc[ i ] = dbSites.getSiteDesc( siteCodes[ i ] );
          siteCountry[ i ] = dbSites.getSiteCountry( siteCodes[ i ] );
          siteState[ i ] = dbSites.getSiteState( siteCodes[ i ] );
          products[ i ] = dbSites.getProducts( siteCodes[ i ] );
        }
        Variable v = new Variable( META_LATITUDE, dims, latitude );
        metaData.addVariable( v );
        v = new Variable( META_LONGITUDE, dims, longitude );
        metaData.addVariable( v );
        v = new Variable( META_ELEVATION, dims, elevation );
        metaData.addVariable( v );
        v = new Variable( META_SITE_TYPE, dims, siteType );
        metaData.addVariable( v );
        v = new Variable( META_SITE_DESC, dims, siteDesc );
        metaData.addVariable( v );
        v = new Variable( META_SITE_CNTRY, dims, siteCountry );
        metaData.addVariable( v );
        v = new Variable( META_SITE_STATE, dims, siteState );
        metaData.addVariable( v );
        v = new Variable( META_PRODUCTS, dims, products );
        metaData.addVariable( v );

        metaData.addDimension( dimSite );
      }

      // Get the data fields...
      String [] dbFields = getDataFields();
      if( dbFields != null )
      {
        Dimension dimFields = new Dimension( IDataConst.DIM_FIELD, dbFields.length );
        Dimension [] dims2 = { dimFields };
        Variable varFields = new Variable( META_DATA_FIELDS, dims2, dbFields );
        metaData.addVariable( varFields );
        metaData.addDimension( dimFields );
      }
    }
    catch( Throwable t )
    {
      response.error( "Couldn't get meta data ", t );
    }

    response.put( FIDOMsgConst.KEY_DATA, metaData );
    response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
  }

  /**
   *  Get a list of available site codes from the database.
   *  This request always uses the archive database.
   *
   *  @param constraints The data constraints.
   *  @return A list of site codes that match the constraints.
   */
  protected String [] getSiteCodes( Constraints constraints, Msg response )
  {
    String [] siteCodes = null;
    JDBC_Connection connection = null;
    ResultSet rs = null;

    try
    {
      StringBuffer sql = new StringBuffer( "SELECT distinct site_code from " + "site_location" );
      //StringBuffer sql = new StringBuffer( "SELECT distinct site_code from " + getDBDataTable() );
      String productClause = (String)siteDataTypeIdMap.get( getFIDODataType() );
      sql.append( " where " );
      sql.append( productClause );

      MinMaxConstraint latitudeMinMax  = (MinMaxConstraint) constraints.getConstraint( MinMaxConstraint.class, ConstraintType.LATITUDE );
      MinMaxConstraint longitudeMinMax = (MinMaxConstraint) constraints.getConstraint( MinMaxConstraint.class, ConstraintType.LONGITUDE );
      if( latitudeMinMax != null && longitudeMinMax != null )
      {
        int nLat = (int) ( ((Double) latitudeMinMax.getMax()).doubleValue() * 10000 );
        int sLat = (int) ( ((Double) latitudeMinMax.getMin()).doubleValue() * 10000 );
        int wLon = (int) ( ((Double) longitudeMinMax.getMax()).doubleValue() * 10000 );
        int eLon = (int) ( ((Double) longitudeMinMax.getMin()).doubleValue() * 10000 );
        String latlonClause  = "current_latitude >= " + sLat + " AND current_latitude <= " + nLat + " AND current_longitude >= " + eLon + " AND current_longitude <= " + wLon;
        sql.append( " and " );
        sql.append( latlonClause );
      }

      //  Add an order by constraint if necessary
      OrderByConstraint obc = constraints.getOrderByConstraint();
      if( obc != null )
      {
        sql.append( " order by " + obc.getName() );
      }

      WxdbSetup dbSetup = (WxdbSetup)getDBSetup( true );

      connection = new JDBC_Connection( dbSetup );
      int rowCount = 0;

      Statement statement = connection.createStatement();
      if( statement.execute( sql.toString() ) )
      {
        rs = statement.getResultSet(); // KLUDGE to hack around lack of getNumRows()
        rs.last();
        rowCount = rs.getRow();
        rs.beforeFirst();
        if (rowCount == -1)
        {
          rowCount = 0;
        }
      }
      siteCodes = new String[ rowCount ];
      int i = 0;
      while( rs.next() )
      {
        siteCodes[ i ] = rs.getString( DB_SITE_CODE );
        i++;
      }
    }
    catch( Throwable t )
    {
      response.error( "Error retrieving site codes.", t );
      siteCodes = null;
    }
    finally
    {
      try
      {
        if( rs != null ) rs.close();
      }
      catch( Throwable t )
      {
        response.warning( "Can't close ResultSet", t );
      }
      try
      {
        if( connection != null ) connection.close();
      }
      catch( Throwable t )
      {
        response.warning( "Can't close connection", t );
      }
    }
    return siteCodes;
  }

  public void getSiteAvailableData( Msg request, Msg response )
  {
    StringBuffer sql = new StringBuffer();
    sql.append( "SELECT " + IDBDataConst.DB_SITE_CODE + "," + IDBDataConst.DB_LATITUDE + ","
                + IDBDataConst.DB_LONGITUDE + "," + IDBDataConst.DB_ELEVATION + " FROM " + getDBDataTable() );
    Constraints constraints = getConstraints( request, response );
    buildQuery( constraints, sql );
    ResultSet rs = null;
    JDBC_Connection connection = null;
    try
    {
      WxdbSetup dbSetup = (WxdbSetup)getDBSetup( true );
      connection = new JDBC_Connection( dbSetup );
      int rowCount = 0;
      Statement statement = connection.createStatement();
      if( statement.execute( sql.toString() ) )
      {
        rs = statement.getResultSet(); // KLUDGE to hack around lack of getNumRows()
        rs.last();
        rowCount = rs.getRow();
        rs.beforeFirst();
        if (rowCount == -1)
        {
          rowCount = 0;
        }
      }
      DBFields dbFields = DBFields.getInstance();
      String [] siteCodes = new String[ rowCount ];
      double [] latitudes = new double[ rowCount ];
      double [] longitudes = new double[ rowCount ];
      int [] elevation = new int[ rowCount ];

      int i = 0;
      while( rs.next() )
      {
        siteCodes[ i ] = rs.getString( DB_SITE_CODE );
        latitudes[ i ] = dbFields.getFieldScaledDouble( DB_LATITUDE , rs );
        longitudes[ i ] = dbFields.getFieldScaledDouble( DB_LONGITUDE , rs );
        elevation[ i ] = rs.getInt( DB_ELEVATION );
        i++;
      }
      DataSet ds = new DataSet( getFIDODataType() );
      Dimension index = new Dimension( DIM_INDEX, rowCount );
      Dimension[] dims = { index };
      ds.addDimension( index );
      Variable siteCodeVar = new Variable( DB_SITE_CODE, dims, siteCodes );
      ds.addVariable( siteCodeVar );

      Variable latitudeVar = new Variable( DB_LATITUDE, dims, latitudes );
      dbFields.setAttributes( latitudeVar );
      ds.addVariable( latitudeVar );

      Variable longitudeVar = new Variable( DB_LONGITUDE, dims, longitudes );
      dbFields.setAttributes( longitudeVar );
      ds.addVariable( longitudeVar );

      Variable elevationVar = new Variable( DB_ELEVATION, dims, elevation );
      dbFields.setAttributes( elevationVar );
      ds.addVariable( elevationVar );

      response.put( FIDOMsgConst.KEY_DATA, ds );
      response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
    }
    catch( Throwable t )
    {
      response.error( "Error retrieving site codes.", t );
    }
    finally
    {
      try
      {
        if( rs != null ) rs.close();
      }
      catch( Throwable t )
      {
        response.warning( "Can't close ResultSet", t );
      }
      try
      {
        if( connection != null ) connection.close();
      }
      catch( Throwable t )
      {
        response.warning( "Can't close connection", t );
      }
    }
  }


  /**
   *
   *  @param constraints The data constraints.
   *  @return A list of site codes that match the constraints.
   */
//  protected String [] getSiteCodes( Msg response )
//  {
//    String [] siteCodes = null;
//    JDBC_Connection connection = null;
//    ResultSet rs = null;
//
//    try
//    {
//      StringBuffer sql = new StringBuffer( "SELECT distinct site_code from " + "site_location" );
//      //StringBuffer sql = new StringBuffer( "SELECT distinct site_code from " + getDBDataTable() );
//      String productClause = (String)siteDataTypeIdMap.get( getFIDODataType() );
//      sql.append( " where " );
//      sql.append( productClause );
//      WxdbSetup dbSetup = (WxdbSetup)getDBSetup( true );
//      connection = new JDBC_Connection( dbSetup );
//      int rowCount = 0;
//
//      Statement statement = connection.createStatement();
//      if( statement.execute( sql.toString() ) )
//      {
//        rs = statement.getResultSet(); // KLUDGE to hack around lack of getNumRows()
//        rs.last();
//        rowCount = rs.getRow();
//        rs.beforeFirst();
//        if (rowCount == -1)
//        {
//          rowCount = 0;
//        }
//      }
//      siteCodes = new String[ rowCount ];
//      int i = 0;
//      while( rs.next() )
//      {
//        siteCodes[ i ] = rs.getString( DB_SITE_CODE );
//        i++;
//      }
//    }
//    catch( Throwable t )
//    {
//      response.error( "Error retrieving site codes.", t );
//      siteCodes = null;
//    }
//    finally
//    {
//      try
//      {
//        if( rs != null ) rs.close();
//      }
//      catch( Throwable t )
//      {
//        response.warning( "Can't close ResultSet", t );
//      }
//      try
//      {
//        if( connection != null ) connection.close();
//      }
//      catch( Throwable t )
//      {
//        response.warning( "Can't close connection", t );
//      }
//    }
//    return siteCodes;
//  }
}


