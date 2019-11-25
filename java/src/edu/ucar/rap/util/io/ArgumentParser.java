// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//////////////////////////////////////////////////////////////////////////////
// File: ArgumentParser.java
// By David Leberknight
// This code may be freely distributed and reused by anyone, anytime.
// Useful for organizing command-line arguments for a Java application.
// Pass in main's String[] of args...  Assumes a command-line of the form:
// java pkg.appName optionOne=7 optionTwo=11 foo
// getOption( "optionOne" ) would return "7"
// hasOption( "foo" ) would return true
// Note: all argument keys are converted to lower case.
// For backward compatibility -bar=foo is also acceptable syntax

package edu.ucar.rap.util.io;
import java.util.*;

public class ArgumentParser extends Hashtable
{
  /**
   * @deprecated
   */
  private Vector params = new Vector();
  /**
   * @deprecated
   */
  private int paramIndex = 0; // goes along with deprecated methods

  /**
   * Parse the args...
   */
  public ArgumentParser( String[] args )
  {
    super();
    for( int i = 0; i < args.length; i++ )
    {
      int loc = args[i].indexOf("=");
      if( args[i].startsWith("-") )
      {
        String key = ( loc > 0 ) ? args[i].substring( 1, loc ) : args[i].substring( 1 );
        String value = ( loc > 0) ? args[i].substring( loc + 1 ) : "";
        put( key.toLowerCase(), value );
      }
      else
      {
        String key = ( loc > 0 ) ? args[i].substring( 0, loc ) : args[i];
        String value = ( loc > 0 ) ? args[i].substring( loc + 1 ) : "";
        put( key.toLowerCase(), value );

        // Deprecated usage:
        if( value.length() == 0 )
        {
          params.addElement( key );
        }
      }
    }
  }

  public boolean hasOption( String opt )
  {
    return containsKey( opt.toLowerCase() );
  }

  public String getOption( String opt )
  {
    return (String) get( opt.toLowerCase() );
  }

  /**
   * @deprecated
   */
  public int numParams()
  {
    return params.size();
  }

  /**
   * @deprecated
   */
  public String firstParam()
  {
    paramIndex = 0;
    return nextParam();
  }

  /**
   * @deprecated
   */
  public String nextParam()
  {
    if( paramIndex < params.size() )
    {
      return (String) params.elementAt( paramIndex++ );
    }
    return null;
  }
}



