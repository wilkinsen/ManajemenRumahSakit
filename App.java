import java.time.LocalDate;
import java.util.Scanner;

/**
 * Terminal interface for the Hospital Management System.
 * The application opens directly at the main menu without login.
 * This is suitable for a classroom/demo project; role-based access is disabled.
 */
public class App {
    private final Scanner scanner = new Scanner(System.in);
    private final Database database;
    private final HospitalService service;

    public App(Database db) {
        database = db;
        service = new HospitalService(db);
    }

    public void run() {
        System.out.println("====================================================");
        System.out.println(" SISTEM MANAJEMEN RUMAH SAKIT - RAWAT INAP (B3)");
        System.out.println("====================================================");
        System.out.println("Mode demo: aplikasi dapat digunakan tanpa username dan password.");

        while (true) {
            printMenu();
            String choice = ask("Pilih menu: ");
            try {
                switch (choice) {
                    case "1" -> dashboard();
                    case "2" -> registerRoom();
                    case "3" -> admitPatient();
                    case "4" -> assignNurse();
                    case "5" -> dailyRecord();
                    case "6" -> medicalAction();
                    case "7" -> medication();
                    case "8" -> summary();
                    case "9" -> laboratory();
                    case "10" -> transfer();
                    case "11" -> discharge();
                    case "12" -> insurance();
                    case "13" -> showBills();
                    case "14" -> System.out.println(service.occupancyReport());
                    case "15" -> System.out.println(service.revenueReport());
                    case "16" -> iterateRecords();
                    case "17" -> showNotifications();
                    case "0" -> {
                        System.out.println("Program selesai. Terima kasih.");
                        return;
                    }
                    default -> System.out.println("Menu tidak tersedia. Silakan pilih 0–17.");
                }
            } catch (HospitalException | IllegalArgumentException |
                     IllegalStateException | SecurityException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
            pause();
        }
    }

    private void printMenu() {
        System.out.println("\n---------------- MENU UTAMA ----------------");
        System.out.println("1. Dashboard & Data Master");
        System.out.println("2. Registrasi Kamar");
        System.out.println("3. Admisi Pasien / Check-in");
        System.out.println("4. Assign Perawat & Shift");
        System.out.println("5. Input Kondisi Harian Pasien");
        System.out.println("6. Input Tindakan Medis");
        System.out.println("7. Input Obat / Infus Harian");
        System.out.println("8. Rekap Harian Pasien");
        System.out.println("9. Permintaan & Hasil Laboratorium");
        System.out.println("10. Transfer Pasien Antar Kamar");
        System.out.println("11. Discharge & Generate Tagihan Final");
        System.out.println("12. Klaim Asuransi");
        System.out.println("13. Cetak / Lihat Tagihan Tersimpan");
        System.out.println("14. Laporan Occupancy Kamar Harian");
        System.out.println("15. Laporan Pendapatan per Kategori");
        System.out.println("16. Iterasi DailyRecord");
        System.out.println("17. Notifikasi Kamar Kosong");
        System.out.println("0. Keluar");
    }

    private void dashboard() {
        long occupied = service.getRooms().stream().filter(Room::isOccupied).count();
        System.out.println("\n--- DASHBOARD ---");
        System.out.println("Total kamar: " + service.getRooms().size()
                + " | Terisi: " + occupied
                + " | Kosong: " + (service.getRooms().size() - occupied));
        System.out.println("\nDAFTAR KAMAR:");
        service.getRooms().forEach(r -> System.out.println("- " + r.getDisplayInfo()));
        System.out.println("\nDOKTER:");
        service.getDoctors().forEach(d -> System.out.println("- " + d));
        System.out.println("\nPERAWAT:");
        service.getNurses().forEach(n -> System.out.println("- " + n));
        System.out.println("\nPASIEN AKTIF:");
        service.getOccupants().forEach(p -> System.out.println("- "
                + p.getMedicalRecordNumber() + " | " + p.getName()
                + " | Kamar " + p.getRoom().getNumber()));
        System.out.println("\nRIWAYAT PASIEN:");
        service.getPatientHistory().forEach(p -> System.out.println("- "
                + p.getMedicalRecordNumber() + " | " + p.getName()
                + " | Keluar " + p.getDischargeDate()));
    }

    private void registerRoom() {
        Room room = service.registerRoom(
                ask("Nomor kamar: "),
                ask("Kelas (VIP/1/2/3/ICU): "),
                askDouble("Tarif per malam: "));
        System.out.println("Berhasil: " + room.getDisplayInfo());
    }

    private void admitPatient() throws RoomNotAvailableException {
        Patient patient = service.admitPatient(
                ask("No. RM: "),
                ask("Nama pasien: "),
                askInt("Usia: "),
                ask("Kelas kamar: "),
                ask("ID dokter: "));
        System.out.println("Admisi berhasil. " + patient.getName()
                + " ditempatkan di kamar " + patient.getRoom().getNumber());
    }

    private void assignNurse() throws PatientNotFoundException {
        service.assignNurse(
                ask("No. RM: "),
                ask("ID perawat: "),
                ask("Shift (Pagi/Siang/Malam): "));
        System.out.println("Perawat berhasil ditugaskan.");
    }

    private void dailyRecord() throws PatientNotFoundException {
        service.addDailyRecord(
                ask("No. RM: "),
                new DailyRecord(LocalDate.now(),
                        askDouble("Sistolik: "),
                        askDouble("Diastolik: "),
                        askDouble("Suhu (C): "),
                        askDouble("Detak jantung: "),
                        ask("Catatan kondisi: ")));
        System.out.println("DailyRecord tersimpan.");
    }

    private void medicalAction() throws PatientNotFoundException {
        service.addMedicalAction(
                ask("No. RM: "),
                ask("Nama tindakan: "),
                askDouble("Biaya tindakan: "));
        System.out.println("Tindakan medis tersimpan.");
    }

    private void medication() throws PatientNotFoundException {
        service.addMedication(
                ask("No. RM: "),
                ask("Nama obat/infus: "),
                askDouble("Biaya harian: "));
        System.out.println("Obat/infus tersimpan.");
    }

    private void summary() throws PatientNotFoundException {
        System.out.println(service.dailySummary(ask("No. RM: ")));
    }

    private void laboratory() throws PatientNotFoundException {
        String rm = ask("No. RM: ");
        System.out.println("1. Buat permintaan\n2. Catat hasil pemeriksaan");
        String choice = ask("Pilih: ");
        if (choice.equals("1")) {
            service.addLabRequest(rm, ask("Nama pemeriksaan: "));
            System.out.println("Permintaan lab dibuat.");
        } else if (choice.equals("2")) {
            service.recordLatestLabResult(rm, ask("Hasil pemeriksaan: "));
            System.out.println("Hasil lab tersimpan.");
        } else {
            System.out.println("Pilihan tidak valid.");
        }
    }

    private void transfer() throws PatientNotFoundException, RoomNotAvailableException {
        service.transferRoom(
                ask("No. RM: "),
                ask("Kelas kamar tujuan: "));
        System.out.println("Transfer berhasil.");
    }

    private void discharge() throws PatientNotFoundException {
        Bill bill = service.discharge(ask("No. RM yang akan discharge: "));
        System.out.println(bill.formatted());
    }

    private void insurance() {
        if (service.getBills().isEmpty()) {
            System.out.println("Belum ada tagihan.");
            return;
        }
        showBills();
        int index = askInt("Pilih nomor tagihan (mulai dari 1): ") - 1;
        if (index < 0 || index >= service.getBills().size()) {
            throw new IllegalArgumentException("Nomor tagihan tidak valid.");
        }
        Bill bill = service.getBills().get(index);
        InsuranceClaim claim = service.applyInsurance(
                bill,
                ask("Nama asuransi: "),
                askDouble("Persentase tanggungan (0-100): "));
        System.out.printf("Ditanggung: Rp %,.0f | Sisa: Rp %,.0f%n",
                claim.getCoveredAmount(), claim.getRemainingAmount());
        System.out.println(bill.formatted());
    }

    private void showBills() {
        if (service.getBills().isEmpty()) {
            System.out.println("Belum ada tagihan.");
            return;
        }
        int number = 1;
        for (Bill bill : service.getBills()) {
            System.out.println("TAGIHAN #" + number++);
            System.out.println(bill.formatted());
        }
    }

    private void iterateRecords() throws PatientNotFoundException {
        System.out.println(service.iterateDailyRecords(ask("No. RM: ")));
    }

    private void showNotifications() {
        if (service.getNotificationService().getLogs().isEmpty()) {
            System.out.println("Belum ada notifikasi.");
        } else {
            service.getNotificationService().getLogs().forEach(System.out::println);
        }
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int askInt(String prompt) {
        try {
            return Integer.parseInt(ask(prompt));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Masukkan bilangan bulat yang valid.");
        }
    }

    private double askDouble(String prompt) {
        try {
            double value = Double.parseDouble(ask(prompt));
            if (!Double.isFinite(value)) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Masukkan angka yang valid.");
        }
    }

    private void pause() {
        System.out.println("\nTekan ENTER untuk kembali ke menu...");
        scanner.nextLine();
    }
}
