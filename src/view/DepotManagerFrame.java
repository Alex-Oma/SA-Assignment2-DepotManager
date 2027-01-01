/*
 * complete every method and constructor marked TODO.
 * Do NOT change the package, the class name, or any method or constructor
 * name, parameter list or return type. You may add private fields and
 * private helper methods.
 */
package view;

import controller.DepotController;

import javax.swing.*;
import java.awt.*;

/**
 * The main application window. Implements DepotController.DepotListener
 * (the Observer role) so that it is notified, and refreshes its child
 * panels, every time the model changes.
 */
public class DepotManagerFrame extends JFrame implements DepotController.DepotListener {

    private static final long serialVersionUID = 1L;

    private final DepotController controller;
    private final ParcelListPanel parcelListPanel = new ParcelListPanel();
    private final CustomerQueuePanel customerQueuePanel = new CustomerQueuePanel();
    private final ProcessingPanel processingPanel = new ProcessingPanel();

    /**
     * Creates the main window: registers itself with the controller as a
     * DepotListener, lays out the parcel list, customer queue, processing and
     * control panels, and displays the initial state of the model.
     *
     * @param controller the application's controller
     */
    public DepotManagerFrame(DepotController controller) {
        if (controller == null) {
            throw new IllegalArgumentException("Controller must not be null");
        }

        this.controller = controller;
        setTitle("Depot Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel inventoryPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        inventoryPanel.add(parcelListPanel);
        inventoryPanel.add(customerQueuePanel);
        add(inventoryPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new BorderLayout(8, 8));
        footerPanel.add(processingPanel, BorderLayout.CENTER);
        footerPanel.add(new ControlPanel(controller, processingPanel), BorderLayout.SOUTH);
        add(footerPanel, BorderLayout.SOUTH);

        controller.addListener(this);
        onDepotUpdated();
        pack();
        setLocationByPlatform(true);
    }

    /**
     * Called by the controller whenever the model changes: refreshes the
     * parcel list and customer queue panels from the controller's model.
     */
    @Override
    public void onDepotUpdated() {
        parcelListPanel.refresh(controller.getParcelMap());
        customerQueuePanel.refresh(controller.getCustomerQueue());
    }
}
