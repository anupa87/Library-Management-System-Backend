package com.rest_api.fs14backend.transaction;

import com.rest_api.fs14backend.SecurityConfig.LibraryUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/v1")
public class TransactionController {

  private final TransactionService transactionService;

  public TransactionController(TransactionService transactionService) {
    this.transactionService = transactionService;
  }

  /** Borrows a book for the signed-in user. Only bookId is read from the body. */
  @PostMapping("/transactions/borrow")
  public Transaction borrowBook(@RequestBody TransactionDTO transactionDTO,
                                @AuthenticationPrincipal LibraryUserDetails caller) {
    return transactionService.borrowBook(transactionDTO.getBookId(), caller.getUserId());
  }

  /** Admins see every loan; users see only their own. */
  @GetMapping("/transactions")
  public List<Transaction> getTransactions(@AuthenticationPrincipal LibraryUserDetails caller) {
    return caller.isAdmin()
            ? transactionService.getAllTransactions()
            : transactionService.getTransactionsForUser(caller.getUserId());
  }

  @GetMapping("/transactions/{transactionId}")
  public Transaction getTransactionById(@PathVariable UUID transactionId,
                                        @AuthenticationPrincipal LibraryUserDetails caller) {
    return transactionService.getTransactionFor(transactionId, caller);
  }

  @PutMapping("/transactions/{transactionId}/return")
  public Transaction returnBook(@PathVariable UUID transactionId,
                                @AuthenticationPrincipal LibraryUserDetails caller) {
    return transactionService.returnBook(transactionId, caller);
  }
}
