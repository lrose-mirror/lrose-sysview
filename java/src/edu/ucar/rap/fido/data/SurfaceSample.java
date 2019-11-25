// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:34:2 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.data;

import java.lang.reflect.*;
import edu.ucar.rap.util.time.CalendarWrapper;

public class SurfaceSample implements ISample
{
  private String site_code;
  private double dwpc;
  private double gums;
  private double latitude;
  private double longitude;
  private double altm;
  private double drct;
  private long dt;
  private double p01m;
  private double p24m;
  private double pmsl;
  private double sped;
  private double tmpc;
  private double vsbk;
  private int site_datatype_id;
  private int elevation;

  public SurfaceSample( long dt, String site_code, double latitude,
                        double longitude, int elevation, int site_datatype_id,
                        double vsbk, double pmsl, double altm, double tmpc,
                        double dwpc, double drct, double sped, double gums,
                        double p01m, double p24m )
  {
    this.dt = dt;
    this.site_code = site_code;
    this.latitude = latitude;
    this.longitude = longitude;
    this.elevation = elevation;
    this.site_datatype_id = site_datatype_id;
    this.vsbk = vsbk;
    this.pmsl = pmsl;
    this.altm = altm;
    this.tmpc = tmpc;
    this.dwpc = dwpc;
    this.drct = drct;
    this.sped = sped;
    this.gums = gums;
    this.p01m = p01m;
    this.p24m = p24m;
  }

  public String toString()
  {
    return new String( "Surface: dt=" + ( new CalendarWrapper( dt ) ) +
                       " site_code=" + site_code +
                       " latitude=" + latitude +
                       " longitude=" + longitude +
                       " elevation=" + elevation +
                       " site_datatype_id=" + site_datatype_id +
                       " vsbk=" + vsbk +
                       " pmsl=" + pmsl +
                       " altm=" + altm +
                       " tmpc=" + tmpc +
                       " dwpc=" + dwpc +
                       " drct=" + drct +
                       " sped=" + sped +
                       " gums=" + gums +
                       " p01m=" + p01m +
                       " p24m=" + p24m );
  }

  public String toString(String[] fieldNames, int fieldWidth)
  {
    StringBuffer buffer = new StringBuffer();

    for(int i = 0; i < fieldNames.length; i++)
    {
      String fieldName = fieldNames[i];

      printField(fieldName, fieldWidth, buffer);
    }

    return buffer.toString();
  }

  public String formatString(String s, int n)
  {
    if(s == null ) s = "";

    while(s.length() < n)
    {
      s += " ";
    }

    return s.substring(0, n);
  }

  public void printField(String fieldName, int fieldWidth, StringBuffer buffer)
  {
    try
    {
      String value = "-9999.0";

      if(fieldName.equals("site_code"))
      {
        value = site_code;
      }
      else if(fieldName.equals("dt"))
      {
        value = new CalendarWrapper(dt).toString();
      }
      else if(fieldName.equals("elevation"))
      {
        value = elevation+"";
      }
      else if(fieldName.equals("site_datatype_id"))
      {
        value = site_datatype_id+"";
      }
      else
      {
        value = ((Double)getFieldValue(fieldName)).doubleValue() + "";
      }

      buffer.append(formatString(value, fieldWidth));
    }
    catch(Throwable t)
    {
      buffer.append(formatString("-9999.0", fieldWidth));
    }
  }

  public Object getFieldValue(String fieldName)
  {
    try
    {
      if(fieldName.equals("latitude"))
      {
        return new Double(latitude);
      }
      else if(fieldName.equals("longitude"))
      {
        return new Double(longitude);
      }
      else if(fieldName.equals("vsbk"))
      {
        return new Double(vsbk);
      }
      else if(fieldName.equals("tmpc"))
      {
        return new Double(tmpc);
      }
      else if(fieldName.equals("dwpc"))
      {
        return new Double(dwpc);
      }
      else if(fieldName.equals("drct"))
      {
        return new Double(drct);
      }
      else if(fieldName.equals("sped"))
      {
        return new Double(sped);
      }
      else if(fieldName.equals("gums"))
      {
        return new Double(gums);
      }
      else if(fieldName.equals("altm"))
      {
        return new Double(altm);
      }
      else if(fieldName.equals("pmsl"))
      {
        return new Double(pmsl);
      }
      else if(fieldName.equals("p24m"))
      {
        return new Double(p24m);
      }
      else
      {
        return new Double(-9999.0);
      }
    }
    catch(Throwable t)
    {
      /* return the missing value */
      return new Double(-9999.0);
    }
  }

  public void setDt(long newDt)
  {
    dt = newDt;
  }
  public long getDt()
  {
    return dt;
  }
  public void setSiteCode(String newSite_code)
  {
    site_code = newSite_code;
  }
  public String getSiteCode()
  {
    return site_code;
  }
  public void setLatitude(double newLatitude)
  {
    latitude = newLatitude;
  }
  public double getLatitude()
  {
    return latitude;
  }
  public void setLongitude(double newLongitude)
  {
    longitude = newLongitude;
  }
  public double getLongitude()
  {
    return longitude;
  }
  public void setElevation(int newElevation)
  {
    elevation = newElevation;
  }
  public int getElevation()
  {
    return elevation;
  }
  public void setSiteDatatypeId(int newSite_datatype_id)
  {
    site_datatype_id = newSite_datatype_id;
  }
  public int getSiteDatatypeId()
  {
    return site_datatype_id;
  }
  public void setVsbk(double newVsbk)
  {
    vsbk = newVsbk;
  }
  public double getVsbk()
  {
    return vsbk;
  }
  public void setPmsl(double newPmsl)
  {
    pmsl = newPmsl;
  }
  public double getPmsl()
  {
    return pmsl;
  }
  public void setAltm(double newAltm)
  {
    altm = newAltm;
  }
  public double getAltm()
  {
    return altm;
  }
  public void setTmpc(double newTmpc)
  {
    tmpc = newTmpc;
  }
  public double getTmpc()
  {
    return tmpc;
  }
  public void setDwpc(double newDwpc)
  {
    dwpc = newDwpc;
  }
  public double getDwpc()
  {
    return dwpc;
  }
  public void setDrct(double newDrct)
  {
    drct = newDrct;
  }
  public double getDrct()
  {
    return drct;
  }
  public void setSped(double newSped)
  {
    sped = newSped;
  }
  public double getSped()
  {
    return sped;
  }
  public void setGums(double newGums)
  {
    gums = newGums;
  }
  public double getGums()
  {
    return gums;
  }
  public void setP01m(double newP01m)
  {
    p01m = newP01m;
  }
  public double getP01m()
  {
    return p01m;
  }
  public void setP24m(double newP24m)
  {
    p24m = newP24m;
  }
  public double getP24m()
  {
    return p24m;
  }
}


