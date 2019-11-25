// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:39:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.qc;

import java.util.Calendar;
import java.util.Date;


public class StatKeys
{

  public StatKeys()
  {
  }

  public static int getSeasonalKey(String site_code, int month, int hour_of_day, int dbFieldID)
  {
    String key = site_code +"|" + month + "|"+ hour_of_day +"|" +dbFieldID;
    return key.hashCode();
  }
  public static int getVarianceKey(String site_code, int field_id)
  {
    String key = site_code +"|"  + field_id;
    return key.hashCode();
  }
  public static int getDeltaKey(String site_code, int field_id, int minute_interval, int hour_of_day)
  {
    String key = site_code  + "|" + field_id  +"|" + minute_interval  + "|" + hour_of_day;
    return key.hashCode();
  }
}
