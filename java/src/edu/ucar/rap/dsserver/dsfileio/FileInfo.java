// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver.dsfileio;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import edu.ucar.rap.util118.CSerializableInputStream;


/************************************************
 * Class containing information about a file used for requesting
 * operations on the file in a DsFileIoMsg.
 *
 * @author Nancy Rehak
 */

public class FileInfo
{
  /////////////////////
  // Constant values //
  /////////////////////

  /**
   * The number of spare integer fields at the end of this structure
   * when passed over a socket.
   */

  private static final int SPARE_INTS = 7;
  

  /////////////////
  // Data fields //
  /////////////////

  /**
   * The size of a single file element.  This field is used
   * in the following messages in the indicated ways:
   * <DL>
   * <DT>FWRITE_SUBTYPE</DT>
   * <DD>
   * the size of a single element to be written to the file.
   * </DD>
   * <DT>FREAD_SUBTYPE</DT>
   * <DD>
   * the size of a single element to be read from the file.
   * </DD>
   * <DT>FGETS_SUBTYPE</DT>
   * <DD>
   * the maximum size of the character string to get from the file.
   * </DD>
   * </DL>
   */

  private int _elementSize;
  
  /**
   * The number of elements in the file.  This field is used
   * in the following messages in the indicated ways:
   * <DL>
   * <DT>FWRITE_SUBTYPE</DT>
   * <DD>
   * the number of elements to write to the file.
   * </DD>
   * <DT>FWRITE_SUBTYPE return</DT>
   * <DD>
   * The number of elements written to the file.
   * </DD>
   * <DT>FREAD_SUBTYPE</DT>
   * <DD>
   * the number of elements to read from the file.
   * </DD>
   * <DT>FREAD_SUBTYPE return</DT>
   * <DD>
   * the number of elements read from the file.
   * </DD>
   * </DL>
   */

  private int _nElements;
  
  /**
   * The offset used in file seek commands.  This field is used
   * in the following messages in the indicated ways:
   * <DL>
   * <DT>FSEEK_SUBTYPE</DT>
   * <DD>
   * the offset, in bytes, for the seek.
   * </DD>
   * </DL>
   */

  private int _offset;
  
  /**
   * The beginning point for a file seek operation.  This field is
   * used in the following messages in the indicated ways:
   * <DL>
   * <DT>FSEEK_SUBTYPE</DT>
   * <DD>
   * indicates where to begin the seek operation.
   * </DD>
   * </DL>
   *
   * @see edu.ucar.rap.dsserver#SEEK_SET
   * @see edu.ucar.rap.dsserver#SEEK_END
   * @see edu.ucar.rap.dsserver#SEEK_CUR
   */

  private int _whence;
  
  /**
   * The current position of the file pointer in number of bytes
   * from the beginning of the file.  This field is used in the
   * following messages in the indicated ways:
   * <DL>
   * <DT>FTELL_SUBTYPE return</DT>
   * <DD>
   * gives the current position of the file pointer within the file.
   * </DD>
   * </DL>
   */

  private int _filePos;
  
  /**
   * The current file size in bytes.  This field is used in the following
   * messages in the indicated ways:
   * <DL>
   * <DT>FSTAT_SUBTYPE reply</DT>
   * <DD>
   * gives the current file size in bytes.
   * </DD>
   * </DL>
   */

  private int _fileSize;
  
  /**
   * The latest access time of the file in seconds since Jan 1, 1970.
   * This field is used in the following messages in the indicated ways:
   * <DL>
   * <DT>FSTAT_SUBTYPE reply</DT>
   * <DD>
   * gives the latest access time of the file.
   * </DD>
   * </DL>
   */

  private int _fileAccessTime;
  
  /**
   * The latest modify time of the file in seconds since Jan 1, 1970.
   * This field is used in the following messages in the indicated ways:
   * <DL>
   * <DT>FSTAT_SUBTYPE reply</DT>
   * <DD>
   * gives the latest modify time of the file.
   * </DD>
   * </DL>
   */

  private int _fileModifyTime;
  
  /**
   * The latest change time of the file in seconds since Jan 1, 1970.
   * This field is used in the following messages in the indicated ways:
   * <DL>
   * <DT>FSTAT_SUBTYPE reply</DT>
   * <DD>
   * gives the latest change time of the file.
   * </DD>
   * </DL>
   */

  private int _fileChangeTime;
  

  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new, blank information object.
   */

  public FileInfo()
  {
    _elementSize = 0;
    _nElements = 0;
    _offset = 0;
    _whence = 0;
    _filePos = 0;
    _fileSize = 0;
    _fileAccessTime = 0;
    _fileModifyTime = 0;
    _fileChangeTime = 0;
  }


  /************************************
   * Creates a FileInfo object from the data in the given
   * byte array.
   *
   * @param  data    file info data in byte array format.
   *
   * @exception IOException
   *                 if there is an error reading the information
   *                   from the byte array.
   */

  public FileInfo(byte[] data)
    throws IOException
  {
    // Create an input stream from the byte data

    CSerializableInputStream stream =
      new CSerializableInputStream(new ByteArrayInputStream(data));
    
    loadFromStream(stream);
  }


  ///////////////////////////////////////////
  // Methods for loading data from streams //
  ///////////////////////////////////////////

  /************************************
   * Loads the file info data from the given stream.
   *
   * @param   stream   stream to read the data from.
   *
   * @exception IOException
   *                   if there is an error loading the data from the
   *                     stream.
   */

  public void loadFromStream(CSerializableInputStream stream)
    throws IOException
  {
    setElementSize(stream.readInt());
    setNElements(stream.readInt());
    setOffset(stream.readInt());
    setWhence(stream.readInt());
    setFilePos(stream.readInt());
    setFileSize(stream.readInt());
    setFileAccessTime(stream.readInt());
    setFileModifyTime(stream.readInt());
    setFileChangeTime(stream.readInt());
  }


  //////////////////////
  // Printing methods //
  //////////////////////

  /************************************
   * Prints the file info to the given PrintStream.
   *
   * @param   stream   stream to write to.
   */

  public void print(PrintStream stream)
  {
    stream.println();
    stream.println("FileInfo data:");
    stream.println("   element size = " + _elementSize);
    stream.println("   num elements = " + _nElements);
    stream.println("   offset = " + _offset);
    stream.println("   whence = " + _whence);
    stream.println("   file pos = " + _filePos);
    stream.println("   file size = " + _fileSize);
    stream.println("   file access time = " + _fileAccessTime);
    stream.println("   file modify time = " + _fileModifyTime);
    stream.println("   file change time = " + _fileChangeTime);
    stream.println();
    
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /************************************
   * Clears all of the current file information.
   */

  public void clear()
  {
    setElementSize(0);
    setNElements(0);
    setOffset(0);
    setWhence(0);
    setFilePos(0);
    setFileSize(0);
    setFileAccessTime(0);
    setFileModifyTime(0);
    setFileChangeTime(0);
  }

  /************************************
   * Sets the element size to the given value
   *
   * @param   size   the element size.
   */

  public void setElementSize(int size)
  {
    _elementSize = size;
  }

  /************************************
   * Retrieves the element size
   *
   * @return   the element size.
   */

  public int getElementSize()
  {
    return _elementSize;
  }

  /************************************
   * Sets the number of elements to the given value
   *
   * @param  n_elements   the number of elements.
   */

  public void setNElements(int n_elements)
  {
    _nElements = n_elements;
  }

  /************************************
   * Retrieves the number of elements
   *
   * @return  the number of elements.
   */

  public int getNElements()
  {
    return _nElements;
  }

  /************************************
   * Sets the file offset to the given value
   *
   * @param   offset   the file offset.
   */

  public void setOffset(int offset)
  {
    _offset = offset;
  }

  /************************************
   * Retrieves the file offset
   *
   * @return   the file offset.
   */

  public int getOffset()
  {
    return _offset;
  }

  /************************************
   * Sets the whence value to the given value
   *
   * @param   whence   the whence value.
   *
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_SET
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_END
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_CUR
   */

  public void setWhence(int whence)
  {
    _whence = whence;
  }

  /************************************
   * Retrieves the whence value
   *
   * @return   the whence value.
   *
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_SET
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_END
   * @see edu.ucar.rap.dsserver.dsfileio.DsFileIoMsg#SEEK_CUR
   */

  public int getWhence()
  {
    return _whence;
  }

  /************************************
   * Sets the file position to the given value
   *
   * @param   file_pos   the file position.
   */

  public void setFilePos(int file_pos)
  {
    _filePos = file_pos;
  }

  /************************************
   * Retrieves the file position
   *
   * @return   the file position.
   */

  public int getFilePos()
  {
    return _filePos;
  }

  /************************************
   * Sets the file size to the given value
   *
   * @param   size   the file size in bytes.
   */

  public void setFileSize(int size)
  {
    _fileSize = size;
  }

  /************************************
   * Retrieves the file size
   *
   * @return   the file size in bytes.
   */

  public int getFileSize()
  {
    return _fileSize;
  }

  /************************************
   * Sets the file access time to the given value
   *
   * @param  access_time   the file access time.
   */

  public void setFileAccessTime(int access_time)
  {
    _fileAccessTime = access_time;
  }

  /************************************
   * Retrieves the file access time
   *
   * @return   the file access time.
   */

  public int getFileAccessTime()
  {
    return _fileAccessTime;
  }

  /************************************
   * Sets the file modify time to the given value
   *
   * @param   modify_time   the file modify time.
   */

  public void setFileModifyTime(int modify_time)
  {
    _fileModifyTime = modify_time;
  }

  /************************************
   * Retrieves the file modify time
   *
   * @return   the file modify time.
   */

  public int getFileModifyTime()
  {
    return _fileModifyTime;
  }

  /************************************
   * Sets the file change time to the given value
   *
   * @param   change_time   the file change time.
   */

  public void setFileChangeTime(int change_time)
  {
    _fileChangeTime = change_time;
  }

  /************************************
   * Retrieves the file change time
   *
   * @return   the file change time.
   */

  public int getFileChangeTime()
  {
    return _fileChangeTime;
  }

  /************************************
   * Gets the file information in byte array format ready for
   * sending across a socket.
   */

  byte[] getBytes()
  {
    ByteArrayOutputStream byte_stream = new ByteArrayOutputStream();
    
    DataOutputStream stream = new DataOutputStream(byte_stream);
    
    try
    {
      stream.writeInt(_elementSize);
      stream.writeInt(_nElements);
      stream.writeInt(_offset);
      stream.writeInt(_whence);
      stream.writeInt(_filePos);
      stream.writeInt(_fileSize);
      stream.writeInt(_fileAccessTime);
      stream.writeInt(_fileModifyTime);
      stream.writeInt(_fileChangeTime);
    
      for (int i = 0; i < SPARE_INTS; i++)
	stream.writeInt(0);
    }
    catch (IOException io_exception)
    {
      io_exception.printStackTrace();
      
      return null;
    }
    
    return byte_stream.toByteArray();
  }
  
}  /* endclass - FileInfo */
