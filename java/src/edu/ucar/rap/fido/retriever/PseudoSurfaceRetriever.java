// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  PsuedoSurfaceRetriever
//
//  $Id: PseudoSurfaceRetriever.java,v 1.19 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import java.sql.ResultSet;
import java.sql.Statement;

import edu.ucar.rap.fido.data.Constraints;
import edu.ucar.rap.fido.data.Dimension;
import edu.ucar.rap.fido.data.IDataConst;
import edu.ucar.rap.fido.data.Location;
import edu.ucar.rap.fido.data.Variable;
import edu.ucar.rap.fido.data.constraint.ValueConstraint;
import edu.ucar.rap.fido.data.DataSet;
import edu.ucar.rap.fido.db.DBFields;
import edu.ucar.rap.fido.db.DBSites;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.fido.db.WxdbSetup;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.fido.server.ServerLog;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.db.JDBC_Connection;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *  This class retrieves surface data from the database.
 */
public class PseudoSurfaceRetriever extends DBSiteRetriever implements IDBDataConst
{
  private static final String DB_DATATYPE = null;
  private static final String DB_DATATABLE = "pseudo_surface_data";
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_SURFACE;

  /**
   *  Create a SurfaceRetriever instance.
   */
  public PseudoSurfaceRetriever()
  {
    super( DB_DATATYPE, DB_DATATABLE, FIDO_DATATYPE );
    getRequiredConstraints().put( DB_SITE_CODE, ValueConstraint.class );
  }

  /**
   *  Get the meta data requested, and put it in the response.
   */
  public void retrieveMeta( Msg request, Msg response )
  {
    Constraints constraints = getConstraints( request, response );
    DataSet metaData = new DataSet();

    try
    {
      metaData.setDataType( getFIDODataType() );
      metaData.setMetaData( true );

      // Get the site codes...
      //String [] siteCodes = getSiteCodes( constraints, response );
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
      response.error( "Meta data failure ", t );
    }

    response.put( FIDOMsgConst.KEY_DATA, metaData );
    response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
  }

  /**
   *  Get the surface data requested, and
   *  put it in the response.
   */
  public void retrieve( Msg request, Msg response )
  {
    Constraints constraints = getConstraints( request, response );
    boolean constraintsOk = verifyConstraints( constraints, response );
    JDBC_Connection connection = null;
    ResultSet rs = null;

    try
    {
      if( constraintsOk )
      {
        StringBuffer sql = new StringBuffer( "SELECT * from " + getDBDataTable() );
        buildQuery( constraints, sql );
        WxdbSetup dbSetup = (WxdbSetup)getDBSetup( constraints );
        ServerLog.debug( ServerLog.MODULE_RETRIEVER, "DBSetup: [" + dbSetup + "] Query string: " + sql );

        //  Get the start time for the query
        connection = new JDBC_Connection( dbSetup );
        rs = null;
        int rowCount = 0;
        DBFields dbFields = DBFields.getInstance();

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

        long[] dt = new long[ rowCount ];
        String[] site_code = new String[ rowCount ];
        int [] runtime = new int[ rowCount ];
        double[] latitude = new double[ rowCount ];
        double[] longitude = new double[ rowCount ];
        int[] elevation = new int[ rowCount ];
        int[] site_datatype_id = new int[ rowCount ];
        double[] pres = new double[ rowCount ];  //station pressure in hecto Pascals
        double[] tmpc = new double[ rowCount ];  //temperature in Celsius
        double[] dwpc = new double[ rowCount ];  //Dew point in Celsius
        double[] drct = new double[ rowCount ];  //Wind Direction in degrees
        double[] sped = new double[ rowCount ];  //Wind Speed in m/s
        double[] p01m = new double[ rowCount ];  //1 hour precip in mm

        int i = 0;
        while( rs.next() )
        {
          CalendarWrapper cw = new CalendarWrapper( rs.getTimestamp( DB_TIMESTAMP ) );
          dt[ i ] = cw.getTime();
          site_code[ i ] = rs.getString( DB_SITE_CODE );
          runtime[ i ] = rs.getInt( DB_RUNTIME );
          latitude[ i ] = dbFields.getFieldScaledDouble( DB_LATITUDE , rs );
          longitude[ i ] = dbFields.getFieldScaledDouble( DB_LONGITUDE , rs );
          elevation[ i ] = rs.getInt( DB_ELEVATION );
          site_datatype_id[ i ] = rs.getInt( DB_SITE_DATATYPE_ID );
          pres[ i ] = dbFields.getFieldScaledDouble( DB_PRES, rs );
          tmpc[ i ] = dbFields.getFieldScaledDouble( DB_TMPC, rs );
          dwpc[ i ] = dbFields.getFieldScaledDouble( DB_DWPC, rs );
          drct[ i ] = dbFields.getFieldScaledDouble( DB_DRCT, rs );
          sped[ i ] = dbFields.getFieldScaledDouble( DB_SPED, rs );
          p01m[ i ] = dbFields.getFieldScaledDouble( DB_P01M, rs );

          i++;
        }

        //connection.commitTransaction();
        connection.close();
        connection = null;

        Dimension index = new Dimension( IDataConst.DIM_INDEX, rowCount );
        Dimension[] dims = { index };
        DataSet pSurfaceData = new DataSet();
        pSurfaceData.setDataType( getFIDODataType() );
        pSurfaceData.addDimension( index );

        Variable dtVar = new Variable( DB_TIMESTAMP, dims, dt );
        pSurfaceData.addVariable( dtVar );
        Variable site_codeVar = new Variable( DB_SITE_CODE, dims, site_code );
        pSurfaceData.addVariable( site_codeVar );
        Variable runtimeVar = new Variable( DB_RUNTIME, dims, runtime );
        pSurfaceData.addVariable( runtimeVar );
        Variable latitudeVar = new Variable( DB_LATITUDE, dims, latitude );
        dbFields.setAttributes( latitudeVar );
        pSurfaceData.addVariable( latitudeVar );
        Variable longitudeVar = new Variable( DB_LONGITUDE, dims, longitude );
        dbFields.setAttributes( longitudeVar );
        pSurfaceData.addVariable( longitudeVar );
        Variable elevationVar = new Variable( DB_ELEVATION, dims, elevation );
        dbFields.setAttributes( elevationVar );
        pSurfaceData.addVariable( elevationVar );
        Variable site_datatype_idVar = new Variable( DB_SITE_DATATYPE_ID, dims,  site_datatype_id );
        pSurfaceData.addVariable( site_datatype_idVar );

        Variable presVar = new Variable( DB_PRES, dims, pres );
        dbFields.setAttributes( presVar );
        pSurfaceData.addVariable( presVar );

        Variable tmpcVar = new Variable( DB_TMPC, dims, tmpc );
        dbFields.setAttributes( tmpcVar );
        pSurfaceData.addVariable( tmpcVar );

        Variable dwpcVar = new Variable( DB_DWPC, dims, dwpc );
        dbFields.setAttributes( dwpcVar );
        pSurfaceData.addVariable( dwpcVar );

        Variable drctVar = new Variable( DB_DRCT, dims, drct );
        dbFields.setAttributes( drctVar );
        pSurfaceData.addVariable( drctVar );

        Variable spedVar = new Variable( DB_SPED, dims, sped );
        dbFields.setAttributes( spedVar );
        pSurfaceData.addVariable( spedVar );

        Variable p01mVar = new Variable( DB_P01M, dims, p01m );
        dbFields.setAttributes( p01mVar );
        pSurfaceData.addVariable( p01mVar );

        response.put( FIDOMsgConst.KEY_DATA, pSurfaceData );
        response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );
      }
      else
      {
        response.error( "Could not retrieve data, missing required constraint(s).", null );
      }
    }
    catch( Throwable t )
    {
      response.error( "Error retrieving data.",  t  );
    }
    finally
    {
      try
      {
        if( rs != null ) rs.close();
      }
      catch( Throwable t )
      {
        response.warning(" Can't close ResultSet ", t );
      }
      try
      {
        if( connection != null ) connection.close();
      }
      catch( Throwable t )
      {
        response.warning( "Can't close connection ", t );
      }
    }
  }
}



