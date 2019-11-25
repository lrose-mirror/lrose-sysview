// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:2 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * RelayHostsPart
 *
 * Version 1.0: 8 Oct, 2001
 *
 * @author Arnaud Dumont
 *
 */
package edu.ucar.rap.dsserver;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Serializable;

import edu.ucar.rap.didss.DsMsgPart;

import edu.ucar.rap.util118.CSerializableInputStream;
import edu.ucar.rap.util118.CSerializableOutputStream;


/**
 * Class representing a relay hosts part in an MDV message.
 */
public class RelayHostsPart extends DsMsgPart implements Serializable
{

  /**
   * The relay hosts string.
   */
  private String _relayHosts;
  

  //////////////////
  // Constructors //
  //////////////////

  /**
   * Creates a new URL part from the given information.
   *
   * @param relayHosts  a String containing the colon-separated list of hosts 
   *                    through which to relay the message
   */
  public RelayHostsPart(String relayHosts) {
    super(DsServerMsg.RELAY_HOSTS_PART, 0);

    // Save the given information
    setRelayHosts(relayHosts);
  }

  /**
   * Creates a new relay hosts part from a generic DsMsgPart that is "known" 
   * to really be a RelayHostsPart.
   *
   * @param  msg_part  the DsMsgPart which is a generic message part to convert
   *
   * @throws IllegalArgumentException
   *           if the generic message part is not of the correct type.
   */
  public RelayHostsPart(DsMsgPart msg_part) throws IllegalArgumentException {
    super(msg_part);
    
    // Check the type of the generic message part
    if (msg_part.getDataType() != DsServerMsg.RELAY_HOSTS_PART) {
      throw(new IllegalArgumentException("msg_part must have data type " +
					 DsServerMsg.RELAY_HOSTS_PART));
    }

    // Read the internal information from the message part
    CSerializableInputStream stream =
      new CSerializableInputStream(new ByteArrayInputStream(_buf));

    try {
      readBytes(stream);
    } catch (IOException exc) {
      exc.printStackTrace();
    }
  }

  ///////////////////
  // Input methods //
  ///////////////////

  /**
   * Reads the part information from the given stream.
   *
   * @param stream  the CSerializableInputStream to read from.
   *
   * @throws IOException if there is an error reading a value from the stream.
   */
  protected void readBytes(CSerializableInputStream stream) 
                           throws IOException {
    setRelayHosts(stream.readString(getLength()));
  }

  ////////////////////
  // Output methods //
  ////////////////////

  /**
   * Prints the part information to the given stream.
   *
   * @param stream  the PrintStream to use for printing
   */
  public void print(PrintStream stream) {
    stream.println("Relay Hosts part:");
    stream.println("========");

    super.print(stream);
    
    stream.println("   relay hosts = " + _relayHosts);
    stream.println();
  }
  
  /////////////////////
  // Utility methods //
  /////////////////////

  /**
   * Loads the message part data buffer from the internal part information.
   */
  protected void loadBuffer() {
    // Make the buffer an input stream so we can just write the
    // information into the buffer.
    ByteArrayOutputStream b_stream = new ByteArrayOutputStream();
    CSerializableOutputStream stream = new CSerializableOutputStream(b_stream);
    
    // Write the data
    try {
      stream.writeString(_relayHosts, getLength());
    } catch (IOException exc) {
      exc.printStackTrace();
    }
    
    // Convert the stream to a byte array
    _buf = b_stream.toByteArray();
  }
  
  ////////////////////
  // Access methods //
  ////////////////////

  /**
   * Sets the relay hosts to the given value.
   *
   * @param relayHosts  the String containing the relay hosts through which
   *                    to forward a message
   */
  public void setRelayHosts(String relayHosts) {
    // Save the relayHosts
    _relayHosts = relayHosts;

    // Set the internal length value
    _setLength(_relayHosts.length() + 1);
  }
  
  /**
   * Retrieves the current relay hosts.
   *
   * @return  the relay hosts 
   */
  public String getRelayHosts() {
    return _relayHosts;
  }
}







