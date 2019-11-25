// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:36 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver.dsfileio;

import java.io.IOException;

import edu.ucar.rap.didss.DsMsgPart;

import edu.ucar.rap.util118.CSerializableInputStream;


/********************************************************************
 * Class representing a DS File I/O fgets message.  The DS File I/O protocol
 * is described in <dsserver/DsFileIoMsg.hh>.
 *
 * @author Nancy Rehak
 */

public class FgetsMsg extends DsFileIoMsg
{
  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates an fgets message with the given information.
   *
   * @param  max_length    maximum string length to return from the file.
   */

  public FgetsMsg(int max_length)
  {
    super(DsFileIoMsg.FGETS_SUBTYPE);

    // Add the file information part to the message

    FileInfo info = new FileInfo();
    
    info.setElementSize(max_length);
    
    addPart(new DsMsgPart(DsFileIoMsg.INFO_PART,
			  info.getBytes()));
    
  }

  /************************************
   * Creates an fgets message from data read from the given input
   * stream
   *
   * @param  stream    stream for reading the data.
   *
   * @exception IOException if there is a problem with the stream.
   */

  public FgetsMsg(CSerializableInputStream stream)
    throws IOException
  {
    super(stream);
  }

}  /* endclass - FgetsMsg */
