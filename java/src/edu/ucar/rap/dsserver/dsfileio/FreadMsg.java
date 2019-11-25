// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver.dsfileio;

import java.io.IOException;

import edu.ucar.rap.didss.DsMsgPart;

import edu.ucar.rap.util118.CSerializableInputStream;


/********************************************************************
 * Class representing a DS File I/O fread message.  The DS File I/O protocol
 * is described in <dsserver/DsFileIoMsg.hh>.
 *
 * @author Nancy Rehak
 */

public class FreadMsg extends DsFileIoMsg
{
  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates an fread message with the given information.
   *
   * @param  elem_size    the size in bytes of the elements to read
   *                         from the file.
   * @param  num_elem     the number of elements to read from the file.
   */

  public FreadMsg(int elem_size, int num_elem)
  {
    super(DsFileIoMsg.FREAD_SUBTYPE);

    // Add the file information part to the message

    FileInfo info = new FileInfo();
    
    info.setElementSize(elem_size);
    info.setNElements(num_elem);
    
    addPart(new DsMsgPart(DsFileIoMsg.INFO_PART,
			  info.getBytes()));
    
  }

  /************************************
   * Creates an fread message from data read from the given input
   * stream
   *
   * @param  stream    stream for reading the data.
   *
   * @exception IOException if there is a problem with the stream.
   */

  public FreadMsg(CSerializableInputStream stream)
    throws IOException
  {
    super(stream);
  }

}  /* endclass - FreadMsg */
