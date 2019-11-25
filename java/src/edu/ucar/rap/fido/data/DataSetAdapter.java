// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:33:40 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DataSetAdapter
//
//  $Id: DataSetAdapter.java,v 1.6 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import edu.ucar.rap.util.log.*;
import java.lang.reflect.*;

/**
 *  This adapter provides access to samples in a data set.  This class works
 *  with the DataSetAdapterIterator, which is the iterator returned by the
 *  Data.iterator() method. It is assumed that
 *  that the data set will have a dimension DIM_TIME or DIM_INDEX, which are the
 *  dimensions that are iterated over.
 *
 */
public class DataSetAdapter
{
  /** The data set. */
  private DataSet ds;
  /** The sample index. */
  private int index;

  /**
   *  Create a new DataSetAdapter instance.
   *
   *  @param ds The data set.
   *  @param index The sample index.
   */
  public DataSetAdapter( DataSet ds, int index )
  {
    this.ds = ds;
    this.index = index;
  }

  /**
   *  Get a value from the sample.  If the value is a primitive type,
   *  then wrap with the corrosponding Object (i.e. int -> Integer).
   *
   *  @param name The variable name.
   */
  public Object get( String name )
  {
    Variable v = ds.findVariable( name );
    Object val = null;
    if( v != null )
    {
      Object obj = v.getData();
      if( obj.getClass().isArray() )
      {
        if( obj instanceof Object [] )
        {
          val = Array.get( obj, index );
        }
        else if( obj instanceof long [] )
        {
          long l = Array.getLong( obj, index );
          val = new Long( l );
        }
        else if( obj instanceof double [] )
        {
          double d = Array.getDouble( obj, index );
          val = new Double( d );
        }
        else if( obj instanceof int [] )
        {
          int i = Array.getInt( obj, index );
          val = new Integer( i );
        }
        else if( obj instanceof float [] )
        {
          float f = Array.getFloat( obj, index );
          val = new Float( f );
        }
        else if( obj instanceof boolean [] )
        {
          boolean b = Array.getBoolean( obj, index );
          val = new Boolean( b );
        }
        else if( obj instanceof short [] )
        {
          short s = Array.getShort( obj, index );
          val = new Short( s );
        }
        else if( obj instanceof byte [] )
        {
          byte b = Array.getByte( obj, index );
          val = new Byte( b );
        }
        else if( obj instanceof String [] )
        {
          val = Array.get( obj, index );
        }
        else
        {
          Log.warning( "Cannot get data for " + obj.getClass().getName() + " using get().", null );
        }
      }
      else
      {
        Log.warning( "Cannot get scalar values from data set using get().", null );
      }
    }
    return val;
  }

  /**
   *  Set a double value.
   */
  public void set( String name, double value )
  {
    Variable v = ds.findVariable( name );
    Object obj = v.getData();
    try
    {
      Array.setDouble( obj, index, value );
    }
    catch( IllegalArgumentException iae )
    {
      Log.warning( "Cannot set value of type double into variable " + name, iae );
    }
    catch( IndexOutOfBoundsException iobe )
    {
      Log.warning( "Index out of bounds: " + index, iobe );
    }
  }

  /**
   *  Set an int value.
   */
  public void set( String name, int value )
  {
    Variable v = ds.findVariable( name );
    Object obj = v.getData();
    try
    {
      Array.setInt( obj, index, value );
    }
    catch( IllegalArgumentException iae )
    {
      Log.warning( "Cannot set value of type int into variable " + name, iae );
    }
    catch( IndexOutOfBoundsException iobe )
    {
      Log.warning( "Index out of bounds: " + index, iobe );
    }
  }

  /**
   *  Set a long value.
   */
  public void set( String name, long value )
  {
    Variable v = ds.findVariable( name );
    Object obj = v.getData();
    try
    {
      Array.setLong( obj, index, value );
    }
    catch( IllegalArgumentException iae )
    {
      Log.warning( "Cannot set value of type long into variable " + name, iae );
    }
    catch( IndexOutOfBoundsException iobe )
    {
      Log.warning( "Index out of bounds: " + index, iobe );
    }
  }

  /**
   *  Set a boolean value.
   */
  public void set( String name, boolean value )
  {
    Variable v = ds.findVariable( name );
    Object obj = v.getData();
    try
    {
      Array.setBoolean( obj, index, value );
    }
    catch( IllegalArgumentException iae )
    {
      Log.warning( "Cannot set value of type boolean into variable " + name, iae );
    }
    catch( IndexOutOfBoundsException iobe )
    {
      Log.warning( "Index out of bounds: " + index, iobe );
    }
  }

  /**
   *  Set a short value.
   */
  public void set( String name, short value )
  {
    Variable v = ds.findVariable( name );
    Object obj = v.getData();
    try
    {
      Array.setShort( obj, index, value );
    }
    catch( IllegalArgumentException iae )
    {
      Log.warning( "Cannot set value of type short into variable " + name, iae );
    }
    catch( IndexOutOfBoundsException iobe )
    {
      Log.warning( "Index out of bounds: " + index, iobe );
    }
  }

  /**
   *  Set a float value.
   */
  public void set( String name, float value )
  {
    Variable v = ds.findVariable( name );
    Object obj = v.getData();
    try
    {
      Array.setFloat( obj, index, value );
    }
    catch( IllegalArgumentException iae )
    {
      Log.warning( "Cannot set value of type float into variable " + name, iae );
    }
    catch( IndexOutOfBoundsException iobe )
    {
      Log.warning( "Index out of bounds: " + index, iobe );
    }
  }

  /**
   *  Set a byte value.
   */
  public void set( String name, byte value )
  {
    Variable v = ds.findVariable( name );
    Object obj = v.getData();
    try
    {
      Array.setByte( obj, index, value );
    }
    catch( IllegalArgumentException iae )
    {
      Log.warning( "Cannot set value of type byte into variable " + name, iae );
    }
    catch( IndexOutOfBoundsException iobe )
    {
      Log.warning( "Index out of bounds: " + index, iobe );
    }
  }

  /**
   *  Set a string value.
   */
  public void set( String name, String value )
  {
    Variable v = ds.findVariable( name );
    Object obj = v.getData();
    try
    {
      Array.set( obj, index, value );
    }
    catch( IllegalArgumentException iae )
    {
      Log.warning( "Cannot set value of type " + value.getClass().getName() + " into variable " + name, iae );
    }
    catch( IndexOutOfBoundsException iobe )
    {
      Log.warning( "Index out of bounds: " + index, iobe );
    }
  }

  public void set( String name, double [] value )
  {
    Variable v = ds.findVariable( name );
    Object obj = v.getData();
    if( obj.getClass().isArray() )
    {
      Object obj2 = Array.get( obj, index );
      if( value.getClass().equals( obj2.getClass() ) )
      {
        Array.set( obj, index, value );
      }
      else
      {
        //  Not OK to replace.
      }
    }
  }

  public void set( String name, Object [] value )
  {
    Variable v = ds.findVariable( name );
    Object obj = v.getData();
    if( obj.getClass().isArray() )
    {
      //  Get the object that will be replaced.
      Object obj2 = Array.get( obj, index );
      if( value.getClass().equals( obj2.getClass() ) )
      {
        //  Okay to replace.
        Array.set( obj, index, value );
      }
      else
      {
        //  Not OK to replace.
      }
    }
  }

  /**
   * Return the underlying dataset. Useful if you want to know what variables
   * are available.
   */
  public DataSet getDataSet( )
  {
    return ds;
  }

  /** Get a string reprensentation of the state of the adapter. */
  public String toString()
  {
    String str = "DataType: " + ds.getDataType() + "  Index: " + index;
    return str;
  }
}


