// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.data;

import java.util.logging.Logger;

import edu.ucar.rap.util.unit.ConversionException;
import edu.ucar.rap.util.unit.UnitConverter;
import java.util.Arrays;

/**
 * Class responsible for managing byte values in an NDimDataSet
 */
public class BytesManager extends ValuesManager
{
  private static final Logger _log = Logger.getLogger( BytesManager.class.getName() );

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

    return ( (Number)value ).byteValue();
  }

  public Object sort( Object valuesArray )
  throws Exception
  {
    Arrays.sort( (byte[]) valuesArray );
    return valuesArray;
  }

  /**
   * Create and return a new byte[ arraySize ]
   */
  public Object createArray( int arraySize )
  {
    return new byte[ arraySize ];
  }

  /**
   * Fill the submitted short[] array with the submitted Short
   *
   * @param values short[]
   * @param value Short
   */
  public Object createArray( int arraySize, Object value )
  {
    byte[] data = (byte[]) createArray( arraySize );
    Arrays.fill( data, ( (Number)value ).byteValue() );
    return data;
  }

  public int getArraySize( Object values )
  {
    return ( (byte[]) values ).length;
  }

  public Object convertValues( Object values, UnitConverter converter )
  throws ConversionException
  {
    byte[] byteValues = (byte[]) values;
    for( int i=0; i < byteValues.length; i++ )
    {
        byteValues[i] = (byte) Math.round( converter.convert( (double) byteValues[i] ) );
    }
    return (Object) byteValues;
  }
  public Object convertValue( Object value, UnitConverter converter )
  throws ConversionException
  {
    byte[] array = new byte[] { ( (Number)value ).byteValue() };
    array = (byte[]) convertValues( array, converter );

    return new Byte( array[0] );
  }

  public Object getValue( Object valuesArray, int index )
  {
    byte[] values = (byte[]) valuesArray;

    if( null == values || index > values.length - 1 )
    {
         String msg = (null == values) ? "values are null" : "index "+index+" is out of bounds";
        _log.warning( "BytesManager.getValue: " + msg );
      return null;
    }

    return new Byte( values[ index ] );
  }

  public Object getAxisMinMax( Object axisValues )
  {
    byte[] data = (byte[]) axisValues;
    byte min = Byte.MAX_VALUE;
    byte max = Byte.MIN_VALUE;

    for( int i=0; i < data.length; i++ )
    {
      if( Double.isNaN( (double) data[i] ) )
        continue;

      if( data[i] < min )
        min = data[i];

      if( data[i] > max )
        max = data[i];
    }

    if( min > max || min == Byte.MAX_VALUE || max == Byte.MIN_VALUE )
    {
      min = (byte) Double.NaN;
      max = (byte) Double.NaN;
    }

    return (Object) new byte[] { min, max };
  }

  public Object getCellMinMax( Object cellValues, double badValue, double missingValue )
  {
    byte[] data = (byte[]) cellValues;
    byte min = Byte.MAX_VALUE;
    byte max = Byte.MIN_VALUE;

    for( int i=0; i < data.length; i++ )
    {
      if( data[i] < min &&
          data[i] != (byte) missingValue &&
          data[i] != (byte) badValue )
        min = data[i];

      if( data[i] > max &&
          data[i] != (byte) missingValue &&
          data[i] != (byte) badValue )
        max = data[i];
    }

    if( min > max || min == Byte.MAX_VALUE || max == Byte.MIN_VALUE )
      return null;

    return (Object) new byte[] { min, max };
  }

  /**
   * Return the max Byte value from the submitted [min,max] array.
   *
   * @param minMaxArray : two-element array of min/max values
   * @return Object : max Byte value from this array
   */
  public double getMax( Object minMaxArray )
  {
    byte max = ( (byte[]) minMaxArray )[1];
    return (double) max;
  }

  /**
   * Return the min Byte value from the submitted [min,max] array.
   *
   * @param minMaxArray : two-element array of min/max values
   * @return Object : min Byte value from this array
   */
  public double getMin( Object minMaxArray )
  {
    byte min = ( (byte[]) minMaxArray )[0];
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
    byte[] bytesArray = (byte[]) values;
    for( int i=0; i < bytesArray.length; i++ )
    {
      if( !Double.isNaN( bytesArray[i] ) &&
          bytesArray[i] != (byte) badValue &&
          bytesArray[i] != (byte) missingValue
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
    byte[] data = (byte[]) values;
    byte byteValue = ( (Number) value ).byteValue();

    if( data.length - 1 < valueIndex )
      throw new Exception( "BytesManager.setValue: data has fewer than " +
                                  (valueIndex + 1) + " data points." );

    data[valueIndex] = byteValue;
  }
}


