import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * StudentManagementUI
 * Main GUI class for the Student Management System
 * Provides interface for all CRUD operations
 */
public class StudentManagementUI extends JFrame {
    
    // DAO instance for database operations
    private StudentDAO studentDAO;
    
    // GUI Components
    private JTextField txtStudentId, txtName, txtAge, txtCourse, txtSearch;
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnRefresh;
    
    // Table column names
    private final String[] columnNames = {"ID", "Name", "Age", "Course"};

    /**
     * Constructor - Initialize UI components
     */
    public StudentManagementUI() {
        studentDAO = new StudentDAO();
        initializeUI();
        loadStudentData();
    }

    /**
     * Initialize all UI components and layout
     */
    private void initializeUI() {
    // Frame settings
    setTitle("Student Management System");
    // Increase height so bottom buttons remain visible on smaller screens
    setSize(900, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        setLayout(new BorderLayout(10, 10));

        // Create main panel with padding
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create and add components
        mainPanel.add(createInputPanel(), BorderLayout.NORTH);
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);
        mainPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    /**
     * Create input panel for student data entry
     */
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Student Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Student ID field (read-only for updates)
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1;
        txtStudentId = new JTextField(15);
        txtStudentId.setEditable(false);
        panel.add(txtStudentId, gbc);

        // Name field
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        txtName = new JTextField(15);
        panel.add(txtName, gbc);

        // Age field
        gbc.gridx = 2; gbc.gridy = 0;
        panel.add(new JLabel("Age:"), gbc);
        gbc.gridx = 3;
        txtAge = new JTextField(15);
        panel.add(txtAge, gbc);

        // Course field
        gbc.gridx = 2; gbc.gridy = 1;
        panel.add(new JLabel("Course:"), gbc);
        gbc.gridx = 3;
        txtCourse = new JTextField(15);
        panel.add(txtCourse, gbc);

        // Search panel
        gbc.gridx = 4; gbc.gridy = 0;
        panel.add(new JLabel("Search:"), gbc);
        gbc.gridx = 5;
        txtSearch = new JTextField(15);
        panel.add(txtSearch, gbc);

        gbc.gridx = 5; gbc.gridy = 1;
        btnSearch = new JButton("Search");
        btnSearch.addActionListener(e -> searchStudents());
        panel.add(btnSearch, gbc);

        return panel;
    }

    /**
     * Create table panel to display student records
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Student Records"));

        // Create table model
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        // Create table
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.getTableHeader().setReorderingAllowed(false);
        
        // Add selection listener to populate fields when row is selected
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFieldsFromTable();
            }
        });

    // Add table to scroll pane
    JScrollPane scrollPane = new JScrollPane(studentTable);
    // Limit the scroll pane preferred height so the bottom button panel remains visible
    scrollPane.setPreferredSize(new Dimension(850, 420));
    panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Create button panel for CRUD operations
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        // Ensure the button panel has a fixed height so buttons are always visible
        panel.setPreferredSize(new Dimension(900, 70));

        // Add button
        btnAdd = new JButton("Add Student");
        btnAdd.setBackground(new Color(46, 204, 113));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> addStudent());
        panel.add(btnAdd);

        // Update button
        btnUpdate = new JButton("Update Student");
        btnUpdate.setBackground(new Color(52, 152, 219));
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.addActionListener(e -> updateStudent());
        panel.add(btnUpdate);

        // Delete button
        btnDelete = new JButton("Delete Student");
        btnDelete.setBackground(new Color(231, 76, 60));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(e -> deleteStudent());
        panel.add(btnDelete);

        // Clear button
        btnClear = new JButton("Clear Fields");
        btnClear.setBackground(new Color(149, 165, 166));
        btnClear.setForeground(Color.WHITE);
        btnClear.addActionListener(e -> clearFields());
        panel.add(btnClear);

        // Refresh button
        btnRefresh = new JButton("Refresh Table");
        btnRefresh.setBackground(new Color(155, 89, 182));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.addActionListener(e -> loadStudentData());
        panel.add(btnRefresh);

        return panel;
    }

    /**
     * Load all student data into table
     */
    private void loadStudentData() {
        // Clear existing data
        tableModel.setRowCount(0);
        
        // Get all students from database
        List<Student> students = studentDAO.getAllStudents();
        
        // Add students to table
        for (Student student : students) {
            Object[] row = {
                student.getStudentId(),
                student.getName(),
                student.getAge(),
                student.getCourse()
            };
            tableModel.addRow(row);
        }
    }

    /**
     * Add new student to database
     */
    private void addStudent() {
        if (!validateInputs()) {
            return;
        }

        try {
            // Create student object
            Student student = new Student(
                txtName.getText().trim(),
                Integer.parseInt(txtAge.getText().trim()),
                txtCourse.getText().trim()
            );

            // Add to database
            if (studentDAO.addStudent(student)) {
                JOptionPane.showMessageDialog(this, 
                    "Student added successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadStudentData();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to add student!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid age!", 
                "Invalid Input", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Update selected student record
     */
    private void updateStudent() {
        if (txtStudentId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please select a student to update!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!validateInputs()) {
            return;
        }

        try {
            // Create student object with updated data
            Student student = new Student(
                Integer.parseInt(txtStudentId.getText()),
                txtName.getText().trim(),
                Integer.parseInt(txtAge.getText().trim()),
                txtCourse.getText().trim()
            );

            // Update in database
            if (studentDAO.updateStudent(student)) {
                JOptionPane.showMessageDialog(this, 
                    "Student updated successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadStudentData();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to update student!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter valid numeric values!", 
                "Invalid Input", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Delete selected student
     */
    private void deleteStudent() {
        if (txtStudentId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please select a student to delete!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Confirm deletion
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this student?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int studentId = Integer.parseInt(txtStudentId.getText());
                
                if (studentDAO.deleteStudent(studentId)) {
                    JOptionPane.showMessageDialog(this, 
                        "Student deleted successfully!", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    clearFields();
                    loadStudentData();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to delete student!", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, 
                    "Invalid student ID!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Search students by name
     */
    private void searchStudents() {
        String searchTerm = txtSearch.getText().trim();
        
        if (searchTerm.isEmpty()) {
            loadStudentData(); // Show all if search is empty
            return;
        }

        // Clear table
        tableModel.setRowCount(0);
        
        // Search and display results
        List<Student> students = studentDAO.searchStudentsByName(searchTerm);
        
        for (Student student : students) {
            Object[] row = {
                student.getStudentId(),
                student.getName(),
                student.getAge(),
                student.getCourse()
            };
            tableModel.addRow(row);
        }

        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No students found matching: " + searchTerm, 
                "Search Results", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Populate input fields from selected table row
     */
    private void populateFieldsFromTable() {
        int selectedRow = studentTable.getSelectedRow();
        
        if (selectedRow >= 0) {
            txtStudentId.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtAge.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtCourse.setText(tableModel.getValueAt(selectedRow, 3).toString());
        }
    }

    /**
     * Clear all input fields
     */
    private void clearFields() {
        txtStudentId.setText("");
        txtName.setText("");
        txtAge.setText("");
        txtCourse.setText("");
        txtSearch.setText("");
        studentTable.clearSelection();
    }

    /**
     * Validate input fields
     * @return true if all inputs are valid
     */
    private boolean validateInputs() {
        if (txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter student name!", 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            txtName.requestFocus();
            return false;
        }

        if (txtAge.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter age!", 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            txtAge.requestFocus();
            return false;
        }

        try {
            int age = Integer.parseInt(txtAge.getText().trim());
            if (age < 1 || age > 150) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter a valid age (1-150)!", 
                    "Validation Error", 
                    JOptionPane.ERROR_MESSAGE);
                txtAge.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Age must be a number!", 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            txtAge.requestFocus();
            return false;
        }

        if (txtCourse.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter course!", 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            txtCourse.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Main method - Entry point of application
     */
    public static void main(String[] args) {
        // Set Look and Feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Test database connection before launching UI
        if (!DatabaseConnection.testConnection()) {
            JOptionPane.showMessageDialog(null,
                "Failed to connect to database!\n" +
                "Please check your database configuration in DatabaseConnection.java",
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Create and display UI
        SwingUtilities.invokeLater(() -> {
            StudentManagementUI ui = new StudentManagementUI();
            ui.setVisible(true);
        });
    }
}