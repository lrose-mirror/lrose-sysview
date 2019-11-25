// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 14:50:33 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg;
import edu.ucar.rap.util.log.Severity;

/**
 *  This interface contains constants required by all messages.
 *  Applications will want to extend this interface to provide
 *  specific constants required by the application.
 */
public interface IMsgConst {

  //  First two keys are required for valid messages.
  public final static String KEY_COMMAND = "command";
  public final static String KEY_ID      = "id";

  //  Message commands - values for KEY_COMMAND
  //public final static String COMMAND_LOGIN        = "Login";
  //public final static String COMMAND_QUIT         = "Quit";
  public final static String COMMAND_LOG            = "edu.ucar.rap.msg.command.LogCommand";
  public final static String COMMAND_GET_TIME       = "edu.ucar.rap.msg.command.GetTimeCommand";
  public final static String COMMAND_GET_FILE       = "edu.ucar.rap.msg.command.GetFileCommand";
  public final static String COMMAND_SEND_FILE      = "edu.ucar.rap.msg.command.SendFileCommand";
  public final static String COMMAND_SEND_MAIL      = "edu.ucar.rap.msg.command.SendMailCommand";
  public final static String COMMAND_SEND_MAIL_JAVA = "edu.ucar.rap.msg.command.SendMailJavaCommand";
  public final static String COMMAND_LIST_DIRECTORY = "edu.ucar.rap.msg.command.ListDirectoryCommand";
  public final static String COMMAND_CREATE_DIRECTORY = "edu.ucar.rap.msg.command.CreateDirectoryCommand";
  public final static String COMMAND_REMOVE_FILE    = "edu.ucar.rap.msg.command.RemoveFileCommand";
  //public final static String COMMAND_PING         = "Ping";
  public final static String COMMAND_MSG_FORWARD    = "edu.ucar.rap.msg.command.MsgForwardCommand";

  // If a command fails on the server, we might get this back in the reply Msg
  //public final static String COMMAND_FAILED      = "Failure";

  // COMMAND_LOG Keys - Also used for ERRORS in a Msg response
  public final static String KEY_ERROR             = "error";
//  public final static String KEY_ERROR_SEVERITY    = "error_severity";    // See: VALUE_SEVERITY_xxx
//  public final static String KEY_ERROR_DESCRIPTION = "error_description";
//  public final static String KEY_ERROR_EXCEPTION   = "error_exception";   // ExceptionToString( t )
  public final static String KEY_LOG_INFO = "log_info";

  // Responses expect a boolean value for this key
  public final static String KEY_COMMAND_SUCCESS      = "success";

  public final static String KEY_FORWARDED_MESSAGE      = "Key Forwarded Message";
  public final static String KEY_FORWARDED_MESSAGE_HOST = "Key Forwarded Message Host";
  public final static String KEY_FORWARDED_MESSAGE_PORT = "Key Forwarded Message Port";

  // KEY_LOG_SEVERITY Values
  public final static Integer VALUE_SEVERITY_FATAL   = new Integer( Severity.FATAL );
  public final static Integer VALUE_SEVERITY_ERROR   = new Integer( Severity.ERROR );
  public final static Integer VALUE_SEVERITY_WARNING = new Integer( Severity.WARNING );
  public final static Integer VALUE_SEVERITY_INFO    = new Integer( Severity.INFO );
  public final static Integer VALUE_SEVERITY_DEBUG   = new Integer( Severity.DEBUG );
  public final static Integer VALUE_SEVERITY_VERBOSE_DEBUG = new Integer( Severity.VERBOSE_DEBUG );

}


