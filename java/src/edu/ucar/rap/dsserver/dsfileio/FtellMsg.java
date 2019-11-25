// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:32 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver.dsfileio;

import java.io.IOException;

import edu.ucar.rap.didss.DsMsgPart;

import edu.ucar.rap.util118.CSerializableInputStream;


/********************************************************************
 * Class representing a DS File I/O ftell message.  The DS File I/O protocol
 * is described in <dsserver/DsFileIoMsg.hh>.
 *
 * @author Nancy Rehak
 */

public class FtellMsg extends DsFileIoMsg
{
  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates an ftell message with the given information.
   */

  public FtellMsg()
  {
    super(DsFileIoMsg.FTELL_SUBTYPE);

  }

  /************************************
   * Creates an ftell message from data read from the given input
   * stream
   *
   * @param  stream    stream for reading the data.
   *
   * @exception IOException if there is a problem with the stream.
   */

  public FtellMsg(CSerializableInputStream stream)
    throws IOException
  {
    super(stream);
  }

}  /* endclass - FtellMsg */
