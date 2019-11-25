// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.io.InputStream;
import java.io.IOException;
import java.io.OutputStream;

import java.net.Socket;
import java.net.UnknownHostException;

import java.util.StringTokenizer;


/******************************************************************
 * Class representing a SMTP (Simple Mail Transfer Protocol) client.
 *
 * @author Nancy Rehak
 */

public class SMTPClient
{
  /**
   * The input stream.
   */

  private InputStream _in;
  
  /**
   * The output stream.
   */

  private OutputStream _out;
  
  /**
   * The IP address of the server.
   */

  private String _serverAddress;
  
  /**
   * Carriage return/line feed string.
   */

  private final static String CRLF = "\r\n";
  
  /**
   * The standard SMTP port.
   */

  private final static int SMTP_PORT = 25;
  

  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * SMTPClient constructor.
   *
   * @param ip_address    String representing the ip_address of the server.
   */

  public SMTPClient(String ip_address)
  {
    _serverAddress = ip_address;
  }
  

  /////////////////////
  // Utility methods //
  /////////////////////

  /************************************
   * Send the given message.
   *
   * @param sender    the Email address of the message sender.
   * @param recipient the Email address of the message recipient.
   * @param subject   the subject of the message.
   * @param message   the message text.
   *
   * @throws IOException
   *            if there is an error sending the message.
   * @throws UnknownHostException
   *            if the server host cannot be found.
   */

  public void sendMessage(String sender,
			  String recipient,
			  String subject,
			  String message)
    throws IOException, UnknownHostException
  {
    // Open the mail socket on the server host

    Socket skt = new Socket(_serverAddress, SMTP_PORT);
    _in = skt.getInputStream();
    _out = skt.getOutputStream();
    
    // Get the greeting from the server and throw it away

    rcvReply();
    
    // Send the message header information

    xmitAwait("HELO " + _serverAddress);
    xmitAwait("MAIL FROM:<" + sender + ">");
    xmitAwait("RCPT TO:<" + recipient + ">");
    
    // Send the message text

    xmitAwait("DATA");
    xmit("Subject: " + subject);

    StringTokenizer tokenizer = new StringTokenizer(message, "\n");
    while(tokenizer.hasMoreTokens())
    {
      String message_line = tokenizer.nextToken();
      
      xmit(message_line);
    }
    
    xmitAwait(".");

    // Close the connection

    xmitAwait("QUIT");
    skt.close();
  }
  

  /************************************
   * Send the given string to the mail server
   *
   * @param s   the string to send to the server
   *
   * @throws IOException
   *            if there is an error sending the string to the server.
   */

  private void xmit(String s)
    throws IOException
  {
    System.out.println("xmit: " + s);
    _out.write((s + CRLF).getBytes());
  }
  
  /************************************
   * Send the given string to the mail server, wait for a response from
   * the server before continuing.
   *
   * @param s   the string to send to the server
   *
   * @throws IOException
   *            if there is an error sending the string to the server.
   */

  private void xmitAwait(String s)
    throws IOException
  {
    xmit(s);
    rcvReply();
  }
  
  /************************************
   * Receive a reply from the server.  Throws the reply away upon receipt.
   *
   * @throws IOException
   *            if there is an error receiving the reply from the server.
   */

  private void rcvReply()
    throws IOException
  {
    int cont = '-';       // continuation flag
    
    while (cont == '-')
    {
      // Take first of ' ' or '-'

      cont = 0;
      System.out.print("rcvd: ");
      
      int c;
      
      do
      {
	c = _in.read();
	if ((c == ' ' || c == '-') && cont == 0)
	  cont = c;
	
	System.out.print((char)c);
      } while (c != '\n');
    }
    
  }
  
}
