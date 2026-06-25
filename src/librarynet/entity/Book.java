package librarynet.entity;
public class Book {
 private int id,year,popularity,borrowCount; private String title,author,category,isbn,publisher,language;
 public Book(int id,String title,String author,String category,int year,String isbn,String publisher,String language,int popularity,int borrowCount){this.id=id;this.title=title;this.author=author;this.category=category;this.year=year;this.isbn=isbn;this.publisher=publisher;this.language=language;this.popularity=popularity;this.borrowCount=borrowCount;}
 public static Book fromCsv(String s){String[]p=s.split(",",-1);return new Book(Integer.parseInt(p[0]),p[1],p[2],p[3],Integer.parseInt(p[4]),p[5],p[6],p[7],Integer.parseInt(p[8]),Integer.parseInt(p[9]));}
 public String csv(){return id+","+title+","+author+","+category+","+year+","+isbn+","+publisher+","+language+","+popularity+","+borrowCount;}
 public String details(){return id+" | "+title+" | "+author+" | "+category+" | "+year+" | ISBN="+isbn+" | borrows="+borrowCount;}
 public int getId(){return id;} public int getYear(){return year;} public int getPopularity(){return popularity;} public int getBorrowCount(){return borrowCount;} public String getTitle(){return title;} public String getAuthor(){return author;} public String getCategory(){return category;} public String getIsbn(){return isbn;} public void borrowed(){borrowCount++;}
}
