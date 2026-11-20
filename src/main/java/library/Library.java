package library;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Library {

    private Map<String, Book> books = new HashMap<>();
    private Map<String, Copy> copies = new HashMap<>();
    private Map<String, Member> members = new HashMap<>();
    private List<Loan> loans = new ArrayList<>();

    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
    }

    public void addCopy(String isbn, String inventoryNumber) {
        Book book = books.get(isbn);

        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }

        copies.put(inventoryNumber, new Copy(inventoryNumber, book));
    }

    public void registerMember(Member member) {
        members.put(member.getNumber(), member);
    }

    public Copy findCopy(String inventoryNumber) {
        return copies.get(inventoryNumber);
    }

    public Loan lend(String memberNumber, String inventoryNumber, LocalDate today) {
        Member member = members.get(memberNumber);
        Copy copy = copies.get(inventoryNumber);

        if (member == null || copy == null) {
            throw new IllegalArgumentException("Member or copy not found");
        }

        if (!copy.isAvailable()) {
            throw new IllegalStateException("Copy is not available");
        }

        long activeLoans = loans.stream()
                .filter(Loan::isOpen)
                .filter(loan -> loan.getMember().getNumber().equals(memberNumber))
                .count();

        if (activeLoans >= 5) {
            throw new IllegalStateException("Member has reached the loan limit");
        }

        Loan loan = new Loan(member, copy, today);
        loans.add(loan);
        copy.setAvailable(false);

        return loan;
    }

    public void returnCopy(String inventoryNumber, LocalDate today) {
        Copy copy = copies.get(inventoryNumber);

        if (copy == null) {
            throw new IllegalArgumentException("Copy not found");
        }

        if (copy.isAvailable()) {
            throw new IllegalStateException("Copy is not currently borrowed");
        }

        for (Loan loan : loans) {
            if (loan.getCopy().getInventoryNumber().equals(inventoryNumber)
                    && loan.isOpen()) {
                loan.setReturnDate(today);
                copy.setAvailable(true);
                return;
            }
        }

        throw new IllegalStateException("No active loan found");
        
    }
    public List<Book> searchByTitle(String keyword) {
        return books.values().stream()
                .filter(book -> book.getTitle()
                        .toLowerCase()
                        .contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
}
}