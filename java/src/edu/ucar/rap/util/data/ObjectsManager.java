// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.data;

import java.util.logging.Logger;
import java.util.Arrays;

/**
 * Class responsible for managing Object values in an NDimDataSet
 */
public class ObjectsManager extends ValuesManager
{
  private static final Logger _log = Logger.getLogger( ObjectsManager.class.getName() );

  public Object sort( Object valuesArray )
  throws Exception
  {
    Arrays.sort( (Object[]) valuesArray );
    return valuesArray;
  }

  /**
   * Create and return a new Object[ arraySize ]
   */
  public Object createArray( int arraySize )
  {
    return new Object[ arraySize ];
  }

  /**
   * Fill the submitted short[] array with the submitted Short
   *
   * @param values short[]
   * @param value Short
   */
  public Object createArray( int arraySize, Object value )
  {
    Object[] data = (Object[]) createArray( arraySize );
    Arrays.fill( data, value );
    return data;
  }

  public int getArraySize( Object values )
  {
    return ( (Object[]) values ).length;
  }

  public Object getValue( Object valuesArray, int index )
  {
    Object[] values = (Object[]) valuesArray;

    if( null == values || index > values.length - 1 )
    {
         String msg = (null == values) ? "values are null" : "index "+index+" is out of bounds";
        _log.warning( "ObjectsManager.getValue: " + msg );
      return null;
    }

    return values[ index ];
  }

  /**
   * Returns true if submitted values Object contains any non-NULL data.
   *
   * @param values Object
   * @return boolean
   */
  public boolean hasValidData( Object values, double badValue, double missingValue )
  {
    Object[] objectsArray = (Object[]) values;
    for( int i=0; i < objectsArray.length; i++ )
    {
      if( null != objectsArray[i] )
        return true;
    }
    return false;
  }

  /**
   * Set the value of the submitted values array (param 2) to the submitted value (param 3)
   */
  public void setValue( int valueIndex, Object values, Object value )
  throws Exception
  {
    Object[] data = (Object[]) values;

    if( data.length - 1 < valueIndex )
      throw new Exception( "ObjectsManager.setValue: data has fewer than " +
                                  (valueIndex + 1) + " data points." );

    data[valueIndex] = value;
  }
}


