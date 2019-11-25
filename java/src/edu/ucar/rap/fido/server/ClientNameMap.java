// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:31 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ClientNameMap
//
//  $Id: ClientNameMap.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import java.util.*;

/**
 *  This class keeps track of client names associated with each message thread.
 */
public class ClientNameMap
{
  /**  The client name map. */
  private HashMap clientNameMap = new HashMap();

  /**  The singleton instance. */
  private static ClientNameMap instance = new ClientNameMap();

  /**
   *  Create the singleton instance.
   */
  private ClientNameMap()
  {
  }

  /**
   *  Get the singleton instance.
   */
  public static ClientNameMap getInstance()
  {
    return instance;
  }

  /**
   *  Add the client name into the map.
   */
  public void addClientName( String name )
  {
    clientNameMap.put( Thread.currentThread(), name );
  }

  /**
   *  Get a client name associated with the given thread.
   */
  public String getClientName()
  {
    return (String)clientNameMap.get( Thread.currentThread() );
  }

  /**
   *  Remove the client name from the map.
   */
  public void removeClientName()
  {
    clientNameMap.remove( Thread.currentThread() );
  }
}


