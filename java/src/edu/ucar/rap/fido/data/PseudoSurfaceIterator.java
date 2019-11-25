// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:34:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  PseudoSurfaceIterator
//
//  $Id: PseudoSurfaceIterator.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

//import java.util.Iterator;
import edu.ucar.rap.fido.db.IDBDataConst;

/**
 *  This iterator is used to iterator through data sets which contain
 *  pseudo surface data.
 */
public class PseudoSurfaceIterator implements IDataIterator, IDBDataConst
{
  DataSet ds;
  int index = 0;
  int length = 0;

  private long[] dt;
  private String[] site_code;
  private short[] runtime;
  private short[] site_datatype_id;
  private double[] latitude;
  private double[] longitude;
  private short[] elevation;
  private float[] pres;
  private float[] tmpc;
  private float[] dwpc;
  private float[] drct;
  private float[] sped;
  private float[] p01m;

  public PseudoSurfaceIterator()
  {
  }

  public PseudoSurfaceIterator( DataSet ds )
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
    Variable runtimeVar = ds.findVariable( DB_RUNTIME );
    Variable latVar = ds.findVariable( DB_LATITUDE );
    Variable lonVar = ds.findVariable( DB_LONGITUDE );
    Variable elevationVar = ds.findVariable( DB_ELEVATION );
    Variable site_datatype_idVar = ds.findVariable( DB_SITE_DATATYPE_ID );
    Variable presVar = ds.findVariable( DB_PRES );
    Variable tmpcVar = ds.findVariable( DB_TMPC );
    Variable dwpcVar = ds.findVariable( DB_DWPC );
    Variable drctVar = ds.findVariable( DB_DRCT );
    Variable spedVar = ds.findVariable( DB_SPED );
    Variable p01mVar = ds.findVariable( DB_P01M );

    dt = (long []) dtVar.getData();
    site_code = (String []) siteCodeVar.getData();
    runtime = (short [])runtimeVar.getData();
    latitude = (double []) latVar.getData();
    longitude = (double []) lonVar.getData();
    elevation = (short []) elevationVar.getData();
    site_datatype_id = (short []) site_datatype_idVar.getData();
    pres = (float []) presVar.getData();
    tmpc = (float []) tmpcVar.getData();
    dwpc = (float []) dwpcVar.getData();
    drct = (float []) drctVar.getData();
    sped = (float []) spedVar.getData();
    p01m = (float []) p01mVar.getData();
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
    PseudoSurfaceSample ss = new PseudoSurfaceSample( dt[ index ], site_code[ index ], runtime[ index ],
                                                      latitude[ index ], longitude[ index ],
                                                      elevation[ index ], site_datatype_id[ index ],
                                                      pres[ index ], tmpc[ index ], dwpc[ index ],
                                                      drct[ index ], sped[ index ], p01m[ index ] );

    index++;
    return ss;
  }

  /**
   *  Unimplemented. Do not call this method.
   */
  public void remove()
  {
    throw new UnsupportedOperationException( "SurfaceIterator does not implement remove()." );
  }
}


