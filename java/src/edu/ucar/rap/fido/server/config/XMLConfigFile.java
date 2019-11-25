// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:43 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  XMLConfigFile
//
//  $Id: XMLConfigFile.java,v 1.13 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.server.config;

import edu.ucar.rap.xml.EnvironmentVariables;
import edu.ucar.rap.fido.server.*;
import org.apache.xerces.parsers.*;
import org.jdom2.*;
import org.jdom2.input.*;

/**
 *  This class is the main interface for the FIDO server XML configuration.
 *
 */
public class XMLConfigFile
{
  /** The XML document. */
  private Document xmlDocument;

  /** The list of classes to be used to configure the server. */
  private static Class [] configClasses = { LogConfig.class, DataTypeConfig.class,
                                            HostMapConfig.class, DatabaseConfig.class };

  /**
   *  Create a new XMLConfigFile instance.
   */
  public XMLConfigFile()
  {
  }

  /**
   *  Create a new XMLConfigFile instance.
   *
   *  @param xmlFilename The name of the configuration file.
   */
  public XMLConfigFile( String xmlFilename )
  {
    setXMLFile( xmlFilename );
  }

  /**
   *  Get the list of classes used in the configuration.
   */
  public static Class [] getConfigClasses()
  {
    return configClasses;
  }

  /**
   *  Set the list of classes used in the configuration.
   */
  public static void setConfigClasses( Class [] classes )
  {
    configClasses = classes;
  }

  /**
   *  Set the xml file.
   */
  public void setXMLFile( String xmlFilename )
  {
    try
    {
      DOMParser parser = new DOMParser();
      parser.parse( xmlFilename );
      DOMBuilder builder = new DOMBuilder();
      xmlDocument = builder.build( parser.getDocument() );
    }
    catch( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_CONFIG, "Error parsing config file: " + xmlFilename, t );
    }
  }

  /**
   *   Set the XML Document.
   */
  public void setXMLDocument( Document xmlDocument )
  {
    this.xmlDocument = xmlDocument;
  }

  /**
   *  Get the XML Document.
   */
  public Document getXMLDocument()
  {
    return xmlDocument;
  }

  /**
   * Calls configure( readConfig, false );
   * @param readConfig boolean
   */
  public void configure( boolean readConfig )
  {
    configure( readConfig, false );
  }
  /**
   * Configure the server.
   *
   * @param readConfig : If true, then gets the list of sections to configure from the XML file.
   * @param initEnvVars : If true, calls EnvironmentVariables.init() which overrides any previously-
   * initaliazed env vars, including those set from the command line.  This is dangerous and unadvised,
   * and exists only to support legacy code in edu.ucar.rap.fido.server.avalon.FIDODataServer
   */
  public void configure( boolean readConfig, boolean initEnvVars )
  {
    if( initEnvVars )
      EnvironmentVariables.init();

    if( readConfig )
    {
      //  Run FIDOConfig.  This will set the list of classes to run in the proper order.
      FIDOConfig fidoConfig = new FIDOConfig();
      fidoConfig.configure( this );
    }

    //  Now run the rest of the configure classes.
    for( int i = 0; i < configClasses.length; i++ )
    {
      try
      {
        Class c = configClasses[ i ];
        IServerConfig serverConfig = (IServerConfig)c.newInstance();
        configure( serverConfig );
      }
      catch( Exception e )
      {
        ServerLog.error( ServerLog.MODULE_CONFIG, "XMLConfigFile.configure() - Couldn't create new IServerConfig instance.", e );
      }
    }
  }

  /**
   *  Configure all parts of the server, ignoring the configure section in the XML document.
   */
  public void configure()
  {
    configure( false );
  }

  /**
   *  Configure any part of the server.
   */
  public void configure( IServerConfig serverConfig )
  {
    serverConfig.configure( this );
  }
}


