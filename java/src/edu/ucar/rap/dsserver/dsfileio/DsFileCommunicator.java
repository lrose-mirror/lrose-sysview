// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:31 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver.dsfileio;

import java.io.IOException;

import java.net.Socket;

import java.util.Enumeration;
import java.util.NoSuchElementException;

import edu.ucar.rap.didss.DsMsgPart;
import edu.ucar.rap.didss.DsUrl;
import edu.ucar.rap.didss.DsUrlInvalidException;

import edu.ucar.rap.util118.CSerializableInputStream;
import edu.ucar.rap.util118.CSerializableOutputStream;


/********************************************************************
 * Class handling communications using the DS File I/O protocol.  The
 * DS File I/O protocol is described in <dsserver/DsFileIoMsg.hh>.
 *
 * @author Nancy Rehak
 */

public class DsFileCommunicator
{
  /**
   * The URL we are using to access the data.
   */

  private DsUrl _url;

  /**
   * The socket used for communicating with a server.
   */

  private Socket _serverSocket;

  /**
   * The input stream we are using when talking to a server.
   */

  private CSerializableInputStream _serverInputStream;

  /**
   * The output stream we are using when talking to a server.
   */

  private CSerializableOutputStream _serverOutputStream;

  /**
   * Information about the file after the last operation performed.
   */

  private FileInfo _fileInfo = new FileInfo();


  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new DsFile communicator.
   */

  public DsFileCommunicator()
  {
  }


  ///////////////
  // Finalizer //
  ///////////////

  /************************************
   * Closes any socket connections and reclaims system resources.
   *
   * @exception IOException  if there is an error closing the socket.
   */

  protected void finalize()
    throws IOException
  {
    if (_serverSocket != null)
      _serverSocket.close();
  }


  //////////////////////////////////////////
  // Methods for communicating with files //
  //////////////////////////////////////////

  /************************************
   * Open a connection to the given file using the given read/write mode.
   *
   * @param   url_string   URL describing the file to open.
   * @param   mode         mode for openning the file ("w" for write,
   *                          "r" for read).
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   * @exception DsUrlInvalidException
   *               if the URL string is invalid.
   */

  public void fOpen(String url_string, String mode)
    throws DsFileNotYetImplementedException,
           DsFileCommunicationErrorException,
           DsUrlInvalidException
  {
    _fileInfo.clear();

    // Create the URL

    _url = new DsUrl(url_string);

    // Process the command

    if (_url.isLocalhost())
    {
      _fOpenLocal(mode);
    }
    else
    {
      _fOpenRemote(mode);
    }
  }

  /************************************
   * Close an open connection to a file.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  public void fClose()
    throws DsFileNotYetImplementedException,
           DsFileCommunicationErrorException
  {
    _fileInfo.clear();

    // Process the command

    if (_url.isLocalhost())
    {
      _fCloseLocal();
    }
    else
    {
      _fCloseRemote();
    }
  }

  /************************************
   * Writes the given byte array to the currently open file.
   *
   * @param   data        data to write to the file.
   * @param   elem_size   the size of each element to be written.
   * @param   num_elem    the number of elements to be written.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  public void fWrite(byte[] data, int elem_size, int num_elem)
    throws DsFileNotYetImplementedException,
           DsFileCommunicationErrorException
  {
    _fileInfo.clear();

   // Process the command

    if (_url.isLocalhost())
    {
      _fWriteLocal(data, elem_size, num_elem);
    }
    else
    {
      _fWriteRemote(data, elem_size, num_elem);
    }
  }

  /************************************
   * Reads the indicated data from the currently open file.  At the end
   * of this routine, the nElements value of the local FileInfo object
   * will contain the number of elements read from the file.
   *
   * @param   elem_size   the size of each element to be read.
   * @param   num_elem    the number of elements to be read.
   *
   * @return   the data read from the file.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  public byte[] fRead(int elem_size, int num_elem)
    throws DsFileNotYetImplementedException,
           DsFileCommunicationErrorException
  {
    _fileInfo.clear();

    // Process the command

    if (_url.isLocalhost())
    {
      return _fReadLocal(elem_size, num_elem);
    }
    else
    {
      return _fReadRemote(elem_size, num_elem);
    }
  }

  /************************************
   * Writes the given string to the currently open file.
   *
   * @param   string   the string to write to the file.
   *
   * @return   true if the put was successful, false otherwise.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  public boolean fPuts(String string)
    throws DsFileNotYetImplementedException,
           DsFileCommunicationErrorException
  {
    _fileInfo.clear();

    // Process the command

    if (_url.isLocalhost())
    {
      return _fPutsLocal(string);
    }
    else
    {
      return _fPutsRemote(string);
    }
  }

  /************************************
   * Gets the next string from the current file, the string defined as
   * all characters up to the next carriage return or to the maximum
   * number of characters specified.
   *
   * @param   max_chars   the maximum number of characters to retrieve
   *                         for the string.
   *
   * @return  the string retrieved from the file.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  public String fGets(int max_chars)
    throws DsFileNotYetImplementedException,
           DsFileCommunicationErrorException
  {
    _fileInfo.clear();

    // Process the command

    if (_url.isLocalhost())
    {
      return _fGetsLocal(max_chars);
    }
    else
    {
      return _fGetsRemote(max_chars);
    }
  }

  /************************************
   * Moves the file pointer of the current file as indicated.
   *
   * @param   offset     number of bytes to move the file pointer.
   * @param   whence     where to move the file pointer from (SEEK_CUR,
   *                        SEEK_SET or SEEK_END).
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   *
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_SET
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_END
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_CUR
   */

  public void fSeek(int offset, int whence)
    throws DsFileNotYetImplementedException,
           DsFileCommunicationErrorException
  {
    _fileInfo.clear();

    // Process the command

    if (_url.isLocalhost())
    {
      _fSeekLocal(offset, whence);
    }
    else
    {
      _fSeekRemote(offset, whence);
    }
  }

  /************************************
   * Retrieves the current file pointer position for the current file.
   *
   * @return    the current file pointer position in bytes from the
   *               beginning of the file.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  public int fTell()
    throws DsFileNotYetImplementedException,
           DsFileCommunicationErrorException
  {
    _fileInfo.clear();

    // Process the command

    if (_url.isLocalhost())
    {
      return _fTellLocal();
    }
    else
    {
      return _fTellRemote();
    }
  }

  /************************************
   * Retrieves the current file status information.
   *
   * @return    the current file status information.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  public FileStatus fStat()
    throws DsFileNotYetImplementedException,
           DsFileCommunicationErrorException
  {
    _fileInfo.clear();

    // Process the command

    if (_url.isLocalhost())
    {
      return _fStatLocal();
    }
    else
    {
      return _fStatRemote();
    }
  }


  ////////////////////////////////////////////////
  // Methods for communicating with local files //
  ////////////////////////////////////////////////

  /************************************
   * Open the given local file.
   *
   * @param   mode         mode for openning the file ("w" for write,
   *                          "r" for read).
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   */

  private void _fOpenLocal(String mode)
    throws DsFileNotYetImplementedException
  {
    throw(new DsFileNotYetImplementedException
	  ("Local file operations not yet implemented"));
  }

  /************************************
   * Close the current local file.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   */

  private void _fCloseLocal()
    throws DsFileNotYetImplementedException
  {
    throw(new DsFileNotYetImplementedException
	  ("Local file operations not yet implemented"));
  }

  /************************************
   * Writes the given byte array to the currently open file.
   *
   * @param   data        data to write to the file.
   * @param   elem_size   the size of each element to be written.
   * @param   num_elems   the number of elements to be written.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   */

  private void _fWriteLocal(byte[] data, int elem_size, int num_elems)
    throws DsFileNotYetImplementedException
  {
    throw(new DsFileNotYetImplementedException
	  ("Local file operations not yet implemented"));
  }

  /************************************
   * Reads the indicated data from the currently open file.
   *
   * @param   elem_size   the size of each element to be read.
   * @param   num_elems   the number of elements to be read.
   *
   * @return   the data read from the file.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   */

  private byte[] _fReadLocal(int elem_size, int num_elems)
    throws DsFileNotYetImplementedException
  {
    throw(new DsFileNotYetImplementedException
	  ("Local file operations not yet implemented"));
  }

  /************************************
   * Writes the given string to the current file.
   *
   * @param   string    the string to write to the file.
   *
   * @return   true if the put was successful, false otherwise.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   */

  private boolean _fPutsLocal(String string)
    throws DsFileNotYetImplementedException
  {
    throw(new DsFileNotYetImplementedException
	  ("Local file operations not yet implemented"));
  }

  /************************************
   * Retrieves the next string from the current file.
   *
   * @param   max_chars   maximum number of characters to retrieve from file.
   *
   * @return  the string read from the file.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   */

  private String _fGetsLocal(int max_chars)
    throws DsFileNotYetImplementedException
  {
    throw(new DsFileNotYetImplementedException
	  ("Local file operations not yet implemented"));
  }

  /************************************
   * Moves the file pointer of the current file as indicated.
   *
   * @param   offset     number of bytes to move the file pointer.
   * @param   whence     where to move the file pointer from (SEEK_CUR,
   *                        SEEK_SET or SEEK_END).
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   *
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_SET
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_END
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_CUR
   */

  private void _fSeekLocal(int offset, int whence)
    throws DsFileNotYetImplementedException
  {
    throw(new DsFileNotYetImplementedException
	  ("Local file operations not yet implemented"));
  }

  /************************************
   * Retrieves the current file pointer position for the current file.
   *
   * @return    the current file pointer position in bytes from the
   *               beginning of the file.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   */

  private int _fTellLocal()
    throws DsFileNotYetImplementedException
  {
    throw(new DsFileNotYetImplementedException
	  ("Local file operations not yet implemented"));
  }

  /************************************
   * Retrieves the current file status information.
   *
   * @return    the current file status information.
   *
   * @exception DsFileNotYetImplementedException
   *               for operations that are not yet implemented
   */

  private FileStatus _fStatLocal()
    throws DsFileNotYetImplementedException
  {
    throw(new DsFileNotYetImplementedException
	  ("Local file operations not yet implemented"));
  }


  /////////////////////////////////////////////////
  // Methods for communicating with remote files //
  /////////////////////////////////////////////////

  /************************************
   * Open a connection to the given file server using the given mode.
   *
   * @param   mode         mode for openning the file ("w" for write,
   *                          "r" for read).
   *
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  private void _fOpenRemote(String mode)
    throws DsFileCommunicationErrorException
  {
    ReturnMsg return_message;

    try
    {
      // Open the socket to the server and get the associated
      // streams.

      _serverSocket = new Socket(_url.getHost(), _url.getPort());

      _serverInputStream =
	new CSerializableInputStream(_serverSocket.getInputStream());
      _serverOutputStream =
	new CSerializableOutputStream(_serverSocket.getOutputStream());

      // Send the message to the server

      return_message =
	_sendMessage(new FopenMsg(_url.toString(), mode));

      if (return_message.getMode() != DsFileIoMsg.FOPEN_SUBTYPE)
      {
	_clearConnection();

	throw(new DsFileCommunicationErrorException
	      ("Incorrect return messagetype " +
	       return_message.getMode() +
	       " received in response to FOPEN message."));
      }

    }
    catch (Exception exc)
    {
      _clearConnection();

      throw(new DsFileCommunicationErrorException
	    ("Error talking to server: " + exc.getMessage()));
    }

    _updateFileInfo(return_message);

  }

  /************************************
   * Close an open connection to a file server.
   *
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  private void _fCloseRemote()
    throws DsFileCommunicationErrorException
  {
    ReturnMsg return_message;

    try
    {
      // Send the message to the server

      return_message =
	_sendMessage(new FcloseMsg());

      if (return_message.getMode() != DsFileIoMsg.FCLOSE_SUBTYPE)
      {
	_clearConnection();

	throw(new DsFileCommunicationErrorException
	      ("Incorrect return messagetype " +
	       return_message.getMode() +
	       " received in response to FCLOSE message."));
      }

    }
    catch (Exception exc)
    {
      throw(new DsFileCommunicationErrorException
	    ("Error talking to server: " + exc.getMessage()));
    }
    finally
    {
      _clearConnection();
    }

    _updateFileInfo(return_message);

  }

  /************************************
   * Writes the given byte array to the currently open file server.
   *
   * @param   data        data to write to the file.
   * @param   elem_size   the size of each element to be written.
   * @param   num_elems   the number of elements to be written.
   *
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  private void _fWriteRemote(byte[] data, int elem_size, int num_elems)
    throws DsFileCommunicationErrorException
  {
    ReturnMsg return_message;

    try
    {
      // Send the message to the server

      return_message =
	_sendMessage(new FwriteMsg(data, elem_size, num_elems));

      if (return_message.getMode() != DsFileIoMsg.FWRITE_SUBTYPE)
      {
	_clearConnection();

	throw(new DsFileCommunicationErrorException
	      ("Incorrect return messagetype " +
	       return_message.getMode() +
	       " received in response to FWRITE message."));
      }

    }
    catch (Exception exc)
    {
      _clearConnection();

      throw(new DsFileCommunicationErrorException
	    ("Error talking to server: " + exc.getMessage()));
    }

    _updateFileInfo(return_message);
  }

  /************************************
   * Reads the indicated data from the currently open file server.
   *
   * @param   elem_size   the size of each element to be read.
   * @param   num_elems   the number of elements to be read.
   *
   * @return   the data read from the file.
   *
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  private byte[] _fReadRemote(int elem_size, int num_elems)
    throws DsFileCommunicationErrorException
  {
    ReturnMsg return_message;

    try
    {
      // Send the message to the server

      return_message =
	_sendMessage(new FreadMsg(elem_size, num_elems));

      if (return_message.getMode() != DsFileIoMsg.FREAD_SUBTYPE)
      {
	_clearConnection();

	throw(new DsFileCommunicationErrorException
	      ("Incorrect return messagetype " +
	       return_message.getMode() +
	       " received in response to FREAD message."));
      }

    }
    catch (Exception exc)
    {
      _clearConnection();

      throw(new DsFileCommunicationErrorException
	    ("Error talking to server: " + exc.getMessage()));
    }

    // Get the return information from the return message

    byte[] data;

    try
    {
      Enumeration data_part_enum =
	return_message.getPartsByType(DsFileIoMsg.DATA_PART);

      DsMsgPart data_part = (DsMsgPart)data_part_enum.nextElement();
      data = data_part.getData();
    }
    catch (Exception exc)
    {
      throw(new DsFileCommunicationErrorException
	    ("Error retrieving data part from FREAD return message"));
    }

    _updateFileInfo(return_message);

    return data;
  }

  /************************************
   * Writes the given string to the current file.
   *
   * @param   string       the string to write to the file.
   *
   * @return   true if the put was successful, false otherwise.
   *
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  private boolean _fPutsRemote(String string)
    throws DsFileCommunicationErrorException
  {
    ReturnMsg return_message;

    try
    {
      // Send the message to the server

      return_message =
	_sendMessage(new FputsMsg(string));

      if (return_message.getMode() != DsFileIoMsg.FPUTS_SUBTYPE)
      {
	_clearConnection();

	throw(new DsFileCommunicationErrorException
	      ("Incorrect return messagetype " +
	       return_message.getMode() +
	       " received in response to FPUTS message."));
      }

    }
    catch (Exception exc)
    {
      _clearConnection();

      throw(new DsFileCommunicationErrorException
	    ("Error talking to server: " + exc.getMessage()));
    }

    _updateFileInfo(return_message);

    return !return_message.isError();
  }

  /************************************
   * Reads the next string from the current file.
   *
   * @param   max_chars    maximum number of characters to read for the string.
   *
   * @return  the string read from the file.
   *
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  private String _fGetsRemote(int max_chars)
    throws DsFileCommunicationErrorException
  {
    ReturnMsg return_message;

    try
    {
      // Send the message to the server

      return_message =
	_sendMessage(new FgetsMsg(max_chars));

      if (return_message.getMode() != DsFileIoMsg.FGETS_SUBTYPE)
      {
	_clearConnection();

	throw(new DsFileCommunicationErrorException
	      ("Incorrect return messagetype " +
	       return_message.getMode() +
	       " received in response to FGETS message."));
      }

    }
    catch (Exception exc)
    {
      _clearConnection();

      throw(new DsFileCommunicationErrorException
	    ("Error talking to server: " + exc.getMessage()));
    }

    // Get the string from the return message

    String string;

    try
    {
      Enumeration data_part_enum =
	return_message.getPartsByType(DsFileIoMsg.DATA_PART);

      DsMsgPart data_part = (DsMsgPart)data_part_enum.nextElement();

      string = new String(data_part.getData());

    }
    catch (NoSuchElementException nse_exc)
    {
      return null;
    }
    catch (Exception exc)
    {
      throw(new DsFileCommunicationErrorException
	    ("Error retrieving data part from FGETS return message"));
    }

    _updateFileInfo(return_message);

    return string;
  }

  /************************************
   * Moves the file pointer of the current file as indicated.
   *
   * @param   offset     number of bytes to move the file pointer.
   * @param   whence     where to move the file pointer from (SEEK_CUR,
   *                        SEEK_SET or SEEK_END).
   *
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   *
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_SET
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_END
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_CUR
   */

  private void _fSeekRemote(int offset, int whence)
    throws DsFileCommunicationErrorException
  {
    ReturnMsg return_message;

    try
    {
      // Send the message to the server

      return_message =
	_sendMessage(new FseekMsg(offset, whence));

      if (return_message.getMode() != DsFileIoMsg.FSEEK_SUBTYPE)
      {
	_clearConnection();

	throw(new DsFileCommunicationErrorException
	      ("Incorrect return messagetype " +
	       return_message.getMode() +
	       " received in response to FSEEK message."));
      }

    }
    catch (Exception exc)
    {
      _clearConnection();

      throw(new DsFileCommunicationErrorException
	    ("Error talking to server: " + exc.getMessage()));
    }

    _updateFileInfo(return_message);

  }

  /************************************
   * Retrieves the current file pointer position for the current file.
   *
   * @return    the current file pointer position in bytes from the
   *               beginning of the file.
   *
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  private int _fTellRemote()
    throws DsFileCommunicationErrorException
  {
    ReturnMsg return_message;

    try
    {
      // Send the message to the server

      return_message =
	_sendMessage(new FtellMsg());

      if (return_message.getMode() != DsFileIoMsg.FTELL_SUBTYPE)
      {
	_clearConnection();

	throw(new DsFileCommunicationErrorException
	      ("Incorrect return messagetype " +
	       return_message.getMode() +
	       " received in response to FTELL message."));
      }

    }
    catch (Exception exc)
    {
      _clearConnection();

      throw(new DsFileCommunicationErrorException
	    ("Error talking to server: " + exc.getMessage()));
    }

    _updateFileInfo(return_message);

    return _fileInfo.getFilePos();

  }

  /************************************
   * Retrieves the current file status information.
   *
   * @return    the current file status information.
   *
   * @exception DsFileCommunicationErrorException
   *               for any error while trying to communicate with the server.
   */

  private FileStatus _fStatRemote()
    throws DsFileCommunicationErrorException
  {
    ReturnMsg return_message;

    try
    {
      // Send the message to the server

      return_message =
	_sendMessage(new FstatMsg());

      if (return_message.getMode() != DsFileIoMsg.FSTAT_SUBTYPE)
      {
	_clearConnection();

	throw(new DsFileCommunicationErrorException
	      ("Incorrect return messagetype " +
	       return_message.getMode() +
	       " received in response to FSTAT message."));
      }

    }
    catch (Exception exc)
    {
      _clearConnection();

      throw(new DsFileCommunicationErrorException
	    ("Error talking to server: " + exc.getMessage()));
    }

    _updateFileInfo(return_message);

    return new FileStatus(_fileInfo.getFileSize(),
			  _fileInfo.getFileAccessTime(),
			  _fileInfo.getFileModifyTime(),
			  _fileInfo.getFileChangeTime());

  }

  /************************************
   * Sends the given message to the server specified by the internal
   * URL.
   *
   * @param  message    the message to send to the server.
   *
   * @exception IOException   if there is an exception generated during the
   *                          I/O operations.
   */

  private ReturnMsg _sendMessage(DsFileIoMsg message)
    throws IOException
  {
    // Send the message to the server

    message.write(_serverOutputStream);

    // Get the return message from the server

    return new ReturnMsg(_serverInputStream);
  }

  /************************************
   * Updates the local file information object from the given
   * return message.
   *
   * @param  message    the return message with the file information.
   *
   * @exception DsFileCommunicationErrorException if the return message
   *                       contain a file information part.
   */

  private void _updateFileInfo(ReturnMsg message)
    throws DsFileCommunicationErrorException
  {
    try
    {
      Enumeration info_part_enum =
	message.getPartsByType(DsFileIoMsg.INFO_PART);

      DsMsgPart info_part = (DsMsgPart)info_part_enum.nextElement();
      _fileInfo = new FileInfo(info_part.getData());
    }
    catch (Exception exc)
    {
      _fileInfo.clear();

      throw(new DsFileCommunicationErrorException
	    ("Error retrieving file info part from FWRITE return message"));
    }
  }


  /////////////////////
  // Utility methods //
  /////////////////////

  /************************************
   * Clears all of the server connection fields.
   */

  private void _clearConnection()
  {
    // Close the socket if it is currently open

    if (_serverSocket != null)
    {
      try
      {
	_serverSocket.close();
      }
      catch (IOException exc)
      {
	// Do nothing
      }
    }

    _url = null;
    _serverSocket = null;
    _serverInputStream = null;
    _serverOutputStream = null;
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /************************************
   * Retrieves the file information object describing the file status
   * after the last operation.
   *
   * @return    the current FileInfo object.
   */

  public FileInfo getFileInfo()
  {
    return _fileInfo;
  }


}
