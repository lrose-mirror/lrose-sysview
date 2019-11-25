// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:3:32 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.io.InputStream;
import java.io.IOException;


/***************************************************************
 * Class representing a process mapper reply message.
 *
 * @author Nancy Rehak
 */

public class ProcmapReply extends Procmap
{
  /**
   * Number of seconds the process mapper has been running.
   */

  private int _uptime;

  /**
   * Request return code.
   */

  private int _returnCode;

  /**
   * The number of processes registered with the process mapper
   * which match the request.  This number of ProcmapInfo objects
   * follow the ProcmapReply object on the input stream.
   *
   * @see edu.ucar.rap.tools.ProcmapInfo
   * @see edu.ucar.rap.tools.ProcmapInfoList
   */

  private int _nProcesses;


  /***********************
   * Constructs a ProcmapReply object from the information on the
   * given input stream.  This input stream is generally a socket
   * connection with a process mapper.
   *
   * @param stream    InputStream object representing the connection
   *                    with the process mapper.
   *
   * @exception IOException
   *                  if there is any error getting the reply data
   *                    from the input stream.
   */

  public ProcmapReply(CSerializableInputStream stream) throws IOException
  {
    _uptime = stream.readInt();
    _returnCode = stream.readInt();
    _nProcesses = stream.readInt();

    int spare = stream.readInt();

  }


  ////////////////////
  // Access methods //
  ////////////////////

  /**
   * Returns the number of processes in the reply.  This is the number
   * of ProcmapInfo objects following the ProcmapReply object on the
   * input stream.
   *
   * @see edu.ucar.rap.util118.ProcmapInfo
   * @see edu.ucar.rap.util118.ProcmapInfoList
   */

  public int getNProcesses()
  {
    return(_nProcesses);
  }

}  // end of class ProcmapReply
