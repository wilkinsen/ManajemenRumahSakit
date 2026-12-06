import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/* Domain models for Sistem Manajemen Rumah Sakit Rawat Inap. */

enum UserRole { ADMIN, DOKTER, PERAWAT, LAB, KASIR }

class User {
    private final String username;
    private final String password; // Demo only. Production systems must store salted password hashes.
    private final String fullName;
    private final UserRole role;
    User(String username, String password, String fullName, UserRole role) {
        this.username = requireText(username, "Username");
        this.password = requireText(password, "Password");
        this.fullName = requireText(fullName, "Nama pengguna");
        this.role = Objects.requireNonNull(role);
    }
    String getUsername() { return username; }
    String getPassword() { return password; }
    String getFullName() { return fullName; }
    UserRole getRole() { return role; }
    private static String requireText(String s, String label) {
        if (s == null || s.trim().isEmpty()) throw new IllegalArgumentException(label + " wajib diisi.");
        return s.trim();
    }
}

abstract class Room {
    private final String number;
    private final double nightlyRate;
    private Patient patient;
    private Doctor assignedDoctor;
    protected Room(String number, double nightlyRate) {
        if (number == null || number.isBlank()) throw new IllegalArgumentException("Nomor kamar wajib diisi.");
        if (nightlyRate < 0) throw new IllegalArgumentException("Tarif kamar tidak boleh negatif.");
        this.number = number.trim(); this.nightlyRate = nightlyRate;
    }
    public abstract String getRoomClass();
    public String getNumber() { return number; }
    public double getNightlyRate() { return nightlyRate; }
    public boolean isOccupied() { return patient != null; }
    public Patient getPatient() { return patient; }
    public Doctor getAssignedDoctor() { return assignedDoctor; }
    public void assignPatient(Patient p, Doctor d) {
        if (isOccupied()) throw new IllegalStateException("Kamar " + number + " sedang terisi.");
        patient = Objects.requireNonNull(p); assignedDoctor = Objects.requireNonNull(d);
    }
    public void discharge() { patient = null; assignedDoctor = null; }
    public String getDisplayInfo() {
        return String.format("%s | %s | Rp %,.0f/malam | %s", number, getRoomClass(), nightlyRate, isOccupied() ? "TERISI" : "KOSONG");
    }
}
class VIPRoom extends Room { VIPRoom(String n,double r){super(n,r);} public String getRoomClass(){return "VIP";} }
class Class1Room extends Room { Class1Room(String n,double r){super(n,r);} public String getRoomClass(){return "Kelas 1";} }
class Class2Room extends Room { Class2Room(String n,double r){super(n,r);} public String getRoomClass(){return "Kelas 2";} }
class Class3Room extends Room { Class3Room(String n,double r){super(n,r);} public String getRoomClass(){return "Kelas 3";} }
class ICURoom extends Room { ICURoom(String n,double r){super(n,r);} public String getRoomClass(){return "ICU";} }

class Doctor {
    private final String id, name, specialty;
    Doctor(String id,String name,String specialty){this.id=id;this.name=name;this.specialty=specialty;}
    String getId(){return id;} String getName(){return name;} String getSpecialty(){return specialty;}
    public String toString(){return id+" - "+name+" ("+specialty+")";}
}
class Nurse {
    private final String id,name;
    Nurse(String id,String name){this.id=id;this.name=name;}
    String getId(){return id;} String getName(){return name;}
    public String toString(){return id+" - "+name;}
}

class RoomStay {
    private final Room room; private final LocalDate startDate; private LocalDate endDate;
    RoomStay(Room room, LocalDate startDate){this.room=room;this.startDate=startDate;}
    Room getRoom(){return room;} LocalDate getStartDate(){return startDate;} LocalDate getEndDate(){return endDate;}
    void close(LocalDate date){if(endDate==null)endDate=date;}
    long getNights(LocalDate fallback){LocalDate end=endDate==null?fallback:endDate;return Math.max(0,ChronoUnit.DAYS.between(startDate,end));}
}

class Patient {
    private final String medicalRecordNumber,name; private final int age;
    private Room room; private Doctor doctor; private LocalDate admissionDate,dischargeDate;
    private final List<RoomStay> roomStays=new ArrayList<>();
    private final List<DailyRecord> dailyRecords=new ArrayList<>();
    private final List<MedicalAction> medicalActions=new ArrayList<>();
    private final List<Medication> medications=new ArrayList<>();
    private final List<LaboratoryRequest> laboratoryRequests=new ArrayList<>();
    private final List<NurseAssignment> nurseAssignments=new ArrayList<>();
    Patient(String rm,String name,int age){
        if(rm==null||rm.isBlank()||name==null||name.isBlank())throw new IllegalArgumentException("Nomor RM dan nama wajib diisi.");
        if(age<0)throw new IllegalArgumentException("Usia tidak boleh negatif.");
        this.medicalRecordNumber=rm.trim();this.name=name.trim();this.age=age;
    }
    String getMedicalRecordNumber(){return medicalRecordNumber;} String getName(){return name;} int getAge(){return age;}
    Room getRoom(){return room;} Doctor getDoctor(){return doctor;} LocalDate getAdmissionDate(){return admissionDate;} LocalDate getDischargeDate(){return dischargeDate;}
    List<RoomStay> getRoomStays(){return Collections.unmodifiableList(roomStays);}
    List<DailyRecord> getDailyRecords(){return Collections.unmodifiableList(dailyRecords);}
    List<MedicalAction> getMedicalActions(){return Collections.unmodifiableList(medicalActions);}
    List<Medication> getMedications(){return Collections.unmodifiableList(medications);}
    List<LaboratoryRequest> getLaboratoryRequests(){return Collections.unmodifiableList(laboratoryRequests);}
    List<NurseAssignment> getNurseAssignments(){return Collections.unmodifiableList(nurseAssignments);}
    void admit(Room room,Doctor doctor){
        if(admissionDate!=null && dischargeDate==null)throw new IllegalStateException("Pasien masih menjalani rawat inap.");
        this.room=Objects.requireNonNull(room);this.doctor=Objects.requireNonNull(doctor);
        this.admissionDate=LocalDate.now();this.dischargeDate=null;roomStays.clear();roomStays.add(new RoomStay(room,admissionDate));
    }
    void transferTo(Room newRoom){
        if(room==null||dischargeDate!=null)throw new IllegalStateException("Pasien tidak sedang rawat inap.");
        roomStays.get(roomStays.size()-1).close(LocalDate.now());
        room=Objects.requireNonNull(newRoom);roomStays.add(new RoomStay(newRoom,LocalDate.now()));
    }
    void discharge(){if(dischargeDate!=null)throw new IllegalStateException("Pasien sudah discharge.");dischargeDate=LocalDate.now();if(!roomStays.isEmpty())roomStays.get(roomStays.size()-1).close(dischargeDate);}
    long getNights(){return admissionDate==null?0:Math.max(1,ChronoUnit.DAYS.between(admissionDate,dischargeDate==null?LocalDate.now():dischargeDate));}
    long getTotalRoomNights(){LocalDate end=dischargeDate==null?LocalDate.now():dischargeDate;return Math.max(1,roomStays.stream().mapToLong(s->s.getNights(end)).sum());}
    void addDailyRecord(DailyRecord r){dailyRecords.add(Objects.requireNonNull(r));}
    void addMedicalAction(MedicalAction a){medicalActions.add(Objects.requireNonNull(a));}
    void addMedication(Medication m){medications.add(Objects.requireNonNull(m));}
    void addLaboratoryRequest(LaboratoryRequest l){laboratoryRequests.add(Objects.requireNonNull(l));}
    void addNurseAssignment(NurseAssignment n){nurseAssignments.add(Objects.requireNonNull(n));}
    Iterator<DailyRecord> dailyRecordIterator(){return new DailyRecordIterator(dailyRecords);}
    Iterable<DailyRecord> dailyRecordsIterable(){return () -> dailyRecordIterator();}
}

class NurseAssignment {
    private final Nurse nurse; private final Room room; private final String shift; private final LocalDate date;
    NurseAssignment(Nurse n,Room r,String s,LocalDate d){nurse=n;room=r;shift=s;date=d;}
    Nurse getNurse(){return nurse;} Room getRoom(){return room;} String getShift(){return shift;} LocalDate getDate(){return date;}
}
class DailyRecord {
    private final LocalDate date; private final double systolic,diastolic,temperature,heartRate; private final String notes;
    DailyRecord(LocalDate date,double systolic,double diastolic,double temperature,double heartRate,String notes){
        if(date==null||notes==null)throw new IllegalArgumentException("Tanggal dan catatan wajib diisi.");
        if(systolic<0||diastolic<0||temperature<0||heartRate<0)throw new IllegalArgumentException("Data vital tidak boleh negatif.");
        this.date=date;this.systolic=systolic;this.diastolic=diastolic;this.temperature=temperature;this.heartRate=heartRate;this.notes=notes;
    }
    LocalDate getDate(){return date;}
    String getSummary(){return String.format("%s | TD %.0f/%.0f mmHg | Suhu %.1f C | Nadi %.0f bpm | %s",date,systolic,diastolic,temperature,heartRate,notes);}
}
class MedicalAction {
    private final String name;private final double cost;
    MedicalAction(String n,double c){if(n==null||n.isBlank()||c<0)throw new IllegalArgumentException("Tindakan dan biaya harus valid.");name=n;cost=c;}
    String getName(){return name;}double getCost(){return cost;}
}
class Medication {
    private final String name;private final double dailyCost;
    Medication(String n,double c){if(n==null||n.isBlank()||c<0)throw new IllegalArgumentException("Obat dan biaya harus valid.");name=n;dailyCost=c;}
    String getName(){return name;}double getDailyCost(){return dailyCost;}
}
class LaboratoryRequest {
    private final String testName;private String result;private String status="DIMINTA";private final LocalDateTime requestedAt=LocalDateTime.now();
    LaboratoryRequest(String n){if(n==null||n.isBlank())throw new IllegalArgumentException("Nama pemeriksaan wajib diisi.");testName=n;}
    void recordResult(String r){if(r==null||r.isBlank())throw new IllegalArgumentException("Hasil pemeriksaan wajib diisi.");result=r;status="SELESAI";}
    String getTestName(){return testName;}String getResult(){return result;}String getStatus(){return status;}LocalDateTime getRequestedAt(){return requestedAt;}
}
class InsuranceClaim {
    private final String insuranceName;private final double coveragePercent;private double totalBill,coveredAmount,remainingAmount;
    InsuranceClaim(String name,double percent){if(name==null||name.isBlank())throw new IllegalArgumentException("Nama asuransi wajib diisi.");if(percent<0||percent>100)throw new IllegalArgumentException("Persentase asuransi harus 0-100.");insuranceName=name;coveragePercent=percent;}
    void calculate(double total){if(total<0)throw new IllegalArgumentException("Total tagihan tidak valid.");totalBill=total;coveredAmount=total*coveragePercent/100.0;remainingAmount=total-coveredAmount;}
    double getCoveredAmount(){return coveredAmount;}double getRemainingAmount(){return remainingAmount;}String getInsuranceName(){return insuranceName;}double getCoveragePercent(){return coveragePercent;}double getTotalBill(){return totalBill;}
}
class BillItem {
    private final String category,description;private final double amount;
    BillItem(String c,String d,double a){if(c==null||d==null||a<0)throw new IllegalArgumentException("Item tagihan tidak valid.");category=c;description=d;amount=a;}
    String getCategory(){return category;}String getDescription(){return description;}double getAmount(){return amount;}
}
class Bill {
    private final Patient patient;private final List<BillItem> items;private final LocalDate issuedDate=LocalDate.now();private double insuranceCovered,remaining;
    Bill(Patient p,List<BillItem> items){patient=Objects.requireNonNull(p);this.items=new ArrayList<>(items);remaining=getTotal();}
    double subtotal(String category){return items.stream().filter(i->i.getCategory().equalsIgnoreCase(category)).mapToDouble(BillItem::getAmount).sum();}
    double getTotal(){return items.stream().mapToDouble(BillItem::getAmount).sum();}
    Patient getPatient(){return patient;}List<BillItem> getItems(){return Collections.unmodifiableList(items);}LocalDate getIssuedDate(){return issuedDate;}
    double getInsuranceCovered(){return insuranceCovered;}double getRemaining(){return remaining;}
    void applyInsurance(InsuranceClaim claim){claim.calculate(getTotal());insuranceCovered=claim.getCoveredAmount();remaining=claim.getRemainingAmount();}
    String formatted(){
        StringBuilder b=new StringBuilder("\n============= TAGIHAN RAWAT INAP =============\n");
        b.append("Pasien : ").append(patient.getName()).append(" (RM ").append(patient.getMedicalRecordNumber()).append(")\nTanggal: ").append(issuedDate).append("\n");
        b.append("-----------------------------------------------\n");
        // Rincian item dikelompokkan berdasarkan kategori beserta subtotalnya.
        Map<String, List<BillItem>> grouped = new LinkedHashMap<>();
        for (BillItem item : items) grouped.computeIfAbsent(item.getCategory(), k -> new ArrayList<>()).add(item);
        for (Map.Entry<String, List<BillItem>> entry : grouped.entrySet()) {
            b.append("\n[").append(entry.getKey().toUpperCase()).append("]\n");
            double categorySubtotal = 0;
            for (BillItem item : entry.getValue()) {
                b.append(String.format("  %-42s Rp %,.0f%n", item.getDescription(), item.getAmount()));
                categorySubtotal += item.getAmount();
            }
            b.append(String.format("  Subtotal %-32s Rp %,.0f%n", entry.getKey(), categorySubtotal));
        }
        b.append("-----------------------------------------------\n").append(String.format("TOTAL TAGIHAN             Rp %,.0f%n",getTotal()));
        b.append(String.format("Ditanggung asuransi       Rp %,.0f%n",insuranceCovered));
        b.append(String.format("Sisa pembayaran           Rp %,.0f%n",remaining));
        b.append("===============================================\n");return b.toString();
    }
}

/* Iterator pattern: controlled traversal of the patient's daily records. */
class DailyRecordIterator implements Iterator<DailyRecord> {
    private final List<DailyRecord> records;private int index=0;
    DailyRecordIterator(List<DailyRecord> records){this.records=List.copyOf(records);}
    public boolean hasNext(){return index<records.size();}
    public DailyRecord next(){if(!hasNext())throw new NoSuchElementException();return records.get(index++);}
}

/* Observer pattern: room availability events are sent to registered listeners. */
interface RoomAvailabilityListener { void onRoomAvailable(Room room); }
class RoomNotificationService {
    private final List<RoomAvailabilityListener> listeners=new ArrayList<>();private final List<String> logs=new ArrayList<>();
    void addListener(RoomAvailabilityListener listener){listeners.add(Objects.requireNonNull(listener));}
    void notifyRoomAvailable(Room room){String msg="[NOTIFIKASI] Kamar "+room.getNumber()+" ("+room.getRoomClass()+") sekarang kosong.";logs.add(msg);for(RoomAvailabilityListener l:listeners)l.onRoomAvailable(room);}
    List<String> getLogs(){return Collections.unmodifiableList(logs);}
}

/* Facade pattern: hides the detail of composing billing components. */
interface BillingGenerator { Bill generateFinalBill(Patient patient); }
class HospitalBillingFacade implements BillingGenerator {
    public Bill generateFinalBill(Patient patient){
        List<BillItem> items=new ArrayList<>();LocalDate end=patient.getDischargeDate()==null?LocalDate.now():patient.getDischargeDate();
        long billedNights=0;
        for(RoomStay stay:patient.getRoomStays()){
            long nights=stay.getNights(end);Room room=stay.getRoom();
            if(nights>0){items.add(new BillItem("Kamar",room.getRoomClass()+" "+room.getNumber()+" x "+nights+" malam",room.getNightlyRate()*nights));billedNights+=nights;}
        }
        // A same-day admission/discharge still incurs one room-night in this simulation.
        if(billedNights==0 && !patient.getRoomStays().isEmpty()){
            Room last=patient.getRoomStays().get(patient.getRoomStays().size()-1).getRoom();
            items.add(new BillItem("Kamar",last.getRoomClass()+" "+last.getNumber()+" x 1 malam",last.getNightlyRate()));
        }
        for(MedicalAction a:patient.getMedicalActions())items.add(new BillItem("Tindakan",a.getName(),a.getCost()));
        long nights=patient.getTotalRoomNights();
        for(Medication m:patient.getMedications())items.add(new BillItem("Obat/Infus",m.getName()+" x "+nights+" hari",m.getDailyCost()*nights));
        for(LaboratoryRequest l:patient.getLaboratoryRequests())items.add(new BillItem("Laboratorium",l.getTestName(),100000));
        return new Bill(patient,items);
    }
}

class AuthenticationService {
    private final Database database;
    AuthenticationService(Database database){this.database=database;}
    User login(String username,String password){
        User user=database.findUser(username);
        if(user==null||!user.getPassword().equals(password))throw new SecurityException("Username atau password salah.");
        return user;
    }
}

class HospitalService {
    private final Database db;private final BillingGenerator billingGenerator;private final RoomNotificationService notifications;
    HospitalService(Database db){this(db,new HospitalBillingFacade(),new RoomNotificationService());}
    HospitalService(Database db,BillingGenerator billingGenerator,RoomNotificationService notifications){this.db=Objects.requireNonNull(db);this.billingGenerator=Objects.requireNonNull(billingGenerator);this.notifications=Objects.requireNonNull(notifications);}
    Room registerRoom(String number,String roomClass,double rate){
        if(db.findRoom(number)!=null)throw new IllegalArgumentException("Nomor kamar sudah terdaftar.");
        if(rate<0)throw new IllegalArgumentException("Tarif tidak boleh negatif.");
        Room r=switch(roomClass.trim().toUpperCase()){
            case "VIP"->new VIPRoom(number,rate);case "1","KELAS 1"->new Class1Room(number,rate);case "2","KELAS 2"->new Class2Room(number,rate);case "3","KELAS 3"->new Class3Room(number,rate);case "ICU"->new ICURoom(number,rate);default->throw new IllegalArgumentException("Kelas kamar harus VIP/1/2/3/ICU.");};
        db.getRooms().add(r);return r;
    }
    private String normalizeClass(String s){String v=s.trim().toUpperCase();return switch(v){case "1"->"KELAS 1";case "2"->"KELAS 2";case "3"->"KELAS 3";default->v;};}
    Room findAvailableRoom(String roomClass){String wanted=normalizeClass(roomClass);return db.getRooms().stream().filter(r->r.getRoomClass().toUpperCase().equals(wanted)&&!r.isOccupied()).findFirst().orElse(null);}
    Patient admitPatient(String rm,String name,int age,String roomClass,String doctorId)throws RoomNotAvailableException{
        if(db.findPatientActive(rm)!=null||db.findPatientHistory(rm)!=null)throw new IllegalArgumentException("Nomor RM sudah pernah digunakan.");
        Room room=findAvailableRoom(roomClass);if(room==null)throw new RoomNotAvailableException("Tidak ada kamar "+roomClass+" yang tersedia.");
        Doctor doctor=db.findDoctor(doctorId);if(doctor==null)throw new IllegalArgumentException("Dokter tidak ditemukan.");
        Patient p=new Patient(rm,name,age);p.admit(room,doctor);room.assignPatient(p,doctor);db.getPatients().add(p);return p;
    }
    void assignNurse(String rm,String nurseId,String shift)throws PatientNotFoundException{
        Patient p=requireActivePatient(rm);Nurse n=db.findNurse(nurseId);if(n==null)throw new IllegalArgumentException("Perawat tidak ditemukan.");
        if(!List.of("PAGI","SIANG","MALAM").contains(shift.trim().toUpperCase()))throw new IllegalArgumentException("Shift harus Pagi/Siang/Malam.");
        p.addNurseAssignment(new NurseAssignment(n,p.getRoom(),shift,LocalDate.now()));
    }
    void addDailyRecord(String rm,DailyRecord record)throws PatientNotFoundException{requireActivePatient(rm).addDailyRecord(record);}
    void addMedicalAction(String rm,String name,double cost)throws PatientNotFoundException{requireActivePatient(rm).addMedicalAction(new MedicalAction(name,cost));}
    void addMedication(String rm,String name,double cost)throws PatientNotFoundException{requireActivePatient(rm).addMedication(new Medication(name,cost));}
    void addLabRequest(String rm,String test)throws PatientNotFoundException{requireActivePatient(rm).addLaboratoryRequest(new LaboratoryRequest(test));}
    void recordLatestLabResult(String rm,String result)throws PatientNotFoundException{
        Patient p=requireActivePatient(rm);if(p.getLaboratoryRequests().isEmpty())throw new IllegalStateException("Belum ada permintaan laboratorium.");
        List<LaboratoryRequest> labs=p.getLaboratoryRequests();for(int i=labs.size()-1;i>=0;i--)if(labs.get(i).getStatus().equals("DIMINTA")){labs.get(i).recordResult(result);return;}
        throw new IllegalStateException("Tidak ada permintaan laboratorium yang menunggu hasil.");
    }
    double calculateDailyCost(String rm)throws PatientNotFoundException{Patient p=requireActivePatient(rm);return p.getRoom().getNightlyRate()+p.getMedicalActions().stream().mapToDouble(MedicalAction::getCost).sum()+p.getMedications().stream().mapToDouble(Medication::getDailyCost).sum();}
    String dailySummary(String rm)throws PatientNotFoundException{
        Patient p=requireActivePatient(rm);StringBuilder b=new StringBuilder("\n--- REKAP HARIAN PASIEN ---\n");
        b.append("RM: ").append(p.getMedicalRecordNumber()).append(" | Nama: ").append(p.getName()).append("\nKamar: ").append(p.getRoom().getNumber()).append(" | Dokter: ").append(p.getDoctor().getName()).append("\n");
        b.append(String.format("Estimasi biaya harian: Rp %,.0f%n",calculateDailyCost(rm))).append("DailyRecord:\n");
        for(DailyRecord r:p.dailyRecordsIterable())b.append(" - ").append(r.getSummary()).append("\n");return b.toString();
    }
    Bill discharge(String rm)throws PatientNotFoundException{
        Patient p=requireActivePatient(rm);Room room=p.getRoom();p.discharge();Bill bill=billingGenerator.generateFinalBill(p);
        room.discharge();db.getPatients().remove(p);db.getPatientHistory().add(p);db.getBills().add(bill);notifications.notifyRoomAvailable(room);return bill;
    }
    InsuranceClaim applyInsurance(Bill bill,String name,double percent){if(!db.getBills().contains(bill))throw new IllegalArgumentException("Tagihan tidak terdaftar.");InsuranceClaim c=new InsuranceClaim(name,percent);bill.applyInsurance(c);db.getClaims().add(c);return c;}
    void transferRoom(String rm,String targetClass)throws PatientNotFoundException,RoomNotAvailableException{
        Patient p=requireActivePatient(rm);Room target=findAvailableRoom(targetClass);if(target==null)throw new RoomNotAvailableException("Kamar tujuan tidak tersedia.");
        Room old=p.getRoom();Doctor doctor=p.getDoctor();old.discharge();p.transferTo(target);target.assignPatient(p,doctor);notifications.notifyRoomAvailable(old);
    }
    String occupancyReport(){long occupied=db.getRooms().stream().filter(Room::isOccupied).count();long total=db.getRooms().size();double pct=total==0?0:occupied*100.0/total;
        StringBuilder b=new StringBuilder("\n--- LAPORAN OCCUPANCY HARIAN ---\n");
        b.append("Tanggal laporan: ").append(LocalDate.now()).append("\n");
        b.append("Total kamar: ").append(total).append("\nTerisi: ").append(occupied).append("\nKosong: ").append(total-occupied).append(String.format("\nOccupancy rate: %.2f%%%n",pct));
        Map<String,long[]> byClass=new TreeMap<>();for(Room r:db.getRooms()){long[] v=byClass.computeIfAbsent(r.getRoomClass(),k->new long[2]);v[0]++;if(r.isOccupied())v[1]++;}
        byClass.forEach((k,v)->b.append(String.format("%-10s %d/%d terisi%n",k,v[1],v[0])));return b.toString();
    }
    String revenueReport(){Map<String,Double> totals=new LinkedHashMap<>();for(Bill bill:db.getBills())for(BillItem i:bill.getItems())totals.merge(i.getCategory(),i.getAmount(),Double::sum);
        StringBuilder b=new StringBuilder("\n--- LAPORAN PENDAPATAN PER KATEGORI ---\n");
        b.append("Tanggal laporan: ").append(LocalDate.now()).append("\n");
        double total=0;for(var e:totals.entrySet()){b.append(String.format("%-18s Rp %,.0f%n",e.getKey(),e.getValue()));total+=e.getValue();}
        b.append(String.format("TOTAL PENDAPATAN    Rp %,.0f%n",total));return b.toString();
    }
    String iterateDailyRecords(String rm)throws PatientNotFoundException{Patient p=db.findPatient(rm);if(p==null)throw new PatientNotFoundException("Pasien tidak ditemukan.");StringBuilder b=new StringBuilder("\n--- ITERASI DAILY RECORD ---\n");Iterator<DailyRecord> it=p.dailyRecordIterator();if(!it.hasNext())return b.append("Belum ada catatan.\n").toString();while(it.hasNext())b.append(it.next().getSummary()).append("\n");return b.toString();}
    List<Patient> getOccupants(){return Collections.unmodifiableList(db.getPatients());}List<Patient> getPatientHistory(){return Collections.unmodifiableList(db.getPatientHistory());}
    List<Room> getRooms(){return Collections.unmodifiableList(db.getRooms());}List<Doctor> getDoctors(){return Collections.unmodifiableList(db.getDoctors());}List<Nurse> getNurses(){return Collections.unmodifiableList(db.getNurses());}
    List<Bill> getBills(){return Collections.unmodifiableList(db.getBills());}List<InsuranceClaim> getClaims(){return Collections.unmodifiableList(db.getClaims());}RoomNotificationService getNotificationService(){return notifications;}
    private Patient requireActivePatient(String rm)throws PatientNotFoundException{Patient p=db.findPatientActive(rm);if(p==null)throw new PatientNotFoundException("Pasien aktif dengan RM "+rm+" tidak ditemukan.");return p;}
}
