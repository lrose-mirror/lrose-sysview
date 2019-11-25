// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:33:50 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  RangeSurfaceSample
//
//  $Id: RangeSurfaceSample.java,v 1.9 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import edu.ucar.rap.util.time.CalendarWrapper;
import java.lang.reflect.Field;

public class RangeSurfaceSample implements ISample
{
  private long dt;
  private String site_code;
  private double latitude;
  private double longitude;
  private int elevation;
  private int site_datatype_id;
  private double pres;
  private double tmpc;
  private double dwpc;
  private double drct;
  private double sped;
  private double gums;
  private double wstd;
  private double srad;
  private double p15m;
  private double p24m;

  public RangeSurfaceSample( long dt, String site_code, double latitude,
                        double longitude, int elevation, int site_datatype_id,
                        double pres, double tmpc, double dwpc, double drct,
                        double sped, double gums, double wstd, double srad,
                        double p15m, double p24m )
  {
    this.dt = dt;
    this.site_code = site_code;
    this.latitude = latitude;
    this.longitude = longitude;
    this.elevation = elevation;
    this.site_datatype_id = site_datatype_id;
    this.pres = pres;
    this.tmpc = tmpc;
    this.dwpc = dwpc;
    this.drct = drct;
    this.sped = sped;
    this.gums = gums;
    this.wstd = wstd;
    this.srad = srad;
    this.p15m = p15m;
    this.p24m = p24m;
  }

  public String toString()
  {
    return new String( "RangeSurface: dt=" + ( new CalendarWrapper( dt ) ) +
                       " site_code=" + site_code +
                       " latitude=" + latitude +
                       " longitude=" + longitude +
                       " elevation=" + elevation +
                       " site_datatype_id=" + site_datatype_id +
                       " pres=" + pres +
                       " tmpc=" + tmpc +
                       " dwpc=" + dwpc +
                       " drct=" + drct +
                       " sped=" + sped +
                       " gums=" + gums +
                       " wstd=" + wstd +
                       " srad=" + srad +
                       " p15m=" + p15m +
                       " p24m=" + p24m );
  }

  public String formatString(String s, int n)
  {
    if(s == null )
    {
      s = "";
    }

    while(s.length() < n)
    {
      s += " ";
    }

    return s.substring(0, n);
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
      else if(fieldName.equals("pres"))
      {
        return new Double(pres);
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
      else if(fieldName.equals("wstd"))
      {
        return new Double(wstd);
      }
      else if(fieldName.equals("srad"))
      {
        return new Double(srad);
      }
      else if(fieldName.equals("p15m"))
      {
        return new Double(p15m);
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

  public void setPres(double newPres)
  {
    pres = newPres;
  }

  public double getPres()
  {
    return pres;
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

  public void setWstd(double newWstd)
  {
    wstd = newWstd;
  }

  public double getWstd()
  {
    return wstd;
  }

  public void setSrad(double newSrad)
  {
    srad = newSrad;
  }

  public double getSrad()
  {
    return srad;
  }

  public void setP15m(double newP15m)
  {
    p15m = newP15m;
  }

  public double getP15m()
  {
    return p15m;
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


