import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/** Lightweight HTTP server for the browser interface. No external dependencies required. */
public class WebMain {
  private static final Database db = new Database();
  private static final HospitalService service;
  static { db.seed(); service = new HospitalService(db); }
  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(System.getProperty("port", "8080"));
    Path web = Paths.get(System.getProperty("web.dir", "web")).toAbsolutePath();
    HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
    server.createContext("/api/", WebMain::api);
    server.createContext("/", ex -> serveStatic(ex, web));
    server.setExecutor(null); server.start();
    System.out.println("Hospital Management System running at http://localhost:" + port);
    System.out.println("Website folder: " + web);
  }
  private static void api(HttpExchange ex) throws IOException {
    ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
    ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
    ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    if (ex.getRequestMethod().equals("OPTIONS")) { send(ex, 204, ""); return; }
    try {
      String path=ex.getRequestURI().getPath(); Map<String,String> p=params(ex);
      if (path.equals("/api/dashboard") && ex.getRequestMethod().equals("GET")) { send(ex,200,dashboard()); return; }
      if (!ex.getRequestMethod().equals("POST")) { send(ex,405,"{\"error\":\"Method not allowed\"}"); return; }
      String msg="Berhasil";
      switch(path) {
        case "/api/rooms": service.registerRoom(req(p,"number"),req(p,"roomClass"),num(p,"rate")); msg="Kamar berhasil didaftarkan"; break;
        case "/api/admit": { Patient x=service.admitPatient(req(p,"rm"),req(p,"name"),(int)num(p,"age"),req(p,"roomClass"),req(p,"doctorId")); msg="Pasien "+x.getName()+" berhasil masuk ke kamar "+x.getRoom().getNumber(); break; }
        case "/api/nurse": service.assignNurse(req(p,"rm"),req(p,"nurseId"),req(p,"shift")); msg="Perawat berhasil ditugaskan"; break;
        case "/api/record": service.addDailyRecord(req(p,"rm"),new DailyRecord(LocalDate.now(),num(p,"sys"),num(p,"dia"),num(p,"temp"),num(p,"pulse"),req(p,"notes"))); msg="Catatan kondisi tersimpan"; break;
        case "/api/action": service.addMedicalAction(req(p,"rm"),req(p,"name"),num(p,"cost")); msg="Tindakan medis tersimpan"; break;
        case "/api/medication": service.addMedication(req(p,"rm"),req(p,"name"),num(p,"cost")); msg="Obat/infus tersimpan"; break;
        case "/api/lab": service.addLabRequest(req(p,"rm"),req(p,"test")); msg="Permintaan laboratorium dibuat"; break;
        case "/api/lab-result": service.recordLatestLabResult(req(p,"rm"),req(p,"result")); msg="Hasil laboratorium tersimpan"; break;
        case "/api/transfer": service.transferRoom(req(p,"rm"),req(p,"roomClass")); msg="Pasien berhasil dipindahkan"; break;
        case "/api/discharge": { Bill b=service.discharge(req(p,"rm")); msg="Pasien selesai rawat inap. Total tagihan: Rp "+String.format("%,.0f",b.getTotal()); break; }
        case "/api/insurance": { int i=(int)num(p,"billIndex"); if(i<0||i>=service.getBills().size())throw new IllegalArgumentException("Tagihan tidak ditemukan"); InsuranceClaim c=service.applyInsurance(service.getBills().get(i),req(p,"name"),num(p,"percent")); msg="Asuransi menanggung Rp "+String.format("%,.0f",c.getCoveredAmount())+"; sisa Rp "+String.format("%,.0f",c.getRemainingAmount()); break; }
        default: send(ex,404,"{\"error\":\"Endpoint tidak ditemukan\"}"); return;
      }
      send(ex,200,"{\"message\":"+q(msg)+",\"dashboard\":"+dashboard()+"}");
    } catch(Exception e) { send(ex,400,"{\"error\":"+q(e.getMessage()==null?"Terjadi kesalahan":e.getMessage())+"}"); }
  }
  private static String dashboard() {
    StringBuilder s=new StringBuilder("{\"rooms\":["); boolean first=true;
    for(Room r:service.getRooms()){if(!first)s.append(',');first=false;s.append("{\"number\":").append(q(r.getNumber())).append(",\"roomClass\":").append(q(r.getRoomClass())).append(",\"rate\":").append(r.getNightlyRate()).append(",\"occupied\":").append(r.isOccupied()).append(",\"patient\":").append(q(r.getPatient()==null?"":r.getPatient().getName())).append('}');}
    s.append("],\"patients\":[");first=true;for(Patient p:service.getOccupants()){if(!first)s.append(',');first=false;s.append(patient(p));}
    s.append("],\"history\":[");first=true;for(Patient p:service.getPatientHistory()){if(!first)s.append(',');first=false;s.append(patient(p));}
    s.append("],\"doctors\":[");first=true;for(Doctor d:service.getDoctors()){if(!first)s.append(',');first=false;s.append("{\"id\":").append(q(d.getId())).append(",\"name\":").append(q(d.getName())).append(",\"specialty\":").append(q(d.getSpecialty())).append('}');}
    s.append("],\"nurses\":[");first=true;for(Nurse n:service.getNurses()){if(!first)s.append(',');first=false;s.append("{\"id\":").append(q(n.getId())).append(",\"name\":").append(q(n.getName())).append('}');}
    s.append("],\"bills\":[");first=true;for(Bill b:service.getBills()){if(!first)s.append(',');first=false;s.append("{\"patient\":").append(q(b.getPatient().getName())).append(",\"rm\":").append(q(b.getPatient().getMedicalRecordNumber())).append(",\"total\":").append(b.getTotal()).append(",\"covered\":").append(b.getInsuranceCovered()).append(",\"remaining\":").append(b.getRemaining()).append('}');}
    long occupied=service.getRooms().stream().filter(Room::isOccupied).count();s.append("],\"stats\":{\"rooms\":").append(service.getRooms().size()).append(",\"occupied\":").append(occupied).append(",\"available\":").append(service.getRooms().size()-occupied).append(",\"patients\":").append(service.getOccupants().size()).append("},\"occupancy\":").append(q(service.occupancyReport())).append(",\"revenue\":").append(q(service.revenueReport())).append(",\"notifications\":[");
    // Feature 17: include every room that is currently vacant, even before a discharge event.
    first=true;
    for(Room r:service.getRooms()) if(!r.isOccupied()){
      if(!first)s.append(','); first=false;
      s.append(q("[KAMAR TERSEDIA] Kamar "+r.getNumber()+" ("+r.getRoomClass()+") tersedia untuk pasien baru."));
    }
    // Preserve Observer logs for rooms that became vacant after discharge or transfer.
    for(String n:service.getNotificationService().getLogs()){
      if(!first)s.append(','); first=false; s.append(q(n));
    }
    return s.append("]}").toString();
  }
  private static String patient(Patient p){return "{\"rm\":"+q(p.getMedicalRecordNumber())+",\"name\":"+q(p.getName())+",\"age\":"+p.getAge()+",\"room\":"+q(p.getRoom()==null?"-":p.getRoom().getNumber())+",\"doctor\":"+q(p.getDoctor()==null?"-":p.getDoctor().getName())+",\"admission\":"+q(String.valueOf(p.getAdmissionDate()))+",\"discharge\":"+q(String.valueOf(p.getDischargeDate()))+"}";}
  private static Map<String,String> params(HttpExchange ex)throws IOException{String body=new String(ex.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);Map<String,String> m=new HashMap<>();for(String pair:body.split("&")){if(pair.isEmpty())continue;String[] a=pair.split("=",2);m.put(URLDecoder.decode(a[0],StandardCharsets.UTF_8),a.length>1?URLDecoder.decode(a[1],StandardCharsets.UTF_8):"");}return m;}
  private static String req(Map<String,String> p,String k){String v=p.get(k);if(v==null||v.isBlank())throw new IllegalArgumentException(k+" wajib diisi");return v;}
  private static double num(Map<String,String> p,String k){try{return Double.parseDouble(req(p,k));}catch(NumberFormatException e){throw new IllegalArgumentException(k+" harus berupa angka");}}
  private static String q(String v){if(v==null)return "null";return "\""+v.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r")+"\"";}
  private static void send(HttpExchange ex,int status,String body)throws IOException{byte[] b=body.getBytes(StandardCharsets.UTF_8);ex.getResponseHeaders().set("Content-Type","application/json; charset=utf-8");ex.sendResponseHeaders(status,b.length);try(OutputStream os=ex.getResponseBody()){os.write(b);}}
  private static void serveStatic(HttpExchange ex,Path root)throws IOException{String path=ex.getRequestURI().getPath();if(path.equals("/"))path="/index.html";Path file=root.resolve(path.substring(1)).normalize();if(!file.startsWith(root)||!Files.exists(file)||Files.isDirectory(file)){byte[] b="Not found".getBytes();ex.sendResponseHeaders(404,b.length);ex.getResponseBody().write(b);ex.close();return;}String type=file.toString().endsWith(".css")?"text/css":file.toString().endsWith(".js")?"application/javascript":"text/html";ex.getResponseHeaders().set("Content-Type",type+"; charset=utf-8");byte[] b=Files.readAllBytes(file);ex.sendResponseHeaders(200,b.length);try(OutputStream os=ex.getResponseBody()){os.write(b);}}
}
