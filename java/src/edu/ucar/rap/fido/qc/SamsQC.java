// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:39:33 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.qc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;


import edu.ucar.rap.fido.data.DataSet;
import edu.ucar.rap.fido.data.Dimension;
import edu.ucar.rap.fido.data.IDataConst;
import edu.ucar.rap.fido.data.IDataSet;
import edu.ucar.rap.fido.data.Variable;
import edu.ucar.rap.fido.db.DBFields;
import edu.ucar.rap.fido.db.IDBDataConst;
import edu.ucar.rap.fido.db.WxdbArchiveSetup;
import edu.ucar.rap.xml.EnvironmentVariables;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.log.Log;

public class SamsQC
{
  private IDataSet idataset;
  private Map      qcSeasonStatsTable;
  private Map      qcDeltaStatsTable;
  private Map      qcVarianceStatsTable;
  private DBFields dbfields;

  private static final int PASSED_TEST               = 0;
  private static final int FAILED_EXTREME_TEST       = 1;
  private static final int FAILED_MONTHLY_STDEV_TEST = 2;
  private static final int FAILED_DELTA_TEST         = 3;
  private static final int FAILED_VARARIANCE_TEST    = 4;

  private static final float STANDARD_DEVIATION_THRESHHOLD = 3.5f;

  private static final int SIX_HOURS = 60 * 60 *6;

  private static final int  MINIMUM_COUNT = 21;

  public SamsQC(IDataSet ids)
  {
    idataset = ids;
    dbfields = DBFields.getInstance();

    qcSeasonStatsTable   = SamsQcData.getInstance().getSeasonalStats();
    qcDeltaStatsTable    = SamsQcData.getInstance().getDeltaStats();
    qcVarianceStatsTable = SamsQcData.getInstance().getVarianceStats();
  }

  public void samsQC()
  {
    HashMap qcNameTable = new HashMap();
    qcNameTable.put(IDBDataConst.DB_PRES,IDataConst.PRES_QC);
    qcNameTable.put(IDBDataConst.DB_TMPC,IDataConst.TMPC_QC);
    qcNameTable.put(IDBDataConst.DB_DWPC,IDataConst.DWPC_QC);
    qcNameTable.put(IDBDataConst.DB_UWND,IDataConst.UWND_QC);
    qcNameTable.put(IDBDataConst.DB_VWND,IDataConst.VWND_QC);
    qcNameTable.put(IDBDataConst.DB_SPED,IDataConst.SPED_QC);
    qcNameTable.put(IDBDataConst.DB_GUMS,IDataConst.GUMS_QC);
    qcNameTable.put(IDBDataConst.DB_SRAD,IDataConst.SRAD_QC);
    qcNameTable.put(IDBDataConst.DB_P15M,IDataConst.P15M_QC);
    qcNameTable.put(IDBDataConst.DB_P24M,IDataConst.P24M_QC);

    DataSet ds = idataset.getDataSet();

    Map varianceMap = buildQueryVarianceTable();

    //Getting the time array
    Variable v = ds.findVariable(IDBDataConst.DB_TIMESTAMP);
    long [] dt_values = (long[])v.getData();

    int size = dt_values.length;

    //Getting the site code.
    String[] site_code = ((String [])(ds.findVariable(IDBDataConst.DB_SITE_CODE).getData()));

    //Enumerating through the fields.
    Iterator it = qcNameTable.keySet().iterator();

    while (it.hasNext())
    {
      String types = (String)it.next();

      v = ds.findVariable(types);

      double [] values = (double[])v.getData();
      Object [] values_qc = new Object[size];

      double extreme_max = (double)dbfields.getFieldMaxValue(types);
      double extreme_min = (double)dbfields.getFieldMinValue(types);

      for (int i = 0; i < size; i++)
      {
        int month       = new CalendarWrapper(dt_values[i]).getMonth();
        month++; //month is apparently 0 indexed
        int hour_of_day = new CalendarWrapper(dt_values[i]).getHour();

  //Seasonal test set up.

  int seasonKey = StatKeys.getSeasonalKey(site_code[i], month,hour_of_day,dbfields.getFieldId(types));
        float[] seasonValue = (float[])qcSeasonStatsTable.get(seasonKey + "");

        float seasonThreshhold;
        float seasonMean;
        float seasonMin;
        float seasonMax;

        if (seasonValue == null)
        {
          seasonThreshhold = -9999f;
          seasonMean       = -9999f;
          seasonMin        = -9999f;
          seasonMax        = -9999f;
        }
        else
        {
          seasonThreshhold = new Float(seasonValue[0]).floatValue() * STANDARD_DEVIATION_THRESHHOLD;
          seasonMean       = new Float(seasonValue[1]).floatValue();
          seasonMin        = seasonMean - seasonThreshhold;
          seasonMax        = seasonMean + seasonThreshhold;
        }

        long minute_interval;

  if (i == 0)
  {
    minute_interval = -1;
  }
  else
  {
    minute_interval = (dt_values[i] - dt_values[i-1])/60;
  }

  //Variance test set up.

  int varianceKey = StatKeys.getVarianceKey(site_code[i], dbfields.getFieldId(types));

  float[] varianceValue = (float[])qcVarianceStatsTable.get(varianceKey + "");

  float varianceThreshhold;
  float varianceMean;
  float varianceMin;
  float varianceMax;

  if (varianceValue == null)
  {
    varianceThreshhold = -9999f;
    varianceMean       = -9999f;
    varianceMin        = -9999f;
    varianceMax        = -9999f;
  }
  else
  {
    varianceThreshhold = new Float(varianceValue[0]).floatValue() * STANDARD_DEVIATION_THRESHHOLD;
    varianceMean       = new Float(varianceValue[1]).floatValue();
    varianceMin        = varianceMean - varianceThreshhold;
    varianceMax        = varianceMean + varianceThreshhold;
  }

  //Delta test set up.

  int deltaKey = StatKeys.getDeltaKey(site_code[i],dbfields.getFieldId(types),(int)minute_interval,hour_of_day);
        float[] deltaValue = (float[])qcDeltaStatsTable.get(deltaKey + "");

        float deltaThreshhold;
        float deltaMean;
        float deltaMin;
        float deltaMax;


        if (deltaValue == null)
        {
          deltaThreshhold = -9999f;
          deltaMean       = -9999f;
          deltaMin        = -9999f;
          deltaMax        = -9999f;
        }
        else
        {
          deltaThreshhold = new Float(deltaValue[0]).floatValue() * STANDARD_DEVIATION_THRESHHOLD;
          deltaMean       = new Float(deltaValue[1]).floatValue();
          deltaMin        = deltaMean - deltaThreshhold;
          deltaMax        = deltaMean + deltaThreshhold;
        }


  //End of test set up.

  boolean xtremeTestPass    = true;
  boolean seasonTestPass    = true;
  boolean deltaTestPass     = true;
  boolean varianceTestPass  = true;
  boolean [] failures;

  float [] stats = {(float)extreme_min,(float)extreme_max,seasonMin,seasonMax,deltaMin,deltaMax,varianceMin,varianceMax};

  if (values[i] == -9999)
  {
    failures = new boolean [] {xtremeTestPass,seasonTestPass,deltaTestPass,varianceTestPass};
    values_qc[i] = new Object [] {failures,stats};
    continue;
  }

  // Extreme test.
  if (values[i] > extreme_max || values[i] < extreme_min)
  {
    xtremeTestPass = false;
        }
  // Seasonal test.
  if ((seasonValue != null) && (Math.abs(values[i] - seasonMean) > (seasonThreshhold)))
  {
    seasonTestPass = false;
  }

  // Variance test.

  int key = getVarianceQueryKey(site_code[i],dt_values[i],types);

        String valString = (String)(varianceMap.get(key + ""));

        if (valString != null)
        {
          float varianceVal = Float.valueOf(valString).floatValue();
          if ((varianceValue != null) && (Math.abs(varianceVal - varianceMean) > (varianceThreshhold)))
          {
            varianceTestPass = false;
          }
        }

  // Delta Test.

  //Can't do delta test because there is no last value.
  if ( i == 0)
        {
    failures = new boolean [] {xtremeTestPass,seasonTestPass,deltaTestPass,varianceTestPass};
    values_qc[i] = new Object [] {failures,stats};
          continue;
        }

  //Need either 15, 30, or 45 minute interval to work with.
  //Right now, I am only doing the 15 minute test!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
  if (minute_interval != 15 && minute_interval != 30 && minute_interval != 45)
        {
    failures = new boolean [] {xtremeTestPass,seasonTestPass,deltaTestPass,varianceTestPass};
    values_qc[i] = new Object [] {failures,stats};
    continue;
        }

  //Need either value to be -9999.
  if ( values[ i ] == -9999 || values[ i -1 ] == -9999)
        {
    failures = new boolean [] {xtremeTestPass,seasonTestPass,deltaTestPass,varianceTestPass};
    values_qc[i] = new Object [] {failures,stats};
    continue;
        }

        //Do not do delta test, if i - 1 failed too.
        boolean [] previous = (boolean [])(((Object []) values_qc[i - 1])[0]);
        if (previous[0] == false || previous[1] == false || previous[2] == false)
        {
    failures = new boolean [] {xtremeTestPass,seasonTestPass,deltaTestPass,varianceTestPass};
    values_qc[i] = new Object [] {failures,stats};
    continue;
        }

  double delta = values[ i ] - values[ i -1 ];

  if ((deltaValue != null) && (Math.abs(delta - deltaMean) > (deltaThreshhold)))
  {
    deltaTestPass = false;
  }

  failures = new boolean [] {xtremeTestPass,seasonTestPass,deltaTestPass,varianceTestPass};
  values_qc[i] = new Object [] {failures,stats};

      }

      Dimension index = new Dimension( IDataConst.DIM_INDEX, size );
      Dimension[] dims = { index };

      Variable qcVar = new Variable( (String)qcNameTable.get(types), dims, values_qc );
//    Do we need this?????
//      dbfields.setAttributes( qcVar );
      idataset.getDataSet().addVariable(qcVar);
    }
  }

  private Map buildQueryVarianceTable()
  {
    //This method is meant to get the variance for the last six hours for all fields for each time stamp for all site codes
    // in the dataset.

    //The results will go into a Map.
    Map varianceResults = new HashMap();

    DataSet ds = idataset.getDataSet();

    //Getting the time array
    Variable v = ds.findVariable(IDBDataConst.DB_TIMESTAMP);
    long [] dt_values = (long[])v.getData();

    //Getting the site code.
    String[] site_code = ((String [])(ds.findVariable(IDBDataConst.DB_SITE_CODE).getData()));

    //DB set up stuff.
    WxdbArchiveSetup wxdb_setup  = new WxdbArchiveSetup();
    String user = EnvironmentVariables.get("WXDB_DB_USER");
    wxdb_setup.setUser(user);
    String passwd = EnvironmentVariables.get("WXDB_DB_PASSWORD");
    wxdb_setup.setPassword(passwd);
    Connection dbConnection  = wxdb_setup.getConnection();

    DBFields dbfields = DBFields.getInstance();

    String [] fields = new String[] { IDBDataConst.DB_PRES, IDBDataConst.DB_TMPC, IDBDataConst.DB_DWPC, IDBDataConst.DB_UWND, IDBDataConst.DB_VWND,
      IDBDataConst.DB_SPED, IDBDataConst.DB_GUMS, IDBDataConst.DB_SRAD, IDBDataConst.DB_P15M, IDBDataConst.DB_P24M };

    //Start iterating through each field for a given SAMS station.

    for (int i = 0; i < dt_values.length; i++)
    {
      for (int j = 0; j < fields.length; j++)
      {
  String currrentField;
  String currentSamsStation = site_code[i];

  int scale;
  int fieldMax;
  int fieldMin;

  if (fields[j].equalsIgnoreCase(IDBDataConst.DB_UWND))
  {
    currrentField = "round(-sin((drct/10)*PI()/180)*sped)";
    scale    = dbfields.getFieldScale(IDBDataConst.DB_UWND);
    fieldMax = dbfields.getFieldMaxValue(IDBDataConst.DB_UWND) * scale;
    fieldMin = dbfields.getFieldMinValue(IDBDataConst.DB_UWND) * scale;
  }
  else if (fields[j].equalsIgnoreCase(IDBDataConst.DB_VWND))
  {
    currrentField = "round(-cos((drct/10)*PI()/180)*sped)";
    scale    = dbfields.getFieldScale(IDBDataConst.DB_VWND);
    fieldMax = dbfields.getFieldMaxValue(IDBDataConst.DB_VWND) * scale;
    fieldMin = dbfields.getFieldMinValue(IDBDataConst.DB_VWND) * scale;
  }
  else
  {
    currrentField = fields[j];
    scale    = dbfields.getFieldScale(currrentField);
    fieldMax = dbfields.getFieldMaxValue(currrentField) * scale;
    fieldMin = dbfields.getFieldMinValue(currrentField) * scale;
  }

  String sqlStatement2 = "select std(" + currrentField + "),avg(" + currrentField + "),count(*) "
      + " FROM range_surface_data where dt >= ? and dt < ? and site_code = ? and "
            + fieldMin + " <= "+ currrentField +" and "+ fieldMax + " >= " + currrentField;

  ResultSet dataRs             = null;
  PreparedStatement dataSelect = null;

  int   count  = 0;
  float stddev = 0;
  float mean   = 0;

  try
  {
    dataSelect = dbConnection.prepareStatement(sqlStatement2);

    Timestamp ts1 = new java.sql.Timestamp((dt_values[i] - SIX_HOURS) * 1000);
    Timestamp ts2 = new java.sql.Timestamp((dt_values[i]) * 1000);

    String debuggablets1 = ts1.toString();
    String debuggablets2 = ts2.toString();

    dataSelect.setTimestamp(1,ts1);
    dataSelect.setTimestamp(2,ts2);
    dataSelect.setString(3,currentSamsStation);

    dataRs = dataSelect.executeQuery();

    //Determine if there is enough data in the six hour window to go on.
    //Remember Scott S. wants 90% valid data in the six hour window to go on.

    if (dataRs.next())
    {
      stddev   = dataRs.getFloat(1)/(float)scale;
      mean     = dataRs.getFloat(2)/(float)scale;
      count    = dataRs.getInt(3);
    }

    //There are not enough obs. Assuming 4 observations per hour. Going to have to speical case SAMS 1, etc.
    if (count < MINIMUM_COUNT) continue;

    dataRs.close();
    dataRs = null;

    dataSelect.close();

    dataSelect = null;
        }
  catch (SQLException ex)
  {
    Log.error("Could not execute query: " + sqlStatement2, ex);
  }
  finally
  {
    if (dataRs != null)
    {
      try { dataRs.close(); } catch (SQLException ignore) {}
      dataRs = null;
    }
    if (dataSelect != null)
    {
      try{ dataSelect.close(); } catch (SQLException ignore) {}
      dataSelect = null;
    }
  }

//	float value[] = {(stddev*stddev),mean};

  int key = getVarianceQueryKey(currentSamsStation,dt_values[i],fields[j]);

  varianceResults.put(key + "",(stddev*stddev) + "");
      }
    }
      //add variance to map for given site code time and field.
    return varianceResults;
  }

  private static int getVarianceQueryKey(String site_code, long dt_value, String field )
  {
    String key = site_code + dt_value + field;
    return key.hashCode();
  }
}


