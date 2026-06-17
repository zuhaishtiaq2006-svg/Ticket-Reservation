import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Queue;

// ---------------- TICKET ----------------
class Ticket {
    int id;
    String name;
    String source;
    String destination;
    String date;
    String price;

    Ticket(int id, String name, String source, String destination, String date, String price) {
        this.id = id;
        this.name = name;
        this.source = source;
        this.destination = destination;
        this.date = date;
        this.price = price;
    }
}

// ---------------- BST NODE ----------------
class TreeNode {
    Ticket ticket;
    TreeNode left, right;

    TreeNode(Ticket ticket) {
        this.ticket = ticket;
        left = right = null;
    }
}

// ---------------- MAIN CLASS  ----------------
public class TicketReservation extends JFrame implements ActionListener {

    // ---------- DSA ----------
    LinkedList<Ticket> tickets = new LinkedList<>();
    Stack<Ticket> bookingStack = new Stack<>();
    Queue<String> waitingQueue = new LinkedList<>(); // holds passenger names in insertion order
    TreeNode root = null;

    // ---------- GUI ----------
    JTable table;
    DefaultTableModel model;
    JLabel statusBar;
    JButton add, view, search, book, sort, destinations, cancel, exit;

    // ---------- Pricing Data ----------
    Map<String, Integer> basePriceByDestination = new LinkedHashMap<>();
    String[] sources = {"Car", "Bike", "Airplane"};
    String[] destinationsList;

    // ---------- Date format ----------
    SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

    // ---------- CONSTRUCTOR ----------
    public TicketReservation() {
        setTitle(" Ticket Reservation System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ---------- Pricing Setup ----------
        setupPrices();

       
        JPanel gradientPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(255, 200, 220),
                        getWidth(), getHeight(), new Color(160, 180, 220));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        setContentPane(gradientPanel);
        gradientPanel.setLayout(new BorderLayout());

        // ---------- HEADER ----------
        JLabel heading = new JLabel(" TICKET RESERVATION SYSTEM ", JLabel.CENTER);
        // Use emoji-capable font; fallback to system default if not available
        heading.setFont(new Font("Segoe UI Emoji", Font.BOLD, 36));
        heading.setForeground(new Color(60, 10, 60));

        JLabel sub = new JLabel("Simple Ticket Reservation — Bookings made easy", JLabel.CENTER);
        sub.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        sub.setForeground(new Color(40, 20, 80));

        JPanel header = new JPanel(new GridLayout(2,1));
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(100, 120));
        header.add(heading);
        header.add(sub);

        // ---------- SIDEBAR ----------
        JPanel sidebar = new JPanel(new GridLayout(8, 1, 12, 12));
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(320, 100));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        add = createButton("➕ Add Ticket");
        view = createButton("📋 View Tickets");
        search = createButton("🔍 Search (BST)");
        book = createButton("🎫 Book Ticket");
        sort = createButton("↕ Sort Tickets");
        destinations = createButton("📍 Destinations");
        cancel = createButton("✖ Cancel Ticket");
        exit = createButton("❌ Exit");

        sidebar.add(add);
        sidebar.add(view);
        sidebar.add(search);
        sidebar.add(book);
        sidebar.add(sort);
        sidebar.add(destinations);
        sidebar.add(cancel);
        sidebar.add(exit);

        // ---------- TABLE ----------
        model = new DefaultTableModel(new String[]{"ID", "Name", "Source", "Destination", "Date", "Price"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only table
            }
        };
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        table.setGridColor(new Color(200,120,200));
        table.setBackground(new Color(255,250,240));
        table.setForeground(new Color(40, 10, 60));
        table.setSelectionBackground(new Color(255, 230, 230));
        table.setSelectionForeground(new Color(40, 10, 60));

        // ---------- Alternate row coloring ----------
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            Color evenColor = new Color(255, 250, 240);      // light cream
            Color oddColor  = new Color(245, 235, 245);      // soft lavender
            Color selColor  = new Color(255, 230, 230);      // selection

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(selColor);
                } else {
                    c.setBackground((row % 2 == 0) ? evenColor : oddColor);
                }
                setBorder(noFocusBorder);
                setForeground(new Color(40,10,60));
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ---------- STATUS BAR ----------
        statusBar = new JLabel("  Ready", JLabel.LEFT);
        statusBar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        statusBar.setBorder(BorderFactory.createEmptyBorder(8,15,8,15));
        statusBar.setBackground(new Color(255,228,225));
        statusBar.setForeground(new Color(120,10,80));
        statusBar.setOpaque(true);

        // ---------- LAYOUT ----------
        gradientPanel.add(header, BorderLayout.NORTH);
        gradientPanel.add(sidebar, BorderLayout.WEST);
        gradientPanel.add(scroll, BorderLayout.CENTER);
        gradientPanel.add(statusBar, BorderLayout.SOUTH);

        // ---------- ACTIONS ----------
        add.addActionListener(this);
        view.addActionListener(this);
        search.addActionListener(this);
        book.addActionListener(this);
        sort.addActionListener(this);
        destinations.addActionListener(this);
        cancel.addActionListener(this);
        exit.addActionListener(this);

        // waitingQueue initially empty
        waitingQueue.clear();

        setVisible(true);
    }

    // ---------- Setup base prices ----------
    void setupPrices() {
        basePriceByDestination.put("Lahore", 600);
        basePriceByDestination.put("Karachi", 2200);
        basePriceByDestination.put("Islamabad", 800);
        basePriceByDestination.put("Peshawar", 1200);
        basePriceByDestination.put("Quetta", 1800);
        basePriceByDestination.put("Multan", 900);
        basePriceByDestination.put("Faisalabad", 700);
        basePriceByDestination.put("Sialkot", 700);
        basePriceByDestination.put("Gujranwala", 650);
        basePriceByDestination.put("Bahawalpur", 950);
        basePriceByDestination.put("Sukkur", 1100);
        basePriceByDestination.put("Abbottabad", 950);
        basePriceByDestination.put("Rawalpindi", 750);
        basePriceByDestination.put("Sargodha", 750);
        basePriceByDestination.put("Sahiwal", 700);
        basePriceByDestination.put("Nawabshah", 1000);
        basePriceByDestination.put("Mirpurkhas", 1000);
        basePriceByDestination.put("Larkana", 1100);
        basePriceByDestination.put("Muzaffarabad", 1300);
        basePriceByDestination.put("Gilgit", 2600);
        basePriceByDestination.put("Skardu", 2800);

        destinationsList = basePriceByDestination.keySet().toArray(new String[0]);
    }

    // ---------- BUTTON STYLE  ----------
    JButton createButton(String text) {
        JButton btn = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                // Base and hover/pressed colors (slightly darker on hover)
                Color base = new Color(120, 170, 220);
                Color hover = new Color(95, 140, 190);   // darker on hover
                Color pressed = new Color(255, 105, 180); // even darker when pressed

                if (getModel().isArmed()) g2.setColor(pressed);
                else if (getModel().isRollover()) g2.setColor(hover);
                else g2.setColor(base);

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        btn.setRolloverEnabled(true); // ensure rollover works
        return btn;
    }

    // ---------- BST INSERT ----------
    TreeNode insert(TreeNode node, Ticket ticket) {
        if (node == null) return new TreeNode(ticket);
        if (ticket.id < node.ticket.id)
            node.left = insert(node.left, ticket);
        else
            node.right = insert(node.right, ticket);
        return node;
    }

    // ---------- Rebuild BST from tickets list ----------
    void rebuildBST() {
        root = null;
        for (Ticket t : tickets) {
            root = insert(root, t);
        }
    }

    // ---------- BST SEARCH ----------
    Ticket searchBST(TreeNode node, int id) {
        if (node == null) return null;
        if (node.ticket.id == id) return node.ticket;
        if (id < node.ticket.id) return searchBST(node.left, id);
        return searchBST(node.right, id);
    }

    // ---------- Show Destinations Dialog ----------
    void showDestinationsDialog() {
        JDialog dlg = new JDialog(this, "Choose Source & Destination", true);
        dlg.setSize(480, 320);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new GridBagLayout());
        dlg.getContentPane().setBackground(new Color(245, 235, 245));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12,12,12,12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblSource = new JLabel("Source:");
        lblSource.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 0;
        dlg.add(lblSource, gbc);

        JComboBox<String> cbSource = new JComboBox<>(sources);
        cbSource.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 0;
        dlg.add(cbSource, gbc);

        JLabel lblDest = new JLabel("Destination:");
        lblDest.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 1;
        dlg.add(lblDest, gbc);

        JComboBox<String> cbDest = new JComboBox<>(destinationsList);
        cbDest.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 1;
        dlg.add(cbDest, gbc);

        JLabel lblPrice = new JLabel("Price:");
        lblPrice.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 2;
        dlg.add(lblPrice, gbc);

        JTextField tfPrice = new JTextField();
        tfPrice.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        tfPrice.setEditable(false);
        gbc.gridx = 1; gbc.gridy = 2;
        dlg.add(tfPrice, gbc);

        // Update price based on selection
        ActionListener updatePrice = ae -> {
            String src = (String) cbSource.getSelectedItem();
            String dest = (String) cbDest.getSelectedItem();
            int base = basePriceByDestination.getOrDefault(dest, 0);
            int price = computePriceForSource(base, src);
            tfPrice.setText(String.valueOf(price));
        };
        cbSource.addActionListener(updatePrice);
        cbDest.addActionListener(updatePrice);

        // initialize price
        cbSource.setSelectedIndex(0);
        cbDest.setSelectedIndex(0);
        updatePrice.actionPerformed(null);

        JButton btnProceed = new JButton("Proceed to Add Ticket");
        btnProceed.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btnProceed.setBackground(new Color(120,170,220));
        btnProceed.setForeground(Color.WHITE);
        btnProceed.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        dlg.add(btnProceed, gbc);

        btnProceed.addActionListener(ae -> {
            String src = (String) cbSource.getSelectedItem();
            String dest = (String) cbDest.getSelectedItem();
            String price = tfPrice.getText();
            dlg.dispose();
            // open add ticket dialog with prefilled values
            showAddTicketDialog(src, dest, price);
        });

        dlg.setVisible(true);
    }

    // ---------- Compute price by source ----------
    int computePriceForSource(int basePrice, String source) {
        switch (source) {
            case "Bike":
                return Math.max(50, (int)Math.round(basePrice * 0.5)); // cheaper
            case "Car":
                return basePrice; // base
            case "Airplane":
                return (int)Math.round(basePrice * 2.5); // much higher
            default:
                return basePrice;
        }
    }

    // ---------- Show Add Ticket Dialog ----------
    void showAddTicketDialog(String preSource, String preDestination, String prePrice) {
        JDialog dlg = new JDialog(this, "Add Ticket", true);
        dlg.setSize(520, 460);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new GridBagLayout());
        dlg.getContentPane().setBackground(new Color(255, 250, 245));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblId = new JLabel("Ticket ID:");
        lblId.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 0;
        dlg.add(lblId, gbc);

        JTextField tfId = new JTextField();
        tfId.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 0;
        dlg.add(tfId, gbc);

        JLabel lblName = new JLabel("Passenger Name:");
        lblName.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 1;
        dlg.add(lblName, gbc);

        JTextField tfName = new JTextField();
        tfName.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 1;
        dlg.add(tfName, gbc);

        JLabel lblSource = new JLabel("Source:");
        lblSource.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 2;
        dlg.add(lblSource, gbc);

        JComboBox<String> cbSource = new JComboBox<>(sources);
        cbSource.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        cbSource.setSelectedItem(preSource);
        gbc.gridx = 1; gbc.gridy = 2;
        dlg.add(cbSource, gbc);

        JLabel lblDest = new JLabel("Destination:");
        lblDest.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 3;
        dlg.add(lblDest, gbc);

        JComboBox<String> cbDest = new JComboBox<>(destinationsList);
        cbDest.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        cbDest.setSelectedItem(preDestination);
        gbc.gridx = 1; gbc.gridy = 3;
        dlg.add(cbDest, gbc);

        JLabel lblDate = new JLabel("Travel Date:");
        lblDate.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 4;
        dlg.add(lblDate, gbc);

        // ---------- Date picker (JSpinner) ----------
        SpinnerDateModel sdm = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        JSpinner dateSpinner = new JSpinner(sdm);
        dateSpinner.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd-MM-yyyy");
        dateSpinner.setEditor(dateEditor);
        gbc.gridx = 1; gbc.gridy = 4;
        dlg.add(dateSpinner, gbc);

        JLabel lblPrice = new JLabel("Price:");
        lblPrice.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 5;
        dlg.add(lblPrice, gbc);

        JTextField tfPrice = new JTextField(prePrice);
        tfPrice.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        tfPrice.setEditable(false);
        gbc.gridx = 1; gbc.gridy = 5;
        dlg.add(tfPrice, gbc);

        // Update price when source or destination changes
        ActionListener updatePrice = ae -> {
            String src = (String) cbSource.getSelectedItem();
            String dest = (String) cbDest.getSelectedItem();
            int base = basePriceByDestination.getOrDefault(dest, 0);
            int price = computePriceForSource(base, src);
            tfPrice.setText(String.valueOf(price));
        };
        cbSource.addActionListener(updatePrice);
        cbDest.addActionListener(updatePrice);

        // initialize price
        updatePrice.actionPerformed(null);

        // Buttons
        JButton btnAdd = new JButton("Add Ticket");
        btnAdd.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btnAdd.setBackground(new Color(120,170,220));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));

        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);
        btnPanel.add(btnAdd);
        btnPanel.add(btnCancel);
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        dlg.add(btnPanel, gbc);

        btnAdd.addActionListener(ae -> {
            try {
                int id = Integer.parseInt(tfId.getText().trim());
                String name = tfName.getText().trim();
                String src = (String) cbSource.getSelectedItem();
                String dest = (String) cbDest.getSelectedItem();
                Date chosen = (Date) dateSpinner.getValue();
                String dateStr = dateFormat.format(chosen);
                String price = tfPrice.getText().trim();

                if (name.isEmpty() || dateStr.isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Please fill all fields.", "Input Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Add ticket
                Ticket t = new Ticket(id, name, src, dest, dateStr, price);
                tickets.add(t);
                root = insert(root, t);
                model.addRow(new Object[]{t.id, t.name, t.source, t.destination, t.date, t.price});

                // Maintain waiting queue: add passenger name to waiting queue
                waitingQueue.add(name);

                statusBar.setText(" ✨ Ticket added successfully! Next waiting: " + (waitingQueue.peek() == null ? "None" : waitingQueue.peek()));
                dlg.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Please enter a valid numeric ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancel.addActionListener(ae -> dlg.dispose());

        dlg.setVisible(true);
    }

    // ---------- Cancel Ticket ----------
    void cancelTicketById() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Ticket ID to Cancel");
        if (idStr == null) return;
        try {
            int id = Integer.parseInt(idStr.trim());
            Ticket toRemove = null;
            for (Ticket t : tickets) {
                if (t.id == id) {
                    toRemove = t;
                    break;
                }
            }
            if (toRemove == null) {
                JOptionPane.showMessageDialog(this, "Ticket with ID " + id + " not found.", "Cancel", JOptionPane.INFORMATION_MESSAGE);
                statusBar.setText(" ❌ Ticket not found for cancellation");
                return;
            }

            // Remove from tickets list
            tickets.remove(toRemove);

            // Remove from bookingStack if present
            if (bookingStack.contains(toRemove)) {
                Stack<Ticket> temp = new Stack<>();
                while (!bookingStack.isEmpty()) {
                    Ticket top = bookingStack.pop();
                    if (top.id != toRemove.id) temp.push(top);
                }
                while (!temp.isEmpty()) bookingStack.push(temp.pop());
            }

            // Remove passenger name from waiting queue if present
            waitingQueue.remove(toRemove.name);

            // Rebuild BST from remaining tickets
            rebuildBST();

            // Refresh table
            model.setRowCount(0);
            for (Ticket t : tickets) {
                model.addRow(new Object[]{t.id, t.name, t.source, t.destination, t.date, t.price});
            }

            String next = waitingQueue.peek();
            if (next == null) next = "None";

            JOptionPane.showMessageDialog(this, "Ticket canceled for " + toRemove.name + ".\nNext waiting: " + next, "Canceled", JOptionPane.INFORMATION_MESSAGE);
            statusBar.setText(" ✖ Reservation canceled. Next waiting: " + next);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
            statusBar.setText(" ⚠️ Invalid input for cancellation");
        }
    }

    // ---------- ACTIONS ----------
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == add) {
                // Open empty add dialog 
                String defaultDest = "Lahore";
                String defaultPrice = String.valueOf(computePriceForSource(basePriceByDestination.get(defaultDest), "Car"));
                showAddTicketDialog("Car", defaultDest, defaultPrice);
            }

            else if (e.getSource() == view) {
                model.setRowCount(0);
                for (Ticket t : tickets) {
                    model.addRow(new Object[]{t.id, t.name, t.source, t.destination, t.date, t.price});
                }
                statusBar.setText(" 📖 Showing all tickets");
            }

            else if (e.getSource() == search) {
                String idStr = JOptionPane.showInputDialog(this, "Enter Ticket ID");
                if (idStr == null) return;
                int id = Integer.parseInt(idStr.trim());
                Ticket t = searchBST(root, id);
                model.setRowCount(0);
                if (t != null) {
                    model.addRow(new Object[]{t.id, t.name, t.source, t.destination, t.date, t.price});
                    statusBar.setText(" ✅ Ticket found!");
                } else {
                    statusBar.setText(" ❌ Ticket not found");
                    JOptionPane.showMessageDialog(this, "Ticket with ID " + id + " not found.", "Search", JOptionPane.INFORMATION_MESSAGE);
                }
            }

            else if (e.getSource() == book) {
                String idStr = JOptionPane.showInputDialog(this, "Enter Ticket ID to Book");
                if (idStr == null) return;
                int id = Integer.parseInt(idStr.trim());
                for (Ticket t : tickets) {
                    if (t.id == id) {
                        // Book this ticket
                        bookingStack.push(t);

                        // Remove this passenger from waiting queue if present
                        waitingQueue.remove(t.name);

                        // After removal, next waiting is peek
                        String next = waitingQueue.peek();
                        if (next == null) next = "None";

                        statusBar.setText(" 🎫 Ticket booked! Next waiting: " + next);
                        JOptionPane.showMessageDialog(this, "Ticket booked for " + t.name + ".\nNext waiting: " + next, "Booked", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                }
                statusBar.setText(" ❌ Ticket not available");
                JOptionPane.showMessageDialog(this, "Ticket not available.", "Booking", JOptionPane.WARNING_MESSAGE);
            }

            else if (e.getSource() == sort) {
                // Bubble sort by ID (keeps same logic)
                for (int i = 0; i < tickets.size(); i++) {
                    for (int j = 0; j < tickets.size() - i - 1; j++) {
                        if (tickets.get(j).id > tickets.get(j + 1).id) {
                            Ticket temp = tickets.get(j);
                            tickets.set(j, tickets.get(j + 1));
                            tickets.set(j + 1, temp);
                        }
                    }
                }
                // Refresh table
                model.setRowCount(0);
                for (Ticket t : tickets) {
                    model.addRow(new Object[]{t.id, t.name, t.source, t.destination, t.date, t.price});
                }
                statusBar.setText(" ✔ Tickets sorted by ID (Bubble Sort)");
                JOptionPane.showMessageDialog(this, "Tickets sorted by ID using Bubble Sort.", "Sorted", JOptionPane.INFORMATION_MESSAGE);
            }

            else if (e.getSource() == destinations) {
                // Show destinations dialog (replaces old DSA Info)
                showDestinationsDialog();
            }

            else if (e.getSource() == cancel) {
                cancelTicketById();
            }

            else if (e.getSource() == exit) {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit?", "Exit", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric ID or value.", "Input Error", JOptionPane.ERROR_MESSAGE);
            statusBar.setText(" ⚠️ Invalid input");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            statusBar.setText(" ⚠️ Error occurred");
        }
    }

    // ---------- SPLASH SCREEN  ----------
    static void showSplashAndStart() {
        JWindow splash = new JWindow();
        JPanel content = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(255, 200, 220),
                        getWidth(), getHeight(), new Color(160, 180, 220));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        content.setLayout(new BorderLayout());
        content.setBorder(BorderFactory.createLineBorder(new Color(200,150,180), 4, true));

        JLabel title = new JLabel("Ticket Reservation System", JLabel.CENTER);
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        title.setForeground(new Color(90, 10, 80));
        title.setBorder(BorderFactory.createEmptyBorder(18, 20, 6, 20));

        // Center: decorative logo + subtitle
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        JLabel logo = new JLabel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                int size = Math.min(w, h) - 20;
                g2.setColor(new Color(220, 120, 180));
                g2.fillOval((w - size) / 2, (h - size) / 2, size, size);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI Emoji", Font.BOLD, size / 3));
                FontMetrics fm = g2.getFontMetrics();
                String s = "TR";
                int sw = fm.stringWidth(s);
                g2.drawString(s, (w - sw) / 2, h / 2 + fm.getAscent() / 3);
            }
        };
        logo.setPreferredSize(new Dimension(120, 120));
        center.add(logo, BorderLayout.CENTER);

        JLabel subtitle = new JLabel("Loading destinations and prices...", JLabel.CENTER);
        subtitle.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        subtitle.setForeground(new Color(80, 20, 90));
        subtitle.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        center.add(subtitle, BorderLayout.SOUTH);

        // Loading text with animated dots
        JLabel loadingText = new JLabel("Preparing interface", JLabel.CENTER);
        loadingText.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        loadingText.setForeground(new Color(80, 20, 90));
        loadingText.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        // Progress bar
        JProgressBar progress = new JProgressBar(0, 100);
        progress.setStringPainted(true);
        progress.setPreferredSize(new Dimension(460, 24));
        progress.setForeground(new Color(180, 80, 160));
        progress.setBackground(new Color(255, 240, 245));
        progress.setBorder(BorderFactory.createLineBorder(new Color(200,150,180), 1, true));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        bottom.add(loadingText, BorderLayout.NORTH);
        bottom.add(progress, BorderLayout.SOUTH);

        content.add(title, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);

        splash.setContentPane(content);
        splash.setSize(560, 300);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        splash.setLocation((screen.width - splash.getSize().width) / 2, (screen.height - splash.getSize().height) / 2);
        splash.setVisible(true);

        // Animate progress over 5 seconds (5000 ms). Update every 50 ms -> 100 steps.
        final int[] value = {0};
        final int[] dot = {0};
        String[] dots = {"", ".", "..", "..."};
        int delay = 50;
        javax.swing.Timer loader = new javax.swing.Timer(delay, null);
        loader.addActionListener(evt -> {
            value[0] += 1; // 1% per tick
            progress.setValue(value[0]);
            // update animated dots every 4 ticks (~200ms)
            if (value[0] % 4 == 0) {
                dot[0] = (dot[0] + 1) % dots.length;
                loadingText.setText("Preparing interface" + dots[dot[0]]);
            }
            if (value[0] >= 100) {
                loader.stop();
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
                splash.setVisible(false);
                splash.dispose();
                SwingUtilities.invokeLater(() -> new TicketReservation());
            }
        });
        loader.setRepeats(true);
        loader.start();
    }

    // ---------- MAIN ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(TicketReservation::showSplashAndStart);
    }
}
