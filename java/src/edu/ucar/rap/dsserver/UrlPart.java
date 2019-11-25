// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:5 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Serializable;

import edu.ucar.rap.didss.DsMsgPart;

import edu.ucar.rap.util118.CSerializableInputStream;
import edu.ucar.rap.util118.CSerializableOutputStream;


/********************************************************************
 * Class representing a URL message part in an MDV message.
 *
 * @author Nancy Rehak
 */

public class UrlPart extends DsMsgPart implements Serializable
{
  ////////////////
  // Attributes //
  ////////////////

  /**
   * The URL string.
   */

  private String _urlString;
  

  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new URL part from the given information.
   *
   * @param url_string     the URL string.
   */

  public UrlPart(String url_string)
  {
    super(DsServerMsg.URL_PART, 0);

    // Save the given information

    setUrlString(url_string);

  }

  /************************************
   * Creates a new URL part from a generic DsMsgPart that is
   * "known" to really be a UrlPart.
   *
   * @param  msg_part   the generic message part to convert.
   *
   * @throws IllegalArgumentException
   *           if the generic message part is not of the correct type.
   */

  public UrlPart(DsMsgPart msg_part)
    throws IllegalArgumentException
  {
    super(msg_part);
    
    // Check the type of the generic message part

    if (msg_part.getDataType() != DsServerMsg.URL_PART)
      throw(new IllegalArgumentException("msg_part must have data type " +
					 DsServerMsg.URL_PART));
    
    // Read the internal information from the message part

    CSerializableInputStream stream =
      new CSerializableInputStream(new ByteArrayInputStream(_buf));
    
    try
    {
      readBytes(stream);
    }
    catch (IOException exc)
    {
      exc.printStackTrace();
    }
    
  }


  ///////////////////
  // Input methods //
  ///////////////////

  /************************************
   * Reads the part information from the given stream.
   *
   * @param stream       stream to read from.
   *
   * @throws IOException if there is an error reading a value from the stream.
   */

  protected void readBytes(CSerializableInputStream stream)
    throws IOException
  {
    setUrlString(stream.readString(getLength()));
  }
  

  ////////////////////
  // Output methods //
  ////////////////////

  /************************************
   * Prints the part information to the given stream.
   *
   * @param stream      stream to use for printing.
   */

  public void print(PrintStream stream)
  {
    stream.println("URL part:");
    stream.println("========");

    super.print(stream);
    
    stream.println("   url string = " + _urlString);
    stream.println();
  }
  

  /////////////////////
  // Utility methods //
  /////////////////////

  /************************************
   * Loads the message part data buffer from the internal part information.
   */

  protected void loadBuffer()
  {
    // Make the buffer an input stream so we can just write the
    // information into the buffer.

    ByteArrayOutputStream b_stream =
      new ByteArrayOutputStream();
    
    CSerializableOutputStream stream =
      new CSerializableOutputStream(b_stream);
    
    // Write the data

    try
    {
      stream.writeString(_urlString, getLength());
    }
    catch (IOException exc)
    {
      exc.printStackTrace();
    }
    
    // Convert the stream to a byte array

    _buf = b_stream.toByteArray();
    
  }
  

  ////////////////////
  // Access methods //
  ////////////////////

  /************************************
   * Sets the URL string to the given value.
   *
   * @param url_string     the new URL string.
   */

  public void setUrlString(String url_string)
  {
    // Save the URL string

    _urlString = url_string;

    // Set the internal length value

    _setLength(_urlString.length() + 1);
    
  }
  
  /************************************
   * Retrieves the current URL string.
   *
   * @return  the current URL string.
   */

  public String getUrlString()
  {
    return _urlString;
  }
  
}
