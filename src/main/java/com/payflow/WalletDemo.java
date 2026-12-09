// package com.payflow;

// import java.math.BigDecimal;

// import com.payflow.model.Wallet;
// import com.payflow.repository.WalletRepository;
// import com.payflow.service.WalletService;

// class WalletDemo {

// public static void main(String[] args) {
// try {
// Wallet johnWallet = new Wallet(1234L, "John");
// System.out.println("John initial balance: " + johnWallet.getBalance());

// // johnWallet.balance = new BigDecimal("-500.00"); // because it's private,
// // prevent casting -500.00 directly to balance internal state

// johnWallet.deposit(new BigDecimal("500.00"));
// System.out.println("1st deposited balance: " + johnWallet.getBalance());

// Wallet mollyWallet = new Wallet(23456L, "Molly");
// mollyWallet.deposit(new BigDecimal("200.00"));
// System.out.println("Molly initial wallet: " + mollyWallet.getBalance());

// WalletRepository repository = new WalletRepository();
// WalletService walletService = new WalletService(repository);
// walletService.transfer(johnWallet, mollyWallet, new BigDecimal("100.00"));

// System.out.println(
// "Wallet A after: " + johnWallet.getBalance() + " Wallet B after: " +
// mollyWallet.getBalance());
// } catch (IllegalArgumentException e) {
// System.out.println(e.getMessage());
// }

// // JohnWallet.deposit(new BigDecimal("200.00"));
// // System.out.println("2nd deposited balance: " + JohnWallet.getBalance());

// // JohnWallet.withdraw(new BigDecimal("150.00"));
// // System.out.println("1st withdraw balance: " + JohnWallet.getBalance());

// // JohnWallet.withdraw(new BigDecimal("550.00"));
// // System.out.println("2nd withdraw balance: " + JohnWallet.getBalance());

// // try {
// // johnWallet.deposit(new BigDecimal("-100.00"));

// // } catch (IllegalArgumentException e) {
// // System.out.println("Exception error: " + e.getMessage());
// // }

// // try {
// // johnWallet.deposit(new BigDecimal("0.00"));
// // } catch (IllegalArgumentException e) {
// // System.out.println("Exception error: " + e.getMessage());
// // }

// // try {

// // johnWallet.withdraw(new BigDecimal("-50.00"));

// // } catch (IllegalArgumentException e) {
// // System.out.println("Exception error: " + e.getMessage());
// // }

// // try {
// // johnWallet.withdraw(new BigDecimal("1000.00"));

// // } catch (IllegalArgumentException e) {
// // System.out.println("Exception error: " + e.getMessage());
// // }

// // try {

// // johnWallet.deposit(null);
// // } catch (IllegalArgumentException e) {
// // System.out.println("Exception error: " + e.getMessage());
// // }

// }
// }