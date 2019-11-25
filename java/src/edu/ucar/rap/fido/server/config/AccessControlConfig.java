// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:48:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  AccessControlConfig
//
//  $Id: AccessControlConfig.java,v 1.4 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.server.config;

import edu.ucar.rap.fido.server.*;
import java.util.*;
import org.jdom2.*;

/**
 *
 */
public class AccessControlConfig extends AbstractServerConfig
{

  /**
   *
   */
  public AccessControlConfig()
  {
    super( XML_ELEMENT_FIDO_ACCESS_CONTROL );
  }

  /**
   *
   */
  protected void configure( Element sectionElement )
  {
    Element defaultClientElement = sectionElement.getChild( XML_ELEMENT_FIDO_ACCESS_CONTROL_CLIENT_DEFAULT );
    Element defaultCommandElement = defaultClientElement.getChild( XML_ELEMENT_FIDO_ACCESS_CONTROL_COMMAND_DEFAULT );
    String allowed = defaultCommandElement.getAttributeValue( XML_ATTRIBUTE_FIDO_ACCESS_CONTROL_ALLOWED );
    Boolean a = Boolean.valueOf( allowed );
    //  Set default command for default client.
    AccessControl.getInstance().putClientCommand( AccessControl.DEFAULT, AccessControl.DEFAULT, a.booleanValue() );

    List commands = defaultClientElement.getChildren( XML_ELEMENT_FIDO_ACCESS_CONTROL_COMMAND );
    Iterator iter = commands.iterator();
    while( iter.hasNext() )
    {
      Element commandElement = (Element)iter.next();
      String command = commandElement.getTextNormalize();
      allowed = commandElement.getAttributeValue( XML_ATTRIBUTE_FIDO_ACCESS_CONTROL_ALLOWED );
      a = Boolean.valueOf( allowed );
      // Set command for default client.
      AccessControl.getInstance().putClientCommand( AccessControl.DEFAULT, command, a.booleanValue() );
    }


    List clients = sectionElement.getChildren( XML_ELEMENT_FIDO_ACCESS_CONTROL_CLIENT );
    iter = clients.iterator();
    while( iter.hasNext() )
    {
      Element clientElement = (Element)iter.next();
      //String client = clientElement.getTextNormalize();
      String client = clientElement.getAttributeValue( XML_ATTRIBUTE_FIDO_ACCESS_CONTROL_CLIENT_NAME );
      defaultCommandElement = clientElement.getChild( XML_ELEMENT_FIDO_ACCESS_CONTROL_COMMAND_DEFAULT );
      allowed = defaultCommandElement.getAttributeValue( XML_ATTRIBUTE_FIDO_ACCESS_CONTROL_ALLOWED );
      a = Boolean.valueOf( allowed );
      //  Set default command for this client.
      AccessControl.getInstance().putClientCommand( client, AccessControl.DEFAULT, a.booleanValue() );

      commands = clientElement.getChildren( XML_ELEMENT_FIDO_ACCESS_CONTROL_COMMAND );
      Iterator iter2 = commands.iterator();
      while( iter2.hasNext() )
      {
        Element commandElement = (Element)iter2.next();
        String command = commandElement.getTextNormalize();
        allowed = commandElement.getAttributeValue( XML_ATTRIBUTE_FIDO_ACCESS_CONTROL_ALLOWED );
        a = Boolean.valueOf( allowed );
        // Set command for client.
        AccessControl.getInstance().putClientCommand( client, command, a.booleanValue() );
      }
    }
  }
}


