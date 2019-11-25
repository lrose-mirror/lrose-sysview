// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:33 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import java.util.Map;
import java.util.logging.Logger;
import org.jdom2.Element;
import org.jdom2.Attribute;
import java.net.URL;

import edu.ucar.rap.util.misc.OrderedMap;

/**
 * The default implementation of a RootTwoPassXMLizable
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public abstract class RootTwoPassXMLizableImpl extends TwoPassXMLizableImpl implements RootTwoPassXMLizable
{
  private static final Logger _log = Logger.getLogger( RootTwoPassXMLizableImpl.class.getName() );

  /**
   * The bucket.  A String key (id) to Object map
   */
  private Map _bucketOfXMLizables = null;


  public RootTwoPassXMLizableImpl()
  {
  }

  public void initFromXML( Element elem, Map bucket )
      throws Exception
  {
    TwoPassXMLUtils.doIdInitializationForMe( this, elem, bucket );

    setBucket( bucket );

  }

  public Element toXML( Map bucket )
  {
    Element element = super.toXML( bucket );
    if( null == element ) return null;

    // Set app XML version
    element.setAttribute( APP_XML_VERSION_ATTR, (String) getBucket().get(APP_XML_VERSION_ATTR) );

    return element;
  }

  public void setBucket( Map bucket )
  {
    _bucketOfXMLizables = bucket;
  }

  /**
   * Returns the bucket of TwoPassXMLizable's that were created from XML.  This is
   * necessary so that clients can create their own entities, and add them to
   * this bucket (esp for writing later).
   */
  public Map getBucket()
  {
    return _bucketOfXMLizables;
  }

  /**
   * Writes everything in the RootTwoPassXMLizable as XML to the given file by calling toXML() on
   *  this class and all classes in the bucket.
   *
   * @param file : name for the file to be written
   * @param xml Element
   */
  public void writeAsXML( String file ) throws Exception
  {
    Element modelXml = toXML( getBucket() );
    TwoPassXMLFactory.writeToFile( file, modelXml );
  }

  /**
   * Calls toXML() on this class and all classes in the bucket.
   * Writes the resulting xml to disk at the location specified by the submitted
   * directory path.  Uses the submitted fileId + ".xml" as the name of the file.
   *
   * @param fileId : name for the file, e.g. "someFileName"
   * @param xml Element
   * @param xmlDirPath : path to the directory to hold the new file, e.g. "/home/someDir"
   * @return file path to xml file thus created, e.g. "/home/someDir/someFileName.xml"
   */
  public String writeAsXml( String fileKey, String dirPath ) throws Exception
  {
    Element modelXml = toXML( getBucket() );
    String filePath = dirPath + "/" + fileKey + ".xml";
    TwoPassXMLFactory.writeToFile( filePath, modelXml );
    return filePath;
  }

  /**
   * Creates a RootTwoPassXMLizable from the XML in the specified file. This method will NOT set
   * a session ID for the created RootTwoPassXMLizable. Therefore, any RootTwoPassXMLizable created with this
   * method MAY NOT be used in a shared instance context such as a servlet
   * container. To create a RootTwoPassXMLizable which can be used in a shared instance context,
   * use the loadModelFromXML method which requires a String id.
   * @param xmlFile  the URL to the file containing the TwoPass XML
   * @param validate  a boolean value indicating whether or not to validate
   * @return a TwoPass Application Model initialized from the given URL
   */
  public static RootTwoPassXMLizable loadFromXML( URL xmlFile, boolean validate )
      throws Exception
  {
    RootTwoPassXMLizable root = (RootTwoPassXMLizable) TwoPassXMLFactory.readFromFile( xmlFile, validate, new OrderedMap(), null );
    return root;
  }

  /**
   * Creates a RootTwoPassXMLizable from the XML in the specified file. This method will NOT set
   * a session ID for the created RootTwoPassXMLizable. Therefore, any RootTwoPassXMLizable created with this
   * method MAY NOT be used in a shared instance context such as a servlet
   * container. To create a RootTwoPassXMLizable which can be used in a shared instance context,
   * use the loadModelFromXML method which requires a String id.  The appXMLVersion
   * MUST match that in the XML file to be loaded, or AppXmlVersionMismatchException
   * is thrown
   * @param xmlFile  the URL to the file containing the TwoPass XML
   * @param validate  a boolean value indicating whether or not to validate
   * @param appXMLVersion a String version that MUST match the appXMLVersion in the
   *  XML or AppXmlVersionMismatchException is thrown
   * @return a TwoPass Application Model initialized from the given URL
   */
  public static RootTwoPassXMLizable loadFromXML( URL xmlFile, String appXMLVersion )
      throws Exception, AppXmlVersionMismatchException
  {
    RootTwoPassXMLizable root = (RootTwoPassXMLizable) TwoPassXMLFactory.readFromFile( xmlFile, false, new OrderedMap(), appXMLVersion );
    return root;
  }
}
