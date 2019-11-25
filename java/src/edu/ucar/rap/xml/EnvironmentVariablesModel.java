// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:28:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.jdom2.Element;

import edu.ucar.rap.util.io.ArgumentParser;

/**
 * Do not use this class!  Use EnvironmentVariables.
 * This class exists as a programming convenience.
 * 
 * The vars map key should always be toLowerCased.
 * 
 */
public final class EnvironmentVariablesModel implements XMLizable
{
  private Map vars = new HashMap();
  
  /**
   * For debugging...
   */
  String dump() // package visibility
  {
    String dump = "Environment Variables :\n";
    Iterator it = vars.keySet().iterator();
    while( it.hasNext() )
    {
      String key = (String) it.next();
      String value = (String)vars.get( key );
      dump += key + "=" + value + "\n";
    }
    return dump;
  }
  
  String get( String varName, String defaultValue ) // package visibility
  {
    String val = null;
    // First, was it passed in on the command line?
    // Or was it in the XML config file?
    try
    {
      val = (String) vars.get( varName.toLowerCase() );
    }
    catch( Throwable ignore )
    {
    }
    // Is it a System property?
    if( val == null )
    {
      val = System.getProperty( varName, null );
    }
    // Is it a System property?
    if( val == null )
    {
      val = System.getProperty( varName.toLowerCase(), null );
    }
    // OK, take the default...
    if( val == null )
    {
      val = defaultValue;
    }
    return val;
  }
  
  /**
   * Initialize with main()'s command line args.
   * These name/value pairs override those from all other sources
   */
  void init( String[] args ) // package visibility
  {
    ArgumentParser ap = new ArgumentParser( args );
    Enumeration it = ap.keys();
    while( it.hasMoreElements() )
    {
      String key = (String) it.nextElement();
      String val = (String) ap.getOption( key );
      if( ! val.equals( "" ) )
      {
        vars.put( key.toLowerCase(), val );
      }
    }
  }
  
  /**
   * Create self from XML Element
   */
  public void initFromXML( Element ele ) throws Exception
  {
    List nameValuePairs = ele.getChildren( "nameValuePair" );
    Iterator it = nameValuePairs.iterator();
    while( it.hasNext() )
    {
      Element nameValuePairElement = (Element) it.next();
      try
      {
        String name = nameValuePairElement.getAttribute( "name" ).getValue();
        String value = nameValuePairElement.getAttribute( "value" ).getValue();
        vars.put( name.toLowerCase(), value );
      }
      catch( Throwable t )
      {
        //Log.error( "EnvironmentVariablesModel.initFromXML() - Unable to read XML config file." , t );
        t.printStackTrace();
      }
    }
  }
  
  /**
   * Add name value pair to map.
   * @param name
   * @param value
   */
  void put( String name, String value )
  {
    vars.put( name.toLowerCase(), value );
  }
  
  /**
   *Clear all environment variables. 
   */
  void clear()
  {
    vars.clear();
  }
  
  /**
   * This XML is read only (never called)
   */
  public Element toXML()
  {
    return null;
  }
}


