// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver.dsfileio;

import java.io.PrintStream;


/************************************************
 * Class containing information about file status.  This is the
 * information received by a stat() call in C.
 *
 * @author Nancy Rehak
 */

public class FileStatus
{
  /////////////////
  // Data fields //
  /////////////////

  /**
   * The current file size in bytes.
   */

  private int _size;
  
  /**
   * The latest access time of the file in seconds since Jan 1, 1970.
   */

  private int _accessTime;
  
  /**
   * The latest modify time of the file in seconds since Jan 1, 1970.
   */

  private int _modifyTime;
  
  /**
   * The latest change time of the file in seconds since Jan 1, 1970.
   */

  private int _changeTime;
  

  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new status object with the given values.
   *
   * @param   size         the file size in bytes.
   * @param   access_time  the last time the file was accessed.
   * @param   modify_time  the last time the file was modified.
   * @param   change_time  the last time the file was changed.
   */

  public FileStatus(int size,
		    int access_time,
		    int modify_time,
		    int change_time)
  {
    _size = size;
    _accessTime = access_time;
    _modifyTime = modify_time;
    _changeTime = change_time;
  }


  //////////////////////
  // Printing methods //
  //////////////////////

  /************************************
   * Prints the file status to the given PrintStream.
   *
   * @param   stream   stream to write to.
   */

  public void print(PrintStream stream)
  {
    stream.println();
    stream.println("FileStatus data:");
    stream.println("   file size = " + _size);
    stream.println("   file access time = " + _accessTime);
    stream.println("   file modify time = " + _modifyTime);
    stream.println("   file change time = " + _changeTime);
    stream.println();
    
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /************************************
   * Clears all of the current file status information.
   */

  public void clear()
  {
    setSize(0);
    setAccessTime(0);
    setFileModifyTime(0);
    setChangeTime(0);
  }

  /************************************
   * Sets the file size to the given value
   *
   * @param   size   the file size in bytes.
   */

  public void setSize(int size)
  {
    _size = size;
  }

  /************************************
   * Retrieves the file size
   *
   * @return   the file size in bytes.
   */

  public int getSize()
  {
    return _size;
  }

  /************************************
   * Sets the file access time to the given value
   *
   * @param  access_time   the file access time.
   */

  public void setAccessTime(int access_time)
  {
    _accessTime = access_time;
  }

  /************************************
   * Retrieves the file access time
   *
   * @return   the file access time.
   */

  public int getAccessTime()
  {
    return _accessTime;
  }

  /************************************
   * Sets the file modify time to the given value
   *
   * @param   modify_time   the file modify time.
   */

  public void setFileModifyTime(int modify_time)
  {
    _modifyTime = modify_time;
  }

  /************************************
   * Retrieves the file modify time
   *
   * @return   the file modify time.
   */

  public int getModifyTime()
  {
    return _modifyTime;
  }

  /************************************
   * Sets the file change time to the given value
   *
   * @param   change_time   the file change time.
   */

  public void setChangeTime(int change_time)
  {
    _changeTime = change_time;
  }

  /************************************
   * Retrieves the file change time
   *
   * @return   the file change time.
   */

  public int getChangeTime()
  {
    return _changeTime;
  }

}  /* endclass - FileStatus */
