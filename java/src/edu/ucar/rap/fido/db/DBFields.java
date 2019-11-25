// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:6 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.db;

import java.sql.*;
import java.util.*;
import edu.ucar.rap.util.db.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.fido.data.*;

/**
 *  Gets information from the database concerning fields, including
 *  units, scale factor, etc.
 */

/*
+------------------+--------------+------+-----+---------+-------+---------------------------------+
| Field            | Type         | Null | Key | Default | Extra | Privileges                      |
+------------------+--------------+------+-----+---------+-------+---------------------------------+
| field_id         | smallint(6)  |      | PRI | 0       |       | select,insert,update,references |
| field_name       | varchar(255) | YES  |     | NULL    |       | select,insert,update,references |
| gempak_id        | varchar(4)   | YES  |     | NULL    |       | select,insert,update,references |
| field_desc       | varchar(255) | YES  |     | NULL    |       | select,insert,update,references |
| unit_id          | smallint(6)  |      |     | 0       |       | select,insert,update,references |
| obs_scale        | int(11)      | YES  |     | NULL    |       | select,insert,update,references |
| pseudo_obs_scale | int(11)      | YES  |     | NULL    |       | select,insert,update,references |
| bad_value        | smallint(6)  | YES  |     | NULL    |       | select,insert,update,references |
| min_value        | bigint(20)   | YES  |     | NULL    |       | select,insert,update,references |
| max_value        | bigint(20)   | YES  |     | NULL    |       | select,insert,update,references |
+------------------+--------------+------+-----+---------+-------+---------------------------------+

*/

public class DBFields implements IDBDataConst
{
  private static final String FIELD_ID        = "field_id";
  private static final String FIELD_NAME      = "field_name";
  private static final String FIELD_DESC      = "field_desc";
  private static final String FIELD_UNIT      = "unit_id";
  private static final String FIELD_SCALE     = "obs_scale";
  private static final String FIELD_BAD_VALUE = "bad_value";
  private static final String MIN_VALUE       = "min_value";
  private static final String MAX_VALUE       = "max_value";

  /** The singleton instance of DBFields. */
  private static DBFields dbFields = null;

  /** The information for each field. */
  private HashMap fieldInfoFromName = new HashMap();
  private HashMap fieldInfoFromID   = new HashMap();

  /** The DBSetup for the wxdb database. */
  private DBSetup dbSetup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME );

  private DBUnits dbUnits = null;

  /** Class to hold information on the database fields */
  private class FieldInfo
  {
    int field_id = 0;
    String name = null;
    String desc = null;
    int unitId = 0;
    int scale = 1;
    int badValue = -9999;
    int minValue = -9999;
    int maxValue = -9999;
  }

  /**
   *  Get the DBFields instance.
   */
  static public synchronized DBFields getInstance()
  {
    if( dbFields == null )
    {
      dbFields = new DBFields();
      dbFields.init();
    }
    return dbFields;
  }

  /**
   *  Private constructor, DBFields is a singleton.
   */
  private DBFields()
  {
  }

  /**
   *  Initialize the values from the database.
   */
  private void init()
  {
    String sql = null;
    JDBC_Connection connection = null;
    Statement statement        = null;
    ResultSet rs               = null;

    try
    {
      connection = new JDBC_Connection( dbSetup );
      sql = "select * from wxdb_fields";
      statement = connection.createStatement();
      if( statement.execute( sql ) )
      {
        rs = statement.getResultSet();

        while( rs.next() )
        {
          int fieldId = rs.getInt( FIELD_ID );
          String fieldName = rs.getString( FIELD_NAME );
          String desc = rs.getString( FIELD_DESC );
          int unitId = rs.getInt( FIELD_UNIT );
          int scale = rs.getInt( FIELD_SCALE );
          int badValue = rs.getInt( FIELD_BAD_VALUE );
          int minValue = rs.getInt( MIN_VALUE );
          int maxValue = rs.getInt( MAX_VALUE );
          addField(fieldId, fieldName, desc, unitId, scale, badValue, minValue, maxValue );
        }
      }
      else
      {
        Log.warning( "DBFields.init() - Couldn't execute statement: " + sql, null );
      }

      //  Do the units now
      dbUnits = DBUnits.getInstance();
    }
    catch( Throwable t )
    {
      Log.warning( "DBFields.init() - Query Failed: " + sql, t);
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

  protected void addField(int fieldId, String name, String desc, int unitId, int scale, int badValue, int minValue, int maxValue )
  {
    FieldInfo info = new FieldInfo();
    info.field_id  = fieldId;
    info.name      = name;
    info.desc      = desc;
    info.unitId    = unitId;
    info.scale     = scale;
    info.badValue  = badValue;
    info.minValue  = minValue;
    info.maxValue  = maxValue;

    fieldInfoFromName.put( name, info );
    fieldInfoFromID.put( fieldId + "", info );
  }

  /**
   *  Get the min value for the given field.
   *
   *  @param fieldName The column name for the field.
   */
  public int getFieldMinValue( String fieldName )
  {
    FieldInfo info = (FieldInfo)fieldInfoFromName.get( fieldName );
    return info.minValue;
  }

  /**
   *  Get the max value for the given field.
   *
   *  @param fieldName The column name for the field.
   */
  public int getFieldMaxValue( String fieldName )
  {
    FieldInfo info = (FieldInfo)fieldInfoFromName.get( fieldName );
    return info.maxValue;
  }

  /**
   *  Get the unit id for the given field.
   *
   *  @param fieldName The column name for the field.
   */
  public int getFieldUnit( String fieldName )
  {
    FieldInfo info = (FieldInfo)fieldInfoFromName.get( fieldName );
    return info.unitId;
  }

  /**
   *  Get the unit id for the given field.
   *
   *  @param fieldId The column name for the field.
   */
  public int getFieldUnit( int i )
  {
    FieldInfo info = (FieldInfo)fieldInfoFromID.get( i + "" );
    return info.unitId;
  }

  /**
   *  Get the scale for the given field.
   *
   *  @param fieldName The column name for the field.
   */
  public int getFieldScale( String fieldName )
  {
    FieldInfo info = (FieldInfo)fieldInfoFromName.get( fieldName );
    if( info == null )
    {
      return 1;
    }
    return info.scale;
  }

  /**
   *  Get the scale for the given field.
   *
   *  @param fieldId The column name for the field.
   */
  public int getFieldScale( int fieldId )
  {
    FieldInfo info = (FieldInfo)fieldInfoFromID.get( fieldId + "");
    if( info == null )
    {
      return 1;
    }
    return info.scale;
  }

  /**
   *  Get the field id for the given field.
   *
   *  @param fieldName The column name for the field.
   */
  public int getFieldId( String fieldName )
  {
    FieldInfo info = (FieldInfo)fieldInfoFromName.get( fieldName );
    return info.field_id;
  }

  /**
   *  Get the description for the given field.
   *
   *  @param fieldName The column name for the field.
   */
  public String getFieldDesc( String fieldName )
  {
    FieldInfo info = (FieldInfo)fieldInfoFromName.get( fieldName );
    return info.desc;
  }

  /**
   *  Get the description for the given field.
   *
   *  @param fieldID The column name for the field.
   */
  public String getFieldDesc( int i )
  {
    FieldInfo info = (FieldInfo)fieldInfoFromID.get( i + "" );
    return info.desc;
  }

  /**
   *  Get the value representing bad data values for the given field.
   *
   *  @param fieldName The column name for the field.
   */
  public int getFieldBadValue( String fieldName )
  {
    int badValue = -9999;
    FieldInfo info = (FieldInfo)fieldInfoFromName.get( fieldName );
    if( info != null )
    {
      badValue = info.badValue;
    }
    return badValue;
  }

  /**
   *  Get the field name given the field id
   *
   *  @param fieldId The id for the field.
   */

  public String getFieldName( int i )
  {
    FieldInfo info = (FieldInfo)fieldInfoFromID.get( i + "" );
    return info.name;
  }

  /**
   *  Get the field names.
   */
  public String [] getFieldNames()
  {
    String [] names = new String[ fieldInfoFromName.size() ];
    Iterator iter = fieldInfoFromName.keySet().iterator();
    int i = 0;
    while( iter.hasNext() )
    {
      names[ i ] = (String)iter.next();
      i++;
    }
    return names;
  }


  /**
   *  Get the scaled double value for the given field
   *  in a result set.
   *
   *   @param fieldName The column name for the field.
   *   @param rs The result set containing a value for the field.
   */
  public double getFieldScaledDouble( String fieldName, ResultSet rs )
    throws java.sql.SQLException
  {
    double retValue = -9999;
    try
    {
      FieldInfo info = (FieldInfo)fieldInfoFromName.get( fieldName );
      int value = rs.getInt( fieldName );
      if( value == info.badValue || info.scale == 1 )
      {
        retValue = ( (double)value );
      }
      else
      {
        retValue = ( (double)value ) / info.scale;
      }
    }
    catch( Throwable t )
    {
      Log.error( "DBFields.getFieldScaledDouble() - Error getting scaled value for field: " + fieldName, t );
    }
    return retValue;
  }


  /**
   *  Set the attributes for the variable.
   */
  public void setAttributes( Variable var )
  {
    String varName = var.getName();
    FieldInfo info = (FieldInfo)fieldInfoFromName.get( varName );

//    if( info == null )
//    {
//      Log.warning( "DBFields.setAttributes() - Variable " + varName + " not found in hashtable.", null );
//      return;
//    }
    if( info != null )
    {
      var.setUnits(dbUnits.getUnitName(info.unitId));
      var.setBadValue("" + info.badValue);
      var.setDescription(info.desc);
    }
  }

  public static void main( String[] args )
  {
    DBFields dbFields = DBFields.getInstance();

    System.out.println( dbFields.getFieldDesc( "tmpc" ) );
  }
}


