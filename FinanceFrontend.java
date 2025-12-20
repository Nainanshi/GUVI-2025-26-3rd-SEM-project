import javax.swing.*;
import java.util.*;

// 1️ Interface (Polymorphism Requirement)

interface FinancialAdvice {
    String getAdvice(double income, double expense);
}

// 2️ Polymorphism Implementation

class BasicAdvisor implements FinancialAdvice {
    @Override
    public String getAdvice(double income, double expense) {
        if (expense > income) {
            return "⚠️ You are overspending. Reduce unnecessary expenses.";
        }
        return "✅ Great! Your expenses are under control.";
    }
}

// 3️ Model Classes (OOP, Encapsulation, Generics)

class User {
    private String name;
    private String email;
    private String role;

    public User(String name, String email, String role) {
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String toString() {
        return name + " (" + role + ")";
    }
}


class Expense {
    private String category;
    private double amount;

    public Expense(String category, double amount) {
        this.category = category;
        this.amount = amount;
    }

    @Override
    public String toString() {
        return category + " - ₹" + amount;
    }
}

class Budget {
    private String category;
    private double limit;

    public Budget(String category, double limit) {
        this.category = category;
        this.limit = limit;
    }

    @Override
    public String toString() {
        return category + " : Limit ₹" + limit;
    }
}

// 4️ Multithreading Requirement

class LoadingThread extends Thread {
    public void run() {
        try {
            System.out.println("Loading frontend components...");
            Thread.sleep(1500);
            System.out.println("Frontend loaded successfully!");
        } catch (Exception e) {
            System.out.println("An error occurred during loading.");
        }
    }
}

// 5️ LOGIN SCREEN (Role-Based Navigation)

class LoginScreen extends JFrame {
    public LoginScreen() {
        setTitle("Login - Personal Finance Manager");
        setSize(400, 250);
        setLayout(null);

        JLabel label = new JLabel("Select Role:");
        label.setBounds(40, 40, 150, 30);
        add(label);

        String[] roles = {"Admin", "Financial Advisor", "User"};
        JComboBox<String> roleBox = new JComboBox<>(roles);
        roleBox.setBounds(150, 40, 180, 30);
        add(roleBox);

        JButton loginButton = new JButton("Proceed");
        loginButton.setBounds(120, 120, 150, 30);
        add(loginButton);

        loginButton.addActionListener(e -> {
            String role = roleBox.getSelectedItem().toString();

            switch (role) {
                case "Admin" -> new AdminDashboard().setVisible(true);
                case "Financial Advisor" -> new AdvisorDashboard().setVisible(true);
                case "User" -> new UserDashboard().setVisible(true);
            }
            dispose();
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}


// 6️ ADMIN DASHBOARD

class AdminDashboard extends JFrame {

    ArrayList<User> users = new ArrayList<>();

    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setSize(700, 500);
        setLayout(null);

        JLabel title = new JLabel("User Management");
        title.setBounds(20, 20, 200, 30);
        add(title);

        JTextField name = new JTextField("Name");
        JTextField email = new JTextField("Email");
        JTextField role = new JTextField("Role");

        name.setBounds(20, 70, 140, 25);
        email.setBounds(20, 100, 140, 25);
        role.setBounds(20, 130, 140, 25);

        add(name);
        add(email);
        add(role);

        JButton addBtn = new JButton("Add User");
        addBtn.setBounds(20, 170, 140, 30);
        add(addBtn);

        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> jList = new JList<>(model);

        JScrollPane scroll = new JScrollPane(jList);
        scroll.setBounds(250, 70, 400, 300);
        add(scroll);

        addBtn.addActionListener(e -> {
            User u = new User(name.getText(), email.getText(), role.getText());
            users.add(u);
            model.addElement(u.toString());
        });

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
}


// 7️ FINANCIAL ADVISOR DASHBOARD ( FIXED VERSION)

class AdvisorDashboard extends JFrame {

    public AdvisorDashboard() {
        setTitle("Financial Advisor Dashboard");
        setSize(600, 400);
        setLayout(null);

        JLabel lbl = new JLabel("Enter User Expenses:");
        lbl.setBounds(20, 20, 200, 30);
        add(lbl);

        JTextField income = new JTextField();
        income.setToolTipText("Enter income amount");

        JTextField expense = new JTextField();
        expense.setToolTipText("Enter expenses amount");

        income.setBounds(20, 60, 120, 25);
        expense.setBounds(20, 90, 120, 25);

        add(income);
        add(expense);

        JButton adviseBtn = new JButton("Generate Advice");
        adviseBtn.setBounds(20, 130, 150, 30);
        add(adviseBtn);

        JTextArea output = new JTextArea();
        output.setEditable(false);

        JScrollPane outScroll = new JScrollPane(output);
        outScroll.setBounds(250, 60, 300, 250);
        add(outScroll);

        adviseBtn.addActionListener(e -> {
            String incText = income.getText().trim();
            String expText = expense.getText().trim();

            if (incText.isEmpty() || expText.isEmpty()) {
                output.setText("❗ Please enter BOTH income and expenses.");
                return;
            }

            try {
                double inc = Double.parseDouble(incText);
                double exp = Double.parseDouble(expText);

                FinancialAdvice advisor = new BasicAdvisor();
                String advice = advisor.getAdvice(inc, exp);
                output.setText(advice);

            } catch (NumberFormatException ex) {
                output.setText("❗ Invalid input. Please enter NUMBERS only.");
            }
        });

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
}

// 8️ USER DASHBOARD

class UserDashboard extends JFrame {

    ArrayList<Expense> expenses = new ArrayList<>();
    ArrayList<Budget> budgets = new ArrayList<>();

    public UserDashboard() {
        setTitle("User Dashboard");
        setSize(700, 500);
        setLayout(null);

        JLabel eLabel = new JLabel("Add Expense");
        eLabel.setBounds(20, 20, 200, 25);
        add(eLabel);

        JTextField category = new JTextField("Category");
        JTextField amount = new JTextField("Amount");

        category.setBounds(20, 60, 150, 25);
        amount.setBounds(20, 90, 150, 25);

        add(category);
        add(amount);

        JButton addExp = new JButton("Add Expense");
        addExp.setBounds(20, 130, 150, 30);
        add(addExp);

        DefaultListModel<String> expModel = new DefaultListModel<>();
        JList<String> expList = new JList<>(expModel);

        JScrollPane expScroll = new JScrollPane(expList);
        expScroll.setBounds(250, 60, 400, 300);
        add(expScroll);

        addExp.addActionListener(e -> {
            Expense ex = new Expense(category.getText(), Double.parseDouble(amount.getText()));
            expenses.add(ex);
            expModel.addElement(ex.toString());
        });

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
}

// MAIN APP STARTER

public class FinanceFrontend {
    public static void main(String[] args) {

        new LoadingThread().start();

        SwingUtilities.invokeLater(() -> {
            LoginScreen login = new LoginScreen();
            login.setVisible(true);
        });
    }
}
