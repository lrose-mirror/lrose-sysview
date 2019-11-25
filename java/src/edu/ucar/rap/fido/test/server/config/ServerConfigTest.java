// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.server.config;

import edu.ucar.rap.fido.server.config.*;
import java.util.*;
import org.jdom2.*;

public class ServerConfigTest implements IServerConfig
{

  public ServerConfigTest()
  {
  }

  private String getSpaces( int nest )
  {
    String spaces = "";
    for( int i = 0; i < nest; i++ )
    {
      spaces += "  ";
    }
    return spaces;
  }

  private void printElement( Element element, int nest )
  {
    System.out.println( getSpaces( nest ) + "Element: " + element.getName() );
    List attributes = element.getAttributes();
    Iterator iter = attributes.iterator();
    while ( iter.hasNext() )
    {
      Attribute att = (Attribute)iter.next();
      System.out.println( getSpaces( nest ) + "  Attribute: " + att.getName() + " = " + att.getValue() );
    }
    String text = element.getTextNormalize();
    if( ! text.equals( "" ) )
    {
      System.out.println( getSpaces( nest ) + "  Text: " + text );
    }
    List children = element.getChildren();
    iter = children.iterator();
    while( iter.hasNext() )
    {
      Element child = (Element)iter.next();
      printElement( child, nest + 1 );
    }
  }

  public void configure( XMLConfigFile configFile )
  {
    //  get the XML document.
    Document xmlDocument = configFile.getXMLDocument();
    int next = 0;
    Element root = xmlDocument.getRootElement();
    printElement( root, 0 );
  }
}


