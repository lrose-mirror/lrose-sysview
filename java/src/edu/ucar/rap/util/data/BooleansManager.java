// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:18 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.data;

import java.util.logging.Logger;
import java.util.Arrays;

/**
 * Class responsible for managing boolean values in an NDimDataSet
 */
public class BooleansManager extends ValuesManager
{
  private static final Logger _log = Logger.getLogger( BooleansManager.class.getName() );

  public boolean valueEquals( Object otherValue, Object valuesArray, int index )
  {
    if( !(otherValue instanceof Boolean) )
      return false;

    return super.valueEquals( otherValue, valuesArray, index );
  }

  public Object castValue( Object value )
  {
    if( !(value instanceof Boolean) )
      return value;

    return ( (Boolean)value ).booleanValue();
  }

  /**
   * THis will return either {true,false}, {true}, {false}, or {}.
   * Not very useful...
   *
   * @param valuesArray1 Object
   * @param valuesArray2 Object
   * @return Object
   * @throws Exception
   */
  public Object sort( Object valuesArray )
  throws Exception
  {
   boolean[] origArray = (boolean[]) valuesArray;
   boolean[] sortedArray = new boolean[ origArray.length ];

   int trueCount = 0;
   for( int i=0; i < origArray.length; i++ )
   {
     if( origArray[i] )
     {
       sortedArray[trueCount] = true;
       trueCount++;
     }
   }

   for( int i=trueCount; i < origArray.length; i++ )
   {
     sortedArray[i] = false;
   }

    return sortedArray;
  }

  /**
   * Create and return a new boolean[ arraySize ]
   */
  public Object createArray( int arraySize )
  {
    return new boolean[ arraySize ];
  }

  /**
   * Fill the submitted short[] array with the submitted Short
   *
   * @param values short[]
   * @param value Short
   */
  public Object createArray( int arraySize, Object value )
  {
    boolean[] data = (boolean[]) createArray( arraySize );
    Arrays.fill( data, ( (Boolean)value ).booleanValue() );
    return data;
  }

  public int getArraySize( Object values )
  {
    return ( (boolean[]) values ).length;
  }

  public Object getValue( Object valuesArray, int index )
  {
    boolean[] values = (boolean[]) valuesArray;

    if( null == values || index > values.length - 1 )
    {
         String msg = (null == values) ? "values are null" : "index "+index+" is out of bounds";
        _log.warning( "BooleansManager.getValue: " + msg );
      return null;
    }

    return new Boolean( values[ index ] );
  }

  /**
   * Set the value of the submitted values array (param 2) to the submitted value (param 3)
   */
  public void setValue( int valueIndex, Object values, Object value )
  throws Exception
  {
    boolean[] data = (boolean[]) values;
    boolean booleanValue = ( (Boolean) value ).booleanValue();

    if( data.length - 1 < valueIndex )
      throw new Exception( "BooleansManager.setValue: data has fewer than " +
                                  (valueIndex + 1) + " data points." );

    data[valueIndex] = booleanValue;
  }
}


