// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:50 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.retriever;

//
//  Generic SAMS variance statistics retriever
//
//  $Id: SAMSVarianceStatsRetriever.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//

import java.sql.ResultSet;
import java.sql.Statement;

import edu.ucar.rap.fido.data.Constraints;
import edu.ucar.rap.fido.data.DataSet;
import edu.ucar.rap.fido.data.Dimension;
import edu.ucar.rap.fido.data.IDataConst;
import edu.ucar.rap.fido.data.Variable;
import edu.ucar.rap.fido.data.constraint.ValueConstraint;
import edu.ucar.rap.fido.db.DBFields;
import edu.ucar.rap.fido.db.WxdbArchiveSetup;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.util.db.JDBC_Connection;
import edu.ucar.rap.msg.Msg;

/**
 *  This class retrieves seasonal statistics from the database.
 */
public class SAMSVarianceStatsRetriever extends DBRetriever
{
  private static final String VARIANCE_STAT_TYPE_TABLE  = "variance_statistics";
  private static final String DB_DATATYPE               = "SAMSVarianceStats";
  //Going to have to determine the table dynamically.
  private static final String DB_DATATABLE              = "variance_statistics";
  private static final String FIDO_DATATYPE             = FIDOMsgConst.VALUE_DATA_TYPE_SAMS_VARIANCE_STATISTICS;

  /**
   *  Create a SAMSVarianceStatsRetriever instance.
   */
  public SAMSVarianceStatsRetriever()
  {
    super( DB_DATATYPE, DB_DATATABLE, FIDO_DATATYPE );
    getRequiredConstraints().put( DB_SITE_CODE, ValueConstraint.class );
  }

  /**
   *  Get the SAMS variance statistics data requested, and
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
	//Dynamically determine the table needed for this retriever.
	StringBuffer sql = new StringBuffer( "SELECT * from " + getDBDataTable()  );
	buildQuery( constraints, sql );
	//Always use archive database
//	WxdbSetup dbSetup = (WxdbSetup)getDBSetup( constraints );
	WxdbArchiveSetup dbSetup = new WxdbArchiveSetup();

	//  Get the start time for the query
	connection = new JDBC_Connection( dbSetup );
	rs = null;
	int rowCount = 0;
	DBFields dbFields = DBFields.getInstance();

	Statement statement = connection.createStatement();

	String delteThisString = sql.toString();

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

	String db_var = "";

	String[] site_code                  = new String[ rowCount ];
	int[]    field_id                   = new int[ rowCount ];
	float[]  standard_dev               = new float[ rowCount ];
	float[]  mean                       = new float[ rowCount ];
	int[]    sample_size                = new int[ rowCount ];

	int i = 0;
	while( rs.next() )
	{
	  site_code[ i ]                       = rs.getString( DB_SITE_CODE );
	  field_id[ i ]                        = rs.getInt( DB_FIELD_ID );
	  standard_dev[ i ]                    = rs.getFloat( DB_STANDARD_DEVIATION );
	  mean[ i ]                            = rs.getFloat( DB_MEAN );
	  sample_size[ i ]                     = rs.getInt( DB_SAMPLE_SIZE );
	  i++;
	}

	connection.close();
	connection = null;

	Dimension index = new Dimension( IDataConst.DIM_INDEX, rowCount );
	Dimension[] dims = { index };
	DataSet samsVarianceStatsData = new DataSet();
	samsVarianceStatsData.setDataType( getFIDODataType() );
	samsVarianceStatsData.addDimension( index );

	Variable site_codeVar = new Variable( DB_SITE_CODE, dims, site_code );
	samsVarianceStatsData.addVariable( site_codeVar );

	Variable field_idVar = new Variable( DB_FIELD_ID, dims,  field_id );
	samsVarianceStatsData.addVariable( field_idVar );

	Variable standard_deviationVar = new Variable( DB_STANDARD_DEVIATION, dims,  standard_dev );
	samsVarianceStatsData.addVariable( standard_deviationVar );

	Variable meanVar = new Variable( DB_MEAN, dims,  mean );
	samsVarianceStatsData.addVariable( meanVar );

	Variable sample_SizeVar = new Variable( DB_SAMPLE_SIZE, dims,  sample_size );
	samsVarianceStatsData.addVariable( sample_SizeVar );

	response.put( FIDOMsgConst.KEY_DATA, samsVarianceStatsData );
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


