// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:36:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SatelliteSample
//
//  $Id: SatelliteSample.java,v 1.8 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;


import edu.ucar.rap.util.time.CalendarWrapper;

public class SatelliteSample
{
  long dt;
  double [] latitude;
  double [] longitude;
  double [][] temperature;
  double [][] albedo;
  double [][] wvtemp;

  public SatelliteSample( long dt )
  {
    this.dt = dt;
  }

  public void setDt( long newDt )
  {
    dt = newDt;
  }

  public long getDt()
  {
    return dt;
  }

  public void setLatitude( double [] newLatitude )
  {
    latitude = newLatitude;
  }

  public double [] getLatitude()
  {
    return latitude;
  }

  public void setLongitude( double [] newLongitude )
  {
    longitude = newLongitude;
  }

  public double [] getLongitude()
  {
    return longitude;
  }

  public void setAlbedo( double [][] newAlbedo )
  {
    albedo = newAlbedo;
  }

  public double [][] getAlbedo()
  {
    return albedo;
  }

  public void setTemperature( double [][] newTemperature )
  {
    temperature = newTemperature;
  }

  public double [][] getTemperature()
  {
    return temperature;
  }

  public void setWvtemp( double [][] newWvtemp )
  {
    wvtemp = newWvtemp;
  }

  public double [][] getWvtemp()
  {
    return wvtemp;
  }

  public String toString()
  {
    StringBuffer buf = new StringBuffer();

    buf.append( "Time: " + ( new CalendarWrapper( dt ) ) + "\n" );
    buf.append( "Latitude:" );
    for( int i = 0; i < latitude.length; i++ )
    {
      buf.append( " " + latitude[ i ] );
    }
    buf.append( "\nLongitude" );
    for( int i = 0; i < longitude.length; i++ )
    {
      buf.append( " " + longitude[ i ] );
    }

    if( albedo != null )
    {
      buf.append( "\nAlbedo: \n" );
      for( int i = 0; i < latitude.length; i++ )
      {
        for( int j = 0; j < longitude.length; j++ )
        {
          buf.append( " " + albedo[ i ][ j ] );
        }
        buf.append( "\n" );
      }
    }
    if( temperature != null )
    {
      buf.append( "\nTemperature: \n" );
      for( int i = 0; i < latitude.length; i++ )
      {
        for( int j = 0; j < longitude.length; j++ )
        {
          buf.append( " " + temperature[ i ][ j ] );
        }
        buf.append( "\n" );
      }
    }
    if( wvtemp != null )
    {
      buf.append( "\nWVTemp: \n" );
      for( int i = 0; i < latitude.length; i++ )
      {
        for( int j = 0; j < longitude.length; j++ )
        {
          buf.append( " " + wvtemp[ i ][ j ] );
        }
        buf.append( "\n" );
      }
    }
    buf.append( "\n" );
    return buf.toString();
  }
}


