// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:48:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  AbstractServerConfig
//
//  $Id: AbstractServerConfig.java,v 1.7 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.server.config;

import edu.ucar.rap.util.log.*;
import org.jdom2.*;

/**
 *  This abstract class is the base class for classes which configure the FIDO server
 *  from an XML configuration document.
 */
public abstract class AbstractServerConfig implements IServerConfig
{
  /**  The XML configuration document. */
  private Document xmlDocument;

  /**  The name of the configuration section. */
  private String name;

  /**
   *  Constructor for AbstractServerConfig.
   *
   *  @param name The tag which identifies the section of the XML file that this class will configure.
   */
  public AbstractServerConfig( String name )
  {
    this.name = name;
  }

  /**
   *  Configure the server.  This method is called by the public configure method.
   */
  abstract protected void configure( Element sectionElement );

  /**
   *  Get the section element for this class.  The section elements are directly under the root tag ("fido").
   */
  protected final Element getSectionElement()
  {
    Element root = xmlDocument.getRootElement();
    Element sectionElement = root.getChild( name );
    return sectionElement;
  }

  /**
   *  Configure the server.
   */
  public final void configure( XMLConfigFile configFile )
  {
    xmlDocument = configFile.getXMLDocument();
    Element sectionElement = getSectionElement();
    if( sectionElement != null )
    {
      configure( sectionElement );
    }
    else
    {
      Log.debug( "AbstractServerConfig.configure() - No configuration section for " + name );
    }
  }
}


