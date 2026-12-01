package interfaces;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Appointment;
import model.Customer;
import service.DateTimePickerUtil;
import service.SalonService;
import service.SalonService.ServiceResult;
import service.TableStyler;

/**
 * NetBeans JFrame Form for the Beauty Salon Management System startup dashboard.
 */
public class dashboard extends javax.swing.JFrame {

    private static final DateTimeFormatter DATE_FMT = DateTimePickerUtil.DATE_FORMATTER;
    private final Runnable dataChangeListener = () -> {
        if (SwingUtilities.isEventDispatchThread()) {
            refreshTableAndCounts();
        } else {
            SwingUtilities.invokeLater(this::refreshTableAndCounts);
        }
    };

    /**
     * Creates new form dashboard
     */
    public dashboard() {
        initComponents();
        setIconImage(new ImageIcon(getClass().getResource("/interfaces/icons/app_icon.png")).getImage());
        TableStyler.configureTable(
                tableHeaderPanel,
                appointmentsScrollPane,
                appointmentsTable,
                new JLabel[]{lblColId, lblColCustomerName, lblColService, lblColTime, lblColType, lblColStatus},
                new double[]{0.09, 0.25, 0.22, 0.14, 0.13, 0.17}
        );
        initDateOptions();
        appointmentsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateCancelButtonState();
            }
        });
        refreshTableAndCounts();

        SalonService.addAppointmentChangeListener(dataChangeListener);
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                refreshTableAndCounts();
            }
        });
    }

    @Override
    public void dispose() {
        SalonService.removeAppointmentChangeListener(dataChangeListener);
        super.dispose();
    }

    private void initDateOptions() {
        LocalDate today = LocalDate.now();
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        for (int offset = -2; offset <= 7; offset++) {
            model.addElement(today.plusDays(offset).format(DATE_FMT));
        }
        cmbDate.setModel(model);
        cmbDate.setSelectedItem(today.format(DATE_FMT));
    }

    private void refreshTableAndCounts() {
        String selectedDate = String.valueOf(cmbDate.getSelectedItem());
        DefaultTableModel model = (DefaultTableModel) appointmentsTable.getModel();
        model.setRowCount(0);

        int total = 0;
        int vip = 0;
        int completed = 0;

        Appointment[] all = SalonService.getAllAppointments();
        for (int i = 0; i < all.length; i++) {
            Appointment appt = all[i];
            if (appt != null && selectedDate.equals(appt.getDate())) {
                Customer cust = appt.getCustomer();
                String custName = cust != null ? cust.getCustomerName() : "";
                String custType = cust != null ? cust.getCustomerType() : "";
                String status = appt.getStatus() != null ? appt.getStatus() : "";

                if (SalonService.STATUS_CANCELLED.equalsIgnoreCase(status)) {
                    continue;
                }
                total++;
                if ("VIP".equalsIgnoreCase(custType)) {
                    vip++;
                }
                if (SalonService.STATUS_COMPLETED.equalsIgnoreCase(status)) {
                    completed++;
                }
                model.addRow(new Object[]{
                    appt.getAppointmentId(),
                    custName,
                    appt.getService(),
                    appt.getTime(),
                    custType,
                    status
                });
            }
        }

        lblKpiTotalValue.setText(String.valueOf(total));
        lblKpiWaitingValue.setText(String.valueOf(SalonService.getQueueSize()));
        lblKpiVipValue.setText(String.valueOf(vip));
        lblKpiCompletedValue.setText(String.valueOf(completed));

        CardLayout cards = (CardLayout) tableBodyPanel.getLayout();
        cards.show(tableBodyPanel, model.getRowCount() == 0 ? "emptyCard" : "tableCard");
        updateCancelButtonState();
    }

    private void updateCancelButtonState() {
        int row = appointmentsTable.getSelectedRow();
        if (row < 0) {
            btnCancelAppointment.setEnabled(true);
            btnCompleteService.setEnabled(false);
            return;
        }
        Object statusObj = appointmentsTable.getValueAt(row, 5);
        String status = statusObj != null ? String.valueOf(statusObj) : "";
        btnCancelAppointment.setEnabled(SalonService.canCancelStatus(status));
        btnCompleteService.setEnabled(SalonService.canCompleteStatus(status));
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
        lblPageTitle = new javax.swing.JLabel();
        headerDivider = new javax.swing.JSeparator();
        kpiTotalCard = new javax.swing.JPanel();
        lblKpiTotalIcon = new javax.swing.JLabel();
        lblKpiTotalTitle = new javax.swing.JLabel();
        lblKpiTotalValue = new javax.swing.JLabel();
        kpiWaitingCard = new javax.swing.JPanel();
        lblKpiWaitingIcon = new javax.swing.JLabel();
        lblKpiWaitingTitle = new javax.swing.JLabel();
        lblKpiWaitingValue = new javax.swing.JLabel();
        kpiVipCard = new javax.swing.JPanel();
        lblKpiVipIcon = new javax.swing.JLabel();
        lblKpiVipTitle = new javax.swing.JLabel();
        lblKpiVipValue = new javax.swing.JLabel();
        kpiCompletedCard = new javax.swing.JPanel();
        lblKpiCompletedIcon = new javax.swing.JLabel();
        lblKpiCompletedTitle = new javax.swing.JLabel();
        lblKpiCompletedValue = new javax.swing.JLabel();
        appointmentsBarPanel = new javax.swing.JPanel();
        lblAppointmentsTitle = new javax.swing.JLabel();
        lblDateCaption = new javax.swing.JLabel();
        dateBoxPanel = new javax.swing.JPanel();
        lblDateIcon = new javax.swing.JLabel();
        cmbDate = new javax.swing.JComboBox<>();
        tableContainerPanel = new javax.swing.JPanel();
        tableHeaderPanel = new javax.swing.JPanel();
        lblColId = new javax.swing.JLabel();
        lblColCustomerName = new javax.swing.JLabel();
        lblColService = new javax.swing.JLabel();
        lblColTime = new javax.swing.JLabel();
        lblColType = new javax.swing.JLabel();
        lblColStatus = new javax.swing.JLabel();
        tableBodyPanel = new javax.swing.JPanel();
        emptyStatePanel = new javax.swing.JPanel();
        lblEmptyIcon = new javax.swing.JLabel();
        lblEmptyText = new javax.swing.JLabel();
        appointmentsScrollPane = new javax.swing.JScrollPane();
        appointmentsTable = new javax.swing.JTable();
        btnNewAppointment = new javax.swing.JButton();
        btnCheckIn = new javax.swing.JButton();
        btnCompleteService = new javax.swing.JButton();
        btnCancelAppointment = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Beauty Salon Management System");
        setBackground(new java.awt.Color(255, 255, 255));
        setMinimumSize(new java.awt.Dimension(960, 620));

        sidebarPanel.setBackground(new java.awt.Color(250, 216, 231));
        sidebarPanel.setPreferredSize(new java.awt.Dimension(222, 680));

        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/salon_logo.png"))); // NOI18N

        lblBrandLine1.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblBrandLine1.setForeground(new java.awt.Color(30, 30, 30));
        lblBrandLine1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBrandLine1.setText("Beauty Salon");

        lblBrandLine2.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblBrandLine2.setForeground(new java.awt.Color(30, 30, 30));
        lblBrandLine2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBrandLine2.setText("Management System");

        btnNavDashboard.setBackground(new java.awt.Color(194, 75, 116));
        btnNavDashboard.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavDashboard.setForeground(new java.awt.Color(255, 255, 255));
        btnNavDashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_dashboard_active.png"))); // NOI18N
        btnNavDashboard.setText("  Dashboard");
        btnNavDashboard.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(194, 75, 116), 1, true));
        btnNavDashboard.setContentAreaFilled(false);
        btnNavDashboard.setFocusPainted(false);
        btnNavDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavDashboard.setOpaque(true);
        btnNavDashboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavDashboardActionPerformed(evt);
            }
        });

        btnNavAppointments.setBackground(new java.awt.Color(252, 238, 243));
        btnNavAppointments.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnNavAppointments.setForeground(new java.awt.Color(30, 30, 30));
        btnNavAppointments.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_appointments.png"))); // NOI18N
        btnNavAppointments.setText("  Appointments");
        btnNavAppointments.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(242, 198, 216), 1, true));
        btnNavAppointments.setContentAreaFilled(false);
        btnNavAppointments.setFocusPainted(false);
        btnNavAppointments.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavAppointments.setOpaque(true);
        btnNavAppointments.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavAppointmentsActionPerformed(evt);
            }
        });

        btnNavQueue.setBackground(new java.awt.Color(252, 238, 243));
        btnNavQueue.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnNavQueue.setForeground(new java.awt.Color(30, 30, 30));
        btnNavQueue.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_queue.png"))); // NOI18N
        btnNavQueue.setText("  Waiting Queue");
        btnNavQueue.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(242, 198, 216), 1, true));
        btnNavQueue.setContentAreaFilled(false);
        btnNavQueue.setFocusPainted(false);
        btnNavQueue.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavQueue.setOpaque(true);
        btnNavQueue.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavQueueActionPerformed(evt);
            }
        });

        btnNavVip.setBackground(new java.awt.Color(252, 238, 243));
        btnNavVip.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnNavVip.setForeground(new java.awt.Color(30, 30, 30));
        btnNavVip.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_vip.png"))); // NOI18N
        btnNavVip.setText("  VIP Customers");
        btnNavVip.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(242, 198, 216), 1, true));
        btnNavVip.setContentAreaFilled(false);
        btnNavVip.setFocusPainted(false);
        btnNavVip.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavVip.setOpaque(true);
        btnNavVip.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavVipActionPerformed(evt);
            }
        });

        btnNavSearch.setBackground(new java.awt.Color(252, 238, 243));
        btnNavSearch.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnNavSearch.setForeground(new java.awt.Color(30, 30, 30));
        btnNavSearch.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_search.png"))); // NOI18N
        btnNavSearch.setText("  Search & Sort");
        btnNavSearch.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(242, 198, 216), 1, true));
        btnNavSearch.setContentAreaFilled(false);
        btnNavSearch.setFocusPainted(false);
        btnNavSearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavSearch.setOpaque(true);
        btnNavSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavSearchActionPerformed(evt);
            }
        });

        btnNavHistory.setBackground(new java.awt.Color(252, 238, 243));
        btnNavHistory.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnNavHistory.setForeground(new java.awt.Color(30, 30, 30));
        btnNavHistory.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_history.png"))); // NOI18N
        btnNavHistory.setText("  Appointment History");
        btnNavHistory.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(242, 198, 216), 1, true));
        btnNavHistory.setContentAreaFilled(false);
        btnNavHistory.setFocusPainted(false);
        btnNavHistory.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavHistory.setOpaque(true);
        btnNavHistory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavHistoryActionPerformed(evt);
            }
        });

        sidebarDivider.setForeground(new java.awt.Color(179, 100, 128));

        btnLogout.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(30, 30, 30));
        btnLogout.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_logout.png"))); // NOI18N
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

        lblPageTitle.setFont(new java.awt.Font("Segoe UI", 1, 25)); // NOI18N
        lblPageTitle.setForeground(new java.awt.Color(30, 30, 30));
        lblPageTitle.setText("Dashboard");

        headerDivider.setForeground(new java.awt.Color(243, 167, 196));

        kpiTotalCard.setBackground(new java.awt.Color(253, 241, 246));
        kpiTotalCard.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(245, 206, 221), 1, true));

        lblKpiTotalIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKpiTotalIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/kpi_appointments.png"))); // NOI18N

        lblKpiTotalTitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKpiTotalTitle.setForeground(new java.awt.Color(30, 30, 30));
        lblKpiTotalTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKpiTotalTitle.setText("<html><div style='text-align:center;'>Total<br>Appointments</div></html>");

        lblKpiTotalValue.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblKpiTotalValue.setForeground(new java.awt.Color(30, 30, 30));
        lblKpiTotalValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKpiTotalValue.setText("0");

        javax.swing.GroupLayout kpiTotalCardLayout = new javax.swing.GroupLayout(kpiTotalCard);
        kpiTotalCard.setLayout(kpiTotalCardLayout);
        kpiTotalCardLayout.setHorizontalGroup(
            kpiTotalCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kpiTotalCardLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblKpiTotalIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(kpiTotalCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKpiTotalTitle)
                    .addComponent(lblKpiTotalValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        kpiTotalCardLayout.setVerticalGroup(
            kpiTotalCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kpiTotalCardLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(kpiTotalCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKpiTotalIcon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(kpiTotalCardLayout.createSequentialGroup()
                        .addComponent(lblKpiTotalTitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(2, 2, 2)
                        .addComponent(lblKpiTotalValue)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(10, 10, 10))
        );

        kpiWaitingCard.setBackground(new java.awt.Color(253, 241, 246));
        kpiWaitingCard.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(245, 206, 221), 1, true));

        lblKpiWaitingIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKpiWaitingIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/kpi_waiting.png"))); // NOI18N

        lblKpiWaitingTitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKpiWaitingTitle.setForeground(new java.awt.Color(30, 30, 30));
        lblKpiWaitingTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKpiWaitingTitle.setText("<html><div style='text-align:center;'>Waiting<br>Customers</div></html>");

        lblKpiWaitingValue.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblKpiWaitingValue.setForeground(new java.awt.Color(30, 30, 30));
        lblKpiWaitingValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKpiWaitingValue.setText("0");

        javax.swing.GroupLayout kpiWaitingCardLayout = new javax.swing.GroupLayout(kpiWaitingCard);
        kpiWaitingCard.setLayout(kpiWaitingCardLayout);
        kpiWaitingCardLayout.setHorizontalGroup(
            kpiWaitingCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kpiWaitingCardLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblKpiWaitingIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(kpiWaitingCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKpiWaitingTitle)
                    .addComponent(lblKpiWaitingValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        kpiWaitingCardLayout.setVerticalGroup(
            kpiWaitingCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kpiWaitingCardLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(kpiWaitingCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKpiWaitingIcon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(kpiWaitingCardLayout.createSequentialGroup()
                        .addComponent(lblKpiWaitingTitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(2, 2, 2)
                        .addComponent(lblKpiWaitingValue)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(10, 10, 10))
        );

        kpiVipCard.setBackground(new java.awt.Color(253, 241, 246));
        kpiVipCard.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(245, 206, 221), 1, true));

        lblKpiVipIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKpiVipIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/kpi_vip.png"))); // NOI18N

        lblKpiVipTitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKpiVipTitle.setForeground(new java.awt.Color(30, 30, 30));
        lblKpiVipTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKpiVipTitle.setText("<html><div style='text-align:center;'>VIP<br>Customers</div></html>");

        lblKpiVipValue.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblKpiVipValue.setForeground(new java.awt.Color(30, 30, 30));
        lblKpiVipValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKpiVipValue.setText("0");

        javax.swing.GroupLayout kpiVipCardLayout = new javax.swing.GroupLayout(kpiVipCard);
        kpiVipCard.setLayout(kpiVipCardLayout);
        kpiVipCardLayout.setHorizontalGroup(
            kpiVipCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kpiVipCardLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblKpiVipIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(kpiVipCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKpiVipTitle)
                    .addComponent(lblKpiVipValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        kpiVipCardLayout.setVerticalGroup(
            kpiVipCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kpiVipCardLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(kpiVipCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKpiVipIcon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(kpiVipCardLayout.createSequentialGroup()
                        .addComponent(lblKpiVipTitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(2, 2, 2)
                        .addComponent(lblKpiVipValue)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(10, 10, 10))
        );

        kpiCompletedCard.setBackground(new java.awt.Color(253, 241, 246));
        kpiCompletedCard.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(245, 206, 221), 1, true));

        lblKpiCompletedIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKpiCompletedIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/kpi_completed.png"))); // NOI18N

        lblKpiCompletedTitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKpiCompletedTitle.setForeground(new java.awt.Color(30, 30, 30));
        lblKpiCompletedTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKpiCompletedTitle.setText("<html><div style='text-align:center;'>Completed<br>Appointments</div></html>");

        lblKpiCompletedValue.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblKpiCompletedValue.setForeground(new java.awt.Color(30, 30, 30));
        lblKpiCompletedValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKpiCompletedValue.setText("0");

        javax.swing.GroupLayout kpiCompletedCardLayout = new javax.swing.GroupLayout(kpiCompletedCard);
        kpiCompletedCard.setLayout(kpiCompletedCardLayout);
        kpiCompletedCardLayout.setHorizontalGroup(
            kpiCompletedCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kpiCompletedCardLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblKpiCompletedIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(kpiCompletedCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKpiCompletedTitle)
                    .addComponent(lblKpiCompletedValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        kpiCompletedCardLayout.setVerticalGroup(
            kpiCompletedCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(kpiCompletedCardLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(kpiCompletedCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKpiCompletedIcon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(kpiCompletedCardLayout.createSequentialGroup()
                        .addComponent(lblKpiCompletedTitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(2, 2, 2)
                        .addComponent(lblKpiCompletedValue)
                        .addGap(0, 2, Short.MAX_VALUE)))
                .addGap(10, 10, 10))
        );

        appointmentsBarPanel.setBackground(new java.awt.Color(250, 217, 232));

        lblAppointmentsTitle.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblAppointmentsTitle.setForeground(new java.awt.Color(30, 30, 30));
        lblAppointmentsTitle.setText("Today's Appointments");

        lblDateCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDateCaption.setForeground(new java.awt.Color(30, 30, 30));
        lblDateCaption.setText("Date : ");
        lblDateCaption.setPreferredSize(new java.awt.Dimension(44, 18));

        dateBoxPanel.setBackground(new java.awt.Color(255, 255, 255));
        dateBoxPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(122, 112, 116), 1, true));

        lblDateIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblDateIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/date_calendar.png"))); // NOI18N

        cmbDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbDate.setForeground(new java.awt.Color(30, 30, 30));
        cmbDate.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2026-11-28" }));
        cmbDate.setBorder(null);
        cmbDate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbDateActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout dateBoxPanelLayout = new javax.swing.GroupLayout(dateBoxPanel);
        dateBoxPanel.setLayout(dateBoxPanelLayout);
        dateBoxPanelLayout.setHorizontalGroup(
            dateBoxPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dateBoxPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblDateIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(cmbDate, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2))
        );
        dateBoxPanelLayout.setVerticalGroup(
            dateBoxPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblDateIcon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(cmbDate, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout appointmentsBarPanelLayout = new javax.swing.GroupLayout(appointmentsBarPanel);
        appointmentsBarPanel.setLayout(appointmentsBarPanelLayout);
        appointmentsBarPanelLayout.setHorizontalGroup(
            appointmentsBarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(appointmentsBarPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblAppointmentsTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblDateCaption, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(dateBoxPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );
        appointmentsBarPanelLayout.setVerticalGroup(
            appointmentsBarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, appointmentsBarPanelLayout.createSequentialGroup()
                .addGap(7, 7, 7)
                .addGroup(appointmentsBarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblAppointmentsTitle)
                    .addComponent(lblDateCaption, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dateBoxPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7))
        );

        tableContainerPanel.setBackground(new java.awt.Color(255, 255, 255));
        tableContainerPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(214, 207, 210), 1, true));

        tableHeaderPanel.setBackground(new java.awt.Color(248, 196, 218));

        lblColId.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColId.setForeground(new java.awt.Color(30, 30, 30));
        lblColId.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColId.setText("ID");

        lblColCustomerName.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColCustomerName.setForeground(new java.awt.Color(30, 30, 30));
        lblColCustomerName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColCustomerName.setText("Customer Name");

        lblColService.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColService.setForeground(new java.awt.Color(30, 30, 30));
        lblColService.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColService.setText("Service");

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

        javax.swing.GroupLayout tableHeaderPanelLayout = new javax.swing.GroupLayout(tableHeaderPanel);
        tableHeaderPanel.setLayout(tableHeaderPanelLayout);
        tableHeaderPanelLayout.setHorizontalGroup(
            tableHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tableHeaderPanelLayout.createSequentialGroup()
                .addComponent(lblColId, javax.swing.GroupLayout.DEFAULT_SIZE, 72, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColCustomerName, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColService, javax.swing.GroupLayout.DEFAULT_SIZE, 172, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColTime, javax.swing.GroupLayout.DEFAULT_SIZE, 114, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColType, javax.swing.GroupLayout.DEFAULT_SIZE, 104, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColStatus, javax.swing.GroupLayout.DEFAULT_SIZE, 132, Short.MAX_VALUE))
        );
        tableHeaderPanelLayout.setVerticalGroup(
            tableHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblColId, javax.swing.GroupLayout.DEFAULT_SIZE, 36, Short.MAX_VALUE)
            .addComponent(lblColCustomerName, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColService, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColTime, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColType, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        tableBodyPanel.setBackground(new java.awt.Color(255, 255, 255));
        tableBodyPanel.setLayout(new java.awt.CardLayout());

        emptyStatePanel.setBackground(new java.awt.Color(255, 255, 255));

        lblEmptyIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEmptyIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/empty_calendar.png"))); // NOI18N

        lblEmptyText.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEmptyText.setForeground(new java.awt.Color(110, 110, 110));
        lblEmptyText.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEmptyText.setText("No Appointments Found");

        javax.swing.GroupLayout emptyStatePanelLayout = new javax.swing.GroupLayout(emptyStatePanel);
        emptyStatePanel.setLayout(emptyStatePanelLayout);
        emptyStatePanelLayout.setHorizontalGroup(
            emptyStatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(emptyStatePanelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(emptyStatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblEmptyIcon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblEmptyText, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        emptyStatePanelLayout.setVerticalGroup(
            emptyStatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(emptyStatePanelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblEmptyIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lblEmptyText)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tableBodyPanel.add(emptyStatePanel, "emptyCard");

        appointmentsScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        appointmentsScrollPane.setBorder(null);

        appointmentsTable.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        appointmentsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Customer Name", "Service", "Time", "Type", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        appointmentsTable.setRowHeight(34);
        appointmentsTable.setSelectionBackground(new java.awt.Color(252, 226, 237));
        appointmentsTable.setSelectionForeground(new java.awt.Color(30, 30, 30));
        appointmentsTable.setShowHorizontalLines(false);
        appointmentsTable.setShowVerticalLines(false);
        appointmentsScrollPane.setViewportView(appointmentsTable);

        tableBodyPanel.add(appointmentsScrollPane, "tableCard");

        javax.swing.GroupLayout tableContainerPanelLayout = new javax.swing.GroupLayout(tableContainerPanel);
        tableContainerPanel.setLayout(tableContainerPanelLayout);
        tableContainerPanelLayout.setHorizontalGroup(
            tableContainerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tableHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(tableBodyPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        tableContainerPanelLayout.setVerticalGroup(
            tableContainerPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tableContainerPanelLayout.createSequentialGroup()
                .addComponent(tableHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(tableBodyPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE))
        );

        btnNewAppointment.setBackground(new java.awt.Color(252, 238, 243));
        btnNewAppointment.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnNewAppointment.setForeground(new java.awt.Color(30, 30, 30));
        btnNewAppointment.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_new_appointment.png"))); // NOI18N
        btnNewAppointment.setText(" New Appointment");
        btnNewAppointment.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(235, 184, 205), 1, true));
        btnNewAppointment.setContentAreaFilled(false);
        btnNewAppointment.setFocusPainted(false);
        btnNewAppointment.setOpaque(true);
        btnNewAppointment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNewAppointmentActionPerformed(evt);
            }
        });

        btnCheckIn.setBackground(new java.awt.Color(252, 238, 243));
        btnCheckIn.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnCheckIn.setForeground(new java.awt.Color(30, 30, 30));
        btnCheckIn.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_checkin.png"))); // NOI18N
        btnCheckIn.setText(" Check In (Queue)");
        btnCheckIn.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(235, 184, 205), 1, true));
        btnCheckIn.setContentAreaFilled(false);
        btnCheckIn.setFocusPainted(false);
        btnCheckIn.setOpaque(true);
        btnCheckIn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCheckInActionPerformed(evt);
            }
        });

        btnCompleteService.setBackground(new java.awt.Color(252, 238, 243));
        btnCompleteService.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnCompleteService.setForeground(new java.awt.Color(30, 30, 30));
        btnCompleteService.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_complete.png"))); // NOI18N
        btnCompleteService.setText(" Complete Service");
        btnCompleteService.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(235, 184, 205), 1, true));
        btnCompleteService.setContentAreaFilled(false);
        btnCompleteService.setFocusPainted(false);
        btnCompleteService.setOpaque(true);
        btnCompleteService.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCompleteServiceActionPerformed(evt);
            }
        });

        btnCancelAppointment.setBackground(new java.awt.Color(252, 238, 243));
        btnCancelAppointment.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnCancelAppointment.setForeground(new java.awt.Color(30, 30, 30));
        btnCancelAppointment.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_cancel.png"))); // NOI18N
        btnCancelAppointment.setText(" Cancel Appointment");
        btnCancelAppointment.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(235, 184, 205), 1, true));
        btnCancelAppointment.setContentAreaFilled(false);
        btnCancelAppointment.setFocusPainted(false);
        btnCancelAppointment.setOpaque(true);
        btnCancelAppointment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelAppointmentActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblPageTitle)
                    .addComponent(headerDivider)
                    .addGroup(mainPanelLayout.createSequentialGroup()
                        .addComponent(kpiTotalCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(kpiWaitingCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(kpiVipCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(kpiCompletedCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(appointmentsBarPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tableContainerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(mainPanelLayout.createSequentialGroup()
                        .addComponent(btnNewAppointment, javax.swing.GroupLayout.DEFAULT_SIZE, 184, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(btnCheckIn, javax.swing.GroupLayout.DEFAULT_SIZE, 184, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(btnCompleteService, javax.swing.GroupLayout.DEFAULT_SIZE, 184, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(btnCancelAppointment, javax.swing.GroupLayout.DEFAULT_SIZE, 184, Short.MAX_VALUE)))
                .addGap(24, 24, 24))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lblPageTitle)
                .addGap(8, 8, 8)
                .addComponent(headerDivider, javax.swing.GroupLayout.PREFERRED_SIZE, 4, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(kpiTotalCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(kpiWaitingCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(kpiVipCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(kpiCompletedCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addComponent(appointmentsBarPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(tableContainerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNewAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCheckIn, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCompleteService, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancelAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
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
        refreshTableAndCounts();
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
        new appointmentHistory().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnNavHistoryActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
        }
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void cmbDateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbDateActionPerformed
        refreshTableAndCounts();
    }//GEN-LAST:event_cmbDateActionPerformed

    private void btnNewAppointmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNewAppointmentActionPerformed
        JTextField txtName = new JTextField();
        JTextField txtContact = new JTextField();
        JComboBox<String> cmbService = new JComboBox<>(SalonService.getBookableServices());
        String initialDate = cmbDate.getSelectedItem() != null
                ? String.valueOf(cmbDate.getSelectedItem())
                : DateTimePickerUtil.getCurrentDateString();
        JTextField txtDateField = new JTextField(initialDate);
        JButton btnPickDate = new JButton("Calendar");
        btnPickDate.addActionListener(e -> DateTimePickerUtil.showDatePicker(btnPickDate, txtDateField));
        JPanel dateRow = new JPanel(new BorderLayout(6, 0));
        dateRow.add(txtDateField, BorderLayout.CENTER);
        dateRow.add(btnPickDate, BorderLayout.EAST);

        JSpinner timeSpinner = DateTimePickerUtil.createTimeSpinner(DateTimePickerUtil.getCurrentTimeString());
        timeSpinner.setPreferredSize(new Dimension(160, 28));
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"Normal", "VIP"});

        Object[] fields = {
            "Customer Name:", txtName,
            "Contact Number:", txtContact,
            "Service:", cmbService,
            "Date (yyyy-MM-dd):", dateRow,
            "Time:", timeSpinner,
            "Customer Type:", cmbType
        };
        int result = JOptionPane.showConfirmDialog(this, fields, "New Appointment", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            ServiceResult addResult = SalonService.addAppointment(
                    SalonService.generateNextAppointmentId(),
                    txtName.getText(),
                    txtContact.getText(),
                    String.valueOf(cmbService.getSelectedItem()),
                    txtDateField.getText(),
                    DateTimePickerUtil.readSpinnerTime(timeSpinner),
                    String.valueOf(cmbType.getSelectedItem())
            );
            if (!addResult.isSuccess()) {
                JOptionPane.showMessageDialog(this, addResult.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String formattedDate = addResult.getAppointment().getDate();
            DefaultComboBoxModel<String> dateModel = (DefaultComboBoxModel<String>) cmbDate.getModel();
            if (dateModel.getIndexOf(formattedDate) < 0) {
                dateModel.addElement(formattedDate);
            }
            cmbDate.setSelectedItem(formattedDate);
            refreshTableAndCounts();
            JOptionPane.showMessageDialog(this, addResult.getMessage(), "Appointment Added", JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_btnNewAppointmentActionPerformed

    private void btnCheckInActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckInActionPerformed
        int row = appointmentsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select an appointment from the table to check in.",
                    "No Selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = String.valueOf(appointmentsTable.getValueAt(row, 0));
        ServiceResult result = SalonService.checkInAppointment(id);
        refreshTableAndCounts();
        JOptionPane.showMessageDialog(
                this,
                result.getMessage(),
                "Check In (Queue)",
                result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
        );
    }//GEN-LAST:event_btnCheckInActionPerformed

    private void btnCompleteServiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCompleteServiceActionPerformed
        int row = appointmentsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select an In Progress appointment from the table to complete.",
                    "Completion Not Allowed",
                    JOptionPane.WARNING_MESSAGE);
            updateCancelButtonState();
            return;
        }
        String id = String.valueOf(appointmentsTable.getValueAt(row, 0));
        Appointment target = SalonService.findById(id);
        if (target == null || !SalonService.canCompleteStatus(target.getStatus())) {
            JOptionPane.showMessageDialog(
                    this,
                    SalonService.getCompletionRestrictionMessage(target),
                    "Completion Not Allowed",
                    JOptionPane.WARNING_MESSAGE
            );
            updateCancelButtonState();
            return;
        }
        ServiceResult result = SalonService.completeAppointment(id);
        refreshTableAndCounts();
        JOptionPane.showMessageDialog(
                this,
                result.getMessage(),
                result.isSuccess() ? "Complete Service" : "Completion Not Allowed",
                result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
        );
    }//GEN-LAST:event_btnCompleteServiceActionPerformed

    private void btnCancelAppointmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelAppointmentActionPerformed
        int row = appointmentsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment from the table to cancel.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String id = String.valueOf(appointmentsTable.getValueAt(row, 0));
        Appointment target = SalonService.findById(id);
        if (target == null || !SalonService.canCancelStatus(target.getStatus())) {
            JOptionPane.showMessageDialog(
                    this,
                    SalonService.getCancellationRestrictionMessage(target),
                    "Cancellation Not Allowed",
                    JOptionPane.WARNING_MESSAGE
            );
            updateCancelButtonState();
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Cancel appointment " + id + "?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            ServiceResult result = SalonService.cancelAppointment(id);
            refreshTableAndCounts();
            JOptionPane.showMessageDialog(
                    this,
                    result.getMessage(),
                    result.isSuccess() ? "Appointment Cancelled" : "Cancellation Not Allowed",
                    result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
            );
        }
    }//GEN-LAST:event_btnCancelAppointmentActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new dashboard().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel appointmentsBarPanel;
    private javax.swing.JScrollPane appointmentsScrollPane;
    private javax.swing.JTable appointmentsTable;
    private javax.swing.JButton btnCancelAppointment;
    private javax.swing.JButton btnCheckIn;
    private javax.swing.JButton btnCompleteService;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnNavAppointments;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavHistory;
    private javax.swing.JButton btnNavQueue;
    private javax.swing.JButton btnNavSearch;
    private javax.swing.JButton btnNavVip;
    private javax.swing.JButton btnNewAppointment;
    private javax.swing.JComboBox<String> cmbDate;
    private javax.swing.JPanel dateBoxPanel;
    private javax.swing.JPanel emptyStatePanel;
    private javax.swing.JSeparator headerDivider;
    private javax.swing.JPanel kpiCompletedCard;
    private javax.swing.JPanel kpiTotalCard;
    private javax.swing.JPanel kpiVipCard;
    private javax.swing.JPanel kpiWaitingCard;
    private javax.swing.JLabel lblAppointmentsTitle;
    private javax.swing.JLabel lblBrandLine1;
    private javax.swing.JLabel lblBrandLine2;
    private javax.swing.JLabel lblColCustomerName;
    private javax.swing.JLabel lblColId;
    private javax.swing.JLabel lblColService;
    private javax.swing.JLabel lblColStatus;
    private javax.swing.JLabel lblColTime;
    private javax.swing.JLabel lblColType;
    private javax.swing.JLabel lblDateCaption;
    private javax.swing.JLabel lblDateIcon;
    private javax.swing.JLabel lblEmptyIcon;
    private javax.swing.JLabel lblEmptyText;
    private javax.swing.JLabel lblKpiCompletedIcon;
    private javax.swing.JLabel lblKpiCompletedTitle;
    private javax.swing.JLabel lblKpiCompletedValue;
    private javax.swing.JLabel lblKpiTotalIcon;
    private javax.swing.JLabel lblKpiTotalTitle;
    private javax.swing.JLabel lblKpiTotalValue;
    private javax.swing.JLabel lblKpiVipIcon;
    private javax.swing.JLabel lblKpiVipTitle;
    private javax.swing.JLabel lblKpiVipValue;
    private javax.swing.JLabel lblKpiWaitingIcon;
    private javax.swing.JLabel lblKpiWaitingTitle;
    private javax.swing.JLabel lblKpiWaitingValue;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JSeparator sidebarDivider;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JPanel tableBodyPanel;
    private javax.swing.JPanel tableContainerPanel;
    private javax.swing.JPanel tableHeaderPanel;
    // End of variables declaration//GEN-END:variables
}
