import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Ration Card Application Form - Java Swing Demo
 * ------------------------------------------------
 * This is a desktop demonstration app showing how a ration card
 * application form could be captured in Java. It validates basic
 * inputs and saves the application to a JSON-like text file.
 *
 * Notes:
 * - No external libraries are used; Swing only.
 * - File format is a pretty-printed JSON string (constructed manually).
 * - This is NOT an official government form.
 */
public class RationCardApplication extends JFrame {
    // Applicant details
    private JTextField tfApplicantName;
    private JTextField tfGuardianName;
    private JTextArea taAddress;
    private JTextField tfState;
    private JTextField tfDistrict;
    private JTextField tfPincode;
    private JTextField tfMobile;
    private JTextField tfEmail;
    private JTextField tfAadhaar;
    private JTextField tfAnnualIncome;
    private JComboBox<String> cbCardType;

    // Family members table
    private DefaultTableModel familyModel;
    private JTable familyTable;

    // Buttons
    private JButton btnAddMember, btnRemoveMember, btnSubmit, btnReset;

    public RationCardApplication() {
        super("Ration Card Application Form (Demo)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(buildApplicantPanel(), BorderLayout.NORTH);
        content.add(buildFamilyPanel(), BorderLayout.CENTER);
        content.add(buildActionPanel(), BorderLayout.SOUTH);
        add(new JScrollPane(content), BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel buildApplicantPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),
                "Applicant Details", TitledBorder.LEFT, TitledBorder.TOP));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        tfApplicantName = new JTextField();
        tfGuardianName = new JTextField();
        taAddress = new JTextArea(3, 20);
        taAddress.setLineWrap(true);
        taAddress.setWrapStyleWord(true);
        tfState = new JTextField();
        tfDistrict = new JTextField();
        tfPincode = new JTextField();
        tfMobile = new JTextField();
        tfEmail = new JTextField();
        tfAadhaar = new JTextField();
        tfAnnualIncome = new JTextField();
        cbCardType = new JComboBox<>(new String[]{"Select", "APL", "BPL", "Antyodaya (AAY)", "Priority Household (PHH)"});

        int y = 0;
        addField(panel, gbc, y++, "Applicant Full Name *", tfApplicantName);
        addField(panel, gbc, y++, "Guardian / Head of Family Name *", tfGuardianName);
        addField(panel, gbc, y++, "Address *", new JScrollPane(taAddress));

        JPanel row1 = new JPanel(new GridLayout(1, 3, 8, 8));
        row1.add(labeled(tfState, "State *"));
        row1.add(labeled(tfDistrict, "District *"));
        row1.add(labeled(tfPincode, "PIN Code *"));
        addField(panel, gbc, y++, null, row1);

        JPanel row2 = new JPanel(new GridLayout(1, 3, 8, 8));
        row2.add(labeled(tfMobile, "Mobile *"));
        row2.add(labeled(tfEmail, "Email (optional)"));
        row2.add(labeled(tfAadhaar, "Aadhaar (12 digits) *"));
        addField(panel, gbc, y++, null, row2);

        JPanel row3 = new JPanel(new GridLayout(1, 2, 8, 8));
        row3.add(labeled(tfAnnualIncome, "Annual Household Income (₹) *"));
        row3.add(labeled(cbCardType, "Requested Card Type *"));
        addField(panel, gbc, y, null, row3);

        return panel;
    }

    private JPanel buildFamilyPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),
                "Family Members"));

        familyModel = new DefaultTableModel(new Object[]{"Name", "Age", "Relation"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return true; // allow inline edits
            }
        };
        familyTable = new JTable(familyModel);
        familyTable.setRowHeight(24);
        panel.add(new JScrollPane(familyTable), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnAddMember = new JButton("Add Member");
        btnRemoveMember = new JButton("Remove Selected");
        btns.add(btnAddMember);
        btns.add(btnRemoveMember);
        panel.add(btns, BorderLayout.SOUTH);

        btnAddMember.addActionListener(e -> showAddMemberDialog());
        btnRemoveMember.addActionListener(e -> {
            int row = familyTable.getSelectedRow();
            if (row >= 0) familyModel.removeRow(row);
        });

        return panel;
    }

    private JPanel buildActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnSubmit = new JButton("Submit & Save");
        btnReset = new JButton("Reset");
        panel.add(btnReset);
        panel.add(btnSubmit);

        btnReset.addActionListener(e -> resetForm());
        btnSubmit.addActionListener(e -> onSubmit());
        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int y, String label, Component comp) {
        gbc.gridx = 0; gbc.gridy = y; gbc.weightx = 0; gbc.gridwidth = 1;
        if (label != null) panel.add(new JLabel(label), gbc);
        gbc.gridx = (label != null ? 1 : 0); gbc.gridy = y; gbc.weightx = 1; gbc.gridwidth = (label != null ? 3 : 4);
        panel.add(comp, gbc);
    }

    private JPanel labeled(JComponent comp, String label) {
        JPanel p = new JPanel(new BorderLayout());
        JLabel l = new JLabel(label);
        l.setBorder(BorderFactory.createEmptyBorder(0,0,4,0));
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void showAddMemberDialog() {
        JTextField name = new JTextField();
        JTextField age = new JTextField();
        JTextField relation = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0,1,6,6));
        panel.add(new JLabel("Name *")); panel.add(name);
        panel.add(new JLabel("Age *")); panel.add(age);
        panel.add(new JLabel("Relation *")); panel.add(relation);

        int res = JOptionPane.showConfirmDialog(this, panel, "Add Family Member",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String n = name.getText().trim();
            String a = age.getText().trim();
            String r = relation.getText().trim();
            if (n.isEmpty() || r.isEmpty() || !a.matches("\\d{1,3}")) {
                JOptionPane.showMessageDialog(this, "Please enter valid member details (age must be a number).",
                        "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
            familyModel.addRow(new Object[]{n, a, r});
        }
    }

    private void resetForm() {
        tfApplicantName.setText("");
        tfGuardianName.setText("");
        taAddress.setText("");
        tfState.setText("");
        tfDistrict.setText("");
        tfPincode.setText("");
        tfMobile.setText("");
        tfEmail.setText("");
        tfAadhaar.setText("");
        tfAnnualIncome.setText("");
        cbCardType.setSelectedIndex(0);
        familyModel.setRowCount(0);
    }

    private void onSubmit() {
        // Basic validations
        if (!required(tfApplicantName, "Applicant Name") ||
            !required(tfGuardianName, "Guardian/Head Name") ||
            !required(taAddress, "Address") ||
            !required(tfState, "State") ||
            !required(tfDistrict, "District") ||
            !match(tfPincode, "PIN Code", "\\d{6}") ||
            !match(tfMobile, "Mobile", "[6-9]\\d{9}") ||
            !match(tfAadhaar, "Aadhaar", "\\d{12}") ||
            !match(tfAnnualIncome, "Annual Income", "\\d{1,10}") ||
            cbCardType.getSelectedIndex() == 0) {
            return;
        }
        if (!tfEmail.getText().trim().isEmpty() && !tfEmail.getText().trim().matches("^[^@\n]+@[^@\n]+\\.[^@\n]+$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email (or leave blank).",
                    "Invalid Email", JOptionPane.WARNING_MESSAGE);
            tfEmail.requestFocus();
            return;
        }

        // Build JSON-like string
        String json = buildJson();

        // Save via file chooser
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(defaultFileName()));
        int res = chooser.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                w.write(json);
                JOptionPane.showMessageDialog(this, "Application saved to:\n" + file.getAbsolutePath(),
                        "Saved", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Failed to save file: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String defaultFileName() {
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        return "RationCardApplication_" + ts + ".json";
    }

    private boolean required(JTextComponentBase comp, String label) {
        String text = comp.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, label + " is required.", "Missing Field", JOptionPane.WARNING_MESSAGE);
            comp.requestFocus();
            return false;
        }
        return true;
    }

    private boolean required(JTextComponent comp, String label) { // overload for Swing text components
        String text = comp.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, label + " is required.", "Missing Field", JOptionPane.WARNING_MESSAGE);
            comp.requestFocus();
            return false;
        }
        return true;
    }

    private boolean match(JTextField comp, String label, String regex) {
        String text = comp.getText().trim();
        if (!text.matches(regex)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid " + label + ".",
                    "Invalid Field", JOptionPane.WARNING_MESSAGE);
            comp.requestFocus();
            return false;
        }
        return true;
    }

    private String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    private String buildJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        addJsonPair(sb, "applicantName", tfApplicantName.getText().trim(), true);
        addJsonPair(sb, "guardianName", tfGuardianName.getText().trim(), true);
        addJsonPair(sb, "address", taAddress.getText().trim(), true);
        addJsonPair(sb, "state", tfState.getText().trim(), true);
        addJsonPair(sb, "district", tfDistrict.getText().trim(), true);
        addJsonPair(sb, "pinCode", tfPincode.getText().trim(), true);
        addJsonPair(sb, "mobile", tfMobile.getText().trim(), true);
        addJsonPair(sb, "email", tfEmail.getText().trim(), true);
        addJsonPair(sb, "aadhaar", tfAadhaar.getText().trim(), true);
        addJsonPair(sb, "annualIncome", tfAnnualIncome.getText().trim(), true);
        addJsonPair(sb, "cardType", String.valueOf(cbCardType.getSelectedItem()), true);

        // Family members array
        sb.append("  \"familyMembers\": [\n");
        for (int i = 0; i < familyModel.getRowCount(); i++) {
            String name = String.valueOf(familyModel.getValueAt(i, 0));
            String age = String.valueOf(familyModel.getValueAt(i, 1));
            String relation = String.valueOf(familyModel.getValueAt(i, 2));
            sb.append("    {\n");
            sb.append("      \"name\": \"").append(esc(name)).append("\",\n");
            sb.append("      \"age\": ").append(age.replaceAll("[^\\d]", "")).append(",\n");
            sb.append("      \"relation\": \"").append(esc(relation)).append("\"\n");
            sb.append("    }");
            if (i < familyModel.getRowCount() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ]\n");
        sb.append("}\n");
        return sb.toString();
    }

    private void addJsonPair(StringBuilder sb, String key, String value, boolean comma) {
        sb.append("  \"").append(key).append("\": \"").append(esc(value)).append("\"");
        sb.append(",\n");
    }

    public static void main(String[] args) {
        // Use system look & feel for better UX
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(RationCardApplication::new);
    }

    // Small helper to accept both JTextArea and JTextField in required()
    private interface JTextComponentBase {
        String getText();
        void requestFocus();
    }

    private abstract static class JTextComponent extends JComponent implements JTextComponentBase {
        // dummy to overload method; we will adapt at call site
    }
}
