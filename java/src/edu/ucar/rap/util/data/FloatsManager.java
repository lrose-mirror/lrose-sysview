// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:28 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.data;

import java.util.logging.Logger;

import edu.ucar.rap.util.unit.ConversionException;
import edu.ucar.rap.util.unit.UnitConverter;
import java.util.Arrays;

/**
 * Class responsible for managing float values in an NDimDataSet
 */
public class FloatsManager extends ValuesManager
{
  private static final Logger _log = Logger.getLogger( FloatsManager.class.getName() );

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

    return ( (Number)value ).floatValue();
  }

  public Object sort( Object valuesArray )
  throws Exception
  {
    Arrays.sort( (float[]) valuesArray );
    return valuesArray;
  }

  /**
   * Create and return a new float[ arraySize ]
   */
  public Object createArray( int arraySize )
  {
    return new float[ arraySize ];
  }

  /**
   * Fill the submitted short[] array with the submitted Short
   *
   * @param values short[]
   * @param value Short
   */
  public Object createArray( int arraySize, Object value )
  {
    float[] data = (float[]) createArray( arraySize );
    Arrays.fill( data, ( (Number)value ).floatValue() );
    return data;
  }

  public int getArraySize( Object values )
  {
    return ( (float[]) values ).length;
  }

  public Object convertValues( Object values, UnitConverter converter )
  throws ConversionException
  {
    float[] floatValues = (float[]) values;
    for( int i=0; i < floatValues.length; i++ )
    {
        floatValues[i] = (float) converter.convert( (double) floatValues[i] );
    }
    return (Object) floatValues;
  }
  public Object convertValue( Object value, UnitConverter converter )
  throws ConversionException
  {
    float[] array = new float[] { ( (Number)value ).floatValue() };
    array = (float[]) convertValues( array, converter );

    return new Float( array[0] );
  }

  public Object getValue( Object valuesArray, int index )
  {
    float[] values = (float[]) valuesArray;

    if( null == values || index > values.length - 1 )
    {
         String msg = (null == values) ? "values are null" : "index "+index+" is out of bounds";
        _log.warning( "FloatsManager.getCellValue: " + msg );
      return null;
    }

    return new Float( values[ index ] );
  }

  public Object getAxisMinMax( Object axisValues )
  {
    float[] data = (float[]) axisValues;
    float min = Float.MAX_VALUE;
    float max = Float.MAX_VALUE * -1;

    for( int i=0; i < data.length; i++ )
    {
      if( Double.isNaN( (double) data[i] ) )
        continue;

      if( data[i] < min )
        min = data[i];

      if( data[i] > max )
        max = data[i];
    }

    if( min > max || min == Float.MAX_VALUE || max == (Float.MAX_VALUE * -1) )
    {
      min = (float) Double.NaN;
      max = (float) Double.NaN;
    }

    return (Object) new float[] { min, max };
  }

  public Object getCellMinMax( Object cellValues, double badValue, double missingValue )
  {
    float[] data = (float[]) cellValues;
    float min = Float.MAX_VALUE;
    float max = Float.MAX_VALUE * -1;

    for( int i=0; i < data.length; i++ )
    {
      if( data[i] < min &&
          data[i] != (float) missingValue &&
          data[i] != (float) badValue )
        min = data[i];

      if( data[i] > max &&
          data[i] != (float) missingValue &&
          data[i] != (float) badValue )
        max = data[i];
    }

    if( min > max || min == Float.MAX_VALUE || max == (Float.MAX_VALUE * -1) )
      return null;

    return (Object) new float[] { min, max };
  }


  /**
   * Return the max Float value from the submitted [min,max] array.
   *
   * @param minMaxArray : two-element array of min/max values
   * @return Object : max Float value from this array
   */
  public double getMax( Object minMaxArray )
  {
    float max = ( (float[]) minMaxArray )[1];
    return (double) max;
  }

  /**
   * Return the min Float value from the submitted [min,max] array.
   *
   * @param minMaxArray : two-element array of min/max values
   * @return Object : min Float value from this array
   */
  public double getMin( Object minMaxArray )
  {
    float min = ( (float[]) minMaxArray )[0];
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
    float[] floatsArray = (float[]) values;
    for( int i=0; i < floatsArray.length; i++ )
    {
      if( !Double.isNaN( floatsArray[i] ) &&
          floatsArray[i] != (float) badValue &&
          floatsArray[i] != (float) missingValue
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
    float[] data = (float[]) values;
    float floatValue = ( (Number) value ).floatValue();

    if( data.length - 1 < valueIndex )
      throw new Exception( "FloatsManager.setValue: data has fewer than " +
                                  (valueIndex + 1) + " data points." );

    data[valueIndex] = floatValue;
  }
}


