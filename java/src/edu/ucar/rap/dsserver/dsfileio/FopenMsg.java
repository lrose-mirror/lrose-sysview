// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:28 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver.dsfileio;

import java.io.IOException;

import edu.ucar.rap.didss.DsMsgPart;

import edu.ucar.rap.dsserver.DsServerMsg;

import edu.ucar.rap.util118.CSerializableInputStream;


/********************************************************************
 * Class representing a DS File I/O fopen message.  The DS File I/O protocol
 * is described in <dsserver/DsFileIoMsg.hh>.
 *
 * @author Nancy Rehak
 */

public class FopenMsg extends DsFileIoMsg
{
  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates an fopen message with the given information.
   *
   * @param  url     the URL of the file to open.
   * @param  mode    the mode to use when opening the file, can be
   *                    "w" for write or anything else for read.
   */

  public FopenMsg(String url,
		  String mode)
  {
    super(DsFileIoMsg.FOPEN_SUBTYPE);

    // Set the message category based on the mode.

    if (mode.charAt(0) == 'w')
      setCategory(DsServerMsg.START_PUT_CATEGORY);
    else
      setCategory(DsServerMsg.START_GET_CATEGORY);
    
    // Add the URL part to the message

    String url_c_string = url + "\0";
    
    addPart(new DsMsgPart(DsFileIoMsg.URL_PART,
			  url_c_string.getBytes()));
    
    // Add the mode part to the message

    String mode_c_string = mode + "\0";
    
    addPart(new DsMsgPart(DsFileIoMsg.MODE_PART,
			  mode_c_string.getBytes()));
    
  }

  /************************************
   * Creates an fopen message from data read from the given input
   * stream
   *
   * @param  stream    stream for reading the data.
   *
   * @exception IOException if there is a problem with the stream.
   */

  public FopenMsg(CSerializableInputStream stream)
    throws IOException
  {
    super(stream);
  }

}  /* endclass - FopenMsg */
