
import java.io.*;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;


class Book implements Comparable<Book>, Serializable {
    int id;
    String title, author, category;
    double price;
    boolean available = true;

    Book(int id, String title, String author, String category, double price) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.price = price;
    }

    public int compareTo(Book b) {
        return Integer.compare(id, b.id);
    }

    public String toString() {
        return id + " | " + title + " | " + author + " | "
                + category + " | Rs." + price
                + (available ? " | Available" : " | Issued");
    }
}


class Member implements Serializable {
    int id;
    String name;
    List<Book> issuedBooks = new ArrayList<>();

    Member(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public String toString() {
        return id + " | " + name;
    }
}


class Repository<T> implements Serializable {
    Map<Integer, T> items = new LinkedHashMap<>();

    void add(int id, T item) {
        items.put(id, item);
    }

    T findById(int id) {
        return items.get(id);
    }

    Collection<T> getAll() {
        return items.values();
    }
}


class Library implements Serializable {
    List<Book> books = new ArrayList<>();
    Map<Integer, Book> bookMap = new HashMap<>();
    Set<Integer> bookIds = new HashSet<>();

    Repository<Member> members = new Repository<>();

    Map<Integer, Queue<Integer>> waitingList = new HashMap<>();
    LinkedList<String> activityLog = new LinkedList<>();

 
    void activity(String message) {
        activityLog.addFirst(message);
        if (activityLog.size() > 10)
            activityLog.removeLast();
    }

 
    void addBook(Book b) {
        if (!bookIds.add(b.id)) {
            System.out.println("Book ID already exists!");
            return;
        }

        books.add(b);
        bookMap.put(b.id, b);
        activity("Added book: " + b.title);
        System.out.println("Book added successfully!");
    }


    void removeBook(int id) {
        Book b = bookMap.get(id);

        if (b == null || !b.available) {
            System.out.println("Book not found or currently issued!");
            return;
        }

        Iterator<Book> it = books.iterator();
        while (it.hasNext()) {
            if (it.next().id == id) {
                it.remove();
                break;
            }
        }

        bookMap.remove(id);
        bookIds.remove(id);
        waitingList.remove(id);
        activity("Removed book: " + b.title);
        System.out.println("Book removed!");
    }

   
    void showBooks() {
        if (books.isEmpty()) {
            System.out.println("No books available!");
            return;
        }

        Vector<Book> bookList = new Vector<>(books);
        bookList.forEach(System.out::println);

   
        ListIterator<Book> it = books.listIterator();
        while (it.hasNext())
            it.next();

        System.out.println("Backward navigation:");
        while (it.hasPrevious())
            System.out.println(it.previous().title);
    }

 
    void addMember(Member m) {
        if (members.findById(m.id) != null) {
            System.out.println("Member ID already exists!");
            return;
        }

        members.add(m.id, m);
        activity("Added member: " + m.name);
        System.out.println("Member added successfully!");
    }

  
    void showMembers() {
        members.getAll().forEach(System.out::println);
    }

  
    void issueBook(int bid, int mid) {
        Book b = bookMap.get(bid);
        Member m = members.findById(mid);

        if (b == null || m == null) {
            System.out.println("Invalid book or member ID!");
            return;
        }

        if (m.issuedBooks.contains(b)) {
            System.out.println("Member already has this book!");
            return;
        }

        if (!b.available) {
            Queue<Integer> q = waitingList.computeIfAbsent(
                    bid, k -> new LinkedList<>());

            if (q.contains(mid))
                System.out.println("Already in waiting list!");
            else {
                q.offer(mid);
                System.out.println("Book unavailable. Added to waiting list.");
            }
            return;
        }

        b.available = false;
        m.issuedBooks.add(b);
        activity(m.name + " issued " + b.title);
        System.out.println("Book issued successfully!");
    }

    
    void returnBook(int bid, int mid) {
        Book b = bookMap.get(bid);
        Member m = members.findById(mid);

        if (b == null || m == null || !m.issuedBooks.contains(b)) {
            System.out.println("Invalid return details!");
            return;
        }

        m.issuedBooks.remove(b);
        activity(m.name + " returned " + b.title);

        Queue<Integer> q = waitingList.get(bid);

        while (q != null && !q.isEmpty()) {
            Member next = members.findById(q.poll());

            if (next != null && !next.issuedBooks.contains(b)) {
                b.available = false;
                next.issuedBooks.add(b);
                activity(next.name + " received " + b.title);
                System.out.println("Book returned and issued to " + next.name);
                return;
            }
        }

        b.available = true;
        System.out.println("Book returned successfully!");
    }

    
    void search(String key) {
        Predicate<Book> p = b ->
                b.title.toLowerCase().contains(key.toLowerCase())
                || b.author.toLowerCase().contains(key.toLowerCase())
                || b.category.toLowerCase().contains(key.toLowerCase());

        books.stream().filter(p).forEach(System.out::println);
    }

    
    void sortBooks(int choice) {
        List<Book> list = new ArrayList<>(books);

        if (choice == 1)
            list.sort(Comparator.comparing(b -> b.title));
        else if (choice == 2)
            list.sort(Comparator.comparingDouble(
                    (Book b) -> b.price).reversed());
        else if (choice == 3)
            list.sort(Comparator.comparing(b -> b.author));
        else
            Collections.sort(list);

        list.forEach(System.out::println);
    }

   
    void reports() {
        System.out.println("\nBooks per Category:");

        Map<String, Integer> counts = books.stream()
                .collect(Collectors.groupingBy(
                        b -> b.category,
                        TreeMap::new,
                        Collectors.summingInt(b -> 1)));

        counts.forEach((k, v) -> System.out.println(k + " : " + v));

       
        Set<String> categories = new TreeSet<>();
        books.forEach(b -> categories.add(b.category));

        System.out.println("\nCategories: " + categories);

       
        double total = books.stream()
                .mapToDouble(b -> b.price).sum();

        System.out.println("Total Value: Rs." + total);

       
        PriorityQueue<Book> pq = new PriorityQueue<>(
                Comparator.comparingDouble((Book b) -> b.price).reversed());

        pq.addAll(books);

        if (!pq.isEmpty())
            System.out.println("Most Expensive Book: " + pq.peek());

        
        System.out.println("\nIssued Books:");

        for (Member m : members.getAll()) {
            if (!m.issuedBooks.isEmpty()) {
                System.out.println(m.name + " : " + m.issuedBooks);
            }
        }

        System.out.println("\nRecent Activities:");
        activityLog.forEach(System.out::println);
    }

    
    void exportReport() {
        try (BufferedWriter w = new BufferedWriter(
                new FileWriter("report.txt"))) {

            for (Member m : members.getAll()) {
                for (Book b : m.issuedBooks) {
                    w.write("Member: " + m.name + " | Book: " + b.title);
                    w.newLine();
                }
            }

            System.out.println("Report exported to report.txt!");

        } catch (IOException e) {
            System.out.println("File error!");
        }
    }
}


public class main {
    static Scanner sc = new Scanner(System.in);

    
    static void save(Library l) {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream("library.dat"))) {
            out.writeObject(l);
            System.out.println("Data saved successfully!");
        } catch (IOException e) {
            System.out.println("Save error!");
        }
    }

    
    static Library load() {
        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream("library.dat"))) {
            System.out.println("Previous data loaded!");
            return (Library) in.readObject();
        } catch (Exception e) {
            System.out.println("Starting new library!");
            return new Library();
        }
    }

    public static void main(String[] args) {
        Library l = load();
        int ch;

        do {
            System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Book");
            System.out.println("2. Add Member");
            System.out.println("3. Issue Book");
            System.out.println("4. Return Book");
            System.out.println("5. View Books");
            System.out.println("6. Search Books");
            System.out.println("7. Sort Books");
            System.out.println("8. Reports");
            System.out.println("9. Export Report");
            System.out.println("10. Remove Book");
            System.out.println("11. View Members");
            System.out.println("0. Save and Exit");

            System.out.print("Enter choice: ");
            ch = Integer.parseInt(sc.nextLine());

            switch (ch) {
                case 1:
                    System.out.print("ID: ");
                    int id = Integer.parseInt(sc.nextLine());
                    System.out.print("Title: ");
                    String t = sc.nextLine();
                    System.out.print("Author: ");
                    String a = sc.nextLine();
                    System.out.print("Category: ");
                    String c = sc.nextLine();
                    System.out.print("Price: ");
                    double p = Double.parseDouble(sc.nextLine());
                    l.addBook(new Book(id, t, a, c, p));
                    break;

                case 2:
                    System.out.print("Member ID: ");
                    int mid = Integer.parseInt(sc.nextLine());
                    System.out.print("Member Name: ");
                    l.addMember(new Member(mid, sc.nextLine()));
                    break;

                case 3:
                    System.out.print("Book ID: ");
                    int bi = Integer.parseInt(sc.nextLine());
                    System.out.print("Member ID: ");
                    l.issueBook(bi, Integer.parseInt(sc.nextLine()));
                    break;

                case 4:
                    System.out.print("Book ID: ");
                    int rb = Integer.parseInt(sc.nextLine());
                    System.out.print("Member ID: ");
                    l.returnBook(rb, Integer.parseInt(sc.nextLine()));
                    break;

                case 5:
                    l.showBooks();
                    break;

                case 6:
                    System.out.print("Enter search keyword: ");
                    l.search(sc.nextLine());
                    break;

                case 7:
                    System.out.println("1.Title  2.Price  3.Author  4.ID");
                    l.sortBooks(Integer.parseInt(sc.nextLine()));
                    break;

                case 8:
                    l.reports();
                    break;

                case 9:
                    l.exportReport();
                    break;

                case 10:
                    System.out.print("Enter Book ID: ");
                    l.removeBook(Integer.parseInt(sc.nextLine()));
                    break;

                case 11:
                    l.showMembers();
                    break;

                case 0:
                    save(l);
                    System.out.println("Thank you!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (ch != 0);

        sc.close();
    }
}
