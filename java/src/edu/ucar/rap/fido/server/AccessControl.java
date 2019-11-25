// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  AccessControl
//
//  $Id: AccessControl.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import java.util.*;

/**
 *
 */
public class AccessControl
{
  /**  Represents default access. */
  public static String DEFAULT = "DEFAULT";
  /**  The AccessControl singleton instance. */
  private static AccessControl instance = new AccessControl();
  /**  Hashtable of clients to command maps. */
  private HashMap clientMap = new HashMap();

  /**
   *
   */
  private AccessControl()
  {
  }

  /**
   *  Get the singleton instance.
   */
  public static AccessControl getInstance()
  {
    return instance;
  }

  /**
   *  Clear the access list.
   */
  public void clear()
  {
    clientMap.clear();
  }

  /**
   *  Set access for client command.
   */
  public void putClientCommand( String client, String command, boolean allowed )
  {
    ServerLog.verbose( ServerLog.MODULE_CONFIG, "Added access control: (" + client + ", " + command + ", " + allowed + ")" );
    HashMap commandMap = (HashMap)clientMap.get( client );
    if( commandMap == null )
    {
      commandMap = new HashMap();
      clientMap.put( client, commandMap );
    }
    commandMap.put( command, new Boolean( allowed ) );
  }

  /**
   *  Determine if client has access to the command.
   */
  public boolean isAllowed( String client, String command )
  {
    if( client == null )
    {
      client = DEFAULT;
    }
    boolean allowed = false;
    HashMap commandMap = (HashMap)clientMap.get( client );
    if( commandMap == null )
    {
      commandMap = (HashMap)clientMap.get( DEFAULT );
      if( commandMap != null )
      {
        Boolean bool = (Boolean)commandMap.get( command );
        if( bool == null )
        {
          bool = (Boolean)commandMap.get( DEFAULT );
          if( bool != null )
          {
            allowed = bool.booleanValue();
          }
        }
        else
        {
          allowed = bool.booleanValue();
        }
      }
    }
    else
    {
      Boolean bool = (Boolean)commandMap.get( command );
      if( bool == null )
      {
        bool = (Boolean)commandMap.get( DEFAULT );
        if( bool != null )
        {
          allowed = bool.booleanValue();
        }
      }
      else
      {
        allowed = bool.booleanValue();
      }
    }
    return allowed;
  }

}


