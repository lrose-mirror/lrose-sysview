// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ServerSettings
//
//  $Id: ServerSettings.java,v 1.6 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import java.lang.reflect.*;
import java.util.*;

/**
 *  This class contains all of the server settings.
 */
public class ServerSettings implements IServerSettingsConst
{
  /** The singleton instance. */
  private static ServerSettings instance;

  /**  The server settings. */
  private HashMap settings = new HashMap();

  /**  The default server settings. */
  private HashMap defaultSettings = new HashMap();

  /**  Setting name suffix. */
  private static final String NAME_SUFFIX = "_NAME";

  /**  Setting default suffix. */
  private static final String DEFAULT_SUFFIX = "_DEFAULT";

  /**  The configurable classes. */
  private static Class [] configurables = { MsgThreadPool.class, PollMeisterThread.class };

  /**
   *  Create the singleton instance.
   */
  private ServerSettings()
  {
  }

  /**
   *  Get the instance.
   */
  public static ServerSettings getInstance()
  {
    if( instance == null )
    {
      instance = new ServerSettings();
      instance.init();
    }
    return instance;
  }

  /**
   *  Initialize the default map.
   */
  private void init()
  {
    //  Loop through the constants in IServerSettingsConst.  Setting names end with "_NAME",
    //  and default values end with "_DEFAULT".  So get the (name, default) pairs and load
    //  them into the defaultSettings HashMap.
    Class constClass = IServerSettingsConst.class;
    Field [] constFields = constClass.getFields();
    int numFields = constFields.length;
    for( int i = 0; i < numFields; i++ )
    {
      String fieldName = constFields[ i ].getName();
      if( fieldName.endsWith( NAME_SUFFIX ) )
      {
        try
        {
          String defaultName = fieldName.substring( 0, fieldName.length() - 5 ) + DEFAULT_SUFFIX;
          String fieldValue = (String)constFields[ i ].get( constClass );
          Field defaultField = constClass.getField( defaultName );
          String defaultValue = (String)defaultField.get( constClass );
          //  Put (name, default) into the map.
          defaultSettings.put( fieldValue, defaultValue );
        }
        catch( Throwable t )
        {
          ServerLog.error( ServerLog.MODULE_CONFIG, "Couldn't initialize default settings map.", t );
        }
      }
    }
  }

  /**
   *  Set a server setting.
   */
  public void setValue( String name, String value )
  {
    settings.put( name, value );
  }

  /**
   *  Get a default server setting.
   */
  public String getDefaultValue( String name )
  {
    return (String)defaultSettings.get( name );
  }

  /**
   *  Get a server setting.
   */
  public String getValue( String name )
  {
    String value = (String)settings.get( name );
    if( value == null )
    {
      value = getDefaultValue( name );
    }
    return value;
  }

  /**
   *  Get a server setting as an integer.
   */
  public int getValueInt( String name )
  {
    int value = 0;
    String strValue = getValue( name );
    try
    {
      value = (Integer.valueOf( strValue )).intValue();
    }
    catch( Throwable t )
    {
      ServerLog.warning( ServerLog.MODULE_CONFIG, "Couldn't convert " + name + " value to integer (" + strValue + ")", t );
    }
    return value;
  }

  /**
   *  Get a server setting as a double.
   */
  public double getValueDouble( String name )
  {
    double value = 0.0;
    String strValue = getValue( name );
    try
    {
      value = Double.valueOf( strValue ).doubleValue();
    }
    catch( Throwable t )
    {
      ServerLog.warning( ServerLog.MODULE_CONFIG, "Couldn't convert " + name + " value to double (" + strValue + ")", t );
    }
    return value;
  }

  /**
   *  Get the current configuration from the configurable classes.
   */
  public static String getConfiguration()
  {
    ServerLog.debug( ServerLog.MODULE_CONFIG, "Getting server configuration." );
    StringBuffer conBuf = new StringBuffer();
    for( int i = 0; i < configurables.length; i++ )
    {
      Class c = configurables[ i ];
      try
      {
        Method m = c.getMethod( "getInstance", (Class[])( null ));
        IConfigurable configurable = (IConfigurable)m.invoke( c, (Object[])( null ));
        ServerLog.debug( ServerLog.MODULE_CONFIG, "Getting configuring for" + c.getName() );
        conBuf.append( configurable.getConfiguration() );
      }
      catch( Throwable t )
      {
        ServerLog.error( ServerLog.MODULE_CONFIG, "Couldn't configure class: " + c.getName(), t );
      }
    }
    return conBuf.toString();
  }

  /**
   *  Configure all of the configurable classes.
   */
  public static void configure()
  {
    ServerLog.debug( ServerLog.MODULE_CONFIG, "Starting server configuration." );
    for( int i = 0; i < configurables.length; i++ )
    {
      Class c = configurables[ i ];
      try
      {
        Method m = c.getMethod( "getInstance", (Class[])( null ));
        IConfigurable configurable = (IConfigurable)m.invoke( c, (Object[])( null ));
        ServerLog.debug( ServerLog.MODULE_CONFIG, "Configuring " + c.getName() );
        configurable.configure();
      }
      catch( Throwable t )
      {
        ServerLog.error( ServerLog.MODULE_CONFIG, "Couldn't configure class: " + c.getName(), t );
      }
    }
  }
}


