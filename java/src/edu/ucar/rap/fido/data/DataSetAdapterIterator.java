// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:36:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DataSetAdapterIterator
//
//  $Id: DataSetAdapterIterator.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import edu.ucar.rap.util.log.Log;

/**
 *   This class implements the iterator that is returned by the DataSet.iterator
 *   method.  It is assumed that the data set will have a dimension DIM_TIME or
 *   DIM_INDEX, otherwise the iterator will not work.  A DataSetAdapter instance
 *   is returned by next().
 *
 */
public  class DataSetAdapterIterator implements IDataIterator
{
  /** The data set. */
  private DataSet ds;
  /** The current index in the iteration. */
  int index = 0;
  /**  The length of the dimension. */
  int dimLen = 0;

  /**
   * Create a new DataSetAdapter instance.
   */
  public DataSetAdapterIterator()
  {
  }

  /**
   * Set the dimension length.
   * @param dimLen int
   */
  public void setDimLen( int dimLen )
  {
    this.dimLen = dimLen;
  }

  /**
   * Set the data set.
   * @param ds DataSet
   */
  public void setDataSet( DataSet ds )
  {
    this.ds = ds;
    Dimension d = ds.findDimension( IDataConst.DIM_TIME );
    if( d != null )
    {
      setDimLen( d.getLength() );
    }
    else
    {
      d = ds.findDimension( IDataConst.DIM_INDEX );
      if( d != null )
      {
        setDimLen( d.getLength() );
      }
      else
      {
        setDimLen( 0 );
        Log.error( "Error dataset not contain a time or index dimension", null );
      }
    }
  }

  /**
   * Returns true if there are more samples in the iteration, false otherwise.
   * @return boolean
   */
  public boolean hasNext()
  {
    if( index < dimLen )
    {
      return true;
    }
    return false;
  }

  /**
   *  Returns the next sample in the data set, in the form of a DataSetAdapter
   *  instance.
   *
   * @return Object The next sample.
   */
  public Object next()
  {
    DataSetAdapter adapter = new DataSetAdapter( ds, index );
    index++;
    return adapter;
  }

  /**
   *  Remove a sample from the data set.  Not Implemented.
   */
  public void remove()
  {
    /**@todo: Implement this java.util.Iterator method*/
    throw new java.lang.UnsupportedOperationException("Method remove() not implemented.");
  }
}


