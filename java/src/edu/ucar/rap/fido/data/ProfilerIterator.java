// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:34:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ProfilerIterator
//
//  $Id: ProfilerIterator.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import edu.ucar.rap.fido.db.IDBDataConst;

public class ProfilerIterator implements IDataIterator, IDBDataConst
{
  DataSet ds;
  int lenTime = 0;
  int index = 0;

  private long [] dt;
  private String [] site_code;
  private double [] latitude;
  private double [] longitude;
  private int [] elevation;
  private int [] site_datatype_id;
  private int [][] selv = null;
  private double [][] tmpc = null;
  private double [][] wwnd = null;
  private double [][] drct = null;
  private double [][] sped = null;


  public ProfilerIterator()
  {
  }

  public ProfilerIterator( DataSet ds )
  {
    setDataSet( ds );
  }

  public void setDataSet( DataSet ds )
  {
    this.ds = ds;

    Dimension dimTime = ds.findDimension( DIM_TIME );
    Dimension dimElev = ds.findDimension( DIM_ELEV );
    lenTime = dimTime.getLength();
    Variable dtVar =  ds.findVariable( DB_TIMESTAMP );
    Variable siteCodeVar = ds.findVariable( DB_SITE_CODE );
    Variable latVar = ds.findVariable( DB_LATITUDE );
    Variable lonVar = ds.findVariable( DB_LONGITUDE );
    Variable elevationVar = ds.findVariable( DB_ELEVATION );
    Variable site_datatype_idVar = ds.findVariable( DB_SITE_DATATYPE_ID );
    Variable selvVar = ds.findVariable( DB_SELV );
    Variable tmpcVar = ds.findVariable( DB_TMPC );
    Variable wwndVar = ds.findVariable( DB_WWND );
    Variable drctVar = ds.findVariable( DB_DRCT );
    Variable spedVar = ds.findVariable( DB_SPED );

    dt = (long []) dtVar.getData();
    site_code = (String []) siteCodeVar.getData();
    latitude = (double []) latVar.getData();
    longitude = (double []) lonVar.getData();
    elevation = (int []) elevationVar.getData();
    site_datatype_id = (int []) site_datatype_idVar.getData();
    selv = (int [][])selvVar.getData();

    //  The following variables may or may not be found,
    //  depending on the type of profiler data.
    if( tmpcVar != null)
    {
      tmpc = (double [][])tmpcVar.getData();
    }
    if( wwndVar != null)
    {
      wwnd = (double [][])wwndVar.getData();
    }
    if( drctVar != null)
    {
      drct = (double [][])drctVar.getData();
    }
    if( spedVar != null)
    {
      sped = (double [][])spedVar.getData();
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
    ProfilerSample ps = new ProfilerSample( dt[ index ], site_code[ index ], latitude[ index ], longitude[ index ],
                                            elevation[ index ], site_datatype_id[ index ] );
    ps.setSelv( selv[ index ] );
    if( tmpc != null )
    {
      ps.setTmpc( tmpc[ index ] );
    }
    if( wwnd != null )
    {
      ps.setWwnd( wwnd[ index ] );
    }
    if( drct != null )
    {
      ps.setDrct( drct[ index ] );
    }
    if( sped != null )
    {
      ps.setSped( sped[ index ] );
    }

    index++;
    return ps;
  }

  /**
   *  Unimplemented. Do not call this method.
   */
  public void remove()
  {
    throw new UnsupportedOperationException( "ProfilerIterator does not implement remove()." );
  }

}


