// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:19:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SatelliteIterator
//
//  $Id: SatelliteIterator.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import edu.ucar.rap.fido.file.IFileDataConst;

public class SatelliteIterator implements IDataIterator, IFileDataConst
{
  DataSet ds;
  int lenTime = 0;
  int index = 0;

  long [] dt;
  double [][] latitude;
  double [][] longitude;
  double [][][] albedo;
  double [][][] temperature;
  double [][][] wvtemp;

  public SatelliteIterator()
  {
  }

  public SatelliteIterator( DataSet ds )
  {
    setDataSet( ds );
  }

  public void setDataSet( DataSet ds )
  {
    this.ds = ds;

    Dimension dimTime = ds.findDimension( DIM_TIME );
    lenTime = dimTime.getLength();

    Variable varTime = ds.findVariable( FILE_TIMESTAMP );
    Variable varLat = ds.findVariable( FILE_LATITUDE );
    Variable varLon = ds.findVariable( FILE_LONGITUDE );
    Variable varAlbedo = ds.findVariable( FILE_ALBEDO );
    Variable varTemperature = ds.findVariable( FILE_TEMPERATURE );
    Variable varWvtemp = ds.findVariable( FILE_WVTEMP );

    dt = (long [])varTime.getData();
    latitude = (double [][])varLat.getData();
    longitude = (double [][])varLon.getData();

    if( varAlbedo != null )
    {
      albedo = (double [][][])varAlbedo.getData();
    }

    if( varTemperature != null )
    {
      temperature = (double [][][])varTemperature.getData();
    }

    if( varWvtemp != null )
    {
      wvtemp = (double [][][])varWvtemp.getData();
    }
  }

  public boolean hasNext()
  {
    if( index < lenTime )
    {
      return true;
    }
    return false;
  }

  public Object next()
  {
    SatelliteSample ss = new SatelliteSample( dt[ index ] );

    ss.setLatitude( latitude[ index ] );
    ss.setLongitude( longitude[ index ] );
    if( albedo != null )
    {
      ss.setAlbedo( albedo[ index ] );
    }
    if( temperature != null )
    {
      ss.setTemperature( temperature[ index ] );
    }
    if( wvtemp != null )
    {
      ss.setWvtemp( wvtemp[ index ] );
    }
    index++;
    return ss;
  }

  /**
   *  Unimplemented. Do not call this method.
   */
  public void remove()
  {
    throw new UnsupportedOperationException( "SatelliteIterator does not implement remove()." );
  }

}


