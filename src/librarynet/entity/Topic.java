package librarynet.entity;
public class Topic {private int id;private String name,description;public Topic(int i,String n,String d){id=i;name=n;description=d;}public static Topic fromCsv(String s){String[]p=s.split(",",-1);return new Topic(Integer.parseInt(p[0]),p[1],p[2]);}public int getId(){return id;}public String details(){return id+" | "+name+" | "+description;}}
