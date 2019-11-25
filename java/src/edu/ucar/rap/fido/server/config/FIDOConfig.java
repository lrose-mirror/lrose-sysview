// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:51 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDOConfig
//
//  $Id: FIDOConfig.java,v 1.7 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.server.config;

import edu.ucar.rap.fido.server.*;
import java.util.*;
import org.jdom2.*;

/**
 *  This class configures the FIDO server from an XML document.
 */
public class FIDOConfig extends AbstractServerConfig
{

  /**
   *  Create a new FIDOConfig instance.
   */
  public FIDOConfig()
  {
    super( XML_ELEMENT_FIDO_CONFIGURE );
  }

  /**
   *  Configure the server.
   */
  protected void configure( Element configureElement )
  {
    List configureEntries = configureElement.getChildren( XML_ELEMENT_FIDO_CONFIGURE_ENTRY );
    if( configureEntries.size() > 0 )
    {
      ArrayList classes = new ArrayList();
      Iterator iter = configureEntries.iterator();
      while ( iter.hasNext() )
      {
        Element entryElement = (Element)iter.next();
        String configName = entryElement.getTextNormalize();
        Attribute orderAttribute = entryElement.getAttribute( XML_ATTRIBUTE_FIDO_CONFIGURE_ENTRY_ORDER );
        Class c = null;
        try
        {
          c = Class.forName( configName );
        }
        catch( Exception e )
        {
          ServerLog.error( ServerLog.MODULE_CONFIG, "Couldn't load class: " + configName, e );
          continue;
        }
        try
        {
          int order = orderAttribute.getIntValue();
          classes.add( order-1, c );
        }
        catch( Exception e )
        {
          ServerLog.error( ServerLog.MODULE_CONFIG, "Couldn't get order attribute for " + configName
                                                    + ".  Order must be integer value (value is " + orderAttribute.getValue() +
                                                    ").  Adding to end of list.", e );
          classes.add( c );
        }
      }
      Class [] configClasses = new Class[ classes.size() ];
      iter = classes.iterator();
      int i = 0;
      while ( iter.hasNext() )
      {
        configClasses[ i++ ] = (Class)iter.next();
      }
      XMLConfigFile.setConfigClasses( configClasses );
    }
  }
}


