// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:36:54 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.data;

import java.util.Iterator;
import edu.ucar.rap.fido.db.IDBDataConst;

public class LightningIterator implements IDataIterator, IDBDataConst
{
  DataSet ds;
  int index = 0;
  int length = 0;

  double [] latitude;
  double [] longitude;
  short [] amplitude;
  long [] time;

  public LightningIterator()
  {
  }

  public LightningIterator( DataSet ds )
  {
    setDataSet( ds );
  }

  public void setDataSet( DataSet ds )
  {
    this.ds = ds;
    Dimension indexDim = ds.findDimension( DIM_INDEX );
    length = indexDim.getLength();
    Variable latVar = ds.findVariable( DB_LATITUDE );
    Variable lonVar = ds.findVariable( DB_LONGITUDE );
    Variable timeVar =  ds.findVariable( DB_TIMESTAMP );
    Variable ampVar = ds.findVariable( DB_AMPLITUDE );
    latitude = (double []) latVar.getData();
    longitude = (double []) lonVar.getData();
    amplitude = (short []) ampVar.getData();
    time = (long []) timeVar.getData();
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
    LightningSample ls = new LightningSample( latitude[ index ],
                                              longitude[ index ],
                                              time[ index ],
                                              amplitude[ index ] );
    index++;
    return ls;
  }

  /**
   *  Unimplemented. Do not call this method.
   */
  public void remove()
  {
    throw new UnsupportedOperationException( "LightningIterator does not implement remove()." );
  }
}


