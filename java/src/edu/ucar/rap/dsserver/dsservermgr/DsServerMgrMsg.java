// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:12 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver.dsservermgr;

import java.io.IOException;
import java.io.Serializable;

import edu.ucar.rap.didss.DsMessage;
import edu.ucar.rap.dsserver.DsServerMsg;
import edu.ucar.rap.util118.CSerializableInputStream;


/********************************************************************
 * Class representing a message to or from the DsServerManager.
 *
 * @author Aaron Braeckel
 */

public class DsServerMgrMsg extends DsServerMsg implements Serializable
{
  //TODO: The type and subtype are not checked by the server yet.  When Mike Dixon comes
  //up with a type for the DsServerMgr it should be set here
  /**
   * The type of this message
   */
  public static final int MESSAGE_TYPE = -1;


  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new, blank message.
   */

  public DsServerMgrMsg()
  {
    //DsServerManager messages to not have a subtype
    super(DsServerMgrMsg.MESSAGE_TYPE, DEFAULT_SUB_TYPE);
  }

  /************************************
   * Creates a new SPDB message from a generic DsMessage that is
   * "known" to really be a DsServerMgrMsg.
   *
   * @param  msg   the generic message to convert.
   *
   * @throws IOException
   *           if there is a problem creating the new message
   *             object from the message bytes of the original
   *             message.
   */

  public DsServerMgrMsg(DsMessage msg)
    throws IOException
  {
    super(msg);
  }

  /************************************
   * Creates an SPDB message from data read from the given input
   * stream
   *
   * @param  stream    stream for reading the data.
   *
   * @throws IOException if there is a problem with the stream.
   */

  public DsServerMgrMsg(CSerializableInputStream stream)
    throws IOException
  {
    super(stream);
  }
}
