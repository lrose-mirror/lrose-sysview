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
import edu.ucar.rap.didss.DsUrl;
import edu.ucar.rap.dsserver.DsServerMsg;
import edu.ucar.rap.dsserver.UrlPart;
import edu.ucar.rap.util.time.LatestDataInfo;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * This class implements the DS_LDATA_OPEN message
 * TODO support read operations
 */
public class OpenDsLdataMsg extends DsLdataMsg
{

  /**
   * Constructor for opening communications for a write operation
   * @param info The LatestDataInfo that will be used for writing
   * @param url The url where the LatestDataInfo will be written
   */
  public OpenDsLdataMsg( LatestDataInfo info, DsUrl url )
  {
    super( DsLdataMsg.DS_LDATA_OPEN );

    setCategory( DsServerMsg.START_GET_CATEGORY );
    setUrlStr( url.toString() );
    try
    {
      addPart( new UrlPart( url.toString() ) );
      addPart( new DsMsgPart( DsLdataMsg.DS_LDATA_ARGS_XML_ID, getBytes( info ) ) );
    }
    catch ( Exception e ) {
      e.printStackTrace();
    }
  }

  /**
   * Gets the message information in byte array format ready for
   * sending across a socket.
   * @param info The LatestDataInfo to be written
   * @return An array of bytes representing this message
   */
  public byte[] getBytes( LatestDataInfo info )
  {
    ByteArrayOutputStream byte_stream = new ByteArrayOutputStream();

    DataOutputStream stream =
      new DataOutputStream( byte_stream );

    try
    {
      String msg =
        "<DsLdataMsg mode=\"open\">\n" +
        "  <displacedDirPath>" + info.getDisplacedDirPath() + "</displacedDirPath>\n" +
        "  <ldataFileName>" + info.getLdataFileName() + "</ldataFileName>\n" +
        "  <useXml>" + ( ( info.getUseXml() ) ? "true" : "false" ) + "</useXml>\n" +
        "  <useAscii>" + ( ( info.getUseAscii() ) ? "true" : "false" ) + "</useAscii>\n" +
        "  <saveLatestReadInfo>" + ( ( info.getSaveLatestReadInfo() ) ? "true" : "false" ) + "</saveLatestReadInfo>\n" +
        "  <latestReadInfoLabel>" + info.getLatestReadInfoLabel() + "</latestReadInfoLabel>\n" +
        "  <useFmq>" + ( ( info.getUseFmq() ) ? "true" : "false" ) + "</useFmq>\n" +
        "  <fmqNSlots>" + info.getFmqNSlotsStr() + "</fmqNSlots>\n" +
        "  <readFmqFromStart>" + ( ( info.getReadFmqFromStart() ) ? "true" : "false" ) + "</readFmqFromStart>\n" +
        "</DsLdataMsg>\n\0";

      stream.writeBytes( msg );
    }
    catch ( IOException io_exception )
    {
      io_exception.printStackTrace();

      return null;
    }

    return byte_stream.toByteArray();
  }
}
