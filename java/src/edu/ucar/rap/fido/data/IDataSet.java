// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:33:54 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IDataSet
//
//  $Id: IDataSet.java,v 1.11 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import java.util.*;
import edu.ucar.rap.msg.*;

/**
 *   This interface is implemented by DataSet, and by every data set decorator.
 */
public interface IDataSet
{
  public void postProcess( Msg response ); // 'operation' in Decorator design pattern
  public void postProcess();

  public List getVariables( String unitName ); // return all vars that have the given units (see IDataConst)

  public int getNumVariables();

  public Variable getVariable( int i );

  public Variable findVariable( String varName );

  public int getNumDimensions();

  public Dimension getDimension( int i );

  public Dimension findDimension( String dimName );

  public String getDataType();

  /**  This method will be deprecated sometime in the future. */
  public Iterator getDataIterator();

  /**  This is the preferred iterator method. */
  public Iterator iterator();

  public DataSet getDataSet();
}


