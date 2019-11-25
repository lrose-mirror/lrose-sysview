// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:3 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represents a restriction to be applied to a ListConfigSetting.
 * Possible restrictions are:  cannot select multiple values, can
 * only select sequential values, must select at least one value.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class ListConfigRestriction extends ConfigRestriction
{
  /**
   * Strings describing possible restrictions.
   */
  public static String SINGLE_SELECT = "Cannot select multiple values";
  public static String MULTI_SELECT = "[No restrictions apply]";
  public static String SEQUENTIAL_SELECT = "Can only select sequential values";

  /**
   * List of strings describing possible restrictions.
   */
  protected static List _listRestrictions = new ArrayList();
  static
  {
    _listRestrictions.add( SINGLE_SELECT );
    _listRestrictions.add( MULTI_SELECT );
    _listRestrictions.add( SEQUENTIAL_SELECT );
  }

  /**
   * The string describing this class's active restriction.
   */
  private String _selectionRestriction;

  /**
   * By default this c'tor constructs a ConfigRestriction with
   * type "listType" and an "anything goes" restriction.
   */
  public ListConfigRestriction()
  {
    super( _listType );

    // By default...
    _selectionRestriction = MULTI_SELECT;
    _restrictionMessage = getSelectionRestriction();

    setValueRequired( false );
  }

  /**
   * Constructs a ListConfigRestriction given the submitted ListRestriction type
   * and valueRequired boolean.  The first argument must be a one of the restriction
   * strings enumerated in this class:  SINGLE_SELECT, MULTI_SELECT, or SEQUENTIAL_SELECT.
   *
   * @param restriction : SINGLE_SELECT, MULTI_SELECT, or SEQUENTIAL_SELECT
   * @param valueRequired
   * @throws ConfigException
   */
  public ListConfigRestriction( String listRestriction, boolean valueRequired )
  throws ConfigException
  {
    this(); // Sets restriction type

    setSelectionRestriction( listRestriction );
    setValueRequired( valueRequired );
  }

  /**
   * Sets the restriction for this class. The argument must be a one of the restriction
   * strings enumerated in this class:  SINGLE_SELECT, MULTI_SELECT, or SEQUENTIAL_SELECT.
   *
   * @param restriction : SINGLE_SELECT, MULTI_SELECT, or SEQUENTIAL_SELECT
   * @throws ConfigException
   */
  public void setSelectionRestriction( String restriction )
  throws ConfigException
  {
    if( !_listRestrictions.contains(restriction) )
    {
      throw new ConfigException("Restriction "+restriction+" is not a valid List restriction.");
    }

    _selectionRestriction = restriction;
  }

  /**
   * Gets the restriction for this class. The returned string will be a one of the restriction
   * strings enumerated in this class:  SINGLE_SELECT, MULTI_SELECT, or SEQUENTIAL_SELECT.
   *
   * @return restriction : SINGLE_SELECT, MULTI_SELECT, or SEQUENTIAL_SELECT
   */
  public String getSelectionRestriction()
  {
    return _selectionRestriction;
  }

  /**
   * Returns true if the submitted list of selected values is valid in
   * the context of the submitted list of displayed values.  Values in
   * the submitted lists are expected to be ordered as they were when
   * displayed to the user.
   *
   * @param selectedValues : values selected by the user, ordered as they were when displayed to the user.
   * @param activeValues : active values displayed to the user, ordered as they were when displayed to the user.
   * @return boolean
   */
  public boolean isValid( String[] selectedValues, String[] displayedValues )
  {
    boolean isValid = true;

    // Set the expected restriction message
    _restrictionMessage = getSelectionRestriction();

    if( selectedValues.length == 0 )
    {
      // Return false if valueRequired, true otherwise
      if( valueRequired() )
      {
        _restrictionMessage = ConfigRestriction.VALUE_REQUIRED;
        return false;
      }
      return true;
    }

/*TODO
    // Make sure each entry in the selectedValues list is included in the displayedValues list
    int index = -1;
    for( int i=0; i < selectedValues.length; i++ )
    {
      index = Arrays.binarySearch( displayedValues, selectedValues[i] );
      if( index == -1 )
        return false;
    }
*/
    // Multi-select: anything goes
    //if( getSelectionRestriction().equals(MULTI_SELECT) )
    //  return true;

    // Single select: cannot select more than one
    if( getSelectionRestriction().equals(SINGLE_SELECT) )
    {
      if( selectedValues.length > 1 )
        isValid = false;
    }

    // Sequential select: selected values must occur in sequence
    else if( getSelectionRestriction().equals(SEQUENTIAL_SELECT) )
    {
     try
      {
        String firstSelValue = selectedValues[0];
        int displayedValIndex = -1;
        for( int d=0; d < displayedValues.length; d++ )
        {
          if( displayedValues[d].equals(firstSelValue) )
          {
            displayedValIndex = d;
            break;
          }
        }

        for( int i = 0; i < selectedValues.length; i++ )
        {
          if( !selectedValues[i].equals( displayedValues[displayedValIndex] ) )
          {
            isValid = false;
            break;
          }

          displayedValIndex++;
        }
      }
      catch (Exception e)
      {
        e.printStackTrace();
        isValid = false;
      }
    }

    return isValid;
  }

  public boolean equals( Object o )
  {
    if( !super.equals(o) )
      return false;

    if( !(o instanceof ListConfigRestriction) )
      return false;

    ListConfigRestriction other = (ListConfigRestriction) o;

    return getSelectionRestriction().equals( other.getSelectionRestriction() );
  }

  public String toString()
  {
    return super.toString() +
           ", selection restriction="+getSelectionRestriction();
  }
}
