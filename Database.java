import java.util.*;

/* In-memory repository. Data resets when the application is restarted. */
class Database {
    private final List<Room> rooms=new ArrayList<>();private final List<Patient> patients=new ArrayList<>();private final List<Patient> patientHistory=new ArrayList<>();
    private final List<Doctor> doctors=new ArrayList<>();private final List<Nurse> nurses=new ArrayList<>();private final List<Bill> bills=new ArrayList<>();private final List<InsuranceClaim> claims=new ArrayList<>();private final List<User> users=new ArrayList<>();
    List<Room> getRooms(){return rooms;}List<Patient> getPatients(){return patients;}List<Patient> getPatientHistory(){return patientHistory;}List<Doctor> getDoctors(){return doctors;}List<Nurse> getNurses(){return nurses;}List<Bill> getBills(){return bills;}List<InsuranceClaim> getClaims(){return claims;}List<User> getUsers(){return users;}
    Room findRoom(String n){return rooms.stream().filter(r->r.getNumber().equalsIgnoreCase(n)).findFirst().orElse(null);}
    Patient findPatientActive(String rm){return patients.stream().filter(p->p.getMedicalRecordNumber().equalsIgnoreCase(rm)).findFirst().orElse(null);}
    Patient findPatientHistory(String rm){return patientHistory.stream().filter(p->p.getMedicalRecordNumber().equalsIgnoreCase(rm)).findFirst().orElse(null);}
    Patient findPatient(String rm){Patient p=findPatientActive(rm);return p==null?findPatientHistory(rm):p;}
    Doctor findDoctor(String id){return doctors.stream().filter(d->d.getId().equalsIgnoreCase(id)).findFirst().orElse(null);}
    Nurse findNurse(String id){return nurses.stream().filter(n->n.getId().equalsIgnoreCase(id)).findFirst().orElse(null);}
    User findUser(String username){return users.stream().filter(u->u.getUsername().equalsIgnoreCase(username)).findFirst().orElse(null);}
    void seed(){if(!rooms.isEmpty())return;
        users.add(new User("admin","admin123","Administrator",UserRole.ADMIN));users.add(new User("dokter","dokter123","Dokter Demo",UserRole.DOKTER));users.add(new User("perawat","perawat123","Perawat Demo",UserRole.PERAWAT));users.add(new User("lab","lab123","Petugas Lab",UserRole.LAB));users.add(new User("kasir","kasir123","Kasir Demo",UserRole.KASIR));
        doctors.add(new Doctor("D001","dr. Janice","Penyakit Dalam"));doctors.add(new Doctor("D002","dr. Sevany","Bedah"));doctors.add(new Doctor("D003","dr. Stanley","Ortopedi"));
        nurses.add(new Nurse("N001","Suster Citra"));nurses.add(new Nurse("N002","Suster Dina"));nurses.add(new Nurse("N003","Suster Budi"));
        rooms.add(new VIPRoom("VIP-01",1000000));rooms.add(new Class1Room("K1-01",600000));rooms.add(new Class1Room("K1-02",600000));rooms.add(new Class2Room("K2-01",400000));rooms.add(new Class3Room("K3-01",250000));rooms.add(new ICURoom("ICU-01",1500000));
        Patient p=new Patient("RM001","Citra",21);p.admit(rooms.get(1),doctors.get(0));rooms.get(1).assignPatient(p,doctors.get(0));p.addNurseAssignment(new NurseAssignment(nurses.get(0),rooms.get(1),"Pagi",java.time.LocalDate.now()));patients.add(p);
    }
}
