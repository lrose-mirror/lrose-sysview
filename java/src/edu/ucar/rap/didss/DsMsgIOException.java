// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:14:32 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.didss;

import java.io.IOException;

/**
 * A subclass of IOException which holds the specific DsMsgPart._dataTypes associated with the IOException.
 *
 * @author margolis@ucar.edu
 * @version 1.0
 * @see edu.ucar.rap.dsserver.Communicator.ensureNoErrorsInReply
 */
public class DsMsgIOException extends IOException
{
  private int[] _errorDataTypes = new int[0];

  public DsMsgIOException( int[] errorDataTypes )
  {
    super();
    _errorDataTypes = errorDataTypes;
  }

  public DsMsgIOException( String msg, int[] errorDataTypes )
  {
    super( msg );
    _errorDataTypes = errorDataTypes;
  }

  public int[] getErrorDataTypes()
  {
    return _errorDataTypes;
  }
}
