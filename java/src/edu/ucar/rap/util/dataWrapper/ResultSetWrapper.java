// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.dataWrapper;

import java.sql.*;
import java.util.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.db.*;

/**
 * <p>Title: ResultSetWrapper</p>
 * <p>Description: Makes dealing with a java.sql.ResultSet easier.
 *    This wrapper allows changes in the underying dataset w/o affecting
 *    The database, unlike java.sql.ResultSet. Plus its faster.</p> * <p>Company: UCAR </p>
 * @author Julien Chastang
 * @version $Id: ResultSetWrapper.java,v 1.2 2012/09/25 16:51:55 gaydos Exp $
 */
public class ResultSetWrapper
{
  private ArrayList resultSets = new ArrayList();
  private Object data[][];
  private Hashtable columnIndexToName;
  private Hashtable columnNameToIndex;
  private int currentRow = -1;
  private boolean hasBeenInitialized = false;


  /**
   * Default constructor
   */
  public ResultSetWrapper( )
  {
    resultSets = new ArrayList();
  }


  /**
   * Constructor for single ResultSet usage
   *
   * @param rs The resultSet
   */
  public ResultSetWrapper( ResultSet rs )
  {
    addResultSet( rs );
  }


  /**
   * Add a ResultSet to this class
   *
   * @param rs The new ResultSet
   */
  public void addResultSet( ResultSet rs )
  {
    try
    {
      if( rs != null )
      {
        resultSets.add( rs );
        hasBeenInitialized = false;
      }
      else
      {
        Log.warning( "Trying to add a null result set.", null );
      }
    }
    catch( Throwable t )
    {
      Log.error( "Could not add the ResultSet", t );
    }
  }


  /**
   * Move the current row before the first row
   */
  public void beforeFirst()
  {
    currentRow = -1;
  }


  /**
   * Get the number of unique columns for all ResultSets
   *
   * @return The number of columns
   */
  public int getColumnCount()
  {
    if( ! hasBeenInitialized )
    {
      initialize();
    }

    return columnNameToIndex.size();
  }


  /**
   * Get the column name at a given index
   *
   * @param index The column index
   * @return The name of the column at that index
   */
  public String getColumnName( int index )
  {
    return (String) columnIndexToName.get( new Integer( index ) );
  }


  /**
   * Get column names from all ResultSets and store them in the columnNames Hashtable
   */
  private void getColumnNamesFromResultSet()
  {
    Vector uniqueColumnNames = getUniqueColumnNames();

    columnNameToIndex = new Hashtable();
    columnIndexToName = new Hashtable();

    for( int index = 1; index <= uniqueColumnNames.size(); index++ )
    {
      String ucn = (String) uniqueColumnNames.elementAt( index - 1 );
      columnIndexToName.put( new Integer( index ), ucn );
      columnNameToIndex.put( ucn, new Integer( index ) );
    }
  }


  /**
   * Get the data from all the ResultSets and store them in the data Object[][]
   */
  private void getDataFromResultSet()
  {
    try
    {
      int columnCount = getColumnCount();
      int rowCount    = getRowCount();
      int index       = 0;

      data = new Object[ rowCount ][ columnCount ];

      for( int i = 0; i < resultSets.size(); i++ )
      {
        ResultSet         resultSet     = (ResultSet) resultSets.get( i );
        ResultSetMetaData rsMeta        = resultSet.getMetaData();
        int               rsColumnCount = rsMeta.getColumnCount();

        while( resultSet.next() )
        {
          for( int j = 1; j <= rsColumnCount; j++ )
          {
            String columnName  = rsMeta.getColumnName( j );
            int    columnIndex = ( (Integer) columnNameToIndex.get( columnName ) ).intValue() - 1;

            data[ index ][ columnIndex ] = resultSet.getObject( j );

            if( resultSet.wasNull() )
            {
              data[ index ][ columnIndex ] = null;
            }
          }
          index++;
        }
        resultSet.beforeFirst();
      }
    }
    catch( Throwable t )
    {
      Log.error( "Could not get data from result sets", t );
    }
  }


  /**
   * Get a double from the specified column of the currentRow of the data Object[][]
   *
   * @param column The column to retrieve data from
   * @return A double
   */
  public double getDouble( int column )
  {
    if( data[currentRow][column - 1] == null )
    {
      return -9999.0;
    }

    return ((Double)(data[currentRow][column - 1])).doubleValue();
  }


  /**
   * Get an int from the specified column of the currentRow of the data Object[][]
   *
   * @param column The column to retrieve data from
   * @return An int
   */
  public int getInt( int column )
  {
    Object o = (data[currentRow][column - 1]);

    if( o == null )
    {
      return -9999;
    }

    if( o instanceof Short )
    {
      return ((Short)(data[currentRow][column - 1])).intValue();
    }

    return ((Integer)(data[currentRow][column - 1])).intValue();
  }


  /**
   * Get the total number of rows for all ResultSets
   *
   * @return The number of rows
   */
  private int getRowCount()
  {
    try
    {
      int rowCount = 0;

      for( int i = 0; i < resultSets.size(); i++ )
      {
        ResultSet rs = (ResultSet) resultSets.get( i );

        rs.last();
        rowCount += rs.getRow();
        rs.beforeFirst();
      }

      return rowCount;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get row count", t );
      return 0;
    }
  }


  /**
   * Get a short from the specified column of the currentRow of the data Object[][]
   *
   * @param column The column to retrieve data from
   * @return A short
   */
  public short getShort( int column )
  {
    if( data[currentRow][column - 1] == null )
    {
      return (short) -9999;
    }

    return ((Short)(data[currentRow][column - 1])).shortValue();
  }


  /**
   * Get a string from the specified column of the currentRow of the data Object[][]
   *
   * @param column The column to retrieve data from
   * @return A String
   */
  public String getString( int column )
  {
    Object o = (data[currentRow][column - 1]);
    if (o == null)
    {
      return "null";
    }
    return o.toString();
  }


  /**
   * Get the unique column names from all ResultSets
   *
   * @return A Hashtable with the columnNames as the KEY
   */
  private Vector getUniqueColumnNames()
  {
    try
    {
      Vector uniqueColumnNames = new Vector();

      for( int i = 0; i < resultSets.size(); i++ )
      {
        ResultSet         rs            = (ResultSet) resultSets.get( i );
        ResultSetMetaData rsMeta        = rs.getMetaData();
        int               rsColumnCount = rs.getMetaData().getColumnCount();

        for( int j = 1; j <= rsColumnCount; j++ )
        {
          String columnName = rsMeta.getColumnName( j );

          if( ! uniqueColumnNames.contains( columnName ) )
          {
            uniqueColumnNames.addElement( columnName );
          }
        }
      }

      return uniqueColumnNames;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get unique column names", t );
      return null;
    }
  }


  /**
   * Once all the ResultSets have been added this should be called (called from method next)
   */
  private void initialize()
  {
    try
    {
      hasBeenInitialized = true;
      getColumnNamesFromResultSet();
      getDataFromResultSet();
      currentRow = -1;
    }
    catch( Throwable t )
    {
      Log.error( "Could not initialize ResultSetWrapper", t );
      hasBeenInitialized = false;
    }
  }


  /**
   * Advance to the next row OR ResultSet
   *
   * @return True if there is a next row
   */
  public boolean next()
  {
    if( ! hasBeenInitialized )
    {
      initialize();
    }

    /* make sure we have data */
    if( data == null || data.length == 0 )
    {
      return false;
    }

    /* make sure we are not at the end of our ResultSets */
    if( currentRow + 1 >= data.length )
    {
      currentRow = data.length;
      return false;
    }

    currentRow++;
    return true;
  }


  /**
   * Set the column name
   *
   * @param index The index of the column
   * @param name The new name for the column
   */
  public void setColumnName( int index, String name )
  {
    Integer oldIndex = new Integer( index );
    String  oldName  = (String) columnIndexToName.get( oldIndex );

    columnIndexToName.remove( oldIndex );
    columnNameToIndex.remove( oldName );

    columnIndexToName.put( oldIndex, name );
    columnNameToIndex.put( name, oldIndex );
  }


  /**
   * Set the value in the currentRow and specified column
   *
   * @param column The column to set the data in
   * @param d The new value
   */
  public void setDouble( int column, double d )
  {
    data[currentRow][column - 1] = new Double( d );
  }


  /**
   * Set the value in the currentRow and specified column
   *
   * @param column The column to set the data in
   * @param i The new value
   */
  public void setInt( int column, int i )
  {
    data[currentRow][column - 1] = new Integer( i );
  }


  /**
   * Set the value in the currentRow and specified column
   *
   * @param column The column to set the data in
   * @param s The new value
   */
  public void setShort( int column, short s )
  {
    data[currentRow][column - 1] = new Short( s );
  }


  /**
   * Set the value in the currentRow and specified column
   *
   * @param column The column to set the data in
   * @param s The new value
   */
  public void setString( int column, String s )
  {
    data[currentRow][column - 1] = s;
  }
}


