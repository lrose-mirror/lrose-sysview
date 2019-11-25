// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:14 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ServerConfig
//
//  $Id: ServerConfig.java,v 1.2 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.server;

import java.util.*;

/**
 *
 */
public class ServerConfig
{
  private static ServerConfig config = new ServerConfig();
  private HashMap configMap = new HashMap();
  public static int BAD_CONFIG_INT = Integer.MIN_VALUE;
  public static ServerConfig getConfig()
  {
    return config;
  }

  private ServerConfig()
  {
  }

  public void putConfig( Object key, Object value )
  {
    configMap.put( key, value );
  }

  public String getConfigString( String key )
  {
    Object value = configMap.get( key );
    String configString = null;
    if( value != null )
    {
      configString = value.toString();
    }
    return configString;
  }

  public int getConfigInt( String key )
  {
    int configInt = BAD_CONFIG_INT;
    Object value = configMap.get( key );
    if( value != null )
    {
      if( value instanceof Integer )
      {
        configInt = ((Integer)value).intValue();
      }
    }
    return configInt;
  }

  public static void main( String [] args )
  {
    ServerConfig config = ServerConfig.getConfig();
    config.putConfig( "port", new Integer( 4557 ) );
    config.putConfig( "host", "localhost" );
    config.putConfig( "level", "debug" );
    config.putConfig( "directory", "/raid/mm5/rtfdda_atc" );

    String host = config.getConfigString( "host" );
    int port = config.getConfigInt( "port" );
    System.out.println( host + ":" + port );
  }
}


