// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:12 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import org.jdom2.*;
import java.util.*;
import java.util.logging.Logger;

/**
 */
public abstract class TwoPassXMLizableImpl implements TwoPassXMLizable
{
  private static final Logger _log = Logger.getLogger( TwoPassXMLizableImpl.class.getName() );

  protected String _id = "";
  private boolean _createOnLoad = true;

  public TwoPassXMLizableImpl() {}

  /**
   * Clone ctor
   * This does NOT clone the ID_ATTRIBUTE
   *
   * @param other TwoPassXMLizableImpl
   */
  public TwoPassXMLizableImpl( TwoPassXMLizableImpl other )
  {
    this();

    setCreateOnLoad( other.canCreateOnLoad() );
  }

  public boolean canCreateOnLoad()
  {
    return _createOnLoad;
  }

  public void setCreateOnLoad( boolean createOnLoad )
  {
    _createOnLoad = createOnLoad;
  }

  public String getId()
  {
    return _id;
  }

  public void setId( String id )
  {
    if( id == null )
      _id = "";
    else
      _id = id;
  }

  /**
   * Sets the id attribute, and adds this to the bucket with the id as the key.
   * NOTE:   ALL TwoPassXMLizable child Elements are instantiated and their
   * initFromXML()s are called!!!
   * @param bucket the map of String id to TwoPassXMLizable.  Every TwoPassXMLizable
   * should add itself to the given map, so make sure you call super.initFromXML.
   * Override this to parse your own xml.
   */
  public void initFromXML( Element element, Map bucket )
      throws Exception
  {
    // Set the id for this object and add it to the bucket
    TwoPassXMLUtils.doIdInitializationForMe( this, element, bucket );

    TwoPassXMLUtils.initChildObjects( element, bucket );
  }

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
  public abstract String getXMLElementName();

  /** The xml second pass method, that allows all child TwoPassXMLizable's to resolve
   *  any object references they may need (eg: a ColorScale for a View, or a
   *  data layer for container).  This resolve method resolves ALL TwoPassXMLizable
   *  children.  Therefore all overrides should call super.resolveXMLObjectsRefs
   *  first, and THEN do your own resolving.  This ensures that children get
   *  resolved prior to parents.
   *  Should be called after initFromXML by the JadeXMLFactory.
   *
   * @param bucket is a map of String id to TwoPassXMLizable.  Every TwoPassXMLizable
   * should add itself to the given map.
   */
  public void resolveXMLObjectRefs( Element rootElement, Map bucket )
      throws Exception
  {
    if( TwoPassXMLUtils.isXMLDebuggingEnabled() ){
      _log.info( getId()+": resolveXMLObjectRefs()" );
    }
    TwoPassXMLUtils.resolveXMLObjectRefs( rootElement, bucket );
  }

  /** Returns an XML Element in the form of:
   *
   * <pre>
   *
   * &lt;ElementName
   *   className = "className"
   *   id = "id"
   *   /ElementName&gt;
   *
   * </pre>
   *
   * The method getXMLElementName() is used for the ElementName.  The fully
   * qualified class name is used for className.  The result of calling getId()
   * is used for id.
   * @return XML Element representing this TwoPassXMLizable
   *
   * @see #getXMLElementName
   * @see #getId()
   */
  public Element toXML( Map bucket )
  {
    return TwoPassXMLUtils.toXML( this, getXMLElementName(), getClass().getName(), getId(), bucket );
  }
}


