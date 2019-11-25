// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:39:40 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.qc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;


import edu.ucar.rap.fido.db.WxdbArchiveSetup;
import edu.ucar.rap.xml.EnvironmentVariables;
import edu.ucar.rap.util.log.Log;

//Singleton class that is going to hold data.

public final class SamsQcData
{
  private static SamsQcData data;
  private Map seasonalStats;
  private Map deltaStats;
  private Map varianceStats;

  private static final int DB_SITE_CODE          = 1 ;
  private static final int DB_FIELD_ID           = 2 ;
  private static final int DB_MONTH              = 3 ;
  private static final int DB_HOUR_OF_DAY        = 4 ;
  private static final int DB_STANDARD_DEVIATION = 5 ;
  private static final int DB_MEAN               = 6 ;
  private static final int DB_SAMPLE_SIZE        = 7 ;


  private SamsQcData()
  {
    seasonalStats = loadSeasonalStats();
    deltaStats    = loadDeltaStats();
    varianceStats = loadVarianceStats();
  }

  public static final synchronized SamsQcData getInstance()
  {
    if (data == null)
    {
      data = new SamsQcData();
    }
    return data;
  }

  public final Object clone() throws CloneNotSupportedException
  {
    throw new CloneNotSupportedException();
  }

  public Map getSeasonalStats()
  {
    return seasonalStats;
  }

  public Map getDeltaStats()
  {
    return deltaStats;
  }

  public Map getVarianceStats()
  {
    return varianceStats;
  }

  private Map loadSeasonalStats()
  {
    Map qcSeasonStatsTable = new HashMap();

    String sql = "SELECT * FROM monthly_climo";
    WxdbArchiveSetup wxdb_setup  = new WxdbArchiveSetup();
    String user = EnvironmentVariables.get("WXDB_DB_USER");
    wxdb_setup.setUser(user);

    String passwd = EnvironmentVariables.get("WXDB_DB_PASSWORD");
    wxdb_setup.setPassword(passwd);

    Object [] data = null;

    Connection dbConnection      = null;
    PreparedStatement queryStats = null;
    ResultSet rs                 = null;

    try
    {
      dbConnection = wxdb_setup.getConnection();
      queryStats   = dbConnection.prepareStatement(sql);
      rs           = queryStats.executeQuery();

      while (rs.next())
      {
  String site_code        = rs.getString(DB_SITE_CODE);
  int   field_id          = rs.getInt(DB_FIELD_ID);
  int   month             = rs.getInt(DB_MONTH);
  int   hour_of_day       = rs.getInt(DB_HOUR_OF_DAY);
  float standard_dev      = rs.getFloat(DB_STANDARD_DEVIATION);
  float mean              = rs.getFloat(DB_MEAN);

    /*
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
    */

  float threshhold = standard_dev * 1.0f;
  float meanValue  = mean * 1.0f;

  int key = StatKeys.getSeasonalKey(site_code,month,hour_of_day,field_id);

  float value[] = {threshhold,meanValue};

  qcSeasonStatsTable.put(key + "", value);
      }
    }
    catch (SQLException e)
    {
      Log.error("Problem getting data from database", null);
    }
    finally
    {
      try
      {
  if (dbConnection != null)
  {
    dbConnection.close();
  }
  dbConnection = null;
      }
      catch (SQLException ignore) {}

      try
      {
  if (rs != null)
  {
    rs.close();
  }
  rs = null;
      }
      catch (SQLException ignore) {}

      try
      {
  if (queryStats != null)
  {
    queryStats.close();
  }
  queryStats = null;
      }
      catch (SQLException ignore) {}
    }
    return qcSeasonStatsTable;
  }

  private Map loadDeltaStats()
  {
    Map qcDeltaStatsTable = new HashMap();

    String sql = "SELECT * FROM delta_statistics";
    WxdbArchiveSetup wxdb_setup  = new WxdbArchiveSetup();
    String user = EnvironmentVariables.get("WXDB_DB_USER");
    wxdb_setup.setUser(user);

    String passwd = EnvironmentVariables.get("WXDB_DB_PASSWORD");
    wxdb_setup.setPassword(passwd);

    Object [] data = null;

    qcDeltaStatsTable = new HashMap();

    Connection dbConnection      = null;
    PreparedStatement queryStats = null;
    ResultSet rs                 = null;

    try
    {
      dbConnection = wxdb_setup.getConnection();
      queryStats   = dbConnection.prepareStatement(sql);
      rs           = queryStats.executeQuery();

      while (rs.next())
      {
  String site_code        = rs.getString(DB_SITE_CODE);
  int   field_id          = rs.getInt(DB_FIELD_ID);
  int   minute_interval   = rs.getInt(DB_MONTH);
  int   hour_of_day       = rs.getInt(DB_HOUR_OF_DAY);
  float standard_dev      = rs.getFloat(DB_STANDARD_DEVIATION);
  float mean              = rs.getFloat(DB_MEAN);

/*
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

  float threshhold = standard_dev * 1.0f;
  float meanValue  = mean * 1.0f;

  int key = StatKeys.getDeltaKey(site_code,field_id,minute_interval,hour_of_day);

  float value[] = {threshhold,meanValue};

  qcDeltaStatsTable.put(key + "", value);
      }
    }
    catch (SQLException e)
    {
      Log.error("Problem getting data from database", null);
    }
    finally
    {
      try
      {
  if (dbConnection != null)
  {
    dbConnection.close();
  }
  dbConnection = null;
      }
      catch (SQLException ignore) {}

      try
      {
  if (rs != null)
  {
    rs.close();
  }
  rs = null;
      }
      catch (SQLException ignore) {}

      try
      {
  if (queryStats != null)
  {
    queryStats.close();
  }
  queryStats = null;
      }
      catch (SQLException ignore) {}
    }
    return qcDeltaStatsTable;
  }

  private Map loadVarianceStats()
  {
    Map qcVarianceStatsTable = new HashMap();
  /*


mysql> desc variance_statistics;
+--------------------+-------------+------+-----+---------+-------+
| Field              | Type        | Null | Key | Default | Extra |
+--------------------+-------------+------+-----+---------+-------+
| site_code          | varchar(10) |      | PRI |         |       |
| field_id           | smallint(6) |      | PRI | 0       |       |
| standard_deviation | float(10,2) | YES  |     | NULL    |       |
| mean               | float(10,2) | YES  |     | NULL    |       |
| sample_size        | bigint(20)  | YES  |     | NULL    |       |
+--------------------+-------------+------+-----+---------+-------+
5 rows in set (0.00 sec)

    */


    String sql = "SELECT * FROM variance_statistics";
    WxdbArchiveSetup wxdb_setup  = new WxdbArchiveSetup();
    String user = EnvironmentVariables.get("WXDB_DB_USER");
    wxdb_setup.setUser(user);

    String passwd = EnvironmentVariables.get("WXDB_DB_PASSWORD");
    wxdb_setup.setPassword(passwd);

    Object [] data = null;

    qcVarianceStatsTable = new HashMap();

    Connection dbConnection      = null;
    PreparedStatement queryStats = null;
    ResultSet rs                 = null;

    try
    {
      dbConnection = wxdb_setup.getConnection();
      queryStats   = dbConnection.prepareStatement(sql);
      rs           = queryStats.executeQuery();

      while (rs.next())
      {
  String site_code        = rs.getString(1);
  int   field_id          = rs.getInt(2);
  float standard_dev      = rs.getFloat(3);
  float mean              = rs.getFloat(4);

  float threshhold = standard_dev * 1.0f;
  float meanValue  = mean * 1.0f;

  int key = StatKeys.getVarianceKey(site_code , field_id);

  float value[] = {threshhold,meanValue};

  qcVarianceStatsTable.put(key + "", value);
      }
    }
    catch (SQLException e)
    {
      Log.error("Problem getting data from database", e);
    }
    finally
    {
      try
      {
  if (dbConnection != null)
  {
    dbConnection.close();
  }
  dbConnection = null;
      }
      catch (SQLException ignore) {}

      try
      {
  if (rs != null)
  {
    rs.close();
  }
  rs = null;
      }
      catch (SQLException ignore) {}

      try
      {
  if (queryStats != null)
  {
    queryStats.close();
  }
  queryStats = null;
      }
      catch (SQLException ignore) {}
    }
    return qcVarianceStatsTable;
  }
}


