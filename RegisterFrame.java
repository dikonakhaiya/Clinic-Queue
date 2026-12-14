package ui;
import service.UserManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.sql.SQLException;
public class RegisterFrame extends JFrame {
   private static final long serialVersionUID = 1L;
   // BSU Red Spartan Palette (Matches updated LoginFrame)
   private static final Color BG_BLUSH          = new Color(253, 244, 243); // #FDF4F3
   private static final Color WAVE_MAUVE_DARK   = new Color(166, 113, 113); // #A67171
   private static final Color WAVE_MAUVE_LIGHT  = new Color(185, 134, 134); // #B98686
   private static final Color WAVE_LINE_PINK    = new Color(216, 122, 128); // #D87A80
   private static final Color CARD_GLASS_PINK   = new Color(249, 212, 210, 218);
   private static final Color BSU_CRIMSON       = new Color(192, 33, 42);   // #C0212A
   private static final Color BSU_CRIMSON_HOVER = new Color(162, 22, 30);   // #A2161E
   private static final Color BSU_SUBTITLE_RED  = new Color(138, 34, 38);   // #8A2226
   private static final Color POPUP_CORAL_RED   = new Color(227, 66, 74);   // #E3424A
   private static final Color POPUP_INNER_WHITE = new Color(253, 247, 247); // #FDF7F7
   private static final Color POPUP_OK_BLUSH    = new Color(250, 218, 218); // #FADADA
   private static final Color TEXT_DARK         = new Color(45, 45, 50);
   private static final Color TEXT_MUTED        = new Color(85, 80, 82);
   private static final Color INPUT_BORDER      = new Color(230, 206, 206);
   private static final Color PLACEHOLDER_GRAY  = new Color(165, 165, 170);
   private final LoginFrame parentLogin;
   private final UserManager userManager = new UserManager();
   private final JTextField txtFullName = new JTextField();
   private final JTextField txtSrCode = new JTextField();
   private final JTextField txtUsername = new JTextField();
   private final JPasswordField txtPassword = new JPasswordField();
   private final JPasswordField txtConfirmPassword = new JPasswordField();
   public RegisterFrame() {
       this(null);
   }
   public RegisterFrame(LoginFrame parentLogin) {
       this.parentLogin = parentLogin;
       setTitle("ClinicQueue - Student Sign-up");
       setSize(960, 620);
       setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
       setLocationRelativeTo(null);
       setResizable(false);
       setIconImage(createWindowIcon());
       JPanel background = new JPanel() {
           @Override
           protected void paintComponent(Graphics g) {
               super.paintComponent(g);
               paintBsuBackdrop((Graphics2D) g, getWidth(), getHeight());
           }
       };
       background.setLayout(new GridBagLayout());
       JPanel wrapper = new JPanel();
       wrapper.setOpaque(false);
       wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
       // 1. Logo Header
       JPanel logoPanel = buildLogoHeader();
       logoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
       wrapper.add(logoPanel);
       wrapper.add(Box.createVerticalStrut(14));
       // 2. Translucent Blush Glass Sign-Up Card
       JPanel glassCard = new JPanel() {
           @Override
           protected void paintComponent(Graphics g) {
               Graphics2D g2 = (Graphics2D) g.create();
               g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                       RenderingHints.VALUE_ANTIALIAS_ON);
               g2.setColor(CARD_GLASS_PINK);
               g2.fillRoundRect(0, 0, getWidth(), getHeight(), 34, 34);
               g2.dispose();
               super.paintComponent(g);
           }
       };
       glassCard.setOpaque(false);
       glassCard.setLayout(new BoxLayout(glassCard, BoxLayout.Y_AXIS));
       glassCard.setBorder(new EmptyBorder(22, 42, 20, 42));
       glassCard.setPreferredSize(new Dimension(760, 340));
       glassCard.setMaximumSize(new Dimension(760, 340));
       glassCard.setAlignmentX(Component.CENTER_ALIGNMENT);
       // Row 1: Full Name (wider) + SR-CODE
       JPanel row1 = new JPanel(new GridBagLayout());
       row1.setOpaque(false);
       row1.setMaximumSize(new Dimension(676, 76));
       GridBagConstraints gbc = new GridBagConstraints();
       gbc.gridy = 0;
       gbc.fill = GridBagConstraints.HORIZONTAL;
       gbc.insets = new Insets(0, 0, 0, 14);
       gbc.weightx = 0.68;
       gbc.gridx = 0;
       row1.add(createLabeledPill("Full Name", txtFullName, "LastName, FirstName MI."), gbc);
       gbc.insets = new Insets(0, 0, 0, 0);
       gbc.weightx = 0.32;
       gbc.gridx = 1;
       row1.add(createLabeledPill("SR-CODE", txtSrCode, "e.g.,25-00000"), gbc);
       // Row 2: User Name + Password + Confirm Password
       JPanel row2 = new JPanel(new GridLayout(1, 3, 14, 0));
       row2.setOpaque(false);
       row2.setMaximumSize(new Dimension(676, 76));
       row2.add(createLabeledPill("User Name", txtUsername, "User Name"));
       row2.add(createLabeledPill("Password", txtPassword, "pass123"));
       row2.add(createLabeledPill("Confirm Password", txtConfirmPassword, "pass123"));
       // Crimson Pill Sign-up Button
       JButton btnSignUp = new JButton("Sign-up") {
           @Override
           protected void paintComponent(Graphics g) {
               Graphics2D g2 = (Graphics2D) g.create();
               g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                       RenderingHints.VALUE_ANTIALIAS_ON);
               g2.setColor(getModel().isRollover() ? BSU_CRIMSON_HOVER : BSU_CRIMSON);
               g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
               g2.dispose();
               super.paintComponent(g);
           }
       };
       btnSignUp.setFont(new Font("Segoe UI", Font.BOLD, 21));
       btnSignUp.setForeground(Color.WHITE);
       btnSignUp.setContentAreaFilled(false);
       btnSignUp.setBorderPainted(false);
       btnSignUp.setFocusPainted(false);
       btnSignUp.setCursor(new Cursor(Cursor.HAND_CURSOR));
       btnSignUp.setPreferredSize(new Dimension(235, 46));
       btnSignUp.setMaximumSize(new Dimension(235, 46));
       btnSignUp.setAlignmentX(Component.CENTER_ALIGNMENT);
       btnSignUp.addActionListener(e -> handleSignUp());
       // Bottom "Already have an account? Back to login"
       JPanel loginRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
       loginRow.setOpaque(false);
       loginRow.setAlignmentX(Component.CENTER_ALIGNMENT);
       JLabel lblAlready = new JLabel("Already have an account?");
       lblAlready.setFont(new Font("Segoe UI", Font.PLAIN, 14));
       lblAlready.setForeground(TEXT_DARK);
       JLabel lblBack = new JLabel("<html><u>Back to login</u></html>");
       lblBack.setFont(new Font("Segoe UI", Font.BOLD, 14));
       lblBack.setForeground(TEXT_DARK);
       lblBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
       lblBack.addMouseListener(new MouseAdapter() {
           @Override
           public void mouseClicked(MouseEvent e) {
               returnToLogin();
           }
       });
       loginRow.add(lblAlready);
       loginRow.add(lblBack);
       glassCard.add(row1);
       glassCard.add(Box.createVerticalStrut(14));
       glassCard.add(row2);
       glassCard.add(Box.createVerticalStrut(20));
       glassCard.add(btnSignUp);
       glassCard.add(Box.createVerticalStrut(22)); // Positioned neatly near the bottom of the card
       glassCard.add(loginRow);
       wrapper.add(glassCard);
       background.add(wrapper);
       setContentPane(background);
       getRootPane().setDefaultButton(btnSignUp);
   }
   private JPanel buildLogoHeader() {
       JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
       header.setOpaque(false);
       JComponent crossHeartIcon = new JComponent() {
           @Override
           public Dimension getPreferredSize() {
               return new Dimension(78, 86);
           }
           @Override
           protected void paintComponent(Graphics g) {
               Graphics2D g2 = (Graphics2D) g.create();
               g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                       RenderingHints.VALUE_ANTIALIAS_ON);
               g2.setColor(Color.BLACK);
               g2.setStroke(new BasicStroke(5.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
               Path2D cross = new Path2D.Double();
               cross.moveTo(46, 17);
               cross.lineTo(46, 15);
               cross.quadTo(46, 7, 38, 7);
               cross.lineTo(30, 7);
               cross.quadTo(22, 7, 22, 15);
               cross.lineTo(22, 27);
               cross.lineTo(10, 27);
               cross.quadTo(3, 27, 3, 35);
               cross.lineTo(3, 45);
               cross.quadTo(3, 53, 10, 53);
               cross.lineTo(22, 53);
               cross.lineTo(22, 67);
               cross.quadTo(22, 75, 30, 75);
               cross.lineTo(38, 75);
               cross.quadTo(46, 75, 46, 67);
               cross.lineTo(46, 53);
               cross.lineTo(60, 53);
               cross.quadTo(68, 53, 68, 45);
               cross.lineTo(68, 42);
               g2.draw(cross);
               g2.setStroke(new BasicStroke(4.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
               Path2D heart = new Path2D.Double();
               double hx = 58, hy = 25;
               heart.moveTo(hx, hy + 14);
               heart.curveTo(hx - 16, hy + 3, hx - 16, hy - 10, hx - 6, hy - 10);
               heart.curveTo(hx - 2, hy - 10, hx, hy - 6, hx, hy - 4);
               heart.curveTo(hx, hy - 6, hx + 2, hy - 10, hx + 6, hy - 10);
               heart.curveTo(hx + 16, hy - 10, hx + 16, hy + 3, hx, hy + 14);
               g2.draw(heart);
               g2.dispose();
           }
       };
       JPanel titleStack = new JPanel();
       titleStack.setOpaque(false);
       titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
       JLabel lblBrand = new JLabel(
               "<html><span style='color:#000000;'>Clinic</span><span style='color:#660C10;'>Queue</span></html>"
       );
       lblBrand.setFont(new Font("Arial Black", Font.BOLD, 50));
       lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);
       JLabel lblSub = new JLabel("BSU Clinic and Monitoring System");
       lblSub.setFont(new Font("Segoe UI", Font.BOLD, 19));
       lblSub.setForeground(BSU_SUBTITLE_RED);
       lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
       JLabel lblCampus = new JLabel("LIPA CAMPUS");
       lblCampus.setFont(new Font("Segoe UI", Font.BOLD, 13));
       lblCampus.setForeground(TEXT_MUTED);
       lblCampus.setAlignmentX(Component.CENTER_ALIGNMENT);
       titleStack.add(lblBrand);
       titleStack.add(Box.createVerticalStrut(-8)); // Matches LoginFrame tight spacing
       titleStack.add(lblSub);
       titleStack.add(Box.createVerticalStrut(2));
       titleStack.add(lblCampus);
       header.add(crossHeartIcon);
       header.add(titleStack);
       return header;
   }
   private JPanel createLabeledPill(String labelText, JTextField field, String placeholder) {
       JPanel group = new JPanel();
       group.setOpaque(false);
       group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
       JLabel lbl = new JLabel(" " + labelText);
       lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
       lbl.setForeground(TEXT_DARK);
       lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
       JPanel pill = new JPanel(new BorderLayout()) {
           @Override
           protected void paintComponent(Graphics g) {
               Graphics2D g2 = (Graphics2D) g.create();
               g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                       RenderingHints.VALUE_ANTIALIAS_ON);
               int h = getHeight();
               g2.setColor(Color.WHITE);
               g2.fillRoundRect(0, 0, getWidth() - 1, h - 1, h, h);
               g2.setColor(INPUT_BORDER);
               g2.setStroke(new BasicStroke(2.0f));
               g2.drawRoundRect(0, 0, getWidth() - 1, h - 1, h, h);
               g2.dispose();
           }
       };
       pill.setOpaque(false);
       pill.setPreferredSize(new Dimension(200, 44));
       pill.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
       pill.setAlignmentX(Component.LEFT_ALIGNMENT);
       field.setOpaque(false);
       field.setBorder(new EmptyBorder(6, 18, 6, 14));
       field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
       addPlaceholder(field, placeholder);
       pill.add(field, BorderLayout.CENTER);
       group.add(lbl);
       group.add(Box.createVerticalStrut(5));
       group.add(pill);
       return group;
   }
   private void addPlaceholder(JTextField field, String placeholder) {
       char echo = (field instanceof JPasswordField) ? '\u2022' : 0;
       field.setText(placeholder);
       field.setForeground(PLACEHOLDER_GRAY);
       if (field instanceof JPasswordField) {
           ((JPasswordField) field).setEchoChar((char) 0);
       }
       field.addFocusListener(new FocusAdapter() {
           @Override
           public void focusGained(FocusEvent e) {
               if (field.getText().equals(placeholder) &&
                       field.getForeground().equals(PLACEHOLDER_GRAY)) {
                   field.setText("");
                   field.setForeground(TEXT_DARK);
                   if (field instanceof JPasswordField) {
                       ((JPasswordField) field).setEchoChar(echo);
                       field.setFont(new Font("Segoe UI", Font.BOLD, 18));
                   }
               }
           }
           @Override
           public void focusLost(FocusEvent e) {
               if (field.getText().isEmpty()) {
                   field.setText(placeholder);
                   field.setForeground(PLACEHOLDER_GRAY);
                   field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                   if (field instanceof JPasswordField) {
                       ((JPasswordField) field).setEchoChar((char) 0);
                   }
               }
           }
       });
   }
   private String getFieldValue(JTextField field) {
       return field.getForeground().equals(PLACEHOLDER_GRAY) ? "" : field.getText().trim();
   }
   private void paintBsuBackdrop(Graphics2D g2, int w, int h) {
       g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
               RenderingHints.VALUE_ANTIALIAS_ON);
       g2.setColor(BG_BLUSH);
       g2.fillRect(0, 0, w, h);
       Path2D lightWave = new Path2D.Double();
       lightWave.moveTo(0, h * 0.62);
       lightWave.curveTo(w * 0.30, h * 0.72, w * 0.68, h * 0.60, w, h * 0.32);
       lightWave.lineTo(w, h);
       lightWave.lineTo(0, h);
       lightWave.closePath();
       g2.setColor(WAVE_MAUVE_LIGHT);
       g2.fill(lightWave);
       Path2D darkWave = new Path2D.Double();
       darkWave.moveTo(0, h * 0.58);
       darkWave.curveTo(w * 0.28, h * 0.78, w * 0.65, h * 0.85, w, h * 0.55);
       darkWave.lineTo(w, h);
       darkWave.lineTo(0, h);
       darkWave.closePath();
       g2.setColor(WAVE_MAUVE_DARK);
       g2.fill(darkWave);
       g2.setColor(WAVE_LINE_PINK);
       g2.setStroke(new BasicStroke(1.2f));
       for (int i = 0; i < 16; i++) {
           double offset = i * 9.0;
           Path2D contour = new Path2D.Double();
           contour.moveTo(-20, h * 0.34 + offset);
           contour.curveTo(
                   w * 0.26, h * 0.30 + offset * 1.15,
                   w * 0.55, h * 0.96 - offset * 0.35,
                   w + 20, h * 0.72 - offset * 0.45
           );
           g2.draw(contour);
       }
   }
   // =========================================================================
   // CUSTOM BSU THEMED "Message!" POPUP DIALOG (Centered Message + Vector X)
   // =========================================================================
   private void showStyledMessage(String htmlMessage) {
       JDialog dialog = new JDialog(this, "Message!", true);
       dialog.setUndecorated(true);
       dialog.setBackground(new Color(0, 0, 0, 0));
       JPanel root = new JPanel(new BorderLayout(0, 10)) {
           @Override
           protected void paintComponent(Graphics g) {
               Graphics2D g2 = (Graphics2D) g.create();
               g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                       RenderingHints.VALUE_ANTIALIAS_ON);
               int w = getWidth();
               int h = getHeight();
               g2.setColor(POPUP_CORAL_RED);
               g2.fillRoundRect(2, 2, w - 5, h - 5, 36, 36);
               float[] dash = {6f, 4f};
               g2.setColor(Color.BLACK);
               g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                       10f, dash, 0f));
               g2.drawRoundRect(2, 2, w - 5, h - 5, 36, 36);
               g2.dispose();
           }
       };
       root.setOpaque(false);
       root.setBorder(new EmptyBorder(10, 18, 16, 18));
       root.setPreferredSize(new Dimension(420, 200));
       JPanel header = new JPanel(new BorderLayout());
       header.setOpaque(false);
       JLabel spacerLeft = new JLabel(" ");
       spacerLeft.setPreferredSize(new Dimension(24, 24));
       JLabel lblTitle = new JLabel("Message!", SwingConstants.CENTER);
       lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
       lblTitle.setForeground(Color.WHITE);
       JButton btnClose = createPopupCloseButton(dialog);
       header.add(spacerLeft, BorderLayout.WEST);
       header.add(lblTitle, BorderLayout.CENTER);
       header.add(btnClose, BorderLayout.EAST);
       // BorderLayout + SwingConstants.CENTER centers the HTML text dead-on horizontally & vertically
       JPanel messageCard = new JPanel(new BorderLayout()) {
           @Override
           protected void paintComponent(Graphics g) {
               Graphics2D g2 = (Graphics2D) g.create();
               g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                       RenderingHints.VALUE_ANTIALIAS_ON);
               g2.setColor(POPUP_INNER_WHITE);
               g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
               g2.dispose();
           }
       };
       messageCard.setOpaque(false);
       messageCard.setBorder(new EmptyBorder(12, 20, 12, 20));
       JLabel lblMsg = new JLabel(
               "<html><center>" + htmlMessage + "</center></html>",
               SwingConstants.CENTER
       );
       lblMsg.setFont(new Font("Segoe UI", Font.BOLD, 16));
       lblMsg.setForeground(BSU_CRIMSON);
       lblMsg.setHorizontalAlignment(SwingConstants.CENTER);
       lblMsg.setVerticalAlignment(SwingConstants.CENTER);
       messageCard.add(lblMsg, BorderLayout.CENTER);
       JButton btnOk = new JButton("OK") {
           @Override
           protected void paintComponent(Graphics g) {
               Graphics2D g2 = (Graphics2D) g.create();
               g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                       RenderingHints.VALUE_ANTIALIAS_ON);
               int w = getWidth();
               int h = getHeight();
               g2.setColor(getModel().isRollover() ? new Color(245, 195, 195) : POPUP_OK_BLUSH);
               g2.fillRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
               g2.setColor(Color.BLACK);
               g2.setStroke(new BasicStroke(1.3f));
               g2.drawRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
               g2.dispose();
               super.paintComponent(g);
           }
       };
       btnOk.setFont(new Font("Segoe UI", Font.BOLD, 16));
       btnOk.setForeground(TEXT_DARK);
       btnOk.setContentAreaFilled(false);
       btnOk.setBorderPainted(false);
       btnOk.setFocusPainted(false);
       btnOk.setCursor(new Cursor(Cursor.HAND_CURSOR));
       btnOk.setPreferredSize(new Dimension(380, 34));
       btnOk.addActionListener(e -> dialog.dispose());
       root.add(header, BorderLayout.NORTH);
       root.add(messageCard, BorderLayout.CENTER);
       root.add(btnOk, BorderLayout.SOUTH);
       dialog.setContentPane(root);
       dialog.getRootPane().setDefaultButton(btnOk);
       dialog.pack();
       dialog.setLocationRelativeTo(this);
       dialog.setVisible(true);
   }
   private JButton createPopupCloseButton(JDialog dialog) {
       JButton btnClose = new JButton(new Icon() {
           public int getIconWidth() { return 16; }
           public int getIconHeight() { return 16; }
           public void paintIcon(Component c, Graphics g, int x, int y) {
               Graphics2D g2 = (Graphics2D) g.create();
               g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                       RenderingHints.VALUE_ANTIALIAS_ON);
               g2.setColor(Color.BLACK);
               g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
               g2.drawLine(x + 3, y + 3, x + 13, y + 13);
               g2.drawLine(x + 13, y + 3, x + 3, y + 13);
               g2.dispose();
           }
       });
       btnClose.setContentAreaFilled(false);
       btnClose.setBorderPainted(false);
       btnClose.setFocusPainted(false);
       btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
       btnClose.setPreferredSize(new Dimension(24, 24));
       btnClose.addActionListener(e -> dialog.dispose());
       return btnClose;
   }
   private void handleSignUp() {
       String fullName = getFieldValue(txtFullName);
       String srCode = getFieldValue(txtSrCode);
       String username = getFieldValue(txtUsername);
       String password = txtPassword.getForeground().equals(PLACEHOLDER_GRAY) ? "" : new String(txtPassword.getPassword()).trim();
       String confirm = txtConfirmPassword.getForeground().equals(PLACEHOLDER_GRAY) ? "" : new String(txtConfirmPassword.getPassword()).trim();
       if (fullName.isEmpty() || srCode.isEmpty() || username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
           showStyledMessage("Please fill out<br>all fields.");
           return;
       }
       if (!userManager.isValidSrCode(srCode)) {
           showStyledMessage("Invalid SR-Code format.<br>Use XX-XXXXX (e.g., 25-00000).");
           return;
       }
       if (!password.equals(confirm)) {
           showStyledMessage("Passwords do not<br>match.");
           return;
       }
       try {
           boolean created = userManager.registerStudent(fullName, srCode, username, password);
           if (!created) {
               showStyledMessage("Username or SR-Code<br>is already registered.");
               return;
           }
           showStyledMessage("Account Created Successfully!<br>you can now Log-in");
           returnToLogin();
       } catch (SQLException ex) {
           showStyledMessage("Registration error:<br>" + ex.getMessage());
       }
   }
   private void returnToLogin() {
       dispose();
       if (parentLogin != null) {
           parentLogin.setVisible(true);
       } else {
           new LoginFrame().setVisible(true);
       }
   }
   private Image createWindowIcon() {
       BufferedImage img = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
       Graphics2D g2 = img.createGraphics();
       g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
               RenderingHints.VALUE_ANTIALIAS_ON);
       g2.setColor(BSU_CRIMSON);
       g2.fillOval(1, 1, 22, 22);
       g2.setColor(Color.WHITE);
       g2.fillRect(10, 5, 4, 14);
       g2.fillRect(5, 10, 14, 4);
       g2.dispose();
       return img;
   }
}

