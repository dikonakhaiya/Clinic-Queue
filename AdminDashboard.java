package ui;
import model.*;
import service.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.MessageFormat;
import java.awt.print.PrinterJob;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Copies;
public class AdminDashboard extends JFrame {
  private static final long serialVersionUID = 1L;
  private final User adminUser;
  private final AppointmentManager appointmentManager = new AppointmentManager();
  private final AnnouncementManager announcementManager = new AnnouncementManager();
  private final UserManager userManager = new UserManager();
  // BSU Red Spartan Admin Dashboard Palette
  private static final Color HEADER_MAROON     = new Color(140, 29, 36);   // #8C1D24
  private static final Color BG_BLUSH          = new Color(253, 244, 243); // #FDF4F3
  private static final Color BSU_CRIMSON       = new Color(192, 33, 42);   // #C0212A
  private static final Color CRIMSON_BTN       = new Color(227, 66, 74);   // #E3424A
  private static final Color CRIMSON_HOVER     = new Color(198, 42, 50);   // #C62A32
  private static final Color DARK_MAROON       = new Color(128, 24, 28);   // #80181C
  private static final Color PILL_BLUSH        = new Color(252, 236, 236); // #FCECEC
  private static final Color TABLE_HDR_PINK    = new Color(248, 198, 198); // #F8C6C6
  private static final Color ROW_PILL_BG       = new Color(253, 248, 248); // #FDF8F8
  private static final Color ROW_PILL_BORDER   = new Color(235, 198, 198); // #EBC6C6
  private static final Color STATUS_PENDING    = new Color(227, 66, 74);   // #E3424A
  private static final Color STATUS_CONFIRMED  = new Color(192, 33, 42);   // #C0212A
  private static final Color STATUS_COMPLETED  = new Color(16, 137, 115);  // #108973
  private static final Color STATUS_CANCELLED  = new Color(34, 36, 42);    // #22242A
  private static final Color POPUP_CORAL_RED   = new Color(227, 66, 74);   // #E3424A
  private static final Color POPUP_INNER_WHT   = new Color(253, 247, 247); // #FDF7F7
  private static final Color POPUP_OK_BLUSH    = new Color(250, 218, 218); // #FADADA
  private static final Color TEXT_DARK         = new Color(45, 45, 50);
  private final CardLayout contentCards = new CardLayout();
  private final JPanel contentPanel = new JPanel(contentCards);
  private JButton tabApptBtn;
  private JButton tabSchedBtn;
  private JButton tabAnnBtn;
  private JButton tabAccBtn;
  private int activeTabIndex = 0;
  // Tab 1: Appointments & Walk-Ins
  private final JComboBox<String> cmbStatusFilter = new JComboBox<>(new String[]{
      "All", "PENDING", "CONFIRMED", "COMPLETED", "CANCELLED", "WALK_IN"
  });
  private final List<Appointment> allAppointments = new ArrayList<>();
  private final DefaultTableModel apptModel = new DefaultTableModel(
      new String[]{"SR-Code", "Student Name", "Provider", "Service", "Date", "Time", "Reason", "Status"}, 0
  ) {
      @Override
      public boolean isCellEditable(int row, int column) {
          return false;
      }
  };
  private final JTable apptTable = new JTable(apptModel);
  // Tab 2: Schedule & Operating Hours
  private final JComboBox<User> cmbSchedProvider = new JComboBox<>();
  private final JTextField txtSchedDate = new JTextField(LocalDate.now().toString());
  private final JTextField txtStartTime = new JTextField("08:00:00");
  private final JTextField txtEndTime = new JTextField("17:00:00");
  private final JTextField txtInterval = new JTextField("15");
  private final List<Object[]> rawScheduleRows = new ArrayList<>();
  private final DefaultTableModel schedModel = new DefaultTableModel(
      new String[]{"Provider ID", "Provider Name", "Role", "Date", "Start", "End", "Available"}, 0
  ) {
      @Override
      public boolean isCellEditable(int row, int column) {
          return false;
      }
  };
  private final JTable schedTable = new JTable(schedModel);
  // Tab 3: Clinic Announcements
  private final JTextField txtAnnTitle = new JTextField();
  private final JTextArea txtAnnMessage = new JTextArea();
  private final JCheckBox chkAnnPublished = new JCheckBox("Published", true);
  private final List<Announcement> announcementList = new ArrayList<>();
  private final DefaultTableModel annModel = new DefaultTableModel(
      new String[]{"ID", "Title", "Message", "Published", "Posted"}, 0
  ) {
      @Override
      public boolean isCellEditable(int row, int column) {
          return false;
      }
  };
  private final JTable annTable = new JTable(annModel);
  // Tab 4: Account Management
  private final JTextField txtAccSearch = new JTextField();
  private final JComboBox<String> cmbAccRoleFilter = new JComboBox<>(new String[]{
      "All", "STUDENT", "DOCTOR", "DENTIST"
  });
  private final JTextField txtBatchYear = new JTextField();
  private final List<User> displayedUsers = new ArrayList<>();
  private final DefaultTableModel accModel = new DefaultTableModel(
      new String[]{"ID", "SR-Code", "Full Name", "Username", "Role"}, 0
  ) {
      @Override
      public boolean isCellEditable(int row, int column) {
          return false;
      }
  };
  private final JTable accTable = new JTable(accModel);
  public AdminDashboard(User adminUser) {
      this.adminUser = adminUser;
      setTitle("Admin Dashboard - " + adminUser.getFullName());
      setSize(1060, 710);
      setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      setLocationRelativeTo(null);
      setIconImage(createWindowIcon());
      JPanel root = new JPanel(new BorderLayout());
      root.setBackground(BG_BLUSH);
      root.add(buildTopHeaderAndTabs(), BorderLayout.NORTH);
      contentPanel.setOpaque(false);
      contentPanel.add(buildAppointmentsTab(), "APPT");
      contentPanel.add(buildScheduleTab(), "SCHED");
      contentPanel.add(buildAnnouncementsTab(), "ANN");
      contentPanel.add(buildAccountsTab(), "ACC");
      root.add(contentPanel, BorderLayout.CENTER);
      setContentPane(root);
      loadProviders();
      loadAppointments();
      loadSchedules();
      loadAnnouncements();
      loadAccounts();
  }
  private List<User> fetchAllProviders() throws SQLException {
      List<User> providers = new ArrayList<>();
      providers.addAll(userManager.getProvidersByRole("DOCTOR"));
      providers.addAll(userManager.getProvidersByRole("DENTIST"));
      return providers;
  }
  private JPanel buildTopHeaderAndTabs() {
      JPanel topContainer = new JPanel();
      topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
      topContainer.setBackground(HEADER_MAROON);
      JPanel titleBar = new JPanel(new BorderLayout());
      titleBar.setBackground(HEADER_MAROON);
      titleBar.setBorder(new EmptyBorder(12, 22, 8, 22));
      JLabel lblTitle = new JLabel("Admin Dashboard");
      lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
      lblTitle.setForeground(Color.WHITE);
      JLabel lblLogout = new JLabel("Logout");
      lblLogout.setFont(new Font("Segoe UI", Font.BOLD, 17));
      lblLogout.setForeground(Color.WHITE);
      lblLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
      lblLogout.addMouseListener(new MouseAdapter() {
          @Override
          public void mouseClicked(MouseEvent e) {
              dispose();
              new LoginFrame().setVisible(true);
          }
      });
      titleBar.add(lblTitle, BorderLayout.WEST);
      titleBar.add(lblLogout, BorderLayout.EAST);
      JSeparator sep = new JSeparator();
      sep.setForeground(new Color(105, 18, 24));
      JPanel tabBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
      tabBar.setBackground(HEADER_MAROON);
      tabBar.setBorder(new EmptyBorder(2, 12, 0, 12));
      tabApptBtn  = createUnderlineTab("Appointment & Walk-Ins", 0);
      tabSchedBtn = createUnderlineTab("Schedule & Operating Hours", 1);
      tabAnnBtn   = createUnderlineTab("Clinic Announcements", 2);
      tabAccBtn   = createUnderlineTab("Account Management", 3);
      tabApptBtn.addActionListener(e -> switchTab(0));
      tabSchedBtn.addActionListener(e -> switchTab(1));
      tabAnnBtn.addActionListener(e -> switchTab(2));
      tabAccBtn.addActionListener(e -> switchTab(3));
      tabBar.add(tabApptBtn);
      tabBar.add(tabSchedBtn);
      tabBar.add(tabAnnBtn);
      tabBar.add(tabAccBtn);
      topContainer.add(titleBar);
      topContainer.add(sep);
      topContainer.add(tabBar);
      return topContainer;
  }
  private JButton createUnderlineTab(String title, int index) {
      JButton btn = new JButton(title) {
          @Override
          protected void paintComponent(Graphics g) {
              super.paintComponent(g);
              if (activeTabIndex == index) {
                  Graphics2D g2 = (Graphics2D) g.create();
                  g2.setColor(CRIMSON_BTN);
                  g2.fillRect(0, getHeight() - 4, getWidth(), 4);
                  g2.dispose();
              }
          }
      };
      btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
      btn.setForeground(Color.WHITE);
      btn.setContentAreaFilled(false);
      btn.setBorderPainted(false);
      btn.setFocusPainted(false);
      btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
      btn.setBorder(new EmptyBorder(8, 12, 10, 12));
      return btn;
  }
  private void switchTab(int index) {
      activeTabIndex = index;
      tabApptBtn.repaint();
      tabSchedBtn.repaint();
      tabAnnBtn.repaint();
      tabAccBtn.repaint();
      if (index == 0) {
          contentCards.show(contentPanel, "APPT");
          loadAppointments();
      } else if (index == 1) {
          contentCards.show(contentPanel, "SCHED");
          loadSchedules();
      } else if (index == 2) {
          contentCards.show(contentPanel, "ANN");
          loadAnnouncements();
      } else {
          contentCards.show(contentPanel, "ACC");
          loadAccounts();
      }
  }
// =========================================================================
  // TAB 1: APPOINTMENT & WALK-INS
  // =========================================================================
  private JPanel buildAppointmentsTab() {
      JPanel outer = new JPanel(new BorderLayout(0, 14));
      outer.setOpaque(false);
      outer.setBorder(new EmptyBorder(18, 30, 18, 30));
      JPanel tableCard = createRoundedWhiteCard(26);
      tableCard.setLayout(new BorderLayout(0, 12));
      tableCard.setBorder(new EmptyBorder(14, 18, 14, 18));
      JPanel filterBar = new JPanel(new BorderLayout());
      filterBar.setOpaque(false);
      JPanel leftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
      leftFilter.setOpaque(false);
      JLabel lblFilter = new JLabel("Filter Status:");
      lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 16));
      lblFilter.setForeground(DARK_MAROON);
      JPanel statusPill = wrapComboInPill(cmbStatusFilter, 180, 34, ROW_PILL_BG, ROW_PILL_BORDER);
      cmbStatusFilter.addActionListener(e -> loadAppointments());
      leftFilter.add(lblFilter);
      leftFilter.add(statusPill);
      JButton btnExportPrint = createCrimsonActionPill("Download / Print Completed", 230, 34);
      btnExportPrint.addActionListener(e -> openDailyCompletedReportDialog());
      JButton btnRefresh = new JButton(createRefreshIcon(BSU_CRIMSON, 26));
      btnRefresh.setContentAreaFilled(false);
      btnRefresh.setBorderPainted(false);
      btnRefresh.setFocusPainted(false);
      btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
      btnRefresh.setPreferredSize(new Dimension(36, 36));
      btnRefresh.addActionListener(e -> loadAppointments());
      JPanel rightFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
      rightFilter.setOpaque(false);
      rightFilter.add(btnExportPrint);
      rightFilter.add(btnRefresh);
      filterBar.add(leftFilter, BorderLayout.WEST);
      filterBar.add(rightFilter, BorderLayout.EAST);
      stylePillTable(apptTable, 7);
      apptTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
      apptTable.getColumnModel().getColumn(0).setPreferredWidth(85);
      apptTable.getColumnModel().getColumn(1).setPreferredWidth(145);
      apptTable.getColumnModel().getColumn(2).setPreferredWidth(120);
      apptTable.getColumnModel().getColumn(3).setPreferredWidth(90);
      apptTable.getColumnModel().getColumn(4).setPreferredWidth(95);
      apptTable.getColumnModel().getColumn(5).setPreferredWidth(85);
      apptTable.getColumnModel().getColumn(6).setPreferredWidth(105);
      apptTable.getColumnModel().getColumn(7).setPreferredWidth(125);
      JScrollPane scroll = new JScrollPane(apptTable);
      scroll.setBorder(BorderFactory.createEmptyBorder());
      scroll.getViewport().setBackground(Color.WHITE);
      tableCard.add(filterBar, BorderLayout.NORTH);
      tableCard.add(scroll, BorderLayout.CENTER);
      JPanel actionCard = createRoundedWhiteCard(24);
      actionCard.setLayout(new BorderLayout(0, 6));
      actionCard.setBorder(new EmptyBorder(10, 18, 14, 18));
      JLabel lblSelectTo = new JLabel("Select to:");
      lblSelectTo.setFont(new Font("Segoe UI", Font.BOLD, 12));
      lblSelectTo.setForeground(TEXT_DARK);
      JPanel grid = new JPanel(new GridLayout(2, 4, 14, 8));
      grid.setOpaque(false);
      JButton btnSelComp   = createBlushActionPill("Select All Completed");
      JButton btnDelComp   = createBlushActionPill("Delete Completed");
      JButton btnComplete  = createBlushActionPill("Complete");
      JButton btnConfirm   = createBlushActionPill("Confirm");
      JButton btnSelCanc   = createBlushActionPill("Select All Cancelled");
      JButton btnDelCanc   = createBlushActionPill("Delete Cancelled");
      JButton btnCancel    = createBlushActionPill("Cancel");
      JButton btnWalkIn    = createBlushActionPill("Insert Walk-In");
      btnSelComp.addActionListener(e -> selectRowsByStatus("COMPLETED"));
      btnDelComp.addActionListener(e -> deleteRowsByStatus("COMPLETED"));
      btnComplete.addActionListener(e -> updateSelectedAppointmentStatus("COMPLETED"));
      btnConfirm.addActionListener(e -> updateSelectedAppointmentStatus("CONFIRMED"));
      btnSelCanc.addActionListener(e -> selectRowsByStatus("CANCELLED"));
      btnDelCanc.addActionListener(e -> deleteRowsByStatus("CANCELLED"));
      btnCancel.addActionListener(e -> cancelSelectedAppointments());
      btnWalkIn.addActionListener(e -> openWalkInTriageDialog());
      grid.add(btnSelComp);
      grid.add(btnDelComp);
      grid.add(btnComplete);
      grid.add(btnConfirm);
      grid.add(btnSelCanc);
      grid.add(btnDelCanc);
      grid.add(btnCancel);
      grid.add(btnWalkIn);
      actionCard.add(lblSelectTo, BorderLayout.NORTH);
      actionCard.add(grid, BorderLayout.CENTER);
      outer.add(tableCard, BorderLayout.CENTER);
      outer.add(actionCard, BorderLayout.SOUTH);
      return outer;
  }
  // =========================================================================
  // TAB 2: SCHEDULE & OPERATING HOURS (Multi-Select + Whole-Day Delete Date)
  // =========================================================================
  private JPanel buildScheduleTab() {
      JPanel outer = new JPanel(new BorderLayout(0, 16));
      outer.setOpaque(false);
      outer.setBorder(new EmptyBorder(18, 30, 18, 30));
      JPanel formCard = createRoundedWhiteCard(26);
      formCard.setLayout(new GridBagLayout());
      formCard.setBorder(new EmptyBorder(14, 24, 14, 24));
      JPanel provPill  = wrapComboInPill(cmbSchedProvider, 280, 34, PILL_BLUSH, Color.BLACK);
      JPanel datePill  = wrapFieldInPill(txtSchedDate, 260, 34, PILL_BLUSH, Color.BLACK, SwingConstants.LEFT);
      JPanel startPill = wrapFieldInPill(txtStartTime, 240, 34, PILL_BLUSH, Color.BLACK, SwingConstants.LEFT);
      JPanel endPill   = wrapFieldInPill(txtEndTime, 240, 34, PILL_BLUSH, Color.BLACK, SwingConstants.LEFT);
      JPanel intPill   = wrapFieldInPill(txtInterval, 280, 34, PILL_BLUSH, Color.BLACK, SwingConstants.LEFT);
      JButton btnBlockDate = createCrimsonActionPill("Block Date", 175, 34);
      JButton btnGenSlots  = createCrimsonActionPill("Generate Slots", 175, 34);
      btnBlockDate.addActionListener(e -> handleBlockDate());
      btnGenSlots.addActionListener(e -> handleGenerateSlots());
      JPanel btnPair = new JPanel(new GridLayout(1, 2, 16, 0));
      btnPair.setOpaque(false);
      btnPair.add(btnBlockDate);
      btnPair.add(btnGenSlots);
      GridBagConstraints gbc = new GridBagConstraints();
      gbc.insets = new Insets(5, 6, 5, 10);
      gbc.fill = GridBagConstraints.HORIZONTAL;
      gbc.gridy = 0;
      gbc.gridx = 0; gbc.weightx = 0.0;
      formCard.add(makeBoldLabel("Provider:"), gbc);
      gbc.gridx = 1; gbc.weightx = 0.48;
      formCard.add(provPill, gbc);
      gbc.gridx = 2; gbc.weightx = 0.0;
      formCard.add(makeBoldLabel("Date (YYYY-MM-DD) :"), gbc);
      gbc.gridx = 3; gbc.weightx = 0.52;
      formCard.add(datePill, gbc);
      gbc.gridy = 1;
      gbc.gridx = 0; gbc.weightx = 0.0;
      formCard.add(makeBoldLabel("Operating Start (HH:MM:SS):"), gbc);
      gbc.gridx = 1; gbc.weightx = 0.48;
      formCard.add(startPill, gbc);
      gbc.gridx = 2; gbc.weightx = 0.0;
      formCard.add(makeBoldLabel("Operating End (HH:MM:SS):"), gbc);
      gbc.gridx = 3; gbc.weightx = 0.52;
      formCard.add(endPill, gbc);
      gbc.gridy = 2;
      gbc.gridx = 0; gbc.weightx = 0.0;
      formCard.add(makeBoldLabel("Slot Interval (minutes):"), gbc);
      gbc.gridx = 1; gbc.weightx = 0.48;
      formCard.add(intPill, gbc);
      gbc.gridx = 2; gbc.gridwidth = 2; gbc.weightx = 0.52;
      formCard.add(btnPair, gbc);
      // Bottom White Card: Delete Selected Slots + Delete Whole Date + Refresh
      JPanel tableCard = createRoundedWhiteCard(26);
      tableCard.setLayout(new BorderLayout(0, 12));
      tableCard.setBorder(new EmptyBorder(14, 18, 16, 18));
      JPanel topRow = new JPanel(new BorderLayout());
      topRow.setOpaque(false);
      JPanel leftBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
      leftBtns.setOpaque(false);
      JButton btnDeleteSlot = createWhiteOutlinePill("Delete Selected Slots", 195, 34);
      btnDeleteSlot.addActionListener(e -> handleDeleteSlot());
      JButton btnDeleteDate = createWhiteOutlinePill("Delete Date (Whole Day)", 215, 34);
      btnDeleteDate.setToolTipText("Deletes all slots for the Date typed in the Date box above");
      btnDeleteDate.addActionListener(e -> handleDeleteWholeDate());
      JLabel lblMultiHint = new JLabel("(Hold Ctrl or Shift to select multiple slots)");
      lblMultiHint.setFont(new Font("Segoe UI", Font.ITALIC, 12));
      lblMultiHint.setForeground(new Color(110, 110, 118));
      leftBtns.add(btnDeleteSlot);
      leftBtns.add(btnDeleteDate);
      leftBtns.add(lblMultiHint);
      JButton btnRefreshSched = new JButton(createRefreshIcon(BSU_CRIMSON, 26));
      btnRefreshSched.setContentAreaFilled(false);
      btnRefreshSched.setBorderPainted(false);
      btnRefreshSched.setFocusPainted(false);
      btnRefreshSched.setCursor(new Cursor(Cursor.HAND_CURSOR));
      btnRefreshSched.setPreferredSize(new Dimension(36, 36));
      btnRefreshSched.addActionListener(e -> loadSchedules());
      topRow.add(leftBtns, BorderLayout.WEST);
      topRow.add(btnRefreshSched, BorderLayout.EAST);
      stylePillTable(schedTable, -1);
      schedTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
      JScrollPane scroll = new JScrollPane(schedTable);
      scroll.setBorder(BorderFactory.createEmptyBorder());
      scroll.getViewport().setBackground(Color.WHITE);
      tableCard.add(topRow, BorderLayout.NORTH);
      tableCard.add(scroll, BorderLayout.CENTER);
      outer.add(formCard, BorderLayout.NORTH);
      outer.add(tableCard, BorderLayout.CENTER);
      return outer;
  }
  // =========================================================================
  // TAB 3: CLINIC ANNOUNCEMENTS (Multi-Select Enabled)
  // =========================================================================
  private JPanel buildAnnouncementsTab() {
      JPanel outer = new JPanel(new BorderLayout(18, 0));
      outer.setOpaque(false);
      outer.setBorder(new EmptyBorder(18, 30, 18, 30));
      JPanel leftCard = createRoundedWhiteCard(26);
      leftCard.setLayout(new BorderLayout(0, 12));
      leftCard.setBorder(new EmptyBorder(16, 16, 16, 16));
      leftCard.setPreferredSize(new Dimension(300, 520));
      JPanel topInputRow = new JPanel(new BorderLayout(8, 0));
      topInputRow.setOpaque(false);
      JPanel titlePill = new JPanel(new BorderLayout()) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              int w = getWidth();
              int h = getHeight();
              g2.setColor(PILL_BLUSH);
              g2.fillRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.setColor(Color.BLACK);
              g2.setStroke(new BasicStroke(1.3f));
              g2.drawRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.dispose();
          }
      };
      titlePill.setOpaque(false);
      titlePill.setPreferredSize(new Dimension(180, 36));
      JLabel lblTitlePrefix = new JLabel("  Title: ");
      lblTitlePrefix.setFont(new Font("Segoe UI", Font.BOLD, 13));
      lblTitlePrefix.setForeground(TEXT_DARK);
      txtAnnTitle.setOpaque(false);
      txtAnnTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
      txtAnnTitle.setForeground(TEXT_DARK);
      txtAnnTitle.setBorder(new EmptyBorder(4, 2, 4, 12));
      titlePill.add(lblTitlePrefix, BorderLayout.WEST);
      titlePill.add(txtAnnTitle, BorderLayout.CENTER);
      chkAnnPublished.setOpaque(false);
      chkAnnPublished.setFont(new Font("Segoe UI", Font.BOLD, 11));
      chkAnnPublished.setForeground(TEXT_DARK);
      topInputRow.add(titlePill, BorderLayout.CENTER);
      topInputRow.add(chkAnnPublished, BorderLayout.EAST);
      JPanel msgBoxWrapper = new JPanel(new BorderLayout()) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              int w = getWidth();
              int h = getHeight();
              g2.setColor(PILL_BLUSH);
              g2.fillRoundRect(1, 1, w - 3, h - 3, 28, 28);
              g2.setColor(Color.BLACK);
              g2.setStroke(new BasicStroke(1.3f));
              g2.drawRoundRect(1, 1, w - 3, h - 3, 28, 28);
              g2.dispose();
          }
      };
      msgBoxWrapper.setOpaque(false);
      msgBoxWrapper.setBorder(new EmptyBorder(12, 14, 12, 14));
      txtAnnMessage.setOpaque(false);
      txtAnnMessage.setLineWrap(true);
      txtAnnMessage.setWrapStyleWord(true);
      txtAnnMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
      txtAnnMessage.setForeground(TEXT_DARK);
      JScrollPane msgScroll = new JScrollPane(txtAnnMessage);
      msgScroll.setOpaque(false);
      msgScroll.getViewport().setOpaque(false);
      msgScroll.setBorder(BorderFactory.createEmptyBorder());
      msgBoxWrapper.add(msgScroll, BorderLayout.CENTER);
      JButton btnUpload = createCrimsonActionPill("Upload Announcement", 240, 36);
      btnUpload.addActionListener(e -> handleUploadAnnouncement());
      leftCard.add(topInputRow, BorderLayout.NORTH);
      leftCard.add(msgBoxWrapper, BorderLayout.CENTER);
      leftCard.add(btnUpload, BorderLayout.SOUTH);
      JPanel rightCard = createRoundedWhiteCard(26);
      rightCard.setLayout(new BorderLayout(0, 12));
      rightCard.setBorder(new EmptyBorder(14, 18, 16, 18));
      JPanel topRightButtons = new JPanel(new BorderLayout());
      topRightButtons.setOpaque(false);
      JLabel lblAnnHint = new JLabel("Hold Ctrl or Shift to select multiple");
      lblAnnHint.setFont(new Font("Segoe UI", Font.ITALIC, 12));
      lblAnnHint.setForeground(new Color(110, 110, 118));
      JPanel rightBtnPair = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
      rightBtnPair.setOpaque(false);
      JButton btnDelAnn = createCrimsonActionPill("Delete Selected", 165, 32);
      JButton btnUpdAnn = createCrimsonActionPill("Update Selected", 165, 32);
      btnDelAnn.addActionListener(e -> handleDeleteAnnouncement());
      btnUpdAnn.addActionListener(e -> handleUpdateAnnouncement());
      rightBtnPair.add(btnDelAnn);
      rightBtnPair.add(btnUpdAnn);
      topRightButtons.add(lblAnnHint, BorderLayout.WEST);
      topRightButtons.add(rightBtnPair, BorderLayout.EAST);
      stylePillTable(annTable, -1);
      annTable.setRowHeight(56);
      annTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
      annTable.getColumnModel().getColumn(0).setPreferredWidth(45);
      annTable.getColumnModel().getColumn(1).setPreferredWidth(130);
      annTable.getColumnModel().getColumn(2).setPreferredWidth(210);
      annTable.getColumnModel().getColumn(3).setPreferredWidth(85);
      annTable.getColumnModel().getColumn(4).setPreferredWidth(120);
      annTable.getSelectionModel().addListSelectionListener(e -> {
          if (!e.getValueIsAdjusting() && annTable.getSelectedRowCount() == 1) {
              int modelRow = annTable.convertRowIndexToModel(annTable.getSelectedRow());
              Announcement sel = announcementList.get(modelRow);
              txtAnnTitle.setText(sel.getTitle());
              txtAnnMessage.setText(sel.getMessage());
              chkAnnPublished.setSelected(sel.isPublished());
          }
      });
      JScrollPane tableScroll = new JScrollPane(annTable);
      tableScroll.setBorder(BorderFactory.createEmptyBorder());
      tableScroll.getViewport().setBackground(Color.WHITE);
      rightCard.add(topRightButtons, BorderLayout.NORTH);
      rightCard.add(tableScroll, BorderLayout.CENTER);
      outer.add(leftCard, BorderLayout.WEST);
      outer.add(rightCard, BorderLayout.CENTER);
      return outer;
  }
  // =========================================================================
  // TAB 4: ACCOUNT MANAGEMENT (Search, Change Password, Single/Multi/Batch Delete)
  // =========================================================================
  private JPanel buildAccountsTab() {
      JPanel outer = new JPanel(new BorderLayout(0, 14));
      outer.setOpaque(false);
      outer.setBorder(new EmptyBorder(18, 30, 18, 30));
      JPanel tableCard = createRoundedWhiteCard(26);
      tableCard.setLayout(new BorderLayout(0, 12));
      tableCard.setBorder(new EmptyBorder(14, 18, 14, 18));
      JPanel filterBar = new JPanel(new BorderLayout());
      filterBar.setOpaque(false);
      JPanel leftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
      leftFilter.setOpaque(false);
      JLabel lblSearch = new JLabel("Search SR-Code / Name:");
      lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 14));
      lblSearch.setForeground(DARK_MAROON);
      JPanel searchPill = wrapFieldInPill(txtAccSearch, 230, 34, ROW_PILL_BG, ROW_PILL_BORDER, SwingConstants.LEFT);
      txtAccSearch.getDocument().addDocumentListener(new DocumentListener() {
          public void insertUpdate(DocumentEvent e) { loadAccounts(); }
          public void removeUpdate(DocumentEvent e) { loadAccounts(); }
          public void changedUpdate(DocumentEvent e) { loadAccounts(); }
      });
      JLabel lblRole = new JLabel("Role:");
      lblRole.setFont(new Font("Segoe UI", Font.BOLD, 14));
      lblRole.setForeground(DARK_MAROON);
      JPanel rolePill = wrapComboInPill(cmbAccRoleFilter, 145, 34, ROW_PILL_BG, ROW_PILL_BORDER);
      cmbAccRoleFilter.addActionListener(e -> loadAccounts());
      leftFilter.add(lblSearch);
      leftFilter.add(searchPill);
      leftFilter.add(lblRole);
      leftFilter.add(rolePill);
      JButton btnRefresh = new JButton(createRefreshIcon(BSU_CRIMSON, 26));
      btnRefresh.setContentAreaFilled(false);
      btnRefresh.setBorderPainted(false);
      btnRefresh.setFocusPainted(false);
      btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
      btnRefresh.setPreferredSize(new Dimension(36, 36));
      btnRefresh.addActionListener(e -> {
          txtAccSearch.setText("");
          loadAccounts();
      });
      filterBar.add(leftFilter, BorderLayout.WEST);
      filterBar.add(btnRefresh, BorderLayout.EAST);
      stylePillTable(accTable, 4);
      accTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
      accTable.getColumnModel().getColumn(0).setPreferredWidth(55);
      accTable.getColumnModel().getColumn(1).setPreferredWidth(115);
      accTable.getColumnModel().getColumn(2).setPreferredWidth(230);
      accTable.getColumnModel().getColumn(3).setPreferredWidth(160);
      accTable.getColumnModel().getColumn(4).setPreferredWidth(120);
      JScrollPane scroll = new JScrollPane(accTable);
      scroll.setBorder(BorderFactory.createEmptyBorder());
      scroll.getViewport().setBackground(Color.WHITE);
      tableCard.add(filterBar, BorderLayout.NORTH);
      tableCard.add(scroll, BorderLayout.CENTER);
      JPanel actionCard = createRoundedWhiteCard(24);
      actionCard.setLayout(new BorderLayout(0, 8));
      actionCard.setBorder(new EmptyBorder(12, 18, 14, 18));
      JLabel lblHint = new JLabel("Account Actions (Hold Ctrl or Shift to select multiple rows):");
      lblHint.setFont(new Font("Segoe UI", Font.BOLD, 12));
      lblHint.setForeground(TEXT_DARK);
      JPanel controlsRow = new JPanel(new BorderLayout(16, 0));
      controlsRow.setOpaque(false);
      JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
      leftActions.setOpaque(false);
      JButton btnSelectAll   = createBlushActionPill("Select All Shown");
      JButton btnChangePass  = createBlushActionPill("Change Password");
      JButton btnDeleteSel   = createCrimsonActionPill("Delete Selected", 185, 34);
      btnSelectAll.setPreferredSize(new Dimension(165, 34));
      btnChangePass.setPreferredSize(new Dimension(175, 34));
      btnSelectAll.addActionListener(e -> {
          if (accModel.getRowCount() > 0) {
              accTable.setRowSelectionInterval(0, accModel.getRowCount() - 1);
          }
      });
      btnChangePass.addActionListener(e -> openChangePasswordDialog());
      btnDeleteSel.addActionListener(e -> handleDeleteSelectedAccounts());
      leftActions.add(btnSelectAll);
      leftActions.add(btnChangePass);
      leftActions.add(btnDeleteSel);
      JPanel batchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
      batchPanel.setOpaque(false);
      JLabel lblBatch = new JLabel("Batch Year (2 digits):");
      lblBatch.setFont(new Font("Segoe UI", Font.BOLD, 13));
      lblBatch.setForeground(DARK_MAROON);
      JPanel batchPill = wrapFieldInPill(txtBatchYear, 68, 34, PILL_BLUSH, Color.BLACK, SwingConstants.CENTER);
      txtBatchYear.setToolTipText("e.g. 22 for 22-XXXXX");
      JButton btnDeleteBatch = createCrimsonActionPill("Delete Batch", 145, 34);
      btnDeleteBatch.addActionListener(e -> handleDeleteBatchYear());
      batchPanel.add(lblBatch);
      batchPanel.add(batchPill);
      batchPanel.add(btnDeleteBatch);
      controlsRow.add(leftActions, BorderLayout.WEST);
      controlsRow.add(batchPanel, BorderLayout.EAST);
      actionCard.add(lblHint, BorderLayout.NORTH);
      actionCard.add(controlsRow, BorderLayout.CENTER);
      outer.add(tableCard, BorderLayout.CENTER);
      outer.add(actionCard, BorderLayout.SOUTH);
      return outer;
  }
  private void loadAccounts() {
      accModel.setRowCount(0);
      displayedUsers.clear();
      String query = txtAccSearch.getText().trim().toLowerCase();
      String roleFilter = (String) cmbAccRoleFilter.getSelectedItem();
      try {
          for (User u : userManager.getAllManageableUsers()) {
              if (roleFilter != null && !"All".equalsIgnoreCase(roleFilter)
                      && !roleFilter.equalsIgnoreCase(u.getRole())) {
                  continue;
              }
              String srCode = (u instanceof Student s && s.getSrCode() != null) ? s.getSrCode() : "-";
              boolean matches = query.isEmpty()
                  || srCode.toLowerCase().contains(query)
                  || u.getFullName().toLowerCase().contains(query)
                  || u.getUsername().toLowerCase().contains(query);
              if (matches) {
                  displayedUsers.add(u);
                  accModel.addRow(new Object[]{
                      u.getUserId(),
                      srCode,
                      u.getFullName(),
                      u.getUsername(),
                      u.getRole()
                  });
              }
          }
      } catch (SQLException ex) {
          showStyledMessage("Error loading accounts:<br>" + ex.getMessage());
      }
  }
  private void openChangePasswordDialog() {
      int[] selectedRows = accTable.getSelectedRows();
      if (selectedRows.length == 0) {
          showStyledMessage("Select an account row<br>first!");
          return;
      }
      if (selectedRows.length > 1) {
          showStyledMessage("Select only ONE account<br>when changing a password.");
          return;
      }
      int modelRow = accTable.convertRowIndexToModel(selectedRows[0]);
      User target = displayedUsers.get(modelRow);
      JDialog dialog = new JDialog(this, "Change Password", true);
      dialog.setUndecorated(true);
      dialog.setBackground(new Color(0, 0, 0, 0));
      JPanel root = createDashedPopupRoot(440, 250);
      root.setLayout(new BorderLayout(0, 10));
      JPanel header = createPopupHeader("Change Password", dialog);
      JPanel form = new JPanel(new GridBagLayout());
      form.setOpaque(false);
      JLabel lblTarget = new JLabel(
          "<html><div style='text-align:center; width:360px;'>Account: <b>" +
          target.getFullName() + "</b> (" + target.getUsername() + ")</div></html>",
          SwingConstants.CENTER
      );
      lblTarget.setFont(new Font("Segoe UI", Font.PLAIN, 13));
      lblTarget.setForeground(Color.WHITE);
      JPasswordField txtNewPass = new JPasswordField();
      JPasswordField txtConfirmPass = new JPasswordField();
      JPanel passPill1 = wrapPasswordInPill(txtNewPass, 250, 32);
      JPanel passPill2 = wrapPasswordInPill(txtConfirmPass, 250, 32);
      GridBagConstraints gbc = new GridBagConstraints();
      gbc.insets = new Insets(5, 4, 5, 6);
      gbc.fill = GridBagConstraints.HORIZONTAL;
      gbc.gridy = 0; gbc.gridx = 0; gbc.gridwidth = 2;
      form.add(lblTarget, gbc);
      gbc.gridy = 1; gbc.gridwidth = 1;
      gbc.gridx = 0; gbc.weightx = 0.0;
      form.add(makePopupFieldLabel("New Password:"), gbc);
      gbc.gridx = 1; gbc.weightx = 1.0;
      form.add(passPill1, gbc);
      gbc.gridy = 2;
      gbc.gridx = 0; gbc.weightx = 0.0;
      form.add(makePopupFieldLabel("Confirm Pass:"), gbc);
      gbc.gridx = 1; gbc.weightx = 1.0;
      form.add(passPill2, gbc);
      JButton btnSave = createPopupBlushPill("Save Password", 390, 34);
      btnSave.addActionListener(e -> {
          String p1 = new String(txtNewPass.getPassword()).trim();
          String p2 = new String(txtConfirmPass.getPassword()).trim();
          if (p1.isEmpty() || p2.isEmpty()) {
              showStyledMessage("Please fill out both<br>password fields.");
              return;
          }
          if (!p1.equals(p2)) {
              showStyledMessage("Passwords do not match!");
              return;
          }
          try {
              if (userManager.changeUserPassword(target.getUserId(), p1)) {
                  dialog.dispose();
                  showStyledMessage("Password updated for<br>" + target.getFullName() + "!");
              }
          } catch (SQLException ex) {
              showStyledMessage("Password update error:<br>" + ex.getMessage());
          }
      });
      root.add(header, BorderLayout.NORTH);
      root.add(form, BorderLayout.CENTER);
      root.add(btnSave, BorderLayout.SOUTH);
      dialog.setContentPane(root);
      dialog.getRootPane().setDefaultButton(btnSave);
      dialog.pack();
      dialog.setLocationRelativeTo(this);
      dialog.setVisible(true);
  }
  private void handleDeleteSelectedAccounts() {
      int[] selectedRows = accTable.getSelectedRows();
      if (selectedRows.length == 0) {
          showStyledMessage("Select one or more<br>accounts to delete!");
          return;
      }
      List<Integer> ids = new ArrayList<>();
      for (int viewRow : selectedRows) {
          int modelRow = accTable.convertRowIndexToModel(viewRow);
          ids.add(displayedUsers.get(modelRow).getUserId());
      }
      if (!showStyledConfirm("Permanently delete <b>" + ids.size() + "</b> selected<br>account(s) and their records?")) {
          return;
      }
      try {
          int deleted = userManager.deleteUsersByIds(ids);
          showStyledMessage("Deleted <b>" + deleted + "</b> account(s).");
          loadAccounts();
          loadProviders();
          loadAppointments();
          loadSchedules();
      } catch (SQLException ex) {
          showStyledMessage("Delete error:<br>" + ex.getMessage());
      }
  }
  private void handleDeleteBatchYear() {
      String yearPrefix = txtBatchYear.getText().trim();
      if (!yearPrefix.matches("\\d{2}")) {
          showStyledMessage("Enter the first 2 digits of<br>the SR-Code year (e.g., <b>22</b>).");
          return;
      }
      try {
          int count = userManager.countStudentsByBatchPrefix(yearPrefix);
          if (count == 0) {
              showStyledMessage("No student accounts found<br>starting with <b>" + yearPrefix + "-</b>.");
              return;
          }
          if (!showStyledConfirm("Delete all <b>" + count + "</b> student account(s)<br>from Batch <b>" + yearPrefix + "-XXXXX</b>?")) {
              return;
          }
          int deleted = userManager.deleteStudentsByBatchPrefix(yearPrefix);
          txtBatchYear.setText("");
          showStyledMessage("Deleted <b>" + deleted + "</b> student account(s)<br>from Batch <b>" + yearPrefix + "-</b>.");
          loadAccounts();
          loadAppointments();
      } catch (SQLException ex) {
          showStyledMessage("Batch delete error:<br>" + ex.getMessage());
      }
  }
  // =========================================================================
  // CUSTOM WALK-IN MODALS
  // =========================================================================
  private void openWalkInTriageDialog() {
      JDialog dialog = new JDialog(this, "Walk-In Triage", true);
      dialog.setUndecorated(true);
      dialog.setBackground(new Color(0, 0, 0, 0));
      JPanel root = createDashedPopupRoot(440, 200);
      root.setLayout(new BorderLayout(0, 10));
      JPanel header = createPopupHeader("Walk-In Triage", dialog);
      JPanel body = new JPanel();
      body.setOpaque(false);
      body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
      JPanel promptPill = new JPanel(new GridBagLayout()) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              g2.setColor(POPUP_INNER_WHT);
              g2.fillRoundRect(0, 0, getWidth(), getHeight(), 26, 26);
              g2.dispose();
          }
      };
      promptPill.setOpaque(false);
      promptPill.setPreferredSize(new Dimension(390, 34));
      promptPill.setMaximumSize(new Dimension(390, 34));
      JLabel lblPrompt = new JLabel("How do you like to enter Walk-In Student?");
      lblPrompt.setFont(new Font("Segoe UI", Font.BOLD, 15));
      lblPrompt.setForeground(BSU_CRIMSON);
      promptPill.add(lblPrompt);
      JButton btnManual = createPopupBlushPill("Manual Entry (no account)", 390, 34);
      btnManual.addActionListener(e -> {
          dialog.dispose();
          openManualWalkInDialog();
      });
      JButton btnRegistered = createPopupBlushPill("Select Registered Student", 390, 34);
      btnRegistered.addActionListener(e -> {
          dialog.dispose();
          openRegisteredWalkInDialog();
      });
      body.add(promptPill);
      body.add(Box.createVerticalStrut(10));
      body.add(btnManual);
      body.add(Box.createVerticalStrut(10));
      body.add(btnRegistered);
      root.add(header, BorderLayout.NORTH);
      root.add(body, BorderLayout.CENTER);
      dialog.setContentPane(root);
      dialog.pack();
      dialog.setLocationRelativeTo(this);
      dialog.setVisible(true);
  }
  private void openManualWalkInDialog() {
      JDialog dialog = new JDialog(this, "Manual Entry", true);
      dialog.setUndecorated(true);
      dialog.setBackground(new Color(0, 0, 0, 0));
      JPanel root = createDashedPopupRoot(440, 330);
      root.setLayout(new BorderLayout(0, 10));
      JPanel header = createPopupHeader("Manual Entry", dialog);
      JPanel form = new JPanel(new GridBagLayout());
      form.setOpaque(false);
      JTextField txtName = new JTextField();
      JTextField txtSr = new JTextField();
      JTextField txtService = new JTextField("Medical Consultation");
      JComboBox<User> cmbProv = new JComboBox<>();
      JTextField txtReason = new JTextField();
      try {
          for (User u : fetchAllProviders()) {
              cmbProv.addItem(u);
          }
      } catch (SQLException ignored) {
      }
      cmbProv.addActionListener(e -> {
          User sel = (User) cmbProv.getSelectedItem();
          if (sel != null) {
              txtService.setText("DENTIST".equalsIgnoreCase(sel.getRole()) ? "Dental Check-Up" : "Medical Consultation");
          }
      });
      if (cmbProv.getItemCount() > 0) {
          User first = cmbProv.getItemAt(0);
          txtService.setText("DENTIST".equalsIgnoreCase(first.getRole()) ? "Dental Check-Up" : "Medical Consultation");
      }
      JPanel namePill = wrapFieldInPill(txtName, 290, 32, Color.WHITE, Color.WHITE, SwingConstants.LEFT);
      JPanel srPill   = wrapFieldInPill(txtSr, 290, 32, Color.WHITE, Color.WHITE, SwingConstants.LEFT);
      JPanel servPill = wrapFieldInPill(txtService, 290, 32, Color.WHITE, Color.WHITE, SwingConstants.LEFT);
      JPanel provPill = wrapComboInPill(cmbProv, 290, 32, Color.WHITE, Color.WHITE);
      JPanel reasPill = wrapFieldInPill(txtReason, 290, 32, Color.WHITE, Color.WHITE, SwingConstants.LEFT);
      GridBagConstraints gbc = new GridBagConstraints();
      gbc.insets = new Insets(5, 4, 5, 6);
      gbc.fill = GridBagConstraints.HORIZONTAL;
      gbc.gridy = 0;
      gbc.gridx = 0; gbc.weightx = 0.0;
      form.add(makePopupFieldLabel("Full Name:"), gbc);
      gbc.gridx = 1; gbc.weightx = 1.0;
      form.add(namePill, gbc);
      gbc.gridy = 1;
      gbc.gridx = 0; gbc.weightx = 0.0;
      form.add(makePopupFieldLabel("SR-code:"), gbc);
      gbc.gridx = 1; gbc.weightx = 1.0;
      form.add(srPill, gbc);
      gbc.gridy = 2;
      gbc.gridx = 0; gbc.weightx = 0.0;
      form.add(makePopupFieldLabel("Service:"), gbc);
      gbc.gridx = 1; gbc.weightx = 1.0;
      form.add(servPill, gbc);
      gbc.gridy = 3;
      gbc.gridx = 0; gbc.weightx = 0.0;
      form.add(makePopupFieldLabel("Provider:"), gbc);
      gbc.gridx = 1; gbc.weightx = 1.0;
      form.add(provPill, gbc);
      gbc.gridy = 4;
      gbc.gridx = 0; gbc.weightx = 0.0;
      form.add(makePopupFieldLabel("Reason:"), gbc);
      gbc.gridx = 1; gbc.weightx = 1.0;
      form.add(reasPill, gbc);
      JButton btnConfirm = createPopupBlushPill("Confirm", 390, 34);
      btnConfirm.addActionListener(e -> {
          String fullName = txtName.getText().trim();
          String srCode = txtSr.getText().trim();
          User prov = (User) cmbProv.getSelectedItem();
          String service = txtService.getText().trim();
          String reason = txtReason.getText().trim();
          if (fullName.isEmpty() || srCode.isEmpty() || prov == null || service.isEmpty() || reason.isEmpty()) {
              showStyledMessage("Please complete all<br>Manual Entry fields.");
              return;
          }
          try {
              boolean ok = appointmentManager.addWalkIn(
                  null, fullName, srCode, prov.getUserId(), service, reason
              );
              if (ok) {
                  dialog.dispose();
                  showStyledMessage("Walk-in patient added<br>to today's queue.");
                  loadAppointments();
              }
          } catch (SQLException ex) {
              showStyledMessage("Walk-in error:<br>" + ex.getMessage());
          }
      });
      root.add(header, BorderLayout.NORTH);
      root.add(form, BorderLayout.CENTER);
      root.add(btnConfirm, BorderLayout.SOUTH);
      dialog.setContentPane(root);
      dialog.getRootPane().setDefaultButton(btnConfirm);
      dialog.pack();
      dialog.setLocationRelativeTo(this);
      dialog.setVisible(true);
  }
  private void openRegisteredWalkInDialog() {
      JDialog dialog = new JDialog(this, "Select Registered Student", true);
      dialog.setUndecorated(true);
      dialog.setBackground(new Color(0, 0, 0, 0));
      JPanel root = createDashedPopupRoot(440, 290);
      root.setLayout(new BorderLayout(0, 10));
      JPanel header = createPopupHeader("Select Registered Student", dialog);
      JPanel form = new JPanel(new GridBagLayout());
      form.setOpaque(false);
      final Student[] foundStudent = {null};
      JTextField txtSearchSr = new JTextField();
      JTextField txtService = new JTextField("Medical Consultation");
      JComboBox<User> cmbProv = new JComboBox<>();
      JTextField txtReason = new JTextField();
      try {
          for (User u : fetchAllProviders()) {
              cmbProv.addItem(u);
          }
      } catch (SQLException ignored) {
      }
      cmbProv.addActionListener(e -> {
          User sel = (User) cmbProv.getSelectedItem();
          if (sel != null) {
              txtService.setText("DENTIST".equalsIgnoreCase(sel.getRole()) ? "Dental Check-Up" : "Medical Consultation");
          }
      });
      if (cmbProv.getItemCount() > 0) {
          User first = cmbProv.getItemAt(0);
          txtService.setText("DENTIST".equalsIgnoreCase(first.getRole()) ? "Dental Check-Up" : "Medical Consultation");
      }
      JPanel searchPill = new JPanel(new BorderLayout()) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              int h = getHeight();
              g2.setColor(Color.WHITE);
              g2.fillRoundRect(0, 0, getWidth(), h, h, h);
              g2.dispose();
          }
      };
      searchPill.setOpaque(false);
      searchPill.setPreferredSize(new Dimension(290, 32));
      txtSearchSr.setOpaque(false);
      txtSearchSr.setFont(new Font("Segoe UI", Font.BOLD, 13));
      txtSearchSr.setForeground(TEXT_DARK);
      txtSearchSr.setBorder(new EmptyBorder(2, 14, 2, 6));
      JButton btnSearch = new JButton(createMagnifierIcon(16));
      btnSearch.setContentAreaFilled(false);
      btnSearch.setBorderPainted(false);
      btnSearch.setFocusPainted(false);
      btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
      btnSearch.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Color.BLACK));
      btnSearch.setPreferredSize(new Dimension(38, 32));
      Runnable doLookup = () -> {
          String query = txtSearchSr.getText().trim();
          if (query.isEmpty()) {
              showStyledMessage("Enter an SR-Code<br>to search.");
              return;
          }
          try {
              for (Student s : userManager.getAllStudents()) {
                  if (s.getSrCode().equalsIgnoreCase(query) || txtSearchSr.getText().contains(s.getSrCode())) {
                      foundStudent[0] = s;
                      txtSearchSr.setText(s.getSrCode() + " - " + s.getFullName());
                      return;
                  }
              }
              foundStudent[0] = null;
              showStyledMessage("No registered student found<br>with SR-Code: " + query);
          } catch (SQLException ex) {
              showStyledMessage("Search error:<br>" + ex.getMessage());
          }
      };
      btnSearch.addActionListener(e -> doLookup.run());
      txtSearchSr.addActionListener(e -> doLookup.run());
      searchPill.add(txtSearchSr, BorderLayout.CENTER);
      searchPill.add(btnSearch, BorderLayout.EAST);
      JPanel servPill = wrapFieldInPill(txtService, 290, 32, Color.WHITE, Color.WHITE, SwingConstants.LEFT);
      JPanel provPill = wrapComboInPill(cmbProv, 290, 32, Color.WHITE, Color.WHITE);
      JPanel reasPill = wrapFieldInPill(txtReason, 290, 32, Color.WHITE, Color.WHITE, SwingConstants.LEFT);
      GridBagConstraints gbc = new GridBagConstraints();
      gbc.insets = new Insets(5, 4, 5, 6);
      gbc.fill = GridBagConstraints.HORIZONTAL;
      gbc.gridy = 0;
      gbc.gridx = 0; gbc.weightx = 0.0;
      form.add(makePopupFieldLabel("SR-code:"), gbc);
      gbc.gridx = 1; gbc.weightx = 1.0;
      form.add(searchPill, gbc);
      gbc.gridy = 1;
      gbc.gridx = 0; gbc.weightx = 0.0;
      form.add(makePopupFieldLabel("Service:"), gbc);
      gbc.gridx = 1; gbc.weightx = 1.0;
      form.add(servPill, gbc);
      gbc.gridy = 2;
      gbc.gridx = 0; gbc.weightx = 0.0;
      form.add(makePopupFieldLabel("Provider:"), gbc);
      gbc.gridx = 1; gbc.weightx = 1.0;
      form.add(provPill, gbc);
      gbc.gridy = 3;
      gbc.gridx = 0; gbc.weightx = 0.0;
      form.add(makePopupFieldLabel("Reason:"), gbc);
      gbc.gridx = 1; gbc.weightx = 1.0;
      form.add(reasPill, gbc);
      JButton btnCreate = createPopupBlushPill("Create", 390, 34);
      btnCreate.addActionListener(e -> {
          if (foundStudent[0] == null) {
              doLookup.run();
              if (foundStudent[0] == null) return;
          }
          User prov = (User) cmbProv.getSelectedItem();
          String service = txtService.getText().trim();
          String reason = txtReason.getText().trim();
          if (prov == null || service.isEmpty() || reason.isEmpty()) {
              showStyledMessage("Please enter Service<br>and Reason.");
              return;
          }
          try {
              Student s = foundStudent[0];
              boolean ok = appointmentManager.addWalkIn(
                  s.getUserId(), s.getFullName(), s.getSrCode(), prov.getUserId(), service, reason
              );
              if (ok) {
                  dialog.dispose();
                  showStyledMessage("Registered student added<br>to today's walk-in queue.");
                  loadAppointments();
              }
          } catch (SQLException ex) {
              showStyledMessage("Walk-in error:<br>" + ex.getMessage());
          }
      });
      root.add(header, BorderLayout.NORTH);
      root.add(form, BorderLayout.CENTER);
      root.add(btnCreate, BorderLayout.SOUTH);
      dialog.setContentPane(root);
      dialog.getRootPane().setDefaultButton(btnCreate);
      dialog.pack();
      dialog.setLocationRelativeTo(this);
      dialog.setVisible(true);
  }
// =========================================================================
  // CUSTOM "Message!" & "Confirm!" POPUPS
  // =========================================================================
  private void showStyledMessage(String htmlMessage) {
      JDialog dialog = new JDialog(this, "Message!", true);
      dialog.setUndecorated(true);
      dialog.setBackground(new Color(0, 0, 0, 0));
      JPanel root = createDashedPopupRoot(430, 200);
      root.setLayout(new BorderLayout(0, 10));
      JPanel header = createPopupHeader("Message!", dialog);
      JPanel messageCard = new JPanel(new GridBagLayout()) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              g2.setColor(POPUP_INNER_WHT);
              g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
              g2.dispose();
          }
      };
      messageCard.setOpaque(false);
      messageCard.setBorder(new EmptyBorder(10, 16, 10, 16));
      JLabel lblMsg = new JLabel(
          "<html><div style='text-align:center;'>" + htmlMessage + "</div></html>",
          SwingConstants.CENTER
      );
      lblMsg.setFont(new Font("Segoe UI", Font.BOLD, 16));
      lblMsg.setForeground(BSU_CRIMSON);
      messageCard.add(lblMsg);
      JButton btnOk = createPopupBlushPill("OK", 380, 34);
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
  private boolean showStyledConfirm(String htmlMessage) {
      final boolean[] confirmed = {false};
      JDialog dialog = new JDialog(this, "Confirm!", true);
      dialog.setUndecorated(true);
      dialog.setBackground(new Color(0, 0, 0, 0));
      JPanel root = createDashedPopupRoot(430, 200);
      root.setLayout(new BorderLayout(0, 10));
      JPanel header = createPopupHeader("Confirm!", dialog);
      JPanel messageCard = new JPanel(new GridBagLayout()) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              g2.setColor(POPUP_INNER_WHT);
              g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
              g2.dispose();
          }
      };
      messageCard.setOpaque(false);
      messageCard.setBorder(new EmptyBorder(10, 16, 10, 16));
      JLabel lblMsg = new JLabel(
          "<html><div style='text-align:center;'>" + htmlMessage + "</div></html>",
          SwingConstants.CENTER
      );
      lblMsg.setFont(new Font("Segoe UI", Font.BOLD, 16));
      lblMsg.setForeground(BSU_CRIMSON);
      messageCard.add(lblMsg);
      JPanel btnRow = new JPanel(new GridLayout(1, 2, 12, 0));
      btnRow.setOpaque(false);
      JButton btnYes = createPopupBlushPill("Yes", 180, 34);
      btnYes.addActionListener(e -> {
          confirmed[0] = true;
          dialog.dispose();
      });
      JButton btnNo = createPopupBlushPill("No", 180, 34);
      btnNo.addActionListener(e -> dialog.dispose());
      btnRow.add(btnYes);
      btnRow.add(btnNo);
      root.add(header, BorderLayout.NORTH);
      root.add(messageCard, BorderLayout.CENTER);
      root.add(btnRow, BorderLayout.SOUTH);
      dialog.setContentPane(root);
      dialog.getRootPane().setDefaultButton(btnYes);
      dialog.pack();
      dialog.setLocationRelativeTo(this);
      dialog.setVisible(true);
      return confirmed[0];
  }
  // =========================================================================
  // DATA LOADING & ACTIONS (Appointments, Schedules, Announcements)
  // =========================================================================
  private void loadProviders() {
      cmbSchedProvider.removeAllItems();
      try {
          for (User u : fetchAllProviders()) {
              cmbSchedProvider.addItem(u);
          }
      } catch (SQLException ex) {
          showStyledMessage("Error loading providers:<br>" + ex.getMessage());
      }
  }
  private void loadAppointments() {
      apptModel.setRowCount(0);
      allAppointments.clear();
      String filter = (String) cmbStatusFilter.getSelectedItem();
      try {
          for (Appointment a : appointmentManager.getAppointmentsByStatus(filter)) {
              allAppointments.add(a);
              String formattedTime = a.getAppointmentTime() != null
                  ? a.getAppointmentTime().toLocalTime().format(DateTimeFormatter.ofPattern("hh:mm a"))
                  : "";
              apptModel.addRow(new Object[]{
                  a.getDisplayStudentSrCode(),
                  a.getDisplayStudentName(),
                  a.getProviderName(),
                  a.getServiceType(),
                  a.getAppointmentDate(),
                  formattedTime,
                  a.getReason(),
                  a.getStatus()
              });
          }
      } catch (SQLException ex) {
          showStyledMessage("Error loading appointments:<br>" + ex.getMessage());
      }
  }
  private void selectRowsByStatus(String targetStatus) {
      apptTable.clearSelection();
      int count = 0;
      for (int i = 0; i < apptModel.getRowCount(); i++) {
          String status = String.valueOf(apptModel.getValueAt(i, 7));
          if (targetStatus.equalsIgnoreCase(status)) {
              apptTable.addRowSelectionInterval(i, i);
              count++;
          }
      }
      if (count == 0) {
          showStyledMessage("No " + targetStatus + "<br>records found.");
      }
  }
  private void deleteRowsByStatus(String targetStatus) {
      int[] selectedRows = apptTable.getSelectedRows();
      List<Integer> idsToDelete = new ArrayList<>();
      for (int viewRow : selectedRows) {
          int modelRow = apptTable.convertRowIndexToModel(viewRow);
          Appointment a = allAppointments.get(modelRow);
          if (targetStatus.equalsIgnoreCase(a.getStatus())) {
              idsToDelete.add(a.getAppointmentId());
          }
      }
      if (idsToDelete.isEmpty()) {
          showStyledMessage("Select " + targetStatus + " rows first<br>(or click Select All " + targetStatus + ").");
          return;
      }
      if (!showStyledConfirm("Delete " + idsToDelete.size() + " " + targetStatus + "<br>record(s) permanently?")) {
          return;
      }
      try {
          int deleted = appointmentManager.deleteAppointmentsByStatuses(
              idsToDelete, Collections.singletonList(targetStatus)
          );
          showStyledMessage("Deleted " + deleted + " " + targetStatus + "<br>record(s).");
          loadAppointments();
      } catch (SQLException ex) {
          showStyledMessage("Delete error:<br>" + ex.getMessage());
      }
  }
  private void updateSelectedAppointmentStatus(String newStatus) {
      int[] selectedRows = apptTable.getSelectedRows();
      if (selectedRows.length == 0) {
          showStyledMessage("Select A Patient<br>Row First!");
          return;
      }
      int updated = 0;
      try {
          for (int viewRow : selectedRows) {
              int modelRow = apptTable.convertRowIndexToModel(viewRow);
              Appointment a = allAppointments.get(modelRow);
              if (appointmentManager.updateStatus(a.getAppointmentId(), newStatus)) {
                  updated++;
              }
          }
          showStyledMessage("Updated " + updated + " record(s)<br>to " + newStatus + ".");
          loadAppointments();
      } catch (SQLException ex) {
          showStyledMessage("Update error:<br>" + ex.getMessage());
      }
  }
  private void cancelSelectedAppointments() {
      int[] selectedRows = apptTable.getSelectedRows();
      if (selectedRows.length == 0) {
          showStyledMessage("Select A Patient<br>Row First!");
          return;
      }
      if (!showStyledConfirm("Cancel selected appointment(s)<br>and release time slots?")) return;
      int cancelled = 0;
      try {
          for (int viewRow : selectedRows) {
              int modelRow = apptTable.convertRowIndexToModel(viewRow);
              Appointment a = allAppointments.get(modelRow);
              if (appointmentManager.cancelAndReleaseSlot(a.getAppointmentId())) {
                  cancelled++;
              }
          }
          showStyledMessage("Cancelled " + cancelled + " record(s)<br>and released slots.");
          loadAppointments();
          loadSchedules();
      } catch (SQLException ex) {
          showStyledMessage("Cancel error:<br>" + ex.getMessage());
      }
  }
// =========================================================================
  // DAILY COMPLETED APPOINTMENTS: DOWNLOAD CSV & PRINT LOGBOOK
  // =========================================================================
  private void openDailyCompletedReportDialog() {
      JDialog dialog = new JDialog(this, "Daily Completed Report", true);
      dialog.setUndecorated(true);
      dialog.setBackground(new Color(0, 0, 0, 0));
      JPanel root = createDashedPopupRoot(450, 235);
      root.setLayout(new BorderLayout(0, 10));
      JPanel header = createPopupHeader("Daily Completed Report", dialog);
      JPanel body = new JPanel();
      body.setOpaque(false);
      body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
      JPanel infoCard = new JPanel(new BorderLayout(8, 6)) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              g2.setColor(POPUP_INNER_WHT);
              g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
              g2.dispose();
          }
      };
      infoCard.setOpaque(false);
      infoCard.setBorder(new EmptyBorder(10, 16, 10, 16));
      infoCard.setMaximumSize(new Dimension(410, 92));
      JLabel lblDesc = new JLabel(
          "<html><center>Export or print all <b>COMPLETED</b> appointments<br>for a specific date before deleting records:</center></html>",
          SwingConstants.CENTER
      );
      lblDesc.setFont(new Font("Segoe UI", Font.BOLD, 13));
      lblDesc.setForeground(BSU_CRIMSON);
      JPanel dateRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
      dateRow.setOpaque(false);
      JLabel lblDate = new JLabel("Date (YYYY-MM-DD):");
      lblDate.setFont(new Font("Segoe UI", Font.BOLD, 13));
      lblDate.setForeground(TEXT_DARK);
      JTextField txtReportDate = new JTextField(LocalDate.now().toString());
      JPanel datePill = wrapFieldInPill(txtReportDate, 145, 30, PILL_BLUSH, Color.BLACK, SwingConstants.CENTER);
      dateRow.add(lblDate);
      dateRow.add(datePill);
      infoCard.add(lblDesc, BorderLayout.NORTH);
      infoCard.add(dateRow, BorderLayout.SOUTH);
      JButton btnDownloadCsv = createPopupBlushPill("Download CSV Copy (Excel)", 410, 34);
      btnDownloadCsv.addActionListener(e -> {
          List<Appointment> completed = fetchCompletedForDate(txtReportDate.getText().trim());
          if (completed == null) return;
          if (completed.isEmpty()) {
              showStyledMessage("No COMPLETED appointments found<br>on <b>" + txtReportDate.getText().trim() + "</b>.");
              return;
          }
          dialog.dispose();
          exportCompletedToCsv(txtReportDate.getText().trim(), completed);
      });
      JButton btnPrintReport = createPopupBlushPill("Print / Save as PDF", 410, 34);
      btnPrintReport.addActionListener(e -> {
          List<Appointment> completed = fetchCompletedForDate(txtReportDate.getText().trim());
          if (completed == null) return;
          if (completed.isEmpty()) {
              showStyledMessage("No COMPLETED appointments found<br>on <b>" + txtReportDate.getText().trim() + "</b>.");
              return;
          }
          dialog.dispose();
          printCompletedTable(txtReportDate.getText().trim(), completed);
      });
      body.add(infoCard);
      body.add(Box.createVerticalStrut(8));
      body.add(btnDownloadCsv);
      body.add(Box.createVerticalStrut(8));
      body.add(btnPrintReport);
      root.add(header, BorderLayout.NORTH);
      root.add(body, BorderLayout.CENTER);
      dialog.setContentPane(root);
      dialog.pack();
      dialog.setLocationRelativeTo(this);
      dialog.setVisible(true);
  }
  private List<Appointment> fetchCompletedForDate(String dateText) {
      Date targetDate;
      try {
          targetDate = Date.valueOf(dateText);
      } catch (IllegalArgumentException ex) {
          showStyledMessage("Enter a valid date<br>(YYYY-MM-DD).");
          return null;
      }
      List<Appointment> matches = new ArrayList<>();
      try {
          for (Appointment a : appointmentManager.getAppointmentsByStatus("COMPLETED")) {
              if (targetDate.equals(a.getAppointmentDate())) {
                  matches.add(a);
              }
          }
      } catch (SQLException ex) {
          showStyledMessage("Error fetching completed records:<br>" + ex.getMessage());
          return null;
      }
      return matches;
  }
  private void exportCompletedToCsv(String dateText, List<Appointment> records) {
      final File[] chosenFile = {null};
      JDialog dialog = new JDialog(this, "Save Completed Appointments Copy", true);
      dialog.setUndecorated(true);
      dialog.setBackground(new Color(0, 0, 0, 0));
      JPanel root = createDashedPopupRoot(540, 420);
      root.setLayout(new BorderLayout(0, 10));
      JPanel header = createPopupHeader("Save Completed Appointments Copy", dialog);
      JPanel innerCard = new JPanel(new BorderLayout()) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              g2.setColor(POPUP_INNER_WHT);
              g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
              g2.dispose();
          }
      };
      innerCard.setOpaque(false);
      innerCard.setBorder(new EmptyBorder(12, 14, 12, 14));
      JFileChooser chooser = new JFileChooser();
      chooser.setDialogType(JFileChooser.SAVE_DIALOG);
      chooser.setSelectedFile(new File("BSU_Clinic_Completed_" + dateText + ".csv"));
      chooser.setControlButtonsAreShown(false); // Hide default gray Save/Cancel buttons
      applyBsuThemeToChooser(chooser);
      innerCard.add(chooser, BorderLayout.CENTER);
      JPanel btnRow = new JPanel(new GridLayout(1, 2, 14, 0));
      btnRow.setOpaque(false);
      JButton btnSave = createPopupBlushPill("Save CSV", 240, 34);
      btnSave.addActionListener(e -> {
          chooser.approveSelection();
          chosenFile[0] = chooser.getSelectedFile();
          dialog.dispose();
      });
      JButton btnCancel = createPopupBlushPill("Cancel", 240, 34);
      btnCancel.addActionListener(e -> dialog.dispose());
      btnRow.add(btnSave);
      btnRow.add(btnCancel);
      root.add(header, BorderLayout.NORTH);
      root.add(innerCard, BorderLayout.CENTER);
      root.add(btnRow, BorderLayout.SOUTH);
      dialog.setContentPane(root);
      dialog.getRootPane().setDefaultButton(btnSave);
      dialog.pack();
      dialog.setLocationRelativeTo(this);
      dialog.setVisible(true);
      if (chosenFile[0] == null) {
          return;
      }
      File file = chosenFile[0];
      if (!file.getName().toLowerCase().endsWith(".csv")) {
          file = new File(file.getAbsolutePath() + ".csv");
      }
      DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("hh:mm a");
      try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
          pw.println("BSU Lipa Campus Clinic - Completed Appointments Report");
          pw.println("Date:," + dateText + ",Total Patients:," + records.size());
          pw.println();
          pw.println("No.,SR-Code,Student Name,Provider,Service,Date,Time,Reason,Status");
          int no = 1;
          for (Appointment a : records) {
              String timeStr = a.getAppointmentTime() != null
                  ? a.getAppointmentTime().toLocalTime().format(timeFmt)
                  : "";
              pw.printf("%d,%s,%s,%s,%s,%s,%s,%s,%s%n",
                  no++,
                  escapeCsv(a.getDisplayStudentSrCode()),
                  escapeCsv(a.getDisplayStudentName()),
                  escapeCsv(a.getProviderName()),
                  escapeCsv(a.getServiceType()),
                  a.getAppointmentDate(),
                  escapeCsv(timeStr),
                  escapeCsv(a.getReason()),
                  escapeCsv(a.getStatus())
              );
          }
          showStyledMessage("Saved <b>" + records.size() + "</b> completed record(s) to:<br>" + file.getName());
      } catch (IOException ex) {
          showStyledMessage("File save error:<br>" + ex.getMessage());
      }
  }
  private void applyBsuThemeToChooser(Container container) {
      for (Component comp : container.getComponents()) {
          if (comp instanceof JPanel || comp instanceof JScrollPane || comp instanceof JViewport) {
              comp.setBackground(POPUP_INNER_WHT);
          } else if (comp instanceof JLabel lbl) {
              lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
              lbl.setForeground(DARK_MAROON);
          } else if (comp instanceof JTextField tf) {
              tf.setFont(new Font("Segoe UI", Font.BOLD, 12));
              tf.setForeground(TEXT_DARK);
              tf.setBackground(Color.WHITE);
              tf.setBorder(BorderFactory.createCompoundBorder(
                  BorderFactory.createLineBorder(ROW_PILL_BORDER, 1),
                  new EmptyBorder(4, 8, 4, 8)
              ));
          } else if (comp instanceof JComboBox<?> cb) {
              cb.setFont(new Font("Segoe UI", Font.BOLD, 12));
              cb.setForeground(TEXT_DARK);
              cb.setBackground(PILL_BLUSH);
          } else if (comp instanceof JButton btn) {
              btn.setBackground(PILL_BLUSH);
              btn.setForeground(DARK_MAROON);
              btn.setFocusPainted(false);
          } else if (comp instanceof JList<?> list) {
              list.setFont(new Font("Segoe UI", Font.PLAIN, 12));
              list.setBackground(Color.WHITE);
              list.setSelectionBackground(BSU_CRIMSON);
              list.setSelectionForeground(Color.WHITE);
          }
          if (comp instanceof Container child) {
              applyBsuThemeToChooser(child);
          }
      }
  }
  private String escapeCsv(String val) {
      if (val == null) return "";
      String clean = val.replace("\"", "\"\"");
      return "\"" + clean + "\"";
  }
  private void printCompletedTable(String dateText, List<Appointment> records) {
      DefaultTableModel printModel = new DefaultTableModel(
          new String[]{"#", "SR-Code", "Student Name", "Provider", "Service", "Time", "Reason"}, 0
      ) {
          @Override
          public boolean isCellEditable(int row, int column) {
              return false;
          }
      };
      DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("hh:mm a");
      int no = 1;
      for (Appointment a : records) {
          String timeStr = a.getAppointmentTime() != null
              ? a.getAppointmentTime().toLocalTime().format(timeFmt)
              : "";
          printModel.addRow(new Object[]{
              no++,
              a.getDisplayStudentSrCode(),
              a.getDisplayStudentName(),
              a.getProviderName(),
              a.getServiceType(),
              timeStr,
              a.getReason()
          });
      }
      // 1. Clean B&W Printable Table (Used for the actual paper/PDF output)
      JTable printableTable = new JTable(printModel);
      printableTable.setFont(new Font("Segoe UI", Font.PLAIN, 10));
      printableTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 10));
      printableTable.setRowHeight(22);
      printableTable.setGridColor(Color.LIGHT_GRAY);
      printableTable.setShowGrid(true);
      int[] widths = {28, 75, 145, 125, 110, 68, 150};
      for (int i = 0; i < widths.length; i++) {
          printableTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
      }
      printableTable.setSize(printableTable.getPreferredSize());
      printableTable.getTableHeader().setSize(printableTable.getTableHeader().getPreferredSize());
      // 2. BSU Red Spartan Print Preview Modal
      JDialog dialog = new JDialog(this, "Print Completed Report", true);
      dialog.setUndecorated(true);
      dialog.setBackground(new Color(0, 0, 0, 0));
      JPanel root = createDashedPopupRoot(740, 460);
      root.setLayout(new BorderLayout(0, 10));
      JPanel header = createPopupHeader("Print Preview - Daily Completed Logbook", dialog);
      JPanel previewCard = new JPanel(new BorderLayout(0, 10)) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              g2.setColor(POPUP_INNER_WHT);
              g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
              g2.dispose();
          }
      };
      previewCard.setOpaque(false);
      previewCard.setBorder(new EmptyBorder(12, 16, 12, 16));
      // Top Report Banner + Printer Selector
      JPanel topControls = new JPanel(new BorderLayout(10, 6));
      topControls.setOpaque(false);
      JLabel lblReportBanner = new JLabel(
          "<html><b style='color:#C0212A; font-size:13px;'>BSU Lipa Campus Clinic</b> — Completed Appointments (<b>" + dateText + "</b>) | Total: <b>" + records.size() + "</b></html>"
      );
      JPanel printerBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
      printerBar.setOpaque(false);
      JLabel lblPrinter = new JLabel("Printer:");
      lblPrinter.setFont(new Font("Segoe UI", Font.BOLD, 13));
      lblPrinter.setForeground(DARK_MAROON);
      PrintService[] services = PrintServiceLookup.lookupPrintServices(null, null);
      PrintService defaultService = PrintServiceLookup.lookupDefaultPrintService();
      JComboBox<String> cmbPrinters = new JComboBox<>();
      int defaultIdx = 0;
      for (int i = 0; i < services.length; i++) {
          cmbPrinters.addItem(services[i].getName());
          if (defaultService != null && services[i].getName().equals(defaultService.getName())) {
              defaultIdx = i;
          }
      }
      if (cmbPrinters.getItemCount() > 0) {
          cmbPrinters.setSelectedIndex(defaultIdx);
      }
      JPanel printerPill = wrapComboInPill(cmbPrinters, 320, 32, PILL_BLUSH, ROW_PILL_BORDER);
      JLabel lblCopies = new JLabel("Copies:");
      lblCopies.setFont(new Font("Segoe UI", Font.BOLD, 13));
      lblCopies.setForeground(DARK_MAROON);
      JTextField txtCopies = new JTextField("1");
      JPanel copiesPill = wrapFieldInPill(txtCopies, 54, 32, PILL_BLUSH, ROW_PILL_BORDER, SwingConstants.CENTER);
      printerBar.add(lblPrinter);
      printerBar.add(printerPill);
      printerBar.add(lblCopies);
      printerBar.add(copiesPill);
      topControls.add(lblReportBanner, BorderLayout.NORTH);
      topControls.add(printerBar, BorderLayout.SOUTH);
      // Styled BSU Preview Table
      JTable previewTable = new JTable(printModel);
      stylePillTable(previewTable, -1);
      previewTable.setRowHeight(38);
      previewTable.getColumnModel().getColumn(0).setPreferredWidth(35);
      previewTable.getColumnModel().getColumn(1).setPreferredWidth(85);
      previewTable.getColumnModel().getColumn(2).setPreferredWidth(145);
      previewTable.getColumnModel().getColumn(3).setPreferredWidth(120);
      previewTable.getColumnModel().getColumn(4).setPreferredWidth(115);
      previewTable.getColumnModel().getColumn(5).setPreferredWidth(75);
      previewTable.getColumnModel().getColumn(6).setPreferredWidth(135);
      JScrollPane scroll = new JScrollPane(previewTable);
      scroll.setBorder(BorderFactory.createEmptyBorder());
      scroll.getViewport().setBackground(POPUP_INNER_WHT);
      previewCard.add(topControls, BorderLayout.NORTH);
      previewCard.add(scroll, BorderLayout.CENTER);
      // Bottom BSU Action Buttons
      JPanel btnRow = new JPanel(new GridLayout(1, 2, 16, 0));
      btnRow.setOpaque(false);
      JButton btnPrintNow = createPopupBlushPill("Print / Save PDF Now", 340, 36);
      JButton btnCancel = createPopupBlushPill("Cancel", 340, 36);
      btnCancel.addActionListener(e -> dialog.dispose());
      btnPrintNow.addActionListener(e -> {
          if (services.length == 0) {
              showStyledMessage("No printers or PDF writers<br>found on this computer.");
              return;
          }
          int copies = 1;
          try {
              copies = Math.max(1, Integer.parseInt(txtCopies.getText().trim()));
          } catch (NumberFormatException ex) {
              showStyledMessage("Enter a valid number<br>of copies (e.g., 1).");
              return;
          }
          PrintService chosenService = services[Math.max(0, cmbPrinters.getSelectedIndex())];
          dialog.dispose();
          try {
              PrinterJob job = PrinterJob.getPrinterJob();
              job.setPrintService(chosenService);
              job.setJobName("BSU_Clinic_Completed_" + dateText);
              String prettyDate = LocalDate.parse(dateText)
                  .format(DateTimeFormatter.ofPattern("MMMM dd, yyyy"));
              MessageFormat ftr = new MessageFormat(
                  "Total Completed: " + records.size() + "   |   Page {0,number,integer}"
              );
              java.awt.print.Printable tablePrintable =
                  printableTable.getPrintable(JTable.PrintMode.FIT_WIDTH, null, ftr);
              job.setPrintable((graphics, pageFormat, pageIndex) -> {
                  Graphics2D g2 = (Graphics2D) graphics.create();
                  double imgX = pageFormat.getImageableX();
                  double imgY = pageFormat.getImageableY();
                  double imgW = pageFormat.getImageableWidth();
                  double imgH = pageFormat.getImageableHeight();
                  // Line 1: Main Title (Centered)
                  g2.setColor(Color.BLACK);
                  g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                  FontMetrics fmTitle = g2.getFontMetrics();
                  String line1 = "BSU Lipa Campus Clinic - Completed Appointments";
                  int x1 = (int) (imgX + (imgW - fmTitle.stringWidth(line1)) / 2.0);
                  int y1 = (int) (imgY + fmTitle.getAscent());
                  g2.drawString(line1, x1, y1);
                  // Line 2: Date Subtitle right below Title (Centered)
                  g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                  FontMetrics fmSub = g2.getFontMetrics();
                  String line2 = "Date: " + prettyDate;
                  int x2 = (int) (imgX + (imgW - fmSub.stringWidth(line2)) / 2.0);
                  int y2 = y1 + fmSub.getHeight() + 3;
                  g2.drawString(line2, x2, y2);
                  g2.dispose();
                  // Shift table down cleanly below the two-line header
                  double headerOffset = (y2 - imgY) + 12;
                  java.awt.print.PageFormat shiftedFormat = (java.awt.print.PageFormat) pageFormat.clone();
                  java.awt.print.Paper paper = shiftedFormat.getPaper();
                  if (shiftedFormat.getOrientation() == java.awt.print.PageFormat.PORTRAIT) {
                      paper.setImageableArea(
                          paper.getImageableX(),
                          paper.getImageableY() + headerOffset,
                          paper.getImageableWidth(),
                          Math.max(100, paper.getImageableHeight() - headerOffset)
                      );
                  } else {
                      paper.setImageableArea(
                          paper.getImageableX() + headerOffset,
                          paper.getImageableY(),
                          Math.max(100, paper.getImageableWidth() - headerOffset),
                          paper.getImageableHeight()
                      );
                  }
                  shiftedFormat.setPaper(paper);
                  return tablePrintable.print(graphics, shiftedFormat, pageIndex);
              });
              PrintRequestAttributeSet attrs = new HashPrintRequestAttributeSet();
              attrs.add(new Copies(copies));
              job.print(attrs);
              showStyledMessage("Completed report for <b>" + dateText + "</b><br>sent to <b>" + chosenService.getName() + "</b>!");
          } catch (PrinterException ex) {
              showStyledMessage("Print error:<br>" + ex.getMessage());
          }
      });
      btnRow.add(btnPrintNow);
      btnRow.add(btnCancel);
      root.add(header, BorderLayout.NORTH);
      root.add(previewCard, BorderLayout.CENTER);
      root.add(btnRow, BorderLayout.SOUTH);
      dialog.setContentPane(root);
      dialog.getRootPane().setDefaultButton(btnPrintNow);
      dialog.pack();
      dialog.setLocationRelativeTo(this);
      dialog.setVisible(true);
  }
  private void handleGenerateSlots() {
      User provider = (User) cmbSchedProvider.getSelectedItem();
      if (provider == null) return;
      try {
          Date date = Date.valueOf(txtSchedDate.getText().trim());
          LocalTime openTime = LocalTime.parse(txtStartTime.getText().trim());
          LocalTime closeTime = LocalTime.parse(txtEndTime.getText().trim());
          int interval = Integer.parseInt(txtInterval.getText().trim());
          int created = appointmentManager.generateIntervalSlots(
              provider.getUserId(), date, openTime, closeTime, interval
          );
          if (created == -1) {
              showStyledMessage("Slots already exist for<br>" + provider.getFullName() + " on " + date + ".");
          } else {
              showStyledMessage("Generated " + created + " time slot(s)<br>for " + provider.getFullName() + ".");
              loadSchedules();
          }
      } catch (Exception ex) {
          showStyledMessage("Invalid schedule input:<br>" + ex.getMessage());
      }
  }
  private void handleBlockDate() {
      User provider = (User) cmbSchedProvider.getSelectedItem();
      if (provider == null) return;
      try {
          Date date = Date.valueOf(txtSchedDate.getText().trim());
          if (!showStyledConfirm("Block all available slots for<br>" + provider.getFullName() + " on " + date + "?")) {
              return;
          }
          int blocked = appointmentManager.blockDateForProvider(provider.getUserId(), date);
          showStyledMessage("Blocked " + blocked + " slot(s)<br>on " + date + ".");
          loadSchedules();
      } catch (Exception ex) {
          showStyledMessage("Block date error:<br>" + ex.getMessage());
      }
  }
  private void loadSchedules() {
      schedModel.setRowCount(0);
      rawScheduleRows.clear();
      try {
          for (Object[] row : appointmentManager.getAllSchedules()) {
              rawScheduleRows.add(row);
              String startStr = row[4] != null
                  ? ((Time) row[4]).toLocalTime().format(DateTimeFormatter.ofPattern("hh:mm a"))
                  : "";
              String endStr = row[5] != null
                  ? ((Time) row[5]).toLocalTime().format(DateTimeFormatter.ofPattern("hh:mm a"))
                  : "";
              schedModel.addRow(new Object[]{
                  row[0],
                  row[1],
                  row[2],
                  row[3],
                  startStr,
                  endStr,
                  row[6]
              });
          }
      } catch (SQLException ex) {
          showStyledMessage("Error loading schedules:<br>" + ex.getMessage());
      }
  }
  private void handleDeleteSlot() {
      int[] selectedRows = schedTable.getSelectedRows();
      if (selectedRows.length == 0) {
          showStyledMessage("Select one or more schedule<br>rows to delete first.");
          return;
      }
      if (selectedRows.length > 1) {
          if (!showStyledConfirm("Delete <b>" + selectedRows.length + "</b> selected<br>schedule slot(s)?")) {
              return;
          }
      }
      int deleted = 0;
      String lastError = null;
      for (int viewRow : selectedRows) {
          int modelRow = schedTable.convertRowIndexToModel(viewRow);
          Object[] row = rawScheduleRows.get(modelRow);
          int providerId = (Integer) row[0];
          Date date = (Date) row[3];
          Time startTime = (Time) row[4];
          try {
              if (appointmentManager.deleteScheduleSlot(providerId, date, startTime)) {
                  deleted++;
              }
          } catch (SQLException ex) {
              lastError = ex.getMessage();
          }
      }
      if (deleted > 0) {
          String msg = "Deleted <b>" + deleted + "</b> schedule slot(s).";
          if (lastError != null) {
              msg += "<br><small>(" + lastError + ")</small>";
          }
          showStyledMessage(msg);
          loadSchedules();
      } else if (lastError != null) {
          showStyledMessage("Cannot delete slot(s):<br>" + lastError);
      }
  }
  private void handleDeleteWholeDate() {
      String dateText = txtSchedDate.getText().trim();
      Date date;
      try {
          date = Date.valueOf(dateText);
      } catch (IllegalArgumentException ex) {
          showStyledMessage("Type a valid Date (YYYY-MM-DD)<br>in the Date box above first.");
          return;
      }
      User selectedProv = (User) cmbSchedProvider.getSelectedItem();
      JDialog dialog = new JDialog(this, "Delete Date Schedule", true);
      dialog.setUndecorated(true);
      dialog.setBackground(new Color(0, 0, 0, 0));
      JPanel root = createDashedPopupRoot(450, 210);
      root.setLayout(new BorderLayout(0, 10));
      JPanel header = createPopupHeader("Delete Whole Day Schedule", dialog);
      JPanel body = new JPanel();
      body.setOpaque(false);
      body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
      JPanel promptPill = new JPanel(new GridBagLayout()) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              g2.setColor(POPUP_INNER_WHT);
              g2.fillRoundRect(0, 0, getWidth(), getHeight(), 26, 26);
              g2.dispose();
          }
      };
      promptPill.setOpaque(false);
      promptPill.setPreferredSize(new Dimension(400, 34));
      promptPill.setMaximumSize(new Dimension(400, 34));
      JLabel lblPrompt = new JLabel("Delete all slots on " + date + " for:");
      lblPrompt.setFont(new Font("Segoe UI", Font.BOLD, 15));
      lblPrompt.setForeground(BSU_CRIMSON);
      promptPill.add(lblPrompt);
      String provLabel = (selectedProv != null)
          ? selectedProv.getFullName() + " Only"
          : "Selected Provider Only";
      JButton btnProvOnly = createPopupBlushPill(provLabel, 400, 34);
      btnProvOnly.addActionListener(e -> {
          if (selectedProv == null) return;
          dialog.dispose();
          try {
              int removed = appointmentManager.deleteSchedulesByDate(selectedProv.getUserId(), date);
              if (removed == 0) {
                  showStyledMessage("No slots found for " + selectedProv.getFullName() + "<br>on " + date + ".");
              } else {
                  showStyledMessage("Deleted <b>" + removed + "</b> slot(s) for<br>" + selectedProv.getFullName() + " on " + date + ".");
                  loadSchedules();
              }
          } catch (SQLException ex) {
              showStyledMessage(ex.getMessage());
          }
      });
      JButton btnAllProvs = createPopupBlushPill("All Providers on " + date, 400, 34);
      btnAllProvs.addActionListener(e -> {
          dialog.dispose();
          try {
              int removed = appointmentManager.deleteSchedulesByDate(null, date);
              if (removed == 0) {
                  showStyledMessage("No slots found for any provider<br>on " + date + ".");
              } else {
                  showStyledMessage("Deleted <b>" + removed + "</b> slot(s) across<br>all providers on " + date + ".");
                  loadSchedules();
              }
          } catch (SQLException ex) {
              showStyledMessage(ex.getMessage());
          }
      });
      body.add(promptPill);
      body.add(Box.createVerticalStrut(10));
      body.add(btnProvOnly);
      body.add(Box.createVerticalStrut(10));
      body.add(btnAllProvs);
      root.add(header, BorderLayout.NORTH);
      root.add(body, BorderLayout.CENTER);
      dialog.setContentPane(root);
      dialog.pack();
      dialog.setLocationRelativeTo(this);
      dialog.setVisible(true);
  }
  private void loadAnnouncements() {
      annModel.setRowCount(0);
      announcementList.clear();
      try {
          SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
          for (Announcement a : announcementManager.getAllAnnouncements()) {
              announcementList.add(a);
              annModel.addRow(new Object[]{
                  a.getAnnouncementId(),
                  a.getTitle(),
                  a.getMessage(),
                  a.isPublished(),
                  a.getDatePosted() != null ? fmt.format(a.getDatePosted()) : ""
              });
          }
      } catch (SQLException ex) {
          showStyledMessage("Error loading announcements:<br>" + ex.getMessage());
      }
  }
  private void handleUploadAnnouncement() {
      String title = txtAnnTitle.getText().trim();
      String msg = txtAnnMessage.getText().trim();
      if (title.isEmpty() || msg.isEmpty()) {
          showStyledMessage("Enter both Title and<br>Announcement Message.");
          return;
      }
      try {
          if (announcementManager.createAnnouncement(title, msg, adminUser.getUserId(), chkAnnPublished.isSelected())) {
              showStyledMessage("Announcement uploaded!");
              txtAnnTitle.setText("");
              txtAnnMessage.setText("");
              loadAnnouncements();
          }
      } catch (SQLException ex) {
          showStyledMessage("Upload error:<br>" + ex.getMessage());
      }
  }
  private void handleUpdateAnnouncement() {
      int[] selectedRows = annTable.getSelectedRows();
      if (selectedRows.length == 0) {
          showStyledMessage("Select an announcement row<br>to update first.");
          return;
      }
      if (selectedRows.length > 1) {
          showStyledMessage("Select only ONE announcement<br>row when updating.");
          return;
      }
      int modelRow = annTable.convertRowIndexToModel(selectedRows[0]);
      Announcement sel = announcementList.get(modelRow);
      String title = txtAnnTitle.getText().trim();
      String msg = txtAnnMessage.getText().trim();
      if (title.isEmpty() || msg.isEmpty()) {
          showStyledMessage("Title and message cannot<br>be empty.");
          return;
      }
      try {
          if (announcementManager.updateAnnouncement(sel.getAnnouncementId(), title, msg, chkAnnPublished.isSelected())) {
              showStyledMessage("Announcement updated!");
              loadAnnouncements();
          }
      } catch (SQLException ex) {
          showStyledMessage("Update error:<br>" + ex.getMessage());
      }
  }
  private void handleDeleteAnnouncement() {
      int[] selectedRows = annTable.getSelectedRows();
      if (selectedRows.length == 0) {
          showStyledMessage("Select one or more announcement<br>rows to delete first.");
          return;
      }
      if (!showStyledConfirm("Delete <b>" + selectedRows.length + "</b> selected clinic<br>announcement(s)?")) return;
      int deleted = 0;
      try {
          for (int viewRow : selectedRows) {
              int modelRow = annTable.convertRowIndexToModel(viewRow);
              Announcement sel = announcementList.get(modelRow);
              if (announcementManager.deleteAnnouncement(sel.getAnnouncementId())) {
                  deleted++;
              }
          }
          showStyledMessage("Deleted <b>" + deleted + "</b> announcement(s).");
          txtAnnTitle.setText("");
          txtAnnMessage.setText("");
          loadAnnouncements();
      } catch (SQLException ex) {
          showStyledMessage("Delete error:<br>" + ex.getMessage());
      }
  }
  // =========================================================================
  // SHARED STYLING HELPERS
  // =========================================================================
  private void stylePillTable(JTable table, int statusBadgeCol) {
      table.setRowHeight(48);
      table.setShowGrid(false);
      table.setIntercellSpacing(new Dimension(0, 6));
      table.setOpaque(false);
      table.setBackground(Color.WHITE);
      JTableHeader header = table.getTableHeader();
      header.setPreferredSize(new Dimension(100, 36));
      header.setReorderingAllowed(false);
      header.setDefaultRenderer(new DefaultTableCellRenderer() {
          @Override
          public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                         boolean hasFocus, int row, int column) {
              JLabel lbl = new JLabel(value == null ? "" : value.toString(), SwingConstants.CENTER) {
                  @Override
                  protected void paintComponent(Graphics g) {
                      Graphics2D g2 = (Graphics2D) g.create();
                      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                      g2.setColor(TABLE_HDR_PINK);
                      int w = getWidth();
                      int h = getHeight();
                      if (column == 0) {
                          g2.fillRoundRect(0, 0, w + 18, h, 28, 28);
                      } else if (column == t.getColumnCount() - 1) {
                          g2.fillRoundRect(-18, 0, w + 18, h, 28, 28);
                      } else {
                          g2.fillRect(0, 0, w, h);
                      }
                      g2.dispose();
                      super.paintComponent(g);
                  }
              };
              lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
              lbl.setForeground(BSU_CRIMSON);
              lbl.setOpaque(false);
              return lbl;
          }
      });
      TableCellRenderer pillRowRenderer = new TableCellRenderer() {
          @Override
          public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                         boolean hasFocus, int row, int column) {
              int lastCol = t.getColumnCount() - 1;
              JPanel cell = new JPanel(new GridBagLayout()) {
                  @Override
                  protected void paintComponent(Graphics g) {
                      Graphics2D g2 = (Graphics2D) g.create();
                      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                      int w = getWidth();
                      int h = getHeight();
                      int arc = 24;
                      int padY = 2;
                      int boxH = h - padY * 2;
                      Color fill = isSelected ? Color.WHITE : ROW_PILL_BG;
                      Color strokeColor = isSelected ? BSU_CRIMSON : ROW_PILL_BORDER;
                      float strokeWidth = isSelected ? 2.6f : 1.5f;
                      g2.setColor(fill);
                      if (column == 0) {
                          g2.fillRoundRect(2, padY, w + arc, boxH, arc, arc);
                      } else if (column == lastCol) {
                          g2.fillRoundRect(-arc, padY, w + arc - 2, boxH, arc, arc);
                      } else {
                          g2.fillRect(0, padY, w, boxH);
                      }
                      g2.setColor(strokeColor);
                      g2.setStroke(new BasicStroke(strokeWidth));
                      if (column == 0) {
                          g2.drawRoundRect(2, padY, w + arc, boxH - 1, arc, arc);
                      } else if (column == lastCol) {
                          g2.drawRoundRect(-arc, padY, w + arc - 3, boxH - 1, arc, arc);
                      } else {
                          g2.drawLine(0, padY, w, padY);
                          g2.drawLine(0, padY + boxH - 1, w, padY + boxH - 1);
                      }
                      g2.dispose();
                  }
              };
              cell.setOpaque(false);
              if (column == statusBadgeCol) {
                  String status = value == null ? "" : value.toString().toUpperCase();
                  String badgeText = "WALK_IN".equals(status) ? "WALK IN" : status;
                  Color pillColor = switch (status) {
                      case "COMPLETED", "STUDENT" -> STATUS_COMPLETED;
                      case "CANCELLED"            -> STATUS_CANCELLED;
                      case "PENDING", "DENTIST"   -> STATUS_PENDING;
                      default                     -> STATUS_CONFIRMED;
                  };
                  JLabel badge = new JLabel(badgeText, SwingConstants.CENTER) {
                      @Override
                      protected void paintComponent(Graphics g) {
                          Graphics2D g2 = (Graphics2D) g.create();
                          g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                          g2.setColor(pillColor);
                          g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                          g2.dispose();
                          super.paintComponent(g);
                      }
                  };
                  badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
                  badge.setForeground(Color.WHITE);
                  badge.setPreferredSize(new Dimension(104, 26));
                  cell.add(badge);
              } else {
                  String text = value == null ? "" : value.toString();
                  JLabel lbl = new JLabel(
                      "<html><div style='text-align:center;'>" + text + "</div></html>",
                      SwingConstants.CENTER
                  );
                  lbl.setFont(new Font("Segoe UI", text.equals("Yes") || text.equals("No") ? Font.BOLD : Font.PLAIN, 12));
                  lbl.setForeground(TEXT_DARK);
                  cell.add(lbl);
              }
              return cell;
          }
      };
      for (int i = 0; i < table.getColumnCount(); i++) {
          table.getColumnModel().getColumn(i).setCellRenderer(pillRowRenderer);
      }
  }
  private JPanel createRoundedWhiteCard(int radius) {
      JPanel card = new JPanel() {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              g2.setColor(Color.WHITE);
              g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
              g2.dispose();
          }
      };
      card.setOpaque(false);
      return card;
  }
  private JPanel createDashedPopupRoot(int w, int h) {
      JPanel root = new JPanel() {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              int width = getWidth();
              int height = getHeight();
              g2.setColor(POPUP_CORAL_RED);
              g2.fillRoundRect(2, 2, width - 5, height - 5, 36, 36);
              float[] dash = {6f, 4f};
              g2.setColor(Color.BLACK);
              g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, dash, 0f));
              g2.drawRoundRect(2, 2, width - 5, height - 5, 36, 36);
              g2.dispose();
          }
      };
      root.setOpaque(false);
      root.setBorder(new EmptyBorder(10, 18, 16, 18));
      root.setPreferredSize(new Dimension(w, h));
      return root;
  }
  private JPanel createPopupHeader(String title, JDialog dialog) {
      JPanel header = new JPanel(new BorderLayout());
      header.setOpaque(false);
      JLabel spacerLeft = new JLabel("   ");
      spacerLeft.setPreferredSize(new Dimension(24, 24));
      JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
      lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
      lblTitle.setForeground(Color.WHITE);
      JButton btnClose = createPopupCloseButton(dialog);
      header.add(spacerLeft, BorderLayout.WEST);
      header.add(lblTitle, BorderLayout.CENTER);
      header.add(btnClose, BorderLayout.EAST);
      return header;
  }
  private JButton createPopupCloseButton(JDialog dialog) {
      JButton btnClose = new JButton(new Icon() {
          public int getIconWidth() { return 16; }
          public int getIconHeight() { return 16; }
          public void paintIcon(Component c, Graphics g, int x, int y) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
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
  private JButton createWhiteOutlinePill(String text, int width, int height) {
      JButton btn = new JButton(text) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              int w = getWidth();
              int h = getHeight();
              g2.setColor(getModel().isRollover() ? PILL_BLUSH : Color.WHITE);
              g2.fillRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.setColor(ROW_PILL_BORDER);
              g2.setStroke(new BasicStroke(2.0f));
              g2.drawRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.dispose();
              super.paintComponent(g);
          }
      };
      btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
      btn.setForeground(TEXT_DARK);
      btn.setContentAreaFilled(false);
      btn.setBorderPainted(false);
      btn.setFocusPainted(false);
      btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
      btn.setPreferredSize(new Dimension(width, height));
      return btn;
  }
  private JButton createPopupBlushPill(String text, int width, int height) {
      JButton btn = new JButton(text) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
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
      btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
      btn.setForeground(TEXT_DARK);
      btn.setContentAreaFilled(false);
      btn.setBorderPainted(false);
      btn.setFocusPainted(false);
      btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
      btn.setPreferredSize(new Dimension(width, height));
      btn.setMaximumSize(new Dimension(width, height));
      btn.setAlignmentX(Component.CENTER_ALIGNMENT);
      return btn;
  }
  private JButton createBlushActionPill(String text) {
      JButton btn = new JButton(text) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              int w = getWidth();
              int h = getHeight();
              g2.setColor(getModel().isRollover() ? new Color(248, 212, 212) : PILL_BLUSH);
              g2.fillRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.setColor(Color.BLACK);
              g2.setStroke(new BasicStroke(1.3f));
              g2.drawRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.dispose();
              super.paintComponent(g);
          }
      };
      btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
      btn.setForeground(TEXT_DARK);
      btn.setContentAreaFilled(false);
      btn.setBorderPainted(false);
      btn.setFocusPainted(false);
      btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
      btn.setPreferredSize(new Dimension(210, 34));
      return btn;
  }
  private JButton createCrimsonActionPill(String text, int width, int height) {
      JButton btn = new JButton(text) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              int w = getWidth();
              int h = getHeight();
              g2.setColor(getModel().isRollover() ? CRIMSON_HOVER : CRIMSON_BTN);
              g2.fillRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.setColor(Color.BLACK);
              g2.setStroke(new BasicStroke(1.3f));
              g2.drawRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.dispose();
              super.paintComponent(g);
          }
      };
      btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
      btn.setForeground(Color.WHITE);
      btn.setContentAreaFilled(false);
      btn.setBorderPainted(false);
      btn.setFocusPainted(false);
      btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
      btn.setPreferredSize(new Dimension(width, height));
      return btn;
  }
  private JLabel makeBoldLabel(String text) {
      JLabel lbl = new JLabel(text);
      lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
      lbl.setForeground(TEXT_DARK);
      return lbl;
  }
  private JLabel makePopupFieldLabel(String text) {
      JLabel lbl = new JLabel(text);
      lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
      lbl.setForeground(TEXT_DARK);
      return lbl;
  }
  private JPanel wrapFieldInPill(JTextField field, int width, int height, Color bg, Color border, int align) {
      JPanel pill = new JPanel(new BorderLayout()) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              int w = getWidth();
              int h = getHeight();
              g2.setColor(bg);
              g2.fillRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.setColor(border);
              g2.setStroke(new BasicStroke(1.4f));
              g2.drawRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.dispose();
          }
      };
      pill.setOpaque(false);
      pill.setPreferredSize(new Dimension(width, height));
      field.setOpaque(false);
      field.setFont(new Font("Segoe UI", Font.BOLD, 13));
      field.setForeground(TEXT_DARK);
      field.setHorizontalAlignment(align);
      field.setBorder(new EmptyBorder(2, 14, 2, 14));
      pill.add(field, BorderLayout.CENTER);
      return pill;
  }
  private JPanel wrapPasswordInPill(JPasswordField field, int width, int height) {
      JPanel pill = new JPanel(new BorderLayout()) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              int w = getWidth();
              int h = getHeight();
              g2.setColor(Color.WHITE);
              g2.fillRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.setColor(Color.WHITE);
              g2.setStroke(new BasicStroke(1.4f));
              g2.drawRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.dispose();
          }
      };
      pill.setOpaque(false);
      pill.setPreferredSize(new Dimension(width, height));
      field.setOpaque(false);
      field.setFont(new Font("Segoe UI", Font.BOLD, 13));
      field.setForeground(TEXT_DARK);
      field.setBorder(new EmptyBorder(2, 14, 2, 14));
      pill.add(field, BorderLayout.CENTER);
      return pill;
  }
  private <T> JPanel wrapComboInPill(JComboBox<T> combo, int width, int height, Color bg, Color border) {
      JPanel pill = new JPanel(new BorderLayout()) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              int w = getWidth();
              int h = getHeight();
              g2.setColor(bg);
              g2.fillRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.setColor(border);
              g2.setStroke(new BasicStroke(1.4f));
              g2.drawRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.dispose();
          }
      };
      pill.setOpaque(false);
      pill.setPreferredSize(new Dimension(width, height));
      combo.setFont(new Font("Segoe UI", Font.BOLD, 13));
      combo.setForeground(TEXT_DARK);
      combo.setOpaque(false);
      combo.setBorder(new EmptyBorder(0, 12, 0, 4));
      combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
      combo.setRenderer(new DefaultListCellRenderer() {
          @Override
          public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                        boolean isSelected, boolean cellHasFocus) {
              JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
              lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
              lbl.setBorder(new EmptyBorder(4, 8, 4, 8));
              if (index == -1) {
                  lbl.setOpaque(false);
                  lbl.setForeground(TEXT_DARK);
              } else {
                  lbl.setOpaque(true);
                  lbl.setBackground(isSelected ? BSU_CRIMSON : Color.WHITE);
                  lbl.setForeground(isSelected ? Color.WHITE : TEXT_DARK);
              }
              return lbl;
          }
      });
      combo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
          @Override
          protected JButton createArrowButton() {
              JButton arrow = new JButton(new Icon() {
                  public int getIconWidth() { return 14; }
                  public int getIconHeight() { return 14; }
                  public void paintIcon(Component c, Graphics g, int x, int y) {
                      Graphics2D g2 = (Graphics2D) g.create();
                      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                      g2.setColor(new Color(45, 45, 50));
                      g2.fillPolygon(
                          new int[]{x + 2, x + 12, x + 7},
                          new int[]{y + 4, y + 4, y + 11},
                          3
                      );
                      g2.dispose();
                  }
              });
              arrow.setContentAreaFilled(false);
              arrow.setBorderPainted(false);
              arrow.setFocusPainted(false);
              arrow.setOpaque(false);
              arrow.setBorder(new EmptyBorder(0, 0, 0, 8));
              return arrow;
          }
          @Override
          public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
          }
      });
      pill.add(combo, BorderLayout.CENTER);
      return pill;
  }
  private Icon createMagnifierIcon(int size) {
      return new Icon() {
          public int getIconWidth() { return size; }
          public int getIconHeight() { return size; }
          public void paintIcon(Component c, Graphics g, int x, int y) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              g2.setColor(Color.BLACK);
              g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
              g2.drawOval(x + 2, y + 2, 9, 9);
              g2.drawLine(x + 10, y + 10, x + 14, y + 14);
              g2.dispose();
          }
      };
  }
  private Icon createRefreshIcon(Color color, int size) {
      return new Icon() {
          public int getIconWidth() { return size; }
          public int getIconHeight() { return size; }
          public void paintIcon(Component c, Graphics g, int x, int y) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              g2.setColor(color);
              g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
              int pad = 3;
              int d = size - pad * 2;
              g2.draw(new Arc2D.Double(x + pad, y + pad, d, d, 30, 130, Arc2D.OPEN));
              g2.draw(new Arc2D.Double(x + pad, y + pad, d, d, 210, 130, Arc2D.OPEN));
              g2.fillPolygon(new int[]{x + size - 5, x + size - 1, x + size - 7}, new int[]{y + 3, y + 8, y + 8}, 3);
              g2.fillPolygon(new int[]{x + 5, x + 1, x + 7}, new int[]{y + size - 3, y + size - 8, y + size - 8}, 3);
              g2.dispose();
          }
      };
  }
  private Image createWindowIcon() {
      BufferedImage img = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
      Graphics2D g2 = img.createGraphics();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setColor(BSU_CRIMSON);
      g2.fillOval(1, 1, 22, 22);
      g2.setColor(Color.WHITE);
      g2.fillRect(10, 5, 4, 14);
      g2.fillRect(5, 10, 14, 4);
      g2.dispose();
      return img;
  }
}

