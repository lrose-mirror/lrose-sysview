// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:34:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  PseudoSurfaceSample
//
//  $Id: PseudoSurfaceSample.java,v 1.10 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import java.lang.reflect.*;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *  This class represents a single pseudo surface observation.
 */
public class PseudoSurfaceSample implements ISample
{
  private long dt;
  private String site_code;
  private int runtime;
  private int site_datatype_id;
  private double latitude;
  private double longitude;
  private int elevation;
  private double pres;
  private double tmpc;
  private double dwpc;
  private double drct;
  private double sped;
  private double p01m;

  /**
   *  Create a new PseudoSurfaceSample
   */
  public PseudoSurfaceSample( long dt, String site_code, int runtime, double latitude,
                              double longitude, int elevation, int site_datatype_id,
                              double pres, double tmpc, double dwpc, double drct,
                              double sped, double p01m )
  {
    this.dt = dt;
    this.site_code = site_code;
    this.runtime = runtime;
    this.latitude = latitude;
    this.longitude = longitude;
    this.elevation = elevation;
    this.site_datatype_id = site_datatype_id;
    this.pres = pres;
    this.tmpc = tmpc;
    this.dwpc = dwpc;
    this.drct = drct;
    this.sped = sped;
    this.p01m = p01m;
  }

  /**
   *  Get a string representation for this observation.
   */
  public String toString()
  {
    return new String( "Surface: dt=" + ( new CalendarWrapper( dt ) ) +
                       " site_code=" + site_code +
                       " runtime=" + runtime +
                       " latitude=" + latitude +
                       " longitude=" + longitude +
                       " elevation=" + elevation +
                       " site_datatype_id=" + site_datatype_id +
                       " pres=" + pres +
                       " tmpc=" + tmpc +
                       " dwpc=" + dwpc +
                       " drct=" + drct +
                       " sped=" + sped +
                       " p01m=" + p01m );
  }

  /**
   *
   */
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
      else if(fieldName.equals("runtime"))
      {
        value = runtime+"";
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
      else if(fieldName.equals("p01m"))
      {
        return new Double(p01m);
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

  public void setRuntime( int newRuntime )
  {
    runtime = newRuntime;
  }

  public int getRuntime()
  {
    return runtime;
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

  public void setPres( double newPres )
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

  public void setP01m(double newP01m)
  {
    p01m = newP01m;
  }

  public double getP01m()
  {
    return p01m;
  }
}


