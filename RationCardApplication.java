import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.IOException;

public class RationCardApplication extends JFrame {

    // Applicant fields
    private JTextField nameField, addressField, stateField, districtField, pinField;
    private JTextField mobileField, emailField, aadhaarField, incomeField;
    private JComboBox<String> cardTypeBox;

    // Family members
    private DefaultTableModel familyModel;
    private JTable familyTable;
    private JTextField memberNameField, memberAgeField, memberRelationField;

    public RationCardApplication() {
        setTitle("Ration Card Application Form");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Applicant Info", createApplicantPanel());
        tabs.addTab("Family Members", createFamilyPanel());

        add(tabs, BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    private JPanel createApplicantPanel() {
        JPanel panel = new JPanel(new GridLayout(10, 2, 5, 5));

        nameField = new JTextField();
        addressField = new JTextField();
        stateField = new JTextField();
        districtField = new JTextField();
        pinField = new JTextField();
        mobileField = new JTextField();
        emailField = new JTextField();
        aadhaarField = new JTextField();
        incomeField = new JTextField();

        cardTypeBox = new JComboBox<>(new String[]{"APL", "BPL", "Antyodaya"});

        panel.add(new JLabel("Full Name:")); panel.add(nameField);
        panel.add(new JLabel("Address:")); panel.add(addressField);
        panel.add(new JLabel("State:")); panel.add(stateField);
        panel.add(new JLabel("District:")); panel.add(districtField);
        panel.add(new JLabel("PIN Code:")); panel.add(pinField);
        panel.add(new JLabel("Mobile Number:")); panel.add(mobileField);
        panel.add(new JLabel("Email ID:")); panel.add(emailField);
        panel.add(new JLabel("Aadhaar Number:")); panel.add(aadhaarField);
        panel.add(new JLabel("Annual Income:")); panel.add(incomeField);
        panel.add(new JLabel("Card Type:")); panel.add(cardTypeBox);

        return panel;
    }

    private JPanel createFamilyPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        familyModel = new DefaultTableModel(new String[]{"Name", "Age", "Relation"}, 0);
        familyTable = new JTable(familyModel);

        JPanel inputPanel = new JPanel(new GridLayout(1, 6, 5, 5));
        memberNameField = new JTextField();
        memberAgeField = new JTextField();
        memberRelationField = new JTextField();

        JButton addButton = new JButton("Add Member");
        addButton.addActionListener(e -> addFamilyMember());

        inputPanel.add(new JLabel("Name:")); inputPanel.add(memberNameField);
        inputPanel.add(new JLabel("Age:")); inputPanel.add(memberAgeField);
        inputPanel.add(new JLabel("Relation:")); inputPanel.add(memberRelationField);
        inputPanel.add(addButton);

        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(familyTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();

        JButton submitBtn = new JButton("Submit & Save");
        submitBtn.addActionListener(e -> onSubmit());

        JButton resetBtn = new JButton("Reset");
        resetBtn.addActionListener(e -> onReset());

        panel.add(submitBtn);
        panel.add(resetBtn);

        return panel;
    }

    private void addFamilyMember() {
        String name = memberNameField.getText().trim();
        String age = memberAgeField.getText().trim();
        String relation = memberRelationField.getText().trim();

        if (name.isEmpty() || age.isEmpty() || relation.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all family member details",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        familyModel.addRow(new Object[]{name, age, relation});
        memberNameField.setText("");
        memberAgeField.setText("");
        memberRelationField.setText("");
    }

    private void onSubmit() {
        if (!validateFields()) return;

        try (FileWriter fw = new FileWriter("C:/Users/ASUS/OneDrive/Desktop/vs code/RationCardApplications.txt", true)) {
            fw.write("=== Ration Card Application ===\n");
            fw.write("Name: " + nameField.getText() + "\n");
            fw.write("Address: " + addressField.getText() + "\n");
            fw.write("State: " + stateField.getText() + "\n");
            fw.write("District: " + districtField.getText() + "\n");
            fw.write("PIN: " + pinField.getText() + "\n");
            fw.write("Mobile: " + mobileField.getText() + "\n");
            fw.write("Email: " + emailField.getText() + "\n");
            fw.write("Aadhaar: " + aadhaarField.getText() + "\n");
            fw.write("Income: " + incomeField.getText() + "\n");
            fw.write("Card Type: " + cardTypeBox.getSelectedItem() + "\n");

            fw.write("Family Members:\n");
            for (int i = 0; i < familyModel.getRowCount(); i++) {
                fw.write(" - " + familyModel.getValueAt(i, 0) + ", "
                        + familyModel.getValueAt(i, 1) + " years, "
                        + familyModel.getValueAt(i, 2) + "\n");
            }
            fw.write("-------------------------------\n\n");

            JOptionPane.showMessageDialog(this, "Application saved successfully!");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateFields() {
        if (!required(nameField, "Full Name")) return false;
        if (!required(addressField, "Address")) return false;
        if (!required(stateField, "State")) return false;
        if (!required(districtField, "District")) return false;
        if (!required(pinField, "PIN Code")) return false;
        if (!required(mobileField, "Mobile Number")) return false;
        if (!required(aadhaarField, "Aadhaar Number")) return false;

        if (!pinField.getText().matches("\\d{6}")) {
            JOptionPane.showMessageDialog(this, "PIN Code must be 6 digits.");
            return false;
        }
        if (!mobileField.getText().matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Mobile number must be 10 digits.");
            return false;
        }
        if (!aadhaarField.getText().matches("\\d{12}")) {
            JOptionPane.showMessageDialog(this, "Aadhaar number must be 12 digits.");
            return false;
        }
        return true;
    }

    private boolean required(JTextField field, String label) {
        if (field.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, label + " is required.",
                    "Missing Field", JOptionPane.WARNING_MESSAGE);
            field.requestFocus();
            return false;
        }
        return true;
    }

    private void onReset() {
        nameField.setText("");
        addressField.setText("");
        stateField.setText("");
        districtField.setText("");
        pinField.setText("");
        mobileField.setText("");
        emailField.setText("");
        aadhaarField.setText("");
        incomeField.setText("");
        cardTypeBox.setSelectedIndex(0);
        familyModel.setRowCount(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RationCardApplication().setVisible(true));
    }
}
