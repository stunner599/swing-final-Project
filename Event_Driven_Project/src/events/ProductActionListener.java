package events;

import gui.ProductPanel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Handles the Add Product button event. */
public class ProductActionListener implements ActionListener {
    private final ProductPanel productPanel;

    public ProductActionListener(ProductPanel productPanel) {
        this.productPanel = productPanel;
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        productPanel.addProductFromForm();
    }
}
