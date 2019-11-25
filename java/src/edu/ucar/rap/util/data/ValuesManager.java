// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:23 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.data;

import edu.ucar.rap.util.unit.ConversionException;
import edu.ucar.rap.util.unit.UnitConverter;

/**
 * Defines methods responsible for managing values of specific
 * types (e.g. double, float, Object) in an NDimDataSet
 */
public abstract class ValuesManager implements java.io.Serializable
{
  /**
   * Convert the submitted values using the submitted converter.
   * Returns the submitted values Object, unconverted, by default.
   *
   * @param Object : array of values to convert
   * @param Converter
   * @return Object : array of converted values
   */
  public Object convertValues( Object values, UnitConverter converter )
  throws ConversionException
  {
    return values;
  }
  public Object convertValue( Object value, UnitConverter converter )
  throws ConversionException
  {
    return value;
  }

  /**
   * Sort the submitted values array in ascending order.
   *
   * @param valuesArray Object
   * @return Object : sorted array
   */
  public abstract Object sort( Object valuesArray )
  throws Exception;

  /**
   * Create an empty array, with the requested size, of the appropriate
   * type for this ValuesManager. For example, the FloatsManager will
   * return a float[ arraySize ].
   *
   * @param arraySize : size of array to create
   * @return Object : array, with the requested size, of the appropriate type.
   */
  public abstract Object createArray( int arraySize );

  /**
   * Create an empty array, with the requested size, of the appropriate
   * type for this ValuesManager; fill it with the submitted (single) value.
   *
   * @param arraySize int
   * @param value Object
   */
  public abstract Object createArray( int arraySize, Object value );

  /**
   * Get the size of the submitted array
   *
   * @param values Object : values array
   * @return int
   */
  public abstract int getArraySize( Object values );

  /**
   * Cast the submitted Object to a value of the appropriate type for this manager.
   * If the cast cannot be done, this method simply returns the submitted value.
   * By default this method simply returns the submitted value.
   *
   * @param value Object
   * @return Object
   */
  public Object castValue( Object value )
  {
    return value;
  }

  /**
   * Get the value of the submitted values array at the submitted index
   *
   * @param Object : array of values
   * @param int : index of the value to return
   * @return Object : Object representation of the value in question.
   * For instance, a long value is returned as a Long, a boolean as a
   * Boolean, a String as a String.
   */
  public abstract Object getValue( Object valuesArray, int index );

  /**
   * Returns true if the submitted otherValue equals the value
   * at the submitted index in the submitted valuesArray.
   *
   * @param otherValue Object
   * @param index int
   * @return boolean
   */
  public boolean valueEquals( Object otherValue, Object valuesArray, int index )
  {
    Object existingValue = getValue( valuesArray, index );
    if( otherValue == null )
      return ( existingValue == null );

    if( existingValue == null )
      return false;

    return ( existingValue.equals( castValue(otherValue) ) );
  }

  /**
   * Returns the value of the requested cell as a double.  If the value cannot
   * be cast to a double, returns Double.NaN.
   *
   * @param Object : array of cell values
   * @param int : index of the value to return
   * @return double : double representation of the value in question, or Double.NaN
   * if the cell value cannot be cast as a double.
   */
  public double getValueDouble( Object valuesArray, int cellIndex )
  {
    Object value = getValue( valuesArray, cellIndex );

    if( value instanceof Double )
      return (double) ( (Double) value ).doubleValue();
    else if( value instanceof Long )
      return (double) ( (Long) value ).longValue();
    else if( value instanceof Float )
      return (double) ( (Float) value ).floatValue();
    else if( value instanceof Short )
      return (double) ( (Short) value ).shortValue();
    else if( value instanceof Integer )
      return (double) ( (Integer) value ).intValue();
    else if( value instanceof Byte )
      return (double) ( (Byte) value ).byteValue();

    else
      return Double.NaN;
  }

  /**
   * Returns true if submitted values Object contains any valid data
   * (data that is not 'bad' or 'missing' values and is not Double.NaN).
   *
   * @param values Object
   * @return boolean : true by default
   */
  public boolean hasValidData( Object values, double badValue, double missingValue )
  {
    return true;
  }

  /**
   * Get a two-element array representing the min and max
   * values of the submitted axis Dimension. Returns null by default.
   *
   * @param Dimension : axis variable in question
   * @param Object : values in this axis
   * @return Object : two-element array representing the min and max
   */
  public Object getAxisMinMax( Object axisValues )
  {
    return null;
  }

  /**
   * Get a two-element array representing the min and max values of the submitted cell Dimension.
   * Returns null by default, or if min and max could not be established.
   *
   * @param Object : values in this cell
   * @param badValue
   * @param missingValue
   * @return Object : two-element array representing the min and max, or NULL
   * if min and max could not be established.
   */
  public Object getCellMinMax( Object cellValues, double badValue, double missingValue )
  {
    return null;
  }

  /**
   * Return the max value from the submitted [min,max] array. The returned
   * value will be of the appropriate Object type for this ValueManager
   * (e.g. Long for LongsManager, Boolean, for BooleansManager). Returns
   * Double.NaN by default.
   *
   * @param minMaxArray : two-element array of min/max values
   * @return double : max value from this array, or Double.NaN if max does not apply
   */
  public double getMax( Object minMaxArray )
  {
    return Double.NaN;
  }
  /**
   * Return the in value from the submitted [min,max] array. The returned
   * value will be of the appropriate Object type for this ValueManager
   * (e.g. Long for LongsManager, Boolean, for BooleansManager). Returns
   * Double.NaN by default.
  *
   * @param minMaxArray : two-element array of min/max values
   * @return double : min value from this array, or Double.NaN if min does not apply
   */
  public double getMin( Object minMaxArray )
  {
    return Double.NaN;
  }

  /**
   * Get a new Object containing the submitted valuesArray values
   * from the startIndex to the endIndex (inclusive).
   *
   * @param valuesArray Object
   * @param startIndex int
   * @param endIndex int
   * @return Object
   * @throws Exception
   */
  public Object getSubset( Object valuesArray, int startIndex, int endIndex )
  throws Exception
  {
    Object valuesSubset = createArray( (endIndex-startIndex) + 1 );

    int newArrayIndex = 0;
    for( int i=startIndex; i < endIndex+1; i++ )
    {
      Object valueAt = getValue( valuesArray, i );
      setValue( newArrayIndex, valuesSubset, valueAt );

      newArrayIndex++;
    }

    return valuesSubset;
  }

  /**
   * Set the value of the submitted values array,
   * at the submitted index, to the submitted value
   *
   * @param int : index at which to set the value
   * @param Object : array of values to be updated
   * @param Object : new value to set at submitted index
   */
  public abstract void setValue( int valueIndex, Object values, Object value )
  throws Exception;
}


