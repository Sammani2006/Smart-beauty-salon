package interfaces;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.Appointment;
import model.Customer;
import service.DateTimePickerUtil;
import service.SalonService;
import service.TableStyler;

/**
 * NetBeans JFrame Form for searching, sorting, and viewing customer records.
 */
public class searchAndSort extends javax.swing.JFrame {

    private final DefaultListModel<String> suggestionModel = new DefaultListModel<>();
    private final JList<String> suggestionList = new JList<>(suggestionModel);
    private final JPopupMenu suggestionPopup = new JPopupMenu();
    private boolean isUpdatingInput = false;
    private Appointment[] currentDisplayedAppointments = new Appointment[0];
    private final Runnable dataChangeListener = () -> {
        if (SwingUtilities.isEventDispatchThread()) {
            refreshSearchData();
        } else {
            SwingUtilities.invokeLater(this::refreshSearchData);
        }
    };

    /**
     * Creates new form searchAndSort
     */
    public searchAndSort() {
        initComponents();
        setIconImage(new ImageIcon(getClass().getResource("/interfaces/icons/app_icon.png")).getImage());
        txtKeyword.setBorder(BorderFactory.createCompoundBorder(
                txtKeyword.getBorder(),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        txtSearchDate.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        txtSearchDate.setToolTipText("Enter date (yyyy-MM-dd) or click calendar icon");
        DateTimePickerUtil.attachDatePicker(lblSearchDateIcon, txtSearchDate);

        lblSearchBy.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        lblKeyword.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        lblSortBy.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        lblOrder.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));

        TableStyler.configureTable(
                resultTableHeaderPanel,
                resultScrollPane,
                resultTable,
                new JLabel[]{lblColId, lblColCustomerName, lblColService, lblColDate, lblColTime, lblColType},
                new double[]{0.09, 0.25, 0.23, 0.15, 0.14, 0.14}
        );

        configureAutoCompletePopup();
        attachSearchInputListeners();
        updateSearchInputComponent();
        loadAllRecords();

        SalonService.addAppointmentChangeListener(dataChangeListener);
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                refreshSearchData();
            }
        });
    }

    @Override
    public void dispose() {
        SalonService.removeAppointmentChangeListener(dataChangeListener);
        super.dispose();
    }

    /**
     * Refreshes displayed search results and auto-complete suggestions using the latest shared records.
     */
    private void refreshSearchData() {
        String searchBy = String.valueOf(cmbSearchBy.getSelectedItem());
        String query = resolveCurrentSearchQuery(searchBy);
        if (query == null) {
            loadAllRecords();
        } else {
            populateFromAppointments(SalonService.searchByField(searchBy, query));
        }
        if (suggestionPopup.isVisible()) {
            refreshAutoCompleteSuggestions();
        }
    }

    private String resolveCurrentSearchQuery(String searchBy) {
        switch (searchBy) {
            case "Appointment ID":
            case "Customer Name": {
                String text = txtKeyword.getText().trim();
                return text.isEmpty() ? null : text;
            }
            case "Service":
            case "Customer Type":
            case "Status": {
                String sel = cmbSearchValue.getSelectedItem() != null
                        ? String.valueOf(cmbSearchValue.getSelectedItem()).trim()
                        : "";
                if (sel.isEmpty() || "All Services".equals(sel)
                        || "All Types".equals(sel) || "All Statuses".equals(sel)) {
                    return null;
                }
                return sel;
            }
            case "Appointment Date": {
                LocalDate parsed = DateTimePickerUtil.parseDateOrNull(txtSearchDate.getText());
                return parsed != null ? parsed.format(DateTimePickerUtil.DATE_FORMATTER) : null;
            }
            default:
                return null;
        }
    }

    private void configureAutoCompletePopup() {
        suggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        suggestionList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        suggestionList.setBackground(Color.WHITE);
        suggestionList.setForeground(new Color(30, 30, 30));
        suggestionList.setSelectionBackground(new Color(252, 226, 237));
        suggestionList.setSelectionForeground(new Color(30, 30, 30));
        suggestionList.setFixedCellHeight(26);
        suggestionList.setFocusable(false);

        JScrollPane suggestionScroll = new JScrollPane(suggestionList);
        suggestionScroll.setBorder(BorderFactory.createLineBorder(new Color(214, 184, 198), 1));
        suggestionScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        suggestionPopup.setBorder(BorderFactory.createEmptyBorder());
        suggestionPopup.setFocusable(false);
        suggestionPopup.add(suggestionScroll);

        suggestionList.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int idx = suggestionList.locationToIndex(e.getPoint());
                if (idx >= 0) {
                    suggestionList.setSelectedIndex(idx);
                }
            }
        });

        suggestionList.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int idx = suggestionList.locationToIndex(e.getPoint());
                if (idx >= 0) {
                    suggestionList.setSelectedIndex(idx);
                    acceptSelectedSuggestion();
                }
            }
        });
    }

    private void attachSearchInputListeners() {
        txtKeyword.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                handleKeywordChange();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                handleKeywordChange();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                handleKeywordChange();
            }
        });

        txtKeyword.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    if (suggestionPopup.isVisible() && suggestionModel.getSize() > 0) {
                        int next = Math.min(suggestionList.getSelectedIndex() + 1, suggestionModel.getSize() - 1);
                        if (next < 0) {
                            next = 0;
                        }
                        suggestionList.setSelectedIndex(next);
                        suggestionList.ensureIndexIsVisible(next);
                        e.consume();
                    } else if (!txtKeyword.getText().trim().isEmpty()) {
                        refreshAutoCompleteSuggestions();
                        e.consume();
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    if (suggestionPopup.isVisible() && suggestionModel.getSize() > 0) {
                        int prev = Math.max(suggestionList.getSelectedIndex() - 1, 0);
                        suggestionList.setSelectedIndex(prev);
                        suggestionList.ensureIndexIsVisible(prev);
                        e.consume();
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    if (suggestionPopup.isVisible() && suggestionList.getSelectedIndex() >= 0) {
                        acceptSelectedSuggestion();
                    } else {
                        hideSuggestionPopup();
                        btnSearchActionPerformed(null);
                    }
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    hideSuggestionPopup();
                    e.consume();
                }
            }
        });

        txtSearchDate.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!isUpdatingInput && txtSearchDate.getText().trim().isEmpty()) {
                    loadAllRecords();
                }
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                if (!isUpdatingInput && txtSearchDate.getText().trim().isEmpty()) {
                    loadAllRecords();
                }
            }
        });
    }

    private void handleKeywordChange() {
        if (isUpdatingInput) {
            return;
        }
        String text = txtKeyword.getText().trim();
        if (text.isEmpty()) {
            hideSuggestionPopup();
            loadAllRecords();
            return;
        }
        refreshAutoCompleteSuggestions();
    }

    private void refreshAutoCompleteSuggestions() {
        String searchBy = String.valueOf(cmbSearchBy.getSelectedItem());
        String query = txtKeyword.getText().trim();
        if (query.isEmpty()) {
            hideSuggestionPopup();
            return;
        }

        String[] suggestions;
        if ("Appointment ID".equals(searchBy)) {
            suggestions = SalonService.getAppointmentIdSuggestions(query);
        } else if ("Customer Name".equals(searchBy)) {
            suggestions = SalonService.getCustomerNameSuggestions(query);
        } else {
            hideSuggestionPopup();
            return;
        }

        suggestionModel.clear();
        for (int i = 0; i < suggestions.length; i++) {
            suggestionModel.addElement(suggestions[i]);
        }

        if (suggestionModel.isEmpty()) {
            hideSuggestionPopup();
            return;
        }

        suggestionList.clearSelection();
        int visibleRows = Math.min(suggestionModel.getSize(), 6);
        int width = Math.max(txtKeyword.getWidth(), 220);
        int height = visibleRows * 26 + 4;
        suggestionPopup.setPopupSize(new Dimension(width, height));
        if (txtKeyword.isShowing()) {
            suggestionPopup.show(txtKeyword, 0, txtKeyword.getHeight());
            txtKeyword.requestFocusInWindow();
        }
    }

    private void acceptSelectedSuggestion() {
        String chosen = suggestionList.getSelectedValue();
        if (chosen == null) {
            return;
        }
        isUpdatingInput = true;
        try {
            txtKeyword.setText(chosen);
            txtKeyword.setCaretPosition(chosen.length());
        } finally {
            isUpdatingInput = false;
        }
        hideSuggestionPopup();
    }

    private void hideSuggestionPopup() {
        suggestionPopup.setVisible(false);
        suggestionModel.clear();
        suggestionList.clearSelection();
    }

    private void updateSearchInputComponent() {
        hideSuggestionPopup();
        String searchBy = String.valueOf(cmbSearchBy.getSelectedItem());
        CardLayout cardLayout = (CardLayout) searchInputPanel.getLayout();

        isUpdatingInput = true;
        try {
            txtKeyword.setText("");
            txtSearchDate.setText("");
        } finally {
            isUpdatingInput = false;
        }

        switch (searchBy) {
            case "Appointment ID":
                lblKeyword.setText("ID :");
                cardLayout.show(searchInputPanel, "TEXT");
                break;
            case "Customer Name":
                lblKeyword.setText("Name :");
                cardLayout.show(searchInputPanel, "TEXT");
                break;
            case "Service":
                lblKeyword.setText("Service :");
                String[] bookable = SalonService.getBookableServices();
                String[] serviceOptions = new String[bookable.length + 1];
                serviceOptions[0] = "All Services";
                System.arraycopy(bookable, 0, serviceOptions, 1, bookable.length);
                cmbSearchValue.setModel(new DefaultComboBoxModel<>(serviceOptions));
                cardLayout.show(searchInputPanel, "COMBO");
                break;
            case "Customer Type":
                lblKeyword.setText("Type :");
                cmbSearchValue.setModel(new DefaultComboBoxModel<>(new String[]{"All Types", "Normal", "VIP"}));
                cardLayout.show(searchInputPanel, "COMBO");
                break;
            case "Status":
                lblKeyword.setText("Status :");
                cmbSearchValue.setModel(new DefaultComboBoxModel<>(
                        new String[]{"All Statuses", "Booked", "Waiting", "In Progress", "Completed", "Cancelled"}));
                cardLayout.show(searchInputPanel, "COMBO");
                break;
            case "Appointment Date":
                lblKeyword.setText("Date :");
                cardLayout.show(searchInputPanel, "DATE");
                break;
            default:
                lblKeyword.setText("Keyword :");
                cardLayout.show(searchInputPanel, "TEXT");
                break;
        }
    }

    private void loadAllRecords() {
        populateFromAppointments(SalonService.getAllAppointments());
    }

    private String getFieldValue(Appointment appt, int columnIndex) {
        if (appt == null) {
            return "";
        }
        Customer cust = appt.getCustomer();
        return switch (columnIndex) {
            case 0 -> safeString(appt.getAppointmentId());
            case 1 -> cust != null ? safeString(cust.getCustomerName()) : "";
            case 2 -> safeString(appt.getService());
            case 3 -> safeString(appt.getDate());
            case 4 -> safeString(appt.getTime());
            case 5 -> cust != null ? safeString(cust.getCustomerType()) : "";
            default -> "";
        };
    }

    private String safeString(String value) {
        return value != null ? value : "";
    }

    private void populateFromAppointments(Appointment[] items) {
        DefaultTableModel model = (DefaultTableModel) resultTable.getModel();
        model.setRowCount(0);
        if (items == null) {
            currentDisplayedAppointments = new Appointment[0];
            return;
        }
        Appointment[] temp = new Appointment[items.length];
        int count = 0;
        for (int i = 0; i < items.length; i++) {
            Appointment appt = items[i];
            if (appt != null) {
                temp[count++] = appt;
                model.addRow(new Object[]{
                    getFieldValue(appt, 0),
                    getFieldValue(appt, 1),
                    getFieldValue(appt, 2),
                    getFieldValue(appt, 3),
                    getFieldValue(appt, 4),
                    getFieldValue(appt, 5)
                });
            }
        }
        currentDisplayedAppointments = new Appointment[count];
        System.arraycopy(temp, 0, currentDisplayedAppointments, 0, count);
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
        searchCardPanel = new javax.swing.JPanel();
        searchCardHeaderPanel = new javax.swing.JPanel();
        lblSearchCardTitle = new javax.swing.JLabel();
        lblSearchBy = new javax.swing.JLabel();
        cmbSearchBy = new javax.swing.JComboBox<>();
        lblKeyword = new javax.swing.JLabel();
        searchInputPanel = new javax.swing.JPanel();
        txtKeyword = new javax.swing.JTextField();
        cmbSearchValue = new javax.swing.JComboBox<>();
        searchDatePanel = new javax.swing.JPanel();
        txtSearchDate = new javax.swing.JTextField();
        lblSearchDateIcon = new javax.swing.JLabel();
        btnSearch = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        sortCardPanel = new javax.swing.JPanel();
        sortCardHeaderPanel = new javax.swing.JPanel();
        lblSortCardTitle = new javax.swing.JLabel();
        lblSortBy = new javax.swing.JLabel();
        cmbSortBy = new javax.swing.JComboBox<>();
        lblOrder = new javax.swing.JLabel();
        cmbOrder = new javax.swing.JComboBox<>();
        btnSort = new javax.swing.JButton();
        resultCardPanel = new javax.swing.JPanel();
        resultCardHeaderPanel = new javax.swing.JPanel();
        lblResultCardTitle = new javax.swing.JLabel();
        tableWrapperPanel = new javax.swing.JPanel();
        resultTableHeaderPanel = new javax.swing.JPanel();
        lblColId = new javax.swing.JLabel();
        lblColCustomerName = new javax.swing.JLabel();
        lblColService = new javax.swing.JLabel();
        lblColDate = new javax.swing.JLabel();
        lblColTime = new javax.swing.JLabel();
        lblColType = new javax.swing.JLabel();
        resultScrollPane = new javax.swing.JScrollPane();
        resultTable = new javax.swing.JTable();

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

        btnNavSearch.setBackground(new java.awt.Color(200, 83, 123));
        btnNavSearch.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavSearch.setForeground(new java.awt.Color(255, 255, 255));
        btnNavSearch.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/nav_search_white.png"))); // NOI18N
        btnNavSearch.setText("  Search & Sort");
        btnNavSearch.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 83, 123), 1, true));
        btnNavSearch.setContentAreaFilled(false);
        btnNavSearch.setFocusPainted(false);
        btnNavSearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavSearch.setOpaque(true);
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
        lblHeaderIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/header_search.png"))); // NOI18N

        lblPageTitle.setFont(new java.awt.Font("Segoe UI", 1, 25)); // NOI18N
        lblPageTitle.setForeground(new java.awt.Color(110, 22, 55));
        lblPageTitle.setText("Search & Sort");

        lblPageSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPageSubtitle.setForeground(new java.awt.Color(85, 85, 85));
        lblPageSubtitle.setText("Search, sort and view customer records");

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
                    .addComponent(lblPageSubtitle, javax.swing.GroupLayout.PREFERRED_SIZE, 290, javax.swing.GroupLayout.PREFERRED_SIZE))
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

        searchCardPanel.setBackground(new java.awt.Color(253, 242, 246));
        searchCardPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(242, 200, 216), 1, true));

        searchCardHeaderPanel.setBackground(new java.awt.Color(250, 214, 229));

        lblSearchCardTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblSearchCardTitle.setForeground(new java.awt.Color(43, 20, 29));
        lblSearchCardTitle.setText("Search");

        javax.swing.GroupLayout searchCardHeaderPanelLayout = new javax.swing.GroupLayout(searchCardHeaderPanel);
        searchCardHeaderPanel.setLayout(searchCardHeaderPanelLayout);
        searchCardHeaderPanelLayout.setHorizontalGroup(
            searchCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(searchCardHeaderPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblSearchCardTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        searchCardHeaderPanelLayout.setVerticalGroup(
            searchCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblSearchCardTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
        );

        lblSearchBy.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSearchBy.setForeground(new java.awt.Color(30, 30, 30));
        lblSearchBy.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblSearchBy.setText("Search By :");

        cmbSearchBy.setBackground(new java.awt.Color(255, 255, 255));
        cmbSearchBy.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbSearchBy.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Customer Name", "Appointment ID", "Service", "Customer Type", "Status", "Appointment Date" }));
        cmbSearchBy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbSearchByActionPerformed(evt);
            }
        });

        lblKeyword.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKeyword.setForeground(new java.awt.Color(30, 30, 30));
        lblKeyword.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblKeyword.setText("Keyword :");

        searchInputPanel.setOpaque(false);
        searchInputPanel.setLayout(new java.awt.CardLayout());

        txtKeyword.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtKeyword.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 184, 190), 1, true));
        searchInputPanel.add(txtKeyword, "TEXT");

        cmbSearchValue.setBackground(new java.awt.Color(255, 255, 255));
        cmbSearchValue.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        searchInputPanel.add(cmbSearchValue, "COMBO");

        searchDatePanel.setBackground(new java.awt.Color(255, 255, 255));
        searchDatePanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(200, 184, 190), 1, true));

        txtSearchDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtSearchDate.setBorder(null);

        lblSearchDateIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSearchDateIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/date_calendar.png"))); // NOI18N

        javax.swing.GroupLayout searchDatePanelLayout = new javax.swing.GroupLayout(searchDatePanel);
        searchDatePanel.setLayout(searchDatePanelLayout);
        searchDatePanelLayout.setHorizontalGroup(
            searchDatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(searchDatePanelLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(txtSearchDate)
                .addGap(4, 4, 4)
                .addComponent(lblSearchDateIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4))
        );
        searchDatePanelLayout.setVerticalGroup(
            searchDatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(txtSearchDate, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
            .addComponent(lblSearchDateIcon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        searchInputPanel.add(searchDatePanel, "DATE");

        btnSearch.setBackground(new java.awt.Color(250, 211, 227));
        btnSearch.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSearch.setForeground(new java.awt.Color(30, 30, 30));
        btnSearch.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_search.png"))); // NOI18N
        btnSearch.setText("  Search");
        btnSearch.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(231, 168, 194), 1, true));
        btnSearch.setContentAreaFilled(false);
        btnSearch.setFocusPainted(false);
        btnSearch.setOpaque(true);
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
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

        javax.swing.GroupLayout searchCardPanelLayout = new javax.swing.GroupLayout(searchCardPanel);
        searchCardPanel.setLayout(searchCardPanelLayout);
        searchCardPanelLayout.setHorizontalGroup(
            searchCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(searchCardHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(searchCardPanelLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lblSearchBy, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(cmbSearchBy, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblKeyword, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(searchInputPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );
        searchCardPanelLayout.setVerticalGroup(
            searchCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(searchCardPanelLayout.createSequentialGroup()
                .addComponent(searchCardHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(searchCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblSearchBy)
                    .addComponent(cmbSearchBy, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblKeyword)
                    .addComponent(searchInputPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        sortCardPanel.setBackground(new java.awt.Color(253, 242, 246));
        sortCardPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(242, 200, 216), 1, true));

        sortCardHeaderPanel.setBackground(new java.awt.Color(250, 214, 229));

        lblSortCardTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblSortCardTitle.setForeground(new java.awt.Color(43, 20, 29));
        lblSortCardTitle.setText("Sort");

        javax.swing.GroupLayout sortCardHeaderPanelLayout = new javax.swing.GroupLayout(sortCardHeaderPanel);
        sortCardHeaderPanel.setLayout(sortCardHeaderPanelLayout);
        sortCardHeaderPanelLayout.setHorizontalGroup(
            sortCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sortCardHeaderPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblSortCardTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        sortCardHeaderPanelLayout.setVerticalGroup(
            sortCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblSortCardTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
        );

        lblSortBy.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSortBy.setForeground(new java.awt.Color(30, 30, 30));
        lblSortBy.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblSortBy.setText("Sort By :");

        cmbSortBy.setBackground(new java.awt.Color(255, 255, 255));
        cmbSortBy.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbSortBy.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Appointment Date & Time", "Appointment ID", "Customer Name", "Customer Type" }));

        lblOrder.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblOrder.setForeground(new java.awt.Color(30, 30, 30));
        lblOrder.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblOrder.setText("Order :");

        cmbOrder.setBackground(new java.awt.Color(255, 255, 255));
        cmbOrder.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbOrder.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Ascending", "Descending" }));

        btnSort.setBackground(new java.awt.Color(250, 211, 227));
        btnSort.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSort.setForeground(new java.awt.Color(30, 30, 30));
        btnSort.setIcon(new javax.swing.ImageIcon(getClass().getResource("/interfaces/icons/btn_sort.png"))); // NOI18N
        btnSort.setText("  Sort");
        btnSort.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(231, 168, 194), 1, true));
        btnSort.setContentAreaFilled(false);
        btnSort.setFocusPainted(false);
        btnSort.setOpaque(true);
        btnSort.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSortActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout sortCardPanelLayout = new javax.swing.GroupLayout(sortCardPanel);
        sortCardPanel.setLayout(sortCardPanelLayout);
        sortCardPanelLayout.setHorizontalGroup(
            sortCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(sortCardHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(sortCardPanelLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblSortBy, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(cmbSortBy, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(lblOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(cmbOrder, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(22, 22, 22)
                .addComponent(btnSort, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );
        sortCardPanelLayout.setVerticalGroup(
            sortCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sortCardPanelLayout.createSequentialGroup()
                .addComponent(sortCardHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(sortCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblSortBy)
                    .addComponent(cmbSortBy, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblOrder)
                    .addComponent(cmbOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSort, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        resultCardPanel.setBackground(new java.awt.Color(255, 255, 255));
        resultCardPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(214, 207, 210), 1, true));

        resultCardHeaderPanel.setBackground(new java.awt.Color(250, 214, 229));

        lblResultCardTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblResultCardTitle.setForeground(new java.awt.Color(43, 20, 29));
        lblResultCardTitle.setText("Result");

        javax.swing.GroupLayout resultCardHeaderPanelLayout = new javax.swing.GroupLayout(resultCardHeaderPanel);
        resultCardHeaderPanel.setLayout(resultCardHeaderPanelLayout);
        resultCardHeaderPanelLayout.setHorizontalGroup(
            resultCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(resultCardHeaderPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblResultCardTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        resultCardHeaderPanelLayout.setVerticalGroup(
            resultCardHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblResultCardTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
        );

        tableWrapperPanel.setBackground(new java.awt.Color(255, 255, 255));
        tableWrapperPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(214, 207, 210), 1, true));

        resultTableHeaderPanel.setBackground(new java.awt.Color(248, 196, 218));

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

        javax.swing.GroupLayout resultTableHeaderPanelLayout = new javax.swing.GroupLayout(resultTableHeaderPanel);
        resultTableHeaderPanel.setLayout(resultTableHeaderPanelLayout);
        resultTableHeaderPanelLayout.setHorizontalGroup(
            resultTableHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(resultTableHeaderPanelLayout.createSequentialGroup()
                .addComponent(lblColId, javax.swing.GroupLayout.DEFAULT_SIZE, 72, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColCustomerName, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColService, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColDate, javax.swing.GroupLayout.DEFAULT_SIZE, 114, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColTime, javax.swing.GroupLayout.DEFAULT_SIZE, 108, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(lblColType, javax.swing.GroupLayout.DEFAULT_SIZE, 108, Short.MAX_VALUE))
        );
        resultTableHeaderPanelLayout.setVerticalGroup(
            resultTableHeaderPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblColId, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
            .addComponent(lblColCustomerName, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColService, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColDate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColTime, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblColType, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        resultScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        resultScrollPane.setBorder(null);

        resultTable.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        resultTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Customer Name", "Service", "Date", "Time", "Type"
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
        resultTable.setRowHeight(32);
        resultTable.setSelectionBackground(new java.awt.Color(252, 226, 237));
        resultTable.setSelectionForeground(new java.awt.Color(30, 30, 30));
        resultTable.setShowHorizontalLines(false);
        resultTable.setShowVerticalLines(false);
        resultScrollPane.setViewportView(resultTable);

        javax.swing.GroupLayout tableWrapperPanelLayout = new javax.swing.GroupLayout(tableWrapperPanel);
        tableWrapperPanel.setLayout(tableWrapperPanelLayout);
        tableWrapperPanelLayout.setHorizontalGroup(
            tableWrapperPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(resultTableHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(resultScrollPane)
        );
        tableWrapperPanelLayout.setVerticalGroup(
            tableWrapperPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tableWrapperPanelLayout.createSequentialGroup()
                .addComponent(resultTableHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(resultScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout resultCardPanelLayout = new javax.swing.GroupLayout(resultCardPanel);
        resultCardPanel.setLayout(resultCardPanelLayout);
        resultCardPanelLayout.setHorizontalGroup(
            resultCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(resultCardHeaderPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(resultCardPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(tableWrapperPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        resultCardPanelLayout.setVerticalGroup(
            resultCardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(resultCardPanelLayout.createSequentialGroup()
                .addComponent(resultCardHeaderPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(searchCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sortCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(resultCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(24, 24, 24))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addComponent(headerBannerPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(searchCardPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(sortCardPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(resultCardPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18))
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
        hideSuggestionPopup();
        loadAllRecords();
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

    private void cmbSearchByActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSearchByActionPerformed
        updateSearchInputComponent();
        loadAllRecords();
    }//GEN-LAST:event_cmbSearchByActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        hideSuggestionPopup();
        String searchBy = String.valueOf(cmbSearchBy.getSelectedItem());
        String query;

        switch (searchBy) {
            case "Appointment ID":
            case "Customer Name":
                query = txtKeyword.getText().trim();
                if (query.isEmpty()) {
                    loadAllRecords();
                    return;
                }
                break;
            case "Service":
            case "Customer Type":
            case "Status":
                query = cmbSearchValue.getSelectedItem() != null
                        ? String.valueOf(cmbSearchValue.getSelectedItem()).trim()
                        : "";
                if (query.isEmpty() || "All Services".equals(query)
                        || "All Types".equals(query) || "All Statuses".equals(query)) {
                    loadAllRecords();
                    return;
                }
                break;
            case "Appointment Date":
                String rawDate = txtSearchDate.getText().trim();
                if (rawDate.isEmpty()) {
                    loadAllRecords();
                    return;
                }
                LocalDate parsedDate = DateTimePickerUtil.parseDateOrNull(rawDate);
                if (parsedDate == null) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Invalid Date. Please select a valid date in yyyy-MM-dd format.",
                            "Invalid Date",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }
                query = parsedDate.format(DateTimePickerUtil.DATE_FORMATTER);
                break;
            default:
                query = txtKeyword.getText().trim();
                if (query.isEmpty()) {
                    loadAllRecords();
                    return;
                }
                break;
        }

        Appointment[] matches = SalonService.searchByField(searchBy, query);
        populateFromAppointments(matches);

        if (matches.length == 0) {
            JOptionPane.showMessageDialog(this, "No records found.", "Search", JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        hideSuggestionPopup();
        isUpdatingInput = true;
        try {
            txtKeyword.setText("");
            txtSearchDate.setText("");
            if (cmbSearchValue.getItemCount() > 0) {
                cmbSearchValue.setSelectedIndex(0);
            }
        } finally {
            isUpdatingInput = false;
        }
        loadAllRecords();
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnSortActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSortActionPerformed
        String activeSearchBy = String.valueOf(cmbSearchBy.getSelectedItem());
        boolean hasActiveFilter = resolveCurrentSearchQuery(activeSearchBy) != null;
        Appointment[] source = currentDisplayedAppointments;
        if ((source == null || source.length == 0) && !hasActiveFilter) {
            source = SalonService.getAllAppointments();
        }
        if (source == null || source.length == 0) {
            JOptionPane.showMessageDialog(this, "No records available to sort.", "Sort", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String sortBy = String.valueOf(cmbSortBy.getSelectedItem());
        boolean ascending = !"Descending".equals(String.valueOf(cmbOrder.getSelectedItem()));
        Appointment[] sorted = SalonService.sortAppointments(source, sortBy, ascending);
        populateFromAppointments(sorted);
    }//GEN-LAST:event_btnSortActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new searchAndSort().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnNavAppointments;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavHistory;
    private javax.swing.JButton btnNavQueue;
    private javax.swing.JButton btnNavSearch;
    private javax.swing.JButton btnNavVip;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnSort;
    private javax.swing.JComboBox<String> cmbOrder;
    private javax.swing.JComboBox<String> cmbSearchBy;
    private javax.swing.JComboBox<String> cmbSearchValue;
    private javax.swing.JComboBox<String> cmbSortBy;
    private javax.swing.JPanel headerBannerPanel;
    private javax.swing.JLabel lblBannerGraphic;
    private javax.swing.JLabel lblBrandLine1;
    private javax.swing.JLabel lblBrandLine2;
    private javax.swing.JLabel lblColCustomerName;
    private javax.swing.JLabel lblColDate;
    private javax.swing.JLabel lblColId;
    private javax.swing.JLabel lblColService;
    private javax.swing.JLabel lblColTime;
    private javax.swing.JLabel lblColType;
    private javax.swing.JLabel lblHeaderIcon;
    private javax.swing.JLabel lblKeyword;
    private javax.swing.JLabel lblOrder;
    private javax.swing.JLabel lblPageSubtitle;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JLabel lblResultCardTitle;
    private javax.swing.JLabel lblSearchBy;
    private javax.swing.JLabel lblSearchCardTitle;
    private javax.swing.JLabel lblSearchDateIcon;
    private javax.swing.JLabel lblSortBy;
    private javax.swing.JLabel lblSortCardTitle;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel resultCardHeaderPanel;
    private javax.swing.JPanel resultCardPanel;
    private javax.swing.JScrollPane resultScrollPane;
    private javax.swing.JTable resultTable;
    private javax.swing.JPanel resultTableHeaderPanel;
    private javax.swing.JPanel searchCardHeaderPanel;
    private javax.swing.JPanel searchCardPanel;
    private javax.swing.JPanel searchDatePanel;
    private javax.swing.JPanel searchInputPanel;
    private javax.swing.JSeparator sidebarDivider;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JPanel sortCardHeaderPanel;
    private javax.swing.JPanel sortCardPanel;
    private javax.swing.JPanel tableWrapperPanel;
    private javax.swing.JTextField txtKeyword;
    private javax.swing.JTextField txtSearchDate;
    // End of variables declaration//GEN-END:variables
}
