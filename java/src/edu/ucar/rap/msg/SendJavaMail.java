// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:4:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg;

import javax.mail.*;
import javax.mail.internet.*;
import javax.activation.*;
import javax.activation.DataSource;
import java.util.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.command.SendMailJavaCommand;

/**
 *
 *
 * @author Marcel Casado
 * @date Tue Sep 09 16:52:47 MDT 2003
 */


/**
 * A class for send emails with attachments based on JavaMail API.
 * The SMTP is the mechanism for delivery of email.
 * Note: it is your responsability to ensure the SMTP server is configured properly.
 * mail.jar and activation.jar have to be added to the CLASSPATH
 */
public class SendJavaMail
{
  private Session session;
  private boolean sessionDebug = false;

  /**
   *  Construct a new SendJavaMail instance, getting a single default
   *  session object with getDefaultInstance() method
   *  @param smtpHost - The SMTP server name
   */
  public SendJavaMail( String smtpHost ) throws Exception
  {
    java.util.Properties properties = System.getProperties();
    properties.put( "mail.smtp.host", smtpHost );
    properties.put( "mail.transport.protocol", "smtp" );
    session = Session.getDefaultInstance( properties, null );
    session.setDebug( sessionDebug );
  }


  public static boolean sendMailViaServlet( String servletURL, String host,
                                            String from, String to, String cc,
                                            String bcc, String subject,
                                            String messageBody )
  {
    try
    {
      Msg request = new Msg( IdGenerator.getId(),
                             IMsgConst.COMMAND_SEND_MAIL_JAVA );

      request.put( SendMailJavaCommand.KEY_FROM, from );
      request.put( SendMailJavaCommand.KEY_TO, to );
      request.put( SendMailJavaCommand.KEY_CC, cc );
      request.put( SendMailJavaCommand.KEY_BCC, bcc );
      request.put( SendMailJavaCommand.KEY_SUBJECT, subject );
      request.put( SendMailJavaCommand.KEY_MESSAGEBODY, messageBody );
      request.put( SendMailJavaCommand.KEY_SMTPHOST, host );

      Msg replay = ServletProxy.sendMsg( request, servletURL );
      if( replay.hasa( IMsgConst.KEY_ERROR ) )
      {
        return false;
      }

    }
    catch( Throwable t )
    {
      Log.error( "Unable to send mail via servlet", t );
      return false;
    }
    return true;
  }


  public static boolean sendMailViaServlet( String servletURL, String host,
                                            String from, String to, String cc,
                                            String bcc, String subject,
                                            String messageBody
                                            , ArrayList attachments,
                                            ArrayList contentTypes,
                                            ArrayList fileNames )
  {
    try
    {
      Msg request = new Msg( IdGenerator.getId(),
                             IMsgConst.COMMAND_SEND_MAIL_JAVA );

      request.put( SendMailJavaCommand.KEY_FROM, from );
      request.put( SendMailJavaCommand.KEY_TO, to );
      request.put( SendMailJavaCommand.KEY_CC, cc );
      request.put( SendMailJavaCommand.KEY_BCC, bcc );
      request.put( SendMailJavaCommand.KEY_SUBJECT, subject );
      request.put( SendMailJavaCommand.KEY_MESSAGEBODY, messageBody );
      request.put( SendMailJavaCommand.KEY_ATTACHMENT_CONTENTS, attachments );
      request.put( SendMailJavaCommand.KEY_ATTACHMENT_CONTENT_TYPE,
                   contentTypes );
      request.put( SendMailJavaCommand.KEY_ATTACHMENT_FILENAME, fileNames );
      request.put( SendMailJavaCommand.KEY_SMTPHOST, host );

      Msg replay = ServletProxy.sendMsg( request, servletURL );
      if( replay.hasa( IMsgConst.KEY_ERROR ) )
      {
        return false;
      }

    }
    catch( Throwable t )
    {
      Log.error( "Unable to send mail via servlet", t );
      return false;
    }
    return true;
  }


  public static boolean sendMailViaServlet( String servletURL, String host,
                                            String from, String to, String cc,
                                            String bcc, String subject,
                                            String messageBody
                                            , ArrayList fileNames )
  {
    try
    {
      Msg request = new Msg( IdGenerator.getId(),
                             IMsgConst.COMMAND_SEND_MAIL_JAVA );

      request.put( SendMailJavaCommand.KEY_FROM, from );
      request.put( SendMailJavaCommand.KEY_TO, to );
      request.put( SendMailJavaCommand.KEY_CC, cc );
      request.put( SendMailJavaCommand.KEY_BCC, bcc );
      request.put( SendMailJavaCommand.KEY_SUBJECT, subject );
      request.put( SendMailJavaCommand.KEY_MESSAGEBODY, messageBody );
      request.put( SendMailJavaCommand.KEY_ATTACHMENT_FILENAME, fileNames );
      request.put( SendMailJavaCommand.KEY_SMTPHOST, host );

      Msg replay = ServletProxy.sendMsg( request, servletURL );
      if( replay.hasa( IMsgConst.KEY_ERROR ) )
      {
        return false;
      }

    }
    catch( Throwable t )
    {
      Log.error( "Unable to send mail via servlet", t );
      return false;
    }
    return true;
  }


  public static boolean sendMailViaServletIfFailsTryLocalhost( String servletURL, String servletHost, String localHost,
      String fromServlet, String fromLocalhost, String to, String cc,
      String bcc, String subject,
      String messageBody
      , ArrayList attachments,
      ArrayList contentTypes,
      ArrayList fileNames )
  {

    boolean sendMailSuccess = false;

    try
    {
      sendMailSuccess = SendJavaMail.sendMailViaServlet(servletURL, servletHost, fromServlet, to, cc, bcc, subject
          , messageBody, attachments, contentTypes, fileNames);

    }
    catch( Throwable t )
    {
      Log.error( "Unable to send mail via servlet", t );
    }

    try
    {
      if(! sendMailSuccess )
      {
        SendJavaMail sendJavaMail = new SendJavaMail( localHost );

        if( attachments != null)
        {
          sendMailSuccess = sendJavaMail.mailto( fromLocalhost, to, cc, bcc, subject
              , messageBody, attachments, contentTypes, fileNames);
        }
        else if(fileNames != null)
        {
          sendMailSuccess = sendJavaMail.mailto( fromLocalhost, to, cc, bcc, subject
              , messageBody, fileNames);
        }
        else
        {
          sendMailSuccess = sendJavaMail.mailto( fromLocalhost, to, cc, bcc, subject
              , messageBody);
        }

        if(! sendMailSuccess ){
          return false;
        }
      }

    }
    catch( Throwable t )
    {
      Log.error( "Unable to send mail via localhost", t );
      return false;
    }
    return true;
  }


  public static boolean sendMailViaServletIfFailsTryLocalhost( String servletURL, String servletHost, String localHost,
      String fromServlet, String fromLocalhost, String to, String cc, String bcc, String subject, String messageBody)
  {

    boolean sendMailSuccess = false;

    try
    {
      sendMailSuccess = SendJavaMail.sendMailViaServlet(servletURL, servletHost, fromServlet, to, cc, bcc, subject
          , messageBody);
    }
    catch( Throwable t )
    {
      Log.error( "Unable to send mail via servlet", t );
    }

    try
    {
      if(! sendMailSuccess )
      {
        SendJavaMail sendJavaMail = new SendJavaMail( localHost );

        sendMailSuccess = sendJavaMail.mailto( fromLocalhost, to, cc, bcc, subject
            , messageBody);

        if(! sendMailSuccess ){
          return false;
        }
      }
    }
    catch( Throwable t )
    {
      Log.error( "Unable to send mail via localhost", t );
      return false;
    }

    return true;
  }


  /**
   * Send an e-mail message
   *
   * @param from The sender's e-mail address
   * @param to The recipient's e-mail address
   * @param cc The  cc recipient's e-mail address
   * @param bcc The bcc recipient's e-mail address
   * @param subject The subject of the message
   * @param message The text of the message
   */
  public boolean mailto( String from, String to, String cc, String bcc,
                         String subject, String message )
  {
    try
    {
      Message mimeMessage = new MimeMessage( session );
      mimeMessage.setFrom( new InternetAddress( from ) );

      // Parse and set the recipient addresses
      Address[] toAddresses = InternetAddress.parse( to );
      mimeMessage.setRecipients( Message.RecipientType.TO, toAddresses );

      Address[] ccAddresses = InternetAddress.parse( cc );
      mimeMessage.setRecipients( Message.RecipientType.CC, ccAddresses );

      Address[] bccAddresses = InternetAddress.parse( bcc );
      mimeMessage.setRecipients( Message.RecipientType.BCC, bccAddresses );

      mimeMessage.setSubject( subject );
      mimeMessage.setText( message );

      Transport.send( mimeMessage );

    }
    catch( Throwable t )
    {
      Log.error( "Unable to send mail", t );
      return false;
    }
    return true;
  }


  /**
   * Send an e-mail message
   *
   * @param from The sender's e-mail address
   * @param to The recipient's e-mail address
   * @param cc The  cc recipient's e-mail address
   * @param bcc The bcc recipient's e-mail address
   * @param subject The subject of the message
   * @param message The text of the message
   * @param file The file's path for the attachment
   */
  public boolean mailto( String from, String to, String cc, String bcc,
                         String subject, String message, String file )
  {
    try
    {
      MimeMessage mimeMessage = new MimeMessage( session );
      mimeMessage.setFrom( new InternetAddress( from ) );

      // Parse and set the recipient addresses
      Address[] toAddresses = InternetAddress.parse( to );
      mimeMessage.setRecipients( Message.RecipientType.TO, toAddresses );

      Address[] ccAddresses = InternetAddress.parse( cc );
      mimeMessage.setRecipients( Message.RecipientType.CC, ccAddresses );

      Address[] bccAddresses = InternetAddress.parse( bcc );
      mimeMessage.setRecipients( Message.RecipientType.BCC, bccAddresses );

      mimeMessage.setSubject( subject );

      // create a multipart instance
      Multipart multipart = new MimeMultipart();

      // create the body of the email
      BodyPart bodyPart = new MimeBodyPart();
      bodyPart.setText( message );
      multipart.addBodyPart( bodyPart );

      // create a file attachment
      bodyPart = new MimeBodyPart();
      FileDataSource source = new FileDataSource( file );
      bodyPart.setDataHandler( new DataHandler( source ) );
      // remember the name of the file
      bodyPart.setFileName( file );
      multipart.addBodyPart( bodyPart );

      mimeMessage.setContent( multipart );

      // write it to an .eml file [or send it with Transport.send(message) ]
      //mimeMessage.writeTo(new BufferedOutputStream(new FileOutputStream("test.eml")));

      Transport.send( mimeMessage );
    }
    catch( Throwable t )
    {
      Log.error( "Unable to send mail", t );
      return false;
    }
    return true;
  }


  /**
   * Send an e-mail message
   *
   * @param from The sender's e-mail address
   * @param to The recipient's e-mail address
   * @param cc The  cc recipient's e-mail address
   * @param bcc The bcc recipient's e-mail address
   * @param subject The subject of the message
   * @param message The text of the message
   * @param filenames The list of file's path for the attachments
   */
  public boolean mailto( String from, String to, String cc, String bcc,
                         String subject, String message, ArrayList filenames )
  {
    try
    {
      MimeMessage mimeMessage = new MimeMessage( session );
      mimeMessage.setFrom( new InternetAddress( from ) );

      // Parse and set the recipient addresses
      Address[] toAddresses = InternetAddress.parse( to );
      mimeMessage.setRecipients( Message.RecipientType.TO, toAddresses );

      Address[] ccAddresses = InternetAddress.parse( cc );
      mimeMessage.setRecipients( Message.RecipientType.CC, ccAddresses );

      Address[] bccAddresses = InternetAddress.parse( bcc );
      mimeMessage.setRecipients( Message.RecipientType.BCC, bccAddresses );

      mimeMessage.setSubject( subject );

      // create a multipart instance
      Multipart multipart = new MimeMultipart();

      // create the body of the email
      BodyPart bodyPart = new MimeBodyPart();
      bodyPart.setText( message );
      multipart.addBodyPart( bodyPart );

      for( int k = 0; k < filenames.size(); k++ )
      {
        String file = ( String ) filenames.get( k );
        // create a file attachment
        bodyPart = new MimeBodyPart();
        FileDataSource source = new FileDataSource( file );
        bodyPart.setDataHandler( new DataHandler( source ) );
        // remember the name of the file
        bodyPart.setFileName( file );
        multipart.addBodyPart( bodyPart );

      }

      mimeMessage.setContent( multipart );

      // write it to an .eml file [or send it with Transport.send(message) ]
      //mimeMessage.writeTo(new BufferedOutputStream(new FileOutputStream("test.eml")));

      Transport.send( mimeMessage );
    }
    catch( Throwable t )
    {
      Log.error( "Unable to send mail", t );
      return false;
    }
    return true;
  }


  /**
   * Send an e-mail message
   *
   * @param from The sender's e-mail address
   * @param to The recipient's e-mail address
   * @param cc The  cc recipient's e-mail address
   * @param bcc The bcc recipient's e-mail address
   * @param subject The subject of the message
   * @param message The text of the message
   * @param attachment The byte array for the attachment
   * @param contentType The content type for the attachment
   * @param file The file's name for the attachment
   */
  public boolean mailto( String from, String to, String cc, String bcc,
                         String subject, String message
                         , byte[] attachment, String contentType,
                         String filename )
  {
    try
    {

      MimeMessage mimeMessage = new MimeMessage( session );
      mimeMessage.setFrom( new InternetAddress( from ) );

      // Parse and set the recipient addresses
      Address[] toAddresses = InternetAddress.parse( to );
      mimeMessage.setRecipients( Message.RecipientType.TO, toAddresses );

      Address[] ccAddresses = InternetAddress.parse( cc );
      mimeMessage.setRecipients( Message.RecipientType.CC, ccAddresses );

      Address[] bccAddresses = InternetAddress.parse( bcc );
      mimeMessage.setRecipients( Message.RecipientType.BCC, bccAddresses );

      mimeMessage.setSubject( subject );
      mimeMessage.setText( message );

      // create a multipart instance
      Multipart multipart = new MimeMultipart();

      // create the body of the email
      BodyPart bodyPart = new MimeBodyPart();
      bodyPart.setText( message );
      multipart.addBodyPart( bodyPart );

      // create a file attachment
      bodyPart = new MimeBodyPart();
      ByteArrayDataSource source = new ByteArrayDataSource( attachment,
        contentType );
      bodyPart.setDataHandler( new DataHandler( source ) );
      // remember the name of the file
      bodyPart.setFileName( filename );
      multipart.addBodyPart( bodyPart );

      mimeMessage.setContent( multipart );

      // write it to an .eml file [or send it with Transport.send(message) ]
      //         mimeMessage.writeTo(new BufferedOutputStream(new FileOutputStream("test.eml")));

      Transport.send( mimeMessage );

    }
    catch( Throwable t )
    {
      Log.error( "Unable to send mail", t );
      return false;
    }
    return true;
  }


  /**
   * Send an e-mail message
   *
   * @param from The sender's e-mail address
   * @param to The recipient's e-mail address
   * @param cc The  cc recipient's e-mail address
   * @param bcc The bcc recipient's e-mail address
   * @param subject The subject of the message
   * @param message The text of the message
   * @param attachments The list of byte arrays for the attachments
   * @param contentType The list of content types for the attachments
   * @param file The list of file's names for the attachments
   */
  public boolean mailto( String from, String to, String cc, String bcc,
                         String subject, String message
                         , ArrayList attachments, ArrayList contentTypes,
                         ArrayList filenames )
  {
    try
    {
      MimeMessage mimeMessage = new MimeMessage( session );
      mimeMessage.setFrom( new InternetAddress( from ) );

      // Parse and set the recipient addresses
      Address[] toAddresses = InternetAddress.parse( to );
      mimeMessage.setRecipients( Message.RecipientType.TO, toAddresses );

      Address[] ccAddresses = InternetAddress.parse( cc );
      mimeMessage.setRecipients( Message.RecipientType.CC, ccAddresses );

      Address[] bccAddresses = InternetAddress.parse( bcc );
      mimeMessage.setRecipients( Message.RecipientType.BCC, bccAddresses );

      mimeMessage.setSubject( subject );
      mimeMessage.setText( message );

      // create a multipart instance
      Multipart multipart = new MimeMultipart();

      // create the body of the email
      BodyPart bodyPart = new MimeBodyPart();
      bodyPart.setText( message );
      multipart.addBodyPart( bodyPart );

      for( int k = 0; k < attachments.size(); k++ )
      {
        byte[] attachment = ( byte[] ) attachments.get( k );
        String contentType = ( String ) contentTypes.get( k );
        String filename = ( String ) filenames.get( k );
        // create a file attachment
        bodyPart = new MimeBodyPart();
        ByteArrayDataSource source = new ByteArrayDataSource( attachment,
          contentType );
        bodyPart.setDataHandler( new DataHandler( source ) );
        // remember the name of the file
        bodyPart.setFileName( filename );
        multipart.addBodyPart( bodyPart );

      }
      mimeMessage.setContent( multipart );

      // write it to an .eml file [or send it with Transport.send(message) ]
      //         mimeMessage.writeTo(new BufferedOutputStream(new FileOutputStream("test.eml")));

      Transport.send( mimeMessage );
    }
    catch( Throwable t )
    {
      Log.error( "Unable to send mail", t );
      return false;
    }
    return true;
  }


  /**
   * Test the functionality of this class.
   *
   * @param args
   */
  public static void main( String[] args ) throws Exception
  {
    System.out.print( "Sending mail... " );
    SendJavaMail sm = new SendJavaMail( "128.117.200.84" );
    sm.mailto( "marcel@ucar.edu", "marcel@ucar.edu", "", "",
               "SendJavaMail test", "This is a test" );
    System.out.println( "Sent!" );
  }
}


