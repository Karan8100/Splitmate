package src.splitwise;

import src.splitwise.dao.GroupDao;
import src.splitwise.dao.UserDao;
import src.splitwise.dao.ExpenseDao;
import src.splitwise.entities.*;
import src.splitwise.strategies.*;

import java.util.ArrayList;
import java.util.Scanner;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        UserDao userDao = new UserDao();
        GroupDao groupDao = new GroupDao();
        ExpenseDao expenseDao = new ExpenseDao();
        SplitwiseService splitwiseService = new SplitwiseService();

        System.out.println("=====================================");
        System.out.println("   WELCOME TO SPLITWISE CLI APP");
        System.out.println("=====================================");

        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Create User");
            System.out.println("2. Create Group & Add Users");
            System.out.println("3. Add Expense");
            System.out.println("4. Show Global Settlements (Who owes whom)");
            System.out.println("5. Remove User from Group");
            System.out.println("6. Delete a Group");
            System.out.println("7. Delete a User");
            System.out.println("8. Exit");
            System.out.print("Choose an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter new user name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter user email: ");
                    String email = scanner.nextLine();

                    User user = new User(name, email);
                    userDao.saveUser(user);
                    break;

                case 2:
                    System.out.print("Enter Group Name (e.g., Goa Trip): ");
                    String groupName = scanner.nextLine();
                    Group newGroup = new Group(groupName);
                    groupDao.createGroup(newGroup);
                    System.out.println("Group ID: " + newGroup.getId());

                    System.out.print("How many users to add to this group? ");
                    int numUsers = scanner.nextInt();
                    scanner.nextLine();

                    List<User> allUsersForGroup = userDao.getAllUsers();

                    for (int i = 0; i < numUsers; i++) {
                        System.out.println("\nAdding User " + (i + 1) + " of " + numUsers + ":");
                        User selectedUser = selectUserFromMenu(scanner, allUsersForGroup);
                        if (selectedUser != null) {
                            groupDao.addMemberToGroup(newGroup.getId(), selectedUser.getId());
                        }
                    }
                    break;

                case 3:
                    List<Group> allGroups = groupDao.getAllGroups();
                    System.out.println("\nWhich group is this expense for?");
                    Group selectedGroup = selectGroupFromMenu(scanner, allGroups);

                    if (selectedGroup == null) break;

                    System.out.print("Enter Description (e.g., Dinner): ");
                    String desc = scanner.nextLine();
                    System.out.print("Enter Total Amount: ");
                    double amount = scanner.nextDouble();
                    scanner.nextLine();

                    List<User> allUsersForExpense = userDao.getAllUsers();

                    System.out.println("\nWho paid for this expense?");
                    User payingUser = selectUserFromMenu(scanner, allUsersForExpense);
                    if (payingUser == null) break;

                    Expense expense = new Expense(desc, amount, payingUser.getId(), selectedGroup.getId());

                    System.out.print("\nHow many people are participating in this split? ");
                    int splitCount = scanner.nextInt();
                    scanner.nextLine();

                    List<String> members = new ArrayList<>();
                    for (int i = 0; i < splitCount; i++) {
                        System.out.println("\nSelect participant " + (i + 1) + ":");
                        User participant = selectUserFromMenu(scanner, allUsersForExpense);
                        if (participant != null) {
                            members.add(participant.getId());
                        }
                    }

                    System.out.println("\nHow would you like to split?");
                    System.out.println("1. Equal");
                    System.out.println("2. Exact Amounts");
                    System.out.println("3. Percentages");
                    System.out.print("Choose split type: ");
                    int splitType = scanner.nextInt();
                    scanner.nextLine();

                    SplitStrategy strategy = null;
                    List<Double> values = new ArrayList<>();

                    if (splitType == 1) {
                        strategy = new EqualSplit();
                    } else if (splitType == 2) {
                        strategy = new ExactSplitStrategy();
                        System.out.println("Enter the exact amount for each user:");
                        for (String uid : members) {
                            User u = userDao.getUserById(uid);
                            System.out.print("Amount for " + u.getName() + ": ");
                            values.add(scanner.nextDouble());
                        }
                        scanner.nextLine();
                    } else if (splitType == 3) {
                        strategy = new PercentageSplitStrategy();
                        System.out.println("Enter the percentage (0-100) for each user:");
                        for (String uid : members) {
                            User u = userDao.getUserById(uid);
                            System.out.print("Percentage for " + u.getName() + ": ");
                            values.add(scanner.nextDouble());
                        }
                        scanner.nextLine();
                    }

                    try {
                        List<Split> finalSplits = strategy.calculateSplits(amount, members, values);
                        expenseDao.createExpenseWithSplits(expense, finalSplits);
                    } catch (IllegalArgumentException e) {
                        System.err.println(e.getMessage());
                        System.out.println("Expense creation failed. Try again.");
                    }
                    break;

                case 4:
                    System.out.println("\n--- CALCULATING ALL SETTLEMENTS ---");
                    List<Transaction> finalSettlements = splitwiseService.simplifyDebts();

                    if (finalSettlements.isEmpty()) {
                        System.out.println("✅ Everyone is fully settled up!");
                    } else {
                        for (Transaction t : finalSettlements) {
                            User debtor = userDao.getUserById(t.getDebtorId());
                            User creditor = userDao.getUserById(t.getCreditorId());
                            System.out.println("💸 " + debtor.getName() + " needs to pay ₹" +
                                    String.format("%.2f", t.getAmount()) + " to " + creditor.getName());
                        }
                    }
                    break;

                case 5:
                    System.out.println("\nWhich group do you want to modify?");
                    Group modGroup = selectGroupFromMenu(scanner, groupDao.getAllGroups());
                    if (modGroup == null) break;

                    System.out.println("\nWhich user do you want to remove?");
                    User userToRemove = selectUserFromMenu(scanner, userDao.getAllUsers());
                    if (userToRemove == null) break;

                    groupDao.removeMemberFromGroup(modGroup.getId(), userToRemove.getId());
                    break;

                case 6:
                    System.out.println("\nSelect a group to permanently DELETE:");
                    Group groupToDelete = selectGroupFromMenu(scanner, groupDao.getAllGroups());
                    if (groupToDelete != null) {
                        groupDao.deleteGroup(groupToDelete.getId());
                    }
                    break;

                case 7:
                    System.out.println("\nSelect a user to permanently DELETE:");
                    User userToDel = selectUserFromMenu(scanner, userDao.getAllUsers());

                    if (userToDel != null) {
                        System.out.println("Checking financial records for " + userToDel.getName() + "...");

                        // Ask the Service Layer if deletion is allowed
                        if (splitwiseService.canDeleteUser(userToDel.getId())) {
                            userDao.deleteUser(userToDel.getId());
                        } else {
                            System.out.println("❌ Deletion aborted. Settle all debts before removing this user.");
                        }
                    }
                    break;

                case 8:
                    System.out.println("Exiting Splitwise App. Goodbye!");
                    scanner.close();
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    // --- HELPER METHOD FOR USERS ---
    private static User selectUserFromMenu(Scanner scanner, List<User> availableUsers) {
        if (availableUsers.isEmpty()) {
            System.out.println("❌ No users found in the database.");
            return null;
        }

        System.out.println("--- Select a User ---");
        for (int i = 0; i < availableUsers.size(); i++) {
            User u = availableUsers.get(i);
            System.out.println((i + 1) + ". " + u.getName() + " (" + u.getEmail() + ")");
        }

        System.out.print("Enter number: ");
        int choice = scanner.nextInt();
        scanner.nextLine(); // consume newline

        if (choice > 0 && choice <= availableUsers.size()) {
            return availableUsers.get(choice - 1);
        } else {
            System.out.println("❌ Invalid selection.");
            return null;
        }
    }

    // --- HELPER METHOD FOR GROUPS ---
    private static Group selectGroupFromMenu(Scanner scanner, List<Group> availableGroups) {
        if (availableGroups.isEmpty()) {
            System.out.println("❌ No groups found in the database. Please create a group first.");
            return null;
        }

        System.out.println("--- Select a Group ---");
        for (int i = 0; i < availableGroups.size(); i++) {
            Group g = availableGroups.get(i);
            System.out.println((i + 1) + ". " + g.getName());
        }

        System.out.print("Enter number: ");
        int choice = scanner.nextInt();
        scanner.nextLine(); // consume newline

        if (choice > 0 && choice <= availableGroups.size()) {
            return availableGroups.get(choice - 1);
        } else {
            System.out.println("❌ Invalid selection.");
            return null;
        }
    }
}