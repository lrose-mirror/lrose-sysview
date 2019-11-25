// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SoundingRetriever
//
//  $Id: SoundingRetriever.java,v 1.19 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import java.sql.ResultSet;
import java.sql.Statement;

import edu.ucar.rap.fido.data.Constraints;
import edu.ucar.rap.fido.data.Dimension;
import edu.ucar.rap.fido.data.Variable;
import edu.ucar.rap.fido.data.constraint.DataConstraint;
import edu.ucar.rap.fido.data.constraint.OrderByConstraint;
import edu.ucar.rap.fido.data.constraint.ValueConstraint;
import edu.ucar.rap.fido.data.DataSet;
import edu.ucar.rap.fido.db.DBFields;
import edu.ucar.rap.fido.db.WxdbSetup;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.fido.server.ServerLog;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.db.JDBC_Connection;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *  This class retrieves sounding data from the database.
 */
public class SoundingRetriever extends DBUpperAirRetriever
{
  private static final String DB_DATATYPE = "sounding";
  private static final String DB_DATATABLE = "sounding_meta";
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_SOUNDING;
  /** The sounding database tables. */
  private static final String [] DB_DATATABLES = { "sounding_meta", "sounding_data" };

  /**
   *  Create a new SoundingRetriever instance.
   */
  public SoundingRetriever()
  {
    super( DB_DATATYPE, DB_DATATABLE, FIDO_DATATYPE );
    getRequiredConstraints().put( DB_SITE_CODE, ValueConstraint.class );
    setDBDataTables( DB_DATATABLES );
  }

  /**
   *  Get sounding data requested, and put it in
   *  the response.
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

        DataConstraint stationId = constraints.getConstraint( ValueConstraint.class, DB_SITE_CODE );

        DBFields dbFields = DBFields.getInstance();

        connection = new JDBC_Connection( dbSetup );
        rs = null;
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

        long [] dt = new long[ rowCount ];
        String [] site_code = new String[ rowCount ];
        double [] latitude = new double[ rowCount ];
        double [] longitude = new double[ rowCount ];
        int [] elevation = new int[ rowCount ];
        int [] site_datatype_id = new int[ rowCount ];

        double [][] pres = new double[ rowCount ][];
        double [][] tmpc = new double[ rowCount ][];
        double [][] dwpc = new double[ rowCount ][];
        double [][] drct = new double[ rowCount ][];
        double [][] sped = new double[ rowCount ][];
        int [][] hght = new int[ rowCount ][];

        int i = 0;
        while( rs.next() )
        {
          CalendarWrapper cw = new CalendarWrapper( rs.getTimestamp( DB_TIMESTAMP ) );
          dt[ i ] = cw.getTime();
          site_code[ i ] = rs.getString( DB_SITE_CODE );
          latitude[ i ] = dbFields.getFieldScaledDouble( DB_LATITUDE, rs );
          longitude[ i ] = dbFields.getFieldScaledDouble( DB_LONGITUDE, rs );
          elevation[ i ] = rs.getInt( DB_ELEVATION );
          site_datatype_id[ i ] = rs.getInt( DB_SITE_DATATYPE_ID );

          StringBuffer sqlData = new StringBuffer( "SELECT * from sounding_data " );
          Constraints constraintsData = new Constraints();
          ValueConstraint dtConstraint = new ValueConstraint( DB_TIMESTAMP, cw );
          constraintsData.addConstraint( dtConstraint );
          OrderByConstraint hghtConstraint = new OrderByConstraint( DB_HGHT );
          constraintsData.addConstraint( hghtConstraint );
          constraintsData.addConstraint( stationId );
          buildQuery( constraintsData, sqlData );

          int rowCountData = 0;
          ResultSet rsData = null;
          Statement statementData = connection.createStatement();
          if( statementData.execute( sqlData.toString() ) )
          {
            rsData = statementData.getResultSet(); // KLUDGE to hack around lack of getNumRows()
            rsData.last();
            rowCountData = rsData.getRow();
            rsData.beforeFirst();
            if (rowCountData == -1)
            {
              rowCountData = 0;
            }
          }

          double [] presData = new double[ rowCountData ];
          double [] tmpcData = new double[ rowCountData ];
          double [] dwpcData = new double[ rowCountData ];
          double [] drctData = new double[ rowCountData ];
          double [] spedData = new double[ rowCountData ];
          int [] hghtData = new int[ rowCountData ];

          int j = 0;
          while( rsData.next() )
          {
            presData[ j ] = dbFields.getFieldScaledDouble( DB_PRES, rsData );
            tmpcData[ j ] = dbFields.getFieldScaledDouble( DB_TMPC, rsData );
            dwpcData[ j ] = dbFields.getFieldScaledDouble( DB_DWPC, rsData );
            drctData[ j ] = dbFields.getFieldScaledDouble( DB_DRCT, rsData );
            spedData[ j ] = dbFields.getFieldScaledDouble( DB_SPED, rsData );
            hghtData[ j ] = rsData.getInt( DB_HGHT );

            j++;
          }

          pres[ i ] = presData;
          tmpc[ i ] = tmpcData;
          dwpc[ i ] = dwpcData;
          drct[ i ] = drctData;
          sped[ i ] = spedData;
          hght[ i ] = hghtData;

          i++;
        }

        connection.close();
        connection = null;

        Dimension dimTime = new Dimension( DIM_TIME, rowCount );
        Dimension dimHght = new Dimension( DIM_HGHT, Dimension.DIM_LEN_VARIABLE );
        Dimension[] dimsMeta = { dimTime };
        Dimension[] dimsData = { dimTime, dimHght };

        DataSet soundingData = new DataSet();
        soundingData.setDataType( FIDOMsgConst.VALUE_DATA_TYPE_SOUNDING );
        soundingData.addDimension( dimTime );
        soundingData.addDimension( dimHght );

        Variable dtVar = new Variable( DB_TIMESTAMP, dimsMeta, dt );
        soundingData.addVariable( dtVar );
        Variable site_codeVar = new Variable( DB_SITE_CODE, dimsMeta, site_code );
        soundingData.addVariable( site_codeVar );
        Variable latitudeVar = new Variable( DB_LATITUDE, dimsMeta, latitude );
        dbFields.setAttributes( latitudeVar );
        soundingData.addVariable( latitudeVar );
        Variable longitudeVar = new Variable( DB_LONGITUDE, dimsMeta, longitude );
        dbFields.setAttributes( longitudeVar );
        soundingData.addVariable( longitudeVar );
        Variable elevationVar = new Variable( DB_ELEVATION, dimsMeta, elevation );
        dbFields.setAttributes( elevationVar );
        soundingData.addVariable( elevationVar );
        Variable site_datatype_idVar = new Variable( DB_SITE_DATATYPE_ID, dimsMeta,  site_datatype_id );
        soundingData.addVariable( site_datatype_idVar );

        Variable presVar = new Variable( DB_PRES, dimsData, pres );
        dbFields.setAttributes( presVar );
        soundingData.addVariable( presVar );
        Variable tmpcVar = new Variable( DB_TMPC, dimsData, tmpc );
        dbFields.setAttributes( tmpcVar );
        soundingData.addVariable( tmpcVar );
        Variable dwpcVar = new Variable( DB_DWPC, dimsData, dwpc );
        dbFields.setAttributes( dwpcVar );
        soundingData.addVariable( dwpcVar );
        Variable drctVar = new Variable( DB_DRCT, dimsData, drct );
        dbFields.setAttributes( drctVar );
        soundingData.addVariable( drctVar );
        Variable spedVar = new Variable( DB_SPED, dimsData, sped );
        dbFields.setAttributes( spedVar );
        soundingData.addVariable( spedVar );
        Variable hghtVar = new Variable( DB_HGHT, dimsData, hght );
        dbFields.setAttributes( hghtVar );
        soundingData.addVariable( hghtVar );

        response.put( FIDOMsgConst.KEY_DATA, soundingData );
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


