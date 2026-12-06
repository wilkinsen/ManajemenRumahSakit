import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.util.Iterator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HospitalManagementTest {
    private Database db; private HospitalService service;
    @BeforeEach void setUp(){db=new Database();db.seed();service=new HospitalService(db);}
    @Test void roomRegistrationWorks(){Room r=service.registerRoom("K1-03","1",600000);assertEquals("Kelas 1",r.getRoomClass());assertFalse(r.isOccupied());}
    @Test void duplicateRoomIsRejected(){assertThrows(IllegalArgumentException.class,()->service.registerRoom("K1-01","1",500000));}
    @Test void admissionAssignsPatientAndDoctor()throws Exception{Patient p=service.admitPatient("RM002","Dina",22,"VIP","D001");assertEquals("VIP",p.getRoom().getRoomClass());assertEquals("D001",p.getDoctor().getId());}
    @Test void admissionFailsWhenRoomUnavailable()throws Exception{service.admitPatient("RM002","Dina",22,"Kelas 1","D001");assertThrows(RoomNotAvailableException.class,()->service.admitPatient("RM003","Eka",23,"Kelas 1","D001"));}
    @Test void nurseCanBeAssigned()throws Exception{service.assignNurse("RM001","N001","Pagi");assertEquals(2,db.findPatientActive("RM001").getNurseAssignments().size());}
    @Test void dailyRecordIteratorTraversesAllRecords()throws Exception{service.addDailyRecord("RM001",new DailyRecord(LocalDate.now(),120,80,36.7,80,"Stabil"));service.addDailyRecord("RM001",new DailyRecord(LocalDate.now(),118,78,36.6,78,"Baik"));Iterator<DailyRecord> it=db.findPatientActive("RM001").dailyRecordIterator();int count=0;while(it.hasNext()){it.next();count++;}assertEquals(2,count);}
    @Test void medicalActionAndMedicationAreAccepted()throws Exception{service.addMedicalAction("RM001","Visite dokter",150000);service.addMedication("RM001","Infus",75000);assertEquals(825000,service.calculateDailyCost("RM001"),0.001);}
    @Test void negativeCostIsRejected(){assertThrows(IllegalArgumentException.class,()->new MedicalAction("Operasi",-1));}
    @Test void labRequestCanBeCompleted()throws Exception{service.addLabRequest("RM001","Darah lengkap");service.recordLatestLabResult("RM001","Normal");LaboratoryRequest lab=db.findPatientActive("RM001").getLaboratoryRequests().get(0);assertEquals("SELESAI",lab.getStatus());assertEquals("Normal",lab.getResult());}
    @Test void transferChangesRoomAndNotifiesAvailability()throws Exception{String old=db.findPatientActive("RM001").getRoom().getNumber();service.transferRoom("RM001","Kelas 2");assertEquals("Kelas 2",db.findPatientActive("RM001").getRoom().getRoomClass());assertFalse(db.findRoom(old).isOccupied());assertEquals(1,service.getNotificationService().getLogs().size());}
    @Test void dischargeCreatesBillAndMovesPatientToHistory()throws Exception{Bill bill=service.discharge("RM001");assertTrue(bill.getTotal()>0);assertNull(db.findPatientActive("RM001"));assertNotNull(db.findPatientHistory("RM001"));assertEquals(1,service.getBills().size());}
    @Test void insuranceCalculationIsCorrect()throws Exception{Bill bill=service.discharge("RM001");InsuranceClaim claim=service.applyInsurance(bill,"Asuransi Sehat",80);assertEquals(bill.getTotal()*0.8,claim.getCoveredAmount(),0.001);assertEquals(bill.getTotal()*0.2,claim.getRemainingAmount(),0.001);}
    @Test void occupancyReportContainsTotals(){assertTrue(service.occupancyReport().contains("Total kamar: 6"));}
    @Test void revenueReportContainsDischargedBill()throws Exception{service.discharge("RM001");assertTrue(service.revenueReport().contains("TOTAL PENDAPATAN"));}
    @Test void formattedBillShowsCategorySubtotalAndGrandTotal()throws Exception{
        service.addMedicalAction("RM001","Visite dokter",150000);
        Bill bill=service.discharge("RM001");
        String printed=bill.formatted();
        assertTrue(printed.contains("[KAMAR]"));
        assertTrue(printed.contains("Subtotal Kamar"));
        assertTrue(printed.contains("TOTAL TAGIHAN"));
    }
    @Test void occupancyReportShowsReportDate(){
        assertTrue(service.occupancyReport().contains("Tanggal laporan: "+LocalDate.now()));
    }
    @Test void revenueReportBreaksDownCategories()throws Exception{
        service.addMedicalAction("RM001","Visite dokter",150000);
        service.discharge("RM001");
        String report=service.revenueReport();
        assertTrue(report.contains("Kamar"));
        assertTrue(report.contains("Tindakan"));
        assertTrue(report.contains("TOTAL PENDAPATAN"));
    }
    @Test void authenticationAcceptsSeededAdmin(){assertEquals(UserRole.ADMIN,new AuthenticationService(db).login("admin","admin123").getRole());}
    @Test void authenticationRejectsWrongPassword(){assertThrows(SecurityException.class,()->new AuthenticationService(db).login("admin","wrong"));}
}
