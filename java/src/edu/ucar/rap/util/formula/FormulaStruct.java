// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:40 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.formula;

import java.util.ArrayList;
import java.util.List;

/**
 * Tree of mathematical-formula elements.  Each FormulaStruct node can contain child FormulaStruct nodes.
 * Each node of this tree (including the top node) is associated with an Operator.  For example:
 * <pre>

    Formula=(N)+((-9.81)*(kg)*(m)/((32)*(s)^(2)))-((4)*(g)^(3))-(m)^(4); Operator: type=-, precedence=5; 3 Child Structs:

    a. Formula=(N)+((-9.81)*(kg)*(m)/((32)*(s)^(2))), Operator: type=+, precedence=4; 2 Child Structs:

        a1. Formula=(N), null

        a2. Formula=((-9.81)*(kg)*(m)/((32)*(s)^(2))), Operator: type=/, precedence=3; 2 Child Structs:

            a2-A. Formula=(-9.81)*(kg)*(m), Operator: type=*, precedence=2; 3 Child Structs:

                a2-A1. Formula=(-9.81), null
                a2-A2. Formula=(kg), null
                a2-A3. Formula=(m), null

            a2-B. Formula=((32)*(s)^(2)), Operator: type=*, precedence=2; 2 Child Structs:

                a2-B1. Formula=(32), null

                a2-B2. Formula=(s)^(2), Operator: type=^, precedence=1; 2 Child Structs:

                    a2-B1-1. Formula=(s), null
                    a2-B1-2. Formula=(2), null

    b. Formula=((4)*(g)^(3)), Operator: type=*, precedence=2; 2 Child Structs:

        b1. Formula=(4), null

        b2. Formula=(g)^(3), Operator: type=^, precedence=1; 2 Child Structs:

            b2-A. Formula=(g), null
            b2-B. Formula=(3), null

    c. Formula=(m)^(4), Operator: type=^, precedence=1; 2 Child Structs:

        c1. Formula=(m), null
        c2. Formula=(4), null

 * </pre>
 * Evaluation (through the "resolve" method) of the formula applies each node's Operator to that node's child elements.
 * Lower-precedences operators (such as '-') occur at higher levels of the tree; higher-precedence operators (such
 * as '^') occur at lower levels.  Hence, bottom-up resolution of the tree will naturally apply high-precedence
 * operators first.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
   public abstract class FormulaStruct
   {
     /**
      * The Operator to be applied to this FormulaStruct's children.
      */
     private Operator _operator;

     /**
      * Is this a "leaf" (final) node in the formula tree?
      */
     private boolean _isLeafNode = false;

     /**
      * Is this leaf node a number, rather than a Unit?
      */
     private boolean _isNumber = false;

     /**
      * If leaf node is a number, we can simply store the number as a double.
      * The specific implementation of FormulaStruct can determine whether or
      * not to use this variable to store numbers.
      */
     private double _number = 0;

     private List _childStructs = new ArrayList();
     private String _formula;

     /**
      * Is this a "leaf" (final) node in the formula tree?
      */
     public boolean isLeafNode()
     {
       return _isLeafNode;
     }

     /**
      * Is this leaf node a number, rather than a Unit?
      */
     public boolean isNumber()
     {
       return _isNumber;
     }

     /**
      * Get the number represented by this FormulaStruct.
      * If this Struct is not a leaf node, or if it is not a number,
      * returns 0;
      *
      * @return double
      */
     public double getNumber()
     {
       return _number;
     }

     /**
      * Sets whether this Struct is a leaf node (true) or not (false).
      *
      * @param isLeafNode
      */
     public void setIsLeafNode(boolean isLeafNode)
     {
       _isLeafNode = isLeafNode;

       // Non-leaf nodes can't be numbers
       if( !isLeafNode() ) setIsNumber( false );
     }

     /**
      * Sets whether this Struct is a number (true) or not (false).
      * Only leaf nodes can be numbers.
      *
      * @param isNumber
      */
     public void setIsNumber(boolean isNumber)
     {
       _isNumber = isNumber;
     }

     /**
      * Sets the number for this Struct.  Only leaf nodes can be numbers.
      *
      * @param n
      */
     public void setNumber(double n)
     {
       _number = n;
     }

     /**
      * Add the submitted Struct as a child of this Struct.
      *
      * @param fe
      */
     public void addChildStruct( FormulaStruct fe )
     {
       _childStructs.add( fe );
     }

     /**
      * Get all children of this Struct.
      *
      * @return List
      */
     public List getChildStructs()
     {
       return _childStructs;
     }

     /**
      * Get this Struct's Operator. Returns null if this Struct is a leaf node.
      *
      * @return Operator
      */
     public Operator getOperator()
     {
       return _operator;
     }

     /**
      * Get this Struct's formula.
      *
      * @return String
      */
     public String getFormula()
     {
       return _formula;
     }

     /**
      * Set this Struct's children, replacing any existing children.
      *
      * @param childStructs
      */
     public void setChildStructs( List childStructs )
     {
       _childStructs = childStructs;
     }

     /**
      * Set this Struct's Operator.  Leaf nodes do not have Operators.
      *
      * @param operator
      */
     public void setOperator( Operator operator )
     {
       _operator = operator;
     }

     /**
      * Set this Struct's formula.
      *
      * @param formula
      */
     public void setFormula( String formula )
     {
       _formula = formula;
     }

     /**
      * Walk this FormulaStruct's tree and call resolve on all nodes, recursively.
      * This will apply this FormulaStruct's Operator to its children.
      * This will yield an evaluation of the formula embedded in this
      * this FormulaStruct tree.
      *
      * @param input : as defined by this implementation of FormulaStruct
      * @return output : as defined by this implementation of FormulaStruct
      */
     public abstract Object resolve(Object input) throws FormulaException;

     public String toString()
     {
       return toString(0, 1);
     }

     private String toString(int spacing, int level)
     {
       StringBuffer spaces = new StringBuffer();
       for( int i=0; i < spacing; i++ )
       {
         spaces.append( "  " );
       }
       String spaceString = spaces.toString();

       StringBuffer retBuf = new StringBuffer();
       retBuf.append( spaceString + level + ": Formula=" + getFormula() + ", " + getOperator() );

       // Children
       List childStructs = getChildStructs();
       if(! childStructs.isEmpty() )
       {
         retBuf.append(", "+childStructs.size()+" Child Structs:\n");

         FormulaStruct thisChild = null;
         for( int i=0; i < childStructs.size(); i++ )
         {
           thisChild = (FormulaStruct) childStructs.get(i);
           retBuf.append( thisChild.toString(spacing+2, level+1) );
         }
       }

       // No children
       else
       {
           retBuf.append( "\n" );
       }

       return retBuf.toString();
     }
   }


