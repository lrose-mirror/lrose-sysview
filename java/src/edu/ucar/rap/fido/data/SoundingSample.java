// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:36:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SoundingSample
//
//  $Id: SoundingSample.java,v 1.8 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *  This class represents a single sounding sample.
 */
public class SoundingSample implements ISample
{
  private long dt;
  private String site_code;
  private double latitude;
  private double longitude;
  private int elevation;
  private int site_datatype_id;
  private double [] pres = null;
  private double [] tmpc = null;
  private double [] dwpc = null;
  private double [] drct = null;
  private double [] sped = null;
  private int [] hght = null;

  /**
   *  Create a new SoundingSample instance.
   */
  public SoundingSample()
  {
  }

  /**
   *  Create a new SoundingSample instance.
   */
  public SoundingSample( long dt, String site_code, double latitude,
                         double longitude, int elevation, int site_datatype_id )
  {
    this.dt = dt;
    this.site_code = site_code;
    this.latitude = latitude;
    this.longitude = longitude;
    this.elevation = elevation;
    this.site_datatype_id = site_datatype_id;
  }

  /**
   *  Get a string representation for this sample.
   */
  public String toString()
  {
    StringBuffer buf = new StringBuffer();
    buf.append( "Sounding: site_code=" + site_code + " dt=" + ( new CalendarWrapper( dt ) ) + " lat="
                + latitude + " lon=" + longitude +
                " elev=" + elevation + " num=" + pres.length + "\n" );
    buf.append( "\thght \tpres \ttmpc \tdpwc \tdrct \tsped\n" );
    for( int i = 0; i < pres.length; i++ )
    {
      buf.append( "\t" + hght[ i ] + "\t" + pres[ i ] + "\t" + tmpc[ i ] + "\t" + dwpc[ i ] + "\t" +
                  drct[ i ] + "\t" + sped[ i ] + "\n" );
    }
    return buf.toString();
  }

  public String toString(String[] fieldNames, int fieldWidth)
  {
    StringBuffer buffer = new StringBuffer();

    for(int h = 0; h < hght.length; h++)  // loop over the vertical column
    {
      for(int i = 0; i < fieldNames.length; i++)  // loop over the fields
      {
        String fieldName = fieldNames[i];

        printField(fieldName, fieldWidth, buffer, h);
      }

      buffer.append("\n");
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

  public void printField(String fieldName, int fieldWidth, StringBuffer buffer, int index)
  {
    try
    {
      if(fieldName.equals("site_code"))
      {
        buffer.append(formatString(site_code, fieldWidth));
      }
      else if(fieldName.equals("dt"))
      {
        buffer.append(formatString(new CalendarWrapper(dt).toString(), fieldWidth));
      }
      else if(fieldName.equals("elevation"))
      {
        buffer.append(formatString(elevation+"", fieldWidth));
      }
      else if(fieldName.equals("site_datatype_id"))
      {
        buffer.append(formatString(site_datatype_id + "", fieldWidth));
      }
      else if(fieldName.equals("latitude"))
      {
        buffer.append(formatString(latitude+"", fieldWidth));
      }
      else if(fieldName.equals("longitude"))
      {
        buffer.append(formatString(longitude+"", fieldWidth));
      }
      else
      {
        double[] fieldValues = (double[]) getFieldValue(fieldName);

        buffer.append(formatString(""+fieldValues[index], fieldWidth));
      }
    }
    catch(Throwable t)
    {
      /* print the missing value */
      buffer.append(formatString("-9999.0", fieldWidth));
    }
  }

  public Object getFieldValue(String fieldName)
  {
    if(fieldName.equals("hght"))
    {
      return hght;
    }
    else if(fieldName.equals("tmpc"))
    {
      return tmpc;
    }
    else if(fieldName.equals("pres"))
    {
      return pres;
    }
    else if(fieldName.equals("dwpc"))
    {
      return dwpc;
    }
    else if(fieldName.equals("sped"))
    {
      return sped;
    }
    else if(fieldName.equals("drct"))
    {
      return drct;
    }
    else
    {
      return null;
    }
  }

  /**
   *  Set the timestamp.
   */
  public void setDt( long newDt )
  {
    dt = newDt;
  }

  /**
   *  Get the timestamp.
   */
  public long getDt()
  {
    return dt;
  }

  /**
   *  Set the site code.
   */
  public void setSiteCode( String newSite_code )
  {
    site_code = newSite_code;
  }

  /**
   *  Get the site code.
   */
  public String getSiteCode()
  {
    return site_code;
  }

  /**
   *  Set the latitude.
   */
  public void setLatitude( double newLatitude )
  {
    latitude = newLatitude;
  }

  /**
   *  Get the latitude.
   */
  public double getLatitude()
  {
    return latitude;
  }

  /**
   *  Set the longitude.
   */
  public void setLongitude( double newLongitude )
  {
    longitude = newLongitude;
  }

  /**
   *  Get the longitude.
   */
  public double getLongitude()
  {
    return longitude;
  }

  /**
   *  Set the elevation.
   */
  public void setElevation( int newElevation )
  {
    elevation = newElevation;
  }

  /**
   *  Get the elevation.
   */
  public int getElevation()
  {
    return elevation;
  }

  /**
   *  Set the site datatype id.
   */
  public void setSiteDatatypeId( int newSite_datatype_id )
  {
    site_datatype_id = newSite_datatype_id;
  }

  /**
   *  Get the site datatype id.
   */
  public int getSiteDatatypeId()
  {
    return site_datatype_id;
  }

  /**
   *  Set the pressures.
   */
  public void setPres( double [] newPres )
  {
    this.pres = newPres;
  }

  /**
   *  Get the pressures.
   */
  public double [] getPres()
  {
    return pres;
  }

  /**
   *  Set the temperatures.
   */
  public void setTmpc( double [] newTmpc )
  {
    this.tmpc = newTmpc;
  }

  /**
   *  Get the temperatures.
   */
  public double [] getTmpc()
  {
    return tmpc;
  }

  /**
   *  Set the dewpoints.
   */
  public void setDwpc( double [] newDwpc )
  {
    this.dwpc = newDwpc;
  }

  /**
   *  Get the dewpoints.
   */
  public double [] getDwpc()
  {
    return dwpc;
  }

  /**
   *  Set the wind directions.
   */
  public void setDrct( double [] newDrct )
  {
    this.drct = newDrct;
  }

  /**
   *  Get the wind directions.
   */
  public double [] getDrct()
  {
    return drct;
  }

  /**
   *  Set the wind speeds.
   */
  public void setSped( double [] newSped )
  {
    this.sped = newSped;
  }

  /**
   *  Get the wind speeds.
   */
  public double [] getSped()
  {
    return sped;
  }

  /**
   *  Set the heights.
   */
  public void setHght( int [] newHght )
  {
    this.hght = newHght;
  }

  /**
   *  Get the heights.
   */
  public int [] getHght()
  {
    return hght;
  }

}


