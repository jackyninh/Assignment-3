import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicTreeUI;

/*
 * AdminControlPanel is the main window of the program.
 * From here, the admin can add users/groups, open user windows, and run the analysis buttons.
 */
public class AdminControlPanel extends JFrame {
    // Pastel color palette used for the GUI.
    private static final Color BACKGROUND = new Color(255, 247, 250);      // soft pink
    private static final Color CARD = new Color(246, 241, 255);            // lavender
    private static final Color TREE_BACKGROUND = new Color(250, 253, 255); // icy blue
    private static final Color BUTTON = new Color(218, 238, 255);          // pastel blue
    private static final Color BUTTON_ALT = new Color(226, 246, 232);      // pastel green
    private static final Color TREE_SELECTION = new Color(205, 238, 214); // pastel green highlight
    private static final Color TREE_SELECTION_BORDER = new Color(146, 204, 164);
    private static final Color BORDER = new Color(199, 194, 232);          // muted purple
    private static final Color TEXT = new Color(62, 57, 77);

    // This is the Singleton model that stores all users, groups, and tweets.
    private final MiniTwitterSystem system;

    // Tree and fields are stored as instance variables because button methods need them.
    private JTree tree;
    private DefaultTreeModel treeModel;
    private JTextField userIdField;
    private JTextField groupIdField;
    private JLabel selectedItemInfoLabel;

    public AdminControlPanel() {
        super("Mini Twitter - Admin Control Panel");
        this.system = MiniTwitterSystem.getInstance();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(850, 520));
        setLocationRelativeTo(null);

        buildInterface();
        refreshTree();
        pack();
    }

    // Builds the overall layout: title on top, tree on the left, controls on the right.
    private void buildInterface() {
        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout(12, 12));

        JLabel titleLabel = new JLabel("Admin Control Panel", SwingConstants.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(235, 224, 255));
        titleLabel.setForeground(TEXT);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titleLabel, BorderLayout.NORTH);

        // The JTree shows Root, groups, and users.
        // These UIManager values change the full-row selection color from the default dark blue to the same pastel green used by the Open User View button.
        UIManager.put("Tree.selectionBackground", TREE_SELECTION);
        UIManager.put("Tree.selectionForeground", TEXT);
        UIManager.put("Tree.selectionBorderColor", TREE_SELECTION_BORDER);

        treeModel = new DefaultTreeModel(new DefaultMutableTreeNode("Root"));
        tree = new JTree(treeModel);

        // Windows sometimes paints the selected JTree row with its own dark blue color.
        // This custom TreeUI paints the selected row ourselves first, so the whole row stays pastel green instead of navy.
        tree.setUI(new BasicTreeUI() {
            @Override
            protected void paintRow(Graphics g, Rectangle clipBounds, Insets insets, Rectangle bounds,
                                    TreePath path, int row, boolean isExpanded,
                                    boolean hasBeenExpanded, boolean isLeaf) {
                boolean selected = tree.getSelectionModel().isPathSelected(path);

                if (selected) {
                    // Paint the whole selected row pastel green instead of Windows navy blue.
                    // This covers the row background, so below we redraw the small triangle too.
                    g.setColor(TREE_SELECTION);
                    g.fillRect(0, bounds.y, tree.getWidth(), bounds.height);
                }

                super.paintRow(g, clipBounds, insets, bounds, path, row,
                        isExpanded, hasBeenExpanded, isLeaf);

                if (selected && !isLeaf) {
                    // The default expand/collapse triangle can get covered by the custom pastel row highlight, so this redraws it on top where it is visible.
                    paintDisclosureTriangle(g, bounds, isExpanded);
                }
            }

            private void paintDisclosureTriangle(Graphics g, Rectangle bounds, boolean expanded) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TEXT);

                int centerY = bounds.y + bounds.height / 2;
                int x = Math.max(6, bounds.x - 14);
                int size = 7;

                if (expanded) {
                    // Down triangle means the folder/group is currently opened.
                    int[] xs = {x, x + size, x + size / 2};
                    int[] ys = {centerY - 3, centerY - 3, centerY + 3};
                    g2.fillPolygon(xs, ys, 3);
                } else {
                    // Right triangle means the folder/group is currently collapsed.
                    int[] xs = {x, x, x + size};
                    int[] ys = {centerY - 4, centerY + 4, centerY};
                    g2.fillPolygon(xs, ys, 3);
                }

                g2.dispose();
            }
        });

        tree.setCellRenderer(new MiniTwitterTreeCellRenderer());
        tree.setBackground(TREE_BACKGROUND);
        tree.setForeground(TEXT);
        tree.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tree.setRowHeight(24);
        tree.setShowsRootHandles(true);
        tree.setToggleClickCount(1);
        tree.setFocusable(false); // removes the focus outline around the selected text

        // Whenever the admin selects a group or user, update the info label so the creation time is visible in the Admin Control Panel.
        tree.addTreeSelectionListener(e -> updateSelectedItemInfo());

        JScrollPane treeScrollPane = new JScrollPane(tree);
        treeScrollPane.setPreferredSize(new Dimension(330, 460));
        treeScrollPane.setBorder(createCardBorder());
        treeScrollPane.getViewport().setBackground(TREE_BACKGROUND);

        JPanel rightPanel = createRightPanel();

        // SplitPane keeps the tree and the button area side by side.
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, treeScrollPane, rightPanel);
        splitPane.setResizeWeight(0.42);
        splitPane.setDividerSize(8);
        splitPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        splitPane.setBackground(BACKGROUND);
        add(splitPane, BorderLayout.CENTER);
    }

    // Creates the right side with input fields and all admin buttons.
    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD);
        panel.setBorder(createCardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        userIdField = createTextField();
        JButton addUserButton = createButton("Add User", BUTTON);
        addUserButton.addActionListener(e -> addUser());

        groupIdField = createTextField();
        JButton addGroupButton = createButton("Add Group", BUTTON);
        addGroupButton.addActionListener(e -> addGroup());

        JButton openUserViewButton = createButton("Open User View", BUTTON_ALT);
        openUserViewButton.addActionListener(e -> openUserView());

        selectedItemInfoLabel = createInfoLabel("Select a group or user to see creation time.");

        // These buttons run the analysis/assignment features.
        JButton userTotalButton = createButton("User Total", BUTTON);
        userTotalButton.addActionListener(e -> showUserTotal());

        JButton groupTotalButton = createButton("Group Total", BUTTON);
        groupTotalButton.addActionListener(e -> showGroupTotal());

        JButton messagesTotalButton = createButton("Messages Total", BUTTON);
        messagesTotalButton.addActionListener(e -> showMessagesTotal());

        JButton positivePercentageButton = createButton("Positive Percentage", BUTTON);
        positivePercentageButton.addActionListener(e -> showPositivePercentage());

        JButton validateIdsButton = createButton("Validate IDs", BUTTON_ALT);
        validateIdsButton.addActionListener(e -> validateIds());

        JButton lastUpdatedUserButton = createButton("Last Updated User", BUTTON_ALT);
        lastUpdatedUserButton.addActionListener(e -> showLastUpdatedUser());

        // Row 0: User ID field and Add User button.
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        panel.add(createLabel("User ID:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        panel.add(userIdField, gbc);

        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        panel.add(addUserButton, gbc);

        // Row 1: Group ID field and Add Group button.
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        panel.add(createLabel("Group ID:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        panel.add(groupIdField, gbc);

        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        panel.add(addGroupButton, gbc);

        // Row 2: Display the selected group's or user's creation time.
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(selectedItemInfoLabel, gbc);

        // Row 3: Open User View button sits right below the creation time bar.
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        panel.add(openUserViewButton, gbc);

        // Row 4: Put the statistic and buttons in an even grid.
        JPanel statsButtonPanel = new JPanel(new GridLayout(3, 2, 12, 10));
        statsButtonPanel.setOpaque(false);
        statsButtonPanel.add(userTotalButton);
        statsButtonPanel.add(groupTotalButton);
        statsButtonPanel.add(messagesTotalButton);
        statsButtonPanel.add(positivePercentageButton);
        statsButtonPanel.add(validateIdsButton);
        statsButtonPanel.add(lastUpdatedUserButton);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(statsButtonPanel, gbc);

        // Spacer fills the leftover blank area so the controls stay grouped at the top.
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 3;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        panel.add(spacer, gbc);

        return panel;
    }

    // Helper method so all labels have the same style.
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        return label;
    }

    // Helper method for the selected item info shown in the admin panel.
    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setOpaque(true);
        label.setBackground(new Color(255, 252, 240));
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return label;
    }

    // Helper method so all text fields have the same size and border.
    private JTextField createTextField() {
        JTextField field = new JTextField(26);
        field.setPreferredSize(new Dimension(220, 30));
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return field;
    }

    // Helper method so all buttons match the pastel design.
    private JButton createButton(String text, Color background) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                /*
                 * Java Swing buttons can look different depending on the computer/OS.
                 * By painting the rounded rectangle ourselves, every button keeps the same pastel style and can still react when the mouse hovers/clicks it.
                 */
                Color fillColor = background;
                if (getModel().isPressed()) {
                    // Slightly deeper color while the button is being clicked.
                    fillColor = mixColors(background, BORDER, 0.45);
                } else if (getModel().isRollover()) {
                    // Slightly lighter color when the mouse is hovering over it.
                    fillColor = mixColors(background, Color.WHITE, 0.35);
                }

                g2.setColor(fillColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setUI(new BasicButtonUI());
        button.setContentAreaFilled(false);
        button.setBorderPainted(true);
        button.setRolloverEnabled(true); // needed so isRollover() works for hover color
        button.setPreferredSize(new Dimension(160, 30));
        button.setBackground(background);
        button.setForeground(TEXT);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        return button;
    }

    // Blends two colors together. This is used to make hover/click colors softer.
    private Color mixColors(Color base, Color overlay, double amount) {
        int red = (int) Math.round(base.getRed() * (1 - amount) + overlay.getRed() * amount);
        int green = (int) Math.round(base.getGreen() * (1 - amount) + overlay.getGreen() * amount);
        int blue = (int) Math.round(base.getBlue() * (1 - amount) + overlay.getBlue() * amount);
        return new Color(red, green, blue);
    }

    // Reusable border that makes panels look like soft cards.
    private Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );
    }

    /*
     * Adds a new user under the selected group.
     * If the typed user ID already exists, this moves that existing user into the selected group instead of making a duplicate. This matches the rule that the same user can only belong to one group at a time.
     */
    private void addUser() {
        try {
            String id = userIdField.getText().trim();
            UserGroup parentGroup = getSelectedGroupForAdding();

            if (system.getUser(id) != null) {
                system.moveUserToGroup(id, parentGroup);
            } else {
                system.addUser(id, parentGroup);
            }

            userIdField.setText("");
            refreshTree();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    // Adds a new group under the selected group.
    private void addGroup() {
        try {
            String id = groupIdField.getText();
            UserGroup parentGroup = getSelectedGroupForAdding();
            system.addGroup(id, parentGroup);
            groupIdField.setText("");
            refreshTree();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    /*
     * Figures out where to add a new user/group.
     * - If a group is selected, add inside that group.
     * - If a user is selected, add beside that user in the same parent group.
     * - If nothing is selected, add under Root.
     */
    private UserGroup getSelectedGroupForAdding() {
        DefaultMutableTreeNode selectedNode = getSelectedNode();
        if (selectedNode == null) {
            return system.getRoot();
        }

        Object userObject = selectedNode.getUserObject();
        if (userObject instanceof UserGroup) {
            return (UserGroup) userObject;
        }

        DefaultMutableTreeNode parentNode = (DefaultMutableTreeNode) selectedNode.getParent();
        if (parentNode != null && parentNode.getUserObject() instanceof UserGroup) {
            return (UserGroup) parentNode.getUserObject();
        }

        return system.getRoot();
    }

    // Opens a UserView window for the selected user or the ID typed in the User ID field.
    private void openUserView() {
        User user = getSelectedUser();

        if (user == null) {
            String idFromField = userIdField.getText().trim();
            if (!idFromField.isEmpty()) {
                user = system.getUser(idFromField);
            }
        }

        if (user == null) {
            showError("Please select a user in the tree or enter an existing user ID.");
            return;
        }

        UserView userView = new UserView(user);
        userView.setVisible(true);
    }

    // Updates the small info box on the admin panel when a tree item is selected.
    // This is where group creation time is shown.
    private void updateSelectedItemInfo() {
        if (selectedItemInfoLabel == null) {
            return;
        }

        DefaultMutableTreeNode selectedNode = getSelectedNode();
        if (selectedNode == null) {
            selectedItemInfoLabel.setText("Select a group or user to see creation time.");
            return;
        }

        Object userObject = selectedNode.getUserObject();
        if (userObject instanceof UserGroup) {
            UserGroup group = (UserGroup) userObject;
            selectedItemInfoLabel.setText("Selected Group: " + group.getId()
                    + " | Creation Time: " + formatTime(group.getCreationTime()));
        } else if (userObject instanceof User) {
            User user = (User) userObject;
            selectedItemInfoLabel.setText("Selected User: " + user.getId()
                    + " | Creation Time: " + formatTime(user.getCreationTime()));
        }
    }

    // Converts the long timestamp into a readable date/time for the GUI.
    private String formatTime(long time) {
        if (time <= 0) {
            return "Not updated yet";
        }

        SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy h:mm:ss a");
        return formatter.format(new Date(time));
    }

    // Returns the selected user, or null if the selected tree item is not a user.
    private User getSelectedUser() {
        DefaultMutableTreeNode selectedNode = getSelectedNode();
        if (selectedNode == null) {
            return null;
        }

        Object userObject = selectedNode.getUserObject();
        if (userObject instanceof User) {
            return (User) userObject;
        }
        return null;
    }

    // Gets the currently selected tree node.
    private DefaultMutableTreeNode getSelectedNode() {
        TreePath path = tree.getSelectionPath();
        if (path == null) {
            return null;
        }
        return (DefaultMutableTreeNode) path.getLastPathComponent();
    }

    // Visitor button: count all users.
    private void showUserTotal() {
        UserTotalVisitor visitor = new UserTotalVisitor();
        system.getRoot().accept(visitor);
        showInfo("User Total", "Total users: " + visitor.getCount());
    }

    // Visitor button: count all groups, including Root.
    private void showGroupTotal() {
        GroupTotalVisitor visitor = new GroupTotalVisitor();
        system.getRoot().accept(visitor);
        showInfo("Group Total", "Total groups including Root: " + visitor.getCount());
    }

    // Visitor button: count all messages in all users' news feeds.
    private void showMessagesTotal() {
        MessageTotalVisitor visitor = new MessageTotalVisitor();
        system.getRoot().accept(visitor);
        showInfo("Messages Total", "Total messages in all news feeds: " + visitor.getCount());
    }

    // Visitor button: calculate what percentage of messages contain positive words.
    private void showPositivePercentage() {
        PositivePercentageVisitor visitor = new PositivePercentageVisitor();
        system.getRoot().accept(visitor);
        String message = String.format(
                "Positive messages: %d/%d%nPositive percentage: %.2f%%",
                visitor.getPositiveMessages(),
                visitor.getTotalMessages(),
                visitor.getPercentage()
        );
        showInfo("Positive Percentage", message);
    }

    // Assignment 3 button: verify duplicate IDs and IDs with spaces.
    private void validateIds() {
        showInfo("ID Verification", system.verifyAllIds());
    }

    // Show the user whose news feed was updated most recently.
    private void showLastUpdatedUser() {
        User user = system.findLastUpdatedUser();

        if (user == null) {
            showInfo("Last Updated User", "No user has posted or received a tweet yet.");
            return;
        }

        showInfo("Last Updated User",
                "Last updated user ID: " + user.getId()
                + "\nLast update time: " + formatTime(user.getLastUpdateTime()));
    }

    // Rebuilds the Swing JTree from the actual model data.
    private void refreshTree() {
        DefaultMutableTreeNode rootNode = createTreeNode(system.getRoot());
        treeModel.setRoot(rootNode);
        treeModel.reload();
        expandAllRows();

        // Keep Root selected after the tree refreshes so its creation time is visible.
        if (tree.getSelectionPath() == null && tree.getRowCount() > 0) {
            tree.setSelectionRow(0);
        }
        updateSelectedItemInfo();
    }

    // Recursively creates Swing tree nodes from UserGroup/User objects.
    private DefaultMutableTreeNode createTreeNode(TreeComponent component) {
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(component, component instanceof UserGroup);

        if (component instanceof UserGroup) {
            UserGroup group = (UserGroup) component;
            for (TreeComponent child : group.getChildren()) {
                node.add(createTreeNode(child));
            }
        }

        return node;
    }

    // Keeps the full tree open so users/groups are easy to see after adding something.
    private void expandAllRows() {
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    /*
     * Custom tree renderer.
     * This is why groups show a folder icon and users show a person icon.
     */
    private static class MiniTwitterTreeCellRenderer extends DefaultTreeCellRenderer {
        private final Icon groupIcon = new GroupIcon();
        private final Icon userIcon = new UserIcon();

        public MiniTwitterTreeCellRenderer() {
            // Make the selected tree row match the pastel green Open User View button.
            setTextSelectionColor(TEXT);
            setTextNonSelectionColor(TEXT);
            setBackgroundSelectionColor(TREE_SELECTION);
            // Same color as the background so there is no weird outline box around the text.
            setBorderSelectionColor(TREE_SELECTION);
        }

        @Override
        public Component getTreeCellRendererComponent(
                JTree tree,
                Object value,
                boolean selected,
                boolean expanded,
                boolean leaf,
                int row,
                boolean hasFocus) {

            Component component = super.getTreeCellRendererComponent(
                    tree, value, selected, expanded, leaf, row, hasFocus);

            setFont(new Font("SansSerif", Font.PLAIN, 13));

            // Force the renderer itself to use pastel green too, instead of the dark blue default.
            setOpaque(true);
            if (selected) {
                setBackground(TREE_SELECTION);
                setForeground(TEXT);
                setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
            } else {
                setBackground(TREE_BACKGROUND);
                setForeground(TEXT);
                setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
            }

            if (value instanceof DefaultMutableTreeNode) {
                DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;
                Object userObject = node.getUserObject();

                if (userObject instanceof UserGroup) {
                    setIcon(groupIcon);
                } else if (userObject instanceof User) {
                    setIcon(userIcon);
                }
            }

            return component;
        }
    }

    // Small custom folder icon for groups.
    private static class GroupIcon implements Icon {
        private static final int SIZE = 16;

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw the folder tab and body.
            g2.setColor(new Color(255, 223, 153));
            g2.fillRoundRect(x + 1, y + 3, 7, 4, 2, 2);
            g2.setColor(new Color(255, 203, 128));
            g2.fillRoundRect(x + 1, y + 6, 14, 9, 2, 2);
            g2.setColor(new Color(208, 160, 90));
            g2.drawRoundRect(x + 1, y + 6, 14, 9, 2, 2);
            g2.dispose();
        }
    }

    // Small custom person icon for users.
    private static class UserIcon implements Icon {
        private static final int SIZE = 16;

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw a head and body shape.
            g2.setColor(new Color(151, 199, 235));
            g2.fillOval(x + 5, y + 2, 6, 6);
            g2.fillRoundRect(x + 3, y + 9, 10, 6, 6, 6);
            g2.setColor(new Color(93, 150, 205));
            g2.drawOval(x + 5, y + 2, 6, 6);
            g2.drawRoundRect(x + 3, y + 9, 10, 6, 6, 6);
            g2.dispose();
        }
    }
}
