// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:3:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.io.InputStream;
import java.io.IOException;


/***************************************************************
 * Class representing a server mapper reply message.
 *
 * @author Nancy Rehak
 */

public class ServmapReply extends Servmap
{
  /**
   * Number of extra bytes in the server mapper reply message that
   * must be read off of the input stream.
   */

  private static final int NUM_EXTRA = 16;

  /**
   * Request return code.
   */

  private int _returnCode;

  /**
   * The number of servers registered with the server mapper
   * which match the request.  This number of ServmapInfo objects
   * follow the ServmapReply object on the input stream.
   *
   * @see edu.ucar.rap.tools.ServmapInfo
   * @see edu.ucar.rap.tools.ServmapInfoList
   */

  private int _nServers;


  /***********************
   * Constructs a ServmapReply object from the information on the
   * given input stream.  This input stream is generally a socket
   * connection with a server mapper.
   *
   * @param stream    InputStream object representing the connection
   *                    with the server mapper.
   *
   * @exception IOException
   *                  if there is any error getting the reply data
   *                    from the input stream.
   */

  public ServmapReply(CSerializableInputStream stream) throws IOException
  {
    _returnCode = stream.readInt();
    _nServers = stream.readInt();

    // Pull the "extra" bytes off of the stream

    byte extra;

    for (int i = 0; i < NUM_EXTRA; i++)
      extra = stream.readByte();

  }


  ////////////////////
  // Access methods //
  ////////////////////

  /**
   * Returns the number of servers in the reply.  This is the number
   * of ServmapInfo objects following the ServmapReply object on the
   * input stream.
   *
   * @see edu.ucar.rap.util118.ServmapInfo
   * @see edu.ucar.rap.util118.ServmapInfoList
   */

  public int getNServers()
  {
    return(_nServers);
  }

}  // end of class ServmapReply
