// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.data;

import java.util.logging.Logger;
import java.util.Arrays;

/**
 * Class responsible for managing char values in an NDimDataSet
 */
public class CharsManager extends ValuesManager
{
  private static final Logger _log = Logger.getLogger( CharsManager.class.getName() );

  public boolean valueEquals( Object otherValue, Object valuesArray, int index )
  {
    if( !(otherValue instanceof Number) )
      return false;

    return super.valueEquals( otherValue, valuesArray, index );
  }

  public Object castValue( Object value )
  {
    if( !(value instanceof Character) )
      return value;

    return ( (Character)value ).charValue();
  }

  public Object sort( Object valuesArray )
  throws Exception
  {
    Arrays.sort( (char[]) valuesArray );
    return valuesArray;
  }


  /**
   * Create and return a new char[ arraySize ]
   */
  public Object createArray( int arraySize )
  {
    return new char[ arraySize ];
  }

  /**
   * Fill the submitted short[] array with the submitted Short
   *
   * @param values short[]
   * @param value Short
   */
  public Object createArray( int arraySize, Object value )
  {
    char[] data = (char[]) createArray( arraySize );
    Arrays.fill( data, ( (Character)value ).charValue() );
    return data;
  }

  public int getArraySize( Object values )
  {
    return ( (char[]) values ).length;
  }

  public Object getValue( Object valuesArray, int index )
  {
    char[] values = (char[]) valuesArray;

    if( null == values || index > values.length - 1 )
    {
         String msg = (null == values) ? "values are null" : "index "+index+" is out of bounds";
        _log.warning( "CharsManager.getValue: " + msg );
      return null;
    }

    return new Character( values[ index ] );
  }

  /**
   * We do not define a min/max for char arrays.
   * This method returns null.
   */
  public Object getAxisMinMax( Object axisValues )
  {
    return null;
  }

  /**
   * Returns Double.NaN.
   */
  public double getMax( Object minMaxArray )
  {
    return Double.NaN;
  }

  /**
   * Returns Double.NaN.
   */
  public double getMin( Object minMaxArray )
  {
    return Double.NaN;
  }

  /**
   * Set the value of the submitted values array (param 2) to the submitted value (param 3)
   */
  public void setValue( int valueIndex, Object values, Object value )
  throws Exception
  {
    char[] data = (char[]) values;
    char charValue = ( (Character) value ).charValue();

    if( data.length - 1 < valueIndex )
      throw new Exception( "CharsManager.setValue: data has fewer than " +
                                  (valueIndex + 1) + " data points." );

    data[valueIndex] = charValue;
  }
}


