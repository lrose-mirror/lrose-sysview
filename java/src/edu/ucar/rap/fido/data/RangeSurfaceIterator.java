// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:34:6 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  RangeSurfaceIterator
//
//  $Id: RangeSurfaceIterator.java,v 1.6 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import java.util.Iterator;
import edu.ucar.rap.fido.db.IDBDataConst;

public class RangeSurfaceIterator implements IDataIterator, IDBDataConst
{
  DataSet ds;
  int index = 0;
  int length = 0;

  private long[] dt;
  private String[] site_code;
  private double[] latitude;
  private double[] longitude;
  private short[] elevation;
  private short[] site_datatype_id;
  private float[] pres;
  private float[] tmpc;
  private float[] dwpc;
  private float[] drct;
  private float[] sped;
  private float[] gums;
  private float[] wstd;
  private float[] srad;
  private float[] p15m;
  private float[] p24m;

  public RangeSurfaceIterator()
  {
  }

  public RangeSurfaceIterator( DataSet ds )
  {
    setDataSet( ds );
  }

  public void setDataSet( DataSet ds )
  {
    this.ds = ds;
    Dimension indexDim = ds.findDimension( DIM_INDEX );
    length = indexDim.getLength();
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
    Variable gumsVar = ds.findVariable( DB_GUMS );
    Variable wstdVar = ds.findVariable( DB_WSTD );
    Variable sradVar = ds.findVariable( DB_SRAD );
    Variable p15mVar = ds.findVariable( DB_P15M );
    Variable p24mVar = ds.findVariable( DB_P24M );

    dt = (long []) dtVar.getData();
    site_code = (String []) siteCodeVar.getData();
    latitude = (double []) latVar.getData();
    longitude = (double []) lonVar.getData();
    elevation = fixShortArray(elevationVar.getData());
    site_datatype_id = fixShortArray(site_datatype_idVar.getData());
    pres = fixFloatArray(presVar.getData());
    tmpc = fixFloatArray(tmpcVar.getData());
    dwpc = fixFloatArray(dwpcVar.getData());
    drct = fixFloatArray(drctVar.getData());
    sped = fixFloatArray(spedVar.getData());
    gums = fixFloatArray(gumsVar.getData());
    wstd = fixFloatArray(wstdVar.getData());
    srad = fixFloatArray(sradVar.getData());
    p15m = fixFloatArray(p15mVar.getData());
    p24m = fixFloatArray(p24mVar.getData());
  }
  
  
  /**
   * Do not know what the type of the array will be at compile time. 
   * This is because we may be using the old or new mysql jdbc api.
   * Too bad java does not have polymorphism for simple type arrays.
   * Very kludgy and slow, but what else can I do?
   * @param data
   * @return
   */
  private short[] fixShortArray(Object data)
  {
    if (data instanceof short[])
    {
      return (short[])data;
    }
    
    int[] src = (int[])data;
    short[] dst = new short[src.length];
    for (int i = 0; i < dst.length; i++)
    {
      dst[i] = (short)src[i];
    }
    return dst;
  }
  
  /**
   * Do not know what the type of the array will be at compile time. 
   * This is because we may be using the old or new mysql jdbc api.
   * Too bad java does not have polymorphism for simple type arrays.
   * Very kludgy and slow, but what else can I do?
   * 
   * @param data
   * @return
   */
  private float[] fixFloatArray(Object data)
  {
    if (data instanceof float[])
    {
      return (float[])data;
    }
    
    double[] src = (double[])data;
    float[] dst = new float[src.length];
    for (int i = 0; i < dst.length; i++)
    {
      dst[i] = (float)src[i];
    }
    return dst;
  }


  public boolean hasNext()
  {
    if( index < length )
    {
      return true;
    }
    return false;
  }

  public Object next()
  {
    RangeSurfaceSample ss = new RangeSurfaceSample( dt[ index ], site_code[ index ],
                                                    latitude[ index ], longitude[ index ],
                                                    elevation[ index ], site_datatype_id[ index ],
                                                    pres[ index ], tmpc[ index ], dwpc[ index ],
                                                    drct[ index ], sped[ index ], gums[ index ], wstd[ index ],
                                                    srad[ index ], p15m[ index ], p24m[ index ] );

    index++;
    return ss;
  }

  /**
   *  Unimplemented. Do not call this method.
   */
  public void remove()
  {
    throw new UnsupportedOperationException( "RangeSurfaceIterator does not implement remove()." );
  }
}


