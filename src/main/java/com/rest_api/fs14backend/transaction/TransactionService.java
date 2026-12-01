package com.rest_api.fs14backend.transaction;

import com.rest_api.fs14backend.SecurityConfig.LibraryUserDetails;
import com.rest_api.fs14backend.book.Book;
import com.rest_api.fs14backend.book.BookRepository;
import com.rest_api.fs14backend.exceptions.NotFoundException;
import com.rest_api.fs14backend.user.User;
import com.rest_api.fs14backend.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

  @Autowired
  private TransactionRepository transactionRepository;

  @Autowired
  private BookRepository bookRepository;

  @Autowired
  private UserRepository userRepository;

  @Transactional
  public Transaction borrowBook(UUID bookId, UUID userId) {
    Book book = bookRepository.findById(bookId)
            .orElseThrow(() -> new NotFoundException("Book not found"));

    User user = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found"));

    List<Transaction> borrowedTransactions = transactionRepository.findByBookAndStatus(book, Transaction.BorrowStatus.BORROWED);

    // Check if the book is already borrowed
    if (!borrowedTransactions.isEmpty()) {
      throw new IllegalStateException("The book is already borrowed.");
    }

    Transaction transaction = new Transaction(
            book,
            user,
            LocalDate.now(),
            null,
            Transaction.BorrowStatus.BORROWED
    );
    Transaction savedTransaction = transactionRepository.save(transaction);
    // Update the book status to NOT_AVAILABLE
    book.setStatus(Book.BookStatus.NOT_AVAILABLE);
    bookRepository.save(book);

    return savedTransaction;
  }

  public List<Transaction> getAllTransactions() {
    return transactionRepository.findAll();
  }

  public List<Transaction> getTransactionsForUser(UUID userId) {
    return transactionRepository.findByUser_UserId(userId);
  }

  /** Returns the transaction if the caller borrowed it or is an admin; otherwise responds 404. */
  public Transaction getTransactionFor(UUID transactionId, LibraryUserDetails caller) {
    Transaction transaction = transactionRepository.findById(transactionId)
            .orElseThrow(() -> new NotFoundException("Transaction not found"));
    if (!caller.isAdmin() && !transaction.getUser().getUserId().equals(caller.getUserId())) {
      throw new NotFoundException("Transaction not found");
    }
    return transaction;
  }

  @Transactional
  public Transaction returnBook(UUID transactionId, LibraryUserDetails caller) {
    Transaction transaction = getTransactionFor(transactionId, caller);

    // Check if the book has already been returned
    if (transaction.getStatus() == Transaction.BorrowStatus.RETURNED) {
      throw new IllegalStateException("The book has already been returned.");
    }

    LocalDate currentDate = LocalDate.now();
    transaction.setReturnedDate(currentDate);

    // Set the status to RETURNED
    transaction.setStatus(Transaction.BorrowStatus.RETURNED);

    Transaction saved = transactionRepository.save(transaction);

    // Update the book status to AVAILABLE
    Book book = transaction.getBook();
    book.setStatus(Book.BookStatus.AVAILABLE);
    bookRepository.save(book);
    return saved;
  }
}