// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:42 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.server.config;

import edu.ucar.rap.fido.server.config.*;
import junit.framework.TestCase;
import org.jdom2.*;

public class XMLConfigFileTest extends TestCase
{
  XMLConfigFile configFile;

  public XMLConfigFileTest( String name )
  {
    super( name );
  }

  public void setUp()
  {
    configFile = new XMLConfigFile( "/home/sandblom/java_packages/config/fidoconfig.xml" );
  }

  public void testGetDocument()
  {
    Document xmlDocument = configFile.getXMLDocument();
    assertTrue( xmlDocument != null );
    System.out.println( xmlDocument );
  }

  public void testConfigure()
  {
    ServerConfigTest configTest = new ServerConfigTest();
    configFile.configure( configTest );
  }
}


