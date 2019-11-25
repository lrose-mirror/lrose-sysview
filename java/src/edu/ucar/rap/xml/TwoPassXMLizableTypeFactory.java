// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import edu.ucar.rap.util.misc.TypeFactory;
import org.jdom2.Element;
import java.util.Map;
import java.util.List;
import java.util.Iterator;
import org.jdom2.Attribute;

/**
 * An implementation of TypeFactory that is also a TwoPassXMLizable
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public class TwoPassXMLizableTypeFactory extends TypeFactory implements TwoPassXMLizable
{
  public static final String TYPE_FACTORY_ELEM = "TypeFactory";
  public static final String TYPE_ELEM = "Type";
  public static final String TYPE_ATTR = "type";
  public static final String TYPE_CLASS_ATTR = "class";
  public static final String THREAD_SAFE_ATTR = "threadSafe";

  /** Required by TwoPassXMLizable */
  protected String _id = "";
  /** Required by TwoPassXMLizable */
  private boolean _createOnLoad = true;

  public TwoPassXMLizableTypeFactory()
  {
    super( false );
  }

  public TwoPassXMLizableTypeFactory( boolean threadSafe )
  {
    super( threadSafe );
  }

  public String getXMLElementName()
  {
    return TYPE_FACTORY_ELEM;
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
   *
   * @param rootElement
   * @param bucket
   * @throws Exception
   */
  public void resolveXMLObjectRefs( Element rootElement, Map bucket ) throws Exception
  {
    //look for Types
    List types = rootElement.getChildren( TYPE_ELEM );
    for( Iterator iter = types.iterator();iter.hasNext();)
    {
      Element typeElement = (Element)iter.next();
      //for each type, find its type name and class
      String type = TwoPassXMLUtils.getReqdAttribute( typeElement, TYPE_ATTR ).getValue();
      String className = TwoPassXMLUtils.getReqdAttribute( typeElement, TYPE_CLASS_ATTR ).getValue();
      Class theClass = Class.forName( className );
      addType( type, theClass );
    }

    //threadSafe - optional
    Attribute threadSafeAttr = rootElement.getAttribute( THREAD_SAFE_ATTR );
    if( threadSafeAttr != null )
    {
      setThreadSafe( threadSafeAttr.getBooleanValue() );
    }
  }

  public Element toXML( Map bucket )
  {
    throw new RuntimeException( "Not implemented" );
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
}


