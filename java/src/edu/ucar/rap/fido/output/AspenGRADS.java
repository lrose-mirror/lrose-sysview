// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:39:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.output;

/**
 * Title:        ATEC Java Developemnt
 * Description:
 * Company:      UCAR
 * @author Julien Chastang
 * @version 1.0
 */

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.db.*;
import edu.ucar.rap.util.log.*;

import java.util.*;
import java.text.*;

import edu.ucar.rap.xml.EnvironmentVariables;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.unit.DerivedFields;
import edu.ucar.rap.util.io.ProcessInputWriter;
import edu.ucar.rap.util.io.ProcessOutputReader;
import java.io.*;

public class AspenGRADS
{
  private final static String NEWLINE_SEPARATOR = System.getProperty( "line.separator" );

  private IDataSet  idataset;
  private int       seconds_between_levels;
  private String    aspen_command = EnvironmentVariables.get( "ASPEN_QC","/home/4dwx/bin/AspenQC ");
  private String [] csvStrings;
  private boolean   isEnglish = false;
  protected DecimalFormat numberFormat = new DecimalFormat("###.##");


//  public AspenGRADS(IDataSet ids, int seconds)
//  {
//    idataset = ids;
//    seconds_between_levels = seconds;
//    csvStrings = this.get_CSV_Strings();
//  }
//
  public AspenGRADS(IDataSet ids, int seconds, boolean isEnglishUnits)
  {
    idataset = ids;
    seconds_between_levels = seconds;
    this.isEnglish = isEnglishUnits;
    csvStrings = this.get_CSV_Strings();
  }

  public void aspenQC()
  {
    Iterator it = (idataset).iterator();
    while( it.hasNext() )
    {
      Object o = it.next();
      DataSetAdapter s = (DataSetAdapter) o;
//        Log.info( s.toAspenQcString());
      String csv = this.get_CSV_String(s);
//        Log.info("About to output an unQCed sounding in Aspen format.");
//        Log.info( csv );//s.toAspenQcString() );
      String csv_qc = this.makeQC_String(csv, " -e");
//        Log.info("Outputting Aspen results.");
//        Log.info( csv_qc );
      updateDataSet( s, csv_qc );
    }
  }

  public String [] getCsv_Strings()
  {
    return csvStrings;
  }

  private String [] get_CSV_Strings()
  {
    String s[];

    Vector v = new Vector();

    Iterator it = (idataset).iterator();
    while( it.hasNext() )
    {
      Object o = it.next();
      DataSetAdapter dsa = (DataSetAdapter) o;
      v.add(get_CSV_String( dsa ));
    }

    s = new String[v.size()];

    for (int i = 0; i < v.size(); i++)
    {
      s[i] = (String)v.elementAt(i);
    }
    return s;
  }

  private String get_CSV_String(DataSetAdapter dsa)
  {
    DataSet d = dsa.getDataSet();

    Long dt = (Long)dsa.get( IDBDataConst.DB_TIMESTAMP );

    CalendarWrapper c = new CalendarWrapper(dt.longValue());

//  FileFormat,CSV
//  Year,2001
//  Month,03
//  Day,06
//  Hour,11
//  Minute,05
//  Second,00
//  Pressure,,"units=mb"
//  Temperature,,"units=deg C"
//  RH,,"units=%"
//  Speed,,"units=m/s"
//  Direction,,"units=deg"
//  Latitude,32.9000,"units=deg"
//  Longitude,-106.1000,"units=deg"
//  Altitude,1251.0,"units=m"
//  Ascending,"true"
//  Comments,""
//  DataType,""
//  EquipmentType,"0"
//  PlatformType,""
//  ProjectId,""
//  PtuWindTimeDiff,"0"
//  RadiationCorr,"0"
//  TrackingType,"19"
//  SondeId,""
//  Operator,""
//  Fields,Time,Pressure,Temperature,RH,Speed,Direction,Latitude,Longitude,Altitude,Dewpoint,Uwnd,Vwnd,Ascent
//  Units,sec,mb,deg C,%,m/s,deg,deg,deg,m,deg C,m/s,m/s,m/s


    StringBuffer buf = new StringBuffer();
    String s = new String();
    s += "FileFormat,CSV" + NEWLINE_SEPARATOR;
    s += "Year,"+c.getYear() + NEWLINE_SEPARATOR;
    s += "Month,"+c.getMonth() + NEWLINE_SEPARATOR;
    s += "Day,"+c.getDay() + NEWLINE_SEPARATOR;
    s += "Hour,"+c.getHour() + NEWLINE_SEPARATOR;
    s += "Minute,"+c.getMinute() + NEWLINE_SEPARATOR;
    s += "Second,"+c.getSecond() + NEWLINE_SEPARATOR;
    s += "Pressure" + NEWLINE_SEPARATOR;
    s += "Temperature" + NEWLINE_SEPARATOR;
    s += "RH" + NEWLINE_SEPARATOR;
    s += "Speed" + NEWLINE_SEPARATOR;
    s += "Direction" + NEWLINE_SEPARATOR;
    s += "Latitude,"  + ((Double)dsa.get("latitude")).doubleValue()  + ",\"units=deg\"" + NEWLINE_SEPARATOR;
    s += "Longitude," + ((Double)dsa.get("longitude")).doubleValue() + ",\"units=deg\"" + NEWLINE_SEPARATOR;
    if (this.isEnglish)
    {
      s += "Altitude,"  + ((Integer)dsa.get("elevation")).intValue()  + ",\"units=feet\"" + NEWLINE_SEPARATOR;
    }
    else
    {
      s += "Altitude,"  + ((Integer)dsa.get("elevation")).intValue()  + ",\"units=m\"" + NEWLINE_SEPARATOR;
    }
    s += "Ascending,\"true\"" + NEWLINE_SEPARATOR;
    s += "Comments" + NEWLINE_SEPARATOR;
    s += "DataType" + NEWLINE_SEPARATOR;
    s += "EquipmentType" + NEWLINE_SEPARATOR;
    s += "PlatformType" + NEWLINE_SEPARATOR;
    s += "ProjectId" + NEWLINE_SEPARATOR;
    s += "PtuWindTimeDiff" + NEWLINE_SEPARATOR;
    s += "RadiationCorr" + NEWLINE_SEPARATOR;
    s += "TrackingType" + NEWLINE_SEPARATOR;
    s += "SondeId" + NEWLINE_SEPARATOR;
    s += "Operator" + NEWLINE_SEPARATOR;
    s += "Fields,Time,Pressure,Temperature,RH,Speed,Direction,Latitude,Longitude,Altitude,Dewpoint,Uwnd,Vwnd,Ascent" + NEWLINE_SEPARATOR;
    if (this.isEnglish)
    {
      s += "Units,sec,psi,deg F,%,mph,deg,deg,deg,feet,deg F,mph,mph,mph " + NEWLINE_SEPARATOR;
    }
    else
    {
      s += "Units,sec,mb,deg C,%,m/s,deg,deg,deg,m,deg C,m/s,m/s,m/s " + NEWLINE_SEPARATOR;
    }
//    s += "Fields,Time,Pressure,Temperature,RH,Speed,Direction\n";
//    s += "Units,sec,mb,deg C,deg C,m/s,deg\n";

    double [] pres = (double[])dsa.get( IDBDataConst.DB_PRES );
    double [] tmpc = (double[])dsa.get( IDBDataConst.DB_TMPC );
    double [] dwpc = (double[])dsa.get( IDBDataConst.DB_DWPC );
    double [] rh =    DerivedFields.calcRelativeHumidity((double[])dsa.get( IDBDataConst.DB_TMPC ),(double[])dsa.get( "dwpc" ));
    double [] sped = (double[])dsa.get( IDBDataConst.DB_SPED );
    double [] drct = (double[])dsa.get( IDBDataConst.DB_DRCT );

    for( int i = 0; i < pres.length && i < sped.length && i < drct.length; i++ )
    {
      String pressure    = numberFormat.format(pres[i]);
      String temperature = numberFormat.format(tmpc[i]);
      String dewpoint    = numberFormat.format(dwpc[i]);
      String relativeH   = numberFormat.format(rh[i]);
      String speed       = numberFormat.format(sped[i]);
      String direction   = numberFormat.format(drct[i]);

      s += "Data, " + i*seconds_between_levels + "," + pressure + "," + temperature + "," + relativeH + "," + speed + "," +
                 direction +  ",-9999,-9999,-9999," + dewpoint + ",-9999,-9999,-9999" + NEWLINE_SEPARATOR;
    }

    return s;
  }

  public String [] getWMO_QC()
  {
    String s [] = new String[csvStrings.length];
    for (int i =0; i < csvStrings.length; i++)
    {
      s[i] = makeQC_String(csvStrings[i], " -w");
    }
    return s;
  }

  public String [] getClass_QC()
  {
    String s [] = new String[csvStrings.length];
    for (int i =0; i < csvStrings.length; i++)
    {
      s[i] = makeQC_String(csvStrings[i], " -c");
    }
    return s;
  }

//  public String [] getCSV_QC()
//  {
//    String s [] = new String[csvStrings.length];
//    for (int i =0; i < csvStrings.length; i++)
//    {
//      s[i] = makeQC_String(csvStrings[i], " -e");
//    }
//    return s;
//  }

  public String [] getCSV_QC()
  {
    String s[];
    Vector v = new Vector();

    this.aspenQC();

    Iterator it = (idataset).iterator();

    while( it.hasNext() )
    {
      Object o = it.next();
      DataSetAdapter dsa = (DataSetAdapter) o;
      v.add(get_CSV_String( dsa ));
    }

    s = new String[v.size()];

    for (int i = 0; i < v.size(); i++)
    {
      s[i] = (String)v.elementAt(i);
    }
    return s;
  }

  // Ask DL about IDataConst from sped,drct,etc.. and "aspen_option"

  private String makeQC_String( String aspenCSVstring, String aspen_option )
  {
    String cmd = aspen_command + aspen_option;

    Process subprocess;

    try
    {
      subprocess = Runtime.getRuntime().exec(cmd);
      StringBuffer stdout = new StringBuffer();
      StringBuffer stderr = new StringBuffer();
      ProcessOutputReader stdoutReader = new ProcessOutputReader( subprocess.getInputStream(),stdout );
      stdoutReader.start();
      ProcessOutputReader stderrReader = new ProcessOutputReader( subprocess.getErrorStream(),stderr );
      stderrReader.start();

      char c = '\u0004';
      //sb.append(c);
      aspenCSVstring += c;

      //System.out.println(aspenCSVstring);
      ProcessInputWriter writer = new ProcessInputWriter( subprocess.getOutputStream(), aspenCSVstring );

      writer.start();

      try
      {
        // waitFor does not accept a timeout value. In order to
        // implement a timeout you'd have to spawn another thread
        // which would interrupt this thread.
        // subprocess.waitFor();
        // stdoutReader.join();
        // stderrReader.join();
        writer.join();
        subprocess.waitFor();
        Thread.sleep(500);
        //System.out.println( "TEST: " + stdoutReader );
      }
      catch (InterruptedException e)
      {
        Log.error("aspenQC: interrupted while waiting for subprocess",e);
      }

      if (subprocess.exitValue() != 0 || (stderr.length() > 0 && stderr.toString().trim().length() > 0))
      //if ((stderr.length() > 0 && stderr.toString().trim().length() > 0))
      {
        //Log.error("InOutTest: subprocess exit value=" + subprocess.exitValue() + " stderr.length()=" + stderr.length(), null);
        Log.error("aspenQC: subprocess stdout=" + stdout.toString(), null);
        Log.error("aspenQC: subprocess stderr=" + stderr.toString(), null);
      }
      return stdoutReader.toString();
    }
    catch (Throwable t)
    {
      Log.error("aspenQC: exec of " + cmd, t);
    }
    return null;
  }

  private void updateDataSet( DataSetAdapter dsa, String qcdSounding )
  {
    try
    {
      StringReader sr = new StringReader( qcdSounding );
      BufferedReader br = new BufferedReader( sr );
      String line = null;
      while( ( line = br.readLine() ) != null )
      {
        if( line.indexOf( "Units," ) != -1 )
        {
          break;
        }
      }
      //         0      1         2        3   4      5         6         7        8        9      10   11    12
      // Fields,Time,Pressure,Temperature,RH,Speed,Direction,Latitude,Longitude,Altitude,Dewpoint,Uwnd,Vwnd,Ascent
      // Data,2960.0,73.50,-67.24,,,,,,18121.1,,,,5.55
      int numFields = 13;
      Vector [] vectors = new Vector[ numFields ];

      for (int i =0; i < numFields; i++)
      {
        vectors[i] = new Vector();
      }

      while( ( line = br.readLine() ) != null )
      {
        StringTokenizer toke = new StringTokenizer( line, ",", true );
        // Getting rid of "Data String"
        if (toke.hasMoreTokens()) {toke.nextToken();} else {continue;}
        // Getting rid of of first comma
        if (toke.hasMoreTokens()) {toke.nextToken();} else {continue;}

        Vector v = new Vector();
        while (toke.hasMoreTokens())
        {
          String s = toke.nextToken();
          if (s.equals(","))
          {
            //You have an empty value
            v.add(new Double("-9999"));

            if (!(toke.hasMoreTokens()))
            {
              //You just read the last token and it is a comma so add -9999
              v.add(new Double("-9999"));
              continue;
            }
          }
          else
          {
            // Getting value and getting rid of next comma delimeter.
      if ((s.equalsIgnoreCase("nan")) || (s.equalsIgnoreCase("-nan")) || (s.equalsIgnoreCase("inf")) || (s.equalsIgnoreCase("-inf")))
      {
        v.add(new Double("-9999"));
      }
      else
      {
        v.add(new Double(s));
      }

            if (toke.hasMoreTokens()) {toke.nextToken();} else {continue;}
          }
        }

        while (v.size() < numFields)
        {
          v.add(new Double("-9999"));
        }

        for (int i =0; i < numFields; i++)
        {
          vectors[i].add(v.elementAt(i));
        }
      }

      //         0      1         2        3   4      5         6         7        8        9      10   11    12
      // Fields,Time,Pressure,Temperature,RH,Speed,Direction,Latitude,Longitude,Altitude,Dewpoint,Uwnd,Vwnd,Ascent
      // Data,2960.0,73.50,-67.24,,,,,,18121.1,,,,5.55



      setDoubleVectorToDataSet( vectors[ 1 ], IDBDataConst.DB_PRES, dsa );
      setDoubleVectorToDataSet( vectors[ 2 ], IDBDataConst.DB_TMPC, dsa );
      setDoubleVectorToDataSet( vectors[ 8 ], IDBDataConst.DB_HGHT, dsa );
      setDoubleVectorToDataSet( vectors[ 9 ], IDBDataConst.DB_DWPC, dsa );
      setDoubleVectorToDataSet( vectors[ 5 ], IDBDataConst.DB_DRCT, dsa );
      setDoubleVectorToDataSet( vectors[ 4 ], IDBDataConst.DB_SPED, dsa );
    }
    catch( Throwable t )
    {
      Log.error( "CQDecorator.updateSoundingDataSet", t );
    }
  }

  private void setDoubleVectorToDataSet( Vector v, String name, DataSetAdapter dsa )
  {
    double [] da = new double[ v.size() ];
    int size = v.size();
    for( int j = 0; j < v.size(); j++ )
    {
      Double d = (Double)v.get( j );
      da[ j ] = d.doubleValue();
    }
    dsa.set( name, da );
  }
}


