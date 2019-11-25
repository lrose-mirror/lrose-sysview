// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.data;

import java.util.logging.Logger;

import java.io.Serializable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Contains a list of NDimDataSets whose x-axes do not overlap.
 * Calling add(NDimDataSet) will integrate the submitted NDimDataSet into this
 * group: where the submitted set's x-axis overlaps with an existing set's, the data
 * in the submitted set will be merged into the existing set; where the submitted set's
 * x-axis does not overlap with an existing set's, that non-overlapping segment will
 * be added to this group as a new NDimDataSet.
 *
 * NOTE that the bounds of the data sets in this group can change when a new data set is added.
 * For instance:
 * <pre>
 * Adding data set 3 to a group with data sets 1 and 2...
 *
 *   10         20         30         40         50         60
 *   |------data set 1------|         |------data set 2------|
 *                   |------data set 3------|
 *                   25         35         45
 *
 * ...will yield:
 *
 *   10         20    25   30   35    40   45    50         60
 *   |----------------------|---------------|----------------|
 * </pre>
 *
 * @author margolis@ucar.edu
 */
public class NDimDataSetGroup implements Serializable
{
  private static final Logger _log = Logger.getLogger( NDimDataSetGroup.class.getName() );

  private static final Double X_MINIMUM = Double.MIN_VALUE;

  /**
   * Ordered by lowest x-axis value
   */
  private TreeSet _groupMembers = new TreeSet();

  public void clear()
  {
    _groupMembers.clear();
  }

  public NDimDataSet[] getDataSets()
  {
    List setList = new ArrayList();

    synchronized( _groupMembers )
    {
      for (Iterator<GroupEntry> i = _groupMembers.iterator(); i.hasNext(); )
      {
        setList.add( i.next().getDataSet() );
      }
    }

    return (NDimDataSet[]) setList.toArray( new NDimDataSet[0] );
  }

  /**
   * Integrates the submitted NDimDataSet into this group: where the submitted set's x-axis
   * overlaps with an existing set's, the data in the submitted set will be merged into the
   * existing set; where the submitted set's x-axis does not overlap with an existing set's,
   * that non-overlapping segment will be added to this group as a new NDimDataSet.
   *
   * NOTE that the bounds of the data sets in this group can change when a new data set is added.
   * For instance:
   * <pre>
   * Adding data set 3 to a group with data sets 1 and 2...
   *
   *   10         20         30         40         50         60
   *   |------data set 1------|         |------data set 2------|
   *                   |------data set 3------|
   *                   25         35         45
   *
   * ...will yield:
   *
   *   10         20    25   30   35    40   45    50         60
   *   |----------------------|---------------|----------------|
   * </pre>
   *
   * @param newDataSet NDimDataSet
   */
  public void add( NDimDataSet newDataSet )
  throws Exception
  {
    synchronized( _groupMembers )
    {
      // Adding to _groupMembers also order the members by lowest x-axis value
      _groupMembers.add( new GroupEntry(newDataSet) );

      int groupSize = _groupMembers.size();
      if( groupSize == 1 )
        return;

      // We copy the ordered list of group member' data sets.
      List orderedDataSets = new ArrayList();
      for( Iterator<GroupEntry> i = _groupMembers.iterator(); i.hasNext(); )
      {
        orderedDataSets.add( i.next().getDataSet() );
      }

      Set reconfiguredDataSets = new HashSet();
      NDimDataSet prevSet = null;
      NDimDataSet thisSet = null;
      for( Iterator<NDimDataSet> i = orderedDataSets.iterator(); i.hasNext(); )
      {
        thisSet = i.next();

        if( prevSet == null )
        {
          prevSet = thisSet;
          continue;
        }

        // Merge data sets
        NDimDataSet[] overlappingSets = NDimDataSet.overlap( prevSet, thisSet );

        reconfiguredDataSets.add( overlappingSets[0] );

        if( overlappingSets.length == 2 && overlappingSets[1] != null )
          prevSet = overlappingSets[1];

        else
          prevSet = overlappingSets[0];
      }

      if( prevSet != null )
        reconfiguredDataSets.add( prevSet );

      // Refill our _groupmembers with the reconfigured data sets
      clear();
      for( Iterator<NDimDataSet> i = reconfiguredDataSets.iterator(); i.hasNext(); )
      {
        GroupEntry entry = new GroupEntry( i.next() );
        _groupMembers.add( entry );
      }
    }
  }

  /***** INNER CLASS *****/
  private class GroupEntry implements Comparable, Serializable
  {
    private NDimDataSet _dataSet;
    private Double _lowXValue = Double.MIN_VALUE;

    public GroupEntry( NDimDataSet dataSet )
    {
      _dataSet = dataSet;
      _lowXValue = getLowXValue( _dataSet );
    }

    public NDimDataSet getDataSet()
    {
      return _dataSet;
    }

    public int compareTo( Object o )
    {
      GroupEntry other = (GroupEntry) o;
      Double otherLowXValue = getLowXValue( other.getDataSet() );

      if( _lowXValue < otherLowXValue )
        return -1;
      else if( _lowXValue > otherLowXValue )
        return 1;
      else
        return 0;
    }

    public boolean equals( Object o )
    {
      if( !(o instanceof NDimDataSet) )
        return false;

      return compareTo( o ) == 0;
    }

    /**
     * Returned value will be our X_MINIMUM if the data set has no
     * x-values, or if the lowest x-value is null or Double.NaN.
     *
     * @param dataSet NDimDataSet
     * @return Double
     */
    private Double getLowXValue( NDimDataSet dataSet )
    {
      Dimension xAxis = dataSet.getAxis( 1 );

      Object xValues = dataSet.getAxisValues( xAxis );
      if( xValues == null )
        return X_MINIMUM;

      ValuesManager vm = dataSet.getValuesManager( xAxis );
      Object minMax = vm.getAxisMinMax( xValues );
      if( minMax == null )
        return X_MINIMUM;

      double min = vm.getMin( minMax );
      if( Double.isNaN(min) )
        return X_MINIMUM;

      return min;
    }
  }
  /**** END INNER CLASS ****/
}



