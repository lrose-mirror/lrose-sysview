// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 14:44:31
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.data;

import edu.ucar.rap.util.misc.OrderedMap;
import edu.ucar.rap.util.unit.ConversionException;
import edu.ucar.rap.util.unit.Unit;
import edu.ucar.rap.util.unit.UnitConverter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Represents a dissectable N-dimensional data space.  This class holds multiple axis
 * Dimensions for axis values, and one or more Dimensions for data cell values. For
 * instance, in a time-height data set of wind values, time and height would be axis Dimensions,
 * and wind speed would be held in cell values.  The data set could also hold wind speed AND wind
 * direction as two separate arrays of cell values.  The  number of Dimensions refers to the number
 * of axis (independent) variables in this data set.
 * <pre>
          3 x 2 space:	TIME (first Dimension)
                        T0 T1 T2
                          --------
           HEIGHT   H0  v0 v1 v2  <-- cell values
          (2nd Dim) H1  v3 v4 v5

   This class assumes that the cell values in the space are filled Dimension-by-Dimension,
   in cardinal order.  In a 3 x 2 x 2 space (first axis is size 3, second axis is size 2,
   and third axis is size 2), cell values would be filled in the following order:

                 FIRST AXIS    SECOND AXIS    THIRD AXIS
                {     0,            0,             0    }
                {     1,            0,             0    }
                {     2,            0,             0    }
                {     0,            1,             0    }
                {     1,            1,             0    }
                {     2,            1,             0    }
                {     0,            0,             1    }
                {     1,            0,             1    }
                {     2,            0,             1    }
                {     0,            1,             1    }
                {     1,            1,             1    }
                {     2,            1,             1    }

 * </pre>
 * <p/>
 * DISSECTABLE <b/>
 * This class also allows retrieval of a subset within the data set.  For instance, in a 3D
 * data set (time, height, and latitude - with wind speed as the cell variable) one could
 * retrieve the entire set, or any 1D, 2D, or 3D subset of cell values.
 * <p/>
 * NOTE: This class uses ValuesManagers to handle any data type (e.g. double, boolean, Object).
 *
 * @author margolis@ucar.edu
 * @see edu.ucar.rap.util.data.TestNDimDataSet
 */
public class NDimDataSet implements java.io.Serializable
{
  private static final Logger _log = Logger.getLogger( NDimDataSet.class.getName() );

  private ValuesManager DOUBLES_MANAGER = new DoublesManager();
  private ValuesManager LONGS_MANAGER = new LongsManager();
  private ValuesManager FLOATS_MANAGER = new FloatsManager();
  private ValuesManager SHORTS_MANAGER = new ShortsManager();
  private ValuesManager INTS_MANAGER = new IntsManager();
  private ValuesManager BYTES_MANAGER = new BytesManager();
  private ValuesManager CHARS_MANAGER = new CharsManager();
  private ValuesManager BOOLEANS_MANAGER = new BooleansManager();
  private ValuesManager OBJECTS_MANAGER = new ObjectsManager();

  /**
   * Optional name for this NDimDataSet
   */
  private String _name;

  /**
   * Maps a Dimension to its ValuesManager
   */
  private Map _valuesManagers = new HashMap();

  /**
   * Maps the axis Dimensions in this DataSet to their axis values.
   */
  private OrderedMap _dimsToValues = new OrderedMap();

  /**
   * Maps axis Dimensions to axis value min/max
   */
  private Map _dimsToMinMax = new HashMap();

  /**
   * Maps missing value(s) to the cell variable(s) in this data set
   */
  private Map _cellVarsToMissingVals = new HashMap();

  /**
   * Maps bad value(s) to the cell variable(s) in this data set
   */
  private Map _cellVarsToBadVals = new HashMap();

  /**
   * The cell variables are NOT considered axis Dimensions, and will NOT be counted
   * by a call to getNumAxes().  Cell values are stored in a one-dimensional array for.
   * each cell variable.  The index position of a cell value in this array corresponds
   * to some coordinate in N-dimensional space.
   */
  private Dimension[] _cellVariables = new Dimension[0];

  /**
   * Map associating a cell variable with an array of its values
   */
  private Map _cellVarsToValues = new HashMap();
  /**
   * Maps a cell variable with an double[2] array of its min and max values
   */
  private Map _cellVarsToMinMax = new HashMap();

  /**
   * Multipliers allow us to calculate a cell variable
   * index given a coordinate in N-dimensional space.
   */
  private int[] _multipliers = null;

  /**
   * Constructs a new NDimDataSet with the submitted axis Dimensions.  For instance,
   * in a time-height plot of temperature, the independent axis Dimensions would be
   * "time" and "height".
   * <p/>
   * The second argument represents the cell variable (e.g. temperature). It is
   * NOT an axis Dimension, and will NOT be counted by a call to getNumAxes().
   */
  public NDimDataSet(Dimension[] axes, Dimension cellVariable)
  {
    this( axes, new Dimension[]{ cellVariable } );
  }

  /**
   * Constructs a new NDimDataSet with the submitted axis Dimensions.  For instance, in
   * a time-height plot of wind speed and wind direction, the independent axis Dimensions
   * would be "time" and "height".
   * <p/>
   * The second argument represents the cell variables (e.g. wind speed, wind direction).
   * These are NOT axis Dimensions, and will NOT be counted by a call to getNumAxes().
   */
  public NDimDataSet(Dimension[] axes, Dimension[] cellVariables)
  {
    if( null == axes || null == cellVariables )
      throw new RuntimeException("NDimDataSet received null axes or cellVariables.");

    int[] axisSizes = new int[ axes.length ];

    // Create arrays to hold the axes' values.
    int totalNumCells = 1;
    for (int i = 0; i < axes.length; i++)
    {
      totalNumCells = totalNumCells * axes[i].getSize();
      _dimsToValues.put( axes[i], null );

      axisSizes[i] = axes[i].getSize();
    }

    // Create arrays to hold cellVariable
    _cellVariables = cellVariables;
    for( int j=0; j < _cellVariables.length; j++ )
    {
      _cellVariables[j].setSize( totalNumCells ); // in a 3x2x1 set, there will be 6 cells
      _cellVarsToValues.put( _cellVariables[j], null );
    }

    // Create array to hold Dimension multipliers
    setMultipliers( axisSizes );
  }

  public String getName()
  {
    return _name;
  }
  public void setName( String name )
  {
    _name = name;
  }

  /**
   * Convert the values of the given axis Dimension to the submitted Unit
   * @param targetUnit Unit
   * @throws ConversionException
   */
  public void convertAxisValuesTo( Dimension dim, Unit targetUnit )
  throws ConversionException
  {
    Unit origUnit = dim.getUnit();
    if( !origUnit.equals( targetUnit ) )
    {
      UnitConverter converter = UnitConverter.createConverter( dim.getUnit(), targetUnit );
      Object axisValues = getAxisValues( dim );

      axisValues = getValuesManager(dim).convertValues( axisValues, converter );

      _dimsToValues.put( dim, axisValues );

      // Clear our min/max cache, since values have changed
      _dimsToMinMax.clear();

      dim.setUnit( targetUnit );
    }
  }

  /**
   * Convert the cell values of the specified cell variable to the submitted Unit
   * @param cellVarName : the name of the Dimension representing the cell variable
   * to be converted
   * @param targetUnit Unit
   * @throws ConversionException
   */
  public void convertCellValuesTo( String cellVarName, Unit targetUnit )
  throws ConversionException
  {
    Dimension cellVar = getCellVariable( cellVarName );

    if( null == cellVar )
      return;

    convertCellValuesTo( cellVar, targetUnit );
  }

  /**
   * Convert the cell values of the FIRST CELL VARIABLE to the submitted Unit
   * @param targetUnit Unit
   * @throws ConversionException
   */
  public void convertCellValuesTo( Unit targetUnit )
  throws ConversionException
  {
    convertCellValuesTo( _cellVariables[0], targetUnit );
  }

  public void convertCellValuesTo( Dimension cellVariable, Unit targetUnit )
  throws ConversionException
  {
    Unit origUnit = cellVariable.getUnit();
    Object cellValues = _cellVarsToValues.get( cellVariable );

    if( !origUnit.equals( targetUnit ) )
    {
      UnitConverter converter = UnitConverter.createConverter( origUnit, targetUnit );

      cellValues = getValuesManager(cellVariable).convertValues( cellValues, converter );
      _cellVarsToValues.put( cellVariable, cellValues );

      convertCellVariableTo( cellVariable, targetUnit, converter );
    }
  }

  // This handles converting the cellVariable's missing, bad,
  // min. and max. values, and sets the cellVariable's Unit.
  // It does NOT convert the cellVariables' cell values!
  private void convertCellVariableTo( Dimension cellVariable, Unit targetUnit, UnitConverter converter )
  {
    Double missingValue = (Double) _cellVarsToMissingVals.get( cellVariable );
    Double badValue = (Double) _cellVarsToBadVals.get( cellVariable );

    // Convert BAD and MISSING values
    if( null != badValue )
    {
      badValue = new Double( converter.convert( badValue.doubleValue() ) );
      _cellVarsToBadVals.put( cellVariable, badValue );
    }

    if( null != missingValue )
    {
      missingValue = new Double( converter.convert( missingValue.doubleValue() ) );
      _cellVarsToMissingVals.put( cellVariable, missingValue );
    }

    // Clear our min/max cache, since values have changed
    _cellVarsToMinMax.put( cellVariable, null );

    cellVariable.setUnit( targetUnit );
  }

  /**
   * Increase the # of ticks on the referenced axis by the submitted amount.
   * If non-null cell value arrays exist, this method will insert new, empty
   * cells into these arrays in the appropriate positions.
   * <p/>
   * NOTE that in a multi-dimensional NDimDataSet, a cell value array fills
   * the entire space of the data set.  Thus an extension of one axis in this
   * space (e.g., the y-axis in an {x,y,z} space) will require insertion of new,
   * empty cells at regular intervals WITHIN the existing cell value arrays.
   * <pre>
      In a 3x2x2 space, a cell value array would have 12 cells,
        corresponding to the following [x,y,z] coordinates:

           cell value array = { [0,0,0], [1,0,0], [2,0,0],
                                [0,1,0], [1,1,0], [2,1,0],
                                  [0,0,1], [1,0,1], [2,0,1],
                                  [0,1,1], [1,1,1], [2,1,1] }

        Extending the y-axis by 2 would require inserting new, empty
        cells into this array as follows:

           cell value array = { [0,0,0], [1,0,0], [2,0,0],  <-- 6 contiguous pre-existing cells
                                [0,1,0], [1,1,0], [2,1,0],
                                [0,2,0], [1,2,0], [2,2,0],  <-- 6 contiguous new cells
                                [0,3,0], [1,3,0], [2,3,0],
                                  [0,0,1], [1,0,1], [2,0,1],  <-- 6 contiguous pre-existing cells
                                  [0,1,1], [1,1,1], [2,1,1],
                                  [0,2,1], [1,2,1], [2,2,1],  <-- 6 more contiguous new cells
                                  [0,3,1], [1,3,1], [2,3,1] }
   * </pre>
   * In the case described above, the 'extendBy' value is '2'; the 'contiguousOldCells'
   * (number of pre-existing cells in a contiguous group) is '6'; the 'contiguousNewCells'
   * (number of new cells in a contiguous group) is '6', and the extraCellCount (total
   * number of new cells) is '12'.
   */
  public void extendAxis( Dimension targetAxis, int extendBy )
  {
    int axisSize = targetAxis.getSize();

    int cardinality = getCardinality( targetAxis );
    int multiplier = getMultiplier( cardinality );

    // Number of pre-existing cells in a contiguous group
    int contiguousOldCells = multiplier * axisSize;

    // Number of new, empty cells in a contiguous group
    int contiguousNewCells = multiplier * extendBy;

    // Set new axis size
    targetAxis.setSize( axisSize + extendBy );

    // To get the number of extra cells needed (the 'extraCellCount'), multiple
    // together the sizes of all axes other than the target axis.  Then multiply
    // the result by the extendBy number.  If the target axis is the only axis,
    // simply use the extendBy number.
    Dimension[] allAxes = getAxes();
    int[] newAxisSizes = new int[ allAxes.length ]; // Used later to setMultipliers
    int extraCellCount = extendBy;
    for( int i=0; i < allAxes.length; i++ )
    {
      if( !allAxes[i].getName().equals( targetAxis.getName() ) )
      {
        extraCellCount = extraCellCount * allAxes[i].getSize();
        newAxisSizes[i] = allAxes[i].getSize();
      }
      else
        newAxisSizes[i] = targetAxis.getSize(); // the new, extended size
    }



    // Insert new, empty cells at regular intervals within the existing cell arrays
    for( int i=0; i < _cellVariables.length; i++ )
    {
      // Set new cell variable size
      int origSize =  _cellVariables[i].getSize();
      int newSize = origSize + extraCellCount;
      _cellVariables[i].setSize( newSize );

      Object origValuesArray = getCellValues( _cellVariables[i] );
      if( origValuesArray == null )
        continue;

      // Cell variables with non-null origValuesArray have ValuesManagers
      ValuesManager valuesMgr = getValuesManager( _cellVariables[i] );
      Object extendedValuesArray = valuesMgr.createArray( newSize );

      Double missingValue = new Double( getMissingValue( _cellVariables[i] ) );
      Object thisValue = missingValue;

      // Here is where we perform the insertion of new, empty cells
      int counter = 1;
      int origValuesIndex = 0;
      for( int v=0; v < newSize; v++ )
      {
        if( counter > (contiguousOldCells + contiguousNewCells) )
          counter = 1;

        // This position in the extendedValuesArray has pre-existing cell values.
        if( counter <= contiguousOldCells )
        {
          thisValue = valuesMgr.getValue( origValuesArray, origValuesIndex );
          origValuesIndex++;
        }

        // ELSE, we are in an "extended" section of the extendedValuesArray,
        // and thus set no value on this new, empty cell.
        else
          thisValue = missingValue;

        try
        {
          valuesMgr.setValue( v, extendedValuesArray, thisValue );
        }
        catch( Exception exc )
        {
          _log.warning( "NDimDataSet.extendAxis: could not set value "+thisValue+" at index " +
                        v + " of cell dimension " + _cellVariables[i].getName() +": " + exc );
        }

        counter++;
      }

      // Now set the extendedValuesArray on the cell variable.
      // NOTE that we don't call setCellValues(...), because we
      // don't want to nullify the min/max
      _cellVarsToValues.put( _cellVariables[i], extendedValuesArray );
    }

    // Create array to hold Dimension multipliers
    setMultipliers( newAxisSizes );
  }

//////////////////////////////////// GETTERS ////////////////////////////////////

  /****** START: IS BAD/MISSING/ERROR VALUE ******/
  public boolean isBadValue( Object value )
  {
    return ( value instanceof Number ) ?
      isBadValue( ( (Number)value ).doubleValue() ) :
      false;
  }
  public boolean isMissingValue( Object value )
  {
    return ( value instanceof Number ) ?
      isMissingValue( ( (Number)value ).doubleValue() ) :
      false;
  }
  public boolean isErrorValue( Object value )
  {
    return ( value instanceof Number ) ?
      isErrorValue( ( (Number)value ).doubleValue() ) :
      false;
  }
  public boolean isBadValue( String cellVarName, Object value )
  {
    return ( value instanceof Number ) ?
      isBadValue( cellVarName, ( (Number)value ).doubleValue() ) :
      false;
  }
  public boolean isMissingValue( String cellVarName, Object value )
  {
    return ( value instanceof Number ) ?
      isMissingValue( cellVarName, ( (Number)value ).doubleValue() ) :
      false;
  }
  public boolean isErrorValue( String cellVarName, Object value )
  {
    return ( value instanceof Number ) ?
      isErrorValue( cellVarName, ( (Number)value ).doubleValue() ) :
      false;
  }
  public boolean isBadValue( Dimension cellVariable, Object value )
  {
    return ( value instanceof Number ) ?
      isBadValue( cellVariable, ( (Number)value ).doubleValue() ) :
      false;
  }
  public boolean isMissingValue( Dimension cellVariable, Object value )
  {
    return ( value instanceof Number ) ?
      isMissingValue( cellVariable, ( (Number)value ).doubleValue() ) :
      false;
  }
  public boolean isErrorValue( Dimension cellVariable, Object value )
  {
    return ( value instanceof Number ) ?
      isErrorValue( cellVariable, ( (Number)value ).doubleValue() ) :
      false;
  }
  public boolean isBadValue( double value )
  {
    return isMatchingValue( value, getBadValue() );
  }
  public boolean isMissingValue( double value )
  {
    return isMatchingValue( value, getMissingValue() );
  }
  public boolean isErrorValue( double value )
  {
    boolean isBad = isBadValue( value );
    boolean isMissing = isMissingValue( value );

    return ( isBad || isMissing );
  }
  public boolean isBadValue( String cellVarName, double value )
  {
    return isMatchingValue( value, getBadValue( cellVarName ) );
  }
  public boolean isBadValue( Dimension cellVariable, double value )
  {
    return isMatchingValue( value, getBadValue( cellVariable ) );
  }
  public boolean isMissingValue( String cellVarName, double value )
  {
    return isMatchingValue( value, getMissingValue( cellVarName ) );
  }
  public boolean isMissingValue( Dimension cellVariable, double value )
  {
    return isMatchingValue( value, getMissingValue( cellVariable ) );
  }
  public boolean isErrorValue( String cellVarName, double value )
  {
    boolean isBad = isBadValue( cellVarName, value );
    boolean isMissing = isMissingValue( cellVarName, value );

    return ( isBad || isMissing );
  }
  public boolean isErrorValue( Dimension cellVariable, double value )
  {
    boolean isBad = isBadValue( cellVariable, value );
    boolean isMissing = isMissingValue( cellVariable, value );

    return ( isBad || isMissing );
  }
  private boolean isMatchingValue( double a, double b )
  {
    if( Double.isNaN(a) )
      return Double.isNaN(b);

    else
      return ( !Double.isNaN(b) && a == b );
  }
  /****** END: IS BAD/MISSING/ERROR VALUE ******/

  /**
   * Get the bad value of the FIRST CELL VARIABLE in this data set
   *
   * @return double The bad value
   */
  public double getBadValue()
  {
    return getBadValue( _cellVariables[0] );
  }

  /**
   * Get the bad value of the specified cell variable in this data set
   *
   * @return double The bad value
   */
  public double getBadValue( String cellVarName )
  {
    Dimension cellVar = getCellVariable( cellVarName );

    if( null == cellVar )
      return Double.NaN;

    return getBadValue( cellVar );
  }

  public double getBadValue( Dimension cellVariable )
  {
    Double badValue = (Double) _cellVarsToBadVals.get( cellVariable );
    return ( null == badValue ) ? Double.NaN : badValue.doubleValue();
  }

  /**
   * Get the missing value of the FIRST CELL VARIABLE in this data set
   *
   * @return double The missing value
   */
  public double getMissingValue()
  {
    return getMissingValue( _cellVariables[0] );
  }

  /**
   * Get the missing value of the specified cell variable in this data set
   *
   * @return double The missing value
   */
  public double getMissingValue( String cellVarName )
  {
    Dimension cellVar = getCellVariable( cellVarName );

    if( null == cellVar )
      return Double.NaN;

    return getMissingValue( cellVar );
  }

  public double getMissingValue( Dimension cellVariable )
  {
    Double missingValue = (Double) _cellVarsToMissingVals.get( cellVariable );
    return ( null == missingValue ) ? Double.NaN : missingValue.doubleValue();
  }

  // May return null
  public Object getAxisValue( Dimension axisDim, int index )
  {
    Object axisValues = getAxisValues( axisDim );

    return getValuesManager(axisDim).getValue( axisValues, index );
  }

  /**
   * Returns the value of the requested axis index as a double.  If the value cannot
   * be cast to a double, returns Double.NaN.
   */
  public double getAxisValueDouble( Dimension axisDim, int cellIndex )
  {
    Object axisValues = getAxisValues( axisDim );

    return getValuesManager(axisDim).getValueDouble( axisValues, cellIndex );
  }

  /**
   * Returns null if the submitted Dimension is not in this data set.
   */
  public Object getAxisValues(Dimension dim)
  {
    return _dimsToValues.get(dim);
  }

  /**
   * Returns an ordered array of the axis values at the point in our
   * n-dimensional space corresponding to the submitted cell-values index.
   *
   * @param cellCoords int[]
   * @return Object[]
   */
  public Object[] getAxisValues( int cellIndex )
  {
    int[] cellCoords = getCellCoords( cellIndex );

    Dimension[] axes = getAxes();
    Object[] axisValues = new Object[ axes.length ];
    for( int i=0; i < axes.length; i++ )
    {
      axisValues[i] = getAxisValue( axes[i], cellCoords[i] );
    }

//    int axisSizeProduct = 1; // product of previous axes' lengths
//    ValuesManager vm = null;
//    for( int i=0; i < axes.length; i++ )
//    {
//      Object thisAxisValues = getAxisValues( axes[i] );
//
//      vm = getValuesManager( axes[i] );
//      int valuesCount = vm.getArraySize( thisAxisValues );
//
//      int floorQuotient = (int) Math.floor( cellIndex / axisSizeProduct );
//      int thisAxisIndex = floorQuotient % valuesCount;
//      axisValues[i] = vm.getValue( thisAxisValues, thisAxisIndex );
//
//      axisSizeProduct = axisSizeProduct * valuesCount;
//    }

    return axisValues;
  }

  /**
   * Given an array of axis values, return the cell-values index representing the
   * point in our n-dimensional space which corresponds to the submitted values.
   *
   * @param axesTargetValues Object[]
   * @return int[]
   * @throws Exception
   */
  public int getCellIndex( Object[] axesTargetValues )
  throws Exception
  {
    Dimension[] axes = getAxes();
    if( axesTargetValues.length != axes.length )
    {
      throw new Exception( "NDimDataSet.getAxisIndices has "+axes.length+
                           ", but received "+axesTargetValues.length+" axis values" );
    }

    int[] cellCoords = new int[ axes.length ];
    int foundCount = 0;
    for( int i=0; i < axes.length; i++ )
    {
      ValuesManager vm = getValuesManager( axes[i] );
      Object thisAxisValues = getAxisValues( axes[i] );
      int valuesCount = vm.getArraySize( thisAxisValues );

      Object targetValue = vm.castValue( axesTargetValues[i] );

      int minIndex = 0;
      int maxIndex = valuesCount - 1;
      while( true )
      {
        int curIndex = (int) Math.floor( (minIndex+maxIndex) / 2 );

        /******/
        // Check to see if the axis value at one of our three
        // indices equals the target value for this axis.
        if( vm.valueEquals(targetValue, thisAxisValues, minIndex) )
        {
          cellCoords[i] = minIndex;
          foundCount++;
          break; // break out of the while loop
        }
        else if( vm.valueEquals(targetValue, thisAxisValues, curIndex) )
        {
          cellCoords[i] = curIndex;
          foundCount++;
          break; // break out of the while loop
        }
        else if( vm.valueEquals(targetValue, thisAxisValues, maxIndex) )
        {
          cellCoords[i] = maxIndex;
          foundCount++;
          break;
        }

        /******/
        // If this axis value is a number, "hone in" on the
        // target value by re-adjusting the min/max index
        Object thisValue = vm.getValue( thisAxisValues, curIndex );
        if( thisValue instanceof Number )
        {
          if( minIndex == curIndex || maxIndex == curIndex )
          {
            throw new Exception( "NDimDataSet.getAxisIndices could not find index for value "+
                                 axesTargetValues[i]+" in axis #"+i );
          }

          double thisValueD = ( (Number)thisValue ).doubleValue();
          double targetValueD = ( (Number)targetValue ).doubleValue();
          if( thisValueD < targetValueD  )
            minIndex = curIndex;
          else if( thisValueD > targetValueD  )
            maxIndex = curIndex;
        }

        // If this axis value is not a number, we have to iterate through all
        // the axis values - we can't use '>' and '<' concepts to "hone in".
        else
        {
          if( Math.abs(maxIndex-minIndex) <= 1 )
          {
            throw new Exception( "NDimDataSet.getAxisIndices could not find index for value "+
                                 axesTargetValues[i]+" in axis #"+i );
          }

          minIndex++;
          maxIndex--;
        }
      }
    }

    if( foundCount <  axes.length )
      throw new Exception( "NDimDataSet.getAxisIndices could not find axis indices for all target values" );

    return getCellIndex( cellCoords );
  }

  /**
   * The first Dimension has cardinality "1'; the second has cardinality "2'; etc.
   */
  public int getCardinality(Dimension dim)
  {
    return _dimsToValues.indexOf(dim) + 1;
  }

  /**
   * Get the index of the cell at the submitted coordinates.
   *
   * @param cellCoords
   * @return int : cell index
   */
  public int getCellIndex( int[] cellCoords )
  {
    int cellIndex = 0;
    for (int i = 0; i < cellCoords.length; i++)
    {
      int cardinality = i + 1;
      int multiplier = getMultiplier(cardinality);

      cellIndex += cellCoords[i] * multiplier;
    }

    return cellIndex;
  }

  /**
   * Given a cell index (NOT a cell value), return the coordinates of that cell.
   *
   * @param cellIndex : NOT cell value
   * @return int[] : coordinates of cell at specified index
   */
  public int[] getCellCoords( int cellIndex )
  {
    int axisCount = getNumAxes();
    int[] coords = new int[ axisCount ];

    for( int cardinality=axisCount; cardinality > 0; cardinality-- )
    {
      int multiplier = getMultiplier( cardinality );
      if( cellIndex >= multiplier )
      {
        coords[ cardinality-1 ] = cellIndex / multiplier;
        cellIndex = cellIndex - ( coords[ cardinality-1 ] * multiplier );
      }
      else
        coords[ cardinality-1 ] = 0;
    }

    return coords;
  }

  /**
   * Returns the values of the specified cell variable in the N-dimensional space's cells,
   * in index order.  Returns null if no Dimension with the submitted name exists.
   * @param cellVarName : the name of the Dimension representing the cell variable
   */
  public Object getCellValues( String cellVarName )
  {
    Dimension cellVar = getCellVariable( cellVarName );

    if( null == cellVar )
      return null;

    return getCellValues( cellVar );
  }

  public Dimension[] getCellVariables()
  {
    return _cellVariables;
  }

  /**
   * Returns the values of the FIRST CELL VARIABLE in
   * the N-dimensional space's cells, in index order.
   */
  public Object getCellValues()
  {
    return getCellValues( _cellVariables[0] );
  }

  public Object getCellValues( Dimension cellVariable )
  {
    return _cellVarsToValues.get( cellVariable );
  }

  /**
   * Returns the value of the specified cell variable in
   * the N-dimensional space's cells, at the submitted index.
   * @param cellVarName : the name of the Dimension representing the cell variable
   */
  public Object getCellValue( String cellVarName, int cellIndex )
  {
    Dimension cellVar = getCellVariable( cellVarName );

    if( null == cellVar )
      return null;

    return getCellValue( cellVar, cellIndex );
  }

  /**
   * Returns the value of the FIRST CELL VARIABLE in the
   * N-dimensional space's cells, at the submitted index.
   */
  public Object getCellValue( int cellIndex )
  {
    return getCellValue( _cellVariables[0], cellIndex );
  }

  // May return null
  public Object getCellValue( Dimension cellVariable, int cellIndex )
  {
    Object cellValues = getCellValues( cellVariable );

    return getValuesManager(cellVariable).getValue( cellValues, cellIndex );
  }

  /**
   * Returns the value of the specified cell variable as a double.
   * If the value cannot be cast to a double, returns Double.NaN.
   */
  public double getCellValueDouble( String cellVarName, int cellIndex )
  {
    Dimension cellVar = getCellVariable( cellVarName );

    if( null == cellVar )
      return Double.NaN;

    return getCellValueDouble( cellVar, cellIndex );
  }

  /**
   * Returns the value of the FIRST CELL VARIABLE as a double.  If the value cannot
   * be cast to a double, returns Double.NaN.
   */
  public double getCellValueDouble( int cellIndex )
  {
    return getCellValueDouble( _cellVariables[0], cellIndex );
  }

  /**
   * Returns the value of the requested cell as a double.  If the value cannot
   * be cast to a double, returns Double.NaN.
   */
  public double getCellValueDouble( Dimension cellVariable, int cellIndex )
  {
    Object cellValues = getCellValues( cellVariable );

    return getValuesManager(cellVariable).getValueDouble( cellValues, cellIndex );
  }

  /**
   * This will return an array of cell values, from the indicated cell variable, representing
   * a subset of the N-dimensional space. The argument defines the boundaries of this subset by
   * specifying the min and max values for each of this N-dimensional space's axes. For example,
   * given a 3-dimensional space of 5 x 6 x 4, a subset of 3 x 2 x 4 could be defined by this
   * method's argument as follows:
   * <pre>
     3-D SUBSET (3 x 2 x 4)
       axisIndexRanges[0] = int[] { 2, 4 } ... range of three cells for the first Dimension
       axisIndexRanges[1] = int[] { 4, 5 } ... range of two cells for the second Dimension
       axisIndexRanges[2] = int[] { 0, 3 } ... range of four cells for the third Dimension
   * </pre>
   * <p/>
   * Note that the sub-space can also be defined as a plane, line, or point:
   * <p/>
   * <pre>
     PLANE (3 x 2 x 1)
       axisIndexRanges[0] = int[] { 2, 4 } ... range of three cells for the first Dimension
       axisIndexRanges[1] = int[] { 4, 5 } ... range of two cells for the second Dimension
       axisIndexRanges[2] = int[] { 3, 3 } ... range of ONE CELL for the third Dimension

     LINE (3 x 1 x 1)
       axisIndexRanges[0] = int[] { 2, 4 } ... range of three cells for the first Dimension
       axisIndexRanges[1] = int[] { 5, 5 } ... range of ONE CELL for the second Dimension
       axisIndexRanges[2] = int[] { 3, 3 } ... range of ONE CELL for the third Dimension

     POINT (1 x 1 x 1)
       axisIndexRanges[0] = int[] { 2, 2 } ... range of ONE CELL for the first Dimension
       axisIndexRanges[1] = int[] { 5, 5 } ... range of ONE CELL for the second Dimension
       axisIndexRanges[2] = int[] { 3, 3 } ... range of ONE CELL for the third Dimension
   * </pre>
   * @return subset array, or null if no Dimension with the submitted name exists.
   */
  public Object getCellValueSubset( String cellVarName, int[][] axisIndexRanges )
  {
    Dimension cellVar = getCellVariable( cellVarName );

    if( null == cellVar )
      return null;

    return getCellValueSubset( cellVar, axisIndexRanges );
  }

  /**
   * The following method acts on the FIRST CELL VARIABLE in this NDimDataSet.
   * See getCellValueSubset( String, int[][] ) for documentation.
   */
  public Object getCellValueSubset( int[][] axisIndexRanges )
  {
    return getCellValueSubset( _cellVariables[0], axisIndexRanges );
  }

  public Object getCellValueSubset( Dimension cellVariable, int[][] axisIndexRanges )
  {
    int[] currentCellCoords = new int[ getNumAxes() ];

    int subsetSize = 1;
    for( int i=0; i < axisIndexRanges.length; i++ )
    {
      // At first, current cell coords use the min. range values
      currentCellCoords[i] = axisIndexRanges[i][0];
      int range = ( axisIndexRanges[i][1] - axisIndexRanges[i][0] ) + 1;
      subsetSize = subsetSize * range;
    }

    ValuesManager manager = getValuesManager( cellVariable );
    // Full set of existing cell values
    Object cellValues = getCellValues( cellVariable );
    // New, empty array to hold subset values
    Object subsetArray = manager.createArray( subsetSize );

    int cellIndex = 0;
    for( int j=0; j < subsetSize; j++ )
    {
      cellIndex = getCellIndex( currentCellCoords );

      // Get value from full set of existing cell values
      Object cellValue = manager.getValue( cellValues, cellIndex );

      // Set value in subsetArray
      try
      {
        manager.setValue( j, subsetArray, cellValue );
      }
      catch( Exception exc )
      {
        _log.warning( "NDimDataSet.getCellValueSubset: could not set value for index "+j+" in subset: "+exc );
      }

      // Increment cell coords to find next cell value
      currentCellCoords  = incrementCellCoords( currentCellCoords, axisIndexRanges );
    }

    return subsetArray;
  }

  /**
   * Get a new Object containing the submitted axis' values,
   * from the startIndex to the endIndex (inclusive).
   *
   * @param axis Dimension
   * @param startIndex int
   * @param endIndex int
   * @return Object
   * @throws Exception
   */
  public Object getAxisValueSubset( Dimension axis, int startIndex, int endIndex )
  throws Exception
  {
    Object axisValues = getAxisValues( axis );
    return getValuesManager(axis).getSubset( axisValues, startIndex, endIndex );
  }

  public Dimension getCellVariable( String cellVarName )
  {
    Dimension retCellVar = null;
    for( int i=0; i < _cellVariables.length; i++ )
    {
      if( _cellVariables[i].getName().equals( cellVarName ) )
      {
        retCellVar = _cellVariables[i];
        break;
      }
    }

//    this log message does not seem necessary.  Most code that calls this method deals with the null value appropriately
//    and therefore neither the user nor the developer need to know about this
//    if( null == retCellVar )
//      _log.fine( "NDimDataSet.getCellVariable: '"+cellVarName+"' is not an existing cell variable." );

    return retCellVar;
  }

  public Dimension[] getAxes()
  {
    return (Dimension[]) _dimsToValues.keySet().toArray( new Dimension[0] );
  }

  public Dimension getAxis( int cardinality )
  {
    return (Dimension) _dimsToValues.getEntryAt(cardinality - 1)[0];
  }

  protected Dimension getAxis( String axisName )
  {
    Dimension retAxis = null;

    Dimension[] axes = getAxes();
    for( int i=0; i < axes.length; i++ )
    {
        if( axes[i].getName().equals( axisName ) )
        {
          retAxis = axes[i];
          break;
        }
    }

    if( null == retAxis )
      _log.warning( "NDimDataSet.getAxis: '"+axisName +"' is not an existing axis." );

    return retAxis;
  }

  private Object getAxisMinMax( Dimension dim )
  {
    if( !_dimsToMinMax.containsKey( dim ) )
    {
      Object axisValues = getAxisValues(dim);
      Object minMax = getValuesManager(dim).getAxisMinMax( axisValues );

      _dimsToMinMax.put( dim, minMax  );
    }

    return _dimsToMinMax.get( dim );
  }

  private Object getCellMinMax( Dimension cellVar )
  {
    Object cellMinMax = _cellVarsToMinMax.get( cellVar );
    if( null == cellMinMax )
    {
      Object cellValues = getCellValues( cellVar );

      double badValue = getBadValue( cellVar );
      double missingValue = getMissingValue( cellVar );
      cellMinMax = getValuesManager(cellVar).getCellMinMax( cellValues, badValue, missingValue );

      _cellVarsToMinMax.put( cellVar, cellMinMax );
    }

    return cellMinMax;
  }

  /**
   * Returns Double.NaN if no data is available or 'max' does not apply
   */
  public double getMaxAxisValue(Dimension dim)
  {
    Object minMaxArray = getAxisMinMax( dim );

    if( null != minMaxArray )
      return getValuesManager(dim).getMax( minMaxArray );
    else
      return Double.NaN;
  }

  /**
   * Returns the max cell value for the FIRST CELL VARIABLE
   * @return double, or Double.NaN if no data is available or 'max' does not apply
   */
  public double getMaxCellValue()
  {
    Object minMaxArray = getCellMinMax( _cellVariables[0] );

    if( null != minMaxArray )
      return getValuesManager( _cellVariables[0] ).getMax( minMaxArray );
    else
      return Double.NaN;
  }

  /**
   * Returns the max cell value for the indicated cell variable.
   * @return double, or Double.NaN if no data is available or 'max' does not apply
   */
  public double getMaxCellValue( String cellVarName )
  {
    Dimension cellVar = getCellVariable( cellVarName );
    Object minMaxArray = getCellMinMax( cellVar );

    if( null != minMaxArray )
      return getValuesManager( cellVar ).getMax( minMaxArray );
    else
      return Double.NaN;
  }

  /**
   * Returns the min axis value for the indicated axis.
   * @return double, or Double.NaN if no data is available or 'min' does not apply
   */
  public double getMinAxisValue(Dimension dim)
  {
    Object minMaxArray = getAxisMinMax( dim );

    if( null != minMaxArray )
      return getValuesManager( dim ).getMin( minMaxArray );
    else
      return Double.NaN;
  }

  /**
   * Returns the min cell value for the FIRST CELL VARIABLE
   * @return double, or Double.NaN if no data is available or 'min' does not apply
   */
  public double getMinCellValue()
  {
    Object minMaxArray = getCellMinMax( _cellVariables[0] );

    if( null != minMaxArray )
      return getValuesManager( _cellVariables[0] ).getMin( minMaxArray );
    else
      return Double.NaN;
  }

  /**
   * Returns the min cell value for the indicated cell variable.
   * @return double, or Double.NaN if no data is available or 'min' does not apply
   */
  public double getMinCellValue( String cellVarName )
  {
    Dimension cellVar = getCellVariable( cellVarName );
    Object minMaxArray = getCellMinMax( cellVar );

    if( null != minMaxArray )
      return getValuesManager( cellVar ).getMin( minMaxArray );
    else
      return Double.NaN;
  }

  public int getNumAxes()
  {
    return _dimsToValues.size();
  }

  /**
   * Returns true if submitted Dimension (axis or cell) contains any valid
   * data (data that is not 'bad' or 'missing' values and is not Double.NaN).
   *
   * @param values Object
   * @return boolean
   */
  public boolean hasValidData( Dimension dim )
  {
    if( null == dim )
      return false;

    Object values = getCellValues(dim);

    if( null == values )
      values = getAxisValues(dim);

    if( null == values )
      return false;

    double badValue = getBadValue(dim);
    double missingValue = getMissingValue(dim);

    return getValuesManager(dim).hasValidData( values, badValue, missingValue );
  }

//////////////////////////////////// SETTERS ////////////////////////////////////

  /**
   * Set the bad value of this data set for the FIRST CELL VARIABLE
   *
   * @param badValue double The bad value
   */
  public void setBadValue( double badValue )
  {
    _cellVarsToBadVals.put( _cellVariables[0], new Double( badValue ) );
  }

  /**
   * Set the bad value of this data set for the indicated cell variable
   *
   * @param badValue double The bad value
   */
  public void setBadValue( String cellVarName, double badValue )
  {
    setBadValue( getCellVariable( cellVarName ), badValue );
  }

  public void setBadValue( Dimension cellVariable, double badValue )
  {
    if( null == cellVariable )
      return;

    _cellVarsToBadVals.put( cellVariable, new Double( badValue ) );
  }

  /**
   * Set the missing value of this data set for the FIRST CELL VARIABLE
   *
   * @param missingValue double The missing value
   */
  public void setMissingValue( double missingValue )
  {
    _cellVarsToMissingVals.put( _cellVariables[0], new Double( missingValue ) );
  }

  /**
   * Set the missing value of this data set for the indicated cell variable
   *
   * @param missingValue double The missing value
   */
  public void setMissingValue( String cellVarName, double missingValue )
  {
    setMissingValue( getCellVariable( cellVarName ), missingValue );
  }

  public void setMissingValue( Dimension cellVariable, double missingValue )
  {
    if( null == cellVariable )
      return;

    _cellVarsToMissingVals.put( cellVariable, new Double( missingValue ) );
  }

  /**
   * Set the value of the given axis Dimension, at the submitted axisIndex, to the submitted value.
   */
  public void setAxisValue(Dimension dim, int axisIndex, Object value)
  {
    setValuesManager( dim, value, true );

    Object axisValues = getAxisValues(dim);

    if (null == axisValues)
      throw new RuntimeException("NDimDataSet.setAxisValue: no values defined " +
                                 "for Dimension '" + dim.getName() + "'");

    // Extend the axis to encompass the submitted index, if necessary
    if( axisIndex > dim.getSize() -1 )
        extendAxis( dim, (axisIndex - dim.getSize()) + 1 );

    try
    {
      getValuesManager(dim).setValue( axisIndex, axisValues, value );
    }
    catch( Exception exc )
    {
      _log.warning( "NDimDataSet.setAxisValue for Dimension '"+dim.getName()+"' failed: "+exc );
      return;
    }

    _dimsToValues.put( dim, axisValues );

    // Clear our min/max cache, since values have changed
    _dimsToMinMax.clear();
  }

  /**
   * Set the values for the submitted axis Dimension.
   */
  public void setAxisValues(Dimension dim, Object values)
  {
    _dimsToValues.put(dim, values);

    setValuesManager( dim, values, true );

    _dimsToMinMax.clear();
  }

  /**
   * Set a value for the FIRST CELL VARIABLE at the given cellIndex. For instance,
   * if "temperature" is the first cell variable, arguments of "0" and "30" would
   * set the 1st (index=0) temperature value to "30".
   */
  public void setCellValue( int cellIndex, Object value )
  {
    setCellValue( _cellVariables[0], cellIndex, value );
  }

  /**
   * Set a value for the indicated cell variable at the given cellIndex. For instance,
   * if "temperature" is the indicated cell variable, arguments of "0" and "30" would
   * set the 1st (index=0) temperature value to "30".
   */
  public void setCellValue( String cellVarName, int cellIndex, Object value )
  {
    Dimension cellVar = getCellVariable( cellVarName );

    if( null == cellVar )
      return;

    setCellValue( cellVar, cellIndex, value );
  }

  public void setCellValue( Dimension cellVariable, int cellIndex, Object value )
  {
    setValuesManager( cellVariable, value, false );

    Object cellValues = getCellValues( cellVariable );

    if (null == cellValues)
      throw new RuntimeException("NDimDataSet.setCellValue: no values defined " +
                                 "for Dimension '" + cellVariable.getName() + "'");

    try
    {
      getValuesManager(cellVariable).setValue( cellIndex, cellValues, value );
    }
    catch( Exception exc )
    {
      _log.severe( "NDimDataSet.setCellValue for Dimension '"+cellVariable.getName()+"' failed: "+exc );
      return;
    }

    _cellVarsToValues.put( cellVariable, cellValues );

    // Clear our min/max cache, since values have changed
    _cellVarsToMinMax.put( cellVariable, null );
  }

  /**
   * Set the data for the FIRST CELL VARIABLE.
   */
  public void setCellValues(Object values)
  {
    setCellValues( _cellVariables[0], values );
  }

  /**
   * Sets the data for the indicated cell variable
   */
  public void setCellValues( String cellVarName, Object values)
  {
    Dimension cellVar = getCellVariable( cellVarName );

    if( null == cellVar )
      return;

    setCellValues( cellVar, values );
  }

  public void addCellVariable( Dimension cellVariable )
  {
    int cellArraySize = 1;
    Dimension[] axes = getAxes();
    for( int i=0; i < axes.length; i++ )
    {
      cellArraySize = cellArraySize * axes[i].getSize();
    }
    cellVariable.setSize( cellArraySize );

    List existingCellVars = new ArrayList( Arrays.asList( getCellVariables() ) );
    existingCellVars.add( cellVariable );
    _cellVariables = (Dimension[]) existingCellVars.toArray( new Dimension[0] );
    _cellVarsToValues.put( cellVariable, null );
    _cellVarsToMinMax.put( cellVariable, null );
  }

  public void setCellValues( Dimension cellVariable, Object values )
  {
    _cellVarsToValues.put( cellVariable, values );

    setValuesManager( cellVariable, values, false );

    // Clear our min/max cache, since values have changed
    _cellVarsToMinMax.put( cellVariable, null );
  }

//////////////////////////////// PRIVATE METHODS ////////////////////////////////

  private int getMultiplier(int cardinality)
  {
    return _multipliers[cardinality - 1];
  }

  // This is how we scroll through an N-dimensional sub-set defined by the
  // axisIndexRanges: {0,0,0}  {1,0,0}  {2,0,0} {0,1,0}  {1,1,0}  {2,1,0} ...
  private int[] incrementCellCoords( int[] cellCoords, int[][] axisIndexRanges )
  {
    // When a coord has been incremented, we will return from this method
    boolean incremented = false;

    int minRangeValue = 0;
    int maxRangeValue = 0;
    for( int i=0; i < cellCoords.length; i++ )
    {
      if( incremented )
        break;

      minRangeValue = axisIndexRanges[i][ 0 ];
      maxRangeValue = axisIndexRanges[i][ 1 ];

      // If cell coord is not at the max value, increment it
      if( cellCoords[i] != maxRangeValue )
      {
        cellCoords[i] = cellCoords[i] + 1;
        incremented = true;
      }

      // If cell coord is at the max value, set to the min value
      else
        cellCoords[i] = minRangeValue;
    }

    return cellCoords;
  }

  // A Dimension's multiplier is the product of the sizes of all Dimensions with lower
  // cardinality than it.  If we have 3 Dims with sizes 2, 4, and 5, the multiplier for
  // the 3rd Dim would be (2*4).  Exception: the multiplier for the first Dim is 1.
  private void setMultipliers( int[] axisSizes )
  {
    _multipliers = new int[ axisSizes.length ];

    // In this loop, i == (current Dimension's cardinality) -1
    for (int i = 0; i < axisSizes.length; i++)
    {
      if( i == 0 )
      {
        _multipliers[i] = 1;
      }
      else
      {
        Dimension lowerCardAxis = getAxis(i); // i == cardinality of lower Dim
        int lowerCardAxisMultiplier = getMultiplier(i);

        // This multiplier = (lowerCardAxis's multiplier) x (lowerCardAxis's size)
        int multiplier = lowerCardAxisMultiplier * lowerCardAxis.getSize();
        _multipliers[i] = multiplier;
      }
    }
  }

////////////////////// VALUES MANAGER //////////////////////////
  /**
   * Associate the submitted Dimension with a ValuesManager appropriate
   * to the type of the submitted Object (e.g. double, long, Object).
   * If a ValuesManager is already associated with the Dimension, and
   * the pre-existing ValuesManager is not appropriate for the submitted
   * Object type, a RuntimeException is thrown.
   */
  private void setValuesManager( Dimension dim, Object value, boolean dimIsAxis )
  {
    ValuesManager manager = null;
    Object valuesArray = null;

    boolean createValuesArray = false;

    // If we have not yet defined the valuesArray associated with the submitted Dimension...
    if( dimIsAxis && null == _dimsToValues.get( dim ) )
      createValuesArray = true;

    else if( !dimIsAxis && null == _cellVarsToValues.get( dim ) )
      createValuesArray = true;

    // If we have a preexisting ValuesManager, that manager may be able to
    // handle this new value, even if the new value is not precisely the
    // correct Object type; e.g. a LongsManager can handle short values.
    ValuesManager preexistingMgr = (ValuesManager) _valuesManagers.get( dim );
    if( preexistingMgr != null )
      value = preexistingMgr.castValue( value );

    if( value instanceof double[] || value instanceof Double )
    {
      manager = DOUBLES_MANAGER;
      if( createValuesArray )
        valuesArray = new double[ dim.getSize() ];
    }
    else if( value instanceof long[] || value instanceof Long )
    {
      manager = LONGS_MANAGER;
      if( createValuesArray )
        valuesArray = new long[ dim.getSize() ];
    }
    else if( value instanceof float[] || value instanceof Float )
    {
      manager = FLOATS_MANAGER;
      if( createValuesArray )
        valuesArray = new float[ dim.getSize() ];
    }
    else if( value instanceof short[] || value instanceof Short )
    {
      manager = SHORTS_MANAGER;
      if( createValuesArray )
        valuesArray = new short[ dim.getSize() ];
    }
    else if( value instanceof int[] || value instanceof Integer )
    {
      manager = INTS_MANAGER;
      if( createValuesArray )
        valuesArray = new int[ dim.getSize() ];
    }
    else if( value instanceof byte[] || value instanceof Byte )
    {
      manager = BYTES_MANAGER;
      if( createValuesArray )
        valuesArray = new byte[ dim.getSize() ];
    }
    else if( value instanceof char[] || value instanceof Character )
    {
      manager = CHARS_MANAGER;
      if( createValuesArray )
        valuesArray = new char[ dim.getSize() ];
    }
    else if( value instanceof boolean[] || value instanceof Boolean )
    {
      manager = BOOLEANS_MANAGER;
      if( createValuesArray )
        valuesArray = new boolean[ dim.getSize() ];
    }
    else if( value instanceof Object[] || value instanceof Object )
    {
      manager = OBJECTS_MANAGER;
      if( createValuesArray )
        valuesArray = new Object[ dim.getSize() ];
    }
    else
    {
      String msg = ( value == null ) ? "NULL" : value.getClass().getName();
      throw new RuntimeException( "NDimDataSet.setValuesManager: unsupported value type: " + msg );
    }

    if( null != preexistingMgr )
    {
      // Pre-existing manager does not match submitted value's type
      if( preexistingMgr != manager )
        throw new RuntimeException( "NDimDataSet.setValuesManager: value type: " + value.getClass().getName() +
                                    " does not match existing ValuesManager "+preexistingMgr.getClass().getName() );

      return; // We already have the correct manager set for submitted value's type
    }

    if( createValuesArray )
    {
      if( dimIsAxis )
        _dimsToValues.put( dim, valuesArray );
      else
        _cellVarsToValues.put( dim, valuesArray );
    }

    _valuesManagers.put( dim, manager );
  }

  public ValuesManager getValuesManager( Dimension dim )
  {
    return (ValuesManager) _valuesManagers.get( dim );
  }

  /******************** STATIC UTILITY METHODS ********************/
  /**
   * Used by the static merge method
   */
  private NDimDataSet() {}

  /**
   * Generates a new data set which contains the data from the two submitted data sets.
   * Merge rules are as follows:
   * <pre>
     1. The two submitted data sets must have the same number of axes, with the same names, in the same order
     2. If a newSet axis has a different unit from the corresponding origSet axis, the newSet axis values
        are converted to the origSet axis units
     3. The values in two such corresponding axes are merged as a sorted union; see the sortedUnion method;
        this means the resulting merged axis values may not be linear {1, 2, 2.5, 3, 6, 7, 7.5, 8}
     4. Cell variables in the origSet and newSet that share a name (e.g. temperature) are merged as follows
        a. if the newSet cell var has a different unit from the origSet cell var, the newSet cell values are
           converted to the origSet cell var units
        b. "empty" cells in merged cell var are filled with the origSet cell var's missing values, NOT with
           the newSet cell var's missing values; this means that any valid values in the newSet var which
           coincidentally correspond to the origSet var's missing value will appear to be "missing" in the
           merged set
        c. if there is a conflict, a newSet cell var value will overwrite an origSet cell var value, ONLY IF
           the newSet cell var value is not an error value (bad/missing)
     5. Axis values and cell var values from the newSet will be cast to the value type of the corresponding
           dimension from the origSet.  So if the origSet "time" axis has short values, and the newSet "time"
           axis has long values, the mergedSet "time" axis will have short values.
   * </pre>
   *
   * @param origSet NDimDataSet
   * @param newSet NDimDataSet
   * @return NDimDataSet
   * @throws Exception
   * @see NDimDataSet sortedUnion method
   */
  public static NDimDataSet merge( NDimDataSet origSet, NDimDataSet newSet )
  throws Exception
  {

    Dimension[] origAxes = origSet.getAxes();
    Dimension[] newAxes = newSet.getAxes();

    if( origAxes.length != newAxes.length )
      throw new Exception( "NDimDataSet.merge cannot handle NDimDataSet with differing numbers of axes." );

    NDimDataSet mergedSet = new NDimDataSet();

    /********/ // Handle axes
    int totalNumCells = 1;
    int[] axisSizes = new int[ origAxes.length ];
    for( int i=0; i < origAxes.length; i++ )
    {
      if( !origAxes[i].getName().equals( newAxes[i].getName() ) )
      {
        throw new Exception( "NDimDataSet.merge: new axis["+i+"] '" +newAxes[i].getName()+
                             "' is not equivalent to pre-existing axis["+i+"] '" +origAxes[i].getName()+ "'" );
      }

      // New axis has different units than pre-existing axis
      if( !origAxes[i].getUnit().equals( newAxes[i].getUnit() ) )
        newSet.convertAxisValuesTo( newAxes[i], origAxes[i].getUnit() );

      try
      {
        ValuesManager origValuesMgr = origSet.getValuesManager( origAxes[i] );
        ValuesManager newValuesMgr = newSet.getValuesManager( newAxes[i] );
        Object sortedUnionArray = sortedUnion( origValuesMgr,
                                               origSet.getAxisValues( origAxes[i] ),
                                               newValuesMgr,
                                               newSet.getAxisValues( newAxes[i] ) );

        axisSizes[i] = origValuesMgr.getArraySize( sortedUnionArray );
        Dimension mergedAxis = new Dimension( origAxes[i].getName(), origAxes[i].getUnit(), axisSizes[i] );
        mergedSet.setAxisValues( mergedAxis, sortedUnionArray );

        totalNumCells = totalNumCells * axisSizes[i];
      }
      catch( Exception exc )
      {
        throw new Exception( "NDimDataSet.merge failed to merge '"+origAxes[i].getName()+"' axes: " + exc );
      }
    }

    mergedSet.setMultipliers( axisSizes );

    /********/ // Handle cells
    ////// Put our orig cell vars into our mergedSet
    Dimension[] origCells = origSet.getCellVariables();
    for( int i=0; i < origCells.length; i++ )
    {
      // A new mergedCell, filled with missing values
      Dimension mergedCell = initCellVariable( mergedSet, origSet, origCells[i], totalNumCells );
      for( int c=0; c < origCells[i].getSize(); c++ )
      {
        // IN OUR ORIGINAL DATA SET:
        // Find the axis values corresponding to this (original) cell index
        Object[] axisValuesAtCoords = origSet.getAxisValues( c );

        // IN OUR MERGED DATA SET:
        // Get the (merged) cell index which corresponds to these axis values
        int mergedCellIndex = mergedSet.getCellIndex( axisValuesAtCoords );

        // Extract the value from the origSet and set in on the mergedSet at the correct cell index
        Object origValue = origSet.getCellValue( origCells[i], c );
        mergedSet.setCellValue( mergedCell, mergedCellIndex, origValue );
      }
    }

    ////// Put our new cell vars into our mergedSet
    Dimension[] newCells = newSet.getCellVariables();
    for( int i=0; i < newCells.length; i++ ) // newCells: temperature, dewpoint, wind speed ...
    {
      UnitConverter converter = null;
      ValuesManager newSetVM = null;

      Dimension mergedCell = mergedSet.getCellVariable( newCells[i].getName() );

      // We found a brand-new cell variable that doesn't yet exist in the mergedSet
      // Create a new mergedCell, filled with mmissing values
      if( mergedCell == null )
        mergedCell = initCellVariable( mergedSet, newSet, newCells[i], totalNumCells );

      // If new cell variable has the same name as an existing cell in the merged set,
      // the merged data set and newSet have cell variables may have different units
      else if( !mergedCell.getUnit().equals( newCells[i].getUnit() ) )
      {
        // Get the newCell -> mergedCell unit converter, and the newCell's ValueManager
        converter = UnitConverter.createConverter( newCells[i].getUnit(), mergedCell.getUnit() );
        newSetVM = newSet.getValuesManager( newCells[i] );
      }

      //// Put this newCell's values into the mergedSet
      for( int cellIndex=0; cellIndex < newCells[i].getSize(); cellIndex++ )
      {
        // Extract the value from the origSet and set in on the mergedSet at the correct cell index
        // NOTE: This may over-write a value set previously at this index!
        Object newValue = newSet.getCellValue( newCells[i], cellIndex );

        // If this newCell value is an error value, we do NOT overwrite the origSet value
        if( newSet.isErrorValue(newCells[i], newValue) )
          continue;

        // Find the axis values corresponding to this newCell value's index
        Object[] axisValuesAtCoords = newSet.getAxisValues( cellIndex );

        // Get the cell index in the mergedSet which corresponds to these axis values
        int mergedCellIndex = mergedSet.getCellIndex( axisValuesAtCoords );

        // Convert newValue to the mergedSet unit if necessary
        if( converter != null )
          newValue = newSetVM.convertValue( newValue, converter );

        mergedSet.setCellValue( mergedCell, mergedCellIndex, newValue );
      }
    }

    return mergedSet;
  }

  /**
   * Split the submitted NDimDataSet into two: the first will contain values from x-axis 0
   *  to xAxisIndex-1; the second will contain values from xAxisIndex to the end of the x-axis.
   *
   * NOTE that if the xAxisIndex is 0, or the xAxisIndex is beyond the range of the dataSet's
   * x-axis, the return array will only contain the submitted dataSet.
   *
   * @param dataSet NDimDataSet
   * @param xAxisIndex int
   * @return NDimDataSet[]
   * @throws Exception
   */
  public static NDimDataSet[] split( NDimDataSet dataSet, int xAxisIndex )
  throws Exception
  {
    Dimension[] axes = dataSet.getAxes();

    Dimension xAxis = axes[0];
    int maxXIndex = xAxis.getSize() - 1;
    if( xAxisIndex == 0 || maxXIndex < xAxisIndex )
      return new NDimDataSet[]{dataSet};

    NDimDataSet firstSet = subset( dataSet, 0, xAxisIndex-1 );
    NDimDataSet secondSet = subset( dataSet, xAxisIndex, maxXIndex );

    return new NDimDataSet[]{ firstSet, secondSet };
  }

  /**
   * Create a new NDimDataSet that is a subset of the submitted one along the x-axis.
   * The new NDimDataSet's x-axis will start at the startXAxisIndex and end at the
   * endXAxisIndex (inclusive).  For instance, startXAxisIndex=2 and endXAxisIndex=5
   * will yield a subset whose x-axis has 4 values, starting at index 2.
   *
   * @param dataSet NDimDataSet
   * @param startXAxisIndex int
   * @param endXAxisIndex int
   * @return NDimDataSet
   * @throws Exception
   */
  public static NDimDataSet subset( NDimDataSet dataSet, int startXAxisIndex, int endXAxisIndex )
  throws Exception
  {
    Dimension[] axes = dataSet.getAxes();
    Dimension[] cellVars = dataSet.getCellVariables();

    int[][] axisIndexRanges = new int[ axes.length ][];

    Dimension[] newSetAxes = new Dimension[ axes.length ];
    Object[] newAxisValues = new Object[ axes.length ];
    int axisStartIndex;
    int axisEndIndex;
    for( int i=0; i < axes.length; i++ )
    {
      newSetAxes[i] = (Dimension) axes[i].clone();

      // Only the x-axis gets trimmed
      if( i== 0 )
      {
        axisStartIndex = startXAxisIndex;
        axisEndIndex = endXAxisIndex;
        newSetAxes[i].setSize( (axisEndIndex-axisStartIndex) + 1 );
      }
      // We use the full range for other axes
      else
      {
        axisStartIndex = 0;
        axisEndIndex = newSetAxes[i].getSize()-1;
      }

      axisIndexRanges[i] = new int[]{ axisStartIndex, axisEndIndex };
      newAxisValues[i] = dataSet.getAxisValueSubset( axes[i], axisStartIndex, axisEndIndex );
    }

    Dimension[] newCellVars = new Dimension[ cellVars.length ];
    Object[] newCellValues = new Object[ cellVars.length ];
    for( int i=0; i < cellVars.length; i++ )
    {
      newCellVars[i] = (Dimension) cellVars[i].clone();

      Object cellSubsetValues = dataSet.getCellValueSubset( cellVars[i], axisIndexRanges );
      newCellValues[i] = cellSubsetValues;

      int cellSubsetSize = dataSet.getValuesManager( cellVars[i] ).getArraySize( cellSubsetValues );
      newCellVars[i].setSize( cellSubsetSize );
    }

    NDimDataSet subset = new NDimDataSet( newSetAxes, newCellVars );
    for( int i=0; i < newSetAxes.length; i++ )
    {
      subset.setAxisValues( newSetAxes[i], newAxisValues[i] );
    }
    for( int i=0; i < newCellVars.length; i++ )
    {
      subset.setCellValues( newCellVars[i], newCellValues[i] );
    }

    return subset;
  }

  /**
   * If the two submitted set's x-axes do not overlap, simply return the submitted sets.
   * If the x-axes overlap:
   * <pre>
   * 1. Split the secondSet into two subsets: the overlapping piece, and a non-overlapping piece
   * 2. Merge the overlapping piece into the firstSet.
   * 3. Return the merged firstSet and the non-overlapping piece from the secondSet
   *
   * </pre>
   * If the secondSet overlaps completely with the firstSet, merge the two submitted sets and
   * return: NDimDataSet[]{mergedSet}.
   *
   * @param firstSet NDimDataSet
   * @param secondSet NDimDataSet
   * @return NDimDataSet[]
   */
  public static NDimDataSet[] overlap( NDimDataSet firstSet, NDimDataSet secondSet )
  throws Exception
  {
    Dimension firstXAxis = firstSet.getAxis(1);
    Dimension secondXAxis = secondSet.getAxis(1);

    ValuesManager firstVM = firstSet.getValuesManager(firstXAxis);
    ValuesManager secondVM = secondSet.getValuesManager(secondXAxis);

    Object firstXValues = firstSet.getAxisValues(firstXAxis);
    Object secondXValues = secondSet.getAxisValues(secondXAxis);
    // If one of the NDimDataSets has no x-axis values, return them
    if( firstXValues == null || secondXValues == null )
      return new NDimDataSet[]{firstSet, secondSet};

    Object firstMinMax = firstVM.getAxisMinMax(firstXValues);
    double firstXMin = firstVM.getMin( firstMinMax );
    double firstXMax = firstVM.getMax(firstMinMax );

    Object secondMinMax = secondVM.getAxisMinMax(secondXValues);
    double secondXMin = secondVM.getMin( secondMinMax );
    double secondXMax = secondVM.getMax(secondMinMax );

    // Convert Double.NaN values to Double.MIN_VALUE or Double.MAX_VALUE
    if( Double.isNaN(firstXMin)  ) firstXMin  = Double.MIN_VALUE;
    if( Double.isNaN(firstXMax)  ) firstXMax  = Double.MAX_VALUE;
    if( Double.isNaN(secondXMin) ) secondXMin = Double.MIN_VALUE;
    if( Double.isNaN(secondXMax) ) secondXMax = Double.MAX_VALUE;

    /***/ // Data sets do not overlap
    if( firstXMax < secondXMin || secondXMax < firstXMin )
      return new NDimDataSet[]{ firstSet, secondSet };


    /***/ // Data sets overlap completely
    if( (firstXMin <= secondXMin && firstXMax >= secondXMax)
        ||
        (firstXMin >= secondXMin && firstXMax <= secondXMax)
      )
      return new NDimDataSet[]{ merge(firstSet, secondSet) };


    /*** // Data sets overlap partially *************
     Find the first index 'e' of the non-overlap:

     |------ masterSet --------|
           |---- extendingSet --e---------|
                                non-overlap
    ************************************************/

    //// Find the masterSet and extendingSet
    NDimDataSet masterSet = null;
    NDimDataSet extendingSet = null;
    Dimension extendingXAxis = null;
    double masterXMax = -1;
    if( firstXMax > secondXMax ) // firstSet extends beyond secondSet
    {
      masterSet = secondSet;
      masterXMax = secondXMax;
      extendingSet = firstSet;
      extendingXAxis = firstXAxis;
    }
    else // secondSet extends beyond firstSet
    {
      masterSet = firstSet;
      masterXMax = firstXMax;
      extendingSet = secondSet;
      extendingXAxis = secondXAxis;
    }

    //// Find the index at which the extendingSet x-axis extends beyond the masterSet x-axis
    int extensionIndex = -1;
    for (int i = 0; i < extendingXAxis.getSize(); i++)
    {
      double thisXValue = extendingSet.getAxisValueDouble(extendingXAxis, i);
      if( thisXValue > masterXMax )
      {
        extensionIndex = i;
        break;
      }
    }

    //// Split the secondSet at the extensionIndex
    NDimDataSet[] splitExtendingSet = split( extendingSet, extensionIndex );
    NDimDataSet overlappingSet = splitExtendingSet[0];
    NDimDataSet nonoverlappingSet = splitExtendingSet[1];

    //// Merge the part of the overlappingSet with the masterSet
    NDimDataSet mergedMasterSet = merge( masterSet, overlappingSet );

    //// Return our two data sets
    return new NDimDataSet[]{ mergedMasterSet, nonoverlappingSet };
  }

  // Create, in the targetSet, a new cell variable with the submitted cellSize, using the submitted templateCell.
  // The new cell variable in the target set will be filled with the missing values from the templateCell.
  private static Dimension initCellVariable( NDimDataSet targetSet, NDimDataSet templateSet, Dimension templateCell, int cellSize )
  {
    Dimension mergedCell = new Dimension( templateCell.getName(), templateCell.getUnit(), cellSize );

    double newMissingValue = templateSet.getMissingValue( templateCell );
    targetSet.setMissingValue( mergedCell, newMissingValue );

    double newBadValue = templateSet.getBadValue( templateCell );
    targetSet.setBadValue( mergedCell, newBadValue );

    // Initially fill mergedCell with missing values
    ValuesManager valuesMgr = templateSet.getValuesManager( templateCell );
    Object missingValsArray = valuesMgr.createArray( cellSize, newMissingValue );
    targetSet.setCellValues( mergedCell, missingValsArray );

    // Make sure targetSet _cellVariables include this new mergedCell
    Dimension[] targetCells = targetSet.getCellVariables();
    if( targetCells == null )
    {
      targetCells = new Dimension[] { mergedCell };
      targetSet._cellVariables = targetCells;
    }
    else
    {
      List targetCellList = new ArrayList( Arrays.asList( targetCells ) );
      if( !targetCellList.contains( mergedCell ) )
      {
        targetCellList.add( mergedCell );
        targetSet._cellVariables = (Dimension[]) targetCellList.toArray( new Dimension[0] );
      }
    }

    return mergedCell;
  }

  // Merge the two submitted arrays into a single sorted array of values.   Values in the second array will be
  // cast to the value type of the first array.  Duplicate values will only appear once in the returned array.
  // For instance: { 1F, 1.5F, 2F, 2.5F, 3F } and {1L, 2L, 3L, 4L } will become { 1F, 1.5F, 2F, 2.5F, 3F, 4F }
  private static Object sortedUnion( ValuesManager vm1, Object valuesArray1, ValuesManager vm2, Object valuesArray2 )
  throws Exception
  {
    Set uniqueValues = new HashSet();

    // Put the valuesArray1 values into our set of unique values
    int array1Size = vm1.getArraySize( valuesArray1 );
    for( int i=0; i < array1Size; i++ )
    {
      Object thisValue = vm1.getValue( valuesArray1, i );
      uniqueValues.add( thisValue );
    }

    // Put the valuesArray2 values into our set of unique values
    int array2Size = vm2.getArraySize( valuesArray2 );
    for( int i=0; i < array2Size; i++ )
    {
      Object thisValue = vm2.getValue( valuesArray2, i );
      // CAST vm2 values to vm1 objects
      thisValue = vm1.castValue( thisValue );
      uniqueValues.add( thisValue );
    }

    int count = 0;
    Object unionArray = vm1.createArray( uniqueValues.size() );
    for( Iterator i = uniqueValues.iterator(); i.hasNext(); )
    {
      vm1.setValue( count, unionArray, i.next() );
      count++;
    }

    vm1.sort( unionArray );

    return unionArray;
  }
}


