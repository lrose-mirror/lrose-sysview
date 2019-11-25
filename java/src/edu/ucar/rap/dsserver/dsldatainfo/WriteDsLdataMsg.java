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
import edu.ucar.rap.util.time.LatestDataInfo;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * This class implements the write portion of the DsLdataServer exchange
 */
public class WriteDsLdataMsg extends DsLdataMsg
{
  /**
   * Constructor
   * @param info The LatestDataInfo to write
   */
  public WriteDsLdataMsg( LatestDataInfo info )
  {
    super( DsLdataMsg.DS_LDATA_WRITE );

    try
    {
      addPart( new DsMsgPart( DsLdataMsg.DS_LDATA_ARGS_XML_ID, getArgBytes( info ) ) );
      addPart( new DsMsgPart( DsLdataMsg.DS_LDATA_INFO_XML_ID, getInfoBytes( info ) ) );
    }
    catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Gets the message information in byte array format ready for
   * sending across a socket.
   * @param info The LatestDataInfo to be written
   * @return An array of bytes representing this message
   */
  public byte[] getArgBytes( LatestDataInfo info )
  {
    ByteArrayOutputStream byte_stream = new ByteArrayOutputStream();

    DataOutputStream stream =
      new DataOutputStream(byte_stream);

    boolean writeFmqOnly = info.getUseFmq();
    if ( info.getUseAscii() || info.getUseXml() )
    {
      writeFmqOnly = false;
    }

    try
    {
      String msg =
        "<DsLdataMsg mode=\"write\">\n" +
        "  <writeFmqOnly>" + ( ( writeFmqOnly ) ? "true" : "false" ) + "</writeFmqOnly>\n" +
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


  /**
   * Gets the message information in byte array format ready for
   * sending across a socket.
   * @param info The LatestdataInfo to be written
   * @return An array of bytes representing this message
   */
  public byte[] getInfoBytes( LatestDataInfo info )
  {
    ByteArrayOutputStream byte_stream = new ByteArrayOutputStream();

    DataOutputStream stream =
      new DataOutputStream(byte_stream);

    boolean writeFmqOnly = info.getUseFmq();
    if ( info.getUseAscii() || info.getUseXml() )
    {
      writeFmqOnly = false;
    }

    try
    {
      String msg = info.toXML() + "\0";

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