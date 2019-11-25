/**=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 ** Copyright UCAR (c) 2005 - 2012
 ** University Corporation for Atmospheric Research(UCAR)
 ** National Center for Atmospheric Research(NCAR)
 ** Research Applications Laboratory(RAL)
 ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
 *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 * Created by gaydos on 2/27/13
 */
package edu.ucar.rap.dsserver.dsldatainfo;

import edu.ucar.rap.dsserver.DsServerMsg;
import edu.ucar.rap.util118.CSerializableInputStream;

import java.io.IOException;

public class DsLdataMsg extends DsServerMsg
{

  /////////////////////////////////////////////////////////////
  // Message type -- all messages in this protocol will have //
  // this value in the "type" field of the DsMessage header. //
  /////////////////////////////////////////////////////////////

  /**
   * The DsFileIoMsg message type.  All messages using this protocol
   * will have this value in the "type" field of the DsMessage header.
   *
   * @see edu.ucar.rap.didss.DsMessage#_type
   */

  public static final int MESSAGE_TYPE = 717000;

  //////////////////////////////
  // Message mode definitions //
  //////////////////////////////

  public static final int  DS_LDATA_OPEN = 717100;
  public static final int  DS_LDATA_SET_DISPLACED_DIR_PATH = 717110;
  public static final int  DS_LDATA_SET_LDATA_FILE_NAME = 717120;
  public static final int  DS_LDATA_SET_USE_XML = 717130;
  public static final int  DS_LDATA_SET_USE_ASCII = 717140;
  public static final int  DS_LDATA_SET_SAVE_LATEST_READ_INFO = 717150;
  public static final int  DS_LDATA_SET_USE_FMQ = 717160;
  public static final int  DS_LDATA_SET_FMQ_NSLOTS = 717170;
  public static final int  DS_LDATA_SET_READ_FMQ_FROM_START = 717180;
  public static final int  DS_LDATA_READ = 717200;
  public static final int  DS_LDATA_WRITE = 717220;
  public static final int  DS_LDATA_CLOSE = 717230;
  public static final int  DS_LDATA_REPLY = 717240;

  //////////////////////////////
  // Message part definitions //
  //////////////////////////////

  public static final int DS_LDATA_ARGS_XML_ID = 717500;
  public static final int DS_LDATA_INFO_XML_ID = 717510;

  //////////////////////
  // Member variables //
  //////////////////////

  private String _urlStr;

  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new, blank message.
   */

  public DsLdataMsg( int messageType )
  {
    super( DsLdataMsg.MESSAGE_TYPE, messageType );
    setMode( messageType );
  }

  /************************************
   * Creates a DsLdataMsg message from data read from the given input
   * stream
   *
   * @param  stream    stream for reading the data.
   *
   * @exception IOException if there is a problem with the stream.
   */

  public DsLdataMsg( CSerializableInputStream stream )
    throws IOException
  {
    super(stream);
  }

  public void setUrlStr( String urlStr )
  {
    _urlStr = urlStr;
  }

  public String getUrlStr()
  {
    return _urlStr;
  }

}
