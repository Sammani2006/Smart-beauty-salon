package interfaces;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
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
 * NetBeans JFrame Form for managing VIP customer appointments using the shared list.
 */
public class vipCustomers extends javax.swing.JFrame {

    private Appointment[] vipAppointments = new Appointment[0];
    private String selectedVipAppointmentId = null;
    private final Runnable dataChangeListener = () -> {
        if (SwingUtilities.isEventDispatchThread()) {
            refreshVipTable();
        } else {
            SwingUtilities.invokeLater(this::refreshVipTable);
        }
    };

    /**
     * Creates new form vipCustomers
     */
    public vipCustomers() {
        initComponents();
        setIconImage(new ImageIcon(getClass().getResource("/interfaces/icons/app_icon.png")).getImage());
        styleInputsAndLabels();
        TableStyler.configureTable(
                listTableHeaderPanel,
                vipScrollPane,
                vipTable,
                new JLabel[]{lblColId, lblColCustomerName, lblColContactNumber, lblColService, lblColPrice, lblColDate, lblColTime, lblColStatus},
                new double[]{0.07, 0.17, 0.17, 0.17, 0.11, 0.11, 0.10, 0.10}
        );
        cmbService.setModel(new DefaultComboBoxModel<>(SalonService.getServiceOptions()));
        cmbService.addActionListener(e -> updatePriceDisplay());
        vipTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateCancelButtonState();
            }
        });
        clearFields();
        refreshVipTable();

        SalonService.addAppointmentChangeListener(dataChangeListener);
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                refreshVipTable();
            }
        });
    }

    @Override
    public void dispose() {
        SalonService.removeAppointmentChangeListener(dataChangeListener);
        super.dispose();
    }

    private void updatePriceDisplay() {
        String selectedService = cmbService.getSelectedItem() != null
                ? String.valueOf(cmbService.getSelectedItem())
                : "";
        txtPrice.setText(SalonService.getFormattedServicePrice(selectedService));
    }

    private void styleInputsAndLabels() {
        JTextField[] fields = {txtCustomerName, txtContactNumber, txtTime, txtCustomerType, txtPrice};
        for (int i = 0; i < fields.length; i++) {
            fields[i].setBorder(BorderFactory.createCompoundBorder(
                    fields[i].getBorder(),
                    BorderFactory.createEmptyBorder(2, 8, 2, 8)
            ));
        }
        txtDate.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        txtDate.setToolTipText("Enter date (yyyy-MM-dd) or click calendar icon");
        lblFormDateIcon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblFormDateIcon.setToolTipText("Click to select appointment date");
        DateTimePickerUtil.attachTimePicker(txtTime);

        txtCustomerType.setEditable(false);
        txtCustomerType.setText("VIP");
        txtCustomerType.setBackground(new Color(248, 245, 247));
        txtPrice.setEditable(false);
        txtPrice.setBackground(new Color(248, 245, 247));

        JLabel[] labels = {lblCustomerName, lblContactNumber, lblService, lblDate, lblTime, lblCustomerType, lblPrice};
        for (int i = 0; i < labels.length; i++) {
            labels[i].setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        }
    }

    private void refreshVipTable() {
        DefaultTableModel model = (DefaultTableModel) vipTable.getModel();
        model.setRowCount(0);
        vipAppointments = SalonService.getActiveVipAppointments();
        for (int i = 0; i < vipAppointments.length; i++) {
            Appointment appt = vipAppointments[i];
            if (appt != null) {
                Customer cust = appt.getCustomer();
                model.addRow(new Object[]{
                    appt.getAppointmentId(),
                    cust != null ? cust.getCustomerName() : "",
                    cust != null ? cust.getContactNumber() : "",
                    appt.getService(),
                    SalonService.getAppointmentDisplayPrice(appt),
                    appt.getDate(),
                    appt.getTime(),
                    appt.getStatus()
                });
            }
        }
        updateCancelButtonState();
    }

    private void updateCancelButtonState() {
        int row = vipTable.getSelectedRow();
        if (row < 0) {
            btnDelete.setEnabled(true);
            return;
        }
        String status = "";
        if (vipAppointments != null && row < vipAppointments.length && vipAppointments[row] != null) {
            status = vipAppointments[row].getStatus();
        } else {
            Object statusObj = vipTable.getValueAt(row, 7);
            status = statusObj != null ? String.valueOf(statusObj) : "";
        }
        btnDelete.setEnabled(SalonService.canCancelStatus(status));
    }

    private void clearFields() {
        selectedVipAppointmentId = null;
        txtCustomerName.setText("");
        txtContactNumber.setText("");
        cmbService.setSelectedIndex(0);
        txtPrice.setText("");
        txtDate.setText(DateTimePickerUtil.getCurrentDateString());
        txtTime.setText(DateTimePickerUtil.getCurrentTimeString());
        txtCustomerType.setText("VIP");
        txtCustomerType.setEditable(false);
        vipTable.clearSelection();
        updateCancelButtonState();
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
        formCardPanel = new javax.swing.JPanel();
        formCardHeaderPanel = new javax.swing.JPanel();
        lblFormCardTitle = new javax.swing.JLabel();
        lblCustomerName = new javax.swing.JLabel();
        txtCustomerName = new javax.swing.JTextField();
        lblContactNumber = new javax.swing.JLabel();
        txtContactNumber = new javax.swing.JTextField();
        lblService = new javax.swing.JLabel();
        cmbService = new javax.swing.JComboBox<>();
        lblPrice = new javax.swing.JLabel();
        txtPrice = new javax.swing.JTextField();
        lblDate = new javax.swing.JLabel();
        dateInputPanel = new javax.swing.JPanel();
        txtDate = new javax.swing.JTextField();
        lblFormDateIcon = new javax.swing.JLabel();
        lblTime = new javax.swing.JLabel();
        txtTime = new javax.swing.JTextField();
        lblCustomerType = new javax.swing.JLabel();
        txtCustomerType = new javax.swing.JTextField();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        listCardPanel = new javax.swing.JPanel();
        listCardHeaderPanel = new javax.swing.JPanel();
        lblListCardTitle = new javax.swing.JLabel();
        tableWrapperPanel = new javax.swing.JPanel();
        listTableHeaderPanel = new javax.swing.JPanel();
        lblColId = new javax.swing.JLabel();
        lblColCustomerName = new javax.swing.JLabel();
        lblColContactNumber = new javax.swing.JLabel();
        lblColService = new javax.swing.JLabel();
        lblColPrice = new javax.swing.JLabel();
        lblColDate = new javax.swing.JLabel();
        lblColTime = new javax.swing.JLabel();
        lblColStatus = new javax.swing.JLabel();
        vipScrollPane = new javax.swing.JScrollPane();
        vipTable = new javax.swing.JTable();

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

        btnNavVip.setBackground(new java.awt.Color(200, 83, 123));
        btnNavVip.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavVip.setForeground(new java.awt.Color(255, 255, 255));
        btnNavVip.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_vip_white.png"))); // NOI18N
        btnNavVip.setText("  VIP Customers");
        btnNavVip.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 83, 123), 1, true));
        btnNavVip.setContentAreaFilled(false);
        btnNavVip.setFocusPainted(false);
        btnNavVip.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavVip.setOpaque(true);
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
        lblHeaderIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/header_vip.png"))); // NOI18N

        lblPageTitle.setFont(new java.awt.Font("Segoe UI", 1, 25)); // NOI18N
        lblPageTitle.setForeground(new java.awt.Color(110, 22, 55));
        lblPageTitle.setText("VIP Customers");

        lblPageSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPageSubtitle.setForeground(new java.awt.Color(85, 85, 85));
        lblPageSubtitle.setText("Manage VIP customer appointments");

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
                    .addComponent(lblPageTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPageSubtitle, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE))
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

        formCardPanel.setBackground(new java.awt.Color(253, 242, 246));
        formCardPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(242, 200, 216), 1, true));

        formCardHeaderPanel.setBackground(new java.awt.Color(250, 214, 229));

        lblFormCardTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblFormCardTitle.setForeground(new java.awt.Color(43, 20, 29));
        lblFormCardTitle.setText("Add / Update VIP Customer");

        javax.swing.GroupLayout formCardHeaderPanelLayout = new javax.swing.GroupLayout(formCardHeaderPanel);
        formCardHeaderPanel.setLayout(formCardHeaderPanelLayout);
        formCardHeaderPanelLayout.setHorizontalGroup(
            formCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(formCardHeaderPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblFormCardTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        formCardHeaderPanelLayout.setVerticalGroup(
            formCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblFormCardTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
        );

        lblCustomerName.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblCustomerName.setForeground(new java.awt.Color(30, 30, 30));
        lblCustomerName.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblCustomerName.setText("Customer Name :");

        txtCustomerName.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtCustomerName.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 184, 190), 1, true));

        lblContactNumber.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblContactNumber.setForeground(new java.awt.Color(30, 30, 30));
        lblContactNumber.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblContactNumber.setText("Contact Number :");

        txtContactNumber.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtContactNumber.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 184, 190), 1, true));

        lblService.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblService.setForeground(new java.awt.Color(30, 30, 30));
        lblService.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblService.setText("Service :");

        cmbService.setBackground(new java.awt.Color(255, 255, 255));
        cmbService.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbService.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Service", "Haircut & Styling", "Facial Treatment", "Manicure & Pedicure", "Hair Coloring", "Bridal Makeup" }));

        lblPrice.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPrice.setForeground(new java.awt.Color(30, 30, 30));
        lblPrice.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblPrice.setText("Price :");

        txtPrice.setEditable(false);
        txtPrice.setBackground(new java.awt.Color(248, 245, 247));
        txtPrice.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtPrice.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 184, 190), 1, true));

        lblDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDate.setForeground(new java.awt.Color(30, 30, 30));
        lblDate.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblDate.setText("Date :");

        dateInputPanel.setBackground(new java.awt.Color(255, 255, 255));
        dateInputPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 184, 190), 1, true));

        txtDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtDate.setBorder(null);

        lblFormDateIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblFormDateIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/date_calendar.png"))); // NOI18N
        lblFormDateIcon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblFormDateIconMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout dateInputPanelLayout = new javax.swing.GroupLayout(dateInputPanel);
        dateInputPanel.setLayout(dateInputPanelLayout);
        dateInputPanelLayout.setHorizontalGroup(
            dateInputPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dateInputPanelLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(txtDate)
                .addGap(4, 4, 4)
                .addComponent(lblFormDateIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4))
        );
        dateInputPanelLayout.setVerticalGroup(
            dateInputPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(txtDate, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
            .addComponent(lblFormDateIcon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        lblTime.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTime.setForeground(new java.awt.Color(30, 30, 30));
        lblTime.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTime.setText("Time :");

        txtTime.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTime.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 184, 190), 1, true));

        lblCustomerType.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblCustomerType.setForeground(new java.awt.Color(30, 30, 30));
        lblCustomerType.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblCustomerType.setText("Customer Type :");

        txtCustomerType.setEditable(false);
        txtCustomerType.setBackground(new java.awt.Color(248, 245, 247));
        txtCustomerType.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtCustomerType.setText("VIP");
        txtCustomerType.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 184, 190), 1, true));

        btnAdd.setBackground(new java.awt.Color(250, 211, 227));
        btnAdd.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(30, 30, 30));
        btnAdd.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_add.png"))); // NOI18N
        btnAdd.setText("  Add");
        btnAdd.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(231, 168, 194), 1, true));
        btnAdd.setContentAreaFilled(false);
        btnAdd.setFocusPainted(false);
        btnAdd.setOpaque(true);
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });

        btnUpdate.setBackground(new java.awt.Color(250, 211, 227));
        btnUpdate.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(30, 30, 30));
        btnUpdate.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_update.png"))); // NOI18N
        btnUpdate.setText("  Update");
        btnUpdate.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(231, 168, 194), 1, true));
        btnUpdate.setContentAreaFilled(false);
        btnUpdate.setFocusPainted(false);
        btnUpdate.setOpaque(true);
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });

        btnDelete.setBackground(new java.awt.Color(250, 211, 227));
        btnDelete.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnDelete.setForeground(new java.awt.Color(30, 30, 30));
        btnDelete.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_delete.png"))); // NOI18N
        btnDelete.setText("  Delete");
        btnDelete.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(231, 168, 194), 1, true));
        btnDelete.setContentAreaFilled(false);
        btnDelete.setFocusPainted(false);
        btnDelete.setOpaque(true);
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });

        btnClear.setBackground(new java.awt.Color(250, 211, 227));
        btnClear.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnClear.setForeground(new java.awt.Color(30, 30, 30));
        btnClear.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_clear.png"))); // NOI18N
        btnClear.setText("  Clear");
        btnClear.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(231, 168, 194), 1, true));
        btnClear.setContentAreaFilled(false);
        btnClear.setFocusPainted(false);
        btnClear.setOpaque(true);
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout formCardPanelLayout = new javax.swing.GroupLayout(formCardPanel);
        formCardPanel.setLayout(formCardPanelLayout);
        formCardPanelLayout.setHorizontalGroup(
            formCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(formCardHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(formCardPanelLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(formCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblCustomerName, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblContactNumber, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblService, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(formCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtCustomerName)
                    .addComponent(txtContactNumber)
                    .addComponent(cmbService, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtPrice))
                .addGap(38, 38, 38)
                .addGroup(formCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblDate, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTime, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCustomerType, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(formCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dateInputPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTime)
                    .addComponent(txtCustomerType))
                .addGap(26, 26, 26))
            .addGroup(formCardPanelLayout.createSequentialGroup()
                .addGap(44, 44, 44)
                .addComponent(btnAdd, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
                .addGap(22, 22, 22)
                .addComponent(btnUpdate, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
                .addGap(22, 22, 22)
                .addComponent(btnDelete, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
                .addGap(22, 22, 22)
                .addComponent(btnClear, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
                .addGap(44, 44, 44))
        );
        formCardPanelLayout.setVerticalGroup(
            formCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(formCardPanelLayout.createSequentialGroup()
                .addComponent(formCardHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(formCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblCustomerName)
                    .addComponent(txtCustomerName, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblDate)
                    .addComponent(dateInputPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(formCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblContactNumber)
                    .addComponent(txtContactNumber, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTime)
                    .addComponent(txtTime, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(formCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblService)
                    .addComponent(cmbService, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCustomerType)
                    .addComponent(txtCustomerType, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(formCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblPrice)
                    .addComponent(txtPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(formCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14))
        );

        listCardPanel.setBackground(new java.awt.Color(255, 255, 255));
        listCardPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(214, 207, 210), 1, true));

        listCardHeaderPanel.setBackground(new java.awt.Color(250, 214, 229));

        lblListCardTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblListCardTitle.setForeground(new java.awt.Color(43, 20, 29));
        lblListCardTitle.setText("VIP Customer List");

        javax.swing.GroupLayout listCardHeaderPanelLayout = new javax.swing.GroupLayout(listCardHeaderPanel);
        listCardHeaderPanel.setLayout(listCardHeaderPanelLayout);
        listCardHeaderPanelLayout.setHorizontalGroup(
            listCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(listCardHeaderPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblListCardTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        listCardHeaderPanelLayout.setVerticalGroup(
            listCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblListCardTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
        );

        tableWrapperPanel.setBackground(new java.awt.Color(255, 255, 255));
        tableWrapperPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(214, 207, 210), 1, true));

        listTableHeaderPanel.setBackground(new java.awt.Color(248, 196, 218));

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

        lblColDate.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColDate.setForeground(new java.awt.Color(30, 30, 30));
        lblColDate.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColDate.setText("Date");

        lblColPrice.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColPrice.setForeground(new java.awt.Color(30, 30, 30));
        lblColPrice.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColPrice.setText("Price");

        lblColTime.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColTime.setForeground(new java.awt.Color(30, 30, 30));
        lblColTime.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColTime.setText("Time");

        lblColStatus.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblColStatus.setForeground(new java.awt.Color(30, 30, 30));
        lblColStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblColStatus.setText("Status");

        javax.swing.GroupLayout listTableHeaderPanelLayout = new javax.swing.GroupLayout(listTableHeaderPanel);
        listTableHeaderPanel.setLayout(listTableHeaderPanelLayout);
        listTableHeaderPanelLayout.setHorizontalGroup(
            listTableHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(listTableHeaderPanelLayout.createSequentialGroup()
                .addComponent(lblColId, javax.swing.GroupLayout.DEFAULT_SIZE, 52, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColCustomerName, javax.swing.GroupLayout.DEFAULT_SIZE, 130, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColContactNumber, javax.swing.GroupLayout.DEFAULT_SIZE, 130, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColService, javax.swing.GroupLayout.DEFAULT_SIZE, 130, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColPrice, javax.swing.GroupLayout.DEFAULT_SIZE, 84, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColDate, javax.swing.GroupLayout.DEFAULT_SIZE, 84, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColTime, javax.swing.GroupLayout.DEFAULT_SIZE, 75, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColStatus, javax.swing.GroupLayout.DEFAULT_SIZE, 75, Short.MAX_VALUE))
        );
        listTableHeaderPanelLayout.setVerticalGroup(
            listTableHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblColId, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
            .addComponent(lblColCustomerName, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColContactNumber, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColService, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColPrice, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColDate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColTime, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        vipScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        vipScrollPane.setBorder(null);

        vipTable.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        vipTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Customer Name", "Contact Number", "Service", "Price", "Date", "Time", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        vipTable.setRowHeight(32);
        vipTable.setSelectionBackground(new java.awt.Color(252, 226, 237));
        vipTable.setSelectionForeground(new java.awt.Color(30, 30, 30));
        vipTable.setShowHorizontalLines(false);
        vipTable.setShowVerticalLines(false);
        vipTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                vipTableMouseClicked(evt);
            }
        });
        vipScrollPane.setViewportView(vipTable);

        javax.swing.GroupLayout tableWrapperPanelLayout = new javax.swing.GroupLayout(tableWrapperPanel);
        tableWrapperPanel.setLayout(tableWrapperPanelLayout);
        tableWrapperPanelLayout.setHorizontalGroup(
            tableWrapperPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(listTableHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(vipScrollPane)
        );
        tableWrapperPanelLayout.setVerticalGroup(
            tableWrapperPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tableWrapperPanelLayout.createSequentialGroup()
                .addComponent(listTableHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(vipScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout listCardPanelLayout = new javax.swing.GroupLayout(listCardPanel);
        listCardPanel.setLayout(listCardPanelLayout);
        listCardPanelLayout.setHorizontalGroup(
            listCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(listCardHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(listCardPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(tableWrapperPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        listCardPanelLayout.setVerticalGroup(
            listCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(listCardPanelLayout.createSequentialGroup()
                .addComponent(listCardHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(formCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(listCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(24, 24, 24))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addComponent(headerBannerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(formCardPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(listCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
        refreshVipTable();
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

    private void lblFormDateIconMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblFormDateIconMouseClicked
        DateTimePickerUtil.showDatePicker(lblFormDateIcon, txtDate);
    }//GEN-LAST:event_lblFormDateIconMouseClicked

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        ServiceResult addResult = SalonService.addAppointment(
                SalonService.generateNextAppointmentId(),
                txtCustomerName.getText(),
                txtContactNumber.getText(),
                String.valueOf(cmbService.getSelectedItem()),
                txtDate.getText(),
                txtTime.getText(),
                "VIP"
        );
        if (!addResult.isSuccess()) {
            JOptionPane.showMessageDialog(this, addResult.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        refreshVipTable();
        clearFields();
        JOptionPane.showMessageDialog(this, addResult.getMessage(), "VIP Appointment Booked", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        int row = vipTable.getSelectedRow();
        if (row < 0 && selectedVipAppointmentId == null) {
            JOptionPane.showMessageDialog(this, "Please select a VIP appointment row to update.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String targetId = selectedVipAppointmentId;
        if (targetId == null && row >= 0 && row < vipAppointments.length) {
            targetId = vipAppointments[row].getAppointmentId();
        }
        ServiceResult updateResult = SalonService.updateAppointment(
                targetId,
                txtCustomerName.getText(),
                txtContactNumber.getText(),
                String.valueOf(cmbService.getSelectedItem()),
                txtDate.getText(),
                txtTime.getText(),
                "VIP"
        );
        if (!updateResult.isSuccess()) {
            JOptionPane.showMessageDialog(this, updateResult.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        refreshVipTable();
        clearFields();
        JOptionPane.showMessageDialog(this, updateResult.getMessage(), "VIP Appointment Updated", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        int row = vipTable.getSelectedRow();
        if (row < 0 || row >= vipAppointments.length) {
            JOptionPane.showMessageDialog(this, "Please select a VIP appointment row to cancel.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Appointment selected = vipAppointments[row];
        if (!SalonService.canCancelStatus(selected.getStatus())) {
            JOptionPane.showMessageDialog(
                    this,
                    SalonService.getCancellationRestrictionMessage(selected),
                    "Cancellation Not Allowed",
                    JOptionPane.WARNING_MESSAGE
            );
            updateCancelButtonState();
            return;
        }
        String id = selected.getAppointmentId();
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel VIP appointment " + id + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            ServiceResult result = SalonService.cancelAppointment(id);
            if (!result.isSuccess()) {
                JOptionPane.showMessageDialog(
                        this,
                        result.getMessage(),
                        "Cancellation Not Allowed",
                        JOptionPane.WARNING_MESSAGE
                );
                updateCancelButtonState();
                return;
            }
            refreshVipTable();
            clearFields();
            JOptionPane.showMessageDialog(
                    this,
                    result.getMessage(),
                    "VIP Appointment Cancelled",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearFields();
    }//GEN-LAST:event_btnClearActionPerformed

    private void vipTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_vipTableMouseClicked
        int row = vipTable.getSelectedRow();
        if (row >= 0 && row < vipAppointments.length) {
            Appointment selected = vipAppointments[row];
            selectedVipAppointmentId = selected.getAppointmentId();
            Customer cust = selected.getCustomer();
            txtCustomerName.setText(cust != null ? cust.getCustomerName() : "");
            txtContactNumber.setText(cust != null ? cust.getContactNumber() : "");
            cmbService.setSelectedItem(selected.getService());
            txtPrice.setText(SalonService.getAppointmentDisplayPrice(selected));
            txtDate.setText(selected.getDate());
            txtTime.setText(selected.getTime());
            txtCustomerType.setText("VIP");
        }
    }//GEN-LAST:event_vipTableMouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new vipCustomers().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnNavAppointments;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavHistory;
    private javax.swing.JButton btnNavQueue;
    private javax.swing.JButton btnNavSearch;
    private javax.swing.JButton btnNavVip;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cmbService;
    private javax.swing.JPanel dateInputPanel;
    private javax.swing.JPanel formCardHeaderPanel;
    private javax.swing.JPanel formCardPanel;
    private javax.swing.JPanel headerBannerPanel;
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
    private javax.swing.JLabel lblContactNumber;
    private javax.swing.JLabel lblCustomerName;
    private javax.swing.JLabel lblCustomerType;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblFormCardTitle;
    private javax.swing.JLabel lblFormDateIcon;
    private javax.swing.JLabel lblHeaderIcon;
    private javax.swing.JLabel lblListCardTitle;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblPageSubtitle;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JLabel lblPrice;
    private javax.swing.JLabel lblService;
    private javax.swing.JLabel lblTime;
    private javax.swing.JPanel listCardHeaderPanel;
    private javax.swing.JPanel listCardPanel;
    private javax.swing.JPanel listTableHeaderPanel;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JSeparator sidebarDivider;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JPanel tableWrapperPanel;
    private javax.swing.JTextField txtContactNumber;
    private javax.swing.JTextField txtCustomerName;
    private javax.swing.JTextField txtCustomerType;
    private javax.swing.JTextField txtDate;
    private javax.swing.JTextField txtPrice;
    private javax.swing.JTextField txtTime;
    private javax.swing.JScrollPane vipScrollPane;
    private javax.swing.JTable vipTable;
    // End of variables declaration//GEN-END:variables
}
