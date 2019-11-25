// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:25 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver.dsfileio;

import java.io.IOException;

import java.util.Enumeration;
import java.util.Vector;

import edu.ucar.rap.didss.DsMsgPart;

import edu.ucar.rap.dsserver.DsServerMsg;

import edu.ucar.rap.util118.CSerializableInputStream;


/********************************************************************
 * Class representing a DS File I/O message.  The DS File I/O protocol
 * is described in <dsserver/DsFileIoMsg.hh>.
 *
 * @author Nancy Rehak
 */

public class DsFileIoMsg extends DsServerMsg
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

  public static final int MESSAGE_TYPE = 6464000;
  

  //////////////////////
  // Message subtypes //
  //////////////////////

  /**
   * File open message.
   */

  public static final int FOPEN_SUBTYPE = 6464200;
  
  /**
   * File close message.
   */

  public static final int FCLOSE_SUBTYPE = 6464201;
  
  /**
   * File read message.
   */

  public static final int FREAD_SUBTYPE = 6464202;
  
  /**
   * File write message.
   */

  public static final int FWRITE_SUBTYPE = 6464203;
  
  /**
   * Put string to file message.
   */

  public static final int FPUTS_SUBTYPE = 6464204;
  
  /**
   * Get string from file message.
   */

  public static final int FGETS_SUBTYPE = 6464205;
  
  /**
   * File seek message.
   */

  public static final int FSEEK_SUBTYPE = 6464206;
  
  /**
   * File tell message.
   */

  public static final int FTELL_SUBTYPE = 6464207;
  
  /**
   * File status message.
   */

  public static final int FSTAT_SUBTYPE = 6464208;
  
  /**
   * Return message.
   */

  public static final int RETURN_SUBTYPE = 6464209;
  

  ///////////////////////////////
  // Message flags definitions //
  ///////////////////////////////

  /**
   * Return okay message flag.
   */

  public static final int RETURN_OK_FLAG = 6464302;
  
  /**
   * Return error message flag.
   */

  public static final int RETURN_ERROR_FLAG = 6464303;
  

  /////////////////////////////
  // Part number definitions //
  /////////////////////////////

  /**
   * URL part.
   */

  public static final int URL_PART = 6464400;
  
  /**
   * Mode part.
   */

  public static final int MODE_PART = 6464401;
  
  /**
   * Data part.
   */

  public static final int DATA_PART = 6464402;
  
  /**
   * Information part.
   */

  public static final int INFO_PART = 6464403;
  
  /**
   * Error string part.
   */

  public static final int ERRORSTR_PART = 6464404;
  

  /////////////////////
  // File seek flags //
  /////////////////////

  /**
   * Seek to the given offset from the beginning of the file.
   */

  public static final int SEEK_SET = 6464500;
  
  /**
   * Seek to the given offset from the end of the file.
   */

  public static final int SEEK_END = 6464501;
  
  /**
   * Seek to the given offset from the current position in the file.
   */

  public static final int SEEK_CUR = 6464502;
  

  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new, blank message.
   */

  public DsFileIoMsg(int msg_subtype)
  {
    super(DsFileIoMsg.MESSAGE_TYPE,
	  msg_subtype);
    
  }

  /************************************
   * Creates a DsFileIo message from data read from the given input
   * stream
   *
   * @param  stream    stream for reading the data.
   *
   * @exception IOException if there is a problem with the stream.
   */

  public DsFileIoMsg(CSerializableInputStream stream)
    throws IOException
  {
    super(stream);
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /************************************
   * Checks for an error flag in the message.
   *
   * @return  true if the error flag is set, false otherwise.
   */

  public boolean isError()
  {
    if (_flags == 0)
      return false;
    else
      return true;
  }
  
  /************************************
   * Retrieves an enumeration of the error strings in the message.
   * The enumeration contains String objects.
   *
   * @return  an enumeration of the error strings in the message.
   */

  public Enumeration getErrorStrings()
  {
    Vector string_vector = new Vector();
    
    Enumeration parts_enum = getPartsByType(ERRORSTR_PART);
    
    while (parts_enum.hasMoreElements())
    {
      DsMsgPart part = (DsMsgPart)parts_enum.nextElement();
      
      String error_string =
	new String(part.getData());
      
      string_vector.addElement(error_string);
    }
    
    return string_vector.elements();
  }
  

}
