// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:50 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.misc;

/**
 * Exception indicating that a TaskQueue cannot execute the given task
 * @author Aaron Braeckel
 *
 */

public class ExecutionRejectedException extends RuntimeException
{

  public ExecutionRejectedException()
  {}

  public ExecutionRejectedException( String message ) {
    super( message );
  }

  public ExecutionRejectedException( String message, Throwable cause )
  {
    super( message, cause );
  }

  public ExecutionRejectedException( Throwable cause )
  {
    super( cause );
  }
}
