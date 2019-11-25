// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:5:12 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg.command;


import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;

import java.util.*;


public class SendMailJavaCommand implements ICommand
{
  public final static String KEY_FROM = "key From";
  public final static String KEY_TO = "key To";
  public final static String KEY_CC = "key Cc";
  public final static String KEY_BCC = "key Bcc";
  public final static String KEY_SUBJECT = "key Subject";
  public final static String KEY_MESSAGEBODY = "key Message Body";
  public final static String KEY_ATTACHMENT_CONTENTS = "key Attachment Content";
  public final static String KEY_ATTACHMENT_CONTENT_TYPE = "key Attachment Type";
  public final static String KEY_ATTACHMENT_FILENAME = "key Attachment FileName";
  public final static String KEY_SMTPHOST = "key SmtpHost";


  public SendMailJavaCommand()
  {
  }

  public boolean handleCommand(Msg request, Msg response)
  {
    try
    {
      String from = (String)request.get( KEY_FROM );
      String to = (String)request.get( KEY_TO );
      String cc = (String)request.get( KEY_CC );
      String bcc = (String)request.get( KEY_BCC );
      String subject = (String)request.get( KEY_SUBJECT );
      String messagebody = (String)request.get( KEY_MESSAGEBODY );
      ArrayList attachmentcontents = (ArrayList)request.get(KEY_ATTACHMENT_CONTENTS);
      ArrayList contentType = (ArrayList)request.get( KEY_ATTACHMENT_CONTENT_TYPE );
      ArrayList fileName = (ArrayList)request.get( KEY_ATTACHMENT_FILENAME );
      String smtpHost = (String)request.get( KEY_SMTPHOST );

      SendJavaMail sm = new SendJavaMail( smtpHost);
      boolean success = false;

      if( attachmentcontents != null)
      {
        success = sm.mailto( from, to, cc, bcc, subject, messagebody, attachmentcontents, contentType, fileName );
      }
      else if(fileName != null)
      {
        success = sm.mailto( from, to, cc, bcc, subject, messagebody, fileName );
      }
      else
      {
        success = sm.mailto( from, to, cc, bcc, subject, messagebody);
      }

      return success;
    }
    catch( Throwable t )
    {
      Log.error( "Could not sent mail", t );
      response.error( "SendMailJavaCommand failed.", t );
      return false;
    }
  }
}


