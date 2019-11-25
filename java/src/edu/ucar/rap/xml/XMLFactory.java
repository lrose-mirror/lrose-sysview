// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URL;

import edu.ucar.rap.util.log.Log;

import org.jdom2.Attribute;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.input.SAXBuilder;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

/**
 * Facilitate using XML to configure domain objects.
 * Assumes that all such objects are XMLizable and that all Elements produced
 * have an Attribute called "className".
 * Must have both xerces.jar and jdom.jar in your classpath.
 *
 */
public class XMLFactory
{
  private XMLFactory()
  {
  }

  public static XMLizable makeObject( Element config ) throws Exception
  {
    XMLizable domainObject = null;
    Attribute classAttribute = config.getAttribute( XMLizable.CLASS_NAME );
    String className = classAttribute.getValue();
    domainObject = (XMLizable) Class.forName( className ).newInstance();
    domainObject.initFromXML( config );
    return domainObject;
  }

  public static Element getFileElement( String fileName, boolean validate )
  {
    Element rootElement = null;
    try
    {
      SAXBuilder builder = new SAXBuilder( validate );
      builder.setErrorHandler( new SAXErrorHandler() );
      Document doc = builder.build( new File( fileName ) );
      rootElement = doc.getRootElement();
    }
    catch( Throwable t )
    {
      System.out.println( "XMLFactory ERROR cannot read XML file " + fileName );
      t.printStackTrace();
      return null;
    }
    return rootElement;
  }

  public static Element getFileElement( URL fileName, boolean validate )
  {
    Element rootElement = null;
    try
    {
      SAXBuilder builder = new SAXBuilder( validate );
      builder.setErrorHandler( new SAXErrorHandler() );
      Document doc = builder.build( fileName );
      rootElement = doc.getRootElement();
    }
    catch( Throwable t )
    {
      System.out.println( "XMLFactory ERROR cannot read XML file " + fileName );
      t.printStackTrace();
      return null;
    }
    return rootElement;
  }

  public static XMLizable readFile( String fileName )
  {
    return readFile( fileName, false );
  }

  public static XMLizable readFile( String fileName, boolean validate )
  {
    XMLizable rootObject = null;
    try
    {
      Element rootElement = getFileElement( fileName, validate );
      if( null != rootElement )
        rootObject = makeObject( rootElement );
    }
    catch( Throwable t )
    {
      System.out.println( "XMLFactory ERROR cannot read XML file " + fileName );
      t.printStackTrace();
      return null;
    }
    return rootObject;
  }

  public static XMLizable readFile( URL fileName, boolean validate )
  {
    XMLizable rootObject = null;
    try
    {
      Element rootElement = getFileElement( fileName, validate );
      if( null != rootElement )
        rootObject = makeObject( rootElement );
    }
    catch( Throwable t )
    {
      System.out.println( "XMLFactory ERROR cannot read XML file " + fileName );
      t.printStackTrace();
      return null;
    }
    return rootObject;
  }

  public static void writeFile( String fileName, XMLizable rootObject )
  {
    try
    {
      Element rootElement = rootObject.toXML();
      Document doc = new Document( rootElement );
      XMLOutputter out = new XMLOutputter();
      out.setFormat( Format.getPrettyFormat() );
      out.output( doc, new FileOutputStream( fileName ) );
    }
    catch( Throwable t )
    {
      System.out.println( "XMLFactory ERROR cannot write XML file " + fileName );
      t.printStackTrace();
    }
  }

  public static byte[] writeFile( XMLizable rootObject )
  {
    try
    {
      Element rootElement = rootObject.toXML();
      if( null == rootElement )
      {
        return new byte[0];
      }

      Document doc = new Document( rootElement );
      XMLOutputter out = new XMLOutputter();
      ByteArrayOutputStream bytesOut = new ByteArrayOutputStream();
      out.setFormat( Format.getPrettyFormat() );
      out.output( doc, bytesOut );

      return bytesOut.toByteArray();
    }
    catch( Throwable t )
    {
      System.out.println( "XMLFactory ERROR cannot write XML file to byte[]" );
      t.printStackTrace();
      return null;
    }
  }

  public static class SAXErrorHandler implements ErrorHandler
  {
        public void warning( SAXParseException ex )
        {
            Log.warning( "Parsing config file " + getXMLErrorLocation(ex), ex );
        }

        public void error( SAXParseException ex )
        {
            Log.error( "Parsing config file " + getXMLErrorLocation(ex), ex );
        }

        public void fatalError( SAXParseException ex ) throws SAXException
        {
            Log.fatal( "Parsing config file " + getXMLErrorLocation(ex), ex );
            throw ex;
        }

        private String getXMLErrorLocation( SAXParseException ex )
        {
            StringBuffer str = new StringBuffer();

            String systemId = ex.getSystemId();
            if (systemId != null) {
                int index = systemId.lastIndexOf('/');
                if (index != -1)
                    systemId = systemId.substring(index + 1);
                str.append(systemId);
            }
            str.append(":");
            str.append(ex.getLineNumber());
            str.append(":");
            str.append(ex.getColumnNumber());

            return str.toString();
        }
    }

}


