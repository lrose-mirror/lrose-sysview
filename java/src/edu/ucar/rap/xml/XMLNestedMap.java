// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:43 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import java.util.Map;
import java.util.Iterator;
import java.util.List;

import org.jdom2.Element;
import org.jdom2.Attribute;

import edu.ucar.rap.util.misc.NestedMap;

/**
 * An XMLizable version of the NestedMap class in edu.ucar.rap.util.misc
 */
public class XMLNestedMap extends NestedMap implements XMLizable
{
  public static final String XML_ELMT_NAME = "NestedMap";

  public static final String MAP_ENTRY_ELMT = "MapEntry";
  public static final String KEY_ATTRIB = "entryKey";
  public static final String VALUE_ATTRIB = "entryValue";
  public static final String PARENT_KEY_ATTRIB = "parentKey";
  public static final String XML_NULL = "NESTED_MAP_NULL";

  public Element toXML()
  {
    return toXML( null );
  }

  protected Element toXML( String parentKey )
  {
    Element element = new Element( XML_ELMT_NAME );

    Map.Entry a = null;
    for( Iterator i = entrySet().iterator(); i.hasNext(); )
    {
      a = (Map.Entry) i.next();

      Element mapEntryElmt = new Element( MAP_ENTRY_ELMT );
      mapEntryElmt.setAttribute( KEY_ATTRIB, String.valueOf( a.getKey() ) );

      String valueStr = ( a.getValue() != null ) ? String.valueOf( a.getValue() ) : XML_NULL;
      mapEntryElmt.setAttribute( VALUE_ATTRIB, valueStr );

      element.addContent( mapEntryElmt );
    }

    if( parentKey != null )
      element.setAttribute( PARENT_KEY_ATTRIB, parentKey );

    if( !_keys2ChildMaps.isEmpty() )
    {
      for( Iterator i = _keys2ChildMaps.entrySet().iterator(); i.hasNext(); )
      {
        a = (Map.Entry) i.next();

        parentKey = (String) a.getKey();
        XMLNestedMap childMap = (XMLNestedMap) a.getValue();

        element.addContent( childMap.toXML(parentKey) );
      }
    }

    return element;
  }

  public void initFromXML( Element element ) throws Exception
  {
    List mapEntryElmts = element.getChildren( MAP_ENTRY_ELMT );
    for( Iterator i = mapEntryElmts.iterator(); i.hasNext(); )
    {
      Element entryElmt = (Element) i.next();

      String key = entryElmt.getAttributeValue( KEY_ATTRIB );
      String value = entryElmt.getAttributeValue( VALUE_ATTRIB );
      if( value.equals(XML_NULL) )
        value = null;

      put( key, value );
    }

    List childMapElmts = element.getChildren( XML_ELMT_NAME );
    for( Iterator i = childMapElmts.iterator(); i.hasNext(); )
    {
      Element childMapElmt = (Element) i.next();
      Attribute parentKeyAttrib = childMapElmt.getAttribute( PARENT_KEY_ATTRIB );

      XMLNestedMap childMap = new XMLNestedMap();
      childMap.initFromXML( childMapElmt );

      addChildMap( parentKeyAttrib.getValue(), childMap );
    }
  }
}


