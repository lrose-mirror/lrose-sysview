// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:40 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  HostMap
//
//  $Id: HostMap.java,v 1.8 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import java.util.*;
import edu.ucar.rap.fido.msg.*;

/**
 *  This class maps commands to remote servers.
 */
public class HostMap
{
  private final static HashMap commandDataTypeMap = new HashMap();

  /**
   *  All methods are static, so no need to ever create a HostMap instance.
   */
  private HostMap()
  {
  }

  /**
   *  Get the remote host handling a command for a data type.
   *
   *  @param command The command.
   *  @param dataType The data type.
   *  @return Returns the remote host that should handle the command.  Returns null if
   *          the command should be handled locally.
   */
  public static final String getHost( String command, String dataType )
  {
    String host = null;
    ServerLog.debug( ServerLog.MODULE_HOST_MAP, "Looking up host for command: " + command + " data type: " + dataType );
    HashMap commandTable = (HashMap)commandDataTypeMap.get( dataType );
    if( commandTable != null )
    {
      host = (String)commandTable.get( command );
    }
    return host;
  }

  /**
   *  Set the remote host that should handle a command for a data type.
   *
   *  @param command The command.
   *  @param dataType The data type.
   *  @param host The remote host.
   */
  public static final void putHost( String command, String dataType, String host )
  {
    ServerLog.debug( ServerLog.MODULE_HOST_MAP, "Adding [" + command + ", " + dataType + ", " + host + "] to host map." );
    HashMap commandTable = (HashMap)commandDataTypeMap.get( dataType );
    if( commandTable == null )
    {
      commandTable = new HashMap();
    }
    commandTable.put( command, host );
    commandDataTypeMap.put( dataType, commandTable );
  }

  /**
   *   Clear the host map.
   */
  public static final void clearHosts()
  {
    ServerLog.debug( ServerLog.MODULE_HOST_MAP, "Clearing host map." );
    commandDataTypeMap.clear();
  }
}


