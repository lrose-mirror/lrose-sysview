// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:48 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.geo;

import java.text.NumberFormat;

/**
 * Height units are undefined
 * Created by IntelliJ IDEA.
 * User: weingrub
 * Date: Aug 3, 2007
 * Time: 11:54:20 AM
 * To change this template use File | Settings | File Templates.
 */
public class GeoVolume
{
  private double minLat = Double.NaN;
  private double minLon = Double.NaN;
  private double maxLat = Double.NaN;
  private double maxLon = Double.NaN;
  private double minHt = Double.NaN;
  private double maxHt = Double.NaN;

  public GeoVolume( double minLon, double minLat, double minHt,
                    double maxLon, double maxLat, double maxHt )
  {
    setMinLat( minLat );
    setMinLon( minLon );
    setMaxLat( maxLat );
    setMaxLon( maxLon );
    setMinHt( minHt );
    setMaxHt( maxHt );
  }

  public GeoVolume( GeoVolume volume )
  {
    if( volume == null )
      throw new NullPointerException( "GeoVolume( volume:GeoVolume ) received a null volume." );

    setMinLon( volume.getMinLon() );
    setMinLat( volume.getMinLat() );
    setMinHt( volume.getMinHt() );
    setMaxLon( volume.getMaxLon() );
    setMaxLat( volume.getMaxLat() );
    setMaxHt( volume.getMaxHt() );
  }

  public Object clone()
  {
    return new GeoVolume( this );
  }

  public boolean contains( GeoVolume vol )
  {
    if( vol == null )
      return false;

    return getMinLon() <= vol.getMinLon() &&
           getMaxLon() >= vol.getMaxLon() &&
           getMinLat() <= vol.getMinLat() &&
           getMaxLat() >= vol.getMaxLat() &&
           getMinHt() <= vol.getMinHt() &&
           getMaxHt() >= vol.getMaxHt();
  }

  public boolean contains( double lon, double lat, double height )
  {
    return getMinLon() <= lon &&
           getMaxLon() >= lon &&
           getMinLat() <= lat &&
           getMaxLat() >= lat &&
           getMinHt() <= height &&
           getMaxHt() >= height;
  }

  public double getMinLat()
  {
    return minLat;
  }

  public void setMinLat( double minLat )
  {
    if( Double.isNaN( minLat ) )
    {
      throw new IllegalArgumentException( "GeoVolume: setMinLat( minLat ) received a NaN minLat." );
    }
    this.minLat = minLat;
  }

  public double getMinLon()
  {
    return minLon;
  }

  public void setMinLon( double minLon )
  {
    if( Double.isNaN( minLon ) )
    {
      throw new IllegalArgumentException( "GeoVolume: setMinLon( minLon ) received a NaN minLon." );
    }
    this.minLon = minLon;
  }

  public double getMaxLat()
  {
    return maxLat;
  }

  public void setMaxLat( double maxLat )
  {
    if( Double.isNaN( maxLat ) )
    {
      throw new IllegalArgumentException( "GeoVolume: setMaxLat( maxLat ) received a NaN maxLat." );
    }
    this.maxLat = maxLat;
  }

  public double getMaxLon()
  {
    return maxLon;
  }

  public void setMaxLon( double maxLon )
  {
    if( Double.isNaN( maxLon ) )
    {
      throw new IllegalArgumentException( "GeoVolume: setMaxLon( maxLon ) received a NaN maxLon." );
    }
    this.maxLon = maxLon;
  }

  public double getMinHt()
  {
    return minHt;
  }

  public void setMinHt( double minHt )
  {
    if( Double.isNaN( minHt ) )
    {
      throw new IllegalArgumentException( "GeoVolume: setMinHt( minHt ) received a NaN minHt." );
    }
    this.minHt = minHt;
  }

  public double getMaxHt()
  {
    return maxHt;
  }

  public void setMaxHt( double maxHt )
  {
    if( Double.isNaN( maxHt ) )
    {
      throw new IllegalArgumentException( "GeoVolume: setMaxHt( maxHt ) received a NaN maxHt." );
    }
    this.maxHt = maxHt;
  }

  public String toString()
  {
    NumberFormat formatter = NumberFormat.getInstance();
    formatter.setMinimumFractionDigits( 2 );
    formatter.setMaximumFractionDigits( 2 );
    return "[ (" + formatter.format( getMinLon() ) + "," + formatter.format( getMinLat() ) + "," +
           formatter.format( getMinHt() ) +") - (" +
           formatter.format( getMaxLon() ) + "," + formatter.format( getMaxLat() ) + "," +
           formatter.format( getMaxHt() ) + ") ]";
  }

  /**
   * Intellij generated
   * @return
   */
  public boolean equals( Object o )
  {
    if( this == o )
    {
      return true;
    }
    if( o == null || getClass() != o.getClass() )
    {
      return false;
    }

    GeoVolume geoVolume = (GeoVolume) o;

    if( Double.compare( geoVolume.maxHt, maxHt ) != 0 )
    {
      return false;
    }
    if( Double.compare( geoVolume.maxLat, maxLat ) != 0 )
    {
      return false;
    }
    if( Double.compare( geoVolume.maxLon, maxLon ) != 0 )
    {
      return false;
    }
    if( Double.compare( geoVolume.minHt, minHt ) != 0 )
    {
      return false;
    }
    if( Double.compare( geoVolume.minLat, minLat ) != 0 )
    {
      return false;
    }
    if( Double.compare( geoVolume.minLon, minLon ) != 0 )
    {
      return false;
    }

    return true;
  }

  /**
   * Intellij generated
   * @return
   */
  public int hashCode()
  {
    int result;
    long temp;
    temp = minLat != +0.0d ? Double.doubleToLongBits( minLat ) : 0L;
    result = (int) ( temp ^ ( temp >>> 32 ) );
    temp = minLon != +0.0d ? Double.doubleToLongBits( minLon ) : 0L;
    result = 31 * result + (int) ( temp ^ ( temp >>> 32 ) );
    temp = maxLat != +0.0d ? Double.doubleToLongBits( maxLat ) : 0L;
    result = 31 * result + (int) ( temp ^ ( temp >>> 32 ) );
    temp = maxLon != +0.0d ? Double.doubleToLongBits( maxLon ) : 0L;
    result = 31 * result + (int) ( temp ^ ( temp >>> 32 ) );
    temp = minHt != +0.0d ? Double.doubleToLongBits( minHt ) : 0L;
    result = 31 * result + (int) ( temp ^ ( temp >>> 32 ) );
    temp = maxHt != +0.0d ? Double.doubleToLongBits( maxHt ) : 0L;
    result = 31 * result + (int) ( temp ^ ( temp >>> 32 ) );
    return result;
  }

}


