// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:46 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import org.jdom2.Element;

import java.util.Map;

/**
 * The "first pass" refers to the initFromXML method, defined in XMLizable, which
 * initializes objecst from xml elements.  The "second pass" refers to the resolveXMLObjectRefs
 * method, defined herein, which resolves associations among initialized objects.
 *
 *  @author margolis@ucar.edu
 */
public interface TwoPassXMLizable
{
  public final static String CLASS_NAME_ATTRIBUTE = XMLizable.CLASS_NAME;

  // Flag indicating whether this XMLizable should be created from xml.
  public final static String CREATE_ON_LOAD_ATTRIBUTE = "createOnLoad";

  /**
   * The name of the "id" attribute. An object's id is used
   * as the key in the object Map (see initFromXML method).
   */
  public final static String ID_ATTRIBUTE = "id";


  public boolean canCreateOnLoad();
  public void setCreateOnLoad( boolean createOnLoad );

  public String getId();
  public void setId( String id );

  /**
   * Return the XML element name for the particular class. The name will be used
   * as the element name in the Element that is returned from toXML().  Consider
   * making this method final for some subclasses.  For example, DataLayer would
   * probably want this to be final, so that the Element name is always "DataLayer",
   * though the class name might be "MdvDataLayer".
   *
   * @return the XML element name for this class.
   * @see #toXML
   */
  public String getXMLElementName();

  /** Should be called right after the default constructor to initialize the
   *  JadeXMLizable.  Each JadeXMlizable should add themselves to the bucket
   *  in their initFromXML method, with the id as the key, and themselves
   *  as the value.
   * @param bucket is a map of String id to JadeXMLizable.  Every JadeXMLizable
   * should add itself to the given map with id as the key.
   */
  public void initFromXML( Element element, Map bucket ) throws Exception;

  /**
   * Resolves associations between this object and objects initialized from xml elements.
   * The submitted Map contains the objects created from xml, and this method refers to
   * objects in this Map to create and verify object assocations.  This method should be
   * called after initFromXML.
   *
   * @param element : root element representing this TwoPassXMLizable object
   * @param bucket : Map associating object IDs with objects initialized from xml
   * @throws Exception
   */
  public void resolveXMLObjectRefs( Element element, Map bucket ) throws Exception;

  /**
   * Converts this object to its xml representation, and
   * returns the Element containing that xml representation.
   *
   * @return Element : xl representation of this object
   */
  public Element toXML( Map bucket );
}


