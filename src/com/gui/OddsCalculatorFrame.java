package com.gui;

import java.awt.BorderLayout;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLayeredPane;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.GroupLayout;
import javax.swing.GroupLayout.Alignment;
import javax.swing.LayoutStyle.ComponentPlacement;
import javax.swing.JTextField;

public class OddsCalculatorFrame extends JFrame {

	private JLayeredPane contentPane;
	private JTextField textField;
	private JTextField txtX;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					OddsCalculatorFrame frame = new OddsCalculatorFrame();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public OddsCalculatorFrame() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 800, 600);
		contentPane = new JLayeredPane();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		
		JLabel lblUtg = new JLabel("UTG");
		lblUtg.setBounds(26, 17, 28, 15);
		
		textField = new JTextField();
		textField.setBounds(121, 15, 114, 19);
		textField.setColumns(10);
		contentPane.setLayout(null);
		contentPane.add(lblUtg);
		contentPane.add(textField);
		
		JLabel lblMp = new JLabel("MP");
		lblMp.setBounds(36, 44, 70, 15);
		contentPane.add(lblMp);
		
		txtX = new JTextField();
		txtX.setText("X<<o");
		txtX.setBounds(131, 42, 114, 19);
		contentPane.add(txtX);
		txtX.setColumns(10);
	}
}
