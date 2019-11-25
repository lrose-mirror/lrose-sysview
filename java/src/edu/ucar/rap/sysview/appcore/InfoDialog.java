// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:18:1 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * InfoDialog
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import edu.ucar.rap.sysview.extensions.*;
import java.util.*;

/**
 * Class for displaying DatasetObject information.
 *
 * @author Nancy Rehak
 * @author Arnaud Dumont
 */
public class InfoDialog extends JDialog implements ActionListener,
                                                   WindowListener,
                                                   IMapInfoConst
{

  /**
   * Graphical constructor which lays out information in a new frame.
   *
   * @param frame   the JFrame which will act as the parent for this frame
   * @param object  the DatasetObject whose information do display
   */
  InfoDialog(JFrame frame, MonitoredObject dataset)
  {
    // Create the Dialog object
    super(frame, false);
    setResizable(true);

    // Handle window events
    addWindowListener(this);

    ///////////////////////////////////////
    // NON-STANDARD INDENTATION!!!!!!!!!!!!
    //
    // THIS : Border
    //   NorthPanel : North : Flow Center
    //     Icon Button
    //   SouthPanel : South : Flow Center
    //     Close Button
    //   CenterPanel : Center : Border
    //     CenterNorthPanel : North : Nx2 grid
    //       N "header" name value pairs
    // if datamapper info
    // {
    //     CenterSouthPanel : South : Border
    //       InfoHeaderPanel : North : Flow Left
    //         InfoHeader
    //       CenterSouthWestPanel : West (place holder)
    //       InfoPanel : Center : Nx2 grid
    //         N "info" name value pairs
    // } else
    // {
    //    CenterSouthPanel : South : Flow Center
    //      Icon Button "NO DATA MAPPER INFO"
    // }

    JPanel topPanel = new JPanel(new BorderLayout(2,2));
    getContentPane().add(topPanel);

    // North: The overall raw status
    JPanel northPanel = new JPanel();
    topPanel.add( northPanel, BorderLayout.NORTH);
    northPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
    northPanel.add(new JButton("Status:  " + dataset.getRawStatusString() ));

    // South: The dialog close button
    JPanel southPanel = new JPanel();
    topPanel.add( southPanel, BorderLayout.SOUTH);
    southPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
    Button closeButton = new Button("Close");
    closeButton.addActionListener(this);
    southPanel.add(closeButton, BorderLayout.SOUTH);

    // CENTER has all the rest...........
    JPanel centerPanel = new JPanel();
    topPanel.add( centerPanel, BorderLayout.CENTER );
    centerPanel.setLayout(new BorderLayout(2,2));

    // Center North: General Dataset info:
    JPanel centerNorthPanel = new JPanel();
    centerPanel.add( centerNorthPanel, BorderLayout.NORTH);

    TreeMap configurableInfo = dataset.getConfigurableInfo();
    int numConfigurableInfos = 0;
    Iterator configurableInfoKeys = configurableInfo.keySet().iterator();
    while( configurableInfoKeys.hasNext() )
    {
      String configurableInfoKey = (String) configurableInfoKeys.next();
      if( configurableInfoKey.indexOf( "no_display" ) == -1 )
      {
        numConfigurableInfos++;
      }
    }
    centerNorthPanel.setLayout(new GridLayout(numConfigurableInfos,2));

    configurableInfoKeys = configurableInfo.keySet().iterator();
    while( configurableInfoKeys.hasNext() )
    {
      String configurableInfoKey = (String) configurableInfoKeys.next();
      if( configurableInfoKey.indexOf( "no_display" ) == -1 )
      {
        Object configurableInfoValue = configurableInfo.get( configurableInfoKey );
        centerNorthPanel.add(new JButton( configurableInfoKey.substring(3) ));
        // Kludgey formatting enhancement to deal with LateReference values which have leading nums
        if( configurableInfoKey.equals( IMapInfoConst.KEY_LATE_REFERENCE ) &&
            configurableInfoValue != null && configurableInfoValue instanceof String ) {
          int substringIndex = 0;
          String rawText = (String)( configurableInfoValue );
          while( Character.getType( rawText.charAt( substringIndex ) ) == Character.DECIMAL_DIGIT_NUMBER ||
                 Character.getType( rawText.charAt( substringIndex ) ) == Character.SPACE_SEPARATOR ) {
            substringIndex++;
          }
          configurableInfoValue = rawText.substring( substringIndex );
        }
        centerNorthPanel.add(new JButton( "" + configurableInfoValue ));
      }
    }


    // Center South : Specific INFO
    JPanel centerSouthPanel = new JPanel();
    centerPanel.add( centerSouthPanel, BorderLayout.SOUTH);

    TreeMap datamapInfo = dataset.getStatusInfo();

    // If there are no datamapper results, say so, finish the dialog, and exit
    if (datamapInfo == null)
    {
      centerSouthPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
      centerSouthPanel.add(new JButton("*** NO INFORMATION ***"));
    }
    else
    {

      centerSouthPanel.setLayout(new BorderLayout(2,2));
      JPanel infoHeaderPanel = new JPanel();
      centerSouthPanel.add( infoHeaderPanel, BorderLayout.NORTH);
      infoHeaderPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
      infoHeaderPanel.add(new JButton("Info: "));
      JPanel centerSouthWestPanel = new JPanel();
      centerSouthPanel.add( centerSouthWestPanel, BorderLayout.WEST);
      centerSouthWestPanel.add(new Panel()); // placeholder
      JPanel infoPanel = new JPanel();
      centerSouthPanel.add( infoPanel, BorderLayout.CENTER);
      // Info Panel ...
      int numInfoKeys = 0;//datamapInfo.size();
      Iterator infoKeys = datamapInfo.keySet().iterator();
      while( infoKeys.hasNext() )
      {
        String infoKey = (String) infoKeys.next();
        if( infoKey.indexOf( "no_display" ) == -1 )
        {
          numInfoKeys++;
        }
      }


      infoPanel.setLayout(new GridLayout(numInfoKeys,2));
      infoKeys = datamapInfo.keySet().iterator();
      while( infoKeys.hasNext() )
      {
        String infoKey = (String) infoKeys.next();
        if( infoKey.indexOf( "no_display" ) == -1 )
        {
          Object infoValue = datamapInfo.get( infoKey );
          infoPanel.add(new JButton( infoKey.substring(3) ));
          infoPanel.add(new JButton( "" + infoValue ));
        }
      }
    }

    setVisible( true );
    pack();
  }

  /**
   * Gets this info dialog's information as HTML. This method is static to
   * allow access to the Dataset's Info without actually creating a Frame.
   * The creation of a Frame and laying out of components is completely
   * unneccesary when only the HTML information is desired, and creating the
   * frame causes a memory leak in native resources. I realize that this is
   * not the best OO design, but it's an expedient workaround to the memory
   * leak problem which has me stumped.
   *
   * @param dataset  the DatasetObject whose information to get
   * @return a string which may be used as an HTML file.
   */
  public static String getInfoAsHTML(MonitoredObject dataset) {

    String info;

    // HTML headers
    info = ("<HTML>  \n" +
            "  <HEAD>  \n" +
            "    <TITLE>Dataset Info</TITLE>  \n" +
            "    <META HTTP-EQUIV=\"Pragma\" CONTENT=\"no-cache\">  \n" +
            "  </HEAD>  \n" +
            "  <BODY TEXT=\"#000000\" BGCOLOR=\"#CCCCCC\">");

    // Table layout
    info = (info +
            "    <TABLE BORDER=0 ALIGN=\"left\">  \n");

    // Overall Status
    info = (info +
            "      <TR><TD COLSPAN=\"2\" ALIGN=\"center\">Status:  " +
            dataset.getRawStatusString() +
            "          </TD></TR>  \n");

    // Add and empty row
    info = (info + "<TR><TD COLSPAN=\"2\">&nbsp;</TD></TR>  \n");


    // Add and empty row
    info = (info + "<TR><TD COLSPAN=\"2\">&nbsp;</TD></TR>  \n");

    TreeMap datamapInfo = dataset.getStatusInfo();
    if (datamapInfo == null) {
      info = (info +
              "      <TR><TD COLSPAN=\"2\">*** NO INFORMATION AVAILABLE ***</TD></TR> \n");
    } else {

      info = (info +
              "      <TR><TD>Info:</TD></TR> \n<TR><TD>");

      Iterator infoKeys = datamapInfo.keySet().iterator();
      while( infoKeys.hasNext() )
      {
        String infoKey = (String) infoKeys.next();
        if( infoKey.indexOf( "no_display" ) == -1 )
        {
          Object infoValue = datamapInfo.get( infoKey );
          info = (info +
                  "      <TR><TD><DD>" + infoKey.substring(3) + ": </TD><TD><DD>" +
                  infoValue + " </TD></TR> \n");
        }
      }


    }

    // Add an empty row
    info = (info + "<TR><TD COLSPAN=\"2\">&nbsp; </TD></TR>  \n");

    // and a troubleshooting button, if necessary
    if (dataset.getInfoLink().length() > 1) {
      info = (info +
              "      <TR ALIGN=\"center\">  \n" +
              "         <TD COLSPAN=\"3\" ALIGN=\"center\">  \n" +
              "           <FORM ACTION=\"" + dataset.getInfoLink() +
              "\" METHOD=\"get\">  \n" +
              "             <INPUT TYPE=\"submit\" VALUE=\"Troubleshooting\">\n" +
              "           </FORM>  \n" +
              "          </TD>  \n" +
              "      </TR>");
      info = (info + "<TR><TD>&nbsp</TD></TR>  \n");
    }

    // and a back button
    info = (info +
            "      <TR ALIGN=\"center\">  \n" +
            "         <TD COLSPAN=\"2\" ALIGN=\"center\">  \n" +
            "           <FORM ACTION=\"./" +
            Printer.encode(dataset.getParent().getUniqueName()) +
            ".html\" METHOD=\"get\">  \n" +
            "             <INPUT TYPE=\"submit\" VALUE=\"Close\">  \n" +
            "           </FORM>  \n" +
            "          </TD>  \n" +
            "      </TR>");

    // Table and HTML footers
    info = (info +
            "    </TABLE>  \n" +
            "  </BODY>  \n" +
            "</HTML>  \n");

    return info;
  }

  ///////////////////////////////////
  // ActionListener Implementation //
  ///////////////////////////////////

  public void actionPerformed(ActionEvent e) {
    if (e.getActionCommand().equals("Close")) {
      dispose();
    }
  }

  ///////////////////////////////////
  // WindowListener Implementation //
  ///////////////////////////////////

  public void windowClosing(WindowEvent e) {
    dispose();
  }

  // Empty methods to satisfy interface
  public void windowActivated(WindowEvent e) {}
  public void windowClosed(WindowEvent e) {}
  public void windowDeactivated(WindowEvent e) {}
  public void windowDeiconified(WindowEvent e) {}
  public void windowIconified(WindowEvent e) {}
  public void windowOpened(WindowEvent e) {}

}










