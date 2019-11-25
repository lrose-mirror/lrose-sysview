// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:36 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import edu.ucar.rap.util.log.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.StringTokenizer;

/**
 * Singleton class to provide easy Java access to System environment variables.
 * 
 * The "name" in the name-value pair is not meant to be case sensitive!
 * Apparently, the value *can* be case sensitive.
 *
 * IMPORTANT: from main( String[] args ) you must call init ...
 * EnvironmentVariables.init( args );
 * OR, EnvironmentVariables.init();
 *
 * Then to get a value:
 * String varValue = EnvironmentVariables.get( varName );
 * OR, String varValue = EnvironmentVariables.get( varName, defaultValue );
 *
 * To use the command line to override properties, use name=value syntax
 * (no white space), like this:
 * java -Dfoo=bar -Dabc=123 myApplication foo=barf x=y
 * Note that the -Dfoo=bar syntax is a Java trick to set a System property foo,
 * and the x=y syntax is what I'm calling a command line argument (in args).
 * System.getProperty( "foo" ) will return "bar"
 * EnvironmentVariables.get( "foo" ) will return "barf"
 * EnvironmentVariables.get( "abc" ) will return "123"
 *
 * Here's the XML file format:
 * <?xml version="1.0" encoding="UTF-8" ?>
 * <EnvVars className="edu.ucar.rap.xml.EnvironmentVariablesModel" >
 *   <nameValuePair name="foo" value="barxml" > </nameValuePair>
 * </EnvVars>
 *
 * Here's the Perl script to create the XML file:
 * #!/usr/bin/perl -w -P
 * use strict;
 * printf("<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n");
 * printf(" <EnvVars className=\"edu.ucar.rap.xml.EnvironmentVariablesModel\" >\n");
 * my ($name,$value);
 * while(($name, $value) = each (%ENV))
 * {
 *     printf("  <nameValuePair name=\"$name\" value=\"$value\" >
 *     </nameValuePair>\n");
 * }
 * printf("</EnvVars>\n");
 * exit 1;
 */
public class EnvironmentVariables
{
  // xmlFilePath can be set, do so before calling init() or init( args )
  private static String xmlFilePath;
  private static String xmlFilePathAlternate;
  private static String xmlFile = "env_vars.xml";
  private static String textFile = "env_vars.txt";
  private static String webstartXmlFile = "" + xmlFile;
  private static EnvironmentVariablesModel model = new EnvironmentVariablesModel(); // The data
  private static String fileMode = null;
  
  private static boolean debug = false;
  
  public static final String FILE_MODE_XML  = "File Mode XML";
  public static final String FILE_MODE_TEXT = "File Mode Text";
  static final String xmlFilePath4DWX = "/home/4dwx";
  static final String kPathSeparator = System.getProperty( "file.separator" );


  static {
    //if (debug) System.out.println("EnvironmentVariables: static xmlFile=" + xmlFile);
    //Look for 1) user.home directory and 2) alternate directory.
    //The alternate directory could be the user home directory for "4dwx" or "/home/4dwx".
    //Note: The home directory for tomcat would be "/opt/tomcat" not "home/tomcat".
    // So added "/home/4dwx".
    xmlFilePath = System.getProperty( "user.home" );
    xmlFilePathAlternate = new File(xmlFilePath).getParent()
        + kPathSeparator  +  "4dwx";
    if (!new File(xmlFilePathAlternate).exists()) {
      xmlFilePathAlternate = xmlFilePath4DWX;
    }
    if (debug) {
      System.out.println("EnvironmentVariables:\n\txmlFilePath=[" + xmlFilePath
          + "]\n\txmlFilePathAlternate=[" + xmlFilePathAlternate + "}");
    }
  }
  /**
   * Private! Use static method.
   */
  private EnvironmentVariables()
  {
  }
  
  /**
   * For debugging...
   */
  public static String dump()
  {
    return model.dump();
  }
  
  /**
   * Get the value of the given environment, system, or command line variable.
   */
  public static String get( String varName )
  {
    return get( varName, null );
  }
  
  /**
   * Get the value of the given environment, system, or command line variable.
   * Use the given default value, if no other value is found.
   */
  public static String get( String varName, String defaultValue )
  {
    return model.get( varName, defaultValue );
  }
  
  private static URL getXMLFileURL()
  throws Exception
  {
    //final String methodName = "EnvironmentVariables.getXMLFileURL() ";
    //Try to load envar xml file from local file system.
    String fullPath = createFullPath( xmlFilePath, xmlFile );
    URL xmlFileUrl = new URL( "file", null, 0, fullPath );
    
    if( new File( fullPath ).exists() )
    {
      fileMode = FILE_MODE_XML;
      return xmlFileUrl;
    }
    else if (!xmlFilePath.equals(xmlFilePathAlternate)) {
      fullPath = createFullPath( xmlFilePathAlternate, xmlFile );
      if( new File( fullPath ).exists() )
      {
        fileMode = FILE_MODE_XML;
        xmlFileUrl = new URL( "file", null, 0, fullPath );
        return xmlFileUrl;
      }
    }
    
    //There is no envar xml file in local file system, so try to load it from the webstart jar.
    try
    {
      xmlFileUrl = EnvironmentVariables.class.getClassLoader().getResource( webstartXmlFile );
      if( xmlFileUrl != null )
      {
        fileMode = FILE_MODE_XML;
        return xmlFileUrl;
      }
    }
    catch ( Throwable ignore )
    {
      /* This does not work on PDA */
    }
    
    //Still no local or webstart envar xml file, so try to load the "text file"
    fullPath = createFullPath(  xmlFilePath, textFile );
    if( new File( fullPath ).exists() )
    {
      fileMode = FILE_MODE_TEXT;
      xmlFileUrl = new URL( "file", null, 0, fullPath );
      return xmlFileUrl;
    }
    else if (!xmlFilePath.equals(xmlFilePathAlternate)) {
      fullPath = createFullPath( xmlFilePathAlternate, textFile );
      if( new File( fullPath ).exists() )
      {
        fileMode = FILE_MODE_TEXT;
        xmlFileUrl = new URL( "file", null, 0, fullPath );
        return xmlFileUrl;
      }
    }
    
    //Exhausted all possibilities so log error.
    StringBuffer warnMessage = new StringBuffer(1024);
    warnMessage.append( "Could not any find environment variables file.\n" );
    if( xmlFile != null )
    {
      warnMessage.append("Check " + createFullPath( xmlFilePath, xmlFile ));
      if (!xmlFilePath.equals(xmlFilePathAlternate)) {
        warnMessage.append(" or " + createFullPath( xmlFilePathAlternate, xmlFile ));
      }
      warnMessage.append("\n");
    }
    
    if( xmlFile == null )
    {
      warnMessage.append( "Could not find XML file (XML file is null)\n" );
    }
    Log.warning( warnMessage.toString(), null );
    
    return xmlFileUrl;
  }
  
  private static String createFullPath( String path, String file )
  {
    char separator = kPathSeparator.charAt( 0 );
    path = path.replace( '/', separator );
    path = path.replace( '\\', separator );
    if( path.charAt( path.length() -1 ) != separator )
    {
      path = path + separator;
    }
    return path + file;
  }
  
  /**
   * Initialize EnvironmentVariables from an XML file.
   * The idea is that the XML file is created from a Perl script
   * that whirls through all the Unix environment variables in a given Shell.
   * This way, the XML file contains a dump of the shell's env. vars,
   * and so now we can easily get at them from Java...
   */
  public static void init()
  {
    try
    {
      URL url = getXMLFileURL();
      
      if( url == null )
      {
        return;
      }
      else if( fileMode == null )
      {
        return;
      }
      else if( fileMode.equals( FILE_MODE_XML ) )
      {
        
        model = (EnvironmentVariablesModel) XMLFactory.readFile( url, false );
        if( model == null )
        {
          // Unable to read XML file
          Log.warning( "EnvironmentVaraibles init() Unable to read XML file.", null );
          model = new EnvironmentVariablesModel();
        }
      }
      else if( fileMode.equals( FILE_MODE_TEXT ) )
      {
        model = makeModelFromText( url );
        if( model == null )
        {
          // Unable to read text file
          Log.warning( "EnvironmentVariables.init() Unable to read text file.", null );
          model = new EnvironmentVariablesModel();
        }
      }
    }
    catch( Throwable t )
    {
      System.out.println( "EnvironmentVaraibles init() ERROR!!!" );
      t.printStackTrace();
    }
  }
  
  private static EnvironmentVariablesModel makeModelFromText( URL textFileUrl )
  {
    BufferedReader            in = null;
    try
    {
      in                              = new BufferedReader( new InputStreamReader( textFileUrl.openStream() ) );
      String                    line  = null;
      EnvironmentVariablesModel model = new EnvironmentVariablesModel();
      
      while( ( line = in.readLine() ) != null )
      {
        try
        {
          StringTokenizer tokens = new StringTokenizer( line, "=" );
          String          name   = tokens.nextToken();
          String          value  = tokens.nextToken();
          
          model.put( name, value );
        }
        catch( Throwable t )
        {
          Log.warning( "Unable to parse line in text env_vars: " + line, null );
        }
      }
      
      return model;
    }
    catch( Throwable t )
    {
      Log.error( "Could not read env_vars.txt", t );
      return null;
    }
    finally
    {
      if (in != null)
      {
        try
        {
          in.close();
        }
        catch (IOException e)
        {
          if (textFileUrl != null)
            Log.error( "Could not close file handle on file " + textFileUrl.toString(), e );
        }
      }
    }
  }
  
  /**
   * Initialize EnvironmentVariables with main()'s command line args.
   * Assume an arg in the String[] looks like: name=value
   * For example: java myApp foo=bar x=y
   */
  public static void init( String[] args )
  {
    init();
    model.init( args );
  }
  
  public static void put( String name, String value )
  {
    model.put( name, value );
  }
  
  /**
   * Set the XML file for testing.  The default should work for deployment
   */
  public static void setXmlFile( String xmlFile )
  {
    EnvironmentVariables.xmlFile = xmlFile;
  }
  
  /**
   * Set the XML file path for testing.  The default should work for deployment
   */
  public static void setXmlFilePath( String xmlFilePath )
  {
    EnvironmentVariables.xmlFilePath = xmlFilePath;
  }
  
  public static void clear()
  {
    model.clear();
  }
  
  /**
   * Test main
   */
  public static void main( String[] args )
  {
    try
    {
      EnvironmentVariables.setXmlFile( "envvars.xml" );
      EnvironmentVariables.setXmlFilePath( "." );
      EnvironmentVariables.init( args );
      System.out.println( EnvironmentVariables.dump() );
    }
    catch( Throwable t )
    {
      t.printStackTrace();
    }
  }
}


