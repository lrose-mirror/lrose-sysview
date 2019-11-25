// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:43:36 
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
import java.io.*;
import edu.ucar.rap.util.log.*;

public class AspenGRADSWriter implements IFileWriter
{
  public static final int WMO        = 0;
  public static final int CSV        = 1;
  public static final int CLASS      = 2;
  public static final int CSV_UNQCED = 3;

  public static final int DEFAULT_TIME_INTERVAL = 10;

  private int outputFormat;
  private FileWriter filewriter;
  private int seconds_between_levels;
  private boolean isEnglishUnits = false;

  //Instantiate with the kind of sounding you want.
  public AspenGRADSWriter( int outputFormat )
  {
    this.outputFormat = outputFormat;
    this.seconds_between_levels = DEFAULT_TIME_INTERVAL;
  }

  public AspenGRADSWriter( int outputFormat, boolean isEnglish )
  {
    this.outputFormat = outputFormat;
    this.seconds_between_levels = DEFAULT_TIME_INTERVAL;
    this.isEnglishUnits = isEnglish;
  }

  public AspenGRADSWriter( int outputFormat, int time_interval )
  {
    this.outputFormat = outputFormat;
    this.seconds_between_levels = time_interval;
  }

  public AspenGRADSWriter( int outputFormat, int time_interval, boolean isEnglish )
  {
    this.outputFormat = outputFormat;
    this.seconds_between_levels = time_interval;
    this.isEnglishUnits = isEnglish;
  }

  public boolean writeFile( String fileName, IDataSet ids )
  {
    try
    {
      filewriter = new FileWriter(fileName);
      AspenGRADS aspen = new AspenGRADS(ids, seconds_between_levels, isEnglishUnits );
      String s[] = null;
      switch( outputFormat )
      {
        case WMO        : s = aspen.getWMO_QC();      break;
        case CSV        : s = aspen.getCSV_QC();      break;
        case CLASS      : s = aspen.getClass_QC();    break;
        case CSV_UNQCED : s = aspen.getCsv_Strings(); break;
      }

      for (int i = 0; i < s.length; i++)
      {
        filewriter.write(s[i]);
      }
      filewriter.close();
    }
    catch (Exception ex)
    {
      Log.error("Could not write to file " + fileName, ex);
      return false;
    }

    return true;
  }
}


