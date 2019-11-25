// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.jdom2.*;
import org.jdom2.input.SAXBuilder;

/**
 * XML utilities for JDOM.  These are not specific to XMLizable or any other
 * particular XML style, but only to using JDOM XML in general.
 *
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public class JDOMUtils
{
  /**
   * Remove all characters that will cause XML encoding problems from the given String.  JDOM throws an
   * IllegalDataException when it runs into these characters (such as in Element.setText()) and as such it is useful to
   * be able to strip them out first.
   *
   * This will remove characters like 0x0 (NULL) from the String.
   *
   * @param str
   * @return
   */
  public static String stripNonXMLCharacters( String str){
    final StringBuilder content = new StringBuilder();

    /* from JDOM library, WITHOUT any of the high/low surrogate logic */
    int i = 0;
    for (int len = str.length(); i < len; ++i)
    {
      final char ch = str.charAt(i);
      if (!(Verifier.isXMLCharacter(ch)))
      {
        continue;
      }
      content.append(ch);
    }
    return content.toString();
  }

  /**
   * Utility Method called to check that the parent has one or more children
   * of the type childElementName.
   * Ensures that the parent element has ONE OR MORE child elements with the
   * childElementName, and returns the list of children Elements.  If not,
   * an InvalidXMLException is thrown.
   * @throws InvalidXMLException
   */
  public static List getReqdChildrenElements( Element parent, String childrenElementName )
      throws InvalidXMLException
  {
    List elems = parent.getChildren( childrenElementName );
    if( elems.size() == 0 )
    {
      throw new InvalidXMLException( "The Element " + parent.getName() +
        " requires one or more child elements of type " +
        childrenElementName + "." );
    }

    return elems;
  }

  /**
   * Utility Method called to check that the parent has a child
   * of the type childElementName.
   * Ensures that the parent element has ONE OR MORE child elements with the
   * childElementName, and returns the list of children Elements.  If not,
   * an InvalidXMLException is thrown.
   * @throws InvalidXMLException
   */
  public static Element getReqdChildElement( Element parent, String childElementName )
      throws InvalidXMLException
  {
    Element child = parent.getChild( childElementName );
    if( child == null )
      throw new InvalidXMLException( "The Element " + parent.getName() +
                                     " requires one child element of type " +
                                     childElementName + "." );
    return child;
  }

  /**
   * Finds and returns the first Element with the given name and optional namespace, which is a
   * child of the given parent. This method recurses as deeply as necessary, but looks all the way
   * down a branch of nested Elements first. Searching ceases once the first match is found.
   *
   * @param parent
   * @param name
   * @param namespace
   * @return
   */
  public static Element getDeepChildElement( Element parent, String name, Namespace namespace ) {
    /** Iterator itr = (parent.getChildren()).iterator();
   while(itr.hasNext()) {
     Element oneLevelDeep = (Element)itr.next();
     List twoLevelsDeep = oneLevelDeep.getChildren();
     // Do something with these children
   } */

    @SuppressWarnings( "unchecked" )
    List<Element> children = (List<Element>)( parent.getChildren() );

    // First see if there is a match in the direct children
    Element match = null;
    for( Element child: children ) {
      if( child.getName().equals( name ) && ( namespace == null || child.getNamespace().equals( namespace ) ) ) {
        return child;
      } else {
        match = getDeepChildElement( child, name, namespace );
        if( match != null ) {
          return match;
        }
      }
    }
    return null;
    // Then recurse through
  }

  /**
   * Utility Method called to check that the parent has a mandatory non-null
   * attribute of the type attributeName.  Returns the nonnull Attribute else
   * throws InvalidXMLException.
   * @throws InvalidXMLException
   */
  public static Attribute getReqdAttribute( Element parent, String attributeName )
      throws InvalidXMLException
  {
    Attribute child = parent.getAttribute( attributeName );
    if( child == null )
      throw new InvalidXMLException( "The Element " + parent.getName() +
        " requires an attribute named '" + attributeName + "'." );
    return child;
  }

  public static Element loadElementFromFile( String fileName )
      throws Exception
  {
    InputStream is = new BufferedInputStream(
        JDOMUtils.class.getClassLoader().getResourceAsStream( fileName ) );
    SAXBuilder builder= new SAXBuilder( false );
    Document doc = builder.build( is );
    is.close();
    return doc.getRootElement();
  }

  /**
   * Create and return a JDOM element from the given text
   * @param xml
   * @return
   */
  public static Element buildRootElement( String xml )
      throws JDOMException, IOException
  {
    Reader reader = new BufferedReader( new StringReader( xml ) );
    SAXBuilder builder= new SAXBuilder( false );
    Document doc = builder.build( reader );
    reader.close();
    return doc.getRootElement();
  }

  /**
   * Create and return a JDOM element from the given an input stream
   * @param inputStream
   * @return
   */
  public static Element buildRootElement( InputStream inputStream )
      throws JDOMException, IOException
  {
    Reader reader = new BufferedReader( new InputStreamReader( inputStream ) );
    SAXBuilder builder= new SAXBuilder( false );
    Document doc = builder.build( reader );
    reader.close();
    return doc.getRootElement();
  }

  /**
   * Get all children of the given element, including children of children and so on.
   * @param element
   * @return
   */
  public static List<Element> getDeepChildren( Element element )
  {
    List<Element> allChildren = new ArrayList<Element>( element.getChildren() );

    for( Element child : (List<Element>)element.getChildren() )
    {
      allChildren.addAll( getDeepChildren( child ) );
    }
    return allChildren;
  }
}
