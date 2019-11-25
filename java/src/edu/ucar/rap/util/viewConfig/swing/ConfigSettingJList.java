// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig.swing;

import edu.ucar.rap.util.viewConfig.ListConfigRestriction;
import edu.ucar.rap.util.viewConfig.ListConfigSetting;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

/**
 * JList extension for representing ConfigSettings as Swing components.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class ConfigSettingJList extends JList implements ConfigSettingComponentIF
{
  private static final Logger _log = Logger.getLogger( ConfigSettingJList.class.getName() );

  private ListConfigSetting _configSetting;

  public ConfigSettingJList( ListConfigSetting cs )
  {
    super();

    setConfigSetting( cs );

    // Set the selection mode on this List
    ListConfigRestriction res = (ListConfigRestriction) cs.getRestriction();

    if( res.getSelectionRestriction().equals( ListConfigRestriction.SINGLE_SELECT ) )
      this.setSelectionMode( ListSelectionModel.SINGLE_SELECTION );

    else if( res.getSelectionRestriction().equals( ListConfigRestriction.SEQUENTIAL_SELECT ) )
      this.setSelectionMode( ListSelectionModel.SINGLE_INTERVAL_SELECTION );

    else if( res.getSelectionRestriction().equals( ListConfigRestriction.MULTI_SELECT ) )
      this.setSelectionMode( ListSelectionModel.MULTIPLE_INTERVAL_SELECTION );

    // Create the displayed list
    this.setListData( cs.getDisplayedValueLabels() );

    // Set the selected values
    String[] itemIds = cs.getDisplayedValues();
    int[] selectedIndices = new int[ itemIds.length ];
    List selectedIds = Arrays.asList( cs.getSelectedValues() );
    int s = 0;
    for( int i=0; i < itemIds.length; i++ )
    {
      if( selectedIds.contains(itemIds[i]) )
      {
        selectedIndices[s] = i;
        s++;
      }
    }
    this.setSelectedIndices( selectedIndices );
  }

  private void setConfigSetting( ListConfigSetting cs )
  {
    _configSetting = cs;
  }

  public String getId()
  {
    return _configSetting.getId();
  }

  public String getLabel()
  {
    return _configSetting.getLabel();
  }

  public String[] getSelValues()
  {
    // Ids of all items in list
    String[] itemIds = _configSetting.getDisplayedValues();

    // Indices of items selected in list
    int[] selectedIndices = this.getSelectedIndices();

    List selectedIdList = new ArrayList();
    for( int i=0; i < selectedIndices.length; i++ )
    {
      // Add item at this selected index to the selectedIdList
      selectedIdList.add( itemIds[selectedIndices[i]] );
    }

    return (String[]) selectedIdList.toArray( new String[0] );
  }
}


