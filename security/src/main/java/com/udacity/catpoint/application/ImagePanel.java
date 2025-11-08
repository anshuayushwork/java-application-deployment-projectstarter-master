package com.udacity.catpoint.application;

import com.udacity.catpoint.data.AlarmStatus;
import com.udacity.catpoint.data.ArmingStatus; // Required import
import com.udacity.catpoint.service.SecurityService;
import com.udacity.catpoint.service.StyleService;
import net.miginfocom.swing.MigLayout;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Panel containing the 'camera' output. Allows users to 'refresh' the camera
 * by uploading their own picture, and 'scan' the picture, sending it for image analysis
 */
public class ImagePanel extends JPanel implements StatusListener { // Implements the new interface
    private SecurityService securityService;

    private JLabel cameraHeader;
    private JLabel cameraLabel;
    private BufferedImage currentCameraImage;

    private int IMAGE_WIDTH = 300;
    private int IMAGE_HEIGHT = 225;

    public ImagePanel(SecurityService securityService) {
        super();
        setLayout(new MigLayout());
        this.securityService = securityService;
        securityService.addStatusListener(this);

        cameraHeader = new JLabel("Camera Feed");
        cameraHeader.setFont(StyleService.HEADING_FONT);

        cameraLabel = new JLabel();
        cameraLabel.setBackground(Color.WHITE);
        cameraLabel.setPreferredSize(new Dimension(IMAGE_WIDTH, IMAGE_HEIGHT));
        cameraLabel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));

        //button allowing users to select a file to be the current camera image
        JButton addPictureButton = new JButton("Refresh Camera");
        addPictureButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            // Use a relative path for the file chooser
            chooser.setCurrentDirectory(new File(System.getProperty("user.dir")));
            chooser.setDialogTitle("Select Picture");
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            if(chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            try {
                currentCameraImage = ImageIO.read(chooser.getSelectedFile());
                Image tmp = new ImageIcon(currentCameraImage).getImage();
                cameraLabel.setIcon(new ImageIcon(tmp.getScaledInstance(IMAGE_WIDTH, IMAGE_HEIGHT, Image.SCALE_SMOOTH)));
            } catch (IOException | NullPointerException ioe) {
                // Use a non-blocking message dialog
                JOptionPane.showMessageDialog(this, "Invalid image selected.", "Image Error", JOptionPane.ERROR_MESSAGE);
            }
            repaint();
        });

        //button that sends the image to the image service
        JButton scanPictureButton = new JButton("Scan Picture");
        scanPictureButton.addActionListener(e -> {
            securityService.processImage(currentCameraImage);
        });

        add(cameraHeader, "span 3, wrap");
        add(cameraLabel, "span 3, wrap");
        add(addPictureButton);
        add(scanPictureButton);

        // Set an initial image
        try {
            currentCameraImage = ImageIO.read(new File("sample-not-a-cat.jpg"));
            Image tmp = new ImageIcon(currentCameraImage).getImage();
            cameraLabel.setIcon(new ImageIcon(tmp.getScaledInstance(IMAGE_WIDTH, IMAGE_HEIGHT, Image.SCALE_SMOOTH)));
        } catch (IOException e) {
            // Handle if the default image is missing
            cameraLabel.setText("No image found");
        }
    }

    /**
     * This method is called by the SecurityService when the ALARM state changes.
     */
    @Override
    public void notify(AlarmStatus status) {
        // The cat detection logic is now handled by the ALARM status
        if(status == AlarmStatus.ALARM) {
            cameraHeader.setText("DANGER - ALARM ACTIVE");
        } else if (status == AlarmStatus.PENDING) {
            cameraHeader.setText("Warning - Alarm Pending");
        } else {
            cameraHeader.setText("Camera Feed - No Alarm");
        }
    }

    /**
     * This is the new method required by the StatusListener interface.
     * This panel doesn't care about ArmingStatus, so the method is empty.
     */
    @Override
    public void notify(ArmingStatus status) {
        // no behavior necessary
    }

    // The old catDetected() and sensorStatusChanged() methods are now
    // correctly removed, as they are no longer part of the interface.
}