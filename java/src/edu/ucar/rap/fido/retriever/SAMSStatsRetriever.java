// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:28 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.retriever;

//
//  Generic SAMS statistics retriever
//
//  $Id: SAMSStatsRetriever.java,v 1.7 2012/09/05 22:56:12 gaydos Exp $
//

import edu.ucar.rap.fido.msg.FIDOMsgConst;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.ValueConstraint;
import edu.ucar.rap.fido.data.constraint.Constraint;
import edu.ucar.rap.fido.db.WxdbArchiveSetup;
import edu.ucar.rap.fido.db.DBFields;
import edu.ucar.rap.fido.db.IDBDataConst;

import edu.ucar.rap.util.db.JDBC_Connection;
import edu.ucar.rap.msg.Msg;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Iterator;

/**
 * This class retrieves seasonal & delta statistics from the database.
 * This class is really kind of a lame way to do polymorphism.
 * The deal is that it accesses data from 2 different tables: the monthly stats
 * table and the delta stats table. They are only different by one row, and
 * the table name, of course.
 *
 */
public class SAMSStatsRetriever extends DBRetriever
{
  private static final String MONTHLY_STAT_TYPE_TABLE = "monthly_climo";
  private static final String DELTA_STAT_TYPE_TABLE  = "delta_statistics";

  private static final String DB_DATATYPE   = "SAMSStats";
  //Going to have to determine the table dynamically.
  private static final String DB_DATATABLE  = "sams_X_statistics";
  private static final String FIDO_DATATYPE = FIDOMsgConst.VALUE_DATA_TYPE_SAMS_STATISTICS;

  /**
   *  Create a SAMSStatsRetriever instance.
   */
  public SAMSStatsRetriever()
  {
    super( DB_DATATYPE, DB_DATATABLE, FIDO_DATATYPE );
    getRequiredConstraints().put( DB_SITE_CODE, ValueConstraint.class );
  }

  /**
   *  Get the SAMS statistics data requested, and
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
	String db_table = getStatsTable(constraints);
	StringBuffer sql = new StringBuffer( "SELECT * from " + db_table );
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

	if (db_table.trim().equalsIgnoreCase(this.MONTHLY_STAT_TYPE_TABLE))
	{
	  db_var = DB_MONTH;
	}
	else if (db_table.trim().equalsIgnoreCase(this.DELTA_STAT_TYPE_TABLE))
	{
	  db_var = DB_MINUTE_INTERVAL;
	}
	else
	{
	  //We have a problem.
	}

	String[] site_code                  = new String[ rowCount ];
	int[]    field_id                   = new int[ rowCount ];
	int[]    month_or_minute_interval   = new int[ rowCount ];
	int[]    hour_of_day                = new int[ rowCount ];
	float[]  standard_dev               = new float[ rowCount ];
	float[]  mean                       = new float[ rowCount ];
	int[]    sample_size                = new int[ rowCount ];

	int i = 0;
	while( rs.next() )
	{
	  site_code[ i ]                       = rs.getString( DB_SITE_CODE );
	  field_id[ i ]                        = rs.getInt( DB_FIELD_ID );
	  month_or_minute_interval[ i ]        = rs.getInt( db_var );
	  hour_of_day[ i ]                     = rs.getInt( DB_HOUR_OF_DAY );
	  standard_dev[ i ]                    = rs.getFloat( DB_STANDARD_DEVIATION );
	  mean[ i ]                            = rs.getFloat( DB_MEAN );
	  sample_size[ i ]                     = rs.getInt( DB_SAMPLE_SIZE );
	  i++;
	}

	connection.close();
	connection = null;

	Dimension index = new Dimension( IDataConst.DIM_INDEX, rowCount );
	Dimension[] dims = { index };
	DataSet samsStatsData = new DataSet();
	samsStatsData.setDataType( getFIDODataType() );
	samsStatsData.addDimension( index );

	Variable site_codeVar = new Variable( DB_SITE_CODE, dims, site_code );
	samsStatsData.addVariable( site_codeVar );

	Variable field_idVar = new Variable( DB_FIELD_ID, dims,  field_id );
	samsStatsData.addVariable( field_idVar );

	Variable month_or_minuteVar = new Variable( db_var, dims,  month_or_minute_interval );
	samsStatsData.addVariable( month_or_minuteVar );

	Variable hour_of_daydVar = new Variable( DB_HOUR_OF_DAY, dims,  hour_of_day );
	samsStatsData.addVariable( hour_of_daydVar );

	Variable standard_deviationVar = new Variable( DB_STANDARD_DEVIATION, dims,  standard_dev );
	samsStatsData.addVariable( standard_deviationVar );

	Variable meanVar = new Variable( DB_MEAN, dims,  mean );
	samsStatsData.addVariable( meanVar );

	Variable sample_SizeVar = new Variable( DB_SAMPLE_SIZE, dims,  sample_size );
	samsStatsData.addVariable( sample_SizeVar );

	response.put( FIDOMsgConst.KEY_DATA, samsStatsData );
	response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_DATASET );

  /*
mysql> desc  monthly_climo ;
+--------------------+-------------+------+-----+---------+-------+---------------------------------+
| Field              | Type        | Null | Key | Default | Extra | Privileges                      |
+--------------------+-------------+------+-----+---------+-------+---------------------------------+
| site_code          | varchar(10) |      | PRI |         |       | select,insert,update,references |
| field_id           | smallint(6) |      | PRI | 0       |       | select,insert,update,references |
| month              | tinyint(4)  |      | PRI | 0       |       | select,insert,update,references |
| hour_of_day        | tinyint(4)  |      | PRI | 0       |       | select,insert,update,references |
| standard_deviation | float(10,2) | YES  |     | NULL    |       | select,insert,update,references |
| mean               | float(10,2) | YES  |     | NULL    |       | select,insert,update,references |
| sample_size        | bigint(20)  | YES  |     | NULL    |       | select,insert,update,references |
+--------------------+-------------+------+-----+---------+-------+---------------------------------+
7 rows in set (0.00 sec)

mysql> desc delta_statistics;
+--------------------+-------------+------+-----+---------+-------+---------------------------------+
| Field              | Type        | Null | Key | Default | Extra | Privileges                      |
+--------------------+-------------+------+-----+---------+-------+---------------------------------+
| site_code          | varchar(10) |      | PRI |         |       | select,insert,update,references |
| field_id           | smallint(6) |      | PRI | 0       |       | select,insert,update,references |
| minute_interval    | smallint(6) |      | PRI | 0       |       | select,insert,update,references |
| hour_of_day        | tinyint(4)  |      | PRI | 0       |       | select,insert,update,references |
| standard_deviation | float(10,2) | YES  |     | NULL    |       | select,insert,update,references |
| mean               | float(10,2) | YES  |     | NULL    |       | select,insert,update,references |
| sample_size        | bigint(20)  | YES  |     | NULL    |       | select,insert,update,references |
+--------------------+-------------+------+-----+---------+-------+---------------------------------+
7 rows in set (0.00 sec)


*/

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

  private String getStatsTable(Constraints cons)
  {
    Iterator i = cons.getConstraints();

    while (i.hasNext())
    {
      Constraint c = (Constraint)(i.next());
      String constraintName = c.getName();

      if (constraintName.trim().equalsIgnoreCase(IDBDataConst.DB_MONTH))
      {
	return MONTHLY_STAT_TYPE_TABLE;
      }
      else if (constraintName.trim().equalsIgnoreCase(IDBDataConst.DB_MINUTE_INTERVAL))
      {
	return DELTA_STAT_TYPE_TABLE;
      }
      else
      {
      }
    }

    return null;
  }
}


