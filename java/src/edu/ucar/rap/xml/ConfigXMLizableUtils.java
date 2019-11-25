// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import org.jdom2.Attribute;
import org.jdom2.Element;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import edu.ucar.rap.util.log.RapLogLevel;
import edu.ucar.rap.util.viewConfig.*;

/**
 * Utilities for converting edu.ucar.rap.util.viewConfig objects to and from XML.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class ConfigXMLizableUtils
{
  private static final Logger _log = Logger.getLogger( ConfigXMLizableUtils.class.getName() );

  public final static String CLASS_NAME_ATTRIBUTE = "className";
  public static final String CS_TYPE_ATTRIBUTE = "type";
  public static final String LABEL_ATTRIBUTE = "label";
  public static final String NAME_ATTRIBUTE = "name";
  public static final String OBJECT_ID_ATTRIBUTE = "objectId";
  public static final String RESTRICTION_MESSAGE_ELEMENT = "RestrictionMessage";
  public static final String RESTRICTION_TYPE_ATTRIBUTE = "restrictionType";
  public static final String VALUE_ID_ATTRIBUTE = "valueId";
  public static final String VALUE_REQUIRED_ATTRIBUTE = "valueRequired";
  public static final String VISIBILITY_ATTRIBUTE = "isVisible";

  public static final String CSGROUP_ELEMENT = "CSGroup";
  public static final String CSGROUPS_ELEMENT = "CSGroups";

  public static final String CONFIG_SETTING_ELEMENT = "ConfigSetting";
  public static final String CONFIG_SETTINGS_ELEMENT = "ConfigSettings";

  /**
   * These elements allow customization of specific ConfigSetting values in the startup xml.
   * Only pre-existing (expected) ConfigSettings can be thus customized.
   * For instance:
   * <pre>

     <CustomConfigSettings>

       <CustomConfigSetting objectId="cs_showingGrid">
         <SelectedValues>
           <SelectedValue>false</SelectedValue>
         </SelectedValues>
       </CustomConfigSetting>

       <CustomConfigSetting objectId="cs_transparency">
         <SelectedValues>
           <SelectedValue>0.2</SelectedValue>
         </SelectedValues>
       </CustomConfigSetting>

       <CustomConfigSetting objectId="cs_contourLineColor">
         <SelectedValues>
           <SelectedValue>Yellow</SelectedValue>
         </SelectedValues>
       </CustomConfigSetting>

     </CustomConfigSettings>

   * </pre>
   */
  public static final String CUSTOM_CONFIG_SETTING_ELEMENT = "CustomConfigSetting";
  public static final String CUSTOM_CONFIG_SETTINGS_ELEMENT = "CustomConfigSettings";

  public static final String CONFIG_RESTRICTION_ELEMENT = "ConfigRestriction";

  public static final String ALLOWED_VALUES_ELEMENT = "AllowedValues";
  public static final String ALLOWED_VALUE_ELEMENT = "AllowedValue";

  public static final String DISPLAYED_VALUES_ELEMENT = "DisplayedValues";
  public static final String DISPLAYED_VALUE_ELEMENT = "DisplayedValue";

  public static final String SELECTED_VALUES_ELEMENT = "SelectedValues";
  public static final String SELECTED_VALUE_ELEMENT = "SelectedValue";

  // Custom element and attribute names
  public static final String LIST_RESTRICTION_TYPE_ELEMENT = "ListRestrictionType";
  public static final String REGEXP_ELEMENT = "RegularExpression";

  /**
   * Returns an Element representing the selected values ONLY
   * of the submitted CSGroup.
   *
   * @param csGroup
   * @return Element:
   * <pre>

      <CustomConfigSettings>
        <CustomConfigSetting objectId="cs_someId">
          <SelectedValues>
            <SelectedValue>value1</SelectedValue>
            <SelectedValue>value2</SelectedValue>
          </SelectedValues>
        </CustomConfigSetting>

        <CustomConfigSetting.../>
      </CustomConfigSettings>

   * </pre>
   */
  public static Element toXmlCustomCSGroup( CSGroup csGroup )
  {
    // <CustomConfigSettings.../>
    Element parentElmt = new Element( ConfigXMLizableUtils.CUSTOM_CONFIG_SETTINGS_ELEMENT );

    ConfigSetting thisSetting = null;
    String[] selValues = null;
    Element settingElmt = null;
    Element selValuesElmt = null;

    for( Iterator i = csGroup.getConfigSettings( true ).iterator(); i.hasNext(); )
    {
      thisSetting = (ConfigSetting) i.next();
      boolean hasInitialSelValues = thisSetting.hasInitialSelectedValues();

      // Only xmlize this ConfigSetting if:
      // 1. its values are not the default initial values, or
      // 2. its visibility is not the default (true) visibility, or
      // 3. its help string is not null
      if( !hasInitialSelValues ||
          !thisSetting.isVisible() ||
          thisSetting.getHelpString() != null
        )
      {
        // <CustomConfigSetting.../>
        settingElmt = new Element( ConfigXMLizableUtils.CUSTOM_CONFIG_SETTING_ELEMENT );
        settingElmt.setAttribute( ConfigXMLizableUtils.OBJECT_ID_ATTRIBUTE, thisSetting.getId() );

        /*** Visibility ***/
        if( !thisSetting.isVisible() )
        {
          settingElmt.setAttribute( VISIBILITY_ATTRIBUTE,
                                    ( thisSetting.isVisible() ) ? BooleanConfigRestriction.TRUE : BooleanConfigRestriction.FALSE
                                  );
        }

        /*** Selected values ***/
        if( !hasInitialSelValues )
        {
          selValues = thisSetting.getSelectedValues();

          // <SelectedValues.../>
          selValuesElmt = new Element( ConfigXMLizableUtils.SELECTED_VALUES_ELEMENT );
          for( int j=0; j < selValues.length; j++ )
          {
            // <SelectedValue.../>
            Element selValueElmt = new Element( ConfigXMLizableUtils.SELECTED_VALUE_ELEMENT );
            selValueElmt.setText( selValues[j] );
            selValuesElmt.addContent( selValueElmt );
          }
          settingElmt.addContent( selValuesElmt );
        }

        /*** Help info ***/
        if( thisSetting.getHelpString() != null )
        {
          Element helpElmt = new Element( ConfigSetting.HELP_ELEMENT );
          helpElmt.setText( thisSetting.getHelpString() );
          helpElmt.setAttribute( ConfigSetting.HELP_TYPE_ATTRIB, thisSetting.getHelpType() );
          settingElmt.addContent( helpElmt );
        }

        parentElmt.addContent( settingElmt );
      }
    }

    return parentElmt;
  }

  /**
   * Returns an Element representing the submitted CSGroup.
   *
   * @param csGroup
   * @return Element
   */
  public static Element toXmlCSGroup( CSGroup csGroup )
  {
    Element element = new Element( CSGROUP_ELEMENT );
    element.setAttribute( CLASS_NAME_ATTRIBUTE, csGroup.getClass().getName() );

    element.setAttribute( OBJECT_ID_ATTRIBUTE, csGroup.getId() );
    element.setAttribute( NAME_ATTRIBUTE, csGroup.getName() );
    element.setAttribute( LABEL_ATTRIBUTE, csGroup.getLabel() );

    // Loop through this group's ConfigSettings
    List configSettings = csGroup.getConfigSettings();
    if( !configSettings.isEmpty() )
    {
      Element settingsElmt = new Element( CONFIG_SETTINGS_ELEMENT );
      for( Iterator i = configSettings.iterator(); i.hasNext(); )
      {
        settingsElmt.addContent( toXmlConfigSetting( (ConfigSetting) i.next() ) );
      }

      element.addContent( settingsElmt );
    }

    // Loop through this group's child CSGroups
    List childGroups = csGroup.getCSGroups();
    if( !childGroups.isEmpty() )
    {
      Element childGroupsElmt = new Element( CSGROUPS_ELEMENT );
      for( Iterator i = childGroups.iterator(); i.hasNext(); )
      {
        childGroupsElmt.addContent( toXmlCSGroup( (CSGroup) i.next() ) );
      }

      element.addContent( childGroupsElmt );
    }

    return toXmlCustomize( element, csGroup );
  }

  /**
   *
   * @param customCsgElement : The &lt;CustomConfigSettings&gt; element to resolve
   * @param templateCSG : the CSGroup which the submitted element will affect
   * @return altered CSGroup, or null if submitted CSGroup was not altered
   */
  public static CSGroup resolveCustomXmlCSGroup( Element customConfigSettingsElement, CSGroup templateCSG )
  {
    CSGroup templateCsgClone = (CSGroup) templateCSG.clone();
    boolean csReplaced = false;

    // Loop through individual ConfigSetting elements and replace corresponding
    // ConfigSettings in the submitted CSGroup with those from xml.
    List customCsElements = customConfigSettingsElement.getChildren( ConfigXMLizableUtils.CUSTOM_CONFIG_SETTING_ELEMENT );
    for( Iterator i = customCsElements.iterator(); i.hasNext(); )
    {
      Element thisCustomCsElmt = (Element) i.next();

      // Get ConfigSetting id from xml
      String csId = thisCustomCsElmt.getAttributeValue( ConfigXMLizableUtils.OBJECT_ID_ATTRIBUTE );
      if( null == csId )
      {
        _log.log( RapLogLevel.DVLPR_WARNING, "ConfigXMLizableUtils.resolveCustomXmlCSGroup: CustomConfigSetting '"+csId+
                                             "' requires a '"+ConfigXMLizableUtils.OBJECT_ID_ATTRIBUTE+"' attribute" );
        continue;
      }

      // Get existing ConfigSetting with id that matches the id specified in the xml
      ConfigSetting existingConfigSetting = templateCsgClone.getConfigSetting( csId );
      if( null == existingConfigSetting )
      {
        _log.log( RapLogLevel.DVLPR_WARNING, "ConfigXMLizableUtils.resolveCustomXmlCSGroup: CustomConfigSetting '"+csId+
                                             "' is not associated with an existing ConfigSetting" );
        continue;
      }

      // Get selected values from xml
      Element selValuesElmt = thisCustomCsElmt.getChild( ConfigXMLizableUtils.SELECTED_VALUES_ELEMENT );
      if( selValuesElmt != null  )
      {
        List selValueElmts = selValuesElmt.getChildren(ConfigXMLizableUtils.SELECTED_VALUE_ELEMENT);
        if( selValueElmts.isEmpty() )
        {
          _log.log(RapLogLevel.DVLPR_WARNING, "ConfigXMLizableUtils.resolveCustomXmlCSGroup: CustomConfigSetting '" + csId +
                   "' requires '" + ConfigXMLizableUtils.SELECTED_VALUE_ELEMENT + "' child element(s)");
          continue;
        }

        // Get the selected values from the xml
        String[] xmlSelectedValues = new String[ selValueElmts.size() ];
        for( int j=0; j < selValueElmts.size(); j++ )
        {
          xmlSelectedValues[j] = ( (Element) selValueElmts.get(j) ).getText().trim();
        }

        // Set the selected values from xml on the matching ConfigSetting in our CSGroup
        existingConfigSetting.setSelectedValues( xmlSelectedValues );
      }

      // Visibility
      Attribute isVisibleAttrib = thisCustomCsElmt.getAttribute( VISIBILITY_ATTRIBUTE );
      if( isVisibleAttrib != null )
        existingConfigSetting.setVisibility( isVisibleAttrib.getValue().equals( BooleanConfigRestriction.TRUE ) );

      // Help info
      Element helpElmt = thisCustomCsElmt.getChild( ConfigSetting.HELP_ELEMENT );
      if( helpElmt != null )
      {
        String helpType = helpElmt.getAttributeValue( ConfigSetting.HELP_TYPE_ATTRIB );
        if( helpType != null )
          existingConfigSetting.setHelpType( helpType );

        existingConfigSetting.setHelpString( helpElmt.getText() );
      }

      // Commit this changed ConfigSetting
      try
      {
        templateCsgClone.commit( csId );
        csReplaced = true;
      }
      catch( ConfigException ce )
      {
        _log.log( RapLogLevel.DVLPR_WARNING, "ConfigXMLizableUtils.resolveCustomXmlCSGroup: invalid CustomConfigSetting '"+csId+"': " + ce );
      }

      continue;
    }

    if( csReplaced )
      return templateCsgClone;
    else
      return null;
  }

  /**
   * Returns a CSGroup constructed using the submitted CSGroup element.
   *
   * @param csgElement
   * @throws Exception
   * @return CSGroup
   */
  public static CSGroup resolveXmlCSGroup( Element csgElement )
  throws Exception
  {
    if( !csgElement.getName().equals( CSGROUP_ELEMENT ) )
    {
      throw new Exception( "ConfigXMLizableUtils.resolveXmlCSGroup: expected <"+CSGROUP_ELEMENT+
                                     "> element; received <"+csgElement.getName()+"> element." );
    }

    Class csgClass = Class.forName( csgElement.getAttribute(CLASS_NAME_ATTRIBUTE).getValue() );
    CSGroup csg = (CSGroup) csgClass.newInstance();

    // Some CSGroup default c'tors add ConfigSettings and child CSGroups automatically.
    // Clear the just-constructred CSGroup so we start with a blank slate.
    csg.clear();

    csg.setId( csgElement.getAttribute( OBJECT_ID_ATTRIBUTE ).getValue() );
    csg.setName( csgElement.getAttribute( NAME_ATTRIBUTE ).getValue() );
    csg.setLabel( csgElement.getAttribute( LABEL_ATTRIBUTE ).getValue() );

    Element configSettingsElmt = csgElement.getChild( CONFIG_SETTINGS_ELEMENT );
    if( null != configSettingsElmt )
    {
      List configSettings = configSettingsElmt.getChildren(CONFIG_SETTING_ELEMENT);
      for( Iterator i = configSettings.iterator(); i.hasNext(); )
      {
        // Resolve this ConfigSetting element and add to the CSGroup
        csg.addConfigSetting( resolveXmlConfigSetting( (Element)i.next() ) );
      }
    }

    Element childGroupsElmt = csgElement.getChild( CSGROUPS_ELEMENT );
    if( null != childGroupsElmt )
    {
      List childGroups = childGroupsElmt.getChildren(CSGROUP_ELEMENT);
      for( Iterator i = childGroups.iterator(); i.hasNext(); )
      {
        // Resolve this child CSGroup element and add to the CSGroup
        csg.addCSGroup( resolveXmlCSGroup( (Element)i.next() ) );
      }
    }

    csg.cacheState();
    return csg;
  }

  /************************ PRIVATE METHODS ************************/

  private static Element toXmlConfigSetting( ConfigSetting configSetting )
  {
    Element element = new Element( CONFIG_SETTING_ELEMENT );
    element.setAttribute( CLASS_NAME_ATTRIBUTE, configSetting.getClass().getName() );

    // ID
    element.setAttribute( OBJECT_ID_ATTRIBUTE, configSetting.getId() );

    // Type
    element.setAttribute( CS_TYPE_ATTRIBUTE, configSetting.getType() );

    // Visibility
    element.setAttribute( VISIBILITY_ATTRIBUTE,
                          ( configSetting.isVisible() ) ? BooleanConfigRestriction.TRUE : BooleanConfigRestriction.FALSE
                        );

    // Label
    element.setAttribute( LABEL_ATTRIBUTE, configSetting.getLabel() );

    // ConfigSettingRestriction
    element.addContent( toXmlConfigRestriction( configSetting.getRestriction() ) );

    // Allowed values
    Element allowedValues = new Element( ALLOWED_VALUES_ELEMENT );
    String[] allowedValueIds = configSetting.getAllowedValues();
    String[] allowedValueLabels = configSetting.getAllowedValueLabels();
    for( int i=0; i < allowedValueIds.length; i++ )
    {
      Element allowedValue = new Element( ALLOWED_VALUE_ELEMENT );
      allowedValue.setAttribute( VALUE_ID_ATTRIBUTE, allowedValueIds[i] );
      allowedValue.setText( allowedValueLabels[i] );

      allowedValues.addContent( allowedValue );
    }
    element.addContent( allowedValues );

    // Displayed values
    String[] displayedValueIds = configSetting.getDisplayedValues();
    // Only explicitly xmlize the displayed values if they differ from the allowed values...
    if( !Arrays.asList(allowedValueIds).equals( Arrays.asList(displayedValueIds) ) )
    {
      Element displayedValues = new Element(DISPLAYED_VALUES_ELEMENT);
      for (int i = 0; i < displayedValueIds.length; i++)
      {
        Element displayedValue = new Element(DISPLAYED_VALUE_ELEMENT);
        displayedValue.setText(displayedValueIds[i]);

        displayedValues.addContent(displayedValue);
      }
      element.addContent(displayedValues);
    }

    // Selected values
    Element selectedValues = new Element( SELECTED_VALUES_ELEMENT );
    String[] selectedValueIds = configSetting.getSelectedValues();
    for( int i=0; i < selectedValueIds.length; i++ )
    {
      Element selectedValue = new Element( SELECTED_VALUE_ELEMENT );
      selectedValue.setText( selectedValueIds[i] );

      selectedValues.addContent( selectedValue );
    }
    element.addContent( selectedValues );

    // Help info
    String helpString = configSetting.getHelpString();
    if( helpString != null )
    {
      Element helpElmt = new Element( ConfigSetting.HELP_ELEMENT );
      helpElmt.setText( helpString );
      helpElmt.setAttribute( ConfigSetting.HELP_TYPE_ATTRIB, configSetting.getHelpType() );

      element.addContent( helpElmt );
    }

    return toXmlCustomize( element, configSetting );
  }

  private static Element toXmlConfigRestriction( ConfigRestriction configRestriction )
  {
    Element element = new Element( CONFIG_RESTRICTION_ELEMENT );
    element.setAttribute( CLASS_NAME_ATTRIBUTE, configRestriction.getClass().getName() );

    element.setAttribute( RESTRICTION_TYPE_ATTRIBUTE, configRestriction.getRestrictionType() );
    element.setAttribute( VALUE_REQUIRED_ATTRIBUTE, Boolean.toString( configRestriction.valueRequired() ) );

    Element restrictionMsgElmt = new Element( RESTRICTION_MESSAGE_ELEMENT );
    restrictionMsgElmt.setText( configRestriction.getRestrictionMessage() );
    element.addContent( restrictionMsgElmt );

    return toXmlCustomize( element, configRestriction );
  }

  private static Element toXmlCustomize( Element element, Object obj )
  {
    if( obj instanceof ListConfigRestriction )
    {
      Element listRestrictionTypeElmt = new Element( LIST_RESTRICTION_TYPE_ELEMENT );
      listRestrictionTypeElmt.setText( ((ListConfigRestriction)obj).getSelectionRestriction() );
      element.addContent(listRestrictionTypeElmt);
    }

    else if( obj instanceof TextConfigRestriction )
    {
      Element regExpElmt = new Element( REGEXP_ELEMENT );
      regExpElmt.setText( ((TextConfigRestriction)obj).getRegularExpression() );
      element.addContent( regExpElmt );
    }

    return element;
  }

  public static ConfigSetting resolveXmlConfigSetting( Element csElement )
  throws Exception
  {
    if( !csElement.getName().equals( CONFIG_SETTING_ELEMENT ) )
    {
      throw new Exception( "ConfigXMLizableUtils.resolveXmlConfigSetting: expected <"+CONFIG_SETTING_ELEMENT+
                                     "> element; received <"+csElement.getName()+"> element." );
    }

    Class csClass = Class.forName( csElement.getAttribute(CLASS_NAME_ATTRIBUTE).getValue() );
    ConfigSetting cs = (ConfigSetting) csClass.newInstance();

    // ID
    cs.setId( csElement.getAttribute( OBJECT_ID_ATTRIBUTE ).getValue() );

    // Type
    cs.setType( csElement.getAttribute( CS_TYPE_ATTRIBUTE ).getValue() );

    // Visibility
    String isVisible = csElement.getAttribute( VISIBILITY_ATTRIBUTE ).getValue();
    cs.setVisibility( isVisible.equals( BooleanConfigRestriction.TRUE ) );

    // Label
    cs.setLabel( csElement.getAttribute( LABEL_ATTRIBUTE ).getValue() );

    // ConfigSettingRestriction
    ConfigRestriction restriction = resolveXmlConfigRestriction( csElement.getChild(CONFIG_RESTRICTION_ELEMENT) );
    cs.setRestriction( restriction );

    /***** Allowed values Map ******/
    Map allowedValuesMap = new HashMap();

    // Generate Map wherein the key = (String[]) allowed value ids; and the value = (String[]) allowed value strings
    Element allowedValuesElmt = csElement.getChild( ALLOWED_VALUES_ELEMENT );
    if( null != allowedValuesElmt )
    {
      List valueIds = new ArrayList();
      List valueStrings = new ArrayList();

      List allowedValues = allowedValuesElmt.getChildren( ALLOWED_VALUE_ELEMENT );
      for( Iterator i = allowedValues.iterator(); i.hasNext(); )
      {
        Element thisAllowedValue = (Element) i.next();
        String valueId = thisAllowedValue.getAttributeValue( VALUE_ID_ATTRIBUTE ).trim();
        String valueString = thisAllowedValue.getText();

        if( null != valueId && valueId.trim().length() > 0 )
        {
          valueIds.add( valueId );
          valueStrings.add( valueString );
        }
      }

      if( !valueIds.isEmpty() )
      {
        allowedValuesMap.put( (String[]) valueIds.toArray(new String[0]),
                              (String[]) valueStrings.toArray(new String[0]) );
        cs.setAllowedValuesMap(allowedValuesMap);
      }
    }

    /***** Displayed values String[] ******/
    if( !allowedValuesMap.isEmpty() )
    {
      Element displayedValuesElmt = csElement.getChild( DISPLAYED_VALUES_ELEMENT );

      // Displayed values have been explicitly defined
      if( null != displayedValuesElmt )
      {
        List displayedValueIds = new ArrayList();
        List displayedValues = displayedValuesElmt.getChildren( DISPLAYED_VALUE_ELEMENT );
        for (Iterator i = displayedValues.iterator(); i.hasNext(); )
        {
          String valueId = ( (Element) i.next() ).getTextTrim();

          if( null != valueId &&
              Arrays.asList( cs.getAllowedValues() ).contains( valueId )
            )
            displayedValueIds.add( valueId );
        }

        if( !displayedValueIds.isEmpty() )
          cs.setDisplayedValues( (String[]) displayedValueIds.toArray(new String[0]) );
      }

      // No displayed values defined: assume all allowed values are displayed
      else
      {
        cs.setDisplayedValues( cs.getAllowedValues() );
      }
    }

    /***** Selected values String *****/
    if( !allowedValuesMap.isEmpty() )
    {
      Element selectedValuesElmt = csElement.getChild( SELECTED_VALUES_ELEMENT );

      // Selected values have been explicitly defined
      if( null != selectedValuesElmt )
      {
        List selectedValueIds = new ArrayList();
        List selectedValues = selectedValuesElmt.getChildren( SELECTED_VALUE_ELEMENT );
        for (Iterator i = selectedValues.iterator(); i.hasNext(); )
        {
          String valueId = ( (Element) i.next() ).getTextTrim();

          if( null != valueId &&
              Arrays.asList( cs.getAllowedValues() ).contains( valueId )
            )
            selectedValueIds.add( valueId );
        }

        if( !selectedValueIds.isEmpty() )
          cs.setSelectedValues( (String[]) selectedValueIds.toArray(new String[0]) );
      }
    }

    /*** Help info ***/
    Element helpElmt = csElement.getChild( ConfigSetting.HELP_ELEMENT );
    if( helpElmt != null )
    {
      String helpType = helpElmt.getAttributeValue( ConfigSetting.HELP_TYPE_ATTRIB );
      if( helpType != null )
        cs.setHelpType( helpType );

      cs.setHelpString( helpElmt.getText() );
    }

    return cs;
  }

  private static ConfigRestriction resolveXmlConfigRestriction( Element crElement )
  throws Exception
  {
    if( !crElement.getName().equals( CONFIG_RESTRICTION_ELEMENT ) )
    {
      throw new Exception( "ConfigXMLizableUtils.resolveXmlConfigRestriction: expected <"+CONFIG_RESTRICTION_ELEMENT+
                                     "> element; received <"+crElement.getName()+"> element." );
    }

    Class crClass = Class.forName( crElement.getAttribute(CLASS_NAME_ATTRIBUTE).getValue() );
    ConfigRestriction cr = (ConfigRestriction) crClass.newInstance();

    cr.setRestrictionMessage( crElement.getChild( RESTRICTION_MESSAGE_ELEMENT ).getText() );

    String valueRequired = ( null == crElement.getAttribute( VALUE_REQUIRED_ATTRIBUTE) ) ?
                                                             BooleanConfigRestriction.FALSE : crElement.getAttribute( VALUE_REQUIRED_ATTRIBUTE ).getValue();
    cr.setValueRequired( valueRequired.equals(BooleanConfigRestriction.TRUE) );

    return (ConfigRestriction) resolveXmlCustomize( crElement, cr );
  }

  private static Object resolveXmlCustomize( Element element, Object obj )
  throws Exception
  {
    if( obj instanceof ListConfigRestriction )
    {
      ((ListConfigRestriction)obj).setSelectionRestriction( element.getChild(LIST_RESTRICTION_TYPE_ELEMENT).getText() );
    }

    else if( obj instanceof TextConfigRestriction )
    {
      Element regExpElmt = new Element( REGEXP_ELEMENT );
      regExpElmt.setText( ((TextConfigRestriction)obj).getRegularExpression() );
      element.addContent( regExpElmt );

      TextConfigRestriction tcr = (TextConfigRestriction) obj;
      tcr.setRegularExpression( element.getChild(REGEXP_ELEMENT).getText(), tcr.getRestrictionMessage() );

      obj = tcr;//Necessary?
    }

    return obj;
  }
}
