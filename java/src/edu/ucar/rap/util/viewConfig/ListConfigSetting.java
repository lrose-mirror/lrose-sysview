// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:2 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

import java.awt.Color;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a list of selectable choices.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class ListConfigSetting extends ConfigSetting
{
  public ListConfigSetting()
  {
    super();
  }

  /**
   * Constructs a ListConfigSetting with the given values map and restriction.
   *
   * @param listIds: array of ids for the list entries
   * @param listDisplays: array of strings to display for the list entries
   * map value=ordered display strings for selectable values.
   * @param restriction for this list
   */
  public ListConfigSetting( String[] listIds, String[] listDisplays, ListConfigRestriction restriction )
  {
    // Generate id
    super();

    if( listIds == null || listDisplays == null ||
        (listIds.length != listDisplays.length)
      )
      throw new RuntimeException( "ListConfigSetting must have listIds and listDisplays with the same number of members." );

    // TYPE
    setType( ConfigSetting.LIST_CS );

    // RESTRICTION
    setRestriction( restriction );

    // ALLOWED VALUES == ACTIVE VALUES
    Map allowedValuesMap = new HashMap();
    allowedValuesMap.put( listIds, listDisplays );
    setAllowedValuesMap( allowedValuesMap );

    setDisplayedValues( getAllowedValues() );

    // SELECTED VALUES
    if( getDisplayedValues().length > 0 )
      setInitialSelectedValues( new String[] { getDisplayedValues()[0] } );
  }

  public ListConfigSetting( ListConfigSetting other )
  throws ConfigException
  {
    super( other );
  }

  /**
   * Add an entry at the indicated index.  If index == -1, or if the submitted
   * index is out of range, the entry is added to the end of the list.
   *
   * @param id String
   * @param label String
   * @param index int
   */
  public void addEntry( String id, String label, int index )
  {
    String[] selValues = getSelectedValues();

    List allowedValueIdList = new ArrayList( Arrays.asList( getAllowedValues() ) );
    List allowedValueLabelList = new ArrayList( Arrays.asList( getAllowedValueLabels() ) );

    if( index == -1 || index >= allowedValueIdList.size() )
      index = allowedValueIdList.size();

    allowedValueIdList.add( index, id );
    allowedValueLabelList.add( index, label );

    String[] allowedValueIds = (String[]) allowedValueIdList.toArray( new String[0] );
    String[] allowedValueLabels = (String[]) allowedValueLabelList.toArray( new String[0] );

    Map newAllowedValuesMap = new HashMap();
    newAllowedValuesMap.put( allowedValueIds, allowedValueLabels );

    setAllowedValuesMap( newAllowedValuesMap );
    setDisplayedValues( allowedValueIds );
    setSelectedValues( selValues );
  }

  /**
   * Add an entry to the end of the list.
   *
   * @param id String
   * @param label String
   */
  public void addEntry( String id, String label )
  {
    addEntry( id, label, -1 );
  }

  public void deleteEntry( String id )
  {
    // Generate new allowedValuesMap
    List idsList = new ArrayList( Arrays.asList( getAllowedValues() ) );
    List labelsList = new ArrayList( Arrays.asList( getAllowedValueLabels() ) );

    int index = idsList.indexOf(id);
    if( index == -1 )
      return;

    idsList.remove( index );
    labelsList.remove( index );

    Map allowedValuesMap = new HashMap();
    allowedValuesMap.put( (String[]) idsList.toArray( new String[0] ),
                          (String[]) labelsList.toArray( new String[0] )
                        );
    setAllowedValuesMap( allowedValuesMap );

    // Generate new displayedValues
    List displayedValuesList = new ArrayList( Arrays.asList( getDisplayedValues() ) );
    if( displayedValuesList.contains( id ) )
      displayedValuesList.remove( id );

    // Generate new selectedValues
    List selValuesList = new ArrayList( Arrays.asList( getSelectedValues() ) );
    if( selValuesList.contains( id ) )
      selValuesList.remove( id );

    // Set new ids/values
    setAllowedValuesMap( allowedValuesMap );
    setDisplayedValues( (String[]) displayedValuesList.toArray( new String[0] ) );
    setSelectedValues( (String[]) selValuesList.toArray( new String[0] ) );
  }

  /**
   * Determine whether the currently selected value(s) are valid
   *
   * @throws ConfigException if currently selected value(s) are invalid
   */
  public void validate() throws ConfigException
  {
    super.validate();

    ListConfigRestriction res = (ListConfigRestriction) getRestriction();

    if( !res.isValid( getSelectedValues(), getDisplayedValues() ) )
      throw new ConfigException( getLabel() +": " + res.getRestrictionMessage() );
  }

  /**
   * Return a copy of this ConfigSetting
   *
   * @return a copy of this CSGrConfigSettingup
   */
  public Object clone()
  {
    ListConfigSetting clonedCS = null;

    try
    {
      clonedCS = new ListConfigSetting(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedCS;
  }
}
