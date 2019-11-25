// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;

import java.util.*;

/**
 * Title:        Custom Query Tool (CQT)
 * Description:
 * Company:      NCAR/RAP
 * @author
 * @version $Id: ListEditValue.java,v 1.5 2012/09/25 16:51:55 gaydos Exp $
 */

public class ListEditValue
{
  private boolean[] booleanValues;
  private Object[]  stringValues;

  public ListEditValue( Object[] stringValues, Object defaultValues )
  {
    booleanValues = new boolean[ stringValues.length ];
    this.stringValues = stringValues;
    setValue( defaultValues.toString() );
  }

  public boolean[] getBooleanValues()
  {
    return booleanValues;
  }

  public void setValue( String stringValue )
  {
    StringTokenizer tokens = new StringTokenizer( stringValue, ", " );

    for( int i = 0; i < booleanValues.length; i++ )
    {
      booleanValues[i] = false;
    }

    while( tokens.hasMoreTokens() )
    {
      String nextToken = tokens.nextToken();

      for( int i = 0; i < stringValues.length; i++ )
      {
        if( stringValues[i].toString().equals( nextToken ) )
        {
          booleanValues[i] = true;
        }
      }
    }
  }

  public void setValue( String stringValue, boolean booleanValue )
  {
    for( int i = 0; i < stringValues.length; i++ )
    {
      if( stringValues[i].toString().equals( stringValue ) )
      {
        booleanValues[i] = booleanValue;
      }
    }
  }

  public boolean getValue( String stringValue )
  {
    for( int i = 0; i < stringValues.length; i++ )
    {
      if( stringValues[i].toString().equals( stringValue ) )
      {
        return booleanValues[i];
      }
    }

    return false;
  }

  public String toString( )
  {
    String s = "";

    for( int i = 0; i < booleanValues.length; i++ )
    {
      if( booleanValues[i] )
      {
        s += stringValues[i].toString() + ", ";
      }
    }

    if( s.length() > 0 )
    {
      return s.substring( 0, s.length() - 2 );
    }

    return s;
  }
}


