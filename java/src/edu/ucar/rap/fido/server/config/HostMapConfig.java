// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  HostMapConfig
//
//  $Id: HostMapConfig.java,v 1.8 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.server.config;

import edu.ucar.rap.fido.server.*;
import java.util.*;
import org.apache.xerces.parsers.*;
import org.jdom2.*;
import org.jdom2.input.*;

/**
 *  This class configures the hostmap from an XML document.
 */
public class HostMapConfig extends AbstractServerConfig
{
  /**
   *  Create a new HostMapConfig instance.
   */
  public HostMapConfig()
  {
    super( XML_ELEMENT_FIDO_HOSTMAP );
  }

  /**
   *  Configure the host map.
   */
  public void configure( Element hostmapElement )
  {
    List hostmapEntries = hostmapElement.getChildren( XML_ELEMENT_FIDO_HOSTMAP_ENTRY );
    if( hostmapEntries.size() > 0 )
    {
      HostMap.clearHosts();

      Iterator iter = hostmapEntries.iterator();
      while( iter.hasNext() )
      {
        Element entry = (Element)iter.next();
        Element e = entry.getChild( XML_ELEMENT_FIDO_HOSTMAP_COMMAND );
        String command = e.getTextNormalize();
        e = entry.getChild( XML_ELEMENT_FIDO_HOSTMAP_DATATYPE );
        String datatype = e.getTextNormalize();
        e = entry.getChild( XML_ELEMENT_FIDO_HOSTMAP_HOST );
        String host = e.getTextNormalize();

        ServerLog.debug( ServerLog.MODULE_CONFIG, "Adding host map entry (" + command + ", " + datatype + ", " + host + ")" );
        HostMap.putHost( command, datatype, host );
      }
    }
  }

}


