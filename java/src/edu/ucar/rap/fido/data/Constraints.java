// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:33:43 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  Constraints
//
//  $Id: Constraints.java,v 1.12 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import java.util.*;

/**
 *  This class is a container holding the constraints
 *  in a data request.
 */
public class Constraints implements java.io.Serializable
{
  /**
   *  The list of constraints.
   */
  private ArrayList dataConstraints = new ArrayList();

  /**
   *  Get the Constraints from a message.
   *
   *  @param msg The message.
   */
  public static Constraints getMsgConstraints( Msg m )
  {
    Object obj = m.get( FIDOMsgConst.KEY_CONSTRAINTS );
    Constraints constraints = null;
    if( obj != null )
    {
      if( obj instanceof Constraints )
      {
        constraints = (Constraints)obj;
      }
      else
      {
        Log.error( "Invalid object type for constraints.", null );
      }
    }
    return constraints;
  }

  /**
   *  Create a new Constraints instance.
   */
  public Constraints()
  {
  }

  /**
   *  Add a constraint.
   */
  public void addConstraint( DataConstraint dc )
  {
    dataConstraints.add( dc );
  }

  /**
   *  Get an iterator for the constraints.
   */
  public Iterator getConstraints()
  {
    return dataConstraints.iterator();
  }

  /**
   *  Get the number of constraints.
   */
  public int getNumConstraints()
  {
    return dataConstraints.size();
  }

  /**
   *  Returns true if there are no constraints in this container.
   */
  public boolean isEmpty()
  {
    return ( dataConstraints.size() == 0);
  }

  /**
   *  Get a constraint by class type and constraint type.
   */
  public DataConstraint getConstraint( Class classType, ConstraintType constraintType )
  {
    String constraintName = constraintType.toString();
    return getConstraint( classType, constraintName );
  }

  /**
   *  Remove a constraint.
   *
   * @param constraint
   */
  public void removeConstraint( DataConstraint constraint )
  {
    dataConstraints.remove( constraint );
  }

  /**
   *  Get a constraint by class type and constraint name.
   */
  public DataConstraint getConstraint( Class type, String column )
  {
    Iterator e = dataConstraints.iterator();
    while( e.hasNext() )
    {
      DataConstraint dc = (DataConstraint)e.next();
      if( dc.getClass().equals( type ) )
      {
        if( dc.getName().equals( column ) )
        {
          return dc;
        }
      }
    }
    return null;
  }

  /**
   *  Get the order by constraint, if there is one.
   *
   * @return
   */
  public OrderByConstraint getOrderByConstraint()
  {
    OrderByConstraint obc = null;
    Iterator iter = getConstraints();
    while( iter.hasNext() )
    {
      DataConstraint constraint = (DataConstraint)iter.next();
      if( constraint instanceof OrderByConstraint )
      {
        obc = (OrderByConstraint)constraint;
        break;
      }
    }
    return obc;
  }

  /**
   *  Get a string representation for the constraints.
   */
  public String toString()
  {
    StringBuffer sbuffer = new StringBuffer();
    sbuffer.append( "Constraints <" );
    Iterator e = dataConstraints.iterator();
    boolean first = true;
    while( e.hasNext() )
    {
      DataConstraint dc = (DataConstraint)e.next();
      sbuffer.append( ( ( ! first ) ? ", " : " " ) + dc.toString() );
      first = false;
    }
    sbuffer.append(" >");
    return sbuffer.toString();
  }
}


