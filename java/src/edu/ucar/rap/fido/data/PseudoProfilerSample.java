// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:33:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  PseudoProfilerSample
//
//  $Id: PseudoProfilerSample.java,v 1.7 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *
 */
public class PseudoProfilerSample
{
  private long dt;
  private String siteCode;
  private int runtime;
  private double latitude;
  private double longitude;
  private int elevation;
  private int siteDatatypeId;
  private int [] selv = null;
  private double [] tmpc = null;
  private double [] wwnd = null;
  private double [] drct = null;
  private double [] sped = null;


  /**
   *  Create a new ProfilerSample instance.
   */
  public PseudoProfilerSample()
  {
  }

  /**
   *  Create a new ProfilerSample instance.
   */
  public PseudoProfilerSample( long dt, String siteCode, int runtime, double latitude,
                               double longitude, int elevation, int siteDatatypeId )
  {
    this.dt = dt;
    this.siteCode = siteCode;
    this.runtime = runtime;
    this.latitude = latitude;
    this.longitude = longitude;
    this.elevation = elevation;
    this.siteDatatypeId = siteDatatypeId;
  }

  public String toString()
  {
    StringBuffer buf = new StringBuffer();
    buf.append( "Profiler: site_code=" + siteCode + " dt=" + ( new CalendarWrapper( dt ) ) + " runtime=" + runtime +
                " lat=" + latitude + " lon=" + longitude +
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

  public void setDt( long newDt )
  {
    dt = newDt;
  }

  public long getDt()
  {
    return dt;
  }

  public void setSiteCode( String newSiteCode )
  {
    siteCode = newSiteCode;
  }

  public String getSiteCode()
  {
    return siteCode;
  }

  public void setRuntime( int newRuntime )
  {
    runtime = newRuntime;
  }

  public int getRuntime()
  {
    return runtime;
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

  public void setSiteDatatypeId( int newSiteDatatypeId )
  {
    siteDatatypeId = newSiteDatatypeId;
  }

  public int getSiteDatatypeId()
  {
    return siteDatatypeId;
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


