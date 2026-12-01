package service;

import algorithms.BinarySearch;
import algorithms.BubbleSort;
import algorithms.InsertionSort;
import algorithms.LinearSearch;
import datastructures.CustomLinkedList;
import datastructures.CustomPriorityQueue;
import datastructures.CustomStack;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import model.Appointment;
import model.CancellationRecord;
import model.Customer;
import storage.FileManager;
import storage.FileManager.StorageResult;

/**
 * Centralized backend service managing salon appointment and priority queue
 * operations using single shared data structures across all interfaces.
 */
public final class SalonService {

    public static final String STATUS_BOOKED = "Booked";
    public static final String STATUS_WAITING = "Waiting";
    public static final String STATUS_IN_PROGRESS = "In Progress";
    public static final String STATUS_COMPLETED = "Completed";
    public static final String STATUS_CANCELLED = "Cancelled";

    private static final String[] SERVICE_NAMES = {
        "Select Service",
        "Haircut & Styling",
        "Facial Treatment",
        "Manicure & Pedicure",
        "Hair Coloring",
        "Bridal Makeup",
        "Glow Spa Package",
        "Hair & Nails Package",
        "Bridal Package"
    };

    private static final double[] SERVICE_PRICES = {
        0.0,
        1500.0,
        3500.0,
        2500.0,
        4500.0,
        15000.0,
        6500.0,
        5500.0,
        25000.0
    };

    private static final CustomLinkedList SHARED_APPOINTMENTS = new CustomLinkedList();
    private static final CustomPriorityQueue SHARED_QUEUE = new CustomPriorityQueue();
    private static final CustomStack SHARED_CANCEL_STACK = new CustomStack();
    private static FileManager fileManager = new FileManager();
    private static boolean storageLoaded = false;
    private static String pendingStartupWarning = "";
    private static Appointment currentInProgressAppointment = null;
    private static int highestIssuedNumber = 0;
    private static Runnable[] changeListeners = new Runnable[0];

    static {
        initializeStorage();
    }

    /**
     * Loads saved appointments, priority queues, In Progress reference, and cancellation stack
     * once when the application starts.
     */
    public static synchronized void initializeStorage() {
        if (storageLoaded) {
            return;
        }
        StorageResult loadRes = fileManager.loadAll(SHARED_APPOINTMENTS, SHARED_QUEUE, SHARED_CANCEL_STACK);
        currentInProgressAppointment = loadRes.getLoadedInProgress();
        highestIssuedNumber = 0;
        Appointment[] loaded = SHARED_APPOINTMENTS.getAll();
        for (int i = 0; i < loaded.length; i++) {
            if (loaded[i] != null) {
                recordIssuedNumber(loaded[i].getAppointmentId());
            }
        }
        if (currentInProgressAppointment == null) {
            currentInProgressAppointment = getCurrentInProgressAppointment();
        }
        if (!loadRes.isSuccess()) {
            pendingStartupWarning = loadRes.getMessage();
        } else if (loadRes.hasWarnings()) {
            pendingStartupWarning = loadRes.getWarningMessage();
        } else {
            pendingStartupWarning = "";
        }
        storageLoaded = true;
        notifyAppointmentDataChanged();
    }

    /**
     * Configures storage directory and reloads all shared data structures (used by restart/persistence tests).
     */
    public static synchronized void reloadFromStorage(String dataFolderPath) {
        fileManager = new FileManager(dataFolderPath);
        storageLoaded = false;
        SHARED_APPOINTMENTS.clear();
        SHARED_QUEUE.clear();
        SHARED_CANCEL_STACK.clear();
        currentInProgressAppointment = null;
        highestIssuedNumber = 0;
        pendingStartupWarning = "";
        initializeStorage();
    }

    /**
     * Returns and clears any startup data-load warning message to show cleanly to the user once.
     */
    public static synchronized String consumeStartupWarning() {
        String warning = pendingStartupWarning != null ? pendingStartupWarning.trim() : "";
        pendingStartupWarning = "";
        return warning;
    }

    /**
     * Saves all current appointment, queue, In Progress, and cancellation stack data to disk.
     */
    public static synchronized StorageResult saveAllData() {
        return fileManager.saveAll(
                SHARED_APPOINTMENTS,
                SHARED_QUEUE,
                SHARED_CANCEL_STACK,
                getCurrentInProgressAppointment()
        );
    }

    /**
     * Returns the FileManager used for portable text-file storage.
     */
    public static FileManager getFileManager() {
        return fileManager;
    }

    /**
     * Registers a listener notified when appointment records are added, updated,
     * cancelled, or restored.
     */
    public static synchronized void addAppointmentChangeListener(Runnable listener) {
        if (listener == null) {
            return;
        }
        for (int i = 0; i < changeListeners.length; i++) {
            if (changeListeners[i] == listener) {
                return;
            }
        }
        Runnable[] next = new Runnable[changeListeners.length + 1];
        System.arraycopy(changeListeners, 0, next, 0, changeListeners.length);
        next[changeListeners.length] = listener;
        changeListeners = next;
    }

    /**
     * Unregisters an appointment change listener.
     */
    public static synchronized void removeAppointmentChangeListener(Runnable listener) {
        if (listener == null || changeListeners.length == 0) {
            return;
        }
        int foundIdx = -1;
        for (int i = 0; i < changeListeners.length; i++) {
            if (changeListeners[i] == listener) {
                foundIdx = i;
                break;
            }
        }
        if (foundIdx < 0) {
            return;
        }
        Runnable[] next = new Runnable[changeListeners.length - 1];
        if (foundIdx > 0) {
            System.arraycopy(changeListeners, 0, next, 0, foundIdx);
        }
        if (foundIdx < changeListeners.length - 1) {
            System.arraycopy(changeListeners, foundIdx + 1, next, foundIdx, changeListeners.length - foundIdx - 1);
        }
        changeListeners = next;
    }

    private static void notifyAppointmentDataChanged() {
        Runnable[] snapshot;
        synchronized (SalonService.class) {
            snapshot = new Runnable[changeListeners.length];
            System.arraycopy(changeListeners, 0, snapshot, 0, changeListeners.length);
        }
        for (int i = 0; i < snapshot.length; i++) {
            if (snapshot[i] != null) {
                snapshot[i].run();
            }
        }
    }

    /**
     * Represents the outcome of a service operation for UI presentation.
     */
    public static final class ServiceResult {

        private final boolean success;
        private final String message;
        private final Appointment appointment;

        private ServiceResult(boolean success, String message, Appointment appointment) {
            this.success = success;
            this.message = message;
            this.appointment = appointment;
        }

        public static ServiceResult ok(String message, Appointment appointment) {
            return new ServiceResult(true, message, appointment);
        }

        public static ServiceResult fail(String message) {
            return new ServiceResult(false, message, null);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public Appointment getAppointment() {
            return appointment;
        }
    }

    private SalonService() {
    }

    /**
     * Returns all service and package options including the placeholder item.
     */
    public static String[] getServiceOptions() {
        String[] copy = new String[SERVICE_NAMES.length];
        System.arraycopy(SERVICE_NAMES, 0, copy, 0, SERVICE_NAMES.length);
        return copy;
    }

    /**
     * Returns bookable service and package names (excluding placeholder).
     */
    public static String[] getBookableServices() {
        String[] copy = new String[SERVICE_NAMES.length - 1];
        System.arraycopy(SERVICE_NAMES, 1, copy, 0, copy.length);
        return copy;
    }

    /**
     * Returns the configured price for a given service or package, or 0.0 if unselected/unknown.
     */
    public static double getServicePrice(String serviceName) {
        String clean = trimToEmpty(serviceName);
        for (int i = 0; i < SERVICE_NAMES.length; i++) {
            if (SERVICE_NAMES[i].equalsIgnoreCase(clean)) {
                return SERVICE_PRICES[i];
            }
        }
        return 0.0;
    }

    /**
     * Formats a monetary price value cleanly for UI and table display.
     */
    public static String formatPrice(double price) {
        if (price <= 0.0) {
            return "";
        }
        return String.format(Locale.ENGLISH, "Rs. %.2f", price);
    }

    /**
     * Returns the formatted display price for a service or package name.
     */
    public static String getFormattedServicePrice(String serviceName) {
        return formatPrice(getServicePrice(serviceName));
    }

    /**
     * Returns the formatted price stored on an Appointment object (falling back to catalog price).
     */
    public static String getAppointmentDisplayPrice(Appointment appt) {
        if (appt == null) {
            return "";
        }
        if (appt.getPrice() > 0.0) {
            return formatPrice(appt.getPrice());
        }
        return getFormattedServicePrice(appt.getService());
    }

    /**
     * Returns the single shared CustomLinkedList instance.
     *
     * @return shared CustomLinkedList of appointments
     */
    public static CustomLinkedList getSharedList() {
        return SHARED_APPOINTMENTS;
    }

    /**
     * Returns the single shared CustomPriorityQueue instance.
     *
     * @return shared CustomPriorityQueue holding VIP and Normal queues
     */
    public static CustomPriorityQueue getSharedQueue() {
        return SHARED_QUEUE;
    }

    /**
     * Returns the single shared CustomStack instance storing cancellation history (LIFO).
     *
     * @return shared CustomStack of CancellationRecord entries
     */
    public static CustomStack getSharedCancelStack() {
        return SHARED_CANCEL_STACK;
    }

    /**
     * Returns the number of cancellation records currently stored in the shared stack.
     */
    public static int getCancelStackSize() {
        return SHARED_CANCEL_STACK.size();
    }

    /**
     * Retrieves the most recently cancelled appointment record using stack peek(),
     * without removing it from the stack.
     */
    public static synchronized CancellationRecord peekLastCancellation() {
        return SHARED_CANCEL_STACK.peek();
    }

    /**
     * Returns the appointment currently in progress, or null if none is being served.
     */
    public static synchronized Appointment getCurrentInProgressAppointment() {
        if (currentInProgressAppointment != null
                && STATUS_IN_PROGRESS.equalsIgnoreCase(currentInProgressAppointment.getStatus())) {
            return currentInProgressAppointment;
        }
        Appointment[] all = SHARED_APPOINTMENTS.getAll();
        for (int i = 0; i < all.length; i++) {
            Appointment appt = all[i];
            if (appt != null && STATUS_IN_PROGRESS.equalsIgnoreCase(appt.getStatus())) {
                currentInProgressAppointment = appt;
                return appt;
            }
        }
        currentInProgressAppointment = null;
        return null;
    }

    /**
     * Generates the next unique appointment ID in the form A001, A002, A003...
     *
     * @return unique appointment ID
     */
    public static synchronized String generateNextAppointmentId() {
        int nextNum = highestIssuedNumber + 1;
        Appointment[] all = SHARED_APPOINTMENTS.getAll();
        for (int i = 0; i < all.length; i++) {
            Appointment appt = all[i];
            if (appt != null) {
                int parsed = parseIdNumber(appt.getAppointmentId());
                if (parsed >= nextNum) {
                    nextNum = parsed + 1;
                }
            }
        }
        String candidate = String.format("A%03d", nextNum);
        while (SHARED_APPOINTMENTS.search(candidate) != null) {
            nextNum++;
            candidate = String.format("A%03d", nextNum);
        }
        return candidate;
    }

    /**
     * Validates a customer contact number (10 to 15 digits, optional leading '+').
     *
     * @param contactNumber phone string to validate
     * @return true if valid
     */
    public static boolean isValidContactNumber(String contactNumber) {
        if (contactNumber == null) {
            return false;
        }
        String trimmed = contactNumber.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        int digitCount = 0;
        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (Character.isDigit(ch)) {
                digitCount++;
            } else if (ch == '+' && i == 0) {
                // Leading country-code '+' is allowed
            } else if (ch != ' ' && ch != '-' && ch != '(' && ch != ')') {
                return false;
            }
        }
        return digitCount >= 10 && digitCount <= 15;
    }

    /**
     * Returns true when status represents a completed or cancelled history record.
     */
    public static boolean isHistoryStatus(String status) {
        return STATUS_COMPLETED.equalsIgnoreCase(status)
                || STATUS_CANCELLED.equalsIgnoreCase(status);
    }

    /**
     * Returns true when the appointment is active (not Completed and not Cancelled).
     */
    public static boolean isActiveStatus(String status) {
        return !isHistoryStatus(status);
    }

    /**
     * Returns true when the given date/time is strictly in the past, allowing a brief
     * 2-minute window for appointments defaulted to the current system time.
     */
    public static boolean isPastDateTime(LocalDate date, LocalTime time) {
        if (date == null || time == null) {
            return true;
        }
        LocalDate today = LocalDate.now();
        if (date.isBefore(today)) {
            return true;
        }
        if (date.isEqual(today)) {
            LocalTime cutoff = LocalTime.now().truncatedTo(ChronoUnit.MINUTES).minusMinutes(2);
            return time.truncatedTo(ChronoUnit.MINUTES).isBefore(cutoff);
        }
        return false;
    }

    /**
     * Adds a new appointment with an automatically generated unique ID.
     */
    public static synchronized ServiceResult addAppointment(
            String customerName,
            String contactNumber,
            String service,
            String dateStr,
            String timeStr,
            String customerType) {
        return addAppointment(
                generateNextAppointmentId(),
                customerName,
                contactNumber,
                service,
                dateStr,
                timeStr,
                customerType
        );
    }

    /**
     * Validates and adds a new appointment with default status "Booked".
     */
    public static synchronized ServiceResult addAppointment(
            String appointmentId,
            String customerName,
            String contactNumber,
            String service,
            String dateStr,
            String timeStr,
            String customerType) {

        String cleanId = trimToEmpty(appointmentId);
        String cleanName = trimToEmpty(customerName);
        String cleanContact = trimToEmpty(contactNumber);
        String cleanService = trimToEmpty(service);
        String cleanDate = trimToEmpty(dateStr);
        String cleanTime = trimToEmpty(timeStr);
        String cleanType = trimToEmpty(customerType);

        if (cleanId.isEmpty() || cleanName.isEmpty() || cleanContact.isEmpty()
                || cleanDate.isEmpty() || cleanTime.isEmpty()) {
            return ServiceResult.fail("Please enter Appointment ID, Customer Name, Contact Number, Date, and Time.");
        }
        if (cleanService.isEmpty() || "Select Service".equalsIgnoreCase(cleanService)) {
            return ServiceResult.fail("Please select a valid Service.");
        }
        if (cleanType.isEmpty()) {
            cleanType = "Normal";
        }
        if (!isValidContactNumber(cleanContact)) {
            return ServiceResult.fail("Please enter a valid Contact Number (10 to 15 digits).");
        }

        LocalDate parsedDate = DateTimePickerUtil.parseDateOrNull(cleanDate);
        if (parsedDate == null) {
            return ServiceResult.fail("Please enter a valid Date in yyyy-MM-dd format (e.g. "
                    + DateTimePickerUtil.getCurrentDateString() + ").");
        }
        LocalTime parsedTime = DateTimePickerUtil.parseTimeOrNull(cleanTime);
        if (parsedTime == null) {
            return ServiceResult.fail("Please enter a valid Time in hh:mm AM/PM format (e.g. 10:30 AM).");
        }
        if (isPastDateTime(parsedDate, parsedTime)) {
            return ServiceResult.fail("Appointment date and time cannot be in the past.");
        }
        if (SHARED_APPOINTMENTS.search(cleanId) != null) {
            return ServiceResult.fail("Appointment ID " + cleanId + " already exists.");
        }

        Customer customer = new Customer(cleanId, cleanName, cleanContact, cleanType);
        double price = getServicePrice(cleanService);
        Appointment appointment = new Appointment(
                cleanId,
                customer,
                cleanService,
                parsedDate.format(DateTimePickerUtil.DATE_FORMATTER),
                DateTimePickerUtil.formatTimeConsistently(parsedTime),
                STATUS_BOOKED,
                price
        );
        int prevHighest = highestIssuedNumber;
        if (!SHARED_APPOINTMENTS.add(appointment)) {
            return ServiceResult.fail("Could not add appointment " + cleanId + ".");
        }
        recordIssuedNumber(cleanId);
        StorageResult saveRes = saveAllData();
        if (!saveRes.isSuccess()) {
            SHARED_APPOINTMENTS.delete(cleanId);
            highestIssuedNumber = prevHighest;
            return ServiceResult.fail("Appointment could not be saved: " + saveRes.getMessage());
        }
        notifyAppointmentDataChanged();
        return ServiceResult.ok("Appointment " + cleanId + " booked successfully.", appointment);
    }

    /**
     * Updates an existing appointment while preserving its original appointment ID.
     */
    public static synchronized ServiceResult updateAppointment(
            String originalAppointmentId,
            String customerName,
            String contactNumber,
            String service,
            String dateStr,
            String timeStr,
            String customerType) {

        String cleanOriginalId = trimToEmpty(originalAppointmentId);
        if (cleanOriginalId.isEmpty()) {
            return ServiceResult.fail("Please select an appointment to update.");
        }
        Appointment existing = SHARED_APPOINTMENTS.search(cleanOriginalId);
        if (existing == null) {
            return ServiceResult.fail("Appointment " + cleanOriginalId + " was not found.");
        }

        String cleanName = trimToEmpty(customerName);
        String cleanContact = trimToEmpty(contactNumber);
        String cleanService = trimToEmpty(service);
        String cleanDate = trimToEmpty(dateStr);
        String cleanTime = trimToEmpty(timeStr);
        String cleanType = trimToEmpty(customerType);

        if (cleanName.isEmpty() || cleanContact.isEmpty()
                || cleanDate.isEmpty() || cleanTime.isEmpty()) {
            return ServiceResult.fail("Please enter Customer Name, Contact Number, Date, and Time.");
        }
        if (cleanService.isEmpty() || "Select Service".equalsIgnoreCase(cleanService)) {
            return ServiceResult.fail("Please select a valid Service.");
        }
        if (cleanType.isEmpty()) {
            cleanType = "Normal";
        }
        if (!isValidContactNumber(cleanContact)) {
            return ServiceResult.fail("Please enter a valid Contact Number (10 to 15 digits).");
        }

        LocalDate parsedDate = DateTimePickerUtil.parseDateOrNull(cleanDate);
        if (parsedDate == null) {
            return ServiceResult.fail("Please enter a valid Date in yyyy-MM-dd format.");
        }
        LocalTime parsedTime = DateTimePickerUtil.parseTimeOrNull(cleanTime);
        if (parsedTime == null) {
            return ServiceResult.fail("Please enter a valid Time in hh:mm AM/PM format.");
        }

        String formattedDate = parsedDate.format(DateTimePickerUtil.DATE_FORMATTER);
        String formattedTime = DateTimePickerUtil.formatTimeConsistently(parsedTime);
        boolean scheduleChanged = !formattedDate.equals(existing.getDate())
                || !formattedTime.equals(existing.getTime());
        if ((scheduleChanged || parsedDate.isBefore(LocalDate.now()))
                && isPastDateTime(parsedDate, parsedTime)) {
            return ServiceResult.fail("Appointment date and time cannot be in the past.");
        }

        String customerId = existing.getCustomer() != null
                ? existing.getCustomer().getCustomerId()
                : cleanOriginalId;
        String currentStatus = existing.getStatus() != null && !existing.getStatus().trim().isEmpty()
                ? existing.getStatus()
                : STATUS_BOOKED;

        String prevType = existing.getCustomer() != null
                ? trimToEmpty(existing.getCustomer().getCustomerType())
                : "Normal";
        Appointment backupExisting = copyAppointmentSnapshot(existing, currentStatus);
        Customer updatedCustomer = new Customer(customerId, cleanName, cleanContact, cleanType);
        double updatedPrice = getServicePrice(cleanService);
        Appointment updatedAppointment = new Appointment(
                existing.getAppointmentId(),
                updatedCustomer,
                cleanService,
                formattedDate,
                formattedTime,
                currentStatus,
                updatedPrice
        );
        SHARED_APPOINTMENTS.update(existing.getAppointmentId(), updatedAppointment);
        boolean reQueued = false;
        if (SHARED_QUEUE.contains(existing.getAppointmentId()) && !prevType.equalsIgnoreCase(cleanType)) {
            SHARED_QUEUE.remove(existing.getAppointmentId());
            SHARED_QUEUE.enqueue(existing);
            reQueued = true;
        }
        StorageResult saveRes = saveAllData();
        if (!saveRes.isSuccess()) {
            SHARED_APPOINTMENTS.update(existing.getAppointmentId(), backupExisting);
            if (reQueued) {
                SHARED_QUEUE.remove(existing.getAppointmentId());
                SHARED_QUEUE.enqueue(existing);
            }
            return ServiceResult.fail("Updated appointment could not be saved: " + saveRes.getMessage());
        }
        notifyAppointmentDataChanged();
        return ServiceResult.ok("Appointment " + existing.getAppointmentId() + " updated successfully.", updatedAppointment);
    }

    /**
     * Marks an appointment as Cancelled without removing it from the linked list,
     * pushes a snapshot onto the shared cancellation stack, removes it from the waiting queue,
     * and keeps it visible in Appointment History.
     */
    /**
     * Returns true only when an appointment is eligible for cancellation (Booked or Waiting).
     */
    public static boolean canCancelStatus(String status) {
        if (status == null) {
            return false;
        }
        String clean = status.trim();
        return STATUS_BOOKED.equalsIgnoreCase(clean)
                || STATUS_WAITING.equalsIgnoreCase(clean);
    }

    /**
     * Returns a clear user-facing explanation when an appointment cannot be cancelled.
     */
    public static String getCancellationRestrictionMessage(Appointment appointment) {
        if (appointment == null) {
            return "Appointment not found.";
        }
        String id = appointment.getAppointmentId();
        String status = appointment.getStatus() != null ? appointment.getStatus().trim() : "";
        if (STATUS_COMPLETED.equalsIgnoreCase(status)) {
            return "Completed appointment " + id + " cannot be cancelled.";
        }
        if (STATUS_IN_PROGRESS.equalsIgnoreCase(status)) {
            return "In Progress appointment " + id + " cannot be cancelled.";
        }
        if (STATUS_CANCELLED.equalsIgnoreCase(status)) {
            return "Appointment " + id + " is already cancelled.";
        }
        return "Only Booked or Waiting appointments can be cancelled. Current status of "
                + id + " is " + (status.isEmpty() ? "Unknown" : status) + ".";
    }

    /**
     * Cancels a Normal or VIP appointment if it is currently Booked or Waiting,
     * removes it from the waiting queue if needed, pushes a snapshot onto the
     * shared LIFO cancellation stack, and persists changes atomically.
     */
    public static synchronized ServiceResult cancelAppointment(String appointmentId) {
        Appointment existing = findById(appointmentId);
        if (existing == null) {
            return ServiceResult.fail("Appointment not found.");
        }
        if (!canCancelStatus(existing.getStatus())) {
            return ServiceResult.fail(getCancellationRestrictionMessage(existing));
        }

        Appointment backupExisting = copyAppointmentSnapshot(existing, existing.getStatus());
        boolean wasInQueue = SHARED_QUEUE.contains(existing.getAppointmentId());
        Appointment prevInProgress = currentInProgressAppointment;
        boolean pushedToStack = recordCancellationSnapshot(existing);

        SHARED_QUEUE.remove(existing.getAppointmentId());
        if (currentInProgressAppointment != null
                && existing.getAppointmentId().equals(currentInProgressAppointment.getAppointmentId())) {
            currentInProgressAppointment = null;
        }
        Appointment cancelled = new Appointment(
                existing.getAppointmentId(),
                existing.getCustomer(),
                existing.getService(),
                existing.getDate(),
                existing.getTime(),
                STATUS_CANCELLED,
                existing.getPrice()
        );
        SHARED_APPOINTMENTS.update(existing.getAppointmentId(), cancelled);

        StorageResult saveRes = saveAllData();
        if (!saveRes.isSuccess()) {
            SHARED_APPOINTMENTS.update(existing.getAppointmentId(), backupExisting);
            if (pushedToStack) {
                SHARED_CANCEL_STACK.pop();
            }
            if (wasInQueue) {
                SHARED_QUEUE.enqueue(existing);
            }
            currentInProgressAppointment = prevInProgress;
            return ServiceResult.fail("Cancellation could not be saved: " + saveRes.getMessage());
        }
        notifyAppointmentDataChanged();
        return ServiceResult.ok("Appointment " + existing.getAppointmentId() + " cancelled successfully.", cancelled);
    }

    /**
     * Restores the most recently cancelled appointment from the shared LIFO stack back to Booked
     * without adding it to the waiting queue. Pops from the stack only after successful restoration.
     */
    public static synchronized ServiceResult undoLastCancellation() {
        CancellationRecord topRecord = SHARED_CANCEL_STACK.peek();
        if (topRecord == null) {
            return ServiceResult.fail("No cancelled appointments are available to undo.");
        }

        String targetId = trimToEmpty(topRecord.getAppointmentId());
        Appointment snapshot = topRecord.getAppointmentSnapshot();
        Appointment current = findById(targetId);
        if (current == null || snapshot == null) {
            return ServiceResult.fail("Appointment " + targetId + " cannot be restored.");
        }
        if (!STATUS_CANCELLED.equalsIgnoreCase(trimToEmpty(current.getStatus()))) {
            return ServiceResult.fail("Appointment " + targetId + " is not cancelled and cannot be restored.");
        }

        LocalDate parsedDate = DateTimePickerUtil.parseDateOrNull(snapshot.getDate());
        if (parsedDate == null || parsedDate.isBefore(LocalDate.now())) {
            return ServiceResult.fail(
                    "Cannot restore appointment " + targetId + " because its appointment date ("
                            + trimToEmpty(snapshot.getDate()) + ") is in the past."
            );
        }

        Appointment backupCurrent = copyAppointmentSnapshot(current, current.getStatus());
        Customer origCust = snapshot.getCustomer();
        Customer restoredCustomer = origCust != null
                ? new Customer(
                        origCust.getCustomerId(),
                        origCust.getCustomerName(),
                        origCust.getContactNumber(),
                        origCust.getCustomerType())
                : new Customer(targetId, "", "", "Normal");
        double restoredPrice = snapshot.getPrice() > 0.0
                ? snapshot.getPrice()
                : getServicePrice(snapshot.getService());

        Appointment restored = new Appointment(
                targetId,
                restoredCustomer,
                snapshot.getService(),
                snapshot.getDate(),
                snapshot.getTime(),
                STATUS_BOOKED,
                restoredPrice
        );
        if (!SHARED_APPOINTMENTS.update(targetId, restored)) {
            return ServiceResult.fail("Could not restore appointment " + targetId + ".");
        }

        CancellationRecord popped = SHARED_CANCEL_STACK.pop();
        StorageResult saveRes = saveAllData();
        if (!saveRes.isSuccess()) {
            SHARED_APPOINTMENTS.update(targetId, backupCurrent);
            SHARED_CANCEL_STACK.push(popped);
            return ServiceResult.fail("Undo cancellation could not be saved: " + saveRes.getMessage());
        }

        notifyAppointmentDataChanged();
        return ServiceResult.ok(
                "Restored appointment " + targetId + " (" + getCustomerDisplayName(restored)
                        + ") to Booked status. Please check in manually when the customer arrives.",
                restored
        );
    }

    private static Appointment copyAppointmentSnapshot(Appointment existing, String statusOverride) {
        if (existing == null) {
            return null;
        }
        Customer cust = existing.getCustomer();
        Customer copiedCustomer = cust != null
                ? new Customer(cust.getCustomerId(), cust.getCustomerName(),
                        cust.getContactNumber(), cust.getCustomerType())
                : null;
        return new Appointment(
                existing.getAppointmentId(),
                copiedCustomer,
                existing.getService(),
                existing.getDate(),
                existing.getTime(),
                statusOverride,
                existing.getPrice()
        );
    }

    private static boolean recordCancellationSnapshot(Appointment existing) {
        if (existing == null) {
            return false;
        }
        String previousStatus = trimToEmpty(existing.getStatus());
        if (previousStatus.isEmpty()) {
            previousStatus = STATUS_BOOKED;
        }
        Appointment snapshot = copyAppointmentSnapshot(existing, previousStatus);
        return SHARED_CANCEL_STACK.push(new CancellationRecord(existing.getAppointmentId(), previousStatus, snapshot));
    }

    /**
     * Returns true only when an appointment is currently In Progress and eligible for completion.
     */
    public static boolean canCompleteStatus(String status) {
        return status != null && STATUS_IN_PROGRESS.equalsIgnoreCase(status.trim());
    }

    /**
     * Returns a clear user-facing explanation when an appointment cannot be completed.
     */
    public static String getCompletionRestrictionMessage(Appointment appointment) {
        if (appointment == null) {
            return "Appointment not found.";
        }
        String id = appointment.getAppointmentId();
        String status = appointment.getStatus() != null ? appointment.getStatus().trim() : "";
        if (STATUS_BOOKED.equalsIgnoreCase(status)) {
            return "Booked appointment " + id + " must be checked in and called via Call Next Customer before completion.";
        }
        if (STATUS_WAITING.equalsIgnoreCase(status)) {
            return "Waiting appointment " + id + " cannot be completed directly. Please serve it first using Call Next Customer.";
        }
        if (STATUS_COMPLETED.equalsIgnoreCase(status)) {
            return "Appointment " + id + " is already completed.";
        }
        if (STATUS_CANCELLED.equalsIgnoreCase(status)) {
            return "Cancelled appointment " + id + " cannot be marked as completed.";
        }
        return "Only In Progress appointments can be completed. Current status of "
                + id + " is " + (status.isEmpty() ? "Unknown" : status) + ".";
    }

    /**
     * Enforces workflow-valid manual status transitions:
     * - Completed is allowed only from In Progress.
     * - Cancelled is allowed only from Booked or Waiting.
     * - Transition to In Progress is allowed only via Call Next Customer (serveNextCustomer).
     */
    public static synchronized ServiceResult updateStatus(String appointmentId, String newStatus) {
        Appointment existing = findById(appointmentId);
        if (existing == null) {
            return ServiceResult.fail("Appointment not found.");
        }
        String targetStatus = trimToEmpty(newStatus);
        if (STATUS_COMPLETED.equalsIgnoreCase(targetStatus)) {
            return completeAppointment(existing.getAppointmentId());
        }
        if (STATUS_CANCELLED.equalsIgnoreCase(targetStatus)) {
            return cancelAppointment(existing.getAppointmentId());
        }
        if (STATUS_IN_PROGRESS.equalsIgnoreCase(targetStatus)) {
            return ServiceResult.fail(
                    "Only Call Next Customer can transition a Waiting appointment to In Progress using the priority queue."
            );
        }
        if (STATUS_WAITING.equalsIgnoreCase(targetStatus)) {
            return ServiceResult.fail(
                    "Manual status change to Waiting is not allowed. Please check in today's Booked appointment."
            );
        }
        if (STATUS_BOOKED.equalsIgnoreCase(targetStatus)) {
            return ServiceResult.fail(
                    "Manual status change to Booked is not allowed. Use Undo Last Cancellation or Clear Queue."
            );
        }
        return ServiceResult.fail("Unsupported status transition to '" + targetStatus + "'.");
    }

    private static ServiceResult updateStatusInternal(String appointmentId, String newStatus, boolean persistToFile) {
        Appointment existing = findById(appointmentId);
        if (existing == null) {
            return ServiceResult.fail("Appointment not found.");
        }
        if (STATUS_CANCELLED.equalsIgnoreCase(newStatus) && !canCancelStatus(existing.getStatus())) {
            return ServiceResult.fail(getCancellationRestrictionMessage(existing));
        }
        if (STATUS_COMPLETED.equalsIgnoreCase(newStatus) && !canCompleteStatus(existing.getStatus())) {
            return ServiceResult.fail(getCompletionRestrictionMessage(existing));
        }

        Appointment backupExisting = copyAppointmentSnapshot(existing, existing.getStatus());
        boolean wasInQueue = SHARED_QUEUE.contains(existing.getAppointmentId());
        Appointment prevInProgress = currentInProgressAppointment;
        boolean pushedToStack = false;

        if (STATUS_CANCELLED.equalsIgnoreCase(newStatus)) {
            if (!STATUS_CANCELLED.equalsIgnoreCase(existing.getStatus())) {
                pushedToStack = recordCancellationSnapshot(existing);
            }
            SHARED_QUEUE.remove(existing.getAppointmentId());
            if (currentInProgressAppointment != null
                    && existing.getAppointmentId().equals(currentInProgressAppointment.getAppointmentId())) {
                currentInProgressAppointment = null;
            }
        } else if (STATUS_COMPLETED.equalsIgnoreCase(newStatus)) {
            SHARED_QUEUE.remove(existing.getAppointmentId());
            if (currentInProgressAppointment != null
                    && existing.getAppointmentId().equals(currentInProgressAppointment.getAppointmentId())) {
                currentInProgressAppointment = null;
            }
        } else if (STATUS_IN_PROGRESS.equalsIgnoreCase(newStatus)) {
            SHARED_QUEUE.remove(existing.getAppointmentId());
            currentInProgressAppointment = existing;
        }
        Appointment updated = new Appointment(
                existing.getAppointmentId(),
                existing.getCustomer(),
                existing.getService(),
                existing.getDate(),
                existing.getTime(),
                newStatus,
                existing.getPrice()
        );
        SHARED_APPOINTMENTS.update(existing.getAppointmentId(), updated);

        if (persistToFile) {
            StorageResult saveRes = saveAllData();
            if (!saveRes.isSuccess()) {
                SHARED_APPOINTMENTS.update(existing.getAppointmentId(), backupExisting);
                if (pushedToStack) {
                    SHARED_CANCEL_STACK.pop();
                }
                if (wasInQueue) {
                    SHARED_QUEUE.enqueue(existing);
                }
                currentInProgressAppointment = prevInProgress;
                return ServiceResult.fail("Status change could not be saved: " + saveRes.getMessage());
            }
        }

        notifyAppointmentDataChanged();
        return ServiceResult.ok("Appointment " + existing.getAppointmentId() + " updated to " + newStatus + ".", updated);
    }

    /**
     * Checks in an existing booked appointment into the shared FIFO waiting queue.
     * Prevents duplicate check-ins as well as completed or cancelled records.
     */
    public static synchronized ServiceResult checkInAppointment(String appointmentId) {
        String cleanId = trimToEmpty(appointmentId);
        if (cleanId.isEmpty()) {
            return ServiceResult.fail("Please select a booked appointment to check in.");
        }
        Appointment existing = findById(cleanId);
        if (existing == null) {
            return ServiceResult.fail("Appointment " + cleanId + " was not found.");
        }
        String status = trimToEmpty(existing.getStatus());
        if (STATUS_COMPLETED.equalsIgnoreCase(status)) {
            return ServiceResult.fail("Completed appointments cannot join the waiting queue.");
        }
        if (STATUS_CANCELLED.equalsIgnoreCase(status)) {
            return ServiceResult.fail("Cancelled appointments cannot join the waiting queue.");
        }
        if (STATUS_IN_PROGRESS.equalsIgnoreCase(status)) {
            return ServiceResult.fail("Appointment " + existing.getAppointmentId() + " is already in progress.");
        }
        if (STATUS_WAITING.equalsIgnoreCase(status) || SHARED_QUEUE.contains(existing.getAppointmentId())) {
            return ServiceResult.fail("Appointment " + existing.getAppointmentId() + " is already in the waiting queue.");
        }
        if (!STATUS_BOOKED.equalsIgnoreCase(status)) {
            return ServiceResult.fail("Only Booked appointments can join the waiting queue.");
        }
        LocalDate apptDate = DateTimePickerUtil.parseDateOrNull(existing.getDate());
        if (apptDate == null || !LocalDate.now().equals(apptDate)) {
            return ServiceResult.fail(
                    "Only today's (" + DateTimePickerUtil.getCurrentDateString()
                            + ") Booked appointments can check in. Appointment "
                            + existing.getAppointmentId() + " is scheduled for " + trimToEmpty(existing.getDate()) + "."
            );
        }

        if (!SHARED_QUEUE.enqueue(existing)) {
            return ServiceResult.fail("Appointment " + existing.getAppointmentId() + " could not be added to the waiting queue.");
        }
        Appointment backupExisting = copyAppointmentSnapshot(existing, existing.getStatus());
        updateStatusInternal(existing.getAppointmentId(), STATUS_WAITING, false);

        StorageResult saveRes = saveAllData();
        if (!saveRes.isSuccess()) {
            SHARED_QUEUE.remove(existing.getAppointmentId());
            SHARED_APPOINTMENTS.update(existing.getAppointmentId(), backupExisting);
            notifyAppointmentDataChanged();
            return ServiceResult.fail("Customer check-in could not be saved: " + saveRes.getMessage());
        }

        notifyAppointmentDataChanged();
        boolean isVip = existing.getCustomer() != null
                && "VIP".equalsIgnoreCase(trimToEmpty(existing.getCustomer().getCustomerType()));
        String priorityNote = isVip ? " [VIP Priority]" : "";
        return ServiceResult.ok(
                "Checked in " + getCustomerDisplayName(existing) + " (" + existing.getAppointmentId() + ")"
                        + priorityNote + " to the waiting queue.",
                existing
        );
    }

    /**
     * Dequeues the next waiting customer (FIFO), marks it In Progress,
     * and prevents serving another while a service is already in progress.
     */
    public static synchronized ServiceResult serveNextCustomer() {
        Appointment inProgress = getCurrentInProgressAppointment();
        if (inProgress != null) {
            return ServiceResult.fail(
                    "A service is already in progress for " + getCustomerDisplayName(inProgress)
                            + " (" + inProgress.getAppointmentId() + "). Please complete it first."
            );
        }
        if (SHARED_QUEUE.isEmpty()) {
            return ServiceResult.fail("The waiting queue is empty.");
        }

        Appointment next = SHARED_QUEUE.dequeue();
        if (next == null) {
            return ServiceResult.fail("The waiting queue is empty.");
        }
        Appointment backupNext = copyAppointmentSnapshot(next, next.getStatus());
        updateStatusInternal(next.getAppointmentId(), STATUS_IN_PROGRESS, false);
        currentInProgressAppointment = findById(next.getAppointmentId());

        StorageResult saveRes = saveAllData();
        if (!saveRes.isSuccess()) {
            currentInProgressAppointment = null;
            SHARED_APPOINTMENTS.update(next.getAppointmentId(), backupNext);
            SHARED_QUEUE.enqueue(next);
            notifyAppointmentDataChanged();
            return ServiceResult.fail("Serve Next could not be saved: " + saveRes.getMessage());
        }

        notifyAppointmentDataChanged();
        return ServiceResult.ok(
                "Now serving " + getCustomerDisplayName(next) + " (" + next.getAppointmentId()
                        + ") - " + trimToEmpty(next.getService()) + ".",
                currentInProgressAppointment
        );
    }

    /**
     * Completes the appointment currently In Progress, clearing the current customer
     * details so it moves to Appointment History.
     */
    public static synchronized ServiceResult completeCurrentService() {
        Appointment active = getCurrentInProgressAppointment();
        if (active == null || !canCompleteStatus(active.getStatus())) {
            return ServiceResult.fail("No In Progress customer service is available to complete.");
        }
        ServiceResult statusRes = updateStatusInternal(active.getAppointmentId(), STATUS_COMPLETED, true);
        if (!statusRes.isSuccess()) {
            return statusRes;
        }
        return ServiceResult.ok(
                "Completed service for " + getCustomerDisplayName(active) + " (" + active.getAppointmentId() + ").",
                active
        );
    }

    /**
     * Completes the specified appointment only when its current status is In Progress.
     * Prevents completion of Booked, Waiting, Completed, and Cancelled appointments
     * for both Normal and VIP customers.
     */
    public static synchronized ServiceResult completeAppointment(String appointmentId) {
        String cleanId = trimToEmpty(appointmentId);
        if (cleanId.isEmpty()) {
            return completeCurrentService();
        }
        Appointment existing = findById(cleanId);
        if (existing == null) {
            return ServiceResult.fail("Appointment " + cleanId + " was not found.");
        }
        if (!canCompleteStatus(existing.getStatus())) {
            return ServiceResult.fail(getCompletionRestrictionMessage(existing));
        }
        ServiceResult statusRes = updateStatusInternal(existing.getAppointmentId(), STATUS_COMPLETED, true);
        if (!statusRes.isSuccess()) {
            return statusRes;
        }
        return ServiceResult.ok(
                "Completed service for " + getCustomerDisplayName(existing) + " (" + existing.getAppointmentId() + ").",
                existing
        );
    }

    /**
     * Removes a waiting appointment from the queue and marks it Cancelled
     * so it appears in Appointment History.
     */
    public static synchronized ServiceResult removeFromQueueAndCancel(String appointmentId) {
        String cleanId = trimToEmpty(appointmentId);
        if (cleanId.isEmpty()) {
            return ServiceResult.fail("Please select a waiting customer to remove.");
        }
        Appointment existing = findById(cleanId);
        if (existing == null) {
            return ServiceResult.fail("Appointment " + cleanId + " was not found.");
        }
        ServiceResult cancelRes = cancelAppointment(existing.getAppointmentId());
        if (!cancelRes.isSuccess()) {
            return cancelRes;
        }
        return ServiceResult.ok(
                "Appointment " + existing.getAppointmentId() + " removed from queue and cancelled.",
                existing
        );
    }

    /**
     * Clears all waiting appointments from the shared queue and restores waiting records to Booked.
     */
    public static synchronized void clearQueue() {
        Appointment[] prevVip = SHARED_QUEUE.getVipAll();
        Appointment[] prevNormal = SHARED_QUEUE.getNormalAll();
        int prevStreak = SHARED_QUEUE.getConsecutiveVipServed();
        while (!SHARED_QUEUE.isEmpty()) {
            Appointment appt = SHARED_QUEUE.dequeue();
            if (appt != null && STATUS_WAITING.equalsIgnoreCase(appt.getStatus())) {
                updateStatusInternal(appt.getAppointmentId(), STATUS_BOOKED, false);
            }
        }
        SHARED_QUEUE.setConsecutiveVipServed(0);
        StorageResult saveRes = saveAllData();
        if (!saveRes.isSuccess()) {
            for (int i = 0; i < prevVip.length; i++) {
                if (prevVip[i] != null) {
                    updateStatusInternal(prevVip[i].getAppointmentId(), STATUS_WAITING, false);
                    SHARED_QUEUE.enqueue(prevVip[i]);
                }
            }
            for (int i = 0; i < prevNormal.length; i++) {
                if (prevNormal[i] != null) {
                    updateStatusInternal(prevNormal[i].getAppointmentId(), STATUS_WAITING, false);
                    SHARED_QUEUE.enqueue(prevNormal[i]);
                }
            }
            SHARED_QUEUE.setConsecutiveVipServed(prevStreak);
        }
        notifyAppointmentDataChanged();
    }

    /**
     * Returns all waiting appointments in priority order (VIP FIFO first, then Normal FIFO).
     */
    public static Appointment[] getQueueAppointments() {
        return SHARED_QUEUE.getAll();
    }

    /**
     * Returns all waiting VIP appointments in FIFO order from the shared priority queue.
     */
    public static Appointment[] getVipQueueAppointments() {
        return SHARED_QUEUE.getVipAll();
    }

    /**
     * Returns all active VIP appointments (Booked, Waiting, or In Progress) from the shared linked list.
     */
    public static Appointment[] getActiveVipAppointments() {
        Appointment[] active = getActiveAppointments();
        Appointment[] temp = new Appointment[active.length];
        int count = 0;
        for (int i = 0; i < active.length; i++) {
            Appointment appt = active[i];
            if (appt != null && appt.getCustomer() != null
                    && "VIP".equalsIgnoreCase(trimToEmpty(appt.getCustomer().getCustomerType()))) {
                temp[count++] = appt;
            }
        }
        Appointment[] result = new Appointment[count];
        System.arraycopy(temp, 0, result, 0, count);
        return result;
    }

    /**
     * Returns the total number of customers waiting across VIP and Normal queues.
     */
    public static int getQueueSize() {
        return SHARED_QUEUE.size();
    }

    /**
     * Returns the number of waiting VIP customers in the shared priority queue.
     */
    public static int getVipQueueSize() {
        return SHARED_QUEUE.vipSize();
    }

    /**
     * Returns only today's appointments whose status is Booked, excluding past and future dates.
     */
    public static Appointment[] getTodayBookedAppointments() {
        LocalDate today = LocalDate.now();
        Appointment[] all = SHARED_APPOINTMENTS.getAll();
        Appointment[] temp = new Appointment[all.length];
        int count = 0;
        for (int i = 0; i < all.length; i++) {
            Appointment appt = all[i];
            if (appt != null && STATUS_BOOKED.equalsIgnoreCase(appt.getStatus())) {
                LocalDate apptDate = DateTimePickerUtil.parseDateOrNull(appt.getDate());
                if (apptDate != null && today.equals(apptDate)) {
                    temp[count++] = appt;
                }
            }
        }
        Appointment[] result = new Appointment[count];
        System.arraycopy(temp, 0, result, 0, count);
        return result;
    }

    /**
     * Returns today's Booked appointments whose customer type is VIP.
     */
    public static Appointment[] getTodayBookedVipAppointments() {
        Appointment[] todayBooked = getTodayBookedAppointments();
        Appointment[] temp = new Appointment[todayBooked.length];
        int count = 0;
        for (int i = 0; i < todayBooked.length; i++) {
            Appointment appt = todayBooked[i];
            if (appt != null && appt.getCustomer() != null
                    && "VIP".equalsIgnoreCase(trimToEmpty(appt.getCustomer().getCustomerType()))) {
                temp[count++] = appt;
            }
        }
        Appointment[] result = new Appointment[count];
        System.arraycopy(temp, 0, result, 0, count);
        return result;
    }

    private static String getCustomerDisplayName(Appointment appt) {
        if (appt == null || appt.getCustomer() == null) {
            return "Customer";
        }
        String name = trimToEmpty(appt.getCustomer().getCustomerName());
        return name.isEmpty() ? "Customer" : name;
    }

    /**
     * Searches an exact appointment ID in the shared linked list.
     */
    public static Appointment findById(String appointmentId) {
        return SHARED_APPOINTMENTS.search(appointmentId);
    }

    /**
     * Returns all appointment records stored in the shared linked list.
     */
    public static Appointment[] getAllAppointments() {
        return SHARED_APPOINTMENTS.getAll();
    }

    /**
     * Returns only active appointments (excludes Completed and Cancelled records).
     */
    public static Appointment[] getActiveAppointments() {
        Appointment[] all = SHARED_APPOINTMENTS.getAll();
        Appointment[] temp = new Appointment[all.length];
        int count = 0;
        for (int i = 0; i < all.length; i++) {
            Appointment appt = all[i];
            if (appt != null && isActiveStatus(appt.getStatus())) {
                temp[count++] = appt;
            }
        }
        Appointment[] result = new Appointment[count];
        System.arraycopy(temp, 0, result, 0, count);
        return result;
    }

    /**
     * Returns Completed and Cancelled appointments filtered by optional date range and service.
     */
    public static Appointment[] getHistoryAppointments(LocalDate fromDate, LocalDate toDate, String selectedService) {
        Appointment[] all = SHARED_APPOINTMENTS.getAll();
        Appointment[] temp = new Appointment[all.length];
        int count = 0;
        for (int i = 0; i < all.length; i++) {
            Appointment appt = all[i];
            if (appt == null || !isHistoryStatus(appt.getStatus())) {
                continue;
            }
            LocalDate recDate = DateTimePickerUtil.parseDateOrNull(appt.getDate());
            if (fromDate != null && (recDate == null || recDate.isBefore(fromDate))) {
                continue;
            }
            if (toDate != null && (recDate == null || recDate.isAfter(toDate))) {
                continue;
            }
            if (selectedService != null
                    && !"All Services".equals(selectedService)
                    && !selectedService.equals(appt.getService())) {
                continue;
            }
            temp[count++] = appt;
        }
        Appointment[] result = new Appointment[count];
        System.arraycopy(temp, 0, result, 0, count);
        return result;
    }

    /**
     * Linear search by Appointment ID or Customer Name (case-insensitive substring match).
     * Returns all appointments when keyword is blank.
     */
    public static Appointment[] searchAppointments(String keyword) {
        return LinearSearch.searchByIdOrCustomerName(SHARED_APPOINTMENTS, keyword);
    }

    /**
     * Returns unique matching Appointment ID suggestions using custom Linear Search.
     */
    public static String[] getAppointmentIdSuggestions(String query) {
        return LinearSearch.getAppointmentIdSuggestions(SHARED_APPOINTMENTS, query);
    }

    /**
     * Returns unique matching Customer Name suggestions using custom Linear Search.
     */
    public static String[] getCustomerNameSuggestions(String query) {
        return LinearSearch.getCustomerNameSuggestions(SHARED_APPOINTMENTS, query);
    }

    /**
     * Exact Appointment ID lookup using custom Binary Search on records sorted by ID.
     */
    public static Appointment[] binarySearchByAppointmentId(String appointmentId) {
        return BinarySearch.searchById(SHARED_APPOINTMENTS, appointmentId);
    }

    /**
     * Connects each search category to its custom searching algorithm:
     * Binary Search for exact Appointment ID, and Linear Search for other categories.
     */
    public static Appointment[] searchByField(String searchBy, String keyword) {
        String category = trimToEmpty(searchBy);
        String cleanKeyword = trimToEmpty(keyword);
        if (cleanKeyword.isEmpty()) {
            return SHARED_APPOINTMENTS.getAll();
        }
        if ("Appointment ID".equals(category)) {
            return BinarySearch.searchById(SHARED_APPOINTMENTS, cleanKeyword);
        }
        return LinearSearch.search(SHARED_APPOINTMENTS, category, cleanKeyword);
    }

    /**
     * Sorts a copy of the given Appointment array using the appropriate custom sorting algorithm:
     * Insertion Sort for Appointment ID and Appointment Date & Time;
     * Bubble Sort for Customer Name and Customer Type.
     * Never alters shared list or queue order.
     */
    public static Appointment[] sortAppointments(Appointment[] records, String sortBy, boolean ascending) {
        Appointment[] input = records != null ? records : SHARED_APPOINTMENTS.getAll();
        switch (trimToEmpty(sortBy)) {
            case "Appointment ID":
                return InsertionSort.sortByAppointmentId(input, ascending);
            case "Customer Name":
                return BubbleSort.sortByCustomerName(input, ascending);
            case "Appointment Date & Time":
                return InsertionSort.sortByAppointmentDateTime(input, ascending);
            case "Customer Type":
                return BubbleSort.sortByCustomerType(input, ascending);
            default:
                return InsertionSort.sortByAppointmentDateTime(input, ascending);
        }
    }

    private static int parseIdNumber(String id) {
        if (id == null) {
            return -1;
        }
        String trimmed = id.trim();
        if (trimmed.length() < 2 || (trimmed.charAt(0) != 'A' && trimmed.charAt(0) != 'a')) {
            return -1;
        }
        String digits = trimmed.substring(1);
        for (int i = 0; i < digits.length(); i++) {
            if (!Character.isDigit(digits.charAt(i))) {
                return -1;
            }
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private static void recordIssuedNumber(String id) {
        int num = parseIdNumber(id);
        if (num > highestIssuedNumber) {
            highestIssuedNumber = num;
        }
    }

    private static String trimToEmpty(String value) {
        return value != null ? value.trim() : "";
    }
}
