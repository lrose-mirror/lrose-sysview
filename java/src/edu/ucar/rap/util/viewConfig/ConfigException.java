// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:49:25 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.viewConfig;

/**
 * For exceptions associated with invalid view configuration states
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
 public class ConfigException extends Exception
 {
   public ConfigException(String msg)
   {
     super(msg);
   }

  public ConfigException( String msg, Throwable cause )
  {
    super( msg, cause );
  }
 }


