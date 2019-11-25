// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:11 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Logger;

import org.jdom2.Element;

/**
 * This class provides a wrapping object around a list of XMLizable objects.
 * This allows generic xml un/marshalling of a list of XMLizables.
 *
 * @author margolis@ucar.edu
 * @version 1.0
 */
public class ElementList implements XMLizable
{
  private static final Logger _log = Logger.getLogger( ElementList.class.getName() );

  public static final String XML_ELMT_NAME = "ElementList";

  private List<XMLizable> _xmlizableList = new ArrayList();

  public ElementList() {}

  public ElementList( List<XMLizable> xmlizableList )
  {
    addAll( xmlizableList );
  }

  public String getXMLElementName()
  {
    return XML_ELMT_NAME;
  }

  public void addXmlizable( XMLizable xmlizable )
  {
    _xmlizableList.add( xmlizable );
  }

  public void addAll( List<XMLizable> xmlizableList )
  {
    _xmlizableList = xmlizableList;
  }

  public boolean remove( XMLizable xmlizable )
  {
    return _xmlizableList.remove( xmlizable );
  }

  public XMLizable[] getXmlizables()
  {
    return (XMLizable[]) _xmlizableList.toArray( new XMLizable[0] );
  }

  public void initFromXML( Element element )
  throws Exception
  {
    List childElmts = element.getChildren();
    if( childElmts == null || childElmts.isEmpty() )
      throw new InvalidXMLException( "ElementList.resolveXMLObjectRefs found child elements" );

    XMLizable child = null;
    for( Iterator<Element> i = childElmts.iterator(); i.hasNext(); )
    {
      child = XMLFactory.makeObject( i.next() );
      addXmlizable( child );
    }
  }

  public Element toXML()
  {
    Element element = new Element( getXMLElementName() );
    element.setAttribute( CLASS_NAME, ElementList.class.getName() );

    Element xmlizableElmt = null;
    XMLizable[] xmlizables = getXmlizables();
    for( int i=0; i < xmlizables.length; i++ )
    {
      xmlizableElmt = xmlizables[i].toXML();
      xmlizableElmt.setAttribute( CLASS_NAME, xmlizables[i].getClass().getName() );

      element.addContent( xmlizableElmt );
    }

    return element;
  }
}


