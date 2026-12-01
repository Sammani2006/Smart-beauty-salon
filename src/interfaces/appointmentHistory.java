package interfaces;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Appointment;
import model.CancellationRecord;
import model.Customer;
import service.DateTimePickerUtil;
import service.SalonService;
import service.SalonService.ServiceResult;
import service.TableStyler;

/**
 * NetBeans JFrame Form for viewing and filtering past appointment history.
 */
public class appointmentHistory extends javax.swing.JFrame {

    private final Runnable dataChangeListener = () -> {
        if (SwingUtilities.isEventDispatchThread()) {
            applyCurrentFilter(false);
        } else {
            SwingUtilities.invokeLater(() -> applyCurrentFilter(false));
        }
    };

    /**
     * Creates new form appointmentHistory
     */
    public appointmentHistory() {
        initComponents();
        setIconImage(new ImageIcon(getClass().getResource("/interfaces/icons/app_icon.png")).getImage());
        txtFromDate.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        txtToDate.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        txtFromDate.setToolTipText("Enter From Date (yyyy-MM-dd) or click calendar icon");
        txtToDate.setToolTipText("Enter To Date (yyyy-MM-dd) or click calendar icon");
        lblFromDate.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        lblToDate.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        lblService.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));

        DateTimePickerUtil.attachDatePicker(lblFromDateIcon, txtFromDate);
        DateTimePickerUtil.attachDatePicker(lblToDateIcon, txtToDate);

        String[] bookable = SalonService.getBookableServices();
        String[] filterOptions = new String[bookable.length + 1];
        filterOptions[0] = "All Services";
        System.arraycopy(bookable, 0, filterOptions, 1, bookable.length);
        cmbService.setModel(new DefaultComboBoxModel<>(filterOptions));

        TableStyler.configureTable(
                historyTableHeaderPanel,
                historyScrollPane,
                historyTable,
                new JLabel[]{lblColId, lblColCustomerName, lblColContactNumber, lblColService, lblColPrice, lblColDate, lblColTime, lblColType, lblColStatus},
                new double[]{0.06, 0.16, 0.16, 0.15, 0.11, 0.11, 0.09, 0.07, 0.09}
        );

        refreshHistoryTable(null, null, "All Services", false);

        SalonService.addAppointmentChangeListener(dataChangeListener);
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                applyCurrentFilter(false);
            }
        });
    }

    @Override
    public void dispose() {
        SalonService.removeAppointmentChangeListener(dataChangeListener);
        super.dispose();
    }

    private void applyCurrentFilter(boolean showEmptyPrompt) {
        LocalDate fromDate;
        LocalDate toDate;
        try {
            fromDate = parseOptionalDate(txtFromDate.getText(), "From Date", showEmptyPrompt);
            toDate = parseOptionalDate(txtToDate.getText(), "To Date", showEmptyPrompt);
        } catch (DateTimeParseException ex) {
            return;
        }
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            if (showEmptyPrompt) {
                JOptionPane.showMessageDialog(this,
                        "From Date cannot be later than To Date.",
                        "Invalid Date Range",
                        JOptionPane.WARNING_MESSAGE);
            }
            return;
        }
        String selectedService = String.valueOf(cmbService.getSelectedItem());
        refreshHistoryTable(fromDate, toDate, selectedService, showEmptyPrompt);
    }

    private void refreshHistoryTable(LocalDate fromDate, LocalDate toDate,
            String selectedService, boolean showEmptyPrompt) {
        DefaultTableModel model = (DefaultTableModel) historyTable.getModel();
        model.setRowCount(0);

        Appointment[] history = SalonService.getHistoryAppointments(fromDate, toDate, selectedService);
        for (int i = 0; i < history.length; i++) {
            Appointment appt = history[i];
            Customer cust = appt.getCustomer();
            model.addRow(new Object[]{
                appt.getAppointmentId(),
                cust != null ? cust.getCustomerName() : "",
                cust != null ? cust.getContactNumber() : "",
                appt.getService(),
                SalonService.getAppointmentDisplayPrice(appt),
                appt.getDate(),
                appt.getTime(),
                cust != null ? cust.getCustomerType() : "",
                appt.getStatus()
            });
        }

        if (showEmptyPrompt && model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "No past appointments found for the selected filter.",
                    "Appointment History",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private LocalDate parseOptionalDate(String text, String fieldLabel) {
        return parseOptionalDate(text, fieldLabel, true);
    }

    private LocalDate parseOptionalDate(String text, String fieldLabel, boolean showWarning) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), DateTimePickerUtil.DATE_FORMATTER);
        } catch (DateTimeParseException ex) {
            if (showWarning) {
                JOptionPane.showMessageDialog(this,
                        "Invalid " + fieldLabel + ". Please use yyyy-MM-dd format.",
                        "Invalid Date",
                        JOptionPane.WARNING_MESSAGE);
            }
            throw ex;
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sidebarPanel = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblBrandLine1 = new javax.swing.JLabel();
        lblBrandLine2 = new javax.swing.JLabel();
        btnNavDashboard = new javax.swing.JButton();
        btnNavAppointments = new javax.swing.JButton();
        btnNavQueue = new javax.swing.JButton();
        btnNavVip = new javax.swing.JButton();
        btnNavSearch = new javax.swing.JButton();
        btnNavHistory = new javax.swing.JButton();
        sidebarDivider = new javax.swing.JSeparator();
        btnLogout = new javax.swing.JButton();
        mainPanel = new javax.swing.JPanel();
        headerBannerPanel = new javax.swing.JPanel();
        lblHeaderIcon = new javax.swing.JLabel();
        lblPageTitle = new javax.swing.JLabel();
        lblPageSubtitle = new javax.swing.JLabel();
        lblBannerGraphic = new javax.swing.JLabel();
        filterCardPanel = new javax.swing.JPanel();
        filterCardHeaderPanel = new javax.swing.JPanel();
        lblFilterCardTitle = new javax.swing.JLabel();
        lblFromDate = new javax.swing.JLabel();
        fromDatePanel = new javax.swing.JPanel();
        txtFromDate = new javax.swing.JTextField();
        lblFromDateIcon = new javax.swing.JLabel();
        lblToDate = new javax.swing.JLabel();
        toDatePanel = new javax.swing.JPanel();
        txtToDate = new javax.swing.JTextField();
        lblToDateIcon = new javax.swing.JLabel();
        lblService = new javax.swing.JLabel();
        cmbService = new javax.swing.JComboBox<>();
        btnViewHistory = new javax.swing.JButton();
        btnUndoCancellation = new javax.swing.JButton();
        historyCardPanel = new javax.swing.JPanel();
        historyCardHeaderPanel = new javax.swing.JPanel();
        lblHistoryCardTitle = new javax.swing.JLabel();
        tableWrapperPanel = new javax.swing.JPanel();
        historyTableHeaderPanel = new javax.swing.JPanel();
        lblColId = new javax.swing.JLabel();
        lblColCustomerName = new javax.swing.JLabel();
        lblColContactNumber = new javax.swing.JLabel();
        lblColService = new javax.swing.JLabel();
        lblColPrice = new javax.swing.JLabel();
        lblColDate = new javax.swing.JLabel();
        lblColTime = new javax.swing.JLabel();
        lblColType = new javax.swing.JLabel();
        lblColStatus = new javax.swing.JLabel();
        historyScrollPane = new javax.swing.JScrollPane();
        historyTable = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Beauty Salon Management System");
        setBackground(new java.awt.Color(255, 255, 255));
        setMinimumSize(new java.awt.Dimension(960, 620));

        sidebarPanel.setBackground(new java.awt.Color(110, 36, 64));
        sidebarPanel.setPreferredSize(new java.awt.Dimension(222, 680));

        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/salon_logo_light.png"))); // NOI18N

        lblBrandLine1.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblBrandLine1.setForeground(new java.awt.Color(255, 255, 255));
        lblBrandLine1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBrandLine1.setText("Beauty Salon");

        lblBrandLine2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblBrandLine2.setForeground(new java.awt.Color(255, 255, 255));
        lblBrandLine2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBrandLine2.setText("Management System");

        btnNavDashboard.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnNavDashboard.setForeground(new java.awt.Color(255, 255, 255));
        btnNavDashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_home_white.png"))); // NOI18N
        btnNavDashboard.setText("  Dashboard");
        btnNavDashboard.setBorderPainted(false);
        btnNavDashboard.setContentAreaFilled(false);
        btnNavDashboard.setFocusPainted(false);
        btnNavDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavDashboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavDashboardActionPerformed(evt);
            }
        });

        btnNavAppointments.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnNavAppointments.setForeground(new java.awt.Color(255, 255, 255));
        btnNavAppointments.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_appointments_white.png"))); // NOI18N
        btnNavAppointments.setText("  Appointments");
        btnNavAppointments.setBorderPainted(false);
        btnNavAppointments.setContentAreaFilled(false);
        btnNavAppointments.setFocusPainted(false);
        btnNavAppointments.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavAppointments.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavAppointmentsActionPerformed(evt);
            }
        });

        btnNavQueue.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnNavQueue.setForeground(new java.awt.Color(255, 255, 255));
        btnNavQueue.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_queue_white.png"))); // NOI18N
        btnNavQueue.setText("  Waiting Queue");
        btnNavQueue.setBorderPainted(false);
        btnNavQueue.setContentAreaFilled(false);
        btnNavQueue.setFocusPainted(false);
        btnNavQueue.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavQueue.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavQueueActionPerformed(evt);
            }
        });

        btnNavVip.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnNavVip.setForeground(new java.awt.Color(255, 255, 255));
        btnNavVip.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_vip_white.png"))); // NOI18N
        btnNavVip.setText("  VIP Customers");
        btnNavVip.setBorderPainted(false);
        btnNavVip.setContentAreaFilled(false);
        btnNavVip.setFocusPainted(false);
        btnNavVip.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavVip.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavVipActionPerformed(evt);
            }
        });

        btnNavSearch.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnNavSearch.setForeground(new java.awt.Color(255, 255, 255));
        btnNavSearch.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_search_white.png"))); // NOI18N
        btnNavSearch.setText("  Search & Sort");
        btnNavSearch.setBorderPainted(false);
        btnNavSearch.setContentAreaFilled(false);
        btnNavSearch.setFocusPainted(false);
        btnNavSearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavSearchActionPerformed(evt);
            }
        });

        btnNavHistory.setBackground(new java.awt.Color(200, 83, 123));
        btnNavHistory.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavHistory.setForeground(new java.awt.Color(255, 255, 255));
        btnNavHistory.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_history_white.png"))); // NOI18N
        btnNavHistory.setText("  Appointment History");
        btnNavHistory.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 83, 123), 1, true));
        btnNavHistory.setContentAreaFilled(false);
        btnNavHistory.setFocusPainted(false);
        btnNavHistory.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavHistory.setOpaque(true);
        btnNavHistory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavHistoryActionPerformed(evt);
            }
        });

        sidebarDivider.setForeground(new java.awt.Color(158, 89, 115));

        btnLogout.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(255, 255, 255));
        btnLogout.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_logout_white.png"))); // NOI18N
        btnLogout.setText("  Logout");
        btnLogout.setBorderPainted(false);
        btnLogout.setContentAreaFilled(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout sidebarPanelLayout = new javax.swing.GroupLayout(sidebarPanel);
        sidebarPanel.setLayout(sidebarPanelLayout);
        sidebarPanelLayout.setHorizontalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblLogo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblBrandLine1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblBrandLine2, javax.swing.GroupLayout.DEFAULT_SIZE, 194, Short.MAX_VALUE)
                    .addComponent(btnNavDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnNavAppointments, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnNavQueue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnNavVip, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnNavSearch, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnNavHistory, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sidebarDivider)
                    .addComponent(btnLogout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        sidebarPanelLayout.setVerticalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblBrandLine1)
                .addGap(2, 2, 2)
                .addComponent(lblBrandLine2)
                .addGap(22, 22, 22)
                .addComponent(btnNavDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnNavAppointments, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnNavQueue, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnNavVip, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnNavSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnNavHistory, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(sidebarDivider, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );

        mainPanel.setBackground(new java.awt.Color(255, 255, 255));

        headerBannerPanel.setBackground(new java.awt.Color(253, 236, 243));

        lblHeaderIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHeaderIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/header_history.png"))); // NOI18N

        lblPageTitle.setFont(new java.awt.Font("Segoe UI", 1, 25)); // NOI18N
        lblPageTitle.setForeground(new java.awt.Color(110, 22, 55));
        lblPageTitle.setText("Appointment History");

        lblPageSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPageSubtitle.setForeground(new java.awt.Color(85, 85, 85));
        lblPageSubtitle.setText("View past appointments");

        lblBannerGraphic.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblBannerGraphic.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/appointments_banner_right.png"))); // NOI18N

        javax.swing.GroupLayout headerBannerPanelLayout = new javax.swing.GroupLayout(headerBannerPanel);
        headerBannerPanel.setLayout(headerBannerPanelLayout);
        headerBannerPanelLayout.setHorizontalGroup(
            headerBannerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerBannerPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lblHeaderIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(headerBannerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblPageTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPageSubtitle, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblBannerGraphic, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        headerBannerPanelLayout.setVerticalGroup(
            headerBannerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblBannerGraphic, javax.swing.GroupLayout.DEFAULT_SIZE, 78, Short.MAX_VALUE)
            .addGroup(headerBannerPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(headerBannerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeaderIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(headerBannerPanelLayout.createSequentialGroup()
                        .addComponent(lblPageTitle)
                        .addGap(1, 1, 1)
                        .addComponent(lblPageSubtitle)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        filterCardPanel.setBackground(new java.awt.Color(253, 242, 246));
        filterCardPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(242, 200, 216), 1, true));

        filterCardHeaderPanel.setBackground(new java.awt.Color(250, 214, 229));

        lblFilterCardTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblFilterCardTitle.setForeground(new java.awt.Color(43, 20, 29));
        lblFilterCardTitle.setText("Filter History");

        javax.swing.GroupLayout filterCardHeaderPanelLayout = new javax.swing.GroupLayout(filterCardHeaderPanel);
        filterCardHeaderPanel.setLayout(filterCardHeaderPanelLayout);
        filterCardHeaderPanelLayout.setHorizontalGroup(
            filterCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(filterCardHeaderPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblFilterCardTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        filterCardHeaderPanelLayout.setVerticalGroup(
            filterCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblFilterCardTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
        );

        lblFromDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblFromDate.setForeground(new java.awt.Color(30, 30, 30));
        lblFromDate.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblFromDate.setText("From Date :");

        fromDatePanel.setBackground(new java.awt.Color(255, 255, 255));
        fromDatePanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 184, 190), 1, true));

        txtFromDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtFromDate.setBorder(null);

        lblFromDateIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblFromDateIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/date_calendar.png"))); // NOI18N

        javax.swing.GroupLayout fromDatePanelLayout = new javax.swing.GroupLayout(fromDatePanel);
        fromDatePanel.setLayout(fromDatePanelLayout);
        fromDatePanelLayout.setHorizontalGroup(
            fromDatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fromDatePanelLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(txtFromDate)
                .addGap(4, 4, 4)
                .addComponent(lblFromDateIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4))
        );
        fromDatePanelLayout.setVerticalGroup(
            fromDatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(txtFromDate, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
            .addComponent(lblFromDateIcon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        lblToDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblToDate.setForeground(new java.awt.Color(30, 30, 30));
        lblToDate.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblToDate.setText("To Date :");

        toDatePanel.setBackground(new java.awt.Color(255, 255, 255));
        toDatePanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 184, 190), 1, true));

        txtToDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtToDate.setBorder(null);

        lblToDateIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblToDateIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/date_calendar.png"))); // NOI18N

        javax.swing.GroupLayout toDatePanelLayout = new javax.swing.GroupLayout(toDatePanel);
        toDatePanel.setLayout(toDatePanelLayout);
        toDatePanelLayout.setHorizontalGroup(
            toDatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(toDatePanelLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(txtToDate)
                .addGap(4, 4, 4)
                .addComponent(lblToDateIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4))
        );
        toDatePanelLayout.setVerticalGroup(
            toDatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(txtToDate, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
            .addComponent(lblToDateIcon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        lblService.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblService.setForeground(new java.awt.Color(30, 30, 30));
        lblService.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblService.setText("Service :");

        cmbService.setBackground(new java.awt.Color(255, 255, 255));
        cmbService.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbService.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Services", "Haircut & Styling", "Facial Treatment", "Manicure & Pedicure", "Hair Coloring", "Bridal Makeup" }));

        btnViewHistory.setBackground(new java.awt.Color(250, 211, 227));
        btnViewHistory.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnViewHistory.setForeground(new java.awt.Color(30, 30, 30));
        btnViewHistory.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_search.png"))); // NOI18N
        btnViewHistory.setText("  View History");
        btnViewHistory.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(231, 168, 194), 1, true));
        btnViewHistory.setContentAreaFilled(false);
        btnViewHistory.setFocusPainted(false);
        btnViewHistory.setOpaque(true);
        btnViewHistory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewHistoryActionPerformed(evt);
            }
        });

        btnUndoCancellation.setBackground(new java.awt.Color(250, 211, 227));
        btnUndoCancellation.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnUndoCancellation.setForeground(new java.awt.Color(30, 30, 30));
        btnUndoCancellation.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_update.png"))); // NOI18N
        btnUndoCancellation.setText("  Undo Last Cancellation");
        btnUndoCancellation.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(231, 168, 194), 1, true));
        btnUndoCancellation.setContentAreaFilled(false);
        btnUndoCancellation.setFocusPainted(false);
        btnUndoCancellation.setOpaque(true);
        btnUndoCancellation.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUndoCancellationActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout filterCardPanelLayout = new javax.swing.GroupLayout(filterCardPanel);
        filterCardPanel.setLayout(filterCardPanelLayout);
        filterCardPanelLayout.setHorizontalGroup(
            filterCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(filterCardHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(filterCardPanelLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblFromDate, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(fromDatePanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(22, 22, 22)
                .addComponent(lblToDate, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(toDatePanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(22, 22, 22)
                .addComponent(lblService, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(cmbService, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
            .addGroup(filterCardPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnViewHistory, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnUndoCancellation, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        filterCardPanelLayout.setVerticalGroup(
            filterCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(filterCardPanelLayout.createSequentialGroup()
                .addComponent(filterCardHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(filterCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblFromDate)
                    .addComponent(fromDatePanel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblToDate)
                    .addComponent(toDatePanel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblService)
                    .addComponent(cmbService, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(filterCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnViewHistory, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUndoCancellation, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        historyCardPanel.setBackground(new java.awt.Color(255, 255, 255));
        historyCardPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(214, 207, 210), 1, true));

        historyCardHeaderPanel.setBackground(new java.awt.Color(250, 214, 229));

        lblHistoryCardTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHistoryCardTitle.setForeground(new java.awt.Color(43, 20, 29));
        lblHistoryCardTitle.setText("Appointment History List");

        javax.swing.GroupLayout historyCardHeaderPanelLayout = new javax.swing.GroupLayout(historyCardHeaderPanel);
        historyCardHeaderPanel.setLayout(historyCardHeaderPanelLayout);
        historyCardHeaderPanelLayout.setHorizontalGroup(
            historyCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyCardHeaderPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblHistoryCardTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        historyCardHeaderPanelLayout.setVerticalGroup(
            historyCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblHistoryCardTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
        );

        tableWrapperPanel.setBackground(new java.awt.Color(255, 255, 255));
        tableWrapperPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(214, 207, 210), 1, true));

        historyTableHeaderPanel.setBackground(new java.awt.Color(248, 196, 218));

        lblColId.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColId.setForeground(new java.awt.Color(30, 30, 30));
        lblColId.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColId.setText("ID");

        lblColCustomerName.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColCustomerName.setForeground(new java.awt.Color(30, 30, 30));
        lblColCustomerName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColCustomerName.setText("Customer Name");

        lblColContactNumber.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColContactNumber.setForeground(new java.awt.Color(30, 30, 30));
        lblColContactNumber.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColContactNumber.setText("Contact Number");

        lblColService.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColService.setForeground(new java.awt.Color(30, 30, 30));
        lblColService.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColService.setText("Service");

        lblColPrice.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColPrice.setForeground(new java.awt.Color(30, 30, 30));
        lblColPrice.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColPrice.setText("Price");

        lblColDate.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColDate.setForeground(new java.awt.Color(30, 30, 30));
        lblColDate.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColDate.setText("Date");

        lblColTime.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColTime.setForeground(new java.awt.Color(30, 30, 30));
        lblColTime.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColTime.setText("Time");

        lblColType.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColType.setForeground(new java.awt.Color(30, 30, 30));
        lblColType.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColType.setText("Type");

        lblColStatus.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColStatus.setForeground(new java.awt.Color(30, 30, 30));
        lblColStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColStatus.setText("Status");

        javax.swing.GroupLayout historyTableHeaderPanelLayout = new javax.swing.GroupLayout(historyTableHeaderPanel);
        historyTableHeaderPanel.setLayout(historyTableHeaderPanelLayout);
        historyTableHeaderPanelLayout.setHorizontalGroup(
            historyTableHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyTableHeaderPanelLayout.createSequentialGroup()
                .addComponent(lblColId, javax.swing.GroupLayout.DEFAULT_SIZE, 48, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColCustomerName, javax.swing.GroupLayout.DEFAULT_SIZE, 122, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColContactNumber, javax.swing.GroupLayout.DEFAULT_SIZE, 122, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColService, javax.swing.GroupLayout.DEFAULT_SIZE, 114, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColPrice, javax.swing.GroupLayout.DEFAULT_SIZE, 84, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColDate, javax.swing.GroupLayout.DEFAULT_SIZE, 84, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColTime, javax.swing.GroupLayout.DEFAULT_SIZE, 68, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColType, javax.swing.GroupLayout.DEFAULT_SIZE, 54, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColStatus, javax.swing.GroupLayout.DEFAULT_SIZE, 68, Short.MAX_VALUE))
        );
        historyTableHeaderPanelLayout.setVerticalGroup(
            historyTableHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblColId, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
            .addComponent(lblColCustomerName, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColContactNumber, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColService, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColPrice, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColDate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColTime, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColType, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        historyScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        historyScrollPane.setBorder(null);

        historyTable.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        historyTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Customer Name", "Contact Number", "Service", "Price", "Date", "Time", "Type", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        historyTable.setRowHeight(32);
        historyTable.setSelectionBackground(new java.awt.Color(252, 226, 237));
        historyTable.setSelectionForeground(new java.awt.Color(30, 30, 30));
        historyTable.setShowHorizontalLines(false);
        historyTable.setShowVerticalLines(false);
        historyScrollPane.setViewportView(historyTable);

        javax.swing.GroupLayout tableWrapperPanelLayout = new javax.swing.GroupLayout(tableWrapperPanel);
        tableWrapperPanel.setLayout(tableWrapperPanelLayout);
        tableWrapperPanelLayout.setHorizontalGroup(
            tableWrapperPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(historyTableHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(historyScrollPane)
        );
        tableWrapperPanelLayout.setVerticalGroup(
            tableWrapperPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tableWrapperPanelLayout.createSequentialGroup()
                .addComponent(historyTableHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(historyScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 276, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout historyCardPanelLayout = new javax.swing.GroupLayout(historyCardPanel);
        historyCardPanel.setLayout(historyCardPanelLayout);
        historyCardPanelLayout.setHorizontalGroup(
            historyCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(historyCardHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(historyCardPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(tableWrapperPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        historyCardPanelLayout.setVerticalGroup(
            historyCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyCardPanelLayout.createSequentialGroup()
                .addComponent(historyCardHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(tableWrapperPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerBannerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(filterCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(historyCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(24, 24, 24))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addComponent(headerBannerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(filterCardPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(historyCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(sidebarPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(sidebarPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnNavDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavDashboardActionPerformed
        new dashboard().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnNavDashboardActionPerformed

    private void btnNavAppointmentsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavAppointmentsActionPerformed
        new appointment().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnNavAppointmentsActionPerformed

    private void btnNavQueueActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavQueueActionPerformed
        new waitingQueue().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnNavQueueActionPerformed

    private void btnNavVipActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavVipActionPerformed
        new vipCustomers().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnNavVipActionPerformed

    private void btnNavSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavSearchActionPerformed
        new searchAndSort().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnNavSearchActionPerformed

    private void btnNavHistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavHistoryActionPerformed
        refreshHistoryTable(null, null, "All Services", false);
    }//GEN-LAST:event_btnNavHistoryActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
        }
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnViewHistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewHistoryActionPerformed
        applyCurrentFilter(true);
    }//GEN-LAST:event_btnViewHistoryActionPerformed

    private void btnUndoCancellationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUndoCancellationActionPerformed
        CancellationRecord topRecord = SalonService.peekLastCancellation();
        if (topRecord == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No cancelled appointments are available to undo.",
                    "Undo Cancellation",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Appointment snap = topRecord.getAppointmentSnapshot();
        Customer cust = snap != null ? snap.getCustomer() : null;
        String custName = cust != null && cust.getCustomerName() != null ? cust.getCustomerName() : "Customer";
        String custType = cust != null && cust.getCustomerType() != null ? cust.getCustomerType() : "Normal";
        String service = snap != null && snap.getService() != null ? snap.getService() : "";
        String date = snap != null && snap.getDate() != null ? snap.getDate() : "";
        String time = snap != null && snap.getTime() != null ? snap.getTime() : "";

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Undo last cancellation and restore appointment " + topRecord.getAppointmentId() + "?\n"
                        + "Customer: " + custName + " (" + custType + ")\n"
                        + "Service: " + service + "\n"
                        + "Schedule: " + date + " at " + time + "\n"
                        + "Previous Status: " + topRecord.getPreviousStatus() + " -> Restored Status: Booked",
                "Confirm Undo Cancellation",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        ServiceResult result = SalonService.undoLastCancellation();
        applyCurrentFilter(false);
        JOptionPane.showMessageDialog(
                this,
                result.getMessage(),
                "Undo Cancellation",
                result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
        );
    }//GEN-LAST:event_btnUndoCancellationActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new appointmentHistory().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnNavAppointments;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavHistory;
    private javax.swing.JButton btnNavQueue;
    private javax.swing.JButton btnNavSearch;
    private javax.swing.JButton btnNavVip;
    private javax.swing.JButton btnUndoCancellation;
    private javax.swing.JButton btnViewHistory;
    private javax.swing.JComboBox<String> cmbService;
    private javax.swing.JPanel filterCardHeaderPanel;
    private javax.swing.JPanel filterCardPanel;
    private javax.swing.JPanel fromDatePanel;
    private javax.swing.JPanel headerBannerPanel;
    private javax.swing.JPanel historyCardHeaderPanel;
    private javax.swing.JPanel historyCardPanel;
    private javax.swing.JScrollPane historyScrollPane;
    private javax.swing.JTable historyTable;
    private javax.swing.JPanel historyTableHeaderPanel;
    private javax.swing.JLabel lblBannerGraphic;
    private javax.swing.JLabel lblBrandLine1;
    private javax.swing.JLabel lblBrandLine2;
    private javax.swing.JLabel lblColContactNumber;
    private javax.swing.JLabel lblColCustomerName;
    private javax.swing.JLabel lblColDate;
    private javax.swing.JLabel lblColId;
    private javax.swing.JLabel lblColPrice;
    private javax.swing.JLabel lblColService;
    private javax.swing.JLabel lblColStatus;
    private javax.swing.JLabel lblColTime;
    private javax.swing.JLabel lblColType;
    private javax.swing.JLabel lblFilterCardTitle;
    private javax.swing.JLabel lblFromDate;
    private javax.swing.JLabel lblFromDateIcon;
    private javax.swing.JLabel lblHeaderIcon;
    private javax.swing.JLabel lblHistoryCardTitle;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblPageSubtitle;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JLabel lblService;
    private javax.swing.JLabel lblToDate;
    private javax.swing.JLabel lblToDateIcon;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JSeparator sidebarDivider;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JPanel tableWrapperPanel;
    private javax.swing.JPanel toDatePanel;
    private javax.swing.JTextField txtFromDate;
    private javax.swing.JTextField txtToDate;
    // End of variables declaration//GEN-END:variables
}
