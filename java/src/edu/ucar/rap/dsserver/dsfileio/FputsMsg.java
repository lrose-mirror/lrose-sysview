// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:34 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver.dsfileio;

import java.io.IOException;

import edu.ucar.rap.didss.DsMsgPart;

import edu.ucar.rap.util118.CSerializableInputStream;
import edu.ucar.rap.util118.DataInconsistentException;


/********************************************************************
 * Class representing a DS File I/O fputs message.  The DS File I/O protocol
 * is described in <dsserver/DsFileIoMsg.hh>.
 *
 * @author Nancy Rehak
 */

public class FputsMsg extends DsFileIoMsg
{
  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates an fputs message with the given information.
   *
   * @param  data      the data to write.
   * @param  elem_size the size of each element in the data.
   * @param  num_elem  the number of elements in the data.
   */

  public FputsMsg(String string)
  {
    super(DsFileIoMsg.FPUTS_SUBTYPE);

    // Add the data string part

    String c_string = string + "\0";
    
    addPart(new DsMsgPart(DsFileIoMsg.DATA_PART, c_string.getBytes()));
  }

  /************************************
   * Creates an fputs message from data read from the given input
   * stream
   *
   * @param  stream    stream for reading the data.
   *
   * @exception IOException if there is a problem with the stream.
   */

  public FputsMsg(CSerializableInputStream stream)
    throws IOException
  {
    super(stream);
  }

}  /* endclass - FputsMsg */
