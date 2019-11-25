// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:25 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//////////////////////////////////////////////////////////////////////////////
// File: javaUtils.log.ObjectParser.java
// By David Leberknight
// This code may be freely distributed and reused by anyone, anytime.
// Note: This object parser must obey the attribute visibility rules of Java.
// Therefore, it can never look at the private attributes of other classes.
// It can look at protected attributes of a class only if it is in the same
// package.  For debugging purposes, it might be worthwhile to move this
// class into a different package in order to see protected attributes.

package edu.ucar.rap.util.io;
import edu.ucar.rap.util.log.Log;

public class ObjectParser
{
  private static final String pad = "  ";
  private static int level = -2;

  public static String parseObj( Object obj )
  {
    StringBuffer resultString = new StringBuffer( "" );
    StringBuffer head = new StringBuffer( "" );
    level += 2;

    for( int i = 0; i < level; i++ )
    {
      head.append( pad );
    }

    if( obj != null )
    {
      Class cls = obj.getClass();
      resultString.append( head + "Object of class : " + cls.getName() + "\n" );

      while( cls != null )
      {
        parseIt( resultString, head, cls, obj );
        cls = cls.getSuperclass();
      }
    }
    else
    {
      resultString.append( head + "null\n" );
    }
    level -= 2;
    return resultString.toString();
  }

  private static void parseIt( StringBuffer resultString, StringBuffer head,
    Class cls, Object obj )
  {
    java.lang.reflect.Field[] flds = cls.getDeclaredFields();

    for( int i = 0; i < flds.length; i++ )
    {
      Object o = null;
      boolean tryToParse = true;

      if( java.lang.reflect.Modifier.isPrivate( flds[i].getModifiers() ) )
      {
        resultString.append( head + flds[i].getName() + " : PRIVATE ATTRIBUTE\n" );
        tryToParse = false;
      }
      else if( java.lang.reflect.Modifier.isProtected( flds[i].getModifiers() ) )
      {
        // See if we are in the same package as this attribute
        // so maybe we can parse it...
        try
        {
          flds[i].get( obj );
        }
        catch( java.lang.IllegalAccessException e )
        {
          resultString.append( head + flds[i].getName() + " : PROTECTED ATTRIBUTE\n" );
          tryToParse = false;
        }
      }
      if( tryToParse )
      {
        try
        {
          if( flds[i].getType().isPrimitive() )
          {
            if( flds[i].get( obj ) instanceof Integer )
            {
              resultString.append( head + flds[i].getName() + " =: " +
                flds[i].getInt( obj ) + "\n" );
            }
            else
            {
              if( flds[i].get( obj ) instanceof Float )
              {
                resultString.append( head + flds[i].getName() + " =: " +
                  flds[i].getFloat( obj ) + "\n" );
              }
              else
              {
                if( flds[i].get( obj ) instanceof Double )
                {
                  resultString.append( head + flds[i].getName() + " =: " +
                    flds[i].getDouble( obj ) + "\n" );
                }
                else
                {
                  resultString.append( head +flds[i].getName() + " =: " +
                    flds[i].get( obj ) + "\n" );
                }
              }
            }
          }
          else // not primative
          {
            o = flds[i].get( obj );

            if( flds[i].getType().isArray() )
            {
              if( o != null )
              {
                if( java.lang.reflect.Array.get( o, 0 ) instanceof Byte )
                {
                  resultString.append( head + flds[i].getName() + " =: 0x" +
                    makeHexString( (byte[]) o ) + "\n" );
                }
                else
                {
                  resultString.append( head + flds[i].getName() + "::\n" );
                  resultString.append( ObjectParser.parseArray( o ) );
                }
              }
            }
            else // not array []
            {
              if( o instanceof java.lang.String )
              {
                resultString.append( head + flds[i].getName() + " =: '" +
                  o.toString() + "'\n" );
              }
              else if( o instanceof java.util.Vector )
              {
                if( o != null )
                {
                  resultString.append( head + flds[i].getName() + "::\n" );
                  resultString.append(
                    ObjectParser.parseVector( (java.util.Vector) o ) );
                }
              }
              else // Some other class...
              {
                resultString.append( head + flds[i].getName() + "::\n" );
                resultString.append( ObjectParser.parseObj( o ) );
              }
            }
          }
        }
        catch( Throwable thr )
        {
          Log.error( "parseIt() : ", thr );
        }
      }
    }
  }

  private static String parseArray( Object obj )
  {
    StringBuffer resultString = new StringBuffer( "" );
    StringBuffer head = new StringBuffer( "" );
    try
    {
      level += 1;

      for( int i = 0; i < level; i++ )
      {
        head.append( pad );
      }

      for( int i = 0; i < java.lang.reflect.Array.getLength( obj ); i++ )
      {
        resultString.append( head + "["+i+"]\n"+
          ObjectParser.parseObj( java.lang.reflect.Array.get( obj, i ) ) );
      }
    }
    catch( Throwable thr )
    {
      Log.error( "Parsing Array : ", thr );
    }

    level -= 1;
    return resultString.toString();
  }

  private static String parseVector( java.util.Vector v )
  {
    StringBuffer resultString = new StringBuffer( "" );
    StringBuffer head = new StringBuffer( "" );
    try
    {
      level += 1;

      for( int i = 0; i < level; i++ )
      {
        head.append( pad );
      }

      for( int i = 0; i < v.size(); i++ )
      {
        resultString.append( head + ".elementAt(" + i + ")\n"+
          ObjectParser.parseObj( v.elementAt( i ) ) );
      }
    }
    catch( Throwable thr )
    {
      Log.error( "Parsing Vector : ", thr );
    }

    level -= 1;
    return resultString.toString();
  }

  public final static String makeHexString( byte[] raw )
  {
    String byteString = new String( "" );
    int highRaw;
    int lowRaw;
    int low7bits;
    int top1bit;
    for( int i = 0; i < raw.length; i++ )
    {
      // The Java type, byte, is signed.  Go figure.
      low7bits = (int) raw[i] & 127;
      top1bit = (int) raw[i] & 128;
      lowRaw = (int) raw[i] & 15;
      if( top1bit == 128 )
      {
        highRaw = ( low7bits + 128 ) / 16;
      }
      else
      {
        highRaw = low7bits / 16;
      }
      byteString += Integer.toHexString( highRaw ) + Integer.toHexString( lowRaw );
    }
    return byteString;
  }
}


