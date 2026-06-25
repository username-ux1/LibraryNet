package librarynet.entity;
public class Journal {private int id,year;private String title,editor,issn,publisher;public Journal(int i,String t,String e,String n,int y,String p){id=i;title=t;editor=e;issn=n;year=y;publisher=p;}public String details(){return id+" | "+title+" | editor="+editor+" | ISSN="+issn+" | "+year+" | "+publisher;}}
