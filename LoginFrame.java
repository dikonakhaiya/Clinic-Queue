package ui;
import model.*;
import service.UserManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.sql.SQLException;
public class LoginFrame extends JFrame {
   private static final long serialVersionUID = 1L;
   // BSU Red Spartan Palette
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
   private final JTextField txtUsername = new JTextField();
   private final JPasswordField txtPassword = new JPasswordField();
   private final UserManager userManager = new UserManager();
   private boolean passwordVisible = false;
   public LoginFrame() {
       setTitle("ClinicQueue - BSU Lipa Campus");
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
       // 2. Translucent Blush Glass Card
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
       glassCard.setBorder(new EmptyBorder(20, 46, 20, 46));
       glassCard.setPreferredSize(new Dimension(760, 340));
       glassCard.setMaximumSize(new Dimension(760, 340));
       glassCard.setAlignmentX(Component.CENTER_ALIGNMENT);
       // Centered Username Label + White Pill Input
       JLabel lblUser = new JLabel("Username");
       lblUser.setFont(new Font("Segoe UI", Font.BOLD, 16));
       lblUser.setForeground(TEXT_DARK);
       lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);
       JPanel userPill = buildPillInput(txtUsername, "User Name", false);
       userPill.setAlignmentX(Component.CENTER_ALIGNMENT);
       // Centered Password Label + White Pill Input with Eye Toggle
       JLabel lblPass = new JLabel("Password");
       lblPass.setFont(new Font("Segoe UI", Font.BOLD, 16));
       lblPass.setForeground(TEXT_DARK);
       lblPass.setAlignmentX(Component.CENTER_ALIGNMENT);
       JPanel passPill = buildPillInput(txtPassword, "", true);
       passPill.setAlignmentX(Component.CENTER_ALIGNMENT);
       // Crimson Pill Login Button
       JButton btnLogin = new JButton("Login") {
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
       btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 21));
       btnLogin.setForeground(Color.WHITE);
       btnLogin.setContentAreaFilled(false);
       btnLogin.setBorderPainted(false);
       btnLogin.setFocusPainted(false);
       btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
       btnLogin.setPreferredSize(new Dimension(235, 46));
       btnLogin.setMaximumSize(new Dimension(235, 46));
       btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
       btnLogin.addActionListener(e -> handleLogin());
       // "New here? Create an account" link
       JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
       registerRow.setOpaque(false);
       registerRow.setAlignmentX(Component.CENTER_ALIGNMENT);
       JLabel lblNewHere = new JLabel("New here?");
       lblNewHere.setFont(new Font("Segoe UI", Font.PLAIN, 14));
       lblNewHere.setForeground(TEXT_DARK);
       JLabel lblCreate = new JLabel("<html><u>Create an account</u></html>");
       lblCreate.setFont(new Font("Segoe UI", Font.BOLD, 14));
       lblCreate.setForeground(TEXT_DARK);
       lblCreate.setCursor(new Cursor(Cursor.HAND_CURSOR));
       lblCreate.addMouseListener(new MouseAdapter() {
           @Override
           public void mouseClicked(MouseEvent e) {
               setVisible(false);
               new RegisterFrame(LoginFrame.this).setVisible(true);
           }
       });
       registerRow.add(lblNewHere);
       registerRow.add(lblCreate);
       // Thin horizontal divider line
       JPanel divider = new JPanel() {
           @Override
           protected void paintComponent(Graphics g) {
               super.paintComponent(g);
               g.setColor(new Color(218, 152, 154));
               g.drawLine(25, 0, getWidth() - 25, 0);
           }
       };
       divider.setOpaque(false);
       divider.setPreferredSize(new Dimension(660, 2));
       divider.setMaximumSize(new Dimension(660, 2));
       divider.setAlignmentX(Component.CENTER_ALIGNMENT);
       // Clinic Operating Hours Note
       JLabel lblNote = new JLabel(
               "<html><div style='text-align:center;'>" +
               "Note: The university clinic is open Monday to Thursday, 8:00 AM to 5:00 PM.<br>" +
               "While the dentist is only available on Tuesday and Thursday." +
               "</div></html>",
               SwingConstants.CENTER
       );
       lblNote.setFont(new Font("Segoe UI", Font.PLAIN, 13));
       lblNote.setForeground(TEXT_DARK);
       lblNote.setAlignmentX(Component.CENTER_ALIGNMENT);
       glassCard.add(lblUser);
       glassCard.add(Box.createVerticalStrut(6));
       glassCard.add(userPill);
       glassCard.add(Box.createVerticalStrut(12));
       glassCard.add(lblPass);
       glassCard.add(Box.createVerticalStrut(6));
       glassCard.add(passPill);
       glassCard.add(Box.createVerticalStrut(16));
       glassCard.add(btnLogin);
       glassCard.add(Box.createVerticalStrut(10));
       glassCard.add(registerRow);
       glassCard.add(Box.createVerticalStrut(10));
       glassCard.add(divider);
       glassCard.add(Box.createVerticalStrut(8));
       glassCard.add(lblNote);
       wrapper.add(glassCard);
       background.add(wrapper);
       setContentPane(background);
       getRootPane().setDefaultButton(btnLogin);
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
       titleStack.add(Box.createVerticalStrut(-8)); // Pulls lblSub up without clipping its text!
       titleStack.add(lblSub);
       titleStack.add(Box.createVerticalStrut(2));
       titleStack.add(lblCampus);
       header.add(crossHeartIcon);
       header.add(titleStack);
       return header;
   }
   private JPanel buildPillInput(JTextField field, String placeholder, boolean isPassword) {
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
       pill.setPreferredSize(new Dimension(500, 44));
       pill.setMaximumSize(new Dimension(500, 44));
       field.setOpaque(false);
       field.setBorder(new EmptyBorder(6, 20, 6, 14));
       field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
       field.setForeground(TEXT_DARK);
       if (!isPassword && !placeholder.isEmpty()) {
           field.setText(placeholder);
           field.setForeground(new Color(165, 165, 170));
           field.addFocusListener(new FocusAdapter() {
               @Override
               public void focusGained(FocusEvent e) {
                   if (field.getText().equals(placeholder)) {
                       field.setText("");
                       field.setForeground(TEXT_DARK);
                   }
               }
               @Override
               public void focusLost(FocusEvent e) {
                   if (field.getText().trim().isEmpty()) {
                       field.setText(placeholder);
                       field.setForeground(new Color(165, 165, 170));
                   }
               }
           });
       }
       pill.add(field, BorderLayout.CENTER);
       if (isPassword) {
           JPasswordField pf = (JPasswordField) field;
           pf.setEchoChar('\u2022');
           pf.setFont(new Font("Segoe UI", Font.BOLD, 18));
           // Starts with passwordVisible = false -> closed/slashed eye icon
           JButton eyeBtn = new JButton(createEyeIcon(false));
           eyeBtn.setContentAreaFilled(false);
           eyeBtn.setBorderPainted(false);
           eyeBtn.setFocusPainted(false);
           eyeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
           eyeBtn.setBorder(new EmptyBorder(0, 6, 0, 16));
           eyeBtn.addActionListener(e -> {
               passwordVisible = !passwordVisible;
               pf.setEchoChar(passwordVisible ? (char) 0 : '\u2022');
               pf.setFont(new Font("Segoe UI", passwordVisible ? Font.PLAIN : Font.BOLD,
                       passwordVisible ? 16 : 18));
               eyeBtn.setIcon(createEyeIcon(passwordVisible));
           });
           pill.add(eyeBtn, BorderLayout.EAST);
       }
       return pill;
   }
   private Icon createEyeIcon(boolean open) {
       return new Icon() {
           @Override
           public int getIconWidth() { return 28; }
           @Override
           public int getIconHeight() { return 20; }
           @Override
           public void paintIcon(Component c, Graphics g, int x, int y) {
               Graphics2D g2 = (Graphics2D) g.create();
               g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                       RenderingHints.VALUE_ANTIALIAS_ON);
               g2.setColor(new Color(195, 195, 200));
               g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
               int w = 24, h = 14;
               int ox = x + 2, oy = y + 3;
               Path2D eye = new Path2D.Double();
               eye.moveTo(ox, oy + h / 2.0);
               eye.quadTo(ox + w / 2.0, oy - 3, ox + w, oy + h / 2.0);
               eye.quadTo(ox + w / 2.0, oy + h + 3, ox, oy + h / 2.0);
               g2.draw(eye);
               g2.drawOval(ox + w / 2 - 4, oy + h / 2 - 4, 8, 8);
               // Draw slash when password is HIDDEN (!open), clean open eye when VISIBLE (open)
               if (!open) {
                   g2.drawLine(ox + 3, oy + h, ox + w - 3, oy);
               }
               g2.dispose();
           }
       };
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
   private void handleLogin() {
       String user = txtUsername.getText().trim();
       if (user.equals("User Name")) user = "";
       String pass = new String(txtPassword.getPassword()).trim();
       if (user.isEmpty() || pass.isEmpty()) {
           showStyledMessage("Enter both username<br>and password.");
           return;
       }
       try {
           User authenticated = userManager.authenticate(user, pass);
           if (authenticated == null) {
               showStyledMessage("Invalid<br>Credentials");
               return;
           }
           dispose();
           switch (authenticated.getRole().toUpperCase()) {
               case "STUDENT" -> new StudentDashboard((Student) authenticated).setVisible(true);
               case "DOCTOR"  -> new DoctorDashboard((Doctor) authenticated).setVisible(true);
               case "DENTIST" -> new DentistDashboard((Dentist) authenticated).setVisible(true);
               case "ADMIN"   -> new AdminDashboard(authenticated).setVisible(true);
               default -> JOptionPane.showMessageDialog(null, "Unsupported role: " +
                       authenticated.getRole());
           }
       } catch (SQLException ex) {
           showStyledMessage("Database error:<br>" + ex.getMessage());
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

