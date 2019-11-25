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
import edu.ucar.rap.util118.DataInconsistentException;


/********************************************************************
 * Class representing a DS File I/O fwrite message.  The DS File I/O protocol
 * is described in <dsserver/DsFileIoMsg.hh>.
 *
 * @author Nancy Rehak
 */

public class FwriteMsg extends DsFileIoMsg
{
  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates an fwrite message with the given information.
   *
   * @param  data      the data to write.
   * @param  elem_size the size of each element in the data.
   * @param  num_elem  the number of elements in the data.
   */

  public FwriteMsg(byte[] data,
		   int elem_size,
		   int num_elem)
  {
    super(DsFileIoMsg.FWRITE_SUBTYPE);

    // Make sure the data is consistent

    if (data.length != elem_size * num_elem)
      throw(new DataInconsistentException("data contains " + data.length +
	" bytes, but " + num_elem + " elements of size " + elem_size +
	" specified"));
    
    // Add the file information part to the message

    FileInfo info = new FileInfo();
    
    info.setElementSize(elem_size);
    info.setNElements(num_elem);
    
    addPart(new DsMsgPart(DsFileIoMsg.INFO_PART, info.getBytes()));
    
    // Add the data part

    addPart(new DsMsgPart(DsFileIoMsg.DATA_PART, data));
  }

  /************************************
   * Creates an fwrite message from data read from the given input
   * stream
   *
   * @param  stream    stream for reading the data.
   *
   * @exception IOException if there is a problem with the stream.
   */

  public FwriteMsg(CSerializableInputStream stream)
    throws IOException
  {
    super(stream);
  }

}  /* endclass - FwriteMsg */
