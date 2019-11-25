// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:13 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.data;

import edu.ucar.rap.util.time.CalendarWrapper;

public class LightningSample
{
  double latitude;
  double longitude;
  long time;
  short amplitude;

  public LightningSample( double lat, double lon, long time, short amp )
  {
    latitude = lat;
    longitude = lon;
    this.time = time;
    amplitude = amp;
  }

  public double getLatitude()
  {
    return latitude;
  }

  public double getLongitude()
  {
    return longitude;
  }

  public long getTime()
  {
    return time;
  }

  public int getAmplitude()
  {
    return amplitude;
  }

  public String toString()
  {
    return new String( "Lightning: time=" + ( new CalendarWrapper( time ) ) +
                       " lat=" + latitude + " lon=" + longitude + " amp=" + amplitude);
  }
}


