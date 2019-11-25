// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:20 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBUnits
//
//  $Id: DBUnits.java,v 1.15 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.db;

import java.sql.*;
import java.util.*;
import edu.ucar.rap.util.db.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.fido.data.IDataConst;

/**
 *  This class gets units information from the database.
 */

public class DBUnits implements IDBDataConst
{
  private static final int NO_ID = -1;

  /** The DBSetup for the wxdb database. */
  private DBSetup dbSetup = WxdbSetupFactory.getWxdbSetup( WxdbSetupFactory.WXDB_DATABASE_REAL_TIME );

  static private DBUnits units = null;

  private HashMap unitInfo = new HashMap();

  // Since the wxdb database should not really hold english units, this hashmap
  //will help convert metric units to english units. The mapping is defined below.
  private static HashMap englishUnitInfo = new HashMap();
  private static HashMap englishUnitName = new HashMap();

  private class UnitInfo
  {
    String name;
    int id;
    String desc;

    private UnitInfo( String name ) { this.name = name; }

  }

  /** Get the DBUnits instance. */
  static synchronized public DBUnits getInstance()
  {
    if( units == null )
    {
      units = new DBUnits();
      units.init();
    }
    return units;
  }

  /** Create the singleton instance. */
  private DBUnits()
  {
  }

  /**
   *  Initialize the unit information map.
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
      sql = "select * from wxdb_units";
      statement = connection.createStatement();
      if( statement.execute( sql ) )
      {
        rs = statement.getResultSet();

        while( rs.next() )
        {
          String name = rs.getString( DB_UNIT_NAME );
          int id = rs.getInt( DB_UNIT_ID );
          String desc = rs.getString( DB_UNIT_DESC );
          addUnit( name, desc, id );
        }
      }
      else
      {
        Log.warning( "DBFields.init() - Couldn't execute statement: " + sql, null );
      }
    }
    catch( Throwable t )
    {
      Log.warning( "DBUnits.init() - Query Failed: " + sql, t);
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

    englishUnitInfo.put("celsius","fahrenhiet");
    englishUnitInfo.put("meters","feet");
    englishUnitInfo.put("centimeters","inches");
    englishUnitInfo.put("kilometers","miles");
    englishUnitInfo.put("millimeters","inches");
    englishUnitInfo.put("grams","ounces");
    englishUnitInfo.put("kilograms","pounds");
    englishUnitInfo.put("meters_per_second","miles_per_hour");
    englishUnitInfo.put("watts_per_meter_squared","langleys_per_minute");
    englishUnitInfo.put("hectopascals","pounds_per_square_inch");
    englishUnitInfo.put("millibars","inches_of_mercury");
    englishUnitInfo.put("millimeters_mercury","inches_of_mercury");
    englishUnitInfo.put("grams_per_kilogram","ounces_per_pound");

    englishUnitName.put("C","F");
    englishUnitName.put("m","ft");
    englishUnitName.put("cm","in");
    englishUnitName.put("km","mi");
    englishUnitName.put("mm","in");
    englishUnitName.put("g","oz");
    englishUnitName.put("kg","lbs.");
    englishUnitName.put("m/s","mph");
    englishUnitName.put("W/m^2","Lg/m");
    englishUnitName.put("hPa","in Hg");
    englishUnitName.put("mb","in Hg");
    englishUnitName.put("mm Hg","in Hg");

    //  Add units not in the database here....
//    addUnit( "F", "degrees Fahrenheit", NO_ID );
//    addUnit( "mi", "miles", NO_ID );
  }

  /** Add units information to the map. */
  protected void addUnit( String name, String desc, int id )
  {
    UnitInfo info = new UnitInfo( name );
    info.desc = desc;
    info.id = id;
    unitInfo.put( name, info );
  }

  /** Get the units name for a given units id. */
  public String getUnitName( int id )
  {
    Iterator iter = unitInfo.keySet().iterator();
    while( iter.hasNext() )
    {
      String name = (String) iter.next();
      UnitInfo info = (UnitInfo)unitInfo.get( name );
      if( info.id == id )
      {
        return name;
      }
    }
    return null;
  }

  /** Get the units name for a given units id. */
  public String getEnglishUnitName( int id )
  {
    Iterator iter = unitInfo.keySet().iterator();
    while( iter.hasNext() )
    {
      String name = (String) iter.next();
      UnitInfo info = (UnitInfo)unitInfo.get( name );
      if( info.id == id )
      {
	String s = (String)englishUnitName.get(name);
	if (s == null)
	{
	  return name;
	}
	return s;
      }
    }
    return null;
  }


  /** Get the units description for a given units id. */
  public String getUnitDescription( int id )
  {
    Iterator iter = unitInfo.keySet().iterator();
    while( iter.hasNext() )
    {
      String name = (String) iter.next();
      UnitInfo info = (UnitInfo)unitInfo.get( name );
      if( info.id == id )
      {
        return info.desc;
      }
    }
    return null;
  }

  /** Get the units description for a given units id. */
  public String getEnglishUnitDescription( int id )
  {
    Iterator iter = unitInfo.keySet().iterator();
    while( iter.hasNext() )
    {
      String name = (String) iter.next();
      UnitInfo info = (UnitInfo)unitInfo.get( name );
      if( info.id == id )
      {
	String s = (String)englishUnitInfo.get(info.desc);

	if (s == null)
	{
	  return info.desc;
	}
	return s;
      }
    }
    return null;
  }

}


