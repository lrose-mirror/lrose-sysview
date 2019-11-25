// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:5 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.xml;

import java.net.*;
import java.util.*;
import java.util.logging.Logger;

import edu.ucar.rap.util.unit.*;
import org.jdom2.*;
import org.jdom2.input.SAXBuilder;

/**
 * Enables reading of xml file containing unit definitions. Use this class as follows:
 * <pre>

    UnitsXmlReader reader = new UnitsXmlReader( xmlFileUrl );
    while( reader.hasNext() )
    {
      String elmtName = reader.getElementName();
      Map attributes = reader.getAttributes();
      reader.next();
    }

 * </pre>
 * Returned element and attribute names can be parsed using the public static final Strings in UnitsXmlReader
 * which specify expected element and attribute names.  For example:
 * <pre>

        // Is this element a UNIT_ELMT?
        if( elmtName.equals(UnitsXmlReader.UNIT_ELMT) ) ...

        // Get the value of the SYMBOL attribute for this element
        (String) attributes.get(UnitsXmlReader.SYMBOL_ATTR) ...

 * </pre>
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class UnitsXmlReader
{
  private static final Logger _log = Logger.getLogger(UnitsXmlReader.class.getName());

  public static final String ALTERNATE_SYMBOL_ELMT = "AlternateSymbol";
  public static final String ASSOCIATED_CATEGORY_ELMT = "AssociatedCategory";
  public static final String AU_ELMT = "AtomicUnit";
  public static final String UNIT_ELMT = "Unit";
  public static final String UNIT_CATEG_ELMT = "UnitCategory";

  public static final String NAME_ATTR = "name";
  public static final String SYMBOL_ATTR = "symbol";
  public static final String TYPE_ATTR = "type";
  public static final String DEF_ATTR = "definition";
  public static final String CONVERSION_CLASS_ATTR = "conversionClassName";
  public static final String SCOPE_ATTR = "scope";

  /**
   * Names of target element nodes (e.g. - "AtomicUnit", "Unit", etc.)
   */
  private static Set _targetElmtNames = new HashSet();
  static
  {
    _targetElmtNames.add( AU_ELMT );
    _targetElmtNames.add( UNIT_ELMT );
    _targetElmtNames.add( UNIT_CATEG_ELMT );
  }

  /**
   * Current Element being read
   */
  private Element _currentElmt;

  /**
   * Attributes of current Node being read
   */
  private Map _currAttributes = new HashMap();

  /**
   * Does this UnitsXmlReader have more data to read?
   */
  private boolean _hasNext = true;

  /**
   * URL of xml file
   */
  private URL _fileURL;

  /**
   * Construct a UnitsXmlReader to read the submitted xml file
   * @param fileURL URL
   * @throws Exception
   */
  public UnitsXmlReader( URL fileURL )
  throws Exception
  {
    _fileURL = fileURL;

    SAXBuilder builder = new SAXBuilder(false);
//    builder.setErrorHandler(new SAXErrorHandler());
    Document doc = builder.build(_fileURL);
    Element rootElement = doc.getRootElement();

    readElement( rootElement );
  }


  /**
   * Get the children of the current node being read
   * which have the submitted element name.
   *
   * @param childElmtName
   * @return List of child elements with submitted name
   */
  public List<Element> getElementChildren( String childElmtName )
  {
    return (null != _currentElmt) ? _currentElmt.getChildren( childElmtName ) : null;
  }
  /**
   * Get the name of the current node being read
   *
   * @return current node name
   */
  public String getElementName()
  {
    return (null != _currentElmt) ? _currentElmt.getName() : null;
  }

  /**
   * Return attributes of current node being read
   *
   * @return Map: key=attribute name; value=attribute value
   */
  public Map getAttributes()
  {
    return _currAttributes;
  }

  /**
   * Are there more nodes to read?
   *
   * @return hasNext
   */
  public boolean hasNext()
  {
    return _hasNext;
  }

  /**
   * Read the next target Element following the current Element.
   * Target elements are AtomicUnit, Unit, etc.
   */
  public void next()
  throws Exception
  {
    readNextElement( _currentElmt );
  }


  /********************** PRIVATE METHODS **********************/

  private void readElement( Element elmt )
  throws Exception
  {
    // We have reached the end of the tree!
    if( null == elmt )
    {
      _hasNext = false;
      return;
    }

    // Element is a target Element (an AtomicUnit, a Unit, etc.)
    if( isTargetElement(elmt) )
    {
      // Set this element as the current node being parsed
      setCurrentElement( elmt );
    }

    // Element is a not a target Element
    else
    {
      readNextElement(elmt);
    }
  }

  private void readNextElement( Element elmt )
  throws Exception
  {
    readElement( getNext(elmt) );
  }

  // Get the next Element in the tree - a child of the submitted Element, or a sibling, or a parent's sibling...
  private Element getNext( Element elmt )
  {
    // Return child of submitted element
    List children = elmt.getChildren();
    if( children.size() > 0 )
    {
      return (Element) children.get(0);
    }

    return getNextPeer( elmt );
  }

  private boolean isTargetElement( Element elmt )
  {
    return _targetElmtNames.contains( elmt.getName() );
  }

  private void setCurrentElement( Element elmt )
  {
    _currentElmt = elmt;
    _currAttributes.clear();

    if( null == _currentElmt ) return;

    // Cache Element attributes in Map
    Attribute thisAttr = null;
    List attributes = _currentElmt.getAttributes();
    for( Iterator j = attributes.iterator(); j.hasNext(); )
    {
      thisAttr = (Attribute) j.next();
      _currAttributes.put( thisAttr.getName(), thisAttr.getValue() );
    }
  }

  /**
   * The org.jdom2 package does not provide a direct means to get sibling elements - to walk the tree sideways.
   * This method will walk the tree sideways and upwards, looking for the next (non-child) element in the tree.
   * @param elmt in an xml tree
   * @return next sibling of submitted element; or if submitted element has no sibling, parent's sibling; or if
   * parent has no sibling, parent's parent's sibling; and so on; or if we have reached the end of the tree, NULL.
   */
  private Element getNextPeer( Element elmt )
  {
    Element peer = null;

    Element parent = elmt.getParentElement();

    if( null != parent )
    {
      List children = parent.getChildren();
      int index = children.indexOf( elmt );

      // Return the sibling following the submitted Element...
      if( children.size() > (index+1) )
      {
        peer = (Element) children.get( index+1 );
      }

      // Submitted Element is the last child in the List; try the parent's nextPeer
      else
      {
        peer = getNextPeer( parent );
      }
    }

    return peer;
  }

  // --------------- Units File Loading - Initializes the given UnitManager ---------------------

  /**
   * Reads units configuration and initializes the given UnitManager.
   *
   * @param manager      the UnitManager to initialize with the contents of that URL
   * @throws Exception may be passed through from the UnitsXmlReader
   */
  public void readUnits( UnitManager manager )
      throws Exception {

    // Loop through xml elements defining (Atomic)Unit(Category)s
    while( hasNext() ) {
      String elmtName = getElementName();
      Map attributes = getAttributes();

      try {
        // Create and add Unit
        if( elmtName.equals( UnitsXmlReader.UNIT_ELMT ) ) {
          Map<String,String> assocCategorySymbolsAndScopes = new HashMap<String,String>();
          for( Element assocCategElmt: getElementChildren( UnitsXmlReader.ASSOCIATED_CATEGORY_ELMT ) ) {
            String categorySymbol = assocCategElmt.getValue().trim();
            String scope = assocCategElmt.getAttributeValue(UnitsXmlReader.SCOPE_ATTR);
            assocCategorySymbolsAndScopes.put(categorySymbol, scope);
          }
          List<String> alternateSymbols = new ArrayList<String>();
          for( Element altSymbolElmt: getElementChildren( UnitsXmlReader.ALTERNATE_SYMBOL_ELMT ) ) {
            alternateSymbols.add( altSymbolElmt.getValue().trim() );
          }
          Unit.createUnit((String) attributes.get(UnitsXmlReader.NAME_ATTR),
                  (String) attributes.get(UnitsXmlReader.SYMBOL_ATTR),
                  (String) attributes.get(UnitsXmlReader.DEF_ATTR),
                  (String) attributes.get(UnitsXmlReader.CONVERSION_CLASS_ATTR),
                  alternateSymbols,
                  assocCategorySymbolsAndScopes,
                  manager
          );
        }

              // Create and add AtomicUnit
        else if( elmtName.equals( UnitsXmlReader.AU_ELMT ) ) {
                manager.addAtomicUnit( new AtomicUnit(
                                ( String ) attributes.get( UnitsXmlReader.SYMBOL_ATTR ),
                                ( String ) attributes.get( UnitsXmlReader.NAME_ATTR ),
                                new AtomicUnitType( ( String ) attributes.get( UnitsXmlReader.TYPE_ATTR ) )
                        )
                );
              }

              // Create and add UnitCategory
              else if( elmtName.equals( UnitsXmlReader.UNIT_CATEG_ELMT ) ) {
                UnitCategory.createUnitCategory( ( String ) attributes.get( UnitsXmlReader.NAME_ATTR ),
                        ( String ) attributes.get( UnitsXmlReader.SYMBOL_ATTR ),
                        ( String ) attributes.get( UnitsXmlReader.DEF_ATTR ),
                        manager
                );
              }

        // Assign a Conversion class to all Units of a given UnitCategory
      }
      catch( Exception e ) {
        _log.warning(
            "UnitManager.loadUnitsFromXml: Unit '" + elmtName + "' could not be loaded: " + e );
      }

      // Go to the next xml element
      next();
    }
  }
}


