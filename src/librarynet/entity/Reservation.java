package librarynet.entity;
import java.time.LocalDate;
public class Reservation {
 private int id,bookId,memberId; private String status; private LocalDate request,expiry;
 public Reservation(int id,int b,int m,LocalDate r,String s,LocalDate e){this.id=id;bookId=b;memberId=m;request=r;status=s;expiry=e;}
 public static Reservation fromCsv(String s){String[]p=s.split(",",-1);return new Reservation(Integer.parseInt(p[0]),Integer.parseInt(p[1]),Integer.parseInt(p[2]),LocalDate.parse(p[3]),p[4],LocalDate.parse(p[5]));}
 public static Reservation create(int id,int b,int m){LocalDate n=LocalDate.now();return new Reservation(id,b,m,n,"ACTIVE",n.plusDays(3));}
 public void cancel(){status="CANCELLED";} public int getId(){return id;} public int getMemberId(){return memberId;}
 public String details(){return "Reservation "+id+" | book="+bookId+" | member="+memberId+" | "+status+" | expires="+expiry;}
}
