// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:48:17 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//$Id: ExcelJTableAdapter.java,v 1.4 2012/09/25 16:51:55 gaydos Exp $
//

package edu.ucar.rap.util.swing;

import java.awt.HeadlessException;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.StringTokenizer;

import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;

/**
 * ExcelJTableAdapter enables Copy-Paste Clipboard functionality on JTables. The
 * clipboard data format used by the adapter is compatible with the clipboard
 * format used by Excel. This provides for clipboard interoperability between
 * enabled JTables and Excel. Modefied from:
 * http://www.javaworld.com/javaworld/javatips/jw-javatip77.html? 
 */
public class ExcelJTableAdapter implements ActionListener
{
  private static final String LINE_SEPARATOR = "line.separator";
  private static final String PASTE          = "Paste";
  private static final String COPY           = "Copy";
  
  private boolean         copyColumns = false;
  private String          rowstring;
  private String          value;
  private Clipboard       system;
  private StringSelection stsel;
  private JTable          jTable1;

  /**
   * The Excel Adapter is constructed with a JTable on which it enables
   * Copy-Paste and acts as a Clipboard listener.
   * 
   * @param myJTable
   */
  public ExcelJTableAdapter(JTable myJTable)
  {
    jTable1 = myJTable;
    KeyStroke copy = KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK, false);

    // Identifying the copy KeyStroke user can modify this
    // to copy on some other Key combination.
    KeyStroke paste = KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.CTRL_MASK, false);

    // Identifying the Paste KeyStroke user can modify this
    // to copy on some other Key combination.

    jTable1.registerKeyboardAction(this, COPY, copy, JComponent.WHEN_FOCUSED);

    jTable1.registerKeyboardAction(this, PASTE, paste, JComponent.WHEN_FOCUSED);

    system = Toolkit.getDefaultToolkit().getSystemClipboard();
  }

  /**
   * Public Accessor methods for the Table on which this adapter acts.
   * @return
   */
  public JTable getJTable()
  {
    return jTable1;
  }

  /**
   * 
   * @param jTable1
   */
  public void setJTable(JTable jTable1)
  {
    this.jTable1 = jTable1;
  }

  /**
   * This method is activated on the Keystrokes we are listening to in this
   * implementation. Here it listens for Copy and Paste ActionCommands.

   * @see java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
   */
  public void actionPerformed(ActionEvent e)
  {
    if (e.getActionCommand().compareTo(COPY) == 0)
    {
      copy();
    }

    if (e.getActionCommand().compareTo(PASTE) == 0)
    {
      paste();
    }
  }

  /**
   * Selections comprising non-adjacent cells result in invalid selection and
   * then copy action cannot be performed.
   * @throws HeadlessException
   */
  public void copy() throws HeadlessException
  {
    StringBuffer sbf = new StringBuffer();
    
    // Check to ensure we have selected only a contiguous block of
    // cells
    int numcols        = jTable1.getSelectedColumnCount();
    int numrows        = jTable1.getSelectedRowCount();
    int[] rowsselected = jTable1.getSelectedRows();
    int[] colsselected = jTable1.getSelectedColumns();
    
    if (shouldCopyColumns())
    {
      for (int i = colsselected[0]; i <= colsselected[colsselected.length -1]; i++)
        sbf.append(jTable1.getColumnName(i) + "\t");
      sbf.append(System.getProperty(LINE_SEPARATOR));
    }
  
    if (!((numrows - 1 == rowsselected[rowsselected.length - 1] - rowsselected[0] && numrows == rowsselected.length)
        && (numcols - 1 == colsselected[colsselected.length - 1]
        - colsselected[0] && numcols == colsselected.length)))
    {
      JOptionPane.showMessageDialog(null, "Invalid Copy Selection", "Invalid Copy Selection",
          JOptionPane.ERROR_MESSAGE);
        return;
    }
  
    for (int i = 0; i < numrows; i++)
    {
      for (int j = 0; j < numcols; j++)
      {
        sbf.append(jTable1.getValueAt(rowsselected[i], colsselected[j]));
        if (j < numcols - 1)
          sbf.append("\t");
      }
      sbf.append(System.getProperty(LINE_SEPARATOR));
    }
  
    stsel = new StringSelection(sbf.toString());
    system = Toolkit.getDefaultToolkit().getSystemClipboard();
    system.setContents(stsel, stsel);
  }

  /**
   * Paste is done by aligning the upper
   * left corner of the selection with the 1st element in the current selection
   * of the JTable.
   *
   * @throws RuntimeException
   */
  public void paste() throws RuntimeException
  {
    int startRow = (jTable1.getSelectedRows())[0];
    int startCol = (jTable1.getSelectedColumns())[0];
    try
    {
      String trstring = (String) (system.getContents(this)
          .getTransferData(DataFlavor.stringFlavor));

      StringTokenizer st1 = new StringTokenizer(trstring, System.getProperty(LINE_SEPARATOR));
      for (int i = 0; st1.hasMoreTokens(); i++)
      {
        rowstring = st1.nextToken();
        StringTokenizer st2 = new StringTokenizer(rowstring, "\t");
        for (int j = 0; st2.hasMoreTokens(); j++)
        {
          value = (String) st2.nextToken();
          if (startRow + i < jTable1.getRowCount() && startCol + j < jTable1.getColumnCount())
            jTable1.setValueAt(value, startRow + i, startCol + j);
        }
      }
    }
    catch (UnsupportedFlavorException ex)
    {
      throw new RuntimeException("ExcelJTableAdapter.paste can not paste.",ex);
    }
    catch (IOException ex)
    {
      throw new RuntimeException("ExcelJTableAdapter.paste can not paste.",ex);
    }
  }

  /**
   * @return Returns the copyColumns.
   */
  public boolean shouldCopyColumns()
  {
    return copyColumns;
  }

  /**
   * @param copyColumns The copyColumns to set.
   */
  public void setCopyColumns(boolean copyColumns)
  {
    this.copyColumns = copyColumns;
  }
}


