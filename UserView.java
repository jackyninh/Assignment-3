import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;

/*
 * UserView is the separate window for one specific user.
 * A user can follow another user and post tweets from this window.
 */
public class UserView extends JFrame implements UserDataListener {
    // Same pastel color palette as the admin panel.
    private static final Color BACKGROUND = new Color(255, 247, 250);      // soft pink
    private static final Color CARD = new Color(246, 241, 255);            // lavender
    private static final Color LIST_BACKGROUND = new Color(250, 253, 255); // icy blue
    private static final Color BUTTON = new Color(218, 238, 255);          // pastel blue
    private static final Color BUTTON_ALT = new Color(226, 246, 232);      // pastel green
    private static final Color BORDER = new Color(199, 194, 232);          // muted purple
    private static final Color TEXT = new Color(62, 57, 77);

    private final MiniTwitterSystem system;
    private final User user;

    private JTextField followUserField;
    private JTextField tweetField;
    private DefaultListModel<String> followingModel;
    private DefaultListModel<String> followersModel;
    private DefaultListModel<String> newsFeedModel;
    private JLabel creationTimeLabel;
    private JLabel lastUpdateTimeLabel;

    public UserView(User user) {
        super("User View - " + user.getId());
        this.system = MiniTwitterSystem.getInstance();
        this.user = user;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(560, 480));
        setLocationByPlatform(true);

        buildInterface();
        refreshLists();

        /*
         * Register this window as a listener for the user.
         * This lets the GUI refresh when this user follows someone or receives a tweet.
         */
        user.addDataListener(this);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                // Remove the listener when the window closes so old windows do not keep getting updates.
                user.removeDataListener(UserView.this);
            }
        });

        pack();
    }

    // Builds the follow section, following list, tweet box, and news feed list.
    private void buildInterface() {
        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout(12, 12));

        JLabel titleLabel = new JLabel("User View: " + user.getId(), SwingConstants.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(235, 224, 255));
        titleLabel.setForeground(TEXT);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titleLabel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(CARD);
        contentPanel.setBorder(createCardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        creationTimeLabel = createLabel("Creation Time: " + formatTime(user.getCreationTime()));
        lastUpdateTimeLabel = createLabel("Last Update Time: " + formatTime(user.getLastUpdateTime()));

        JPanel timePanel = new JPanel(new GridLayout(2, 1, 0, 4));
        timePanel.setOpaque(false);
        timePanel.add(creationTimeLabel);
        timePanel.add(lastUpdateTimeLabel);

        followUserField = createTextField();
        // The Follow User button uses the same pastel blue as the other regular buttons.
        JButton followButton = createButton("Follow User", BUTTON);
        followButton.addActionListener(e -> followUser());

        followingModel = new DefaultListModel<String>();
        JList<String> followingList = createList(followingModel);
        JScrollPane followingScrollPane = createScrollPane(followingList, new Dimension(240, 120));

        followersModel = new DefaultListModel<String>();
        JList<String> followersList = createList(followersModel);
        JScrollPane followersScrollPane = createScrollPane(followersList, new Dimension(240, 120));

        JPanel followListsPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        followListsPanel.setOpaque(false);
        followListsPanel.add(createListSection("Following", followingScrollPane));
        followListsPanel.add(createListSection("Followers", followersScrollPane));

        tweetField = createTextField();
        JButton postTweetButton = createButton("Post Tweet", BUTTON);
        postTweetButton.addActionListener(e -> postTweet());

        newsFeedModel = new DefaultListModel<String>();
        JList<String> newsFeedList = createList(newsFeedModel);
        JScrollPane newsFeedScrollPane = createScrollPane(newsFeedList, new Dimension(500, 175));

        // Row 0: time values for this user.
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        contentPanel.add(timePanel, gbc);

        // Row 1: enter the ID of the user to follow.
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        contentPanel.add(createLabel("User ID:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        contentPanel.add(followUserField, gbc);

        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        contentPanel.add(followButton, gbc);

        // Row 2: shows both relationships for the current user.
        // Following = users this person follows. Followers = users following this person.
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 0.35;
        contentPanel.add(followListsPanel, gbc);

        // Row 3: post a new tweet.
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0.0;
        contentPanel.add(createLabel("Tweet Message:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        contentPanel.add(tweetField, gbc);

        gbc.gridx = 2;
        gbc.gridy = 3;
        gbc.weightx = 0.0;
        contentPanel.add(postTweetButton, gbc);

        // Row 4 and 5: news feed list.
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        contentPanel.add(createSectionLabel("News Feed"), gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 0.6;
        contentPanel.add(newsFeedScrollPane, gbc);

        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.setBackground(BACKGROUND);
        outerPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        outerPanel.add(contentPanel, BorderLayout.CENTER);
        add(outerPanel, BorderLayout.CENTER);
    }

    // Formats the long timestamp into something readable while still showing the raw value.
    private String formatTime(long time) {
        if (time <= 0) {
            return "Never";
        }
        SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy h:mm:ss a");
        return time + " (" + formatter.format(new Date(time)) + ")";
    }

    // Helper method so labels are styled consistently.
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        return label;
    }

    // Section labels are slightly larger than normal labels.
    private JLabel createSectionLabel(String text) {
        JLabel label = createLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        return label;
    }

    // Creates a small card with a title and list inside it.
    // This keeps the following and followers lists lined up nicely.
    private JPanel createListSection(String title, JScrollPane scrollPane) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        panel.add(createSectionLabel(title), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    // Helper method for creating matching text fields.
    private JTextField createTextField() {
        JTextField field = new JTextField(24);
        field.setPreferredSize(new Dimension(240, 30));
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return field;
    }

    // Helper method for creating matching pastel buttons.
    private JButton createButton(String text, Color background) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                /*This custom painting keeps the Follow User and Post Tweet buttons pastel blue on every computer and lets them change color slightly when the user hovers over or clicks them.*/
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

        // BasicButtonUI keeps the button style consistent instead of using Windows defaults.
        button.setUI(new BasicButtonUI());
        button.setContentAreaFilled(false);
        button.setBorderPainted(true);
        button.setRolloverEnabled(true); // needed so isRollover() works for hover color

        button.setPreferredSize(new Dimension(135, 30));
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

    // Creates a list for either following users or news feed messages.
    private JList<String> createList(DefaultListModel<String> model) {
        JList<String> list = new JList<String>(model);
        list.setBackground(LIST_BACKGROUND);
        list.setForeground(TEXT);
        list.setFont(new Font("SansSerif", Font.PLAIN, 13));
        list.setFixedCellHeight(24);
        return list;
    }

    // Wraps a JList inside a scroll pane so longer lists can scroll.
    private JScrollPane createScrollPane(JList<String> list, Dimension size) {
        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setPreferredSize(size);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        scrollPane.getViewport().setBackground(LIST_BACKGROUND);
        return scrollPane;
    }

    private Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );
    }

    // Follows the user ID typed into the text field.
    private void followUser() {
        String targetId = followUserField.getText().trim();
        if (targetId.isEmpty()) {
            showError("Please enter a user ID to follow.");
            return;
        }

        User targetUser = system.getUser(targetId);
        if (targetUser == null) {
            showError("User '" + targetId + "' does not exist.");
            return;
        }

        if (targetUser == user) {
            showError("A user cannot follow themselves.");
            return;
        }

        boolean followed = user.follow(targetUser);
        if (!followed) {
            showError("You are already following '" + targetId + "'.");
            return;
        }

        followUserField.setText("");
        refreshLists();
    }

    // Posts the tweet typed into the tweet field.
    private void postTweet() {
        String message = tweetField.getText().trim();
        if (message.isEmpty()) {
            showError("Please enter a tweet message.");
            return;
        }

        user.postTweet(message);
        tweetField.setText("");
        refreshLists();
    }

    // Refreshes all lists and time labels from the actual User object.
    private void refreshLists() {
        creationTimeLabel.setText("Creation Time: " + formatTime(user.getCreationTime()));
        lastUpdateTimeLabel.setText("Last Update Time: " + formatTime(user.getLastUpdateTime()));

        followingModel.clear();
        for (User followedUser : user.getFollowing()) {
            followingModel.addElement(followedUser.getId());
        }

        followersModel.clear();
        for (User followerUser : user.getFollowers()) {
            followersModel.addElement(followerUser.getId());
        }

        newsFeedModel.clear();
        for (Tweet tweet : user.getNewsFeed()) {
            newsFeedModel.addElement(tweet.toFeedString());
        }
    }

    @Override
    public void userDataChanged(User changedUser) {
        /*
         * Updates to Swing components should happen on the Event Dispatch Thread.
         * invokeLater makes sure the list refresh happens safely.
         */
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                refreshLists();
            }
        });
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
