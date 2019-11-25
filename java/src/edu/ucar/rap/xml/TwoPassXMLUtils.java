// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:6 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import edu.ucar.rap.util.log.LoggerUtils;
import edu.ucar.rap.util.log.RapLogLevel;
import edu.ucar.rap.util.misc.UniqueIDGenerator;
import org.jdom2.Attribute;
import org.jdom2.Element;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 */
public class TwoPassXMLUtils
{
  private static final Logger _log = Logger.getLogger(TwoPassXMLUtils.class.getName());
  private static final String ID_WILDCARD = "*";
  public static final String COLOR_ELEMENT = "Color";
  public static final String COLOR_RED_ATTRIBUTE = "red";
  public static final String COLOR_BLUE_ATTRIBUTE = "blue";
  public static final String COLOR_GREEN_ATTRIBUTE = "green";
  public static final String COLOR_ALPHA_ATTRIBUTE = "alpha";
  public static final String FONT_NAME_ATTRIBUTE = "name";
  public static final String FONT_STYLE_ATTRIBUTE = "style";
  public static final String FONT_SIZE_ATTRIBUTE = "size";
  //For Texture elements in the XML config file
  public static final String TEXTURE_ELEMENT = "Texture";
  public static final String TEXTURE_ROW_ELEMENT = "Row";
  public static final String TEXTURE_COLOR_ELEMENT = "Color";
  private static boolean _xmlDebuggingEnabled = false;

  /**
   * Set of ids representing objects which have been XMLized
   */
  private static Set _xmlizedIdSet = new HashSet();

  /**
   * Clear the set of object ids that have been XMLized
   */
  public static void clearXMLizedIdSet()
  {
    _xmlizedIdSet.clear();
  }

  /**
   * Remove an id from the set of object ids that have been XMLized
   *
   * @param id String
   * @return boolean
   */
  public static boolean removeFromXMLizedSet( String id )
  {
    return _xmlizedIdSet.remove( id );
  }

  /**
   * Is the submitted TwoPassXMLizable id in the set of object ids that have been XMLized?
   *
   * @param id of TwoPassXMLizable object which may be in set of XMLized-object ids
   * @return true if id is in set, false otherwise
   */
  public static boolean isXMLized(String id)
  {
    return _xmlizedIdSet.contains(id.trim());
  }

  /**
   * If the elemWithIdAttr has an id attribute, then that id is set on the given
   * xmlIzable.  If the id has a * (wildcard) then a unique value is obtained
   * for the wildcard, and replaced within the id.  This new id is then set on the
   * xmlIzable.  Also, the xmlIzable is placed in the jamsBucket using the id
   * as the key.  Lastly, if a JAM_ID is found in the jamsBucket, it is set on
   * the xmlIzable.
   * @param xmlIzable whose id will be set, who will be placed in the jamsBucket, and whose
   * JAMId will be set if appropriate.
   * @param elemWithIdAttr the XML Element that has the xmlIzable's id attribute.
   * @param jamsBucket the bucket of TwoPassXMLizables from the JAM
   * @return true if object was added to bucket, false otherwise
   */
  public static boolean doIdInitializationForMe(TwoPassXMLizable xmlIzable, Element elemWithIdAttr, Map jamsBucket) throws InvalidXMLException
  {
    if (xmlIzable == null || elemWithIdAttr == null || jamsBucket == null)
      return false;

    // Get the id attribute
    Attribute idAttribute = TwoPassXMLUtils.getReqdAttribute(elemWithIdAttr, TwoPassXMLizable.ID_ATTRIBUTE);
    String id = idAttribute.getValue();

    // Look for a wildcard ONLY if we should create on load
    int wildcardIndex = id.indexOf(ID_WILDCARD);
    if ( xmlIzable.canCreateOnLoad() &&
         wildcardIndex != -1)
    {
      UniqueIDGenerator idGenerator = new UniqueIDGenerator();
      String newId = "";

      while (verifyNonNullUniqueId(newId, jamsBucket) != true)
      {
        // If the * is the only character, then the new id **is** the generated id.
        if (id.length() == 1)
        {
          newId = idGenerator.getNextUniqueId(jamsBucket);
        }
        // If the * is the first char, insert the randomness at the beginning
        else if (wildcardIndex == 0)
        {
          newId = idGenerator.getNextId() + id.substring(1);
        }
        // * is the last char.
        else if (wildcardIndex == (id.length() - 1))
        {
          newId = id.substring(0, wildcardIndex) + idGenerator.getNextId();
        }
        // * is in the middle somewhere
        else
        {
          newId = id.substring(0, wildcardIndex) + idGenerator.getNextId() +
              id.substring(wildcardIndex + 1);
        }
      }

      // We found a good new id, one that is uniqueish so far in the jam
      id = newId;

      // and set the id, so in the future we can resolveXMLObjectRefs
      idAttribute.setValue(id);
    }
    else
    {
      TwoPassXMLUtils.verifyNonNullUniqueId(idAttribute, jamsBucket, elemWithIdAttr);
    }

    // Set the xmlIzable's id
    xmlIzable.setId(id);
    jamsBucket.put(xmlIzable.getId(), xmlIzable);

    return true;
  }

  /**
   * Instantiates all "TwoPassXMLizable Elements" under the given rootElement, and does
   * so recursively to the bottom of the tree.  Each one will have its initFromXML
   * method called after it is instantiated with a default constructor.  Each
   * TwoPassXMLizable created will have its unique id verified, and is added to
   * the given bucket with its ID as the key.  Elements that are NOT
   * TwoPassXMLizable (or really, those without a id and className attribute), or
   * Elements that have a TwoPassXMLizable.CREATE_ON_LOAD_ATTRIBUTE flagged
   * as false do NOT get instantiated.
   * @param rootElement
   * @param bucket
   * @throws Exception
   */
  public static void initChildObjects(Element rootElement, Map bucket) throws Exception
  {
    Element thisChild = null;
    Attribute childIdAttribute = null;
    Attribute childCreateOnLoadAttribute = null;

    List children = rootElement.getChildren();
    for (Iterator i = children.iterator(); i.hasNext(); )
    {
      thisChild = (Element) i.next();
      childIdAttribute = thisChild.getAttribute(TwoPassXMLizable.ID_ATTRIBUTE);
      childCreateOnLoadAttribute = thisChild.getAttribute(TwoPassXMLizable.CREATE_ON_LOAD_ATTRIBUTE);
      boolean createOnLoad = ( null == childCreateOnLoadAttribute ) || childCreateOnLoadAttribute.getBooleanValue();

      // If this child element has an id...
      if( null != childIdAttribute )
      {
        TwoPassXMLizable xmlIzable = null;
        try
        {
          // Attempt to retrieve object from bucket
          xmlIzable = (TwoPassXMLizable) bucket.get(childIdAttribute.getValue() );

          // If there is not already an entry for this id in the bucket, create the object
          if ( null == xmlIzable )
            xmlIzable = TwoPassXMLUtils.makeTwoPassXMLizable(thisChild, bucket, TwoPassXMLizable.class);

          // If there IS an entry for this id, then we have duplicate ids.
          // Call verify() so it will throw the correct Exception for us
          else if( null != xmlIzable && createOnLoad )
            TwoPassXMLUtils.verifyNonNullUniqueId( childIdAttribute, bucket, thisChild );
        }
        // Log exception
        catch (Exception e)
        {
          LoggerUtils.logStackTrace( _log, e );
          _log.log(RapLogLevel.DVLPR_WARNING, "Could not make object from " + thisChild.getName() + " element with id " + childIdAttribute.getValue());
          continue;
        }

        // Element was not xmlized (e.g. it might be flagged with CREATE_ON_LOAD_ATTRIBUTE=false).
        if( null == xmlIzable )
          continue;
      }
      //this is an Element without an id, init its children because when the
      //Elements with ids have makeObject called on them they build their children,
      //and we want to find ALL children regardless of whether or not this Element
      //has an id
      else
      {
        initChildObjects( thisChild, bucket );
      }
    }
  }

  /**
   * Assigns an actual value to all wildcard-containing Attributes of Elements
   * below, and including, the given Element. All wildcard characters are
   * replaced with the same random string. This method guarantees that the random
   * string chosen will not result in an id attribute having the same value as
   * an object in the given JAM. This method does not protect against two elements
   * in the given tree having the same wildcard expression, which will result in
   * the same replacement value.
   * @param rootElement  the Element root of a tree in which to replace wildcard values
   * @param jamBucket    the JAM bucket in which to check for id value conflicts, non-null
   */
  public static void unWildcardify(Element rootElement, Map jamBucket)
  {
    // Start by building up a list of references to wildcarded attributes
    List wildAttrs = new LinkedList();
    List replacementValues = new LinkedList();

    getWildcardedAttrs(rootElement, wildAttrs);

    // Test unique replacements to the wildcard for JAM id name conflicts
    UniqueIDGenerator idGenerator = new UniqueIDGenerator();
    Matcher matcher = Pattern.compile("\\*", Pattern.CANON_EQ).matcher("testString");

    // Loop until we find a replacement string which doesn't conflict with anyone
    REPLACEMENT_TEST_LOOP:while (true)
    {
      // Start with a clean list of replacement values and a new replacement string
      replacementValues.clear();
      String replacementString = idGenerator.getNextId();

      // Try the replacementString on every wildcard-containing attribute
      for (Iterator iter = wildAttrs.iterator(); iter.hasNext(); )
      {
        Attribute attr = (Attribute) iter.next();

        // See if a child has already "implemented" the id represented by this wildcard attribute
        String replacementValue = matcher.reset(attr.getValue()).replaceAll(replacementString);

        // Check for a conflict of the type:
        // - This attribute is an "id" and its value is already in use
        //   by another object in the JAM bucket
        // Note: The case where this attribute is an "id" and its value is
        // the same as another wildcarded "id" is a configuration error. That case
        // should not be handled here. It will be caught later, when the second
        // object is added to the JAM with an "id" which already exists.
        if (attr.getName().equals( TwoPassXMLizable.ID_ATTRIBUTE )
            && jamBucket.get(replacementValue) != null)
        {
          continue REPLACEMENT_TEST_LOOP;
        }
        else
        {
          replacementValues.add(replacementValue);
        }
      }

      // If all attributes successfully passed the test, exit the loop
      break REPLACEMENT_TEST_LOOP;
    }

    // Assign the new values to all attributes
    Iterator attrIter = wildAttrs.iterator();
    Iterator replacementValueIter = replacementValues.iterator();
    while (attrIter.hasNext() && replacementValueIter.hasNext())
    {
      ( (Attribute) attrIter.next()).setValue( (String) replacementValueIter.next());
    }
  }

  /**
   * Convenience method for recursively compiling a list of attributes which
   * contain a wildcard character. Adds the given Element's wildcarded attributes
   * to the given list and recursively calls this method on the given Element's
   * children.
   * @param elem      the Element at which to start looking for wildcarded attrs
   * @param attrList  a List to which to append any Attributes who's values contain
   *                  the wildcard character
   * @see ID_WILDCARD
   */
  protected static void getWildcardedAttrs(Element elem, List attrList)
  {
    // Check this element's attributes
    for (Iterator iter = elem.getAttributes().iterator(); iter.hasNext(); )
    {
      Attribute attr = (Attribute) (iter.next());
      if (attr.getValue().indexOf(ID_WILDCARD) != -1)
      {
        attrList.add(attr);
      }
    }
    // and check its children
    for (Iterator iter = elem.getChildren().iterator(); iter.hasNext(); )
    {
      getWildcardedAttrs( (Element) iter.next(), attrList);
    }
  }

  protected static String findMatchingChildId(String wildCardId, Set childElementIds)
  {
    String thisId = null;

    int wildcardIndex = wildCardId.indexOf( ID_WILDCARD );
    String wildCardPrefix = "";
    try
    {
      wildCardPrefix = wildCardId.substring( 0, wildcardIndex );
    }
    catch( IndexOutOfBoundsException a ) {}

    String wildCardSuffix = "";
    try
    {
      wildCardSuffix = wildCardId.substring( wildcardIndex + 1 );
    }
    catch( IndexOutOfBoundsException a ) {}

    // Loop through child element ids
    boolean matches = false;
    for( Iterator i = childElementIds.iterator(); i.hasNext(); )
    {
      thisId = (String) i.next();

      if( wildCardPrefix.length() > 0 )
      {
        if( thisId.indexOf(wildCardPrefix) == 0 )
          matches = true;
        else
          matches = false;
      }

      if( wildCardSuffix.length() > 0 )
      {
        if( thisId.substring( thisId.length() - wildCardSuffix.length() ).equals(wildCardSuffix) )
          matches = true;
        else
          matches = false;
      }

      if( matches ) return thisId;
    }

    return null;
  }

  /** The xml second pass method, that allows all TwoPassXMLizable's to resolve
   *  any object references they may need (eg: a ColorScale for a View, or a
   *  data layer for container).  Recurses thru all child elements/XMLizables
   *  and lets them resolve first.  Should be called after initFromXML.
   * @param bucket is a map of String id to TwoPassXMLizable.  Every TwoPassXMLizable
   * should add itself to the given map.
   */
  public static void resolveXMLObjectRefs( Element rootElement, Map bucket )
      throws Exception
  {
    // Let all of our TwoPassXMLizable child Elements resolve first.
    List children = rootElement.getChildren();
    Iterator childIter = children.iterator();
    while( childIter.hasNext() )
    {
      Element childElement = (Element) childIter.next();
      Attribute childIdAttr = childElement.getAttribute( TwoPassXMLizable.ID_ATTRIBUTE );
      Attribute childClassAttr = childElement.getAttribute( TwoPassXMLizable.CLASS_NAME_ATTRIBUTE );
      Attribute childCreateOnLoadAttr = childElement.getAttribute( TwoPassXMLizable.CREATE_ON_LOAD_ATTRIBUTE );

      // If the child does not have an id AND a classname, lets assume it's not TwoPassXMLizable
      // and therefore does not need to resolve.
      if( childIdAttr == null || childClassAttr == null )
      {
        resolveXMLObjectRefs(childElement, bucket);
        continue;
      }

      // If the child specifies 'createOnLoad = false', then don't resolve it OR it's children.
      else if( null != childCreateOnLoadAttr && !childCreateOnLoadAttr.getBooleanValue() )
      {
        continue;
      }

      TwoPassXMLizable xmlizable = (TwoPassXMLizable) bucket.get( childIdAttr.getValue() );
      if( xmlizable == null )
      {
        _log.log( RapLogLevel.DVLPR_WARNING,  "TwoPassXMLUtils.resolveXMLObjectRefs() found an element in " +
                   "the XML tree that has not been put into the master bucket " +
                   "of all TwoPassXMLizable's.  Cannot do second pass on this element: " +
                   childElement );
        continue;
      }

      xmlizable.resolveXMLObjectRefs( childElement, bucket );
    }
  }

  /** Utility Method called to check that the parent has one or more children
   *  of the type childElementName.
   *  Ensures that the parent element has ONE OR MORE child elements with the
   *  childElementName, and returns the list of children Elements.  If not,
   *  an InvalidXMLException is thrown.
   * @throws InvalidXMLException
   */
  public static List getReqdChildrenElements( Element parent, String childrenElementName )
      throws InvalidXMLException
  {
    List elems = parent.getChildren( childrenElementName );
    if( elems.size() == 0 )
    {
      elems = parent.getChildren( childrenElementName, parent.getNamespace() );
      if( elems.size() == 0 ) {
        throw new InvalidXMLException("The Element " + parent.getName() + " whose id = " +
                parent.getAttribute(TwoPassXMLizable.ID_ATTRIBUTE) +
                "requires one or more child elements of type " +
                childrenElementName + ".");
      }
    }

    return elems;
  }

  /** Utility Method called to check that the parent has a child
   *  of the type childElementName.
   *  Ensures that the parent element has ONE OR MORE child elements with the
   *  childElementName, and returns the list of children Elements.  If not,
   *  an InvalidXMLException is thrown.
   * @throws InvalidXMLException
   */
  public static Element getReqdChildElement( Element parent, String childElementName )
      throws InvalidXMLException {
    Element child = parent.getChild(childElementName);
    if (child == null)
      child = parent.getChild(childElementName, parent.getNamespace());
    if (child == null) {
      throw new InvalidXMLException("The Element " + parent.getName() + " whose id = " +
              parent.getAttribute(TwoPassXMLizable.ID_ATTRIBUTE) +
              " requires one child element of type " +
              childElementName + ".");
    }
    return child;
  }

  /** Utility Method called to check that the parent has a mandatory non-null
   *  attribute of the type attributeName.  Returns the nonnull Attribute else
   *  throws InvalidXMLException.
   * @throws InvalidXMLException
   */
  public static Attribute getReqdAttribute( Element parent, String attributeName )
      throws InvalidXMLException {
    Attribute child = parent.getAttribute(attributeName);
    if (child == null) {
      child = parent.getAttribute(attributeName, parent.getNamespace());
      if (child == null)
        throw new InvalidXMLException("The Element " + parent.getName() + " whose id = " +
                parent.getAttribute(TwoPassXMLizable.ID_ATTRIBUTE) +
                " requires an attribute named '" + attributeName + "'.");
    }
    return child;
  }

  /**
   * Uses the targetObjectElement's id to pull that object from the bucket.
   * @param targetObjectElement
   * @param bucket
   * @param theClass
   * @param elementExpectingTheClass
   * @return
   * @throws InvalidXMLException
   */
  public static Object getObjectOfClass( Element targetObjectElement,
                                         Map bucket,
                                         Class theClass,
                                         Element elementExpectingTheClass )
  throws InvalidXMLException
  {
    Attribute attrWithId = getReqdAttribute( targetObjectElement, TwoPassXMLizable.ID_ATTRIBUTE );

    return getObjectOfClass( attrWithId, bucket, theClass, elementExpectingTheClass );
  }

  /** Utility Method called to check that an object with id exists in the bucket,
   *  and that is an instanceof theClass.
   *  Gets the value/id from the attribute, finds the corresponding object in the bucket,
   *  and makes sure that it's an instance of theClass.  If so, the object is
   *  returned.  Otherwise, throws
   *  InvalidXMLException with message that the elementExpectingTheClass could
   *  not find a valid object of theClass with the id.
   * @throws InvalidXMLException
   */

  public static Object getObjectOfClass( Attribute attrWithId,
                                         Map bucket,
                                         Class theClass,
                                         Element elementExpectingTheClass )
      throws InvalidXMLException
  {
    // Set up error message variables
    String parentElmtName = "[n/a]";
    String parentElmtId = "[n/a]";
    if( null != elementExpectingTheClass )
    {
      parentElmtName = elementExpectingTheClass.getName();

      Attribute parentIdAttrib = elementExpectingTheClass.getAttribute( TwoPassXMLizable.ID_ATTRIBUTE );
      if( null != parentIdAttrib )
        parentElmtId = parentIdAttrib.getValue();
    }

    // Look for the object in the bucket
    Object potentialObject = bucket.get( attrWithId.getValue() );
    if( potentialObject == null )
    {
      throw new InvalidXMLException(
          "Could not find " + theClass.getName() + " with id = " + attrWithId.getValue() +
          " for element " + parentElmtName + " whose id = " + parentElmtId );
    }

    // Make sure it's a theClass
    if( ! theClass.isInstance( potentialObject ) )
    {
      throw new InvalidXMLException(
          "Element " + parentElmtName + " whose id = " + parentElmtId +
          " is expecting a " + theClass.getName() + " for the object with id = " +
          attrWithId.getValue() + " but got a " +
          potentialObject.getClass().getName() + " instead." );
    }

    return potentialObject;
  }

  /**
   * If true, indicates that XML debugging should be used
   * @return
   */
  public static boolean isXMLDebuggingEnabled(){
    return _xmlDebuggingEnabled;
  }

  /**
   * Instantiates the TwoPassXMLizable from the elementToMake using the default
   * constructor, and calls its initFromXML method.  Verifies that the new
   * instance implements or extends the castingClass.
   * @param elementToMake
   * @param bucket
   * @param castingClass
   * @return
   * @throws Exception
   */
  public static TwoPassXMLizable makeTwoPassXMLizable( Element elementToMake, Map bucket, Class castingClass )
  throws Exception
  {
    if( isXMLDebuggingEnabled() )
    {
      _log.info( "TwoPassXMLUtils: makeTwoPassXMLizable() creating '"+
                 elementToMake.getAttribute( TwoPassXMLizable.ID_ATTRIBUTE ) + "'" );
    }

    return (TwoPassXMLizable) TwoPassXMLFactory.makeObject( elementToMake, bucket, castingClass );
  }

  /**
   * Instantiates the given className using a default constructor, and returns
   * the instance.
   * @param className
   * @return
   * @throws InstantiationException
   * @throws ClassCastException
   * @throws ClassNotFoundException
   * @throws IllegalAccessException
   */
  public static TwoPassXMLizable getTwoPassXMLizable( String className )
  throws InstantiationException, ClassCastException, ClassNotFoundException, IllegalAccessException
  {
    return (TwoPassXMLizable) TwoPassXMLFactory.getTwoPassXMLizable( className );
  }

  public static boolean verifyNonNullUniqueId( Attribute idAttribute, Map bucket, Element elementExpectingId )
      throws InvalidXMLException
  {
    if( idAttribute == null )
    {
      throw new InvalidXMLException( "Element " + elementExpectingId.getName() +
                                     "must specify an id attribute in the XML." );
    }

    TwoPassXMLizable xmlizable = (TwoPassXMLizable) bucket.get( idAttribute.getValue() );
    if( xmlizable != null )
    {

      throw new InvalidXMLException( "In TwoPassXMLUtils.verifyNonNullUniqueId(), the " +
                                     "Element " + elementExpectingId.getName() +
                                     " specifies a NON-UNIQUE id attribute in the XML. " +
                                     " The id for the Element conflicts with the " +
                                     "element of type " + xmlizable.getXMLElementName() +
                                     " whose id = " + xmlizable.getId() );
    }

    return true;
  }

  public static boolean verifyNonNullUniqueId( String id, Map bucket )
  {
    if( id == null || id.equals( "" ) )
    {
      return false;
    }

    TwoPassXMLizable xmlizable = (TwoPassXMLizable) bucket.get( id );
    if( xmlizable != null )
    {
      return false;
    }

    return true;
  }

  /** Returns an XML Element in the form of:
   *
   * <pre>
   *
   * &lt;ElementName
   *   className = "className"
   *   id = "id"
   *   createOnLoad = "false/true"
   *   /ElementName&gt;
   *
   * </pre>
   *
   * The method getXMLElementName() is used for the ElementName.  The fully
   * qualified class name is used for className.  The result of calling getId()
   * is used for id.
   * @return XML Element representing this TwoPassXMLizable, or null if the element has already been XMLized
   *
   * @see #getXMLElementName
   * @see #getId()
   */
  public static Element toXML( TwoPassXMLizable xmlizable, String elementName, String className, String id, Map idsBucket )
  {
    // If id is null or empty, this means the class in question was dynamically generated
    // (rather than read from the xml start-up file).  Generate a unique id for this class.
    if( null == id || id.trim().length() == 0 )
    {
      try
      {
        id = generateUniqueId( elementName + "_", "", idsBucket );
      }
      catch( Exception e )
      {
        _log.log( RapLogLevel.DVLPR_WARNING,  "XMLizableImpl.toXML() could not generate unique id " +
                                              "for "+className+"\n:"+e);
        return null;
      }
    }
    // If we have already xmlized this object, return null
    else if( isXMLized(id) )
    {
      return null;
    }

    Element element = new Element( elementName );
    element.setAttribute( TwoPassXMLizable.CLASS_NAME_ATTRIBUTE, className );
    element.setAttribute( TwoPassXMLizable.ID_ATTRIBUTE, id );

    if( null != xmlizable )
    {
      //don't write out this attribute if it is true, as true is the default and
      //this reduces unnecessary bloat of the XML
      if( !xmlizable.canCreateOnLoad() )
      {
        element.setAttribute( TwoPassXMLizable.CREATE_ON_LOAD_ATTRIBUTE, Boolean.toString( xmlizable.canCreateOnLoad() ) );
      }
    }

    // Add this id to the set of objects that have been added to the XML
    _xmlizedIdSet.add( id );

    return element;
  }

  public static String generateUniqueId( Map idsBucket )
  {
    return generateUniqueId( "", "", idsBucket );
  }

  /**
   * Makes a unique id that will look like:  preFix + uniqueNumber + postFix
   * @param preFix
   * @param postFix
   * @param idsBucket
   * @return
   */
  public static String generateUniqueId( String preFix, String postFix, Map idsBucket )
  {
    if( preFix == null )
      preFix = "";
    if( postFix == null )
      postFix = "";

    UniqueIDGenerator idGenerator = new UniqueIDGenerator();

    String id = null;
    while( verifyNonNullUniqueId( id, idsBucket ) != true )
    {
      id = preFix + idGenerator.getNextId() + postFix;
    }

    return id;
  }

  /**
   * Make an Element that represents the given Color
   * @param color the Color to be represented by XML
   * @return
   */
  public static Element createColorElement( Color color, String elementName )
  {
    Element colorElmt = new Element( elementName );
    colorElmt.setAttribute( COLOR_RED_ATTRIBUTE, Integer.toString(color.getRed()) );
    colorElmt.setAttribute( COLOR_GREEN_ATTRIBUTE, Integer.toString(color.getGreen()) );
    colorElmt.setAttribute( COLOR_BLUE_ATTRIBUTE, Integer.toString(color.getBlue()) );
    colorElmt.setAttribute( COLOR_ALPHA_ATTRIBUTE, Integer.toString(color.getAlpha()) );

    return colorElmt;
  }

  /**
   * Re-construct a Color from the given Element
   * @param colorElement Element must have RGB values, and Alpha is optional.
   * @return
   * @throws Exception if there are problems converting the RGB values into integers
   */
  public static Color makeColor( Element colorElement ) throws Exception
  {
    Attribute redAttr = colorElement.getAttribute( COLOR_RED_ATTRIBUTE );
    Attribute greenAttr = colorElement.getAttribute( COLOR_GREEN_ATTRIBUTE );
    Attribute blueAttr = colorElement.getAttribute( COLOR_BLUE_ATTRIBUTE );
    Attribute alphaAttr = colorElement.getAttribute( COLOR_ALPHA_ATTRIBUTE );

    Color color = null;

    if( alphaAttr == null )
    {
      color = new Color( redAttr.getIntValue(), greenAttr.getIntValue(),
                         blueAttr.getIntValue() );
    }
    else
    {
      color = new Color( redAttr.getIntValue(), greenAttr.getIntValue(),
                         blueAttr.getIntValue(), alphaAttr.getIntValue() );
    }

    return color;
  }

  /**
   *  Make an Element that represents the given TexturePaint object
   * @param tPaint A Paint object to be made into an element
   * @return textureElement  An Element representation of the TexturePaint object
   */
  public static Element createTextureElement( Paint tPaint)
  {
    //create an element and give it the name "Texture"
    Element textureElement = new Element( TEXTURE_ELEMENT );

    try {
      //Cast the Paint object to a TexturePaint
      TexturePaint texture = ( TexturePaint ) tPaint;

      //BufferedImage is needed to extract height and width
      //and from there we can get the color for each pixel
      BufferedImage image = texture.getImage();
      int height = image.getHeight();
      int width = image.getWidth();

      //go through each row (from 0 to height), and obtain the color from
      //each of the columns (from 0 to width)
      for( int rowIndex = 0; rowIndex < height; rowIndex++ ) {
        //create the Row element, which is a child element of <Texture>
        //Note:  use the TwoPassXMLUtils
        //method to do this- which method call, can't find one to do this????
        Element rowElement = new Element( TEXTURE_ROW_ELEMENT );
        textureElement.addContent( rowElement );
        for( int columnIndex = 0; columnIndex < width; columnIndex++ ) {
          Color color = new Color( image.getRGB( columnIndex, rowIndex ), true );
          //create the <Color> element
          Element colorElement = TwoPassXMLUtils.createColorElement( color, COLOR_ELEMENT );
          rowElement.addContent( colorElement );
        }
      }
    } catch( ClassCastException cce ) {
      cce.printStackTrace();
    }

    //return the element
    return textureElement;
  }

  /**
   * Construct a TexturePaint object from this element
   * Warning:  If there is an alpha value, the R,G and B values
   * are somehow modified from their original values. Possibly
   * occurring in the Raster that is associated with the BufferedImage.
   *
   * @param textureElement A TexturePaint object
   * @return paint           A Paint object
   */
  public static Paint makeTexture(Element textureElement) throws InvalidXMLException
  {
    List<Element> rows = textureElement.getChildren(TEXTURE_ROW_ELEMENT);
    int numRows = rows.size();
    //use the first row's number of columns for the number of columns (colors)
    //checking occurs later on to ensure that all the rows have the same number of
    //colors (columns)
    int numColumns = rows.get(0).getChildren(TEXTURE_COLOR_ELEMENT).size();

    //the buffered image is the texture; the Graphics2D object
    //controls rendering of the texture - the color and layout, etc.
    BufferedImage image = new BufferedImage(numColumns, numRows, BufferedImage.TYPE_INT_ARGB);
    Graphics2D texture = null;

    try {
      texture = ( Graphics2D ) (image.getGraphics());
    } catch( ClassCastException cce ) {
      cce.printStackTrace();
      return null;
    }

    int rowIndex = 0;
    for( Element row : rows ) {
      List<Element> colorElements = row.getChildren( TEXTURE_COLOR_ELEMENT );
      //Check that every row has the same number of columns (colors)
      if( colorElements.size() != numColumns ) {
        throw new InvalidXMLException( "The Element " + row.getName() +
            " requires " + numColumns + " child elements of type Color." );
      }

      int columnIndex = 0;
      for( Element color : colorElements ) {
        //call makeColor to obtain the color of this pixel
        //and fill in each pixel with the appropriate color.
        //Start with each row and move across the column
        try {
          Color pixelColor = TwoPassXMLUtils.makeColor( color );
          texture.setPaint( pixelColor );
          //arguments for drawline are:
          // drawLine( point1(x-coord), point1(y-coord), point2(x-coord), point2(y-coord)
          texture.drawLine( columnIndex, rowIndex, columnIndex, rowIndex );
          columnIndex++;
        } catch( Exception e ) {
          e.printStackTrace();
        }
      }
      rowIndex++;
    }

    return new TexturePaint( image, new Rectangle( 0, 0, numColumns, numRows ) );
  }
  /**
   * Make an Element that represents the given Font
   * @param font the Font to be represented by XML
   * @return
   */
  public static Element createFontElement( Font font, String elementName )
  {
    Element fontElement = new Element( elementName );
    fontElement.setAttribute( FONT_NAME_ATTRIBUTE, font.getName() );
    switch( font.getStyle() ) {
      case Font.PLAIN: fontElement.setAttribute( FONT_STYLE_ATTRIBUTE, "PLAIN" ); break;
      case Font.BOLD: fontElement.setAttribute( FONT_STYLE_ATTRIBUTE, "BOLD" ); break;
      case Font.ITALIC: fontElement.setAttribute( FONT_STYLE_ATTRIBUTE, "ITALIC" ); break;
    }
    fontElement.setAttribute( FONT_SIZE_ATTRIBUTE, Integer.toString( font.getSize() ) );

    return fontElement;
  }

  /**
   * Creates a Font object from the attributes in the given element. The only required attribute is
   * the size. Like with the AWT Font class, the family defaults to DIALOG and the style defaults to
   * Plain.
   *
   * @param fontElement  an Element containing the attributes
   * @return  a new Font or throws an exception
   * @throws Exception if the size attribute is null or not an integer
   */
  public static Font makeFont( Element fontElement ) throws Exception {
    Attribute nameAttr = fontElement.getAttribute( FONT_NAME_ATTRIBUTE );
    Attribute styleAttr = fontElement.getAttribute( FONT_STYLE_ATTRIBUTE );
    Attribute sizeAttr = fontElement.getAttribute( FONT_SIZE_ATTRIBUTE );

    String name = null;
    if( nameAttr != null ) {
      name = nameAttr.getValue();
    }
    int style = Font.PLAIN;
    if( styleAttr != null ) {
      String styleString = styleAttr.getValue().toLowerCase().trim();
      if( "plain".equals( styleString ) ) style = Font.PLAIN;
      else if( "bold".equals( styleString ) ) style = Font.BOLD;
      else if( "italic".equals( styleString ) ) style = Font.ITALIC;
    }
    int size = sizeAttr.getIntValue();

    return new Font( name, style, size );
  }

  /**
   * Given an element which refers to another object through some attribute specifying
   * the referenced object's id, return the referenced object.  Here's an example
   * as to how this works.  Consider two cases: <Element ChildClass="12">; or
   * <Element><ChildClass id="12"/></Element>.  In either case, the ChildClass will
   * be resolved: this method will first look in the bucket for an object of type
   * ChildClass with an id of 12, and if not successful, will instantiate the ChildClass
   * using the embedded child element. Returns null if referenced object is not found,
   * or cannot be instantiated.
   *
   * @param parentObjElmt
   * @param refAttributeName : name of parent element's attribute which specifies the referenced object's id
   * @param bucket is a map of String id to TwoPassXMLizable
   * @throws InvalidXMLException
   * @return TwoPassXMLizable, or null if referenced object is not found in the bucket
   */
  public static TwoPassXMLizable resolveReferencedObject( Element parentObjElmt,
                                                          String refAttributeName,
                                                          Map bucket )
       throws InvalidXMLException
  {
    Attribute refAttribute = parentObjElmt.getAttribute( refAttributeName );

    if( null == refAttribute )
    {
      // The parent element may have a child whose name matches the submitted refAttributeName...
      return findChild( parentObjElmt, refAttributeName, bucket );
    }

    try
    {
      return (TwoPassXMLizable) TwoPassXMLUtils.getObjectOfClass( refAttribute, bucket, TwoPassXMLizable.class, parentObjElmt );
    }
    catch( edu.ucar.rap.xml.InvalidXMLException ixe )
    {
      _log.log( RapLogLevel.METHOD_BOUNDARY, ixe.getMessage() );
    }

    return null;
  }

  /**
   * Given an element which refers to another object through some attribute specifying
   * the referenced object's id, return the referenced object.  Here's an example
   * as to how this works.  Consider two cases: <Element ChildClass="12">; or
   * <Element><ChildClass id="12"/></Element>.  In either case, the ChildClass will
   * be resolved: this method will first look in the bucket for an object of type
   * ChildClass with an id of 12, and if not successful, will instantiate the ChildClass
   * using the embedded child element. Returns null if referenced object is not found,
   * or cannot be instantiated.
   *
   * This method is the same as resolveReferencedObject, except that it checks for all references to
   * the given name in both attribute and element names and returns a List of all instances that match.
   *
   * @param parentObjElmt
   * @param refAttributeName : name of parent element's attribute which specifies the referenced object's id
   * @param bucket is a map of String id to TwoPassXMLizable
   * @throws InvalidXMLException
   * @return a List of TwoPassXMLizable, which is empty of no references are found
   */
  public static List<TwoPassXMLizable> resolveReferencedObjects( Element parentObjElmt,
                                                          String refAttributeName,
                                                          Map bucket )
       throws InvalidXMLException
  {
    List<TwoPassXMLizable> objects = new ArrayList<TwoPassXMLizable>();
    Attribute refAttribute = parentObjElmt.getAttribute( refAttributeName );

    if( null != refAttribute )
    {
      try
      {
        TwoPassXMLizable obj = (TwoPassXMLizable)
            TwoPassXMLUtils.getObjectOfClass( refAttribute, bucket, TwoPassXMLizable.class, parentObjElmt );
        if( obj != null ) objects.add( obj );
      }
      catch( edu.ucar.rap.xml.InvalidXMLException ixe )
      {
        _log.log( RapLogLevel.METHOD_BOUNDARY, ixe.getMessage() );
      }
    }

    // The parent element may have a children whose name matches the submitted refAttributeName...
    objects.addAll( findChildren( parentObjElmt, refAttributeName, bucket ) );

    return objects;
  }

  /**
   * Adds to the submitted element so that if refers to the submitted referencedObj.  An attribute is added to the submitted
   * element (using the submitted attributeName).  The value of this attribute is the id of the referencedObj - if the referencedObj
   * has no id, one is generated for it.  Then, if the referencedObj does not yet exist in the JAM bucket - i.e., has not yet been
   * xmlized - an xml representation of the referencedObj is added as a child node of the submitted element.
   */
  public static Element setAttributeOrContent( Element element, TwoPassXMLizable referencedObj, String attributeName, Map bucket )
  {
    // If referencedObj has no id, assign it one.
    if( null == referencedObj.getId() || referencedObj.getId().trim().length() == 0 )
    {
      try
      {
        referencedObj.setId( TwoPassXMLUtils.generateUniqueId( bucket ) );
      }
      catch( Exception e )
      {
        _log.log( RapLogLevel.DVLPR_WARNING, "TwoPassXMLUtils.setAttributeOrContent() could not generate unique id " +
                                             "for "+referencedObj.getClass().getName()+":\n"+e);
        return element;
      }
    }

    element.setAttribute( attributeName, referencedObj.getId() );

    if( !isXMLized( referencedObj.getId() ) )
    {
      Element refObjectElmt = referencedObj.toXML( bucket );
      if( null != refObjectElmt )
        element.addContent( refObjectElmt );
    }

    return element;
  }

  /**
   * Edit the Attribute represented by the given attributeName by setting it's value to the newAttribValue.
   * Editing will ONLY occur if the element(s) being edited already include the Attribute in question.  The
   * submitted rootElement will be thus edited; if processChildren=true, all descendants of the rootElement
   * will be similarly edited.
   *
   * @param rootElement Element
   * @param attributeName String
   * @param newAttribValue String
   * @param processChildren boolean
   */
  public static void editAttributes( Element rootElement, String attributeName, String newAttribValue, boolean processChildren )
  {
    if( rootElement.getAttribute( attributeName ) != null )
      rootElement.setAttribute( attributeName, newAttribValue );

    if( !processChildren )
      return;

    // Let all of our TwoPassXMLizable child Elements resolve first.
    List children = rootElement.getChildren();
    Iterator childIter = children.iterator();
    while( childIter.hasNext() )
    {
      Element childElement = (Element) childIter.next();

      if( childElement.getAttribute( attributeName ) != null )
        childElement.setAttribute( attributeName, newAttribValue );

      // Process this child's children
      editAttributes( childElement, attributeName, newAttribValue, processChildren );
    }
  }

  private static TwoPassXMLizable findChild( Element parentObjElmt,
                                             String refAttributeName,
                                             Map bucket )
  throws InvalidXMLException
  {
    TwoPassXMLizable ret = null;
    Element child = null;

    List children = parentObjElmt.getChildren();
    for (Iterator i = children.iterator(); i.hasNext(); )
    {
      child = (Element) i.next();
      if( child.getName().equals(refAttributeName) )
      {
        // Get child from bucket
        try
        {
          ret = (TwoPassXMLizable)
                TwoPassXMLUtils.getObjectOfClass( child, bucket, TwoPassXMLizable.class, parentObjElmt );
        }
        // Child not yet in bucket
        catch( edu.ucar.rap.xml.InvalidXMLException ixe )
        {
          try
          {
            ret = TwoPassXMLUtils.makeTwoPassXMLizable(child, bucket, TwoPassXMLizable.class);
          }
          // Object not make-able
          catch( Exception e )
          {
            _log.log( RapLogLevel.METHOD_DETAIL, "TwoPassXMLizable.findChild: element <"+refAttributeName+"> is not makeable." );
          }
        }
      }
/*
      if( null == ret && child.hasChildren() )
        ret = findChild( child, refAttributeName, bucket );
*/
      if( null != ret ) break;
    }

    return ret;
  }

  private static List<TwoPassXMLizable> findChildren( Element parentObjElmt,
                                             String name,
                                             Map bucket )
      throws InvalidXMLException
  {
    List<TwoPassXMLizable> retList = new ArrayList<TwoPassXMLizable>();
    Element child;

    List children = parentObjElmt.getChildren();
    for( Object aChildren : children )
    {
      TwoPassXMLizable ret = null;
      child = (Element) aChildren;
      if( child.getName().equals( name ) )
      {
        // Get child from bucket
        try
        {
          ret = (TwoPassXMLizable) TwoPassXMLUtils
              .getObjectOfClass( child, bucket, TwoPassXMLizable.class, parentObjElmt );
        }
        // Child not yet in bucket
        catch( InvalidXMLException ixe )
        {
          try
          {
            ret = TwoPassXMLUtils.makeTwoPassXMLizable( child, bucket, TwoPassXMLizable.class );
          }
          // Object not make-able
          catch( Exception e )
          {
            _log.log( RapLogLevel.WARNING,
                "TwoPassXMLizable.findChild: element <" + name + "> is not makeable." );
          }
        }
      }
      if( null != ret )
      {
        retList.add( ret );
      }
    }
    return retList;
  }
}


