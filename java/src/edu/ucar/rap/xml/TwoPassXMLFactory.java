// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:13 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.net.URL;
import java.util.Map;
import java.util.logging.Logger;

import org.jdom2.Attribute;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.input.SAXBuilder;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;

import edu.ucar.rap.util.log.LoggerUtils;
import edu.ucar.rap.util.log.RapLogLevel;

/**
 * Facilitate using XML to configure domain objects.
 * Assumes that all such objects are TwoPassXMLizable and that all Elements produced
 * have an Attribute called "className".
 * Must have both xerces.jar and jdom.jar in your classpath.
 *
 *  @author margolis@ucar.edu
 */
public class TwoPassXMLFactory
{
  private static final Logger _log = Logger.getLogger( TwoPassXMLFactory.class.getName() );

  private static TwoPassXMLFactory _instance = new TwoPassXMLFactory();

  /**
   * Key for the value in the bucket which indicates whether we
   * are currently loading from xml ('true') or not ('false'/null).
   */
  public static final String IS_LOADING_FROM_XML = "isLoadingFromXML";

  public static TwoPassXMLFactory instance()
  {
    return _instance;
  }

  protected TwoPassXMLFactory() {}

  /**
   * Given the XML prototypeElement with a className and id attribute (a TwoPassXMLizable) an instance
   * of the className will be created with using the default constructor.  Then it's
   * initFromXML will be called, and it's resolveXMLObjectRefs.  If castingClass is
   * provided, then the type of the created instance will be validated against this
   * castingClass - null returned if fails.
   * @param prototypeElement element that has a className attribute for creation.
   * @param bucket of all TwoPassXMLizables
   * @param castingClass optional class to verify instance of
   * @return the instance, safe for casting if castingClass was non-null and succeeded
   */
  public static TwoPassXMLizable create2PassXMLizable( Element prototypeElement, Map bucket, Class castingClass )
  {
    try
    {
      TwoPassXMLizable rootObject = makeObject( prototypeElement, bucket, castingClass );
      resolveXMLObjectRefs( prototypeElement, bucket );

      if( rootObject != null )
        bucket.put( rootObject.getId(), rootObject );

      return rootObject;
    }
    catch( Throwable t )
    {
      _log.log( RapLogLevel.DVLPR_WARNING,  "TwoPassXMLFactory.create2PassXMLizable( Element, Map, Class ) got this exception: " );
      LoggerUtils.logStackTrace( _log, t );
      return null;
    }
  }

  /**
   * Are we in the midst of loading from xml?
   */
  public static boolean isLoadingFromXML( Map bucket )
  {
    String isLoadingFromXML = (String) bucket.get( IS_LOADING_FROM_XML );
    if( null == isLoadingFromXML || isLoadingFromXML.equals("false") )
      return false;

    return true;
  }

  public static void setLoadingFromXML( Map bucket, boolean isLoading )
  {
    String isLoadingStr = (isLoading) ? "true" : "false";
    bucket.put( IS_LOADING_FROM_XML, isLoadingStr );
  }

  public static TwoPassXMLizable readFromFile( String fileName, Map bucket, String appXMLVersion )
  throws Exception
  {
    return readFromFile( fileName, false, bucket, appXMLVersion );
  }

  /**
   * Throws an Exception if the given root element does not have the correct
   * app XML version number
   */
  protected static void checkAppXmlVersionNumber( Element rootElement, String expectedVersion, Map bucket )
      throws AppXmlVersionMismatchException
  {
    Attribute appXmlVersionAttr = rootElement.getAttribute( RootTwoPassXMLizable.APP_XML_VERSION_ATTR );
    //if there is a valid expected app XML version, validate it against what's in
    //the actual XML.  Throw an Exception if it is not the correct version
    if( null != expectedVersion && expectedVersion.trim().length() > 0 )
    {
      //we need an app version but none was found
      if( appXmlVersionAttr == null )
      {
        String notFoundMsg = "Required application XML version attribute '"
                           +RootTwoPassXMLizable.APP_XML_VERSION_ATTR +"' in Element '"+ rootElement.getName()+"' is not present.  Expected version is "+
                             expectedVersion;
        throw new AppXmlVersionMismatchException( notFoundMsg, expectedVersion, "none" );
      }
      //found the attribute, is the version correct?
      String loadedAppXmlVersion = appXmlVersionAttr.getValue();
      if( !loadedAppXmlVersion.trim().equals( expectedVersion )  )
      {
        String msg = "Version mismatch: expected application version attribute '"+RootTwoPassXMLizable.APP_XML_VERSION_ATTR +
                     "' in Element '"+ rootElement.getName() + "' does not match expected version "+ expectedVersion+
                     "; loaded xml file is version "+loadedAppXmlVersion;
        _log.severe( msg );
        throw new AppXmlVersionMismatchException( msg, expectedVersion, loadedAppXmlVersion );
      }
      //put the version into the bucket
      bucket.put( RootTwoPassXMLizable.APP_XML_VERSION_ATTR, appXmlVersionAttr.getValue() );
    }
  }

  public static TwoPassXMLizable readFromFile( String fileName, boolean validate, Map bucket, String appXMLVersion )
  {
    setLoadingFromXML( bucket, true );

    TwoPassXMLizable rootObject = null;
    try
    {
      SAXBuilder builder = new SAXBuilder( validate );
      builder.setErrorHandler( new DefaultErrorHandler() );
      Document doc = builder.build( new File( fileName ) );
      Element rootElement = doc.getRootElement();
      checkAppXmlVersionNumber( rootElement, appXMLVersion, bucket );

      rootObject = create2PassXMLizable( rootElement, bucket, null );
    }
    //pass on this Exception, let them deal with the issue
    catch( RuntimeException e )
    {
      throw e;
    }
    catch( Throwable t )
    {
      System.out.println( "TwoPassXMLFactory ERROR cannot read XML file " + fileName );
      t.printStackTrace();
      return null;
    }
    finally
    {
      setLoadingFromXML( bucket, false );
    }

    return rootObject;
  }

  public static TwoPassXMLizable readFromFile( URL fileName, boolean validate, Map bucket, String appXMLVersion )
  throws Exception
  {
    if( fileName == null )
    {
      throw new NullPointerException( "Non-null URL required" );
    }
    setLoadingFromXML( bucket, true );

    TwoPassXMLizable rootObject = null;
    try
    {
      SAXBuilder builder = new SAXBuilder( validate );
      builder.setErrorHandler( new DefaultErrorHandler() );
      Document doc = builder.build( fileName );
      Element rootElement = doc.getRootElement();
      checkAppXmlVersionNumber( rootElement, appXMLVersion, bucket );
      rootObject = create2PassXMLizable( rootElement, bucket, null );
    }
    catch( RuntimeException rte )
    {
      throw rte;
    }
    catch( FileNotFoundException fnfe )
    {
      _log.warning( "TwoPassXMLFactory ERROR cannot read XML file " + fileName );
      fnfe.printStackTrace();
      throw fnfe;
    }
    catch( Throwable t )
    {
      _log.severe( "TwoPassXMLFactory ERROR cannot read XML file " + fileName );
      t.printStackTrace();
      return null;
    }
    finally
    {
      setLoadingFromXML( bucket, false );
    }

    return rootObject;
  }

  /** Allow all TwoPassXMLizable nodes in the tree to resolve their object references.
   *  If the element does not have an id attribute, it is skipped since it
   *  presumably is not TwoPassXMLizable.
   *  Recursive method.
   */
  public static void resolveXMLObjectRefs( Element rootElement, Map bucket )
      throws Exception
  {
    if( rootElement == null )
      return;

    Attribute idAttr = rootElement.getAttribute( TwoPassXMLizable.ID_ATTRIBUTE );
    if( idAttr == null )
      return;

    TwoPassXMLizable twoPassXMLizable = (TwoPassXMLizable) bucket.get( idAttr.getValue() );
    if( twoPassXMLizable == null )
    {
      _log.log( RapLogLevel.DVLPR_WARNING,  "TwoPassXMLFactory.resolveXMLObjectRefs() found an element in " +
                 "the XML tree that has not been put into the master bucket " +
                 "of all TwoPassXMLizable's.  Cannot do second pass on this element: " +
                 rootElement );
      return;
    }

    twoPassXMLizable.resolveXMLObjectRefs( rootElement, bucket );
  }

  /**
   * Writes the submitted xml to disk at the location specified by the submitted directory
   * path.  Uses the submitted fileId + ".xml" as the name of the file.
   *
   * @param filePath the location of the file in which to save the given XML
   * @param xml Element
   */
  public static void writeToFile( String filePath, Element xml )
      throws Exception
  {
    writeToFile( filePath, new Document( xml ) );
  }

  /**
   * Writes the submitted xml to disk at the location specified by the submitted directory
   * path.  Uses the submitted fileId + ".xml" as the name of the file.
   *
   * @param filePath the location of the file in which to save the given XML
   * @param xml Element
   */
  public static void writeToFile( String filePath, Document xml )
      throws Exception
  {
    // Generate a file name and store the xml as a file in the submitted xmlDirPath
    File xmlFile = new File( filePath );
    FileWriter out = null;
    try
    {
      out = new FileWriter( xmlFile, false); // false = replace current file contents, rather than appending

      XMLOutputter outputter = new XMLOutputter();
      Format xmlFormatter = Format.getPrettyFormat();
      outputter.setFormat( xmlFormatter );
      outputter.output( xml, out );
    }
    catch( Exception e )
    {
        throw new Exception("TwoPassXMLFactory.write: could not write submitted xml to disk.", e);
    }
    finally
    {
      if( null != out )
      {
        out.flush();
        out.close();
      }
    }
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
  public static TwoPassXMLizable makeObject( Element elementToMake, Map bucket, Class castingClass )
  throws Exception
  {
    Attribute createOnLoadAttrib = elementToMake.getAttribute( TwoPassXMLizable.CREATE_ON_LOAD_ATTRIBUTE );
    boolean createOnLoad = ( null == createOnLoadAttrib ) || createOnLoadAttrib.getBooleanValue();

    // If this element is flagged as "do not create on load", return null.
    // If this attribute does not exist, the default behavior is "create from xml".
    if( isLoadingFromXML(bucket) && !createOnLoad )
      return null;

    // Get the className and id of the TwoPassXMLizable domain object to create
    Attribute classAttribute = elementToMake.getAttribute( TwoPassXMLizable.CLASS_NAME_ATTRIBUTE );
    if( classAttribute == null )
    {
      String id = "null";
      Attribute idAttr = elementToMake.getAttribute( TwoPassXMLizable.ID_ATTRIBUTE );
      if( idAttr != null )
        id = idAttr.getValue();

      throw new Exception( "All TwoPassXMLizable Elements must specify a className attribute in XML, " +
                           "in TwoPassXMLizable.initFromXML().  The element " + elementToMake.getName() +
                           " with id = " + id + " does not have a className attribute." );
    }
    String className = classAttribute.getValue();

    // Instantiate the TwoPassXMLizable domain object with its default c'tor
    TwoPassXMLizable domainObject = null;
    try
    {
      domainObject = getTwoPassXMLizable( className );
    }
    catch( InstantiationException ie )
    {
      _log.info( "Could not instantiate class " + className + " for XML " +
                    "element " + elementToMake.getName() + " id = " +
                    elementToMake.getAttribute( TwoPassXMLizable.ID_ATTRIBUTE ) +
                    ".  Is the class abstract or an interface?"
              );
      LoggerUtils.logStackTrace( _log, ie );
      return null;
    }
    catch( ClassCastException cce )
    {
      _log.info( "The className " + className + " for XML element " +
                    elementToMake.getName() + " id = " +
                    elementToMake.getAttribute( TwoPassXMLizable.ID_ATTRIBUTE ) +
                    " must implement TwoPassXMLizable." );
      LoggerUtils.logStackTrace( _log, cce );
      return null;
    }
    catch( Throwable t )
    {
      _log.info( "Could not instantiate using default constructor of " +
                    className + " for XML element " + elementToMake.getName() + " id = " +
                    elementToMake.getAttribute( TwoPassXMLizable.ID_ATTRIBUTE )  + t);
      LoggerUtils.logStackTrace( _log, t );
      return null;
    }

    // If this element is flagged as "do not create on load", flag the object as such.
    if( !createOnLoad )
      domainObject.setCreateOnLoad( createOnLoad );

    // Initialize the TwoPassXMLizable domain object from XML
    try
    {
      domainObject.initFromXML( elementToMake, bucket );
    }
    catch( RuntimeException rte )
    {
      throw rte;
    }
    catch( Throwable t )
    {
      _log.log( RapLogLevel.DVLPR_WARNING,  "Could not initFromXML instance " + className + " for XML " +
                    "element " + elementToMake.getName() + " id = " +
                    elementToMake.getAttribute( TwoPassXMLizable.ID_ATTRIBUTE ) );
      LoggerUtils.logStackTrace( _log, t );
    }

    if( castingClass != null && !castingClass.isInstance( domainObject ) )
    {
      throw new Exception( "In TwoPassXMLUtils.makeObject(), the element " + elementToMake.getName() + " whose id = " +
                           elementToMake.getAttribute( TwoPassXMLizable.ID_ATTRIBUTE ) + " specifies a className = " +
                           elementToMake.getAttribute( TwoPassXMLizable.CLASS_NAME_ATTRIBUTE ) + " but we are " +
                           "expecting a class of " + castingClass.getName() );
    }

    return domainObject;
  }

  /**
   * Instantiates the given className using the default constructor.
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
    Class domainObjectsClass = Class.forName( className );
    if( !TwoPassXMLizable.class.isAssignableFrom( domainObjectsClass ) )
    {
      throw new ClassCastException( "Class "+className+" does not implement TwoPassXMLizable" );
    }

    return (TwoPassXMLizable) domainObjectsClass.newInstance();
  }
}


