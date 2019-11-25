// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:7 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

//package edu.ucar.rap.grmm5.client;
package edu.ucar.rap.util.tabSplitter;

import java.awt.Component;
import java.awt.Button;
import java.awt.Graphics;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
/**
 * TabLabelPanel is used to provide a nice title button for
 * a component that used to be its own tab in a TabSplitter
 * but is now part of a panel with a SplitterLayout.
 *
 * <p>Use this code at your own risk!  MageLang Institute is not
 * responsible for any damage caused directly or indirctly through
 * use of this code.
 * <p><p>
 * <b>SOFTWARE RIGHTS</b>
 * <p>
 * MageLang support classes, version 1.0, MageLang Institute
 * <p>
 * We reserve no legal rights to this code--it is fully in the
 * public domain. An individual or company may do whatever
 * they wish with source code distributed with it, including
 * including the incorporation of it into commerical software.
 *
 * <p>However, this code cannot be sold as a standalone product.
 * <p>
 * We encourage users to develop software with this code. However,
 * we do ask that credit is given to us for developing it
 * By "credit", we mean that if you use these components or
 * incorporate any source code into one of your programs
 * (commercial product, research project, or otherwise) that
 * you acknowledge this fact somewhere in the documentation,
 * research report, etc... If you like these components and have
 * developed a nice tool with the output, please mention that
 * you developed it using these components. In addition, we ask that
 * the headers remain intact in our source code. As long as these
 * guidelines are kept, we expect to continue enhancing this
 * system and expect to make other tools available as they are
 * completed.
 * <p>
 * The MageLang Support Classes Gang:
 * @version MageLang Support Classes 1.0, MageLang Insitute, 1997
 * @author <a href="http:www.scruz.net/~thetick">Scott Stanchfield</a>, <a href=http://www.MageLang.com>MageLang Institute</a>
 */
class TabLabelPanel extends java.awt.Panel implements ActionListener {
	Component comp;
	Button nameButton;


/** Constructor for TabLabelPanel
 */
public TabLabelPanel(String text, Component c, TabSplitter t) {
	// keep track of the component
	comp = c;
	
	// Create the title button
	nameButton = new Button(text);
	
	// Listen for the button to be pressed
	nameButton.addActionListener(this);
	
	// Set BorderLayout, lightGray bg
	setLayout(new java.awt.BorderLayout());

	// Create a nice looking border panel and contain the button in it	
	BorderPanel b = new BorderPanel();
	b.add("Center", nameButton);
	
	// Add the title button and the component to the panel
	add("North", b);
	add("Center", c);
}
public void actionPerformed(ActionEvent e) {
	((TabSplitter)getParent().getParent()).separateTabs(this);
}
public Component getComponent() {
	return comp;
	}
public String getTabName() {return nameButton.getLabel();}
public Component removeComponent() {
	remove(comp);
	return comp;
}	
}


