// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:39 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver.dsfileio;

import java.io.IOException;

import edu.ucar.rap.didss.DsMsgPart;

import edu.ucar.rap.util118.CSerializableInputStream;


/********************************************************************
 * Class representing a DS File I/O fseek message.  The DS File I/O protocol
 * is described in <dsserver/DsFileIoMsg.hh>.
 *
 * @author Nancy Rehak
 */

public class FseekMsg extends DsFileIoMsg
{
  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates an fseek message with the given information.  The fseek
   * message mirrors the fseek UNIX command.
   *
   * @param  offset   offset for seek.
   * @param  whence   file position from which to interpret the offset.
   *                     Can be SEEK_SET, SEEK_END or SEEK_CUR.
   *
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_SET
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_END
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_CUR
   */

  public FseekMsg(int offset, int whence)
  {
    super(DsFileIoMsg.FSEEK_SUBTYPE);

    // Add the file information part to the message

    FileInfo info = new FileInfo();
    
    info.setOffset(offset);
    info.setWhence(whence);
    
    addPart(new DsMsgPart(DsFileIoMsg.INFO_PART,
			  info.getBytes()));
    
  }

  /************************************
   * Creates an fseek message from data read from the given input
   * stream
   *
   * @param  stream    stream for reading the data.
   *
   * @exception IOException if there is a problem with the stream.
   */

  public FseekMsg(CSerializableInputStream stream)
    throws IOException
  {
    super(stream);
  }

}  /* endclass - FseekMsg */
