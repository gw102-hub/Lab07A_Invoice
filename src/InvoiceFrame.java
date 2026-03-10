import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;


public class InvoiceFrame extends JFrame {

    private static final String INT_PATTERN    = "^[0-9]*$";
    private static final String DOUBLE_PATTERN = "^[0-9]*\\.?[0-9]{0,2}$";

    private Invoice invoice;

    private JTextField titleTf;
    private JTextArea  addressTa;
    private JTextField productNameTf;
    private JTextField unitPriceTf;
    private JTextField quantityTf;

    private JTextArea invoiceDisplayTa;

    private JButton addLineItemBtn;
    private JButton generateInvoiceBtn;
    private JButton clearBtn;

    public InvoiceFrame() {
        setTitle("Lab07A - Invoice Builder");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        initComponents();
        pack();
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(700, 500));
    }

    private void initComponents() {

        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBorder(BorderFactory.createTitledBorder("Invoice Header"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        headerPanel.add(new JLabel("Invoice Title:"), gbc);
        titleTf = new JTextField("Invoice", 30);
        gbc.gridx = 1; gbc.weightx = 1;
        headerPanel.add(titleTf, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        headerPanel.add(new JLabel("Customer Address:"), gbc);
        addressTa = new JTextArea(3, 30);
        addressTa.setText("John Smith\n123 Main St\nSpringfield, OH 45501");
        addressTa.setLineWrap(true);
        gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.BOTH;
        headerPanel.add(new JScrollPane(addressTa), gbc);

        JPanel lineItemPanel = new JPanel(new GridBagLayout());
        lineItemPanel.setBorder(BorderFactory.createTitledBorder("Add Line Item"));
        gbc = new GridBagConstraints();
        gbc.insets  = new Insets(4, 4, 4, 4);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0;

        gbc.gridx = 0; gbc.gridy = 0;
        lineItemPanel.add(new JLabel("Product Name:"), gbc);
        productNameTf = new JTextField(20);
        gbc.gridx = 1; gbc.weightx = 1;
        lineItemPanel.add(productNameTf, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        lineItemPanel.add(new JLabel("Unit Price ($):"), gbc);
        unitPriceTf = new JTextField(8);
        applyRegexFilter(unitPriceTf, DOUBLE_PATTERN);
        gbc.gridx = 3; gbc.weightx = 0.3;
        lineItemPanel.add(unitPriceTf, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        lineItemPanel.add(new JLabel("Quantity:"), gbc);
        quantityTf = new JTextField(5);
        applyRegexFilter(quantityTf, INT_PATTERN);
        gbc.gridx = 5; gbc.weightx = 0.2;
        lineItemPanel.add(quantityTf, gbc);

        addLineItemBtn = new JButton("Add Line Item");
        gbc.gridx = 6; gbc.weightx = 0;
        lineItemPanel.add(addLineItemBtn, gbc);


        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        generateInvoiceBtn = new JButton("Generate Invoice");
        clearBtn           = new JButton("Clear");
        btnPanel.add(clearBtn);
        btnPanel.add(generateInvoiceBtn);


        invoiceDisplayTa = new JTextArea(18, 70);
        invoiceDisplayTa.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        invoiceDisplayTa.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(invoiceDisplayTa);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Invoice Output"));


        JPanel topPanel = new JPanel(new BorderLayout(4, 4));
        topPanel.add(headerPanel,   BorderLayout.NORTH);
        topPanel.add(lineItemPanel, BorderLayout.CENTER);
        topPanel.add(btnPanel,      BorderLayout.SOUTH);

        add(topPanel,   BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        addLineItemBtn.addActionListener(e -> onAddLineItem());
        generateInvoiceBtn.addActionListener(e -> onGenerateInvoice());
        clearBtn.addActionListener(e -> onClear());

        createNewInvoice();
    }


    private void onAddLineItem() {
        String name = productNameTf.getText().trim();
        String priceText = unitPriceTf.getText().trim();
        String qtyText   = quantityTf.getText().trim();

        if (name.isEmpty() || priceText.isEmpty() || qtyText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in Product Name, Unit Price, and Quantity.",
                    "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double unitPrice = Double.parseDouble(priceText);
        int    quantity  = Integer.parseInt(qtyText);

        Product  product  = new Product(name, unitPrice);
        LineItem lineItem = new LineItem(product, quantity);
        invoice.addLineItem(lineItem);

        invoiceDisplayTa.append("Added: " + lineItem + "\n");

        productNameTf.setText("");
        unitPriceTf.setText("");
        quantityTf.setText("");
        productNameTf.requestFocus();
    }

    private void onGenerateInvoice() {
        invoice = rebuildInvoiceWithCurrentHeader();
        invoiceDisplayTa.setText(invoice.toString());
    }

    private void onClear() {
        createNewInvoice();
        invoiceDisplayTa.setText("");
        productNameTf.setText("");
        unitPriceTf.setText("");
        quantityTf.setText("");
    }

    private void createNewInvoice() {
        invoice = new Invoice(titleTf != null ? titleTf.getText() : "Invoice",
                addressTa != null ? addressTa.getText() : "");
    }

    private Invoice rebuildInvoiceWithCurrentHeader() {
        Invoice fresh = new Invoice(titleTf.getText(), addressTa.getText());
        for (LineItem li : invoice.getLineItems()) {
            fresh.addLineItem(li);
        }
        return fresh;
    }

    private void applyRegexFilter(JTextField field, String regex) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length,
                                String text, AttributeSet attrs)
                    throws BadLocationException {
                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                String nextText    = currentText.substring(0, offset)
                        + text
                        + currentText.substring(offset + length);
                if (nextText.isEmpty() || nextText.matches(regex)) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InvoiceFrame().setVisible(true));
    }
}