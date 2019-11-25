// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:33:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ProfilerSample
//
//  $Id: ProfilerSample.java,v 1.9 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *
 */
public class ProfilerSample implements ISample
{
  private long dt;
  private String site_code;
  private double latitude;
  private double longitude;
  private int elevation;
  private int site_datatype_id;
  private int [] selv = null;
  private double [] tmpc = null;
  private double [] wwnd = null;
  private double [] drct = null;
  private double [] sped = null;


  /**
   *  Create a new ProfilerSample instance.
   */
  public ProfilerSample()
  {
  }

  /**
   *  Create a new ProfilerSample instance.
   */
  public ProfilerSample( long dt, String site_code, double latitude,
                         double longitude, int elevation, int site_datatype_id )
  {
    this.dt = dt;
    this.site_code = site_code;
    this.latitude = latitude;
    this.longitude = longitude;
    this.elevation = elevation;
    this.site_datatype_id = site_datatype_id;
  }

  public String toString()
  {
    StringBuffer buf = new StringBuffer();
    buf.append( "Profiler: site_code=" + site_code + " dt=" + ( new CalendarWrapper( dt ) ) + " lat="
                + latitude + " lon=" + longitude +
                " elev=" + elevation + " numHeights=" + selv.length + "\n" );
    buf.append( "     selv" );
    if( tmpc != null ) buf.append( "\ttmpc " );
    if( wwnd != null ) buf.append( "\twnwd " );
    if( drct != null ) buf.append( "\tdrct " );
    if( sped != null ) buf.append( "\tsped " );
    buf.append( "\n" );
    for( int i = 0; i < selv.length; i++ )
    {
      buf.append( "     " + selv[ i ] );
      if( tmpc != null )
      {
        buf.append( "\t" + tmpc[ i ] );
      }
      if( wwnd != null )
      {
        buf.append( "\t" + wwnd[ i ] );
      }
      if( drct != null )
      {
        buf.append( "\t" + drct[ i ] );
      }
      if( sped != null )
      {
        buf.append( "\t" + sped[ i ] );
      }
      buf.append( "\n" );
    }
    return buf.toString();
  }

  public String toString(String[] fieldNames, int fieldWidth)
  {
    StringBuffer buffer = new StringBuffer();

    for(int h = 0; h < selv.length; h++)  // loop over the vertical column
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
      else if(fieldName.equals("selv"))
      {
        buffer.append(formatString(""+selv[index], fieldWidth));
      }
      else
      {
        double[] fieldValues = (double[]) getFieldValue(fieldName);

        buffer.append(formatString(""+fieldValues[index], fieldWidth));
      }
      //else if(fieldName.equals("tmpc") && tmpc != null)
      //{
        //buffer.append(formatString(""+tmpc[index], fieldWidth));
      //}
      //else if(fieldName.equals("wwnd") && wwnd != null)
      //{
        //buffer.append(formatString(""+wwnd[index], fieldWidth));
      //}
      //else if(fieldName.equals("drct") && drct != null)
      //{
        //buffer.append(formatString(""+drct[index], fieldWidth));
      //}
      //else if(fieldName.equals("sped") && sped != null)
      //{
        //buffer.append(formatString(""+sped[index], fieldWidth));
      //}
      //else
      //{
        //buffer.append(formatString("-9999.0", fieldWidth));
      //}
    }
    catch(Throwable t)
    {
      /* print the missing value */
      buffer.append(formatString("-9999.0", fieldWidth));
    }
  }

  public Object getFieldValue(String fieldName)
  {
    if(fieldName.equals("selv"))
    {
      return selv;
    }
    else if(fieldName.equals("tmpc"))
    {
      return tmpc;
    }
    else if(fieldName.equals("wwnd"))
    {
      return wwnd;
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

  public void setDt( long newDt )
  {
    dt = newDt;
  }

  public long getDt()
  {
    return dt;
  }

  public void setSiteCode( String newSite_code )
  {
    site_code = newSite_code;
  }

  public String getSiteCode()
  {
    return site_code;
  }

  public void setLatitude( double newLatitude )
  {
    latitude = newLatitude;
  }

  public double getLatitude()
  {
    return latitude;
  }

  public void setLongitude( double newLongitude )
  {
    longitude = newLongitude;
  }

  public double getLongitude()
  {
    return longitude;
  }

  public void setElevation( int newElevation )
  {
    elevation = newElevation;
  }

  public int getElevation()
  {
    return elevation;
  }

  public void setSiteDatatypeId( int newSite_datatype_id )
  {
    site_datatype_id = newSite_datatype_id;
  }

  public int getSiteDatatypeId()
  {
    return site_datatype_id;
  }

  public void setSelv( int [] newSelv )
  {
    this.selv = newSelv;
  }

  public int [] getSelv()
  {
    return selv;
  }

  public void setTmpc( double [] newTmpc )
  {
    this.tmpc = newTmpc;
  }

  public double [] getTmpc()
  {
    return tmpc;
  }

  public void setWwnd( double [] newWwnd )
  {
    this.wwnd = newWwnd;
  }

  public double [] getWwnd()
  {
    return wwnd;
  }

  public void setDrct( double [] newDrct )
  {
    this.drct = newDrct;
  }

  public double [] getDrct()
  {
    return drct;
  }

  public void setSped( double [] newSped )
  {
    this.sped = newSped;
  }

  public double [] getSped()
  {
    return sped;
  }
}


