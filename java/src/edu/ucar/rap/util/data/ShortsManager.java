// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:20 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.data;

import java.util.logging.Logger;

import edu.ucar.rap.util.unit.ConversionException;
import edu.ucar.rap.util.unit.UnitConverter;
import java.util.Arrays;

/**
 * Class responsible for managing short values in an NDimDataSet
 */
public class ShortsManager extends ValuesManager
{
  private static final Logger _log = Logger.getLogger( ShortsManager.class.getName() );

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

    return ( (Number)value ).shortValue();
  }

  public Object sort( Object valuesArray )
  throws Exception
  {
    Arrays.sort( (short[]) valuesArray );
    return valuesArray;
  }

  /**
   * Create and return a new short[ arraySize ]
   */
  public Object createArray( int arraySize )
  {
    return new short[ arraySize ];
  }

  /**
   * Fill the submitted short[] array with the submitted Short
   *
   * @param values short[]
   * @param value Short
   */
  public Object createArray( int arraySize, Object value )
  {
    short[] data = (short[]) createArray( arraySize );
    Arrays.fill( data, ( (Number)value ).shortValue() );
    return data;
  }

  public int getArraySize( Object values )
  {
    return ( (short[]) values ).length;
  }

  public Object convertValues( Object values, UnitConverter converter )
  throws ConversionException
  {
    short[] shortValues = (short[]) values;
    for( int i=0; i < shortValues.length; i++ )
    {
        shortValues[i] = (short) Math.round( converter.convert( (double) shortValues[i] ) );
    }
    return (Object) shortValues;
  }
  public Object convertValue( Object value, UnitConverter converter )
  throws ConversionException
  {
    short[] array = new short[] { ( (Number)value ).shortValue() };
    array = (short[]) convertValues( array, converter );

    return new Short( array[0] );
  }

  public Object getValue( Object valuesArray, int index )
  {
    short[] values = (short[]) valuesArray;

    if( null == values || index > values.length - 1 )
    {
         String msg = (null == values) ? "values are null" : "cellIndex "+index+" is out of bounds";
        _log.warning( "ShortsManager.getValue: " + msg );
      return null;
    }

    return new Short( values[ index ] );
  }

  public Object getAxisMinMax( Object axisValues )
  {
    short[] data = (short[]) axisValues;
    short min = Short.MAX_VALUE;
    short max = Short.MIN_VALUE;

    for( int i=0; i < data.length; i++ )
    {
      if( Double.isNaN( (double) data[i] ) )
        continue;

      if( data[i] < min )
        min = data[i];

      if( data[i] > max )
        max = data[i];
    }

    if( min > max || min == Short.MAX_VALUE || max == Short.MIN_VALUE )
    {
      min = (short) Double.NaN;
      max = (short) Double.NaN;
    }

    return (Object) new short[] { min, max };
  }

  public Object getCellMinMax( Object cellValues, double badValue, double missingValue )
  {
    short[] data = (short[]) cellValues;
    short min = Short.MAX_VALUE;
    short max = Short.MIN_VALUE;

    for( int i=0; i < data.length; i++ )
    {
      if( data[i] < min &&
          data[i] != (short) missingValue &&
          data[i] != (short) badValue )
        min = data[i];

      if( data[i] > max &&
          data[i] != (short) missingValue &&
          data[i] != (short) badValue )
        max = data[i];
    }

    if( min > max || min == Short.MAX_VALUE || max == Short.MIN_VALUE )
      return null;

    return (Object) new short[] { min, max };
  }

  /**
   * Return the max Short value from the submitted [min,max] array.
   *
   * @param minMaxArray : two-element array of min/max values
   * @return Object : max Short value from this array
   */
  public double getMax( Object minMaxArray )
  {
    short max = ( (short[]) minMaxArray )[1];
    return (double) max;
  }

  /**
   * Return the min Short value from the submitted [min,max] array.
   *
   * @param minMaxArray : two-element array of min/max values
   * @return Object : min Short value from this array
   */
  public double getMin( Object minMaxArray )
  {
    short min = ( (short[]) minMaxArray )[0];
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
    short[] shortsArray = (short[]) values;
    for( int i=0; i < shortsArray.length; i++ )
    {
      if( !Double.isNaN( shortsArray[i] ) &&
          shortsArray[i] != (short) badValue &&
          shortsArray[i] != (short) missingValue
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
    short[] data = (short[]) values;
    short shortValue = ( (Number) value ).shortValue();

    if( data.length - 1 < valueIndex )
      throw new Exception( "ShortsManager.setValue: data has fewer than " +
                                  (valueIndex + 1) + " data points." );

    data[valueIndex] = shortValue;
  }
}


