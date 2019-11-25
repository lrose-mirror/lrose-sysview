// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver.dsfileio;

import java.io.IOException;

import edu.ucar.rap.didss.DsMsgPart;

import edu.ucar.rap.util118.CSerializableInputStream;


/********************************************************************
 * Class representing a DS File I/O return message.  The DS File I/O protocol
 * is described in <dsserver/DsFileIoMsg.hh>.
 *
 * @author Nancy Rehak
 */

public class ReturnMsg extends DsFileIoMsg
{
  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a return message with the given information.
   *
   * @param  msg_subtype    the subtype of the original message
   *                           that this message is the return to.
   * @param  info           current file information to return to
   *                           the client.
   * @param  error_occurred flag indicating that an error occurred
   *                           when processing the request.
   * @param  error_string   the error string to send back to the
   *                           client.  This string will only be
   *                           sent back to the client if error_occurred
   *                           is set to true.  Note that this can be
   *                           null even if error_occurred is true.  That
   *                           just means that we flag an error but there
   *                           is no string to display for this error.
   * @param  data           the file data to return to the client.
   */

  public ReturnMsg(int msg_subtype,
		   FileInfo info,
		   boolean error_occurred,
		   String error_string,
		   byte[] data)
  {
    super(DsFileIoMsg.RETURN_SUBTYPE);

    // The return message mode value indicates the subtype of the
    // message we are replying to.

    setMode(msg_subtype);
    
    // We indicate in the flags field whether an error occurred.

    if (error_occurred)
      setFlags(1);
    
    // Add the file information to the reply

    if (info == null)
    {
      FileInfo null_info = new FileInfo();
      
      addPart(new DsMsgPart(DsFileIoMsg.INFO_PART,
			    null_info.getBytes()));
    }
    else
      addPart(new DsMsgPart(DsFileIoMsg.INFO_PART,
			    info.getBytes()));
    
    // Add the error string to the message

    if (error_occurred && error_string != null)
    {
      String error_c_string = error_string + "\0";
      
      addPart(new DsMsgPart(DsFileIoMsg.ERRORSTR_PART,
			    error_c_string.getBytes()));
    }
    
    // Add the data part to the message

    if (data != null)
    {
      addPart(new DsMsgPart(DsFileIoMsg.DATA_PART,
			    data));
    }
    
  }

  /************************************
   * Creates a return message from data read from the given input
   * stream
   *
   * @param  stream    stream for reading the data.
   *
   * @exception IOException if there is a problem with the stream.
   */

  public ReturnMsg(CSerializableInputStream stream)
    throws IOException
  {
    super(stream);
  }

}  /* endclass - ReturnMsg */
