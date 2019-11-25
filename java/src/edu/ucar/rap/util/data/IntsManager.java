// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:19 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.data;

import java.util.logging.Logger;

import edu.ucar.rap.util.unit.ConversionException;
import edu.ucar.rap.util.unit.UnitConverter;
import java.util.Arrays;

/**
 * Class responsible for managing int values in an NDimDataSet
 */
public class IntsManager extends ValuesManager
{
  private static final Logger _log = Logger.getLogger( IntsManager.class.getName() );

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

    return ( (Number)value ).intValue();
  }

  public Object sort( Object valuesArray )
  throws Exception
  {
    Arrays.sort( (int[]) valuesArray );
    return valuesArray;
  }

  /**
   * Create and return a new int[ arraySize ]
   */
  public Object createArray( int arraySize )
  {
    return new int[ arraySize ];
  }

  public int getArraySize( Object values )
  {
    return ( (int[]) values ).length;
  }

  /**
   * Fill the submitted short[] array with the submitted Short
   *
   * @param values short[]
   * @param value Short
   */
  public Object createArray( int arraySize, Object value )
  {
    int[] data = (int[]) createArray( arraySize );
    Arrays.fill( data, ( (Number)value ).intValue() );
    return data;
  }

  public Object convertValues( Object values, UnitConverter converter )
  throws ConversionException
  {
    int[] intValues = (int[]) values;
    for( int i=0; i < intValues.length; i++ )
    {
        intValues[i] = (int) Math.round( converter.convert( (double) intValues[i] ) );
    }
    return (Object) intValues;
  }
  public Object convertValue( Object value, UnitConverter converter )
  throws ConversionException
  {
    int[] array = new int[] { ( (Number)value ).intValue() };
    array = (int[]) convertValues( array, converter );

    return new Integer( array[0] );
  }

  public Object getValue( Object valuesArray, int index )
  {
    int[] values = (int[]) valuesArray;

    if( null == values || index > values.length - 1 )
    {
         String msg = (null == values) ? "values are null" : "index "+index+" is out of bounds";
        _log.warning( "IntsManager.getValue: " + msg );
      return null;
    }

    return new Integer( values[ index ] );
  }

  public Object getAxisMinMax( Object axisValues )
  {
    int[] data = (int[]) axisValues;
    int min = Integer.MAX_VALUE;
    int max = Integer.MIN_VALUE;

    for( int i=0; i < data.length; i++ )
    {
      if( Double.isNaN( (double) data[i] ) )
        continue;

      if( data[i] < min )
        min = data[i];

      if( data[i] > max )
        max = data[i];
    }

    if( min > max || min == Integer.MAX_VALUE || max == Integer.MIN_VALUE )
    {
      min = (int) Double.NaN;
      max = (int) Double.NaN;
    }

    return (Object) new int[] { min, max };
  }

  public Object getCellMinMax( Object cellValues, double badValue, double missingValue )
  {
    int[] data = (int[]) cellValues;
    int min = Integer.MAX_VALUE;
    int max = Integer.MIN_VALUE;

    for( int i=0; i < data.length; i++ )
    {
      if( data[i] < min &&
          data[i] != (int) missingValue &&
          data[i] != (int) badValue )
        min = data[i];

      if( data[i] > max &&
          data[i] != (int) missingValue &&
          data[i] != (int) badValue )
        max = data[i];
    }

    if( min > max || min == Integer.MAX_VALUE || max == Integer.MIN_VALUE )
      return null;

    return (Object) new int[] { min, max };
  }


  /**
   * Return the max Integer value from the submitted [min,max] array.
   *
   * @param minMaxArray : two-element array of min/max values
   * @return Object : max Integer value from this array
   */
  public double getMax( Object minMaxArray )
  {
    int max = ( (int[]) minMaxArray )[1];
    return (double) max;
  }

  /**
   * Return the min Integer value from the submitted [min,max] array.
   *
   * @param minMaxArray : two-element array of min/max values
   * @return Object : min Integer value from this array
   */
  public double getMin( Object minMaxArray )
  {
    int min = ( (int[]) minMaxArray )[0];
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
    int[] intsArray = (int[]) values;
    for( int i=0; i < intsArray.length; i++ )
    {
      if( !Double.isNaN( intsArray[i] ) &&
          intsArray[i] != (int) badValue &&
          intsArray[i] != (int) missingValue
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
    int[] data = (int[]) values;
    int intValue = ( (Number) value ).intValue();

    if( data.length - 1 < valueIndex )
      throw new Exception( "IntsManager.setValue: data has fewer than " +
                                  (valueIndex + 1) + " data points." );

    data[valueIndex] = intValue;
  }
}


