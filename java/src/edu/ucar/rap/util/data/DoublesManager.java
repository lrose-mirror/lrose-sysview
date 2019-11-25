// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:25 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.data;

import java.util.logging.Logger;

import edu.ucar.rap.util.unit.ConversionException;
import edu.ucar.rap.util.unit.UnitConverter;
import java.util.Arrays;

/**
 * Class responsible for managing double values in an NDimDataSet
 */
public class DoublesManager extends ValuesManager
{
  private static final Logger _log = Logger.getLogger( DoublesManager.class.getName() );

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

    return ( (Number)value ).doubleValue();
  }

  public Object sort( Object valuesArray )
  throws Exception
  {
    Arrays.sort( (double[]) valuesArray );
    return valuesArray;
  }

  /**
   * Create and return a new double[ arraySize ]
   */
  public Object createArray( int arraySize )
  {
    return new double[ arraySize ];
  }

  /**
   * Fill the submitted short[] array with the submitted Short
   *
   * @param values short[]
   * @param value Short
   */
  public Object createArray( int arraySize, Object value )
  {
    double[] data = (double[]) createArray( arraySize );
    Arrays.fill( data, ( (Number)value ).doubleValue() );
    return data;
  }

  public int getArraySize( Object values )
  {
    return ( (double[]) values ).length;
  }

  public Object convertValues( Object values, UnitConverter converter )
  throws ConversionException
  {
    return (Object) converter.convert( (double[]) values );
  }
  public Object convertValue( Object value, UnitConverter converter )
  throws ConversionException
  {
    double[] array = new double[] { ( (Number)value ).doubleValue() };
    array = (double[]) convertValues( array, converter );

    return new Double( array[0] );
  }

  public Object getValue( Object valuesArray, int index )
  {
    double[] values = (double[]) valuesArray;

    if( null == values || index > values.length - 1 )
    {
      String msg = (null == values) ? "values are null" : "index "+index+" is out of bounds";
      _log.warning( "DoublesManager.getValue: " + msg );
      return null;
    }

    return new Double( values[ index ] );
  }

  /**
   * Returns the min and max based on the order they are passed in, rather than assuming an
   * increasing range, which is later inverted for decreasing axes like pressure altitude
   *
   * @return an array of type double[], where the first value is the min and the second the max
   */
  public Object getAxisMinMax( Object axisValues ) {
    double[] data = (double[]) axisValues;
    double min = Double.NaN;
    double max = Double.NaN;
    for( int i=0; i < data.length; i++ ) {
      if( Double.isNaN( data[i] ) ) {
        continue;
      }
      min = data[i];
      break;
    }
    for( int i=data.length-1; i >= 0; i-- ) {
      if( Double.isNaN( data[i] ) ) {
        continue;
      }
      max = data[i];
      break;
    }
    return new double[] { min, max };
  }

  public Object getCellMinMax( Object cellValues, double badValue, double missingValue )
  {
    double[] data = (double[]) cellValues;
    double min = Double.MAX_VALUE;
    double max = Double.MAX_VALUE * -1;

    for( int i=0; i < data.length; i++ )
    {
      if( data[i] < min &&
          data[i] != missingValue &&
          data[i] != badValue )
        min = data[i];

      if( data[i] > max &&
          data[i] != missingValue &&
          data[i] != badValue )
        max = data[i];
    }

    if( min > max || min == Double.MAX_VALUE || max == (Double.MAX_VALUE * -1) )
      return null;

    return (Object) new double[] { min, max };
  }

  /**
   * Return the max Double value from the submitted [min,max] array.
   *
   * @param minMaxArray : two-element array of min/max values
   * @return Object : max Double value from this array
   */
  public double getMax( Object minMaxArray )
  {
    double max = ( (double[]) minMaxArray )[1];
    return max;
  }

  /**
   * Return the min Double value from the submitted [min,max] array.
   *
   * @param minMaxArray : two-element array of min/max values
   * @return Object : min Double value from this array
   */
  public double getMin( Object minMaxArray )
  {
    double min = ( (double[]) minMaxArray )[0];
    return min;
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
    double[] doublesArray = (double[]) values;
    for( int i=0; i < doublesArray.length; i++ )
    {
      if( !Double.isNaN( doublesArray[i] ) &&
          doublesArray[i] != badValue &&
          doublesArray[i] != missingValue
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
    double[] data = (double[]) values;
    double doubleValue = ( (Number) value ).doubleValue();

    if( data.length - 1 < valueIndex )
      throw new Exception( "DoublesManager.setValue: data has fewer than " +
                                  (valueIndex + 1) + " data points." );

    data[valueIndex] = doubleValue;
  }
}


