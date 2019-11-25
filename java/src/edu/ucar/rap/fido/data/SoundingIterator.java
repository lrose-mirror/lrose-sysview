// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:36:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SoundingIterator
//
//  $Id: SoundingIterator.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import edu.ucar.rap.fido.db.IDBDataConst;

public class SoundingIterator implements IDataIterator, IDBDataConst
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
  private double [][] pres = null;
  private double [][] tmpc = null;
  private double [][] dwpc = null;
  private double [][] drct = null;
  private double [][] sped = null;
  private int [][] hght = null;

  /**
   *  Create a new SoundingIterator instance.
   */
  public SoundingIterator()
  {
  }

  /**
   *  Create a new SoundingIterator instance.
   *
   *  @param ds The data set.
   */
  public SoundingIterator( DataSet ds )
  {
    setDataSet( ds );
  }

  /**
   *  Set the data set.
   *
   *  @param ds The data set.
   */
  public void setDataSet( DataSet ds )
  {
    this.ds = ds;

    Dimension dimTime = ds.findDimension( DIM_TIME );
    Dimension dimPres = ds.findDimension( DIM_PRES );
    lenTime = dimTime.getLength();
    Variable dtVar =  ds.findVariable( DB_TIMESTAMP );
    Variable siteCodeVar = ds.findVariable( DB_SITE_CODE );
    Variable latVar = ds.findVariable( DB_LATITUDE );
    Variable lonVar = ds.findVariable( DB_LONGITUDE );
    Variable elevationVar = ds.findVariable( DB_ELEVATION );
    Variable site_datatype_idVar = ds.findVariable( DB_SITE_DATATYPE_ID );
    Variable presVar = ds.findVariable( DB_PRES );
    Variable tmpcVar = ds.findVariable( DB_TMPC );
    Variable dwpcVar = ds.findVariable( DB_DWPC );
    Variable drctVar = ds.findVariable( DB_DRCT );
    Variable spedVar = ds.findVariable( DB_SPED );
    Variable hghtVar = ds.findVariable( DB_HGHT );

    dt = (long []) dtVar.getData();
    site_code = (String []) siteCodeVar.getData();
    latitude = (double []) latVar.getData();
    longitude = (double []) lonVar.getData();
    elevation = (int []) elevationVar.getData();
    site_datatype_id = (int []) site_datatype_idVar.getData();
    pres = (double [][])presVar.getData();
    tmpc = (double [][])tmpcVar.getData();
    dwpc = (double [][])dwpcVar.getData();
    drct = (double [][])drctVar.getData();
    sped = (double [][])spedVar.getData();
    hght = (int [][])hghtVar.getData();
  }

  /**
   *  Returns true if there are more samples in the iteration.
   */
  public boolean hasNext()
  {
    if( index < lenTime )
    {
      return true;
    }
    return false;
  }

  /**
   *  Get the next sample in the iteration.
   */
  public Object next()
  {
    SoundingSample ss = new SoundingSample( dt[ index ], site_code[ index ], latitude[ index ], longitude[ index ],
                                            elevation[ index ], site_datatype_id[ index ] );
    ss.setPres( pres[ index ] );
    ss.setTmpc( tmpc[ index ] );
    ss.setDwpc( dwpc[ index ] );
    ss.setDrct( drct[ index ] );
    ss.setSped( sped[ index ] );
    ss.setHght( hght[ index ] );

    index++;
    return ss;
  }

  /**
   *  Unimplemented. Do not call this method.
   */
  public void remove()
  {
    throw new UnsupportedOperationException( "SoundingIterator does not implement remove()." );
  }

}


