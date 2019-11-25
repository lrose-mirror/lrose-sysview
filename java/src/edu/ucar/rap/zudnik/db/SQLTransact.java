// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:31:10 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.db;

import java.sql.*;

/**
 *
 * @author David Hahn
 * @date Wed Feb 14 13:13:04 MST 2001
 * @version $Id: SQLTransact.java,v 1.5 2012/09/25 16:51:57 gaydos Exp $
 */
public class SQLTransact extends SQLConnection
{
  Statement sqlSt;

  public SQLTransact() throws ClassNotFoundException

  {
    super();
  }


  /**
   * Query the database
   *
   * @param s SQL statement to use for querying the database
   * @returns results from the query
   */
  public ResultSet dbQuery(String s) throws SQLException
  {
    ResultSet rs;

    if (noConnect)
      return null;

    if (!connected)
      return null;

    sqlSt = conn.createStatement();

    rs = sqlSt.executeQuery(s);

    return rs;
  }


  /**
   * Close the query statement
   */
  public void dbCloseQuery() throws SQLException
  {
    if (noConnect)
      return;

    if (!connected)
      return;

    sqlSt.close();
  }


  /**
   * Update the database
   *
   * @param s SQL update statement
   */
  public void dbUpdate(String s) throws SQLException
  {

    if (noConnect)
      return;

    if (!connected)
      return;

    sqlSt = conn.createStatement();

    sqlSt.executeUpdate(s);

    conn.commit();
    sqlSt.close();
  }


  /**
   * Get a prepared statement with reference to the default database
   *
   * @param s PreparedStatement String
   * @returns Statement prepared with parameter s
   */
  public PreparedStatement prepStmt(String s) throws SQLException
  {
    if (noConnect)
      return null;

    if (!connected)
      return null;

    return conn.prepareStatement(s);
  }


  /**
   * Get a callable statement with reference to the default database
   *
   * @param s CallableStatement String
   * @returns CallableStatement constructed with parameter s
   */
  public CallableStatement prepCall(String s) throws SQLException
  {
    if (noConnect)
      return null;

    if (!connected)
      return null;

    return conn.prepareCall(s);
  }
}


