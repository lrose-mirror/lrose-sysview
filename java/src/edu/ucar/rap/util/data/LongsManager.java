// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.data;

import java.util.logging.Logger;

import java.util.Arrays;

import edu.ucar.rap.util.unit.ConversionException;
import edu.ucar.rap.util.unit.UnitConverter;

/**
 * Class responsible for managing long values in an NDimDataSet
 */
public class LongsManager extends ValuesManager
{
  private static final Logger _log = Logger.getLogger( LongsManager.class.getName() );

  public boolean valueEquals( Object otherValue, Object valuesArray, int index )
  {
    if( !(otherValue instanceof Number) )
      return false;

    return super.valueEquals( otherValue, valuesArray, index );
  }

  public Object castValue( Object value )
  {
    if( !(value instanceof Number) )
      return value;

    return ( (Number)value ).longValue();
  }

  public Object sort( Object valuesArray )
  throws Exception
  {
    Arrays.sort( (long[]) valuesArray );
    return valuesArray;
  }

  /**
   * Create and return a new long[ arraySize ]
   */
  public Object createArray( int arraySize )
  {
    return new long[ arraySize ];
  }

  /**
   * Fill the submitted short[] array with the submitted Short
   *
   * @param values short[]
   * @param value Short
   */
  public Object createArray( int arraySize, Object value )
  {
    long[] data = (long[]) createArray( arraySize );
    Arrays.fill( data, ( (Number)value ).longValue() );
    return data;
  }

  public int getArraySize( Object values )
  {
    return ( (long[]) values ).length;
  }

  public Object convertValues( Object values, UnitConverter converter )
  throws ConversionException
  {
    long[] longValues = (long[]) values;
    for( int i=0; i < longValues.length; i++ )
    {
        longValues[i] = (long) Math.round( converter.convert( (double) longValues[i] ) );
    }
    return (Object) longValues;
  }
  public Object convertValue( Object value, UnitConverter converter )
  throws ConversionException
  {
    long[] array = new long[] { ( (Number)value ).longValue() };
    array = (long[]) convertValues( array, converter );

    return new Long( array[0] );
  }

  public Object getValue( Object valuesArray, int index )
  {
    long[] values = (long[]) valuesArray;

    if( null == values || index > values.length - 1 )
    {
         String msg = (null == values) ? "values are null" : "index "+index+" is out of bounds";
        _log.warning( "LongsManager.getValue: " + msg );
      return null;
    }

    return new Long( values[ index ] );
  }

  public Object getAxisMinMax( Object axisValues )
  {
    long[] data = (long[]) axisValues;
    long min = Long.MAX_VALUE;
    long max = Long.MIN_VALUE;

    for( int i=0; i < data.length; i++ )
    {
      if( Double.isNaN( (double) data[i] ) )
        continue;

      if( data[i] < min )
        min = data[i];

      if( data[i] > max )
        max = data[i];
    }

    if( min > max || min == Long.MAX_VALUE || max == Long.MIN_VALUE )
    {
      min = (long) Double.NaN;
      max = (long) Double.NaN;
    }

    return (Object) new long[] { min, max };
  }

  public Object getCellMinMax( Object cellValues, double badValue, double missingValue )
  {
    long[] data = (long[]) cellValues;
    long min = Long.MAX_VALUE;
    long max = Long.MIN_VALUE;

    for( int i=0; i < data.length; i++ )
    {
      if( data[i] < min &&
          data[i] != (long) missingValue &&
          data[i] != (long) badValue )
        min = data[i];

      if( data[i] > max &&
          data[i] != (long) missingValue &&
          data[i] != (long) badValue )
        max = data[i];
    }

    if( min > max || min == Long.MAX_VALUE || max == Long.MIN_VALUE )
      return null;

    return (Object) new long[] { min, max };
  }


  /**
   * Return the max Long value from the submitted [min,max] array.
   *
   * @param minMaxArray : two-element array of min/max values
   * @return Object : max Long value from this array
   */
  public double getMax( Object minMaxArray )
  {
    long max = ( (long[]) minMaxArray )[1];
    return (double) max;
  }

  /**
   * Return the min Long value from the submitted [min,max] array.
   *
   * @param minMaxArray : two-element array of min/max values
   * @return Object : min Long value from this array
   */
  public double getMin( Object minMaxArray )
  {
    long min = ( (long[]) minMaxArray )[0];
    return (double) min;
  }

  /**
   * Returns true if submitted values Object contains any valid data
   * (data that is not 'bad' or 'missing' values and is not Double.NaN).
   *
   * @param values Object
   * @return boolean
   */
  public boolean hasValidData( Object values, double badValue, double missingValue )
  {
    long[] longsArray = (long[]) values;
    for( int i=0; i < longsArray.length; i++ )
    {
      if( !Double.isNaN( longsArray[i] ) &&
          longsArray[i] != (long) badValue &&
          longsArray[i] != (long) missingValue
        )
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
    long[] data = (long[]) values;
    long longValue = ( (Number) value ).longValue();

    if( data.length - 1 < valueIndex )
      throw new Exception( "LongsManager.setValue: data has fewer than " +
                                  (valueIndex + 1) + " data points." );

    data[valueIndex] = longValue;
  }
}


