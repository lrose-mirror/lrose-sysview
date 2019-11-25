// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.formula;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Parses formula string and creates a tree structure representing the formula's
 * elements and their relationships.  Each tree node is a FormulaStruct object.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 * @see         FormulaStruct
 */
public class FormulaParser
{
  private static final char PAREN_OPEN = '(';
  private static final char PAREN_CLOSE = ')';

  /**
   * The FormulaStructFactory to generate the FormulaStructs
   * which will comprise the generated formula tree.
   */
  private FormulaStructFactory _structFactory;

  /**
   * Constructor takes an implementation of FormulaStruct, which will
   * be filled out using the formula submitted to the parse method.
   *
   * @param struct FormulaStruct
   */
  public FormulaParser( FormulaStructFactory factory )
  {
    _structFactory = factory;
  }

  /**
   * Given a formula, return a FormulaStruct containing the formula
   * data in tree format.  Each node in the tree is a FormulaStruct.
   * The returned FormulaStruct will match the implementation of the
   * FormulaStruct originally passed in to the FormulaParser c'tor.
   *
   * @param formula String
   * @return FormulaStruct : tree representation of formula
   */
  public FormulaStruct parse(String formula)
  throws FormulaException
  {

    // Get a new instance of struct.  Otherwise, sequential parsings of different
    // formulae will insert these new formulae into the existing struct.
    FormulaStruct activeStruct = _structFactory.newStruct();
    activeStruct.setFormula( init(formula) );

    List childStructs = new ArrayList();
    childStructs.add( activeStruct );

    while( true )
    {
      List nextChildList = new ArrayList();
      for( Iterator i = childStructs.iterator(); i.hasNext(); )
      {
        FormulaStruct thisStruct = (FormulaStruct) i.next();
        // Reset childStructs to be the children of the current FS
        nextChildList.addAll( parseFormula(thisStruct) );
      }

      childStructs = nextChildList;
      if( childStructs.isEmpty() )
      {
        break;
      }
    }

    return activeStruct;
  }

  private String init( String formula )
  throws FormulaException
  {
    // Remove all spaces from formula
    char[] allChars = formula.toCharArray();
    StringBuffer trimmedBuf = new StringBuffer();
    for( int i=0; i < allChars.length; i++ )
    {
      if( Character.isWhitespace(allChars[i]) ) continue;
      trimmedBuf.append( Character.toString(allChars[i]) );
    }

    formula = trimmedBuf.toString();

    // Alter formula so that every math operator (^, *, /, + -)
    // has a parenthesis on either side:  (m)^(2), (kg)-(7), etc.
    return wrapOperators( formula );
  }

  // Alter formula so that all statements separated by math operators
  // are wrapped in parentheses:  a-b becomes (a)-(b)
  private String wrapOperators( String formula )
  throws FormulaException
  {
    StringBuffer wrappedBuf = new StringBuffer();
    boolean parenOpened = false;
    int parsedCharCnt = 0; // This count ignores parens
    int parenCnt = 0;

    char[] chars = formula.toCharArray();
    for( int i=0; i < chars.length; i++ )
    {
      if( chars[i] == PAREN_OPEN || chars[i] == PAREN_CLOSE )
      {
        if( chars[i] == PAREN_OPEN ) parenCnt++;
        else
        if( chars[i] == PAREN_CLOSE ) parenCnt--;

        wrappedBuf.append( chars[i] );
        continue;
      }

      // This count ignores parens
      parsedCharCnt++;

      // Prepend operators with ')'
      // Be careful about how we identify operators: a '-' could be a minus or a negative sign.
      if( parsedCharCnt > 1 && // Operators are never the leading non-paren character
          isOperator( Character.toString(chars[i]), chars[i-1] )
        )
      {
        wrappedBuf.append( PAREN_CLOSE );
        parenOpened = false;
      }
      // Add '(' at the beginning of statements
      else if(! parenOpened )
      {
        wrappedBuf.append( PAREN_OPEN );
        parenOpened = true;
      }

      wrappedBuf.append( chars[i] );
    }

    // Each PAREN_OPEN should be matched by a PAREN_CLOSE in the formula string
    if( parenCnt != 0 )
    {
      throw new FormulaException( "Unmatched parentheses in formula " + formula );
    }

    // Append the final ')'
    wrappedBuf.append( PAREN_CLOSE );

    return wrappedBuf.toString();
  }

  private boolean isOperator( String s, char precedingC )
  {
      if( Operator.isOperator(s) )
      {
        // Hold it!  A '-' could be a minus or a negative sign.
        // Make sure this is really an operator:
        if( (! Operator.isOperator(Character.toString(precedingC)) ) // Operators can't follow operators
            &&
            precedingC != PAREN_OPEN // Operators can't occur after an open parenthesis
          )
        {
          return true;
        }
      }

      return false;
  }

  // Returns a List of the child FormulaStructs set in the submitted one
  private List parseFormula( FormulaStruct formulaStruct )
  throws FormulaException
  {
    String thisFormula = formulaStruct.getFormula();

    // 1. Find the top-level parenthetical statements in the formula
    // NOTE: top-level operators are treated as separate statements:
    // '10 * (g^2-4) + 5' would yield the following top-level statements:
    //                10, *, (g^2-4), +, 5
    List subStmts = findParentheticalStatements(thisFormula);

    // 2. Find the lowest-precedence operator among top-level statements.
    Operator lowestOp = findLowestPrecedenceOperator(subStmts);

    // If there are no operators among the statements, the FormulaStruct submitted
    // contains statements such as "g", "7", etc. Otherwise, enter this 'if' block...
    if( null != lowestOp )
    {
      // 3. Merge and otherwise manipulate the stmts so that the resulting
      // groups are separated by the lowest-precedent operator available.
      // For instance the statements 10, *, (g^2-4), +, 5 would be split at
      // the low-precedence 'plus' operator as follows:  '10 * (g^2-4)', '5'
      subStmts = delineateByLowestPrecedentOperator(subStmts, lowestOp);

      // 4. Set the submitted FS's operator. This defines how it will treat its child FSs
      formulaStruct.setOperator(lowestOp);

      // 5. Create a new child FS to hold each subStatement, and add child to submitted FS
      for( Iterator j = subStmts.iterator(); j.hasNext(); )
      {
        FormulaStruct fs = _structFactory.newStruct();
        fs.setFormula( (String) j.next() );
        formulaStruct.addChildStruct( fs );
      }
    }

    // If formulaStruct's formula had no operators, this will return an empty list
    return formulaStruct.getChildStructs();
  }

  // Find the top-level parenthetical statements in the formula.
  // NOTE: Not every statement will be wrapped in parentheses:
  // a * (b-c)  contains statement 'a', statement '*', and statement '(b-c)'
  private List findParentheticalStatements( String currString )
  {
    char[] chars = stripMaskingParens( currString ).toCharArray();

    int openParenCnt = 0;
    int closedParenCnt = 0;
    List statements = new ArrayList();
    StringBuffer currStmtBuf = new StringBuffer();
    String newStmt = null;

    for( int i=0; i < chars.length; i++ )
    {
      // Keep track of parentheses
      if( chars[i]  == PAREN_OPEN )
      {
        openParenCnt++;
      }
      if( chars[i]  == PAREN_CLOSE )
      {
        closedParenCnt++;
      }

      // Store this char in the current statement
      currStmtBuf.append( chars[i] );

      // We are at the last char in this statement
      if( openParenCnt == closedParenCnt )
      {
        // Add this statement - stripped of masking parens - to the list, and clear the buffer
        statements.add( new String(currStmtBuf) );
        currStmtBuf = new StringBuffer();
      }
    }

    return statements;
  }

  // "Masking parentheses" are those which wrap the entire string and mask parenthetical
  // statements within.  For example:
  //       ((a-b)/7) - these outer parens are masking
  //       (a-b)     - these outer parens are NOT masking
  // We need to strip masking parens. Otherwise the entire string will be treated as a single
  // statement "((a-b)/7)" and won't be subdivided into child statements "(a-b)", "/", "7".
  private String stripMaskingParens(String s)
  {
    char[] chars = s.toCharArray();

    boolean hasMaskingParens = true;
    int openParenCnt = 0;
    int closedParenCnt = 0;

    for( int i=0; i < chars.length; i++ )
    {
      // Keep track of parentheses
      if( chars[i]  == PAREN_OPEN )
      {
        openParenCnt++;
      }
      if( chars[i]  == PAREN_CLOSE )
      {
        closedParenCnt++;
      }

      if( openParenCnt == closedParenCnt )
      {
        // If openParenCnt == closedParenCnt *before* we
        // reach the last char, we do not have masking parens.
        if( i < (chars.length - 1) )
        {
          hasMaskingParens = false;
          break;
        }

        // If openParenCnt == closedParenCnt *at* the last char, but there
        // is only 0 or 1 set of parens, we do not have masking parens.
        if( i == (chars.length - 1) && openParenCnt < 2 )
        {
          hasMaskingParens = false;
        }
      }
    }

    // Now we strip masking parens if necessary
    if( hasMaskingParens && chars[0] == PAREN_OPEN )
    {
      s = s.substring(1, s.length()-1);
    }

    return s;
  }

  // This will return null if there are no operators among the statements.
  private Operator findLowestPrecedenceOperator( List statements )
  {
    Operator lowestOp = null;
    Operator thisOp = null;
    String thisStmt;

    for( Iterator i = statements.iterator(); i.hasNext(); )
    {
      thisStmt = (String) i.next();

      if( Operator.isOperator(thisStmt) )
      {
        thisOp = Operator.getOperator(thisStmt);

        if( null == lowestOp ||
            thisOp.compareTo(lowestOp) == -1
          )
        {
          lowestOp = thisOp;
        }
      }
    }

    return lowestOp;
  }

  // The statements submitted here are all on the same parenthetical level
  private List delineateByLowestPrecedentOperator( List statements, Operator lowestOp )
  throws FormulaException
  {
    List retStatements = new ArrayList();
    StringBuffer currStmtBuf = new StringBuffer();
    String thisStmt;
    int lowPrecedenceCnt = 0;

    for( Iterator i = statements.iterator(); i.hasNext(); )
    {
      thisStmt = (String) i.next();

      // Count the number of Operator statements with the same precedence as the lowestOp.
      // If there are more than one of these, we have an ambiguous statement. For example:
      // "x + y - z" contains two operators with the same precedence, and without parentheses
      // we don't know how this statement is meant to be parsed.
      if( Operator.isOperator(thisStmt) &&
          Operator.getOperator(thisStmt).getPrecedence() == lowestOp.getPrecedence()
        )
      {
        lowPrecedenceCnt++;
      }
      if( lowPrecedenceCnt > 1 )
      {
        throw new FormulaException("Ambiguous operations requested: please specify parenthetical statements.");
      }

      if( lowestOp.getType().equals(thisStmt) )
      {
        // Add this to the list and clear the buffer
        retStatements.add( new String(currStmtBuf) );
        currStmtBuf = new StringBuffer();

        // Skip to the next statement and start filling the newly-cleared buffer again
        continue;
      }

      currStmtBuf.append( thisStmt );
    }

    // Add the last statement to the list
    retStatements.add( new String(currStmtBuf) );

    return retStatements;
  }
}


