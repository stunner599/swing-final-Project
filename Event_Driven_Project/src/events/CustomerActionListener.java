package events;

import gui.CustomerPanel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Handles adding a customer from the customer form. */
public class CustomerActionListener implements ActionListener {
    private final CustomerPanel customerPanel;

    public CustomerActionListener(CustomerPanel customerPanel) {
        this.customerPanel = customerPanel;
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        customerPanel.addCustomerFromForm();
    }
}
