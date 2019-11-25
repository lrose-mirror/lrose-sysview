// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:46 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ServerConfig
//
//  $Id: ServerSettingConfig.java,v 1.5 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.server.config;

import edu.ucar.rap.fido.server.*;
import java.util.*;
import org.jdom2.*;

/**
 *  This class handles the configuration of server settings through
 *  an XML file.
 */
public class ServerSettingConfig extends AbstractServerConfig
{
  /**
   *  Create a new ServerSettingConfig instance.
   */
  public ServerSettingConfig()
  {
    super( XML_ELEMENT_FIDO_SERVER );
  }

  /**
   *  Configure the server settings.
   */
  protected void configure( Element sectionElement )
  {
    List settingEntries = sectionElement.getChildren( XML_ELEMENT_FIDO_SERVER_SETTING );
    if( settingEntries.size() > 0 )
    {
      ServerSettings settings = ServerSettings.getInstance();
      Iterator iter = settingEntries.iterator();
      while ( iter.hasNext() )
      {
        Element settingElement = (Element)iter.next();
        String name = settingElement.getAttributeValue( XML_ATTRIBUTE_FIDO_SERVER_SETTING_NAME );
        String value = settingElement.getTextNormalize();

        ServerLog.debug( ServerLog.MODULE_CONFIG, "Setting server value (" + name + ", " + value + ")" );
        settings.setValue( name, value );
      }
    }

    //  Now tell the ServerSettings class to configure the server
    ServerSettings.configure();
  }
}


