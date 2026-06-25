package librarynet.dsa;

import java.util.*;
import librarynet.entity.*;

public class LibraryAlgorithms {
    public static class BTreeIndex {
        private final TreeMap<Integer, Book> index = new TreeMap<Integer, Book>();
        public void put(Book book) { index.put(book.getId(), book); }
        public Book get(int id) { return index.get(id); }
        public void remove(int id) { index.remove(id); }
    }

    public static class RangeIndex {
        private final TreeMap<Integer, List<Book>> years = new TreeMap<Integer, List<Book>>();
        private final Map<String, List<Book>> categories = new HashMap<String, List<Book>>();
        public void add(Book b) {
            if (!years.containsKey(b.getYear())) years.put(b.getYear(), new ArrayList<Book>());
            years.get(b.getYear()).add(b);
            String k = b.getCategory().toLowerCase();
            if (!categories.containsKey(k)) categories.put(k, new ArrayList<Book>());
            categories.get(k).add(b);
        }
        public List<Book> years(int from, int to) {
            List<Book> out = new ArrayList<Book>();
            for (List<Book> list : years.subMap(from, true, to, true).values()) out.addAll(list);
            return out;
        }
        public List<Book> category(String name) {
            List<Book> list = categories.get(name.toLowerCase());
            return list == null ? new ArrayList<Book>() : new ArrayList<Book>(list);
        }
    }

    public static class SegmentTree {
        private int[] tree; private int n;
        public SegmentTree(int[] a){n=a.length;tree=new int[Math.max(4,n*4)];build(a,1,0,n-1);}
        private void build(int[]a,int node,int l,int r){if(l==r){tree[node]=a[l];return;}int m=(l+r)/2;build(a,node*2,l,m);build(a,node*2+1,m+1,r);tree[node]=tree[node*2]+tree[node*2+1];}
        public int sum(int ql,int qr){return sum(1,0,n-1,ql,qr);}
        private int sum(int node,int l,int r,int ql,int qr){if(qr<l||r<ql)return 0;if(ql<=l&&r<=qr)return tree[node];int m=(l+r)/2;return sum(node*2,l,m,ql,qr)+sum(node*2+1,m+1,r,ql,qr);}
    }

    public static class FenwickTree {
        private int[] bit; public FenwickTree(int n){bit=new int[n+1];}
        public void add(int i,int v){while(i<bit.length){bit[i]+=v;i+=i&-i;}}
        public int sum(int i){int s=0;while(i>0){s+=bit[i];i-=i&-i;}return s;}
    }

    public static class KnowledgeGraph {
        private final Map<Integer,List<Edge>> g=new HashMap<Integer,List<Edge>>(); private final List<Edge> edges=new ArrayList<Edge>(); private boolean directed;
        public KnowledgeGraph(boolean d){directed=d;}
        public void add(int a,int b,int w){addOne(a,b,w);edges.add(new Edge(a,b,w));if(!directed)addOne(b,a,w);}
        private void addOne(int a,int b,int w){if(!g.containsKey(a))g.put(a,new ArrayList<Edge>());if(!g.containsKey(b))g.put(b,new ArrayList<Edge>());g.get(a).add(new Edge(a,b,w));}
        public List<Integer> bfs(int start,int limit){List<Integer>o=new ArrayList<Integer>();if(!g.containsKey(start)){o.add(start);return o;}Queue<Integer>q=new LinkedList<Integer>();Set<Integer>s=new HashSet<Integer>();q.add(start);s.add(start);while(!q.isEmpty()&&o.size()<limit){int x=q.remove();o.add(x);for(Edge e:g.get(x))if(s.add(e.to))q.add(e.to);}return o;}
        public List<Integer> dfs(int start,int limit){List<Integer>o=new ArrayList<Integer>();dfs(start,new HashSet<Integer>(),o,limit);return o;}
        private void dfs(int x,Set<Integer>s,List<Integer>o,int n){if(o.size()>=n||!s.add(x))return;o.add(x);if(g.containsKey(x))for(Edge e:g.get(x))dfs(e.to,s,o,n);}
        public boolean cycle(){Set<Integer>a=new HashSet<Integer>(),b=new HashSet<Integer>();for(int x:g.keySet())if(cycle(x,a,b))return true;return false;}
        private boolean cycle(int x,Set<Integer>a,Set<Integer>b){if(b.contains(x))return false;if(!a.add(x))return true;for(Edge e:g.get(x))if(cycle(e.to,a,b))return true;a.remove(x);b.add(x);return false;}
        public Map<Integer,Integer> dijkstra(int source){Map<Integer,Integer>d=new HashMap<Integer,Integer>();for(int x:g.keySet())d.put(x,100000000);d.put(source,0);PriorityQueue<int[]>q=new PriorityQueue<int[]>(new Comparator<int[]>(){public int compare(int[]a,int[]b){return a[1]-b[1];}});q.add(new int[]{source,0});while(!q.isEmpty()){int[]c=q.remove();if(c[1]!=d.get(c[0]))continue;for(Edge e:g.get(c[0])){int nd=c[1]+e.w;if(nd<d.get(e.to)){d.put(e.to,nd);q.add(new int[]{e.to,nd});}}}return d;}
        public List<Integer> topological(){Map<Integer,Integer>in=new HashMap<Integer,Integer>();for(int x:g.keySet())in.put(x,0);for(List<Edge>l:g.values())for(Edge e:l)in.put(e.to,in.get(e.to)+1);Queue<Integer>q=new LinkedList<Integer>();for(int x:in.keySet())if(in.get(x)==0)q.add(x);List<Integer>o=new ArrayList<Integer>();while(!q.isEmpty()){int x=q.remove();o.add(x);for(Edge e:g.get(x)){in.put(e.to,in.get(e.to)-1);if(in.get(e.to)==0)q.add(e.to);}}return o;}
        private static class Edge{int from,to,w;Edge(int a,int b,int c){from=a;to=b;w=c;}}
    }

    public static List<Book> sortTitle(List<Book> books){List<Book>x=new ArrayList<Book>(books);Collections.sort(x,new Comparator<Book>(){public int compare(Book a,Book b){return a.getTitle().compareToIgnoreCase(b.getTitle());}});return x;}
    public static List<Book> sortPopularity(List<Book> books){List<Book>x=new ArrayList<Book>(books);Collections.sort(x,new Comparator<Book>(){public int compare(Book a,Book b){return b.getPopularity()-a.getPopularity();}});return x;}
    public static List<Book> topBorrowed(List<Book> books,int n){List<Book>x=new ArrayList<Book>(books);Collections.sort(x,new Comparator<Book>(){public int compare(Book a,Book b){return b.getBorrowCount()-a.getBorrowCount();}});return x.subList(0,Math.min(n,x.size()));}
    public static List<ActivitySlot> activitySelection(List<ActivitySlot>a){List<ActivitySlot>x=new ArrayList<ActivitySlot>(a);Collections.sort(x,new Comparator<ActivitySlot>(){public int compare(ActivitySlot p,ActivitySlot q){return p.end-q.end;}});List<ActivitySlot>o=new ArrayList<ActivitySlot>();int end=-1;for(ActivitySlot s:x)if(s.start>=end){o.add(s);end=s.end;}return o;}
    public static double fractional(List<WeightedItem>items,int capacity){List<WeightedItem>x=new ArrayList<WeightedItem>(items);Collections.sort(x,new Comparator<WeightedItem>(){public int compare(WeightedItem a,WeightedItem b){return Double.compare((double)b.value/b.weight,(double)a.value/a.weight);}});double total=0;for(WeightedItem i:x){int take=Math.min(capacity,i.weight);total+=take*((double)i.value/i.weight);capacity-=take;if(capacity==0)break;}return total;}
    public static int knapsack(List<WeightedItem>items,int cap){int[]d=new int[cap+1];for(WeightedItem i:items)for(int c=cap;c>=i.weight;c--)d[c]=Math.max(d[c],d[c-i.weight]+i.value);return d[cap];}
    public static int lis(int[]a){int[]t=new int[a.length];int n=0;for(int v:a){int i=Arrays.binarySearch(t,0,n,v);if(i<0)i=-(i+1);t[i]=v;if(i==n)n++;}return n;}
}
