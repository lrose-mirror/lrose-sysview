// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:1:43 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.transfer;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * @author braeckel
 *         Date Jul 10, 2006
 */
public class CopyUtils
{
  public static Object copyNullSafe( Copyable orig, CopySettings settings ) throws Exception
  {
    if( orig == null )
    {
      return null;
    }
    return orig.copy( settings );
  }

  /**
   * If the original object is null, will return null.  Uses reflection to check if
   * the instance has a public clone method.  If so, it will return the result of that
   * method.  Otherwise an Exception is thrown.  If there is anything thrown during the
   * execution of
   * @param orig
   * @throws RuntimeException if the object to be cloned does not implement a public
   * clone() method
   */
  public static Object cloneNullSafe( Object orig ) throws RuntimeException
  {
    if( orig == null )
    {
      return null;
    }
    try
    {
      Method cloneMethod = orig.getClass().getMethod( "clone", new Class[0] );
      return cloneMethod.invoke( orig, new Object[0] );
    }
    catch( NoSuchMethodException e )
    {
      throw new RuntimeException( "Public clone method not found on class "+orig.getClass() );
    }
    catch( IllegalAccessException e )
    {
      throw new RuntimeException( "Public clone method not found on class "+orig.getClass() );
    }
    //strip the wrapping Exception out
    catch( InvocationTargetException e )
    {
      throw (RuntimeException)e.getCause();
    }
  }
}
