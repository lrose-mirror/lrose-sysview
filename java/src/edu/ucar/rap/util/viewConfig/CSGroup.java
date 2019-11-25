// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.viewConfig;

import edu.ucar.rap.util.misc.EqualsUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Represents a group of ConfigSettings.  May contain sub-CSGroups.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public abstract class CSGroup
{
  /**
   * Flags indicating a non-blocking (0) and a blocking (99) view configuration.
   */
  public static int NON_BLOCKING = 0;
  public static int BLOCKING = 99;

  /**
   * For generating id's
   */
  private final static Random RANDOM = new Random();

  /**
   * Unique id for this instance of this CSGroup - randomly generated
   */
  private String _id;

  /**
   * Identifying name for this group.  Multiple instances
   * of the same type of group can have the same name.
   */
  private String _name;

  /**
   * Is the group of components represented by this CSGroup visible?
   */
  private boolean _isVisible = true;

  /**
   * Label associated with the group of components represented by this CSGroup
   */
  private String _label;

  /**
   * Caches the current state of this ConfigSetting. This lets us
   * return this state if a new state fails the validate() call.
   */
  protected CSGroup _cachedCSGroup;

  /**
   * List of sub-groups within this CSGroup
   */
  protected List<CSGroup> _csGroups = new ArrayList<CSGroup>();

  /**
   * Map of ConfigSettings within this CSGroup.
   * Key=id of ConfigSetting; Value=ConfigSetting
   */
  protected Map<String,ConfigSetting> _configSettingsMap = new LinkedHashMap<String,ConfigSetting>();

  /**
   * Some globally-available constants
   */
   // ID for the "Transparency" ConfigSetting
  public static final String TRANSPARENCY_CS_ID = "cs_transparency";


  public CSGroup()
  throws ConfigException
  {
    setId( generateId() );
  }

  /**
   * This c'tor performs a deep, recursive clone of this CSGroup,
   * its ConfigSettings, and all of its descendant CSGroups and
   * their ConfigSettings, down to the bottom of the tree.
   * NOTE that this c'tor copies the cachedState of the
   * submitted CSGroup to this new CSGroup.
   *
   * @param other CSGroup
   * @throws ConfigException
   */
  public CSGroup( CSGroup other )
  throws ConfigException
  {
    setId( other.getId() );
    setName( other.getName() );
    setLabel( other.getLabel() );

    // Copy shallow ConfigSettings over to this CSGroup
    _configSettingsMap.clear();
    List<ConfigSetting> otherSettingsShallow =  other.getConfigSettings( false );
    ConfigSetting thisConfigSetting = null;
    for( ConfigSetting anOtherSettingsShallow : otherSettingsShallow ) {
      thisConfigSetting = anOtherSettingsShallow;
      addConfigSetting( (ConfigSetting) thisConfigSetting.clone() );
    }

    // Copy DIRECT child groups over to this CSGroup.  This will also
    // copy the child CSGroup's shallow ConfigSettings, and trigger it
    // to copy it's own direct child groups: a recursive, cascading clone.
    _csGroups.clear();
    List<CSGroup> otherGroups = other.getCSGroups();
    for( CSGroup thisGroup : otherGroups ) {
      addCSGroup( (CSGroup) thisGroup.clone() );
    }

    setCachedState( other._cachedCSGroup );
  }

  /**
   * Append a ConfigSetting to the list of ConfigSettings in this CSGroup.
   *
   * @param cs ConfigSetting to append
   */
  public void addConfigSetting( ConfigSetting cs )
  {
    _configSettingsMap.put( cs.getId(), cs );
  }

  /**
   * Add a sub-group to this CSGroup.  If a sub-group with the same name
   * as the submitted group already exists, the existing sub-group will
   * be replaced by the submitted one
   *
   * @param csg CSGroup to add
   */
  public void addCSGroup( CSGroup csg )
  {
    /* A CSGroup may not add itself as a subgroup */
    if( csg == this ) return;

    synchronized( _csGroups )
    {
      CSGroup existingGroup = null;
      for( CSGroup _csGroup : _csGroups ) {
        existingGroup = _csGroup;
        if( existingGroup.getName().equals( csg.getName() ) )
          break;

        existingGroup = null;
      }

      // If existing sub-group with same name as sumbitted sub-group exists,
      // remove it before adding the submitted sub-group to the list.
      if( null != existingGroup )
        _csGroups.remove( existingGroup );

      _csGroups.add( csg );
    }
  }

  /**
   * Cache current state of this CSGroup, including all of its ConfigSettings
   * and child groups, and their ConfigSettings and child groups ...
   * If a new state fails validation, we can return to this cached state
   * by calling revert().
   */
  public final void cacheState()
  {
    CSGroup clonedCSGroup = (CSGroup) this.clone();
    setCachedState( clonedCSGroup );
  }

  public void clear()
  {
    setId( null );
    setName( null );
    setLabel( null );

    _configSettingsMap.clear();
    _csGroups.clear();
  }

  /**
   * Validate the state of this CSGroup and ALL of its descendants, down
   * to the bottom of the tree.  Then - if validation succeeds - cache
   * the current (new) state of this CSGroup and ALL of its descendants.
   *
   * @throws ConfigException
   */
  public final void commit() throws ConfigException
  {
    commit( null );
  }

  /**
   * Validate the ConfigSetting with the submitted id.  If validation succeeds,
   * cache the current (new) state of this CSGroup and ALL of its descendants.
   *
   * @throws ConfigException
   */
  public final void commit( String configSettingId ) throws ConfigException
  {
    // Validate this CSGroup and all of its descendants
    try
    {
      validate( configSettingId );
    }
    // Validation failed; revert to previous state
    catch( ConfigException ce )
    {
      revert();
      throw ce;
    }
    // Unexpected exception: log it and revert to previous state
    catch( Exception e )
    {
      e.printStackTrace();
      revert();
      throw new ConfigException( "Commit failed with unknown exception", e );
    }

    // If this CSGroup (and all of its descendants) pass
    // validation, reset the cache to the current state.
    cacheState();
  }

  /**
   * Does this CSGroup contain the ConfigSetting associated with the
   * submitted id?  This does NOT check sub-groups of this group.
   *
   * @param configSettingId String
   * @return boolean : Does this CSGroup contain the
   * ConfigSetting associated with the submitted id?
   */
  public boolean contains(String configSettingId)
  {
    return _configSettingsMap.containsKey( configSettingId );
  }

  /**
   * Returns whether the ContourCSGroup in question is set to display "blocking" data:
   * '0' indicates a non-blocking view, '99' indicates a view which is blocking.
   *
   * @return int : Returns the highest blocking status of all child CSGroups, or, if
   * no child CSGroups exist, returns '0' (non-blocking).
   */
  public int getBlockingStatus()
  {
    int status = NON_BLOCKING;

    // Get direct child CSGroups
    List<CSGroup> childCSGs = getCSGroups();
    for( CSGroup childCSG : childCSGs ) {
      int thisStatus = (childCSG).getBlockingStatus();
      if( thisStatus > status )
        status = thisStatus;
    }

    return status;
  }

  /**
   * Returns the ConfigSetting in this group associated with the
   * submitted id.  Returns null if no associated ConfigSetting is found.
   *
   * @param csId : id of ConfigSetting
   * @return ConfigSetting in this group associated with the
   * submitted id, or null if no associated ConfigSetting is found.
   */
  public ConfigSetting getConfigSetting( String csId )
  {
    return getConfigSetting( csId, true );
  }

  /**
   * Returns the ConfigSetting in this group, or in any subgroups (if deep=true), associated
   * with the submitted id.  Returns null if no associated ConfigSetting is found.
   *
   * @param csId : id of ConfigSetting
   * @param deep : true if subgroups should be searched, false otherwise
   * @return ConfigSetting in this group, or in any subgroups (if deep=true), associated
   * with the submitted id, or null if no associated ConfigSetting is found.
   */
  public ConfigSetting getConfigSetting( String csId, boolean deep )
  {
    ConfigSetting ret = null;

    // Search in this group...
    if( _configSettingsMap.containsKey(csId) )
      ret = _configSettingsMap.get(csId);

    if( !deep )
      return ret;

    // Search subgroups...
    if( null == ret )
    {
      for( CSGroup csGroup : getCSGroups() ) {
        ret = (csGroup).getConfigSetting( csId, deep );
        // Found it!
        if( null != ret ) break;
      }
    }

    return ret;
  }

  /**
   * Utility method which calls getConfigSettings(false) :
   * a shallow retrieval of this CSGroup's ConfigSettings,
   * but not of any child CSGroups' ConfigSettings.
   *
   * @return List
   */
  public List<ConfigSetting> getConfigSettings()
  {
    return getConfigSettings( false );
  }

  /**
   * Get ConfigSettings in this group only (given 'false'), or within this
   * group AND all of its sub-groups (given 'true').
   *
   * @param deep : return only ConfigSettings in this group only (if 'false'),
   * or within this group AND all of its sub-groups (if 'true').
   * @return List of ConfigSettings in this group only (given 'false'), or
   * within this group AND all of its sub-groups (given 'true').
   */
  public List<ConfigSetting> getConfigSettings( boolean deep )
  {
    List<ConfigSetting> retList = new ArrayList<ConfigSetting>( _configSettingsMap.values() );

    if( deep )
    {
      for( CSGroup csGroup : getCSGroups() ) {
        // Call this method again, from a child CSGroup
        retList.addAll(
          (csGroup).getConfigSettings( deep )
        );
      }
    }

    return retList;
  }

  /**
   * Returns the child CSGroup in this group, or in any subgroups, associated
   * with the submitted name.  Returns null if no associated CSGroup is found.
   *
   * @param csgName : name of CSGroup
   * @return child CSGroup in this group, or in any subgroups, associated
   * with the submitted name, or null if no associated CSGroup is found.
   */
  public CSGroup getCSGroup( String csgName )
  {
    if( this.getName().equals(csgName) )
      return this;

    CSGroup retGroup = null;
    for( CSGroup csGroup : getCSGroups( true ) ) {
      retGroup = csGroup;
      if( retGroup.getName().equals( csgName ) )
        break;

      retGroup = null;
    }

    return retGroup;
  }

  /**
   * Get direct sub-groups of this CSGroup.
   * This is a utility method which calls getCSGroups(false).
   *
   * @return List of direct sub-groups of this CSGroup
   */
  public List<CSGroup> getCSGroups()
  {
    return getCSGroups( false );
  }

  /**
   * Get CSGroups in this group only (given 'false'), or within this
   * group AND all of its sub-groups (given 'true').
   *
   * @param deep : return only CSGroups in this group only (if 'false'),
   * or within this group AND all of its sub-groups (if 'true').
   * @return List of CSGroups in this group only (given 'false'), or
   * within this group AND all of its sub-groups (given 'true').
   */
  public List<CSGroup> getCSGroups( boolean deep )
  {
    if(!deep)
      return _csGroups;

    List<CSGroup> retList = new ArrayList<CSGroup>( _csGroups );

    for( CSGroup childGroup : getCSGroups() ) {
      if( childGroup == this )
        break;

      // Call this method again, from a child CSGroup
      retList.addAll( childGroup.getCSGroups( deep ) );
    }

    return retList;
  }

  /**
   * Get unique id of CS
   *
   * @return unique id
   */
  public String getId()
  {
    return _id;
  }

  /**
   * Get name of CS
   *
   * @return name
   */
  public String getName()
  {
    return _name;
  }

  /**
   * Get label for this CSGroup
   *
   * @return label for this CSGroup
   */
  public String getLabel()
  {
    return _label;
  }

  /**
   * Get the single value selected in the ConfigSetting with the submitted csId
   *
   * @param csId ID of ConfigSetting in question
   * @return Single value selected in the ConfigSetting with the submitted csId
   */
  protected String getSelectedValue( String csId )
  throws ConfigException
  {
    ConfigSetting cs = getConfigSetting(csId);
    if( null == cs )
      throw new ConfigException( "ConfigSetting with id '"+csId+"' does not exist." );

    return cs.getSelectedValue();
  }

  /**
   * Return to the cached state
   */
  public final void revert()
  {
    setLabel(_cachedCSGroup.getLabel());

    // Copy shallow ConfigSettings over to this CSGroup
    _configSettingsMap.clear();
    List<ConfigSetting> otherSettingsShallow = _cachedCSGroup.getConfigSettings( false );
    for( ConfigSetting anOtherSettingsShallow : otherSettingsShallow ) {
      addConfigSetting( (ConfigSetting) (anOtherSettingsShallow).clone() );
    }

    // Copy DIRECT child groups over to this CSGroup.  This will also
    // copy the child CSGroup's shallow ConfigSettings, and trigger it
    // to copy it's own direct child groups: a recursive, cascading clone.
    _csGroups.clear();
    List<CSGroup> otherGroups = _cachedCSGroup.getCSGroups();
    for( CSGroup subGroup : otherGroups ) {
      addCSGroup( subGroup );
    }

    cacheState();
  }

/**
  * Sets the CSGroup representing the cached state of this CSGroup
  *
  * @param cachedState
  */
 protected final void setCachedState( CSGroup cachedState )
 {
   _cachedCSGroup = cachedState;

   if( _cachedCSGroup != null )
     _cachedCSGroup.setCachedState( null );
 }

  /**
   * Set this CSGroup's ConfigSettings
   */
  public void setConfigSettings( List<ConfigSetting> csList )
  {
    _configSettingsMap.clear();

    for( ConfigSetting aCsList : csList ) {
      addConfigSetting( aCsList );
    }
  }

  /**
   * Set this CSGroup's sub-groups
   */
  public void setCSGroups( List<CSGroup> csgList )
  {
    _csGroups = csgList;
  }

  /**
   * Set unique id of CS
   */
  public void setId( String id )
  {
    _id = id;
  }

  /**
   * Set name of CS
   *
   * @param name
   */
  public void setName( String name )
  {
    _name = name;
  }

  /**
   * Set label for this CSGroup
   */
  public void setLabel( String l )
  {
    _label = l;
  }

  /**
   * Update the selected values of the ConfigSetting represented by the
   * submitted ConfigSetting id.  This ConfigSetting can be contained in this
   * CSGroup or in any of its sub-groups.
   *
   * @param configSettingId of the ConfigSetting to be updated
   * @param selectedValues : new values
   * @throws ConfigException
   */
  public final void updateSetting(String configSettingId, String[] selectedValues)
  throws ConfigException
  {
    // Does this CSGroup contain the ConfigSetting with the submitted id?
    if( contains(configSettingId) )
    {
      ConfigSetting cs = (ConfigSetting) _configSettingsMap.get( configSettingId );
      update( cs, selectedValues );
    }

    // If this CSGroup doesn't contain ConfigSetting
    // with the submitted id, check the child groups.
    else
    {
      CSGroup thisGroup = null;
      for( CSGroup csGroup : getCSGroups() ) {
        thisGroup = csGroup;
        // Call this same method again, from a child CSGroup
        thisGroup.updateSetting( configSettingId, selectedValues );
      }
    }
  }

  /**
   * Update the selected values of the submitted ConfigSetting contained in this CSGroup.
   *
   * @param cs contained in this CSGroup to be updated
   * @param selectedValues : new values
   * @throws ConfigException
   */
  protected void update( ConfigSetting cs, String[] selectedValues )
  throws ConfigException
  {
      if( Arrays.asList( cs.getSelectedValues() ).equals( Arrays.asList(selectedValues) ) )
        return;

      cs.setSelectedValues(selectedValues);
  }

  /**
   * Validate the ConfigSettings in this CSGroup, and call validate() on all
   * sub-groups of this CSGroup.  Because all CSGroups' validate() methods
   * (hopefully) call this method via super.validate(), this call becomes
   * recursive:  we validate our sub-groups, each of whom in turn calls this
   * method to validate its own sub-groups ... down to the bottom of the tree.
   */
  protected void validate() throws ConfigException
  {
    validate( null );
  }

  /**
   * Validate the ConfigSetting with the submitted id.
   *
   * @param configSettingId
   * @throws ConfigException
   */
  protected void validate( String configSettingId ) throws ConfigException
  {
    Set<String> exceptionMsgs = new HashSet<String>();
    StringBuffer msgBuf = new StringBuffer();

    CSGroup thisSubGroup = null;
    for( CSGroup csGroup : getCSGroups() ) {
      thisSubGroup = csGroup;
      try {
        // Validate the ConfigSetting in this sub-group
        thisSubGroup.validate( configSettingId );
      } catch( ConfigException ce ) {
        if( exceptionMsgs.add( ce.getMessage() ) )
          msgBuf.append( ce.getMessage() + "\n" );
      }
    }

    // Validate our ConfigSettings
    ConfigSetting thisCS = null;
    for( ConfigSetting configSetting : getConfigSettings( false ) ) {
      thisCS = configSetting;
      try {
        if( null == configSettingId || configSettingId.equals( thisCS.getId() ) )
          thisCS.validate();
      } catch( ConfigException ce ) {
        if( exceptionMsgs.add( ce.getMessage() ) )
          msgBuf.append( ce.getMessage() + "\n" );
      }
    }

    if( exceptionMsgs.size() > 0 )
      throw new ConfigException( msgBuf.toString() );
  }

  /**
   * Return a copy of this CSGroup. Implemented in extending classes.
   *
   * @return a copy of this CSGroup
   */
  public abstract Object clone();

  public boolean equals( Object o )
  {
    if( !(o instanceof CSGroup) )
      return false;

    CSGroup other = (CSGroup) o;

    return( EqualsUtil.nullEquals( getLabel(), other.getLabel() ) &&
            getCSGroups().equals( other.getCSGroups() ) &&
            getConfigSettings().equals( other.getConfigSettings() )
          );
  }

  public String toString()
  {
    return "CSGroup: " +
           "id=" + getId() +
           "name=" + getName() +
           ", label=" + getLabel() +
           ", " + getCSGroups().size() + " sub-groups" +
           ", " + getConfigSettings().size() + " ConfigSettings";
  }

  private String generateId()
  {
    int length = RANDOM.nextInt(8) + 1;
    StringBuffer a = new StringBuffer();
    for ( int i = 0; i < length; i++ )
    {
        a.append( ( char ) ( RANDOM.nextFloat() * 26 + 65 ) );
    }
    return a.toString();
  }
}
