package librarynet.service;
import java.util.*;import librarynet.entity.*;
public class MemberService {private List<Member>members;private Map<Integer,Member>map=new HashMap<Integer,Member>();public MemberService(List<Member>m){members=m;for(Member x:m)map.put(x.getId(),x);}public Member get(int id){return map.get(id);}public int count(){return members.size();}public void add(Member m){members.add(m);map.put(m.getId(),m);}public boolean delete(int id){Member m=map.remove(id);return m!=null&&members.remove(m);}}
