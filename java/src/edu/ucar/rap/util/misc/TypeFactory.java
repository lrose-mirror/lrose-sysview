// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.misc;

import java.util.Map;
import java.util.Hashtable;
import java.util.HashMap;

/**
 * Maps types (String keys) to Class objects, and on demand will instantiate a
 * new instance of a type.
 *
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public class TypeFactory
{
  private Map _typeToClassMap;

  /**
   *
   * @param synchronizedMap if true, this class will be thread-safe
   */
  public TypeFactory( boolean threadSafe )
  {
    if( threadSafe )
    {
      _typeToClassMap = new Hashtable();
    }
    else
    {
      _typeToClassMap = new HashMap();
    }
  }

  public void addType( String type, Class clazz )
  {
    //try instantiating a new instance and make sure it's a valid type before
    //we add a mapping to it
    try
    {
      clazz.newInstance();
    }
    catch (InstantiationException ex)
    {
      throw new RuntimeException( "Invalid type mapping: "+ type + ".  Error instantiating class "+
                              clazz.getName() + " with default constructor" );
    }
    catch (IllegalAccessException ex)
    {
      throw new RuntimeException( "Invalid type mapping: "+ type +
        ".  No public constructor for class "+ clazz.getName() );
    }
    _typeToClassMap.put( type, clazz );
  }

  /**
   * Create a new instance of the type
   * @param type
   * @return
   * @throws UnknownTypeException
   */
  public Object createType( String type )
      throws UnknownTypeException
  {
    Class theClass = (Class) _typeToClassMap.get( type );
    if( theClass == null )
    {
      throw new UnknownTypeException( type );
    }
    Object instance = null;
    try
    {
      instance = theClass.newInstance();
    }
    //the InstantiationException and IllegalAccessException should have been
    //tested for when adding the type, but print the stack trace anyway
    catch( Exception e )
    {
      throw new RuntimeException( e );
    }
    return instance;
  }

  public void setThreadSafe( boolean threadSafe )
  {
    //was previously set as threadsafe
    boolean usedToBeThreadSafe = _typeToClassMap instanceof Hashtable;

    //leave if we don't need to do any work
    if( _typeToClassMap != null )
    {
      if( usedToBeThreadSafe && threadSafe ||
         !usedToBeThreadSafe && !threadSafe )
      {
        return;
      }
    }

    //figure out what type we need to create
    Map newMap;
    if( threadSafe )
    {
      newMap = new Hashtable();
    }
    else
    {
      newMap = new HashMap();
    }
    //populate the new with the old if the old is not null
    if( _typeToClassMap != null )
    {
      newMap.putAll( _typeToClassMap );
    }
    _typeToClassMap = newMap;
  }
}
