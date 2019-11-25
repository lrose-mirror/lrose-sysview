// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:34:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.data;

import java.util.Iterator;
import edu.ucar.rap.fido.db.IDBDataConst;

public class SurfaceIterator implements IDataIterator, IDBDataConst
{
  DataSet ds;
  int index = 0;
  int length = 0;

  private String[] site_code;
  private float[] dwpc;
  private float[] gums;
  private double[] latitude;
  private double[] longitude;
  private float[] altm;
  private float[] drct;
  private long[] dt;
  private float[] p01m;
  private float[] p24m;
  private float[] pmsl;
  private float[] sped;
  private float[] tmpc;
  private float[] vsbk;
  private short[] site_datatype_id;
  private short[] elevation;

  public SurfaceIterator()
  {
  }

  public SurfaceIterator( DataSet ds )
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
    Variable vsbkVar = ds.findVariable( DB_VSBK );
    Variable pmslVar = ds.findVariable( DB_PMSL );
    Variable altmVar = ds.findVariable( DB_ALTM );
    Variable tmpcVar = ds.findVariable( DB_TMPC );
    Variable dwpcVar = ds.findVariable( DB_DWPC );
    Variable drctVar = ds.findVariable( DB_DRCT );
    Variable spedVar = ds.findVariable( DB_SPED );
    Variable gumsVar = ds.findVariable( DB_GUMS );
    Variable p01mVar = ds.findVariable( DB_P01M );
    Variable p24mVar = ds.findVariable( DB_P24M );

    dt = (long []) dtVar.getData();
    site_code = (String []) siteCodeVar.getData();
    latitude = (double []) latVar.getData();
    longitude = (double []) lonVar.getData();
    elevation = (short []) elevationVar.getData();
    site_datatype_id = (short []) site_datatype_idVar.getData();
    vsbk = (float []) vsbkVar.getData();
    pmsl = (float []) pmslVar.getData();
    altm = (float []) altmVar.getData();
    tmpc = (float []) tmpcVar.getData();
    dwpc = (float []) dwpcVar.getData();
    drct = (float []) drctVar.getData();
    sped = (float []) spedVar.getData();
    gums = (float []) gumsVar.getData();
    p01m = (float []) p01mVar.getData();
    p24m = (float []) p24mVar.getData();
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
    SurfaceSample ss = new SurfaceSample(dt[ index], site_code[ index],
                          latitude[ index], longitude[ index],
                          elevation[ index],site_datatype_id[ index],
                          vsbk[ index],pmsl[ index],altm[ index],
                          tmpc[ index],dwpc[ index], drct[ index], sped[ index],
                          gums[ index],p01m[ index], p24m[ index]);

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


