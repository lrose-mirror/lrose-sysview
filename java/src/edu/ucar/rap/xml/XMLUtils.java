// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:15 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.jdom2.Document;
import org.jdom2.input.SAXBuilder;

import edu.ucar.rap.util.io.IOUtils;
import org.jaxen.dom.DOMXPath;
import org.jdom2.*;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.Namespace;
import org.jdom2.filter.Filters;
import org.jdom2.input.SAXBuilder;
import org.jdom2.xpath.XPath;
import org.jdom2.xpath.XPathExpression;
import org.jdom2.xpath.XPathFactory;
import org.jdom2.xpath.jaxen.JaxenXPathFactory;
import org.w3c.dom.Node;

import static java.lang.System.exit;

//import org.jdom22.filter.Filters;
//import org.jdom22.xpath.XPathExpression;
//import org.jdom22.xpath.XPathFactory;

/**
 * Static methods for operating on XML data.
 */
public class XMLUtils {

  /**
   * Character Entities to use in character entity replacement operations
   */
  private static String[] SPECIAL_CHARACTERS = new String[]{
      "&",
      "<",
      ">",
      "'"
  };
  private static String[] ENTITY_REFERENCES = new String[]{
      "&amp;",
      "&lt;",
      "$gt;",
      "&apos;"
  };

  /**
   * Retrieves the Nodes at the specified path from the given Element. Automatically augments the path to include the
   * namespace of the Element, if none is specified. This bridges the gap between the default xmlns assumption of XML
   * schema and the required Namespaces of XPath.
   *
   * @param path     the String xpath of the Node(s) to retrieve
   * @param element  the Element from which to start the path search
   * @return a List of Elements which match the desired path
   * @throws JDOMException if something goes wrong, like the xpath expression not compiling
   */
  public static List<Element> xpathAutoNS(String path, Element element ) throws JDOMException {

    // get the default xmlns, or create one
    Namespace defaultNS = null;
    if( element.getNamespace().getPrefix().isEmpty() ) {
      defaultNS = Namespace.getNamespace("default_ns", element.getNamespace().getURI());

      // Modify the XPath to include the default namespace when namespace is unspecified
      String newPath = "";
      String[] pathElements = path.split("/");
      for (String pathElement: pathElements) {
        if( ! pathElement.isEmpty() ) {
          if (pathElement.indexOf(':') != -1) {
            newPath += pathElement;
          } else {
            newPath += "default_ns" + ":" + pathElement;
          }
        }
        newPath += "/";
      }
      path = newPath.substring(0, newPath.length() - 1);
    }

    // Do the XPath query
    XPathFactory xFactory = JaxenXPathFactory.instance();
    XPathExpression<Element> expr = xFactory.compile(path, Filters.element(), null, defaultNS);
    List<org.jdom2.Element> nodes = expr.evaluate(element);

    return nodes;
  }

  /**
   * Search through the XML and find all quoted strings.  In each quoted string, all entity references
   * are replaced with their encoded version.  i.e. ">" is replaced with <pre>"&gt;"</pre>.  This
   * allows users to not worry about these special cases, but JDOM will still load the config files
   * properly
   * @param origXML       the String in which to replace the characters
   * @return a new String containing character entities in place of any matching characters
   * @throws IOException
   */
  public static String replaceQuotedCharsWithEntityReferences( String origXML ) throws IOException {
    //look for the checked character encodings.  If they are not properly encoded, replace them with
    //their XML-safe equivalents

    //we look for quoted strings.  This approach TOTALLY FAILS if there are mismatched quotes

    //we keep track of the number of double quotes.  If there is an odd number, there is a quote
    //mismatch and there is no point to returning any other errors
    int doubleQuoteCount = 0;

    int curIndex = origXML.indexOf( "\"" );
    int beginIndex=curIndex;
    boolean inQuote = true;

    String newXML = origXML;
    //walk through the text and find quoted strings
    while( curIndex != -1 )
    {
      curIndex = origXML.indexOf( "\"", curIndex+1 );
      //if we're inside a quote, we've found the end of it.  If not, we've found the beginning of
      //a quote
      inQuote = !inQuote;

      //curIndex is the index of the first quote of a quoted string
      if( inQuote )
      {
        beginIndex = curIndex;
      }
      //curIndex is the index of the closing quote.  Pick out the contents and do our replacement
      else
      {
        String origContents = origXML.substring( beginIndex + 1, curIndex );
        String newContents = replaceCharsWithEntityReferences( origContents );
        if( !origContents.equals( newContents ) )
          newXML = newXML.replace( "\""+origContents+"\"", "\""+newContents+"\"" );
      }
    }
    return newXML;
  }

  /**
   * Replace all occurences of illegal characters ("&",">","<","'") in the given string with their
   * entity references <pre>("&amp;", etc)</pre>
   *
   * @param text  the String in which to replace illegal characters
   * @return a String with characters replaced with character entity references, if appropriate
   */
  public static String replaceCharsWithEntityReferences( String text )
  {
    //replace valid XML ampersand entity encodings with their incorrect version so we can treat
    //everything uniformly
    text = text.replace( ENTITY_REFERENCES[0], SPECIAL_CHARACTERS[0] );

    for( int i = 0; i < SPECIAL_CHARACTERS.length;i++ )
    {
      String entity = SPECIAL_CHARACTERS[i];
      String entityReplacement = ENTITY_REFERENCES[i];

      //replace all entities with their valid XML version (i.e. "<" is changed to "&lt;")
      text = text.replace( entity, entityReplacement );
    }

    return text;
  }

  /**
   * Replace all occurences of entity references <pre>("&amp;", "&lt;", "&gt;", and "&apos;")</pre>
   * in the given string with their real character equivalents.
   *
   * @param text  the String in which to replace character entities
   * @return a String with character entities replaced with characters, if appropriate
   */
  public static String replaceEntityReferencesWithChars( String text ) {
    for( int i = 0; i < SPECIAL_CHARACTERS.length;i++ ) {
      text = text.replace( ENTITY_REFERENCES[i], SPECIAL_CHARACTERS[i] );
    }
    return text;
  }

  /**
   * Search through the XML, find all environment variables and replace them
   * with their current definitions.  Environment variables must be included
   * in the XML using the following syntax: $(ENV_VAR) where ENV_VAR is the
   * environment variable name.
   *
   * @param origXML    the String in which to replace the environment variables
   * @return a new String containing the replaced environment variables
   */
  public static String replaceEnvironmentVariables( String origXML ) throws IOException {

    // Make a copy of the original XML for doing our work so that we don't
    // disturb the original XML.  We will return this new XML buffer.

    String newXML = origXML;
    
    // Get the Map of the currently defined environment variables.

    Map env = System.getenv();
    
    // Process each of the environment variables in order.  Replacing an
    // environment variable should not disturb any of the characters in the
    // buffer preceding the variable.

    int curIndex = -1;
    
    while( (curIndex = newXML.indexOf( "$(", curIndex+1)) != -1 )
    {
      // We are at the beginning of the env var.  Find the end.

      int endIndex;

      if ((endIndex = newXML.indexOf( ")", curIndex + 2)) == -1)
      {
	// We didn't find the end to this variable.  Something is wrong
	// with the XML.  Return what we were able to "fix".

	return newXML;
      }
      
      // Pull out the variable name and get it's definition.

      String envVarName = newXML.substring(curIndex + 2, endIndex);

      if (env.containsKey(envVarName))
      {
	String envVarDefinition = (String)env.get(envVarName);
	
	// Replace all occurrences of this environment variable while we're
	// here.

	newXML = newXML.replace("$(" + envVarName + ")", envVarDefinition);
	
      }

      // Skip past this env var and look for others

      curIndex = endIndex;
    }
    return newXML;
  }

  /**
   * Unit test for this class. Loads a sample file and processes it.
   *
   * @param args
   * @throws Exception
   */
  public static void main( String[] args ) throws Exception {
    // Load a doc
    String url = "http://weather.aero/cgi-bin/mapserv.fcgi?SERVICE=WMS&request=GetCapabilities&MAP=/d1/adds/system/mapserv/maps/hemsbase.map";
    SAXBuilder sax = new SAXBuilder();
    Document doc = sax.build(url);

    List<org.jdom2.Element> nodes = xpathAutoNS(args[0],doc.getRootElement());

    /* Get the xmlns default Namespace
    Namespace ns = doc.getRootElement().getNamespace();

    // Prepare and execute the XPath
    XPathFactory xFactory = JaxenXPathFactory.instance();
    XPathExpression<Element> expr = xFactory.compile(args[0], Filters.element());
    expr.addNamespace()
    List<org.jdom2.Element> nodes = expr.evaluate(doc);
    */

    // Report results
    System.err.println("Found Nodes:");
    for( Element node: nodes ) {
      System.err.println(node);
    }
    exit(0);

    /*
    String fileName = "/home/braeckel/dev/java/src/edu/ucar/rap/jadeite/sample.xml";
    boolean writeReplacementToFile = false;

    InputStream is = null;
    try {
      is = new BufferedInputStream(new FileInputStream( fileName ) );
      String origText = IOUtils.getString( is );
      String newText = replaceQuotedCharsWithEntityReferences( origText );
      is.close();

      //write the modified text to a temporary file
      if( writeReplacementToFile )
      {
        File tempReplacementFile = new File( "/tmp/newsample.xml" );
        if( tempReplacementFile.exists() ) tempReplacementFile.delete();

        OutputStream os = new FileOutputStream( tempReplacementFile );
        os = new BufferedOutputStream( os );
        os.write( newText.getBytes() );
        os.flush();
        os.close();
      }

      //load it up in JDOM to make sure it works
      SAXBuilder builder= new SAXBuilder( false );
      Document doc = builder.build( new BufferedInputStream( new ByteArrayInputStream( newText.getBytes() ) ) );
    } finally {
      if( is != null ) is.close();
    }
    */

  }

}


