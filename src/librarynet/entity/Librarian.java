package librarynet.entity;
public class Librarian {private int id;private String name,email,designation;public Librarian(int i,String n,String e,String d){id=i;name=n;email=e;designation=d;}public String details(){return id+" | "+name+" | "+email+" | "+designation;}}
