package interfaces;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Appointment;
import model.Customer;
import service.SalonService;
import service.SalonService.ServiceResult;
import service.TableStyler;

/**
 * NetBeans JFrame Form for managing the customer waiting queue.
 */
public class waitingQueue extends javax.swing.JFrame {

    private static final Color READONLY_BG = new Color(248, 245, 247);
    private static final Color READONLY_BORDER = new Color(200, 184, 190);
    private static final Color TEXT_DARK = new Color(30, 30, 30);
    private static final Color VIP_GOLD_BG = new Color(255, 243, 196);
    private static final Color VIP_GOLD_SELECTED_BG = new Color(250, 224, 138);
    private static final Color VIP_GOLD_FG = new Color(145, 96, 0);
    private static final Color VIP_GOLD_BORDER = new Color(212, 165, 32);

    private Appointment[] currentQueueItems = new Appointment[0];
    private Appointment[] appointmentChoices = new Appointment[0];
    private boolean isUpdatingCombo = false;
    private final Runnable dataChangeListener = () -> {
        if (SwingUtilities.isEventDispatchThread()) {
            refreshAllQueueViews();
        } else {
            SwingUtilities.invokeLater(this::refreshAllQueueViews);
        }
    };

    /**
     * Creates new form waitingQueue
     */
    public waitingQueue() {
        initComponents();
        setIconImage(new ImageIcon(getClass().getResource("/interfaces/icons/app_icon.png")).getImage());
        styleInputsAndLabels();
        configureAppointmentComboRenderer();
        TableStyler.configureTable(
                queueTableHeaderPanel,
                queueScrollPane,
                queueTable,
                new JLabel[]{lblColQueueNo, lblColCustomerName, lblColCustomerType, lblColService},
                new double[]{0.20, 0.28, 0.16, 0.36}
        );
        configureQueueTableRenderer();
        loadAppointmentCombo();
        refreshQueueTable();
        syncCurrentServingDisplay();

        SalonService.addAppointmentChangeListener(dataChangeListener);
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                refreshAllQueueViews();
            }
        });
    }

    @Override
    public void dispose() {
        SalonService.removeAppointmentChangeListener(dataChangeListener);
        super.dispose();
    }

    private void refreshAllQueueViews() {
        loadAppointmentCombo();
        refreshQueueTable();
        syncCurrentServingDisplay();
    }

    private void styleInputsAndLabels() {
        txtCustomerType.setEditable(false);
        txtService.setEditable(false);
        txtTime.setEditable(false);

        Border fieldPad = BorderFactory.createEmptyBorder(2, 8, 2, 8);
        txtCustomerType.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(READONLY_BORDER, 1, true),
                fieldPad
        ));
        txtService.setBorder(BorderFactory.createCompoundBorder(
                txtService.getBorder(),
                fieldPad
        ));
        txtTime.setBorder(BorderFactory.createCompoundBorder(
                txtTime.getBorder(),
                fieldPad
        ));

        txtCustomerType.setBackground(READONLY_BG);
        txtCustomerType.setForeground(TEXT_DARK);
        txtService.setBackground(READONLY_BG);
        txtTime.setBackground(READONLY_BG);

        lblAppointment.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        lblCustomerType.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        lblService.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        lblTime.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        lblQueueCountCaption.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
    }

    private void configureAppointmentComboRenderer() {
        cmbAppointment.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                String text = value != null ? value.toString() : "";
                boolean isVipItem = text.endsWith("(VIP)");
                if (isVipItem) {
                    label.setFont(label.getFont().deriveFont(Font.BOLD));
                    label.setForeground(VIP_GOLD_FG);
                    label.setBackground(isSelected ? VIP_GOLD_SELECTED_BG : VIP_GOLD_BG);
                } else {
                    label.setFont(label.getFont().deriveFont(Font.PLAIN));
                    if (!isSelected) {
                        label.setBackground(Color.WHITE);
                        label.setForeground(TEXT_DARK);
                    }
                }
                label.setOpaque(true);
                label.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
                return label;
            }
        });
    }

    private void configureQueueTableRenderer() {
        DefaultTableCellRenderer queueRenderer = new DefaultTableCellRenderer() {
            private final Border cellPad = BorderFactory.createEmptyBorder(0, 8, 0, 8);

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(cellPad);

                String text = value != null ? value.toString() : "";
                Object typeObj = table.getModel().getValueAt(row, 2);
                boolean isVipRow = "VIP".equalsIgnoreCase(typeObj != null ? typeObj.toString().trim() : "");

                if (column == 2 && isVipRow) {
                    setFont(getFont().deriveFont(Font.BOLD));
                    setForeground(VIP_GOLD_FG);
                    setBackground(isSelected ? VIP_GOLD_SELECTED_BG : VIP_GOLD_BG);
                } else {
                    setFont(getFont().deriveFont(Font.PLAIN));
                    setForeground(TEXT_DARK);
                    setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                }
                setToolTipText(text.isEmpty() ? null : text);
                return this;
            }
        };
        queueTable.setDefaultRenderer(Object.class, queueRenderer);
        queueTable.setDefaultRenderer(String.class, queueRenderer);
    }

    private static String normalizeCustomerType(Customer customer) {
        if (customer == null || customer.getCustomerType() == null) {
            return "Normal";
        }
        return "VIP".equalsIgnoreCase(customer.getCustomerType().trim()) ? "VIP" : "Normal";
    }

    private void applyCustomerTypeStyling(String customerType) {
        boolean isVip = "VIP".equalsIgnoreCase(customerType != null ? customerType.trim() : "");
        Border fieldPad = BorderFactory.createEmptyBorder(2, 8, 2, 8);
        if (isVip) {
            txtCustomerType.setBackground(VIP_GOLD_BG);
            txtCustomerType.setForeground(VIP_GOLD_FG);
            txtCustomerType.setFont(txtCustomerType.getFont().deriveFont(Font.BOLD));
            txtCustomerType.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(VIP_GOLD_BORDER, 1, true),
                    fieldPad
            ));
        } else {
            txtCustomerType.setBackground(READONLY_BG);
            txtCustomerType.setForeground(TEXT_DARK);
            txtCustomerType.setFont(txtCustomerType.getFont().deriveFont(Font.PLAIN));
            txtCustomerType.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(READONLY_BORDER, 1, true),
                    fieldPad
            ));
        }
    }

    private void loadAppointmentCombo() {
        isUpdatingCombo = true;
        try {
            cmbAppointment.removeAllItems();
            appointmentChoices = SalonService.getTodayBookedAppointments();
            cmbAppointment.addItem("Select Appointment");
            for (int i = 0; i < appointmentChoices.length; i++) {
                Appointment appt = appointmentChoices[i];
                Customer cust = appt.getCustomer();
                String custName = cust != null ? cust.getCustomerName() : "";
                String custType = normalizeCustomerType(cust);
                cmbAppointment.addItem(appt.getAppointmentId() + " - " + custName + " (" + custType + ")");
            }
            cmbAppointment.setSelectedIndex(0);
        } finally {
            isUpdatingCombo = false;
        }
        clearDisplayedDetails();
    }

    private Appointment getSelectedAppointment() {
        int idx = cmbAppointment.getSelectedIndex();
        if (idx <= 0 || idx - 1 >= appointmentChoices.length) {
            return null;
        }
        return appointmentChoices[idx - 1];
    }

    private void displaySelectedAppointmentDetails() {
        if (isUpdatingCombo) {
            return;
        }
        Appointment selected = getSelectedAppointment();
        if (selected == null) {
            clearDisplayedDetails();
            return;
        }
        String custType = normalizeCustomerType(selected.getCustomer());
        txtCustomerType.setText(custType);
        applyCustomerTypeStyling(custType);
        txtService.setText(selected.getService() != null ? selected.getService() : "");
        txtTime.setText(selected.getTime() != null ? selected.getTime() : "");
    }

    private void clearDisplayedDetails() {
        txtCustomerType.setText("");
        applyCustomerTypeStyling("");
        txtService.setText("");
        txtTime.setText("");
    }

    private void refreshQueueTable() {
        DefaultTableModel model = (DefaultTableModel) queueTable.getModel();
        model.setRowCount(0);
        currentQueueItems = SalonService.getQueueAppointments();
        for (int i = 0; i < currentQueueItems.length; i++) {
            Appointment appt = currentQueueItems[i];
            if (appt != null) {
                Customer cust = appt.getCustomer();
                String custName = cust != null ? cust.getCustomerName() : "";
                String custType = normalizeCustomerType(cust);
                boolean isVip = "VIP".equalsIgnoreCase(custType);
                String queueLabel = "#" + (i + 1) + " (" + appt.getAppointmentId() + (isVip ? " - VIP)" : ")");
                model.addRow(new Object[]{
                    queueLabel,
                    custName,
                    custType,
                    appt.getService()
                });
            }
        }
        updateQueueCount();
    }

    private void updateQueueCount() {
        lblQueueCountValue.setText(String.valueOf(SalonService.getQueueSize()));
    }

    /**
     * Displays the current In Progress customer details in the header banner,
     * or restores the default subtitle once service completes.
     */
    private void syncCurrentServingDisplay() {
        Appointment current = SalonService.getCurrentInProgressAppointment();
        if (current != null) {
            Customer cust = current.getCustomer();
            String custName = cust != null ? cust.getCustomerName() : "Customer";
            lblPageSubtitle.setText("In Progress: " + current.getAppointmentId() + " - " + custName
                    + " (" + current.getService() + ")");
        } else {
            lblPageSubtitle.setText("Manage customer queue");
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
        queueFormCardPanel = new javax.swing.JPanel();
        lblAppointment = new javax.swing.JLabel();
        cmbAppointment = new javax.swing.JComboBox<>();
        lblCustomerType = new javax.swing.JLabel();
        txtCustomerType = new javax.swing.JTextField();
        lblService = new javax.swing.JLabel();
        txtService = new javax.swing.JTextField();
        lblTime = new javax.swing.JLabel();
        txtTime = new javax.swing.JTextField();
        btnAddToQueue = new javax.swing.JButton();
        btnServeNext = new javax.swing.JButton();
        btnRemove = new javax.swing.JButton();
        btnClearQueue = new javax.swing.JButton();
        queueListCardPanel = new javax.swing.JPanel();
        queueCardHeaderPanel = new javax.swing.JPanel();
        lblQueueListTitle = new javax.swing.JLabel();
        tableWrapperPanel = new javax.swing.JPanel();
        queueTableHeaderPanel = new javax.swing.JPanel();
        lblColQueueNo = new javax.swing.JLabel();
        lblColCustomerName = new javax.swing.JLabel();
        lblColCustomerType = new javax.swing.JLabel();
        lblColService = new javax.swing.JLabel();
        queueScrollPane = new javax.swing.JScrollPane();
        queueTable = new javax.swing.JTable();
        queueCountPanel = new javax.swing.JPanel();
        lblQueueCountCaption = new javax.swing.JLabel();
        lblQueueCountValue = new javax.swing.JLabel();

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

        btnNavQueue.setBackground(new java.awt.Color(200, 83, 123));
        btnNavQueue.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavQueue.setForeground(new java.awt.Color(255, 255, 255));
        btnNavQueue.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_queue_white.png"))); // NOI18N
        btnNavQueue.setText("  Waiting Queue");
        btnNavQueue.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 83, 123), 1, true));
        btnNavQueue.setContentAreaFilled(false);
        btnNavQueue.setFocusPainted(false);
        btnNavQueue.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavQueue.setOpaque(true);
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

        btnNavHistory.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnNavHistory.setForeground(new java.awt.Color(255, 255, 255));
        btnNavHistory.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_history_white.png"))); // NOI18N
        btnNavHistory.setText("  Appointment History");
        btnNavHistory.setBorderPainted(false);
        btnNavHistory.setContentAreaFilled(false);
        btnNavHistory.setFocusPainted(false);
        btnNavHistory.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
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
        lblHeaderIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/header_queue.png"))); // NOI18N

        lblPageTitle.setFont(new java.awt.Font("Segoe UI", 1, 25)); // NOI18N
        lblPageTitle.setForeground(new java.awt.Color(110, 22, 55));
        lblPageTitle.setText("Waiting Queue");

        lblPageSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPageSubtitle.setForeground(new java.awt.Color(85, 85, 85));
        lblPageSubtitle.setText("Manage customer queue");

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
                    .addComponent(lblPageTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPageSubtitle, javax.swing.GroupLayout.PREFERRED_SIZE, 430, javax.swing.GroupLayout.PREFERRED_SIZE))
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

        queueFormCardPanel.setBackground(new java.awt.Color(253, 242, 246));
        queueFormCardPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(242, 200, 216), 1, true));

        lblAppointment.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAppointment.setForeground(new java.awt.Color(30, 30, 30));
        lblAppointment.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblAppointment.setText("Appointment :");

        cmbAppointment.setBackground(new java.awt.Color(255, 255, 255));
        cmbAppointment.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbAppointment.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Appointment" }));
        cmbAppointment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbAppointmentActionPerformed(evt);
            }
        });

        lblCustomerType.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblCustomerType.setForeground(new java.awt.Color(30, 30, 30));
        lblCustomerType.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblCustomerType.setText("Customer Type :");

        txtCustomerType.setEditable(false);
        txtCustomerType.setBackground(new java.awt.Color(248, 245, 247));
        txtCustomerType.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtCustomerType.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 184, 190), 1, true));

        lblService.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblService.setForeground(new java.awt.Color(30, 30, 30));
        lblService.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblService.setText("Service :");

        txtService.setEditable(false);
        txtService.setBackground(new java.awt.Color(248, 245, 247));
        txtService.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtService.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 184, 190), 1, true));

        lblTime.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTime.setForeground(new java.awt.Color(30, 30, 30));
        lblTime.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTime.setText("Time :");

        txtTime.setEditable(false);
        txtTime.setBackground(new java.awt.Color(248, 245, 247));
        txtTime.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTime.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 184, 190), 1, true));

        btnAddToQueue.setBackground(new java.awt.Color(250, 211, 227));
        btnAddToQueue.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAddToQueue.setForeground(new java.awt.Color(30, 30, 30));
        btnAddToQueue.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_add.png"))); // NOI18N
        btnAddToQueue.setText("  Add to Queue");
        btnAddToQueue.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(231, 168, 194), 1, true));
        btnAddToQueue.setContentAreaFilled(false);
        btnAddToQueue.setFocusPainted(false);
        btnAddToQueue.setOpaque(true);
        btnAddToQueue.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddToQueueActionPerformed(evt);
            }
        });

        btnServeNext.setBackground(new java.awt.Color(250, 211, 227));
        btnServeNext.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnServeNext.setForeground(new java.awt.Color(30, 30, 30));
        btnServeNext.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_serve_next.png"))); // NOI18N
        btnServeNext.setText("  Serve Next");
        btnServeNext.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(231, 168, 194), 1, true));
        btnServeNext.setContentAreaFilled(false);
        btnServeNext.setFocusPainted(false);
        btnServeNext.setOpaque(true);
        btnServeNext.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnServeNextActionPerformed(evt);
            }
        });

        btnRemove.setBackground(new java.awt.Color(250, 211, 227));
        btnRemove.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnRemove.setForeground(new java.awt.Color(30, 30, 30));
        btnRemove.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_remove_x.png"))); // NOI18N
        btnRemove.setText("  Remove");
        btnRemove.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(231, 168, 194), 1, true));
        btnRemove.setContentAreaFilled(false);
        btnRemove.setFocusPainted(false);
        btnRemove.setOpaque(true);
        btnRemove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoveActionPerformed(evt);
            }
        });

        btnClearQueue.setBackground(new java.awt.Color(250, 211, 227));
        btnClearQueue.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnClearQueue.setForeground(new java.awt.Color(30, 30, 30));
        btnClearQueue.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_clear_queue.png"))); // NOI18N
        btnClearQueue.setText("  Clear Queue");
        btnClearQueue.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(231, 168, 194), 1, true));
        btnClearQueue.setContentAreaFilled(false);
        btnClearQueue.setFocusPainted(false);
        btnClearQueue.setOpaque(true);
        btnClearQueue.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearQueueActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout queueFormCardPanelLayout = new javax.swing.GroupLayout(queueFormCardPanel);
        queueFormCardPanel.setLayout(queueFormCardPanelLayout);
        queueFormCardPanelLayout.setHorizontalGroup(
            queueFormCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(queueFormCardPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(queueFormCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblService, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(queueFormCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbAppointment, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtService))
                .addGap(16, 16, 16)
                .addGroup(queueFormCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblCustomerType, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTime, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(queueFormCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtCustomerType, javax.swing.GroupLayout.DEFAULT_SIZE, 148, Short.MAX_VALUE)
                    .addComponent(txtTime, javax.swing.GroupLayout.DEFAULT_SIZE, 148, Short.MAX_VALUE))
                .addGap(24, 24, 24))
            .addGroup(queueFormCardPanelLayout.createSequentialGroup()
                .addGap(44, 44, 44)
                .addComponent(btnAddToQueue, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(btnServeNext, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(btnRemove, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(btnClearQueue, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
                .addGap(44, 44, 44))
        );
        queueFormCardPanelLayout.setVerticalGroup(
            queueFormCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(queueFormCardPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(queueFormCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblAppointment)
                    .addComponent(cmbAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCustomerType)
                    .addComponent(txtCustomerType, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(queueFormCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblService)
                    .addComponent(txtService, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTime)
                    .addComponent(txtTime, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addGroup(queueFormCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddToQueue, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnServeNext, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRemove, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClearQueue, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        queueListCardPanel.setBackground(new java.awt.Color(255, 255, 255));
        queueListCardPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(214, 207, 210), 1, true));

        queueCardHeaderPanel.setBackground(new java.awt.Color(250, 214, 229));

        lblQueueListTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblQueueListTitle.setForeground(new java.awt.Color(43, 20, 29));
        lblQueueListTitle.setText("Current Waiting Queue");

        javax.swing.GroupLayout queueCardHeaderPanelLayout = new javax.swing.GroupLayout(queueCardHeaderPanel);
        queueCardHeaderPanel.setLayout(queueCardHeaderPanelLayout);
        queueCardHeaderPanelLayout.setHorizontalGroup(
            queueCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(queueCardHeaderPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblQueueListTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        queueCardHeaderPanelLayout.setVerticalGroup(
            queueCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblQueueListTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
        );

        tableWrapperPanel.setBackground(new java.awt.Color(255, 255, 255));
        tableWrapperPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(214, 207, 210), 1, true));

        queueTableHeaderPanel.setBackground(new java.awt.Color(248, 196, 218));

        lblColQueueNo.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColQueueNo.setForeground(new java.awt.Color(30, 30, 30));
        lblColQueueNo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColQueueNo.setText("Queue No.");

        lblColCustomerName.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColCustomerName.setForeground(new java.awt.Color(30, 30, 30));
        lblColCustomerName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColCustomerName.setText("Customer Name");

        lblColCustomerType.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColCustomerType.setForeground(new java.awt.Color(30, 30, 30));
        lblColCustomerType.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColCustomerType.setText("Customer Type");

        lblColService.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColService.setForeground(new java.awt.Color(30, 30, 30));
        lblColService.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColService.setText("Service");

        javax.swing.GroupLayout queueTableHeaderPanelLayout = new javax.swing.GroupLayout(queueTableHeaderPanel);
        queueTableHeaderPanel.setLayout(queueTableHeaderPanelLayout);
        queueTableHeaderPanelLayout.setHorizontalGroup(
            queueTableHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(queueTableHeaderPanelLayout.createSequentialGroup()
                .addComponent(lblColQueueNo, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColCustomerName, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColCustomerType, javax.swing.GroupLayout.DEFAULT_SIZE, 125, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColService, javax.swing.GroupLayout.DEFAULT_SIZE, 275, Short.MAX_VALUE))
        );
        queueTableHeaderPanelLayout.setVerticalGroup(
            queueTableHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblColQueueNo, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
            .addComponent(lblColCustomerName, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColCustomerType, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColService, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        queueScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        queueScrollPane.setBorder(null);

        queueTable.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        queueTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Queue No.", "Customer Name", "Customer Type", "Service"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        queueTable.setRowHeight(32);
        queueTable.setSelectionBackground(new java.awt.Color(252, 226, 237));
        queueTable.setSelectionForeground(new java.awt.Color(30, 30, 30));
        queueTable.setShowHorizontalLines(false);
        queueTable.setShowVerticalLines(false);
        queueScrollPane.setViewportView(queueTable);

        javax.swing.GroupLayout tableWrapperPanelLayout = new javax.swing.GroupLayout(tableWrapperPanel);
        tableWrapperPanel.setLayout(tableWrapperPanelLayout);
        tableWrapperPanelLayout.setHorizontalGroup(
            tableWrapperPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(queueTableHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(queueScrollPane)
        );
        tableWrapperPanelLayout.setVerticalGroup(
            tableWrapperPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tableWrapperPanelLayout.createSequentialGroup()
                .addComponent(queueTableHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(queueScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 242, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout queueListCardPanelLayout = new javax.swing.GroupLayout(queueListCardPanel);
        queueListCardPanel.setLayout(queueListCardPanelLayout);
        queueListCardPanelLayout.setHorizontalGroup(
            queueListCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(queueCardHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(queueListCardPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(tableWrapperPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        queueListCardPanelLayout.setVerticalGroup(
            queueListCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(queueListCardPanelLayout.createSequentialGroup()
                .addComponent(queueCardHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(tableWrapperPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        queueCountPanel.setBackground(new java.awt.Color(250, 217, 232));
        queueCountPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(242, 200, 216), 1, true));

        lblQueueCountCaption.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblQueueCountCaption.setForeground(new java.awt.Color(30, 30, 30));
        lblQueueCountCaption.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblQueueCountCaption.setText("Customers in Queue :");

        lblQueueCountValue.setBackground(new java.awt.Color(255, 255, 255));
        lblQueueCountValue.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblQueueCountValue.setForeground(new java.awt.Color(110, 22, 55));
        lblQueueCountValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblQueueCountValue.setText("0");
        lblQueueCountValue.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(242, 200, 216), 1, true));
        lblQueueCountValue.setOpaque(true);

        javax.swing.GroupLayout queueCountPanelLayout = new javax.swing.GroupLayout(queueCountPanel);
        queueCountPanel.setLayout(queueCountPanelLayout);
        queueCountPanelLayout.setHorizontalGroup(
            queueCountPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(queueCountPanelLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(lblQueueCountCaption, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblQueueCountValue, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );
        queueCountPanelLayout.setVerticalGroup(
            queueCountPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(queueCountPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(queueCountPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblQueueCountCaption)
                    .addComponent(lblQueueCountValue, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8))
        );

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerBannerPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(queueFormCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(queueListCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(mainPanelLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(queueCountPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(24, 24, 24))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addComponent(headerBannerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(queueFormCardPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(queueListCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(queueCountPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
        loadAppointmentCombo();
        refreshQueueTable();
        syncCurrentServingDisplay();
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

    private void cmbAppointmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAppointmentActionPerformed
        displaySelectedAppointmentDetails();
    }//GEN-LAST:event_cmbAppointmentActionPerformed

    private void btnAddToQueueActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddToQueueActionPerformed
        Appointment selected = getSelectedAppointment();
        if (selected == null) {
            clearDisplayedDetails();
            JOptionPane.showMessageDialog(this,
                    "Please select a customer appointment to add to the queue.",
                    "No Selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        ServiceResult result = SalonService.checkInAppointment(selected.getAppointmentId());
        if (!result.isSuccess()) {
            JOptionPane.showMessageDialog(this, result.getMessage(), "Check-In Validation", JOptionPane.WARNING_MESSAGE);
            loadAppointmentCombo();
            return;
        }
        loadAppointmentCombo();
        refreshQueueTable();
        syncCurrentServingDisplay();
        JOptionPane.showMessageDialog(this, result.getMessage(), "Customer Checked In", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnAddToQueueActionPerformed

    private void btnServeNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnServeNextActionPerformed
        ServiceResult result = SalonService.serveNextCustomer();
        refreshQueueTable();
        syncCurrentServingDisplay();
        JOptionPane.showMessageDialog(
                this,
                result.getMessage(),
                "Serve Next",
                result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
        );
    }//GEN-LAST:event_btnServeNextActionPerformed

    private void btnRemoveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveActionPerformed
        int row = queueTable.getSelectedRow();
        if (row < 0 || row >= currentQueueItems.length) {
            JOptionPane.showMessageDialog(this, "Please select a waiting customer in the queue to cancel and remove.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Appointment selected = currentQueueItems[row];
        String id = selected.getAppointmentId();
        Customer cust = selected.getCustomer();
        String name = cust != null ? cust.getCustomerName() : "Customer";

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel appointment " + id + " (" + name + ") and remove from queue?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            ServiceResult result = SalonService.removeFromQueueAndCancel(id);
            loadAppointmentCombo();
            refreshQueueTable();
            syncCurrentServingDisplay();
            JOptionPane.showMessageDialog(
                    this,
                    result.getMessage(),
                    "Removed from Queue",
                    result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
            );
        }
    }//GEN-LAST:event_btnRemoveActionPerformed

    private void btnClearQueueActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearQueueActionPerformed
        if (SalonService.getQueueSize() == 0) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Clear all waiting customers from the queue?", "Clear Queue", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            SalonService.clearQueue();
            loadAppointmentCombo();
            refreshQueueTable();
        }
    }//GEN-LAST:event_btnClearQueueActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new waitingQueue().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddToQueue;
    private javax.swing.JButton btnClearQueue;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnNavAppointments;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavHistory;
    private javax.swing.JButton btnNavQueue;
    private javax.swing.JButton btnNavSearch;
    private javax.swing.JButton btnNavVip;
    private javax.swing.JButton btnRemove;
    private javax.swing.JButton btnServeNext;
    private javax.swing.JComboBox<String> cmbAppointment;
    private javax.swing.JPanel headerBannerPanel;
    private javax.swing.JLabel lblAppointment;
    private javax.swing.JLabel lblBannerGraphic;
    private javax.swing.JLabel lblBrandLine1;
    private javax.swing.JLabel lblBrandLine2;
    private javax.swing.JLabel lblColCustomerName;
    private javax.swing.JLabel lblColCustomerType;
    private javax.swing.JLabel lblColQueueNo;
    private javax.swing.JLabel lblColService;
    private javax.swing.JLabel lblCustomerType;
    private javax.swing.JLabel lblHeaderIcon;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblPageSubtitle;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JLabel lblQueueCountCaption;
    private javax.swing.JLabel lblQueueCountValue;
    private javax.swing.JLabel lblQueueListTitle;
    private javax.swing.JLabel lblService;
    private javax.swing.JLabel lblTime;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel queueCardHeaderPanel;
    private javax.swing.JPanel queueCountPanel;
    private javax.swing.JPanel queueFormCardPanel;
    private javax.swing.JPanel queueListCardPanel;
    private javax.swing.JScrollPane queueScrollPane;
    private javax.swing.JTable queueTable;
    private javax.swing.JPanel queueTableHeaderPanel;
    private javax.swing.JSeparator sidebarDivider;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JPanel tableWrapperPanel;
    private javax.swing.JTextField txtCustomerType;
    private javax.swing.JTextField txtService;
    private javax.swing.JTextField txtTime;
    // End of variables declaration//GEN-END:variables
}
