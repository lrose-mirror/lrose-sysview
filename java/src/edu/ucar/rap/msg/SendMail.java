// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:5:25 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg;

import edu.ucar.rap.msg.command.SendMailCommand;
import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.util.log.LoggerUtils;
import edu.ucar.rap.xml.EnvironmentVariables;

import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import edu.ucar.rap.util.log.Severity;


/**
 * This class uses 3 EnvironmentVariables: LOCAL_SMTP_HOST, REMOTE_SMTP_HOST,
 * and EMAIL_SERVLET_URL.  The REMOTE_SMTP_HOST is always optional, as this
 * class will use the LOCAL_SMTP_HOST env var from the server.
 * EMAIL_SERVLET_URL and LOCAL_SMTP_HOST are also optional depending on your
 * desired "send order".
 *
 * @author David Hahn
 * @date Fri Jul 27 16:52:47 MDT 2001
 * @version $Id: SendMail.java,v 1.6 2015/02/26 20:53:28 fisherh Exp $
 */
public class SendMail
{
  public static final String LOCAL_FIRST_REMOTE_SECOND = "Local First, Remote Second";
  public static final String REMOTE_FIRST_LOCAL_SECOND = "Remote First, Local Second";
  public static final String LOCAL_ONLY                = "Local Only";
  public static final String REMOTE_ONLY               = "Remote Only";

  private static Session session;

  private static String localSmtpHost   = null;
  private static String remoteSmtpHost  = null;
  private static URL    emailServletUrl = null;

  private static String sendOrder = REMOTE_FIRST_LOCAL_SECOND;

  private static boolean initialized = false;

  /**
   * Call the initialize method if it has not been initialized
   */
  static
  {
    if( ! initialized )
    {
      try
      {
        initialize();
      }
      catch( Throwable t )
      {
        Log.warning( "Unable to initialize SendMail", t );
      }
    }
  }


  /**
   * Get host names and URL from the environment variables
   */
  public static void initialize() throws MalformedURLException
  {

    int severity = Severity.asInt( "Error" );
    Log.getInstance().setLogLevel( severity );

    boolean logToScreenB = true;
    boolean logToFileB = false;

    logToScreenB = new Boolean( "true" ).booleanValue();
    logToFileB = new Boolean( "false" ).booleanValue();

    Log.getInstance().setLogToScreen( logToScreenB );
    Log.getInstance().setLogToFile( logToFileB );
    Log.getInstance().setAppName( "SendMail" );
    Log.getInstance().setFileNamePrefix( "SendMail" );

    /* set up server enviroment */
    setLocalSmtpHost( EnvironmentVariables.get( "LOCAL_SMTP_HOST" ) );
    setRemoteSmtpHost( EnvironmentVariables.get( "REMOTE_SMTP_HOST" ) );
    String emailServletURL = EnvironmentVariables.get( "EMAIL_SERVLET_URL" );

    /* email servlet url is optional */
    emailServletURL = "http://4dwx.org/jviz_remote/Msg";
    if( emailServletURL != null )
    {
      setEmailServletURL( emailServletURL );
    }

    /* get the mail session */
    session = createMailSession();
  }


  /**
   * Create the mail session object
   *
   * @return Session The mail session object
   */
  private static Session createMailSession()
  {
    java.util.Properties properties = System.getProperties();

    /* add properties */
    if( localSmtpHost != null)
    {
      properties.put( "mail.smtp.host", localSmtpHost );
    }
    properties.put( "mail.transport.protocol", "smtp" );

    return Session.getDefaultInstance( properties, null );
  }


  /**
   * Tell this class the order in which to try local SMTP and remote SMTP via
   * servlet
   *
   * @param sendOrder String The order constant from this class
   */
  public static void setSendOrder( String sendOrder )
  {
    if( sendOrder != LOCAL_FIRST_REMOTE_SECOND &&
        sendOrder != REMOTE_FIRST_LOCAL_SECOND &&
        sendOrder != LOCAL_ONLY &&
        sendOrder != REMOTE_ONLY )
    {
      throw new IllegalArgumentException( "Illegal argument to SendMail.setSendOrder( " + sendOrder + " )" );
    }

    SendMail.sendOrder = sendOrder;
  }


  /**
   * Get the order in which this class will try to send e-mail
   */
  public static String getSendOrder()
  {
    return sendOrder;
  }


  /**
   * Set the local SMTP host
   *
   * @param localSmtpHost String The local SMTP host
   */
  public static void setLocalSmtpHost( String localSmtpHost )
  {
    SendMail.localSmtpHost = localSmtpHost;
  }


  /**
   * Get the local SMTP host
   *
   * @return String The local SMTP host
   */
  public static String getLocalSmtpHost()
  {
    return localSmtpHost;
  }


  /**
   * Set the remote SMTP host
   *
   * @param remoteSmtpHost String The remote SMTP host
   */
  public static void setRemoteSmtpHost( String remoteSmtpHost )
  {
    SendMail.remoteSmtpHost = remoteSmtpHost;
  }


  /**
   * Get the remote SMTP host
   *
   * @return String The remote SMTP host
   */
  public static String getRemoteSmtpHost()
  {
    return remoteSmtpHost;
  }


  /**
   * Set the e-mail servlet URL
   *
   * @param emailServletUrl URL The e-mail servlet URL
   */
  public static void setEmailServletURL( URL emailServletUrl )
  {
    System.out.println( "Setting emailServlet URL"+emailServletUrl );
    SendMail.emailServletUrl = emailServletUrl;
  }


  /**
   * Set the e-mail servlet URL
   *
   * @param emailServletUrl URL The e-mail servlet URL
   */
  public static void setEmailServletURL( String emailServletUrl ) throws MalformedURLException
  {
    try
    {
      SendMail.emailServletUrl = new URL( emailServletUrl );
    }
    catch( MalformedURLException murlx )
    {
      emailServletUrl = null;
      throw murlx;
    }
  }


  /**
   * Get the e-mail servlet URL
   *
   * @return URL The e-mail servlet URL
   */
  public static URL getEmailServletURL()
  {
    return emailServletUrl;
  }


  /**
   * Send a message with these parameters
   *
   * @param from String Sender's e-mail address
   * @param to String List of recipient's e-mail address(es)
   * @param cc String List of recipient's e-mail address(es)
   * @param bcc String List of recipient's e-mail address(es)
   * @param subject String The e-mail's subject
   * @param message String The e-mail's body
   *
   * @return boolean True is the message was sent, otherwise false
   */
  public static boolean sendMail( String from, String to, String cc, String bcc, String subject, String message )
  {
    Message mimeMessage = createMessage( from, to, cc, bcc, subject, message );

    if( mimeMessage == null )
    {
      return false;
    }

    return sendMessage( mimeMessage );
  }


  /**
   * Send a message with these parameters
   *
   * @param from String Sender's e-mail address
   * @param to String List of recipient's e-mail address(es)
   * @param cc String List of recipient's e-mail address(es)
   * @param bcc String List of recipient's e-mail address(es)
   * @param subject String The e-mail's subject
   * @param message String The e-mail's body
   * @param fileNames String The name of one file to send
   *
   * @return boolean True is the message was sent, otherwise false
   */
  public static boolean sendMail( String from, String to, String cc, String bcc, String subject, String message, String fileName )
  {
    ArrayList fileNames = new ArrayList();
    fileNames.add( fileName );

    return sendMail( from, to, cc, bcc, subject, message, fileNames );
  }


  /**
   * Send a message with these parameters
   *
   * @param from String Sender's e-mail address
   * @param to String List of recipient's e-mail address(es)
   * @param cc String List of recipient's e-mail address(es)
   * @param bcc String List of recipient's e-mail address(es)
   * @param subject String The e-mail's subject
   * @param message String The e-mail's body
   * @param fileNames ArrayList A list of files to add as attachments
   *
   * @return boolean True is the message was sent, otherwise false
   */
  public static boolean sendMail( String from, String to, String cc, String bcc, String subject, String message, ArrayList fileNames )
  {
    Message mimeMessage = createMessage( from, to, cc, bcc, subject, message );

    if( mimeMessage == null )
    {
      return false;
    }

    /* add all file attachments -- bail if there is a problem! */
    for( int i = 0; i < fileNames.size(); i++ )
    {
      String fileName = (String) fileNames.get( i );

      if( ! addAttachment( mimeMessage, createAttachmentFromFile( fileName ) ) )
      {
        return false;
      }
    }

    return sendMessage( mimeMessage );
  }


  /**
   * Send a message with these parameters
   *
   * @param from String Sender's e-mail address
   * @param to String List of recipient's e-mail address(es)
   * @param cc String List of recipient's e-mail address(es)
   * @param bcc String List of recipient's e-mail address(es)
   * @param subject String The e-mail's subject
   * @param message String The e-mail's body
   * @param attachments ArrayList A list of byte[]'s to be attached
   * @param contentTypes ArrayList A list of content types matching the byte[]'s
   * @param fileNames ArrayList A list of file names matching the byte[]'s
   *
   * @return boolean True is the message was sent, otherwise false
   */
  public static boolean sendMail( String from, String to, String cc, String bcc, String subject, String message, byte[] attachment, String contentType, String fileName )
  {
    Log.debug( "SendMail.sendMail byte[] attachment "+attachment.length);
    ArrayList attachments  = new ArrayList();
    ArrayList contentTypes = new ArrayList();
    ArrayList fileNames    = new ArrayList();

    attachments.add( attachment );
    contentTypes.add( contentType );
    fileNames.add( fileName );

    return sendMail( from, to, cc, bcc, subject, message, attachments, contentTypes, fileNames );
  }


  /**
   * Send a message with these parameters
   *
   * @param from String Sender's e-mail address
   * @param to String List of recipient's e-mail address(es)
   * @param cc String List of recipient's e-mail address(es)
   * @param bcc String List of recipient's e-mail address(es)
   * @param subject String The e-mail's subject
   * @param message String The e-mail's body
   * @param attachments ArrayList A list of byte[]'s to be attached
   * @param contentTypes ArrayList A list of content types matching the byte[]'s
   * @param fileNames ArrayList A list of file names matching the byte[]'s
   *
   * @return boolean True is the message was sent, otherwise false
   */
  public static boolean sendMail( String from, String to, String cc, String bcc,
                                  String subject, String message, ArrayList attachments, ArrayList contentTypes, ArrayList fileNames )
  {
    Log.debug( "SendMail.sendMail muiltiple attachments "+attachments.size() );
    Message mimeMessage = createMessage( from, to, cc, bcc, subject, message );

    if( mimeMessage == null )
    {
      return false;
    }

    /* add all file attachments -- bail if there is a problem! */
    for( int i = 0; i < attachments.size(); i++ )
    {
      byte[] attachment  = (byte[]) attachments.get( i );
      String contentType = (String) contentTypes.get( i );
      String fileName    = (String) fileNames.get( i );

      if( ! addAttachment( mimeMessage, createAttachmentFromBytes( attachment, contentType, fileName ) ) )
      {
        return false;
      }
    }

    return sendMessage( mimeMessage );
  }

  /**
   * Send a message with these parameters
   *
   * @param from String Sender's e-mail address
   * @param to String List of recipient's e-mail address(es)
   * @param cc String List of recipient's e-mail address(es)
   * @param bcc String List of recipient's e-mail address(es)
   * @param subject String The e-mail's subject
   * @param message String The e-mail's body
   * @param attachments ArrayList A list of byte[]'s to be attached
   * @param contentTypes ArrayList A list of content types matching the byte[]'s
   * @param fileNames ArrayList A list of file names matching the byte[]'s
   *
   * @return boolean True is the message was sent, otherwise false
   */
  public static boolean sendMail( String from, String to, String cc, String bcc, String subject,
                                  String message, ArrayList attachments, ArrayList contentTypes, ArrayList fileNames, String xpriority, String priority  )
  {
    Log.debug( "SendMail.sendMail muiltiple attachments "+attachments.size() );
    Message mimeMessage = createMessage( from, to, cc, bcc, subject, message );

    if( mimeMessage == null )
    {
      return false;
    }

    try
    {
      mimeMessage.setHeader("X-Priority", xpriority);
      mimeMessage.setHeader("Importance", priority);
      mimeMessage.setHeader("X-MSMail-Priority", priority);
    }
    catch(MessagingException me)
    {
      //LoggerUtils.logStackTrace( _log, me );
      Log.error( "SendMail mime error", me );
    }

    /* add all file attachments -- bail if there is a problem! */
    for( int i = 0; i < attachments.size(); i++ )
    {
      byte[] attachment  = (byte[]) attachments.get( i );
      String contentType = (String) contentTypes.get( i );
      String fileName    = (String) fileNames.get( i );

      if( ! addAttachment( mimeMessage, createAttachmentFromBytes( attachment, contentType, fileName ) ) )
      {
        return false;
      }
    }

    return sendMessage( mimeMessage );
  }

  /**
   * Send a message with these parameters
   *
   * @param from String Sender's e-mail address
   * @param to String List of recipient's e-mail address(es)
   * @param cc String List of recipient's e-mail address(es)
   * @param bcc String List of recipient's e-mail address(es)
   * @param subject String The e-mail's subject
   * @param message String The e-mail's body
   * @param fileNames ArrayList A list of files to add as attachments
   *
   * @return boolean True is the message was sent, otherwise false
   */
  public static boolean sendMail( String from, String to, String cc, String bcc, String subject, String message, ArrayList fileNames, String xpriority, String priority )
  {
    Message mimeMessage = createMessage( from, to, cc, bcc, subject, message );

    if( mimeMessage == null )
    {
      return false;
    }

    try
    {
      mimeMessage.setHeader("X-Priority", xpriority);
      mimeMessage.setHeader("Importance", priority);
      mimeMessage.setHeader("X-MSMail-Priority", priority);
    }
    catch(MessagingException me)
    {
      //LoggerUtils.logStackTrace( _log, me );
      Log.error( "SendMail mime error", me );
    }

    /* add all file attachments -- bail if there is a problem! */
    for( int i = 0; i < fileNames.size(); i++ )
    {
      String fileName = (String) fileNames.get( i );

      if( ! addAttachment( mimeMessage, createAttachmentFromFile( fileName ) ) )
      {
        return false;
      }
    }

    return sendMessage( mimeMessage );
  }


  /**
   * Add an attachment to a Message.  If there is already a message body with a
   * String content type, this will be repackaged into a Multipart Message.
   *
   * @param mimeMessage Message The Message object to which to add an attachment
   * @param bodyPart BodyPart The new attachment to add
   *
   * @return boolean True if the attachment was added
   */
  private static boolean addAttachment( Message mimeMessage, BodyPart bodyPart )
  {
    if( bodyPart == null )
    {
      throw new IllegalArgumentException( "bodyPart argument cannot be null" );
    }

    try
    {
      Object    content   = mimeMessage.getContent();
      Multipart multipart = null;

      if( content != null && content instanceof Multipart )
      {
        /* we already have a Multipart content */
        multipart = (Multipart) content;
      }
      else if( content != null && content instanceof String )
      {
        /* we have only a message as the content -- repackage as Multipart */
        multipart = new MimeMultipart();

        BodyPart msgBodyPart = new MimeBodyPart();
        msgBodyPart.setText( (String) content );
        multipart.addBodyPart( msgBodyPart );
      }
      else
      {
        /* we have no content yet */
        multipart = new MimeMultipart();
      }

      /* add the new attachment to the message */
      multipart.addBodyPart( bodyPart );

      /* set the content */
      mimeMessage.setContent( multipart );

      return true;
    }
    catch( Throwable t )
    {
      Log.error( "Could not add attachment to message", t );
      return false;
    }
  }


  /**
   * Create an attachment from a file.
   *
   * @param fileName String The file name with full path
   *
   * @return BodyPart The attachment to add to the message
   */
  private static BodyPart createAttachmentFromFile( String fileName )
  {
    try
    {
      BodyPart       bodyPart = new MimeBodyPart();
      FileDataSource source   = new FileDataSource( fileName );

      /* set the information in the body part */
      bodyPart.setDataHandler( new DataHandler( source ) );
      bodyPart.setFileName( new File( fileName ).getName() );

      return bodyPart;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create attachment from file: " + fileName, t );
      return null;
    }
  }


  /**
   * Create an attachment from a byte array.
   *
   * @param attachment byte[] The byte array (data or content)
   * @param contentType String The content type or mime type (e.g. image/jpeg)
   * @param fileName String The name of the file (used as default when recipient saves the attachment)
   *
   * @return BodyPart The attachment to add to the message
   */
  private static BodyPart createAttachmentFromBytes( byte[] attachment, String contentType, String fileName )
  {
    try
    {
      BodyPart            bodyPart = new MimeBodyPart();
      ByteArrayDataSource source   = new ByteArrayDataSource( attachment, contentType );

      bodyPart.setDataHandler( new DataHandler( source ) );

      if( fileName != null )
      {
        bodyPart.setFileName( fileName );
      }

      return bodyPart;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create attachment from byte array: " + fileName, t );
      return null;
    }
  }

  /**
   * Build the initial JavaMail API Message object
   *
   * @param from String Sender's e-mail address
   * @param to String List of recipient's e-mail address(es)
   * @param cc String List of recipient's e-mail address(es)
   * @param bcc String List of recipient's e-mail address(es)
   * @param subject String The e-mail's subject
   * @param message String The e-mail's body
   *
   * @return Message The JavaMail API Message object
   */
  private static Message createMessage( String from, String to, String cc, String bcc, String subject, String message )
  {
    try
    {
      Message mimeMessage = new MimeMessage( session );

      /* set the FROM value */
      mimeMessage.setFrom( new InternetAddress( from ) );

      /* set the TO values */
      if( to != null )
      {
        Address[] toAddresses = InternetAddress.parse( to );
        mimeMessage.setRecipients( Message.RecipientType.TO, toAddresses );
      }

      /* set the CC values */
      if( cc != null )
      {
        Address[] ccAddresses = InternetAddress.parse( cc );
        mimeMessage.setRecipients( Message.RecipientType.CC, ccAddresses );
      }

      /* set the BCC values */
      if( bcc != null )
      {
        Address[] bccAddresses = InternetAddress.parse( bcc );
        mimeMessage.setRecipients( Message.RecipientType.BCC, bccAddresses );
      }

      /* set the SUBJECT value */
      if( subject != null )
      {
        mimeMessage.setSubject( subject );
      }

      /* set the MESSAGE value */
      if( message == null )
      {
        /* message cannot be null */
        message = "";
      }
      mimeMessage.setText( message );

      return mimeMessage;
    }
    catch( Throwable t )
    {
      Log.error( "Could not build MimeMessage in SendMail.buildMimeMessage()", t );
      return null;
    }
  }


  /**
   * Send the message through a mechanism based on the send order
   *
   * @param mimeMessage Message The message
   */
  private static boolean sendMessage( Message mimeMessage )
  {
    if( sendOrder == LOCAL_FIRST_REMOTE_SECOND || sendOrder == LOCAL_ONLY )
    {
      /* try to send local first */
      boolean sendLocalSuccess = sendMessageLocal( mimeMessage );

      if( sendLocalSuccess )
      {
        return true;
      }

      /* if we failed local send AND we are trying remote send... */
      if( sendOrder == LOCAL_FIRST_REMOTE_SECOND )
      {
        return sendMessageRemote( mimeMessage );
      }
    }
    else if( sendOrder == REMOTE_FIRST_LOCAL_SECOND || sendOrder == REMOTE_ONLY )
    {
      /* try to send remote first */
      boolean sendRemoteSuccess = sendMessageRemote( mimeMessage );

      if( sendRemoteSuccess )
      {
        return true;
      }

      /* if we failed remote send AND we are trying local send... */
      if( sendOrder == REMOTE_FIRST_LOCAL_SECOND )
      {
        return sendMessageLocal( mimeMessage );
      }
    }
    else
    {
      /* we had a bogus value for the sendOrder */
      Log.warning( "Unknown send order in SendMail.sendMessage()", null );
      return false;
    }

    /* if we didn't already return true, it wasn't sent! */
    return false;
  }


  /**
   * Send the message through the JavaMail API Transport object
   *
   * @param mimeMessage Message The message
   */
  private static boolean sendMessageLocal( Message mimeMessage )
  {
    try
    {
      Transport.send( mimeMessage );

      return true;
    }
    catch( Throwable t )
    {
      Log.error( "Unable to send message from SendMail.sendMessageLocal()", t );
      return false;
    }
  }


  /**
   * Send the message through the e-mail servlet
   *
   * @param mimeMessage Message The message
   */
  private static boolean sendMessageRemote( Message mimeMessage )
  {
    try
    {
      /* create the FROM field */
      String from = "";
      Address[] fromAddresses = mimeMessage.getFrom();
      if( fromAddresses != null )
      {
        for( int i = 0; i < fromAddresses.length; i++ )
        {
          if( i > 0 ) from += ",";
          from += fromAddresses[i].toString();
        }
      }

      /* create the TO field */
      String to = "";
      Address[] toAddresses = mimeMessage.getRecipients( Message.RecipientType.TO );
      if( toAddresses != null )
      {
        for( int i = 0; i < toAddresses.length; i++ )
        {
          if( i > 0 ) to += ",";
          to += toAddresses[i].toString();
        }
      }

      /* create the CC field */
      String cc = "";
      Address[] ccAddresses = mimeMessage.getRecipients( Message.RecipientType.CC );
      if( ccAddresses != null )
      {
        for( int i = 0; i < ccAddresses.length; i++ )
        {
          if( i > 0 ) cc += ",";
          cc += ccAddresses[i].toString();
        }
      }

      /* create the BCC field */
      String bcc = "";
      Address[] bccAddresses = mimeMessage.getRecipients( Message.RecipientType.BCC );
      if( bccAddresses != null )
      {
        for( int i = 0; i < bccAddresses.length; i++ )
        {
          if( i > 0 ) bcc += ",";
          bcc += bccAddresses[i].toString();
        }
      }

      /* create the SUBJECT field */
      String subject = mimeMessage.getSubject();

      /* create the MESSAGE BODY and ATTACHMENTS fields */
      String    messageBody  = null;
      ArrayList attachments  = new ArrayList();
      ArrayList contentTypes = new ArrayList();
      ArrayList fileNames    = new ArrayList();
      Object    content      = mimeMessage.getContent();

      /* pull out the message body and any attachments */
      if( content instanceof String )
      {
        messageBody = (String) content;
      }
      else if( content instanceof Multipart )
      {
        Multipart multipart     = (Multipart) content;
        int       bodyPartCount = multipart.getCount();

        for( int i = 0; i < bodyPartCount; i++ )
        {
          BodyPart        bodyPart    = multipart.getBodyPart( i );
          Object          contentPart = bodyPart.getContent();
          String          contentType = bodyPart.getDataHandler().getContentType();
          String          fileName    = bodyPart.getFileName();
          byte[]          attachment  = null;

          if( contentPart instanceof String )
          {
            if( messageBody == null )
            {
              messageBody = (String) contentPart;
              continue;
            }
            else
            {
              attachment = ( (String) contentPart ).getBytes();
            }
          }
          else if( contentPart instanceof ByteArrayInputStream )
          {
            attachment = new byte[ ( (ByteArrayInputStream) contentPart ).available() ];
            ( (ByteArrayInputStream) contentPart ).read( attachment, 0, attachment.length );
          }
          else if( contentPart instanceof FileInputStream )
          {
            attachment = new byte[ ( (FileInputStream) contentPart ).available() ];
            ( (FileInputStream) contentPart ).read( attachment, 0, attachment.length );
          }
          else
          {
            Log.warning( "Unknown body part in sendMessageRemote", null );
          }

          /* add info to ArrayLists */
          attachments.add( attachment );
          contentTypes.add( contentType );
          fileNames.add( fileName );
        }
      }
      else
      {
        System.out.println( "Unknown content class in SendMail: " + content.getClass().getName() );
      }

      /* if there were no attachments, set these lists to null so they are not put in the request message */
      if( attachments.size() == 0 )
      {
        attachments  = null;
        contentTypes = null;
        fileNames    = null;
      }

      Msg request = new Msg( IdGenerator.getId(), IMsgConst.COMMAND_SEND_MAIL );

      if( from != null ) request.put( SendMailCommand.KEY_FROM, from );
      if( to != null ) request.put( SendMailCommand.KEY_TO, to );
      if( cc != null ) request.put( SendMailCommand.KEY_CC, cc );
      if( bcc != null ) request.put( SendMailCommand.KEY_BCC, bcc );
      if( subject != null ) request.put( SendMailCommand.KEY_SUBJECT, subject );
      if( messageBody != null ) request.put( SendMailCommand.KEY_MESSAGE_BODY, messageBody );
      if( attachments != null ) request.put( SendMailCommand.KEY_ATTACHMENTS, attachments );
      if( contentTypes != null ) request.put( SendMailCommand.KEY_CONTENT_TYPES, contentTypes );
      if( fileNames != null ) request.put( SendMailCommand.KEY_FILE_NAMES, fileNames );
      if( remoteSmtpHost != null ) request.put( SendMailCommand.KEY_SMTP_HOST, remoteSmtpHost );

      Msg reply = ServletProxy.sendMsg( request, emailServletUrl.toString() );

      if( reply.hasa( IMsgConst.KEY_ERROR ) )
      {
        Log.error( "Error reply from server: " + reply.get( IMsgConst.KEY_ERROR ).toString(), null );
        return false;
      }
      else
      {
        return true;
      }
    }
    catch( Throwable t )
    {
      Log.error( "Unable to send message from SendMail.sendMessageRemote()", t );
      return false;
    }
  }


  /**
   * Test the functionality of this class.
   *
   * @param args See usage statement(s)
   */
  public static void main( String[] args ) throws Throwable
  {
    /* check command line parameters for a help option */
    if( args.length >= 1 && ( args[0] == "-h" || args[0] == "-help" || args[0] == "--help" ) || args.length == 0 )
    {
      printCommandLineHelp();
      System.exit( 0 );
    }

    /* parse command line options into a HashMap */
    HashMap commandLineArgs = new HashMap();
    try
    {
      for( int i = 0; i < args.length; i++ )
      {
        String[] arg = args[i].split( "=" );
        commandLineArgs.put( arg[0].trim(), arg[1].trim() );
      }
    }
    catch( Throwable t )
    {
      printCommandLineHelp();
      System.exit( 0 );
    }

    String from       = (String) commandLineArgs.get( "from" );
    String to         = (String) commandLineArgs.get( "to" );
    String cc         = (String) commandLineArgs.get( "cc" );
    String bcc        = (String) commandLineArgs.get( "bcc" );
    String subject    = (String) commandLineArgs.get( "subject" );
    String message    = (String) commandLineArgs.get( "message" );
    String attachment = (String) commandLineArgs.get( "attachment" );
    String mechanism  = (String) commandLineArgs.get( "mechanism" );

    SendMail.setSendOrder( SendMail.LOCAL_ONLY );
    if( mechanism != null && mechanism.equals( "local_only" ) )
    {
      SendMail.setSendOrder( SendMail.LOCAL_ONLY );
    }
    else if( mechanism != null && mechanism.equals( "remote_only" ) )
    {
      SendMail.setSendOrder( SendMail.REMOTE_ONLY );
    }
    else if( mechanism != null )
    {
      System.out.println( "Unknown send mechanism: " + mechanism );
      System.out.println( "Use local_only or remote_only.\n\n" );
      System.exit( 0 );
    }

    boolean success = false;
    if( attachment == null )
    {
      success = SendMail.sendMail( from, to, cc, bcc, subject, message );
    }
    else
    {
      success = SendMail.sendMail( from, to, cc, bcc, subject, message, attachment );
    }

    if( success )
    {
      System.out.println( "Message has been sent." );
    }
    else
    {
      System.out.println( "Error sending message." );
    }
  }


  /**
   * Print the command line help
   */
  private static void printCommandLineHelp()
  {
    System.out.println( "Usage:\n  java edu.ucar.rap.msg.SendMail from=\"\" to=\"\" cc=\"\" bcc=\"\" subject=\"\" message=\"\" attachment=\"\" mechanism=\"\"" );
    System.out.println( "    mechanism is \"local_only\" (default) or \"remote_only\"" );
  }
}


