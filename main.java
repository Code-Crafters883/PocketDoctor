import java.util.*; // For Scanner, List, ArrayList, Map, etc.
import java.time.*; // For LocalDate, LocalTime, LocalDateTime
import java.time.format.DateTimeFormatter; // For formatting dates
import java.util.stream.Collectors; // For stream operations

/* ======= MAIN CLASS ======= */
class Main {
    // Formatter to read date input from user in MM-DD-YYYY format
    static final DateTimeFormatter INPUT_FORMATTER = DateTimeFormatter.ofPattern("MM-dd-yyyy");
    // Formatter to display date output in Month Day, Year Hour:Minute format
    static final DateTimeFormatter OUTPUT_FORMATTER = DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm");

    // Static list of all doctors for easy access across modules
    static List<Doctor> allDoctors;
    static AppointmentService globalAppointmentService; // Singleton service for the whole app

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in); // Scanner to read user input from console

        // Initialize doctors
        allDoctors = new ArrayList<>(List.of(
                new Doctor("Dr. Jinnah", "Cardiology"),
                new Doctor("Dr. Liaquat Ali Khan", "Neurology"),
                new Doctor("Dr. Hamza", "Cardiology"),
                new Doctor("Dr. Tan", "Neurology"),
                new Doctor("Dr. Mohima", "Neurology"),
                new Doctor("Dr. Batool", "Dermatology"),
                new Doctor("Dr. Loomian", "Orthopedics"),
                new Doctor("Dr. Lydallin", "Pediatrics"),
                new Doctor("Dr. Tai", "General Medicine"),
                new Doctor("Dr. Conk", "Cardiology"),
                new Doctor("Dr. Luffy", "Cardiology"),
                new Doctor("Dr. Wacker", "Neurology"),
                new Doctor("Dr. Brain", "Neurology"),
                new Doctor("Dr. Anjarwala", "Dermatology"),
                new Doctor("Dr. Zoro", "Orthopedics"),
                new Doctor("Dr. Uzamaki", "Pediatrics"),
                new Doctor("Dr. Lung", "General Medicine")
        ));

        // Create a global instance of AppointmentService
        globalAppointmentService = new AppointmentService();

        // Pre-fill some random booked slots for each doctor (simulate system appointments)
        Random rand = new Random(); // Random number generator
        for (Doctor d : allDoctors) {
            for (int i = 0; i < 5; i++) { // 5 random slots per doctor
                // Random date in November 2025
                LocalDate date = LocalDate.of(2025, 11, rand.nextInt(5) + 1);
                // Random time between 9:00 and 16:00
                LocalTime time = LocalTime.of(9 + rand.nextInt(8), 0);
                globalAppointmentService.forceBook(d, LocalDateTime.of(date, time)); // Book the slot in system
            }
        }

        // --- Mock Login System ---
        User currentUser = null;
        while (currentUser == null) {
            System.out.println("\n=== Login ===");
            System.out.println("1. Login as Patient");
            System.out.println("2. Login as Doctor");
            System.out.println("3. Login as Admin");
            System.out.println("4. Exit Application");
            System.out.print("Choose your role: ");
            int roleChoice = readInt(sc);

            switch (roleChoice) {
                case 1:
                    String patientName = ask(sc, "Enter your name (Patient): ");
                    currentUser = (Patient) UserFactory.create("patient", patientName);
                    break;
                case 2:
                    System.out.print("Enter your name (Doctor): ");
                    String doctorName = sc.nextLine();
                    // Find if doctor exists, otherwise mock login failed
                    currentUser = allDoctors.stream()
                            .filter(d -> d.name.equalsIgnoreCase(doctorName))
                            .findFirst()
                            .orElse(null);
                    if (currentUser == null) {
                        System.out.println("Doctor not found. Please try again or check the name.");
                    }
                    break;
                case 3:
                    // Simple admin login
                    String adminUser = ask(sc, "Admin Username: ");
                    String adminPass = ask(sc, "Admin Password: ");
                    if (adminUser.equals("admin") && adminPass.equals("admin123")) {
                        currentUser = new Admin("System Admin");
                    } else {
                        System.out.println("Invalid admin credentials.");
                    }
                    break;
                case 4:
                    System.out.println("Exiting application. Goodbye!");
                    sc.close();
                    return; // Exit main method
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }

        // --- Main Application Loop based on Role ---
        if (currentUser instanceof Patient) {
            runPatientModule(sc, (Patient) currentUser);
        } else if (currentUser instanceof Doctor) {
            runDoctorModule(sc, (Doctor) currentUser);
        } else if (currentUser instanceof Admin) {
            runAdminModule(sc, (Admin) currentUser);
        }

        sc.close(); // Close Scanner to avoid resource leak
    }

    /* ======= MODULES ======= */

    static void runPatientModule(Scanner sc, Patient patient) {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Patient Menu (" + patient.name + ") ===");
            System.out.println("1. View Doctors");
            System.out.println("2. Book Appointment");
            System.out.println("3. Cancel Appointment");
            System.out.println("4. View My Appointments");
            System.out.println("5. Logout");
            System.out.print("Choose: ");

            int ch = readInt(sc);

            switch (ch) {
                case 1 -> showDoctors(allDoctors);
                case 2 -> bookAppointment(sc, globalAppointmentService, allDoctors, patient);
                case 3 -> cancelAppointment(sc, globalAppointmentService, patient);
                case 4 -> listAppointments(globalAppointmentService, patient);
                case 5 -> running = false; // Logout
                default -> System.out.println("Invalid choice.");
            }
        }
        System.out.println("Logged out from Patient module.");
    }

    static void runDoctorModule(Scanner sc, Doctor doctor) {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Doctor Menu (" + doctor.name + ") ===");
            System.out.println("1. View My Appointments");
            System.out.println("2. View Patient Details for Appointment");
            System.out.println("3. Write Prescription (for an appointment)");
            System.out.println("4. Mark Appointment as Completed");
            System.out.println("5. Logout");
            System.out.print("Choose: ");

            int ch = readInt(sc);

            switch (ch) {
                case 1 -> viewDoctorAppointments(globalAppointmentService, doctor);
                case 2 -> viewPatientDetailsForDoctor(sc, globalAppointmentService, doctor);
                case 3 -> writePrescriptionForAppointment(sc, globalAppointmentService, doctor);
                case 4 -> markAppointmentCompleted(sc, globalAppointmentService, doctor);
                case 5 -> running = false; // Logout
                default -> System.out.println("Invalid choice.");
            }
        }
        System.out.println("Logged out from Doctor module.");
    }

    static void runAdminModule(Scanner sc, Admin admin) {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Admin Menu (" + admin.name + ") ===");
            System.out.println("1. View All Doctors");
            System.out.println("2. View All Patients");
            System.out.println("3. View All Appointments");
            System.out.println("4. Add New Doctor");
            System.out.println("5. Remove Doctor");
            System.out.println("6. Logout");
            System.out.print("Choose: ");

            int ch = readInt(sc);

            switch (ch) {
                case 1 -> adminViewAllDoctors(allDoctors);
                case 2 -> adminViewAllPatients(globalAppointmentService);
                case 3 -> adminViewAllAppointments(globalAppointmentService);
                case 4 -> adminAddNewDoctor(sc);
                case 5 -> adminRemoveDoctor(sc);
                case 6 -> running = false; // Logout
                default -> System.out.println("Invalid choice.");
            }
        }
        System.out.println("Logged out from Admin module.");
    }

    /* ======= UTILITY METHODS (UNCHANGED from original) ======= */
    static String ask(Scanner sc, String msg) {
        System.out.print(msg);
        return sc.nextLine();
    }

    static int readInt(Scanner sc) {
        while (!sc.hasNextInt()) {
            sc.next();
            System.out.print("Enter a number: ");
        }
        int v = sc.nextInt();
        sc.nextLine();
        return v;
    }

    static void showDoctors(List<Doctor> docs) {
        System.out.println("\nAvailable Doctors:");
        for (int i = 0; i < docs.size(); i++) {
            if (i < 9) System.out.println("0" + (i+1) + ". " + docs.get(i));
            else System.out.println((i+1) + ". " + docs.get(i));
        }
    }

    static void bookAppointment(Scanner sc, AppointmentService svc, List<Doctor> docs, Patient patient) {
        showDoctors(docs);
        System.out.print("Select doctor #: ");
        int idx = readInt(sc) - 1;

        if (idx < 0 || idx >= docs.size()) {
            System.out.println("Invalid doctor.");
            return;
        }

        Doctor doctor = docs.get(idx);
        String purpose = ask(sc, "Purpose of visit: ");

        LocalDate date;
        LocalTime time;

        while (true) {
            try {
                System.out.print("Enter date (MM-DD-YYYY): ");
                date = LocalDate.parse(sc.nextLine(), INPUT_FORMATTER);
                System.out.print("Enter time (HH:MM, 24h): ");
                time = LocalTime.parse(sc.nextLine());

                if (svc.isSlotBooked(doctor, LocalDateTime.of(date, time))) {
                    System.out.println("❌ Sorry, that slot is booked. Please choose another time/date.");
                } else break;
            } catch (Exception e) {
                System.out.println("Invalid input. Try again.");
            }
        }

        Appointment appt = svc.book(patient, doctor, LocalDateTime.of(date, time), purpose);

        System.out.println("\n✅ Appointment Confirmed!");
        System.out.println("-----------------------------------");
        System.out.println("Doctor: " + doctor.name + " (" + doctor.department + ")");
        System.out.println("Patient: " + patient.name);
        System.out.println("Date/Time: " + appt.when.format(OUTPUT_FORMATTER));
        System.out.println("Purpose: " + purpose);
        System.out.println("Appointment ID: " + appt.getId());
        System.out.println("-----------------------------------");
    }

    static void cancelAppointment(Scanner sc, AppointmentService svc, Patient patient) {
        List<Appointment> userAppts = getUserAppointments(svc, patient);
        if(userAppts.isEmpty()) {
            System.out.println("Sorry, you have no appointment to cancel.");
            return;
        }

        System.out.println("\n--- Your Appointments ---");
        printAppointments(userAppts);

        System.out.print("Enter appointment ID to cancel: ");
        long id = readInt(sc);

        boolean found = false;
        for (Appointment a : userAppts) {
            if(a.getId() == id) { found = true; break; }
        }
        if(!found) {
            System.out.println("Invalid appointment ID.");
            return;
        }

        svc.cancel(id);
        System.out.println("Appointment #" + id + " cancelled.");
    }

    static void listAppointments(AppointmentService svc, Patient patient) {
        List<Appointment> userAppts = getUserAppointments(svc, patient);
        if(userAppts.isEmpty()) {
            System.out.println("Sorry, you have no appointments to view.");
            return;
        }
        System.out.println("\n--- Your Appointments ---");
        printAppointments(userAppts);
    }

    static List<Appointment> getUserAppointments(AppointmentService svc, Patient patient) {
        List<Appointment> list = new ArrayList<>();
        for(Appointment a : svc.listAll()) {
            if(a.patient.name.equals(patient.name)) {
                list.add(a);
            }
        }
        list.sort(Comparator.comparing(a -> a.when));
        return list;
    }

    static void printAppointments(List<Appointment> appts) {
        final int ID_WIDTH = 6;
        final int DATETIME_WIDTH = 25;
        final int DEPT_WIDTH = 18;
        final int DOCTOR_WIDTH = 20;
        final int PATIENT_WIDTH = 30;
        final int PURPOSE_WIDTH = 30;
        final int STATUS_WIDTH = 12;

        System.out.printf("%-" + ID_WIDTH + "s %-" + DATETIME_WIDTH + "s %-" + DEPT_WIDTH + "s %-" + DOCTOR_WIDTH + "s %-" + PATIENT_WIDTH + "s %-" + PURPOSE_WIDTH + "s %-" + STATUS_WIDTH + "s%n",
                "ID", "Date/Time", "Department", "Doctor", "Patient", "Purpose", "Status");

        for (Appointment a : appts) {
            List<String> patientLines = splitToLines(a.patient.name, PATIENT_WIDTH);
            List<String> purposeLines = splitToLines(a.purpose, PURPOSE_WIDTH);

            int maxLines = Math.max(patientLines.size(), purposeLines.size());

            for (int i = 0; i < maxLines; i++) {
                String idStr = i == 0 ? String.valueOf(a.getId()) : "";
                String dateStr = i == 0 ? a.when.format(OUTPUT_FORMATTER) : "";
                String deptStr = i == 0 ? a.doctor.department : "";
                String doctorStr = i == 0 ? a.doctor.name : "";
                String patientStr = i < patientLines.size() ? patientLines.get(i) : "";
                String purposeStr = i < purposeLines.size() ? purposeLines.get(i) : "";
                String statusStr = i == 0 ? a.getStatus().toString() : "";

                System.out.printf("%-" + ID_WIDTH + "s %-" + DATETIME_WIDTH + "s %-" + DEPT_WIDTH + "s %-" + DOCTOR_WIDTH + "s %-" + PATIENT_WIDTH + "s %-" + PURPOSE_WIDTH + "s %-" + STATUS_WIDTH + "s%n",
                        idStr, dateStr, deptStr, doctorStr, patientStr, purposeStr, statusStr);
            }
        }
    }

    static List<String> splitToLines(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        int index = 0;
        if (text == null || text.isEmpty()) {
            lines.add("");
            return lines;
        }
        while (index < text.length()) {
            lines.add(text.substring(index, Math.min(index + maxWidth, text.length())));
            index += maxWidth;
        }
        return lines;
    }

    /* ======= DOCTOR MODULE METHODS ======= */

    static void viewDoctorAppointments(AppointmentService svc, Doctor doctor) {
        List<Appointment> doctorAppts = svc.listAll().stream()
                .filter(a -> a.doctor.equals(doctor))
                .sorted(Comparator.comparing(a -> a.when))
                .collect(Collectors.toList());

        if (doctorAppts.isEmpty()) {
            System.out.println("You have no appointments scheduled.");
            return;
        }
        System.out.println("\n--- Your Appointments (" + doctor.name + ") ---");
        printAppointments(doctorAppts);
    }

    static void viewPatientDetailsForDoctor(Scanner sc, AppointmentService svc, Doctor doctor) {
        List<Appointment> doctorAppts = svc.listAll().stream()
                .filter(a -> a.doctor.equals(doctor) && a.getStatus() == Appointment.Status.BOOKED)
                .sorted(Comparator.comparing(a -> a.when))
                .collect(Collectors.toList());

        if (doctorAppts.isEmpty()) {
            System.out.println("You have no active appointments to view patient details for.");
            return;
        }

        System.out.println("\n--- Your Active Appointments ---");
        printAppointments(doctorAppts);

        System.out.print("Enter appointment ID to view patient details: ");
        long id = readInt(sc);

        Appointment appt = doctorAppts.stream()
                .filter(a -> a.getId() == id)
                .findFirst()
                .orElse(null);

        if (appt == null) {
            System.out.println("Invalid or inactive appointment ID for your schedule.");
            return;
        }

        System.out.println("\n--- Patient Details for Appointment #" + id + " ---");
        System.out.println("Patient Name: " + appt.patient.name);
        System.out.println("Purpose: " + appt.purpose);
        System.out.println("Scheduled: " + appt.when.format(OUTPUT_FORMATTER));
        System.out.println("Status: " + appt.getStatus());
        // In a real system, more patient history/details would be here
        System.out.println("-----------------------------------");
    }

    static void writePrescriptionForAppointment(Scanner sc, AppointmentService svc, Doctor doctor) {
        List<Appointment> doctorAppts = svc.listAll().stream()
                .filter(a -> a.doctor.equals(doctor) && a.getStatus() == Appointment.Status.BOOKED)
                .sorted(Comparator.comparing(a -> a.when))
                .collect(Collectors.toList());

        if (doctorAppts.isEmpty()) {
            System.out.println("You have no active appointments to write prescriptions for.");
            return;
        }

        System.out.println("\n--- Your Active Appointments ---");
        printAppointments(doctorAppts);

        System.out.print("Enter appointment ID to write prescription for: ");
        long id = readInt(sc);

        Appointment appt = doctorAppts.stream()
                .filter(a -> a.getId() == id)
                .findFirst()
                .orElse(null);

        if (appt == null) {
            System.out.println("Invalid or inactive appointment ID for your schedule.");
            return;
        }

        System.out.println("Writing prescription for " + appt.patient.name + " (Appt #" + appt.getId() + ")");
        String prescriptionText = ask(sc, "Enter prescription/notes: ");
        // For this demo, we'll store the prescription in the appointment object itself.
        // In a real app, this would be stored in a dedicated patient record system.
        appt.setPrescription(prescriptionText);
        System.out.println("Prescription saved for Appointment #" + id);
        appt.patient.notify("Your doctor (" + doctor.name + ") has added a prescription/note for Appointment #" + id + ".");
    }

    static void markAppointmentCompleted(Scanner sc, AppointmentService svc, Doctor doctor) {
        List<Appointment> doctorAppts = svc.listAll().stream()
                .filter(a -> a.doctor.equals(doctor) && a.getStatus() == Appointment.Status.BOOKED)
                .sorted(Comparator.comparing(a -> a.when))
                .collect(Collectors.toList());

        if (doctorAppts.isEmpty()) {
            System.out.println("You have no active appointments to mark as completed.");
            return;
        }

        System.out.println("\n--- Your Active Appointments ---");
        printAppointments(doctorAppts);

        System.out.print("Enter appointment ID to mark as completed: ");
        long id = readInt(sc);

        Appointment appt = doctorAppts.stream()
                .filter(a -> a.getId() == id)
                .findFirst()
                .orElse(null);

        if (appt == null) {
            System.out.println("Invalid or inactive appointment ID for your schedule.");
            return;
        }

        if (appt.getStatus() == Appointment.Status.BOOKED) {
            appt.setStatus(Appointment.Status.COMPLETED);
            System.out.println("Appointment #" + id + " marked as COMPLETED.");
            appt.patient.notify("Your appointment #" + id + " with Dr. " + doctor.name + " has been marked as completed.");
        } else {
            System.out.println("Appointment #" + id + " cannot be marked as completed (current status: " + appt.getStatus() + ").");
        }
    }

    /* ======= ADMIN MODULE METHODS ======= */

    static void adminViewAllDoctors(List<Doctor> docs) {
        System.out.println("\n--- All Doctors in System ---");
        if (docs.isEmpty()) {
            System.out.println("No doctors registered.");
            return;
        }
        for (int i = 0; i < docs.size(); i++) {
            System.out.printf("%-4d. %-25s %s%n", (i + 1), docs.get(i).name, "(" + docs.get(i).department + ")");
        }
        System.out.println("-----------------------------");
    }

    static void adminViewAllPatients(AppointmentService svc) {
        System.out.println("\n--- All Patients with Appointments ---");
        Set<String> patientNames = svc.listAll().stream()
                .map(a -> a.patient.name)
                .collect(Collectors.toSet()); // Use Set to get unique patient names

        if (patientNames.isEmpty()) {
            System.out.println("No patients with recorded appointments.");
            return;
        }
        int i = 1;
        for (String name : patientNames) {
            System.out.println((i++) + ". " + name);
        }
        System.out.println("--------------------------------------");
    }

    static void adminViewAllAppointments(AppointmentService svc) {
        System.out.println("\n--- All System Appointments ---");
        List<Appointment> allAppts = svc.listAll().stream()
                .sorted(Comparator.comparing(a -> a.when))
                .collect(Collectors.toList());
        if (allAppts.isEmpty()) {
            System.out.println("No appointments in the system.");
            return;
        }
        printAppointments(allAppts);
    }

    static void adminAddNewDoctor(Scanner sc) {
        String name = ask(sc, "Enter new doctor's name: ");
        String dept = ask(sc, "Enter new doctor's department: ");
        Doctor newDoctor = (Doctor) UserFactory.create("doctor", name); // Use factory
        // Update department explicitly as factory defaults to "General"
        newDoctor = new Doctor(name, dept);
        allDoctors.add(newDoctor);
        System.out.println("Doctor " + newDoctor.name + " (" + newDoctor.department + ") added successfully.");
    }

    static void adminRemoveDoctor(Scanner sc) {
        adminViewAllDoctors(allDoctors);
        System.out.print("Enter doctor number to remove: ");
        int idx = readInt(sc) - 1;

        if (idx < 0 || idx >= allDoctors.size()) {
            System.out.println("Invalid doctor number.");
            return;
        }

        Doctor doctorToRemove = allDoctors.get(idx);

        // Check if the doctor has any active appointments
        boolean hasActiveAppointments = globalAppointmentService.listAll().stream()
                .anyMatch(a -> a.doctor.equals(doctorToRemove) && a.getStatus() == Appointment.Status.BOOKED);

        if (hasActiveAppointments) {
            System.out.println("Cannot remove " + doctorToRemove.name + ". They have active appointments.");
            System.out.println("Please cancel all their appointments before removing them.");
            return;
        }

        allDoctors.remove(idx);
        System.out.println("Doctor " + doctorToRemove.name + " removed successfully.");
    }
}

/* ===== DOMAIN CLASS (UPDATED with Status and Prescription) ===== */
class Appointment {
    private static long COUNTER=1; // Auto-increment ID for appointments
    final long id; // Appointment ID
    final Patient patient; // Patient for appointment
    final Doctor doctor; // Doctor for appointment
    final LocalDateTime when; // Date and time
    final String purpose; // Purpose of appointment
    private Status status; // Status of the appointment (e.g., BOOKED, COMPLETED, CANCELLED)
    private String prescription; // Doctor's prescription/notes for this appointment

    enum Status {
        BOOKED, COMPLETED, CANCELLED
    }

    static final DateTimeFormatter OUTPUT_FORMATTER = DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm");

    // Constructor
    Appointment(Patient p, Doctor d, LocalDateTime w, String purpose){
        this.id=COUNTER++;
        this.patient=p;
        this.doctor=d;
        this.when=w;
        this.purpose=purpose;
        this.status = Status.BOOKED; // Default status
        this.prescription = "";
    }

    public long getId(){ return id; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getPrescription() { return prescription; }
    public void setPrescription(String prescription) { this.prescription = prescription; }

    @Override
    public String toString(){
        return "Appt#" + id + " " + when.format(OUTPUT_FORMATTER) + " " + patient.name + " -> " + doctor.name + " (" + purpose + ") [" + status + "]";
    }
}

/* ===== IN-MEMORY DATABASE (UNCHANGED) ===== */
class InMemoryDB {
    private static final InMemoryDB INST = new InMemoryDB(); // Singleton instance
    final Map<Long, Appointment> appointments = new LinkedHashMap<>(); // Store appointments
    private InMemoryDB(){} // Private constructor
    static InMemoryDB get(){ return INST; } // Get singleton instance
}

/* ======= REPOSITORY (UNCHANGED) ======= */
class AppointmentRepository {
    private final InMemoryDB db = InMemoryDB.get(); // Get the singleton in-memory database
    void save(Appointment a) {db.appointments.put(a.getId(), a);}
    Appointment find(long id) {return db.appointments.get(id);}
    List<Appointment> findAll() {return new ArrayList<>(db.appointments.values());}
    void delete(long id) {db.appointments.remove(id);}
}

/* ===== SERVICE + NOTIFICATION (UPDATED for status and cancellation notifications) ===== */
interface Notifiable { void notify(String msg); }

class AppointmentService {
    private final AppointmentRepository repo = new AppointmentRepository();

    // Book appointment and notify patient & doctor
    Appointment book(User p, Doctor d, LocalDateTime when, String purpose){
        Appointment a = new Appointment((Patient)p, d, when, purpose);
        repo.save(a);
        notifyAll(a.patient, a.doctor, "Booked: "+a);
        return a;
    }

    // Forcefully book a slot (system reserved)
    void forceBook(Doctor d, LocalDateTime when){
        // Ensure that force booked appointments are marked as BOOKED if not explicitly set
        Appointment fake = new Appointment(new Patient("System"), d, when, "Reserved Slot");
        fake.setStatus(Appointment.Status.BOOKED); // Explicitly set status
        repo.save(fake);
    }

    // Check if slot is already booked and not cancelled
    boolean isSlotBooked(Doctor d, LocalDateTime when){
        for (Appointment a : repo.findAll())
            if (a.doctor.equals(d) && a.when.equals(when) && a.getStatus() != Appointment.Status.CANCELLED)
                return true;
        return false;
    }

    // Cancel appointment and notify
    void cancel(long id){
        Appointment a = repo.find(id);
        if(a==null){ System.out.println("No appointment "+id); return; }
        if (a.getStatus() == Appointment.Status.CANCELLED) {
            System.out.println("Appointment #" + id + " is already cancelled.");
            return;
        }
        a.setStatus(Appointment.Status.CANCELLED); // Change status instead of deleting
        notifyAll(a.patient, a.doctor, "Cancelled: "+a);
    }

    List<Appointment> listAll(){ return repo.findAll(); }

    private void notifyAll(User p, User d, String msg){
        if(p instanceof Notifiable n) n.notify(msg);
        if(d instanceof Notifiable n) n.notify(msg);
    }
}

/* ======= USERS (UPDATED with Admin class) ======= */
abstract class User {
    final String name;
    User(String n){ name = n; }
    // Added equals and hashCode for easier comparison, especially for Doctor
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(name, user.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}

class Doctor extends User implements Notifiable {
    final String department;

    Doctor(String n, String dept){
        super(n);
        this.department = dept;
    }

    public void notify(String msg) {System.out.println("[Doctor "+name+"] "+msg);}
    public String toString() {return name+" ("+department+")";}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false; // Check superclass equality for name
        Doctor doctor = (Doctor) o;
        return Objects.equals(department, doctor.department);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), department);
    }
}

class Patient extends User implements Notifiable {
    Patient(String n) {super(n);}
    public void notify(String msg) {System.out.println("[Patient "+name+"] "+msg);}
}

// New Admin User type
class Admin extends User {
    Admin(String n) {
        super(n);
    }
    // Admin typically doesn't need to be Notifiable in the same way as Patient/Doctor
}

/* ======= USER FACTORY (UNCHANGED) ======= */
class UserFactory {
    static User create(String kind, String name){
        return switch(kind.toLowerCase()){
            case "doctor" -> new Doctor(name,"General");
            case "patient" -> new Patient(name);
            case "admin" -> new Admin(name); // Factory can now create Admin
            default -> throw new IllegalArgumentException("Unknown kind: "+kind);
        };
    }
}