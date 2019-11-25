// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:5:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg.command;


import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import java.util.*;


public class SendMailCommand implements ICommand
{
  public final static String KEY_FROM          = "key From";
  public final static String KEY_TO            = "key To";
  public final static String KEY_CC            = "key Cc";
  public final static String KEY_BCC           = "key Bcc";
  public final static String KEY_SUBJECT       = "key Subject";
  public final static String KEY_MESSAGE_BODY  = "key Message Body";
  public final static String KEY_ATTACHMENTS   = "key Attachments";
  public final static String KEY_CONTENT_TYPES = "key Content Types";
  public final static String KEY_FILE_NAMES    = "key File Names";
  public final static String KEY_ATTACHMENT    = "key Attachment";
  public final static String KEY_CONTENT_TYPE  = "key Content Type";
  public final static String KEY_FILE_NAME     = "key File Name";
  public final static String KEY_SMTP_HOST     = "key SMTP Host";


  public SendMailCommand()
  {
  }


  /**
   * Send an e-mail message
   *
   * @param request Msg Must contain a minumum of: KEY_FROM, (KEY_TO or KEY_CC or KEY_BCC), KEY_MESSAGE_BODY
   * @param response Msg May contain a KEY_ERROR which is a key error
   * @return boolean
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    try
    {
      String    from         = (String) request.get( KEY_FROM );
      String    to           = (String) request.get( KEY_TO );
      String    cc           = (String) request.get( KEY_CC );
      String    bcc          = (String) request.get( KEY_BCC );
      String    subject      = (String) request.get( KEY_SUBJECT );
      String    message      = (String) request.get( KEY_MESSAGE_BODY );
      ArrayList attachments  = (ArrayList) request.get( KEY_ATTACHMENTS );
      ArrayList contentTypes = (ArrayList) request.get( KEY_CONTENT_TYPES );
      ArrayList fileNames    = (ArrayList) request.get( KEY_FILE_NAMES );
      byte[]    attachment   = (byte[]) request.get( KEY_ATTACHMENT );
      String    contentType  = (String) request.get( KEY_CONTENT_TYPE );
      String    fileName     = (String) request.get( KEY_FILE_NAME );
      String    smtpHost     = (String) request.get( KEY_SMTP_HOST );
      boolean   success      = false;

      SendMail.initialize();
      SendMail.setSendOrder( SendMail.LOCAL_ONLY );

      if( smtpHost != null )
      {
        SendMail.setLocalSmtpHost( smtpHost );
      }

      if( attachments != null && contentTypes != null && fileNames != null )
      {
        success = SendMail.sendMail( from, to, cc, bcc, subject, message, attachments, contentTypes, fileNames );
      }
      else if( attachment != null && contentType != null && fileName != null )
      {
        success = SendMail.sendMail( from, to, cc, bcc, subject, message, attachment, contentType, fileName );
      }
      else
      {
        success = SendMail.sendMail( from, to, cc, bcc, subject, message );
      }
      /*** DO NOT USE sendMail METHODS HERE WHICH CAN GRAB LOCAL FILES!!! ***/
      /*** THIS IS A SECURITY ISSUE ***/

      return success;
    }
    catch( Throwable t )
    {
      Log.error( "Could not sent mail", t );
      response.error( "SendMailCommand failed.", t );
      return false;
    }
  }
}


