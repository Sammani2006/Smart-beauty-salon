package storage;

import datastructures.CustomLinkedList;
import datastructures.CustomPriorityQueue;
import datastructures.CustomStack;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import model.Appointment;
import model.CancellationRecord;
import model.Customer;
import service.SalonService;

/**
 * Handles portable permanent text-file persistence for appointments,
 * VIP/Normal waiting queues, in-progress state, and LIFO cancellation stack
 * using FileReader, FileWriter, BufferedReader, and BufferedWriter.
 */
public class FileManager {

    public static final String DEFAULT_DATA_FOLDER = "data";
    public static final String APPOINTMENTS_FILE_NAME = "appointments.txt";
    public static final String WAITING_QUEUE_FILE_NAME = "waiting_queue.txt";
    public static final String CANCELLATION_STACK_FILE_NAME = "cancellation_stack.txt";

    private static final String KIND_VIP = "VIP";
    private static final String KIND_NORMAL = "NORMAL";
    private static final String KIND_IN_PROGRESS = "IN_PROGRESS";
    private static final String KIND_VIP_STREAK = "VIP_STREAK";

    private final File dataDir;
    private final File appointmentsFile;
    private final File waitingQueueFile;
    private final File cancellationStackFile;
    private boolean corruptedDetectedOnLoad = false;

    /**
     * Outcome object describing storage load/save status and user-facing warnings/errors.
     */
    public static final class StorageResult {

        private final boolean success;
        private final String message;
        private final String warningMessage;
        private final Appointment loadedInProgress;

        private StorageResult(boolean success, String message, String warningMessage, Appointment loadedInProgress) {
            this.success = success;
            this.message = message;
            this.warningMessage = warningMessage;
            this.loadedInProgress = loadedInProgress;
        }

        public static StorageResult ok(String message, String warningMessage, Appointment loadedInProgress) {
            return new StorageResult(true, message, warningMessage, loadedInProgress);
        }

        public static StorageResult fail(String message) {
            return new StorageResult(false, message, "", null);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public String getWarningMessage() {
            return warningMessage;
        }

        public boolean hasWarnings() {
            return warningMessage != null && !warningMessage.trim().isEmpty();
        }

        public Appointment getLoadedInProgress() {
            return loadedInProgress;
        }
    }

    /**
     * Creates a FileManager using the portable folder resolved from
     * system property {@code salon.data.dir} or relative {@code data} directory.
     */
    public FileManager() {
        this(System.getProperty("salon.data.dir", DEFAULT_DATA_FOLDER));
    }

    /**
     * Creates a FileManager rooted at the specified folder path.
     *
     * @param dataFolderPath directory path where .txt storage files reside
     */
    public FileManager(String dataFolderPath) {
        String resolvedPath = (dataFolderPath == null || dataFolderPath.trim().isEmpty())
                ? DEFAULT_DATA_FOLDER
                : dataFolderPath.trim();
        this.dataDir = new File(resolvedPath);
        this.appointmentsFile = new File(dataDir, APPOINTMENTS_FILE_NAME);
        this.waitingQueueFile = new File(dataDir, WAITING_QUEUE_FILE_NAME);
        this.cancellationStackFile = new File(dataDir, CANCELLATION_STACK_FILE_NAME);
    }

    public File getDataDir() {
        return dataDir;
    }

    public File getAppointmentsFile() {
        return appointmentsFile;
    }

    public File getWaitingQueueFile() {
        return waitingQueueFile;
    }

    public File getCancellationStackFile() {
        return cancellationStackFile;
    }

    /**
     * Creates the data folder and missing storage text files if they do not exist.
     */
    public void ensureDataFilesExist() throws IOException {
        if (!dataDir.exists() && !dataDir.mkdirs() && !dataDir.exists()) {
            throw new IOException("Could not create data directory: " + dataDir.getPath());
        }
        createFileIfMissing(appointmentsFile);
        createFileIfMissing(waitingQueueFile);
        createFileIfMissing(cancellationStackFile);
    }

    private void createFileIfMissing(File file) throws IOException {
        if (!file.exists()) {
            file.createNewFile();
        }
    }

    /**
     * Loads appointments, VIP/Normal waiting queues, In Progress reference,
     * and LIFO cancellation stack from text files into the shared custom data structures.
     */
    public StorageResult loadAll(CustomLinkedList appointments, CustomPriorityQueue queue, CustomStack cancelStack) {
        StringBuilder warnings = new StringBuilder();
        corruptedDetectedOnLoad = false;

        try {
            ensureDataFilesExist();
        } catch (IOException ex) {
            return StorageResult.fail("Unable to initialize data storage folder/files: " + ex.getMessage());
        }

        appointments.clear();
        queue.clear();
        cancelStack.clear();

        // 1. Load appointments into CustomLinkedList
        boolean apptCorrupted = loadAppointments(appointments, warnings);
        // 2. Load VIP/Normal queues & In Progress appointment referencing shared Appointment instances
        Appointment loadedInProgress = loadWaitingQueue(appointments, queue, warnings);
        boolean queueCorrupted = queueCorruptedFlag;
        // 3. Load LIFO cancellation stack referencing cancelled appointments
        boolean stackCorrupted = loadCancellationStack(appointments, cancelStack, warnings);

        corruptedDetectedOnLoad = apptCorrupted || queueCorrupted || stackCorrupted;
        if (corruptedDetectedOnLoad) {
            backupCorruptedFilesIfNeeded(apptCorrupted, queueCorrupted, stackCorrupted);
        }

        return StorageResult.ok("Loaded saved salon records.", warnings.toString().trim(), loadedInProgress);
    }

    private boolean queueCorruptedFlag = false;

    private boolean loadAppointments(CustomLinkedList appointments, StringBuilder warnings) {
        boolean foundInvalid = false;
        if (!appointmentsFile.exists() || appointmentsFile.length() == 0) {
            return false;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(appointmentsFile, StandardCharsets.UTF_8))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] fields = parseEscapedLine(line, 10);
                if (fields == null) {
                    foundInvalid = true;
                    appendWarning(warnings, "appointments.txt line " + lineNum + " has an invalid format and was skipped.");
                    continue;
                }

                String apptId = fields[0].trim();
                String custId = fields[1].trim();
                String custName = fields[2].trim();
                String contact = fields[3].trim();
                String rawType = fields[4].trim();
                String service = fields[5].trim();
                String priceStr = fields[6].trim();
                String date = fields[7].trim();
                String time = fields[8].trim();
                String status = fields[9].trim();

                if (apptId.isEmpty() || custName.isEmpty() || service.isEmpty()
                        || date.isEmpty() || time.isEmpty() || status.isEmpty()) {
                    foundInvalid = true;
                    appendWarning(warnings, "appointments.txt line " + lineNum + " is missing required fields and was skipped.");
                    continue;
                }

                double price;
                try {
                    price = priceStr.isEmpty() ? SalonService.getServicePrice(service) : Double.parseDouble(priceStr);
                    if (price < 0.0 || Double.isNaN(price) || Double.isInfinite(price)) {
                        throw new NumberFormatException("Negative or invalid price");
                    }
                } catch (NumberFormatException ex) {
                    foundInvalid = true;
                    appendWarning(warnings, "appointments.txt line " + lineNum + " has an invalid price and was skipped.");
                    continue;
                }

                String custType = "VIP".equalsIgnoreCase(rawType) ? "VIP" : "Normal";
                if (custId.isEmpty()) {
                    custId = apptId;
                }
                Customer customer = new Customer(custId, custName, contact, custType);
                Appointment appt = new Appointment(apptId, customer, service, date, time, status, price);
                if (!appointments.add(appt)) {
                    foundInvalid = true;
                    appendWarning(warnings, "Duplicate or invalid Appointment ID '" + apptId + "' on line " + lineNum + " was skipped.");
                }
            }
        } catch (IOException ex) {
            foundInvalid = true;
            appendWarning(warnings, "Error reading appointments.txt: " + ex.getMessage());
        }
        return foundInvalid;
    }

    private Appointment loadWaitingQueue(CustomLinkedList appointments, CustomPriorityQueue queue, StringBuilder warnings) {
        queueCorruptedFlag = false;
        Appointment inProgress = null;

        if (waitingQueueFile.exists() && waitingQueueFile.length() > 0) {
            try (BufferedReader reader = new BufferedReader(new FileReader(waitingQueueFile, StandardCharsets.UTF_8))) {
                String line;
                int lineNum = 0;
                while ((line = reader.readLine()) != null) {
                    lineNum++;
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] fields = parseEscapedLine(line, 2);
                    if (fields == null) {
                        queueCorruptedFlag = true;
                        appendWarning(warnings, "waiting_queue.txt line " + lineNum + " has an invalid format and was skipped.");
                        continue;
                    }
                    String kind = fields[0].trim();
                    String apptId = fields[1].trim();
                    if (KIND_VIP_STREAK.equalsIgnoreCase(kind)) {
                        try {
                            int streak = Integer.parseInt(apptId);
                            if (streak < 0) {
                                throw new NumberFormatException("Negative streak");
                            }
                            queue.setConsecutiveVipServed(streak);
                        } catch (NumberFormatException ex) {
                            queueCorruptedFlag = true;
                            appendWarning(warnings, "waiting_queue.txt line " + lineNum + " has an invalid VIP streak value and was skipped.");
                        }
                        continue;
                    }
                    Appointment ref = appointments.search(apptId);
                    if (ref == null) {
                        queueCorruptedFlag = true;
                        appendWarning(warnings, "waiting_queue.txt line " + lineNum + " references missing appointment '" + apptId + "'.");
                        continue;
                    }

                    if (KIND_IN_PROGRESS.equalsIgnoreCase(kind)) {
                        if (!SalonService.STATUS_IN_PROGRESS.equalsIgnoreCase(trimToEmpty(ref.getStatus()))) {
                            queueCorruptedFlag = true;
                            appendWarning(warnings, "waiting_queue.txt line " + lineNum + " marks '" + apptId + "' In Progress, but its status is '" + ref.getStatus() + "'.");
                            continue;
                        }
                        if (inProgress == null) {
                            inProgress = ref;
                        }
                    } else if (KIND_VIP.equalsIgnoreCase(kind) || KIND_NORMAL.equalsIgnoreCase(kind)) {
                        if (!SalonService.STATUS_WAITING.equalsIgnoreCase(trimToEmpty(ref.getStatus()))) {
                            queueCorruptedFlag = true;
                            appendWarning(warnings, "waiting_queue.txt line " + lineNum + " skipped '" + apptId + "' because its status is '" + ref.getStatus() + "' (not Waiting).");
                            continue;
                        }
                        if (queue.contains(apptId)) {
                            queueCorruptedFlag = true;
                            appendWarning(warnings, "Duplicate waiting queue entry '" + apptId + "' on line " + lineNum + " was skipped.");
                            continue;
                        }
                        queue.enqueue(ref);
                    } else {
                        queueCorruptedFlag = true;
                        appendWarning(warnings, "waiting_queue.txt line " + lineNum + " has unknown queue type '" + kind + "'.");
                    }
                }
            } catch (IOException ex) {
                queueCorruptedFlag = true;
                appendWarning(warnings, "Error reading waiting_queue.txt: " + ex.getMessage());
            }
        }

        // Consistency check against appointments marked In Progress or Waiting in appointments.txt
        Appointment[] all = appointments.getAll();
        for (int i = 0; i < all.length; i++) {
            Appointment appt = all[i];
            if (appt == null) {
                continue;
            }
            if (SalonService.STATUS_IN_PROGRESS.equalsIgnoreCase(trimToEmpty(appt.getStatus()))) {
                if (inProgress == null) {
                    inProgress = appt;
                }
            } else if (SalonService.STATUS_WAITING.equalsIgnoreCase(trimToEmpty(appt.getStatus()))) {
                if (!queue.contains(appt.getAppointmentId())) {
                    queue.enqueue(appt);
                    queueCorruptedFlag = true;
                    appendWarning(warnings, "Appointment '" + appt.getAppointmentId() + "' had Waiting status without a waiting_queue.txt entry and was restored to the queue.");
                }
            }
        }
        return inProgress;
    }

    private boolean loadCancellationStack(CustomLinkedList appointments, CustomStack cancelStack, StringBuilder warnings) {
        boolean foundInvalid = false;
        if (!cancellationStackFile.exists() || cancellationStackFile.length() == 0) {
            return false;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(cancellationStackFile, StandardCharsets.UTF_8))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] fields = parseEscapedLine(line, 2);
                if (fields == null) {
                    foundInvalid = true;
                    appendWarning(warnings, "cancellation_stack.txt line " + lineNum + " has an invalid format and was skipped.");
                    continue;
                }
                String apptId = fields[0].trim();
                String previousStatus = fields[1].trim();
                if (apptId.isEmpty() || previousStatus.isEmpty()) {
                    foundInvalid = true;
                    appendWarning(warnings, "cancellation_stack.txt line " + lineNum + " is missing required fields and was skipped.");
                    continue;
                }
                Appointment appt = appointments.search(apptId);
                if (appt == null) {
                    foundInvalid = true;
                    appendWarning(warnings, "cancellation_stack.txt line " + lineNum + " references missing appointment '" + apptId + "'.");
                    continue;
                }
                if (!SalonService.STATUS_CANCELLED.equalsIgnoreCase(trimToEmpty(appt.getStatus()))) {
                    foundInvalid = true;
                    appendWarning(warnings, "cancellation_stack.txt line " + lineNum + " skipped '" + apptId + "' because its status is '" + appt.getStatus() + "' (not Cancelled).");
                    continue;
                }
                Customer cust = appt.getCustomer();
                Customer copiedCustomer = cust != null
                        ? new Customer(cust.getCustomerId(), cust.getCustomerName(),
                                cust.getContactNumber(), cust.getCustomerType())
                        : null;
                Appointment snapshot = new Appointment(
                        appt.getAppointmentId(),
                        copiedCustomer,
                        appt.getService(),
                        appt.getDate(),
                        appt.getTime(),
                        previousStatus,
                        appt.getPrice()
                );
                if (!cancelStack.push(new CancellationRecord(appt.getAppointmentId(), previousStatus, snapshot))) {
                    foundInvalid = true;
                    appendWarning(warnings, "Duplicate cancellation entry '" + apptId + "' on line " + lineNum + " was skipped.");
                }
            }
        } catch (IOException ex) {
            foundInvalid = true;
            appendWarning(warnings, "Error reading cancellation_stack.txt: " + ex.getMessage());
        }
        return foundInvalid;
    }

    /**
     * Safely saves appointments, waiting queues, in-progress appointment, and cancellation stack
     * using temporary files and safe replacement so existing files are not corrupted on failure.
     */
    public StorageResult saveAll(
            CustomLinkedList appointments,
            CustomPriorityQueue queue,
            CustomStack cancelStack,
            Appointment inProgressAppointment) {

        File tmpAppts = new File(dataDir, APPOINTMENTS_FILE_NAME + ".tmp");
        File tmpQueue = new File(dataDir, WAITING_QUEUE_FILE_NAME + ".tmp");
        File tmpStack = new File(dataDir, CANCELLATION_STACK_FILE_NAME + ".tmp");

        try {
            ensureDataFilesExist();

            if (corruptedDetectedOnLoad) {
                backupCorruptedFilesIfNeeded(true, true, true);
                corruptedDetectedOnLoad = false;
            }

            writeAppointmentsToFile(tmpAppts, appointments);
            writeWaitingQueueToFile(tmpQueue, queue, inProgressAppointment);
            writeCancellationStackToFile(tmpStack, cancelStack);

            replaceFileSafely(tmpAppts, appointmentsFile);
            replaceFileSafely(tmpQueue, waitingQueueFile);
            replaceFileSafely(tmpStack, cancellationStackFile);

            return StorageResult.ok("All records saved successfully.", "", inProgressAppointment);
        } catch (IOException ex) {
            return StorageResult.fail("Failed to save data safely: " + ex.getMessage());
        } finally {
            deleteQuietly(tmpAppts);
            deleteQuietly(tmpQueue);
            deleteQuietly(tmpStack);
        }
    }

    private void writeAppointmentsToFile(File target, CustomLinkedList appointments) throws IOException {
        Appointment[] all = appointments != null ? appointments.getAll() : new Appointment[0];
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(target, StandardCharsets.UTF_8))) {
            for (int i = 0; i < all.length; i++) {
                Appointment appt = all[i];
                if (appt == null) {
                    continue;
                }
                Customer cust = appt.getCustomer();
                String custId = cust != null ? trimToEmpty(cust.getCustomerId()) : trimToEmpty(appt.getAppointmentId());
                String custName = cust != null ? trimToEmpty(cust.getCustomerName()) : "";
                String contact = cust != null ? trimToEmpty(cust.getContactNumber()) : "";
                String custType = cust != null ? trimToEmpty(cust.getCustomerType()) : "Normal";

                StringBuilder line = new StringBuilder();
                line.append(escapeField(appt.getAppointmentId())).append('|');
                line.append(escapeField(custId)).append('|');
                line.append(escapeField(custName)).append('|');
                line.append(escapeField(contact)).append('|');
                line.append(escapeField(custType)).append('|');
                line.append(escapeField(appt.getService())).append('|');
                line.append(escapeField(String.valueOf(appt.getPrice()))).append('|');
                line.append(escapeField(appt.getDate())).append('|');
                line.append(escapeField(appt.getTime())).append('|');
                line.append(escapeField(appt.getStatus()));
                writer.write(line.toString());
                writer.newLine();
            }
            writer.flush();
        }
    }

    private void writeWaitingQueueToFile(File target, CustomPriorityQueue queue, Appointment inProgress) throws IOException {
        Appointment[] vipItems = queue != null ? queue.getVipAll() : new Appointment[0];
        Appointment[] normalItems = queue != null ? queue.getNormalAll() : new Appointment[0];

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(target, StandardCharsets.UTF_8))) {
            for (int i = 0; i < vipItems.length; i++) {
                if (vipItems[i] != null) {
                    writer.write(KIND_VIP + "|" + escapeField(vipItems[i].getAppointmentId()));
                    writer.newLine();
                }
            }
            for (int i = 0; i < normalItems.length; i++) {
                if (normalItems[i] != null) {
                    writer.write(KIND_NORMAL + "|" + escapeField(normalItems[i].getAppointmentId()));
                    writer.newLine();
                }
            }
            if (inProgress != null && SalonService.STATUS_IN_PROGRESS.equalsIgnoreCase(trimToEmpty(inProgress.getStatus()))) {
                writer.write(KIND_IN_PROGRESS + "|" + escapeField(inProgress.getAppointmentId()));
                writer.newLine();
            }
            if (queue != null && queue.getConsecutiveVipServed() > 0) {
                writer.write(KIND_VIP_STREAK + "|" + queue.getConsecutiveVipServed());
                writer.newLine();
            }
            writer.flush();
        }
    }

    private void writeCancellationStackToFile(File target, CustomStack cancelStack) throws IOException {
        CancellationRecord[] records = cancelStack != null ? cancelStack.getAllBottomToTop() : new CancellationRecord[0];
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(target, StandardCharsets.UTF_8))) {
            for (int i = 0; i < records.length; i++) {
                CancellationRecord rec = records[i];
                if (rec != null) {
                    writer.write(escapeField(rec.getAppointmentId()) + "|" + escapeField(rec.getPreviousStatus()));
                    writer.newLine();
                }
            }
            writer.flush();
        }
    }

    private void replaceFileSafely(File tempFile, File targetFile) throws IOException {
        try {
            Files.move(tempFile.toPath(), targetFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(tempFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void backupCorruptedFilesIfNeeded(boolean appts, boolean queue, boolean stack) {
        if (appts) {
            copyBackupQuietly(appointmentsFile);
        }
        if (queue) {
            copyBackupQuietly(waitingQueueFile);
        }
        if (stack) {
            copyBackupQuietly(cancellationStackFile);
        }
    }

    private void copyBackupQuietly(File source) {
        if (source == null || !source.exists() || source.length() == 0) {
            return;
        }
        File backup = new File(source.getParentFile(), source.getName() + ".corrupted.bak");
        try {
            Files.copy(source.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
        }
    }

    private void deleteQuietly(File file) {
        if (file != null && file.exists()) {
            file.delete();
        }
    }

    private static void appendWarning(StringBuilder sb, String msg) {
        if (sb.length() > 0) {
            sb.append('\n');
        }
        sb.append(msg);
    }

    /**
     * Escapes backslashes, pipe delimiters, and line breaks for safe single-line storage.
     */
    private static String escapeField(String value) {
        String clean = value != null ? value : "";
        StringBuilder out = new StringBuilder(clean.length());
        for (int i = 0; i < clean.length(); i++) {
            char ch = clean.charAt(i);
            if (ch == '\\') {
                out.append("\\\\");
            } else if (ch == '|') {
                out.append("\\|");
            } else if (ch == '\n') {
                out.append("\\n");
            } else if (ch == '\r') {
                out.append("\\r");
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }

    /**
     * Parses an escaped pipe-delimited line into exactly {@code expectedCount} fields,
     * returning null if malformed.
     */
    private static String[] parseEscapedLine(String line, int expectedCount) {
        String[] fields = new String[expectedCount];
        StringBuilder current = new StringBuilder();
        int fieldIdx = 0;
        boolean escaping = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (escaping) {
                if (ch == 'n') {
                    current.append('\n');
                } else if (ch == 'r') {
                    current.append('\r');
                } else {
                    current.append(ch);
                }
                escaping = false;
            } else if (ch == '\\') {
                escaping = true;
            } else if (ch == '|') {
                if (fieldIdx >= expectedCount - 1) {
                    return null;
                }
                fields[fieldIdx++] = current.toString();
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        if (escaping || fieldIdx != expectedCount - 1) {
            return null;
        }
        fields[fieldIdx] = current.toString();
        return fields;
    }

    private static String trimToEmpty(String value) {
        return value != null ? value.trim() : "";
    }
}
