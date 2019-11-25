// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:3:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.io.PrintStream;
import java.io.Serializable;

import java.util.Enumeration;
import java.util.Vector;


/******************************************************************
 * Class representing an Email message.
 *
 * @author Nancy Rehak
 */

public class EmailMessage implements Serializable
{
  /**
   * The sender of the message.
   */

  private String _sender;
  
  /**
   * The recipients of the message.  This is a Vector of String objects.
   */

  private Vector _recipients = new Vector();
  
  /**
   * The subject of the message.
   */

  private String _subject;
  
  /**
   * The message text itself.
   */

  private String _text;
  

  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * EmailMessage constructor used for creating an EmailMessage object
   * with a single recipient.
   *
   * @param sender     the sender of the message.
   * @param recipient  the recipient of the message.
   * @param subject    the subject of the message.
   * @param text       the text of the message.
   */

  public EmailMessage(String sender,
		      String recipient,
		      String subject,
		      String text)
  {
    _sender = sender;
    _recipients.addElement(recipient);
    _subject = subject;
    _text = text;
  }
  

  //////////////////////////
  // Input/output methods //
  //////////////////////////

  /************************************
   * Print the object information to the given stream
   *
   * @param stream    the stream to use for printing.
   */

  public void EmailMessage(PrintStream stream)
  {
    stream.println();

    // Print the recipients

    stream.print("To: ");

    if (_recipients.size() > 0)
    {
      Enumeration recip_enum = _recipients.elements();
    
      stream.println((String)recip_enum.nextElement());
      
      while (recip_enum.hasMoreElements())
	stream.println("   " + (String)recip_enum.nextElement());
    }
    else
      stream.println();
    
    // Print the sender

    stream.println("From: " + _sender);
    
    // Print the subject

    stream.println("Subject: " + _subject);
    
    // Print the message text

    stream.println(_text);
    
  }
  

  ////////////////////
  // Access methods //
  ////////////////////

  /************************************
   * Adds the given recipient to the recipient list.
   *
   * @param recipient    recipient to add to message.
   */

  public void addRecipient(String recipient)
  {
    _recipients.addElement(recipient);
  }
  
  /************************************
   * Retrieves an Enumeration of the recipients of the message.
   * The enumeration objects are all Strings.
   *
   * @return an Enumeration of the recipients of the message.
   */

  public Enumeration recipients()
  {
    return _recipients.elements();
  }
  
  /************************************
   * Retrieves the message sender.
   *
   * @return the message sender.
   */

  public String getSender()
  {
    return _sender;
  }
  
  /************************************
   * Retrieves the indicated message recipient.
   *
   * @return the indicated message recipient.
   */

  public String getRecipient(int index)
  {
    return (String)_recipients.elementAt(index);
  }
  
  /************************************
   * Retrieves the message subject.
   *
   * @return the message subject.
   */

  public String getSubject()
  {
    return _subject;
  }
  
  /************************************
   * Retrieves the message text.
   *
   * @return the message text.
   */

  public String getText()
  {
    return _text;
  }
  
}
