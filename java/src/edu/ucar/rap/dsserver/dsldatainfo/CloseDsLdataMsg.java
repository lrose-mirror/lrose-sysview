/**=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 ** Copyright UCAR (c) 2005 - 2012
 ** University Corporation for Atmospheric Research(UCAR)
 ** National Center for Atmospheric Research(NCAR)
 ** Research Applications Laboratory(RAL)
 ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
 *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 * Created by gaydos on 3/1/13
 */
package edu.ucar.rap.dsserver.dsldatainfo;

import edu.ucar.rap.didss.DsMsgPart;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * This class closes a DsLdataServer message exchange
 */
public class CloseDsLdataMsg extends DsLdataMsg
{

  /**
   * Constructor
   */
  public CloseDsLdataMsg()
  {
    super( DsLdataMsg.DS_LDATA_CLOSE );
    try
    {
      addPart( new DsMsgPart( DsLdataMsg.DS_LDATA_ARGS_XML_ID, getBytes( ) ) );
    }
    catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Gets the message information in byte array format ready for
   * sending across a socket.
   * @return An array of bytes representing this message
   */
  public byte[] getBytes( )
  {
    ByteArrayOutputStream byte_stream = new ByteArrayOutputStream();

    DataOutputStream stream =
      new DataOutputStream(byte_stream);

    try
    {
      String msg =
        "<DsLdataMsg mode=\"close\">\n" +
        "</DsLdataMsg>\n\0";

      stream.writeBytes( msg );

    }
    catch (IOException io_exception)
    {
      io_exception.printStackTrace();

      return null;
    }

    return byte_stream.toByteArray();
  }
}
