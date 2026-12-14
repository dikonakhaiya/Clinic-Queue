package ui;
import model.Appointment;
import model.Dentist;
import service.AppointmentManager;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
public class DentistDashboard extends JFrame {
  private static final long serialVersionUID = 1L;
  private final Dentist dentist;
  private final AppointmentManager appointmentManager = new AppointmentManager();
  // BSU Red Spartan Dentist Dashboard Palette
  private static final Color HEADER_MAROON    = new Color(140, 29, 36);   // #8C1D24
  private static final Color SUBHEADER_MAROON = new Color(122, 23, 30);   // #7A171E
  private static final Color BG_BLUSH         = new Color(253, 244, 243); // #FDF4F3
  private static final Color BSU_CRIMSON      = new Color(192, 33, 42);   // #C0212A
  private static final Color DARK_MAROON      = new Color(128, 24, 28);   // #80181C
  private static final Color TABLE_HDR_PINK   = new Color(248, 198, 198); // #F8C6C6
  private static final Color ROW_PILL_BG      = new Color(253, 248, 248); // #FDF8F8
  private static final Color ROW_PILL_BORDER  = new Color(235, 198, 198); // #EBC6C6
  private static final Color STATUS_CONFIRMED = new Color(192, 33, 42);   // #C0212A
  private static final Color STATUS_COMPLETED = new Color(16, 137, 115);  // #108973
  private static final Color STATUS_PENDING   = new Color(214, 96, 94);   // #D6605E
  private static final Color STATUS_CANCELLED = new Color(40, 42, 48);    // #282A30
  private static final Color POPUP_CORAL_RED  = new Color(227, 66, 74);   // #E3424A
  private static final Color POPUP_INNER_WHT  = new Color(253, 247, 247); // #FDF7F7
  private static final Color POPUP_OK_BLUSH   = new Color(250, 218, 218); // #FADADA
  private static final Color TEXT_DARK        = new Color(45, 45, 50);
  private final JTextField txtQueueDate = new JTextField(LocalDate.now().toString());
  private final List<Appointment> queueList = new ArrayList<>();
  private final DefaultTableModel queueModel = new DefaultTableModel(
      new String[]{"ID", "SR-Code", "Student Name", "Provider", "Service", "Date", "Time", "Reason", "Status"}, 0
  ) {
      @Override
      public boolean isCellEditable(int row, int column) {
          return false;
      }
  };
  private final JTable queueTable = new JTable(queueModel);
  public DentistDashboard(Dentist dentist) {
      this.dentist = dentist;
      setTitle("Dentist Dashboard - " + dentist.getFullName());
      setSize(1020, 680);
      setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      setLocationRelativeTo(null);
      setIconImage(createWindowIcon());
      JPanel root = new JPanel(new BorderLayout());
      root.setBackground(BG_BLUSH);
      root.add(buildTopHeader(), BorderLayout.NORTH);
      root.add(buildCenterContent(), BorderLayout.CENTER);
      root.add(buildBottomBar(), BorderLayout.SOUTH);
      setContentPane(root);
      loadQueueQuietly();
  }
  private JPanel buildTopHeader() {
      JPanel topContainer = new JPanel();
      topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
      topContainer.setBackground(HEADER_MAROON);
      JPanel titleBar = new JPanel(new BorderLayout());
      titleBar.setBackground(HEADER_MAROON);
      titleBar.setBorder(new EmptyBorder(12, 22, 10, 22));
      JLabel lblTitle = new JLabel("Dentist Dashboard");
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
      JPanel subBar = new JPanel(new BorderLayout());
      subBar.setBackground(SUBHEADER_MAROON);
      subBar.setBorder(new EmptyBorder(8, 26, 8, 26));
      JLabel lblQueueList = new JLabel("Queue List");
      lblQueueList.setFont(new Font("Segoe UI", Font.BOLD, 17));
      lblQueueList.setForeground(Color.WHITE);
      subBar.add(lblQueueList, BorderLayout.WEST);
      topContainer.add(titleBar);
      topContainer.add(subBar);
      return topContainer;
  }
  private JPanel buildCenterContent() {
      JPanel outer = new JPanel(new BorderLayout());
      outer.setOpaque(false);
      outer.setBorder(new EmptyBorder(20, 32, 0, 32));
      JPanel card = new JPanel(new BorderLayout(0, 14)) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              g2.setColor(Color.WHITE);
              g2.fillRoundRect(0, 0, getWidth(), getHeight(), 26, 26);
              g2.dispose();
          }
      };
      card.setOpaque(false);
      card.setBorder(new EmptyBorder(16, 18, 16, 18));
      JPanel filterBar = new JPanel(new BorderLayout());
      filterBar.setOpaque(false);
      JPanel leftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
      leftFilter.setOpaque(false);
      JLabel lblDate = new JLabel("Queue Date (YYYY-MM-DD):");
      lblDate.setFont(new Font("Segoe UI", Font.BOLD, 16));
      lblDate.setForeground(DARK_MAROON);
      JPanel datePill = new JPanel(new BorderLayout()) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              int w = getWidth();
              int h = getHeight();
              g2.setColor(ROW_PILL_BG);
              g2.fillRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.setColor(ROW_PILL_BORDER);
              g2.setStroke(new BasicStroke(2.0f));
              g2.drawRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.dispose();
          }
      };
      datePill.setOpaque(false);
      datePill.setPreferredSize(new Dimension(150, 36));
      txtQueueDate.setFont(new Font("Segoe UI", Font.BOLD, 15));
      txtQueueDate.setForeground(TEXT_DARK);
      txtQueueDate.setHorizontalAlignment(SwingConstants.CENTER);
      txtQueueDate.setOpaque(false);
      txtQueueDate.setBorder(new EmptyBorder(4, 12, 4, 12));
      txtQueueDate.addActionListener(e -> loadQueue());
      txtQueueDate.getDocument().addDocumentListener(new DocumentListener() {
          public void insertUpdate(DocumentEvent e) { autoCheckDate(); }
          public void removeUpdate(DocumentEvent e) { autoCheckDate(); }
          public void changedUpdate(DocumentEvent e) { autoCheckDate(); }
          private void autoCheckDate() {
              if (txtQueueDate.getText().trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
                  SwingUtilities.invokeLater(() -> loadQueueQuietly());
              }
          }
      });
      datePill.add(txtQueueDate, BorderLayout.CENTER);
      leftFilter.add(lblDate);
      leftFilter.add(datePill);
      JButton btnRefresh = new JButton(createRefreshIcon(BSU_CRIMSON, 26));
      btnRefresh.setToolTipText("Refresh Queue");
      btnRefresh.setContentAreaFilled(false);
      btnRefresh.setBorderPainted(false);
      btnRefresh.setFocusPainted(false);
      btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
      btnRefresh.setPreferredSize(new Dimension(36, 36));
      btnRefresh.addActionListener(e -> loadQueue());
      filterBar.add(leftFilter, BorderLayout.WEST);
      filterBar.add(btnRefresh, BorderLayout.EAST);
      styleQueueTable();
      JScrollPane scroll = new JScrollPane(queueTable);
      scroll.setBorder(BorderFactory.createEmptyBorder());
      scroll.getViewport().setBackground(Color.WHITE);
      card.add(filterBar, BorderLayout.NORTH);
      card.add(scroll, BorderLayout.CENTER);
      outer.add(card, BorderLayout.CENTER);
      return outer;
  }
  private JPanel buildBottomBar() {
      JPanel bottom = new JPanel(new GridBagLayout());
      bottom.setOpaque(false);
      bottom.setPreferredSize(new Dimension(1020, 88));
      JButton btnMarkCompleted = new JButton("Mark Completed") {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              int w = getWidth();
              int h = getHeight();
              g2.setColor(getModel().isRollover() ? new Color(253, 232, 232) : Color.WHITE);
              g2.fillRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.setColor(BSU_CRIMSON);
              g2.setStroke(new BasicStroke(2.2f));
              g2.drawRoundRect(1, 1, w - 3, h - 3, h - 3, h - 3);
              g2.dispose();
              super.paintComponent(g);
          }
      };
      btnMarkCompleted.setFont(new Font("Segoe UI", Font.PLAIN, 17));
      btnMarkCompleted.setForeground(BSU_CRIMSON);
      btnMarkCompleted.setContentAreaFilled(false);
      btnMarkCompleted.setBorderPainted(false);
      btnMarkCompleted.setFocusPainted(false);
      btnMarkCompleted.setCursor(new Cursor(Cursor.HAND_CURSOR));
      btnMarkCompleted.setPreferredSize(new Dimension(280, 44));
      btnMarkCompleted.addActionListener(e -> markSelectedCompleted());
      bottom.add(btnMarkCompleted);
      return bottom;
  }
  private void styleQueueTable() {
      queueTable.setRowHeight(52);
      queueTable.setShowGrid(false);
      queueTable.setIntercellSpacing(new Dimension(0, 6));
      queueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
      queueTable.setOpaque(false);
      queueTable.setBackground(Color.WHITE);
      JTableHeader header = queueTable.getTableHeader();
      header.setPreferredSize(new Dimension(100, 36));
      header.setReorderingAllowed(false);
      header.setDefaultRenderer(new DefaultTableCellRenderer() {
          @Override
          public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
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
                      } else if (column == table.getColumnCount() - 1) {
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
          public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                         boolean hasFocus, int row, int column) {
              int lastCol = table.getColumnCount() - 1;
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
              if (column == lastCol) {
                  String status = value == null ? "" : value.toString().toUpperCase();
                  String badgeText = "WALK_IN".equals(status) ? "WALK IN" : status;
                  Color pillColor = switch (status) {
                      case "COMPLETED" -> STATUS_COMPLETED;
                      case "CANCELLED" -> STATUS_CANCELLED;
                      case "PENDING"   -> STATUS_PENDING;
                      default          -> STATUS_CONFIRMED;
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
                  badge.setPreferredSize(new Dimension(102, 26));
                  cell.add(badge);
              } else {
                  JLabel lbl = new JLabel(value == null ? "" : value.toString(), SwingConstants.CENTER);
                  lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                  lbl.setForeground(TEXT_DARK);
                  cell.add(lbl);
              }
              return cell;
          }
      };
      for (int i = 0; i < queueTable.getColumnCount(); i++) {
          queueTable.getColumnModel().getColumn(i).setCellRenderer(pillRowRenderer);
      }
      queueTable.getColumnModel().getColumn(0).setPreferredWidth(42);
      queueTable.getColumnModel().getColumn(1).setPreferredWidth(85);
      queueTable.getColumnModel().getColumn(2).setPreferredWidth(135);
      queueTable.getColumnModel().getColumn(3).setPreferredWidth(115);
      queueTable.getColumnModel().getColumn(4).setPreferredWidth(85);
      queueTable.getColumnModel().getColumn(5).setPreferredWidth(92);
      queueTable.getColumnModel().getColumn(6).setPreferredWidth(82);
      queueTable.getColumnModel().getColumn(7).setPreferredWidth(95);
      queueTable.getColumnModel().getColumn(8).setPreferredWidth(120);
  }
  // =========================================================================
  // DATA LOADING & ACTIONS
  // =========================================================================
  private void loadQueueQuietly() {
      queueModel.setRowCount(0);
      queueList.clear();
      try {
          Date date = Date.valueOf(txtQueueDate.getText().trim());
          int pos = 1;
          for (Appointment a : appointmentManager.getProviderDailyQueue(dentist.getUserId(), date)) {
              queueList.add(a);
              String formattedTime = a.getAppointmentTime() != null
                  ? a.getAppointmentTime().toLocalTime().format(DateTimeFormatter.ofPattern("hh:mm a"))
                  : "";
              queueModel.addRow(new Object[]{
                  pos++,
                  a.getDisplayStudentSrCode(),
                  a.getDisplayStudentName(),
                  a.getProviderName(),
                  dentist.getRole(),
                  a.getAppointmentDate(),
                  formattedTime,
                  a.getReason(),
                  a.getStatus()
              });
          }
      } catch (Exception ignored) {
      }
  }
  private void loadQueue() {
      try {
          Date.valueOf(txtQueueDate.getText().trim());
      } catch (IllegalArgumentException ex) {
          showStyledMessage("Enter a valid date<br>(YYYY-MM-DD).");
          return;
      }
      loadQueueQuietly();
  }
  private void markSelectedCompleted() {
      int viewRow = queueTable.getSelectedRow();
      if (viewRow == -1) {
          showStyledMessage("Select A Patient<br>Row First!");
          return;
      }
      int modelRow = queueTable.convertRowIndexToModel(viewRow);
      Appointment selected = queueList.get(modelRow);
      if ("PENDING".equalsIgnoreCase(selected.getStatus())) {
          showStyledMessage("Only CONFIRMED or WALK_IN<br>appointments can be completed.");
          return;
      }
      try {
          if (appointmentManager.completeAppointmentByProvider(selected.getAppointmentId(), dentist.getUserId())) {
              showStyledMessage("Dental appointment<br>marked as COMPLETED.");
              loadQueueQuietly();
          } else {
              showStyledMessage("Unable to complete<br>selected appointment.");
          }
      } catch (SQLException ex) {
          showStyledMessage("Error updating status:<br>" + ex.getMessage());
      }
  }
// =========================================================================
  // CUSTOM BSU THEMED "Message!" POPUP DIALOG (With Crisp Vector X & Centered Text)
  // =========================================================================
  private void showStyledMessage(String htmlMessage) {
      JDialog dialog = new JDialog(this, "Message!", true);
      dialog.setUndecorated(true);
      dialog.setBackground(new Color(0, 0, 0, 0));
      JPanel root = new JPanel(new BorderLayout(0, 10)) {
          @Override
          protected void paintComponent(Graphics g) {
              Graphics2D g2 = (Graphics2D) g.create();
              g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
              int w = getWidth();
              int h = getHeight();
              g2.setColor(POPUP_CORAL_RED);
              g2.fillRoundRect(2, 2, w - 5, h - 5, 36, 36);
              float[] dash = {6f, 4f};
              g2.setColor(Color.BLACK);
              g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, dash, 0f));
              g2.drawRoundRect(2, 2, w - 5, h - 5, 36, 36);
              g2.dispose();
          }
      };
      root.setOpaque(false);
      root.setBorder(new EmptyBorder(10, 18, 16, 18));
      root.setPreferredSize(new Dimension(430, 200));
      JPanel header = new JPanel(new BorderLayout());
      header.setOpaque(false);
      JLabel spacerLeft = new JLabel("   ");
      spacerLeft.setPreferredSize(new Dimension(24, 24));
      JLabel lblTitle = new JLabel("Message!", SwingConstants.CENTER);
      lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
      lblTitle.setForeground(Color.WHITE);
      JButton btnClose = createPopupCloseButton(dialog);
      header.add(spacerLeft, BorderLayout.WEST);
      header.add(lblTitle, BorderLayout.CENTER);
      header.add(btnClose, BorderLayout.EAST);
      JPanel messageCard = new JPanel(new BorderLayout()) {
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

