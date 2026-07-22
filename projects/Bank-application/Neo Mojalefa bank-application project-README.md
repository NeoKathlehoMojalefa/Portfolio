# Backend Bank Application (Java + JDBC + MySQL)

## Why I built this

Every real banking system, no matter how big, is solving the same basic
problem: handle other people's money in a way that's provably correct,
never silently breaks and doesn't forget anything. That's a much bigger
ask than "add and subtract some numbers" - it means enforcing different
rules for different products, keeping an honest record of every single
change, refusing to fall over the moment someone types the wrong thing,
and making sure none of it disappears the second the program closes.

I built this project to actually solve that problem end to end, not just
simulate it for a demo. It's a console-based bank account system, and
every design choice in it - the class structure, the exception handling,
the database layer - exists because of a specific problem I'd genuinely
run into managing accounts safely, not because a rubric said "use
inheritance." I compiled and ran it against a real MySQL 8 database:
created accounts, deliberately hit the overdraft and minimum-balance
limits, fed it garbage input on purpose, and restarted the whole program
to prove the data was still there afterwards.

## What problem each part solves

### Classes & Objects - "every account needs the same shape, different values"

**The problem:** every account needs to track the same things - a
number, a holder's name, a balance, a history - but the actual values
are different for every customer, and I have no idea in advance how
many accounts I'll ever need. Writing a separate set of variables for
every customer doesn't scale past two or three, and copy-pasting the
same logic for each one is exactly how bugs sneak in - fix a mistake in
one copy and forget the other four.

**How I solved it:** `Account` is one blueprint. Every time someone
opens an account, I stamp out one new object from it instead of writing
new variables or duplicating logic. A hundred accounts costs nothing
extra in code - just a hundred objects built from the same design.

**Where:** `Account.java`, `SavingsAccount.java`, `CurrentAccount.java`,
`Transaction.java`, `Bank.java`

### Encapsulation - "don't let a balance change without a check"

**The problem:** the scariest bug in anything that touches money isn't
a wrong number on screen - it's a balance that got changed by
something, somewhere, with no validation and no record. If `balance`
were a public field, any line of code anywhere in the program
(including a plain typo) could set someone's balance to any value
directly, with no check and no trace that it even happened.

**How I solved it:** every field on `Account` is `private`, and there is
deliberately no `setBalance()`. The only way a balance can move is
through `deposit()` or `withdraw()`, and both validate the amount and
log a transaction before the number changes. Hiding the field isn't the
real goal here - making the balance impossible to corrupt by accident
is.

**Where:** `Account.java`

### Inheritance & Polymorphism - "different accounts, different rules, one method call"

**The problem:** a Savings account and a Current account both need a
`withdraw()` method, but they mean very different things by it - Savings
refuses to drop below a minimum balance, Current is allowed to go
negative up to an overdraft limit. The lazy way to handle that is one
class with `if (type.equals("savings")) {...} else if (...) {...}`, then
repeating that same if/else in every method that needs to behave
differently. Add a third account type later and I'd be hunting down
every one of those if/else blocks across the whole codebase, hoping I
didn't miss one.

**How I solved it:** `Account` is abstract and declares `withdraw()`
without saying how it works. `SavingsAccount` and `CurrentAccount` each
supply their own version. `Bank.java` just calls
`account.withdraw(amount)` - it never checks or cares which subclass
it's actually holding. The correct rule runs automatically because of
what the object really is. That's the whole point of polymorphism: the
"what type is this" decision happens once, when the object is created,
instead of everywhere it's used afterwards.

**Where:** `Account.java` (abstract), `SavingsAccount.java`,
`CurrentAccount.java`

### Control Structures - "keep going, react correctly, stop obvious mistakes early"

**The problem:** a program that runs one operation and quits isn't
usable by an actual person. It has to keep offering choices until the
user is genuinely done, do something different depending on which
choice they made, and refuse to even attempt an operation that's
obviously wrong - like withdrawing a negative amount - before that
mistake costs anything.

**How I solved it:** a `while` loop keeps the menu on screen until the
user chooses to exit. A `switch-case` sends each numbered choice to the
right method. `if-else` guards catch the obviously bad cases - a
negative amount, transferring an account to itself - before that input
is even passed down to the business logic.

**Where:** `Main.java`

### Exception Handling - "a bad keystroke shouldn't take the whole system down"

**The problem:** real people type real garbage. Someone will type
"fifty" into an amount field, quote an account number that doesn't
exist, or try to overdraw an account that doesn't allow it. In a
program with no exception handling, any one of those crashes the entire
application - not just that person's session, the whole thing, taking
every other account down with it.

**How I solved it:** four custom exceptions -
`InsufficientFundsException`, `InvalidAmountException`,
`AccountNotFoundException`, `DuplicateAccountException` - represent the
specific, legitimate ways an operation can fail. Every menu action is
wrapped in try-catch, and so is all the raw `Scanner` input parsing, so
a bad keystroke or a broken rule ends in a clear message and the menu
just loops again - never a crash.

**Where:** `exception/` package, and the try-catch blocks throughout
`Main.java`

### Data Collections - "one list that grows, one lookup that stays instant"

**The problem:** two separate lookup problems show up here. First,
every account needs a growing, ordered list of its own transactions,
and I don't know the size in advance. Second, finding one account out
of potentially thousands needs to stay fast - scanning through a list
of accounts one at a time to find the right one gets slower and slower
as the bank grows.

**How I solved it:** an `ArrayList<Transaction>` on each `Account`
handles the first problem - it grows as needed and keeps everything in
order. A `HashMap<String, Account>` in `Bank.java` handles the second -
looking up an account by its number is instant whether there are 5
accounts or 5 million, instead of getting slower with every account
added.

**Where:** `Account.java` (the ArrayList), `Bank.java` (the HashMap)

### JDBC / Database Connectivity - "the data has to survive the program closing"

**The problem:** everything above only matters while the program is
actually running. Without a database, closing the terminal - on purpose
or from a crash - wipes out every account and every transaction that
ever happened. A bank that forgets its customers' money the moment the
power goes out isn't a bank, it's a demo.

**How I solved it:** every deposit, withdrawal, and transfer is written
straight through to a real MySQL database via `AccountDAO` and
`TransactionDAO`, and `Bank.loadAllFromDatabase()` rebuilds the entire
in-memory state from MySQL the moment the program starts. I proved this
actually works rather than just assuming it: I ran a full test session,
closed the program, restarted it, and the same balances were sitting
there, loaded straight back from the database.

**Where:** `dao/DBConnection.java`, `dao/AccountDAO.java`,
`dao/TransactionDAO.java`

### Put together

None of these problems are really separate from each other - they're
all facets of the same underlying question: can I manage someone else's
money in a way that's safe, provable, and doesn't fall over the first
time something unexpected happens? That's the actual problem this
project solves, not "can I add and subtract numbers in Java."

## Project layout

```
vut-bank-app/
├── src/com/vut/bank/
│   ├── Account.java            (abstract base class)
│   ├── SavingsAccount.java      (extends Account)
│   ├── CurrentAccount.java      (extends Account)
│   ├── Transaction.java
│   ├── TransactionType.java     (enum)
│   ├── Bank.java                (HashMap cache + orchestrates the DAOs)
│   ├── Main.java                (menu-driven console entry point)
│   ├── exception/                (4 custom checked exceptions)
│   └── dao/                      (JDBC layer)
├── sql/schema.sql               (run this first)
└── lib/                          (put your JDBC driver .jar here)
```

## Setup

### 1. Install MySQL (skip if you already have it)
Any MySQL 8.x server works. On Windows/Mac the easiest route is MySQL
Installer or XAMPP; on Ubuntu/WSL: `sudo apt install mysql-server`.

### 2. Create the database
```
mysql -u root -p < sql/schema.sql
```
This creates the `bankdb` database with an `accounts` table and a
`transactions` table.

Then create a user for the app (or reuse root, but a dedicated user is
better practice - it's what the DAO layer expects):
```sql
CREATE USER 'bankuser'@'localhost' IDENTIFIED WITH mysql_native_password BY 'BankPass123!';
GRANT ALL PRIVILEGES ON bankdb.* TO 'bankuser'@'localhost';
FLUSH PRIVILEGES;
```
If you'd rather use different credentials, change the three constants
at the top of `dao/DBConnection.java` (`URL`, `USER`, `PASSWORD`) to
match.

### 3. Get the JDBC driver
Download **MySQL Connector/J** (the official driver) from
https://dev.mysql.com/downloads/connector/j/ and add the `.jar` to your
classpath / IDE build path.

- **IntelliJ IDEA**: File → Project Structure → Libraries → `+` → select
  the downloaded jar.
- **VS Code**: open the Java Projects panel → Referenced Libraries →
  `+` → select the jar (make sure the Extension Pack for Java is
  installed).
- **Command line** (Linux/Mac shown, adjust the classpath separator to
  `;` on Windows):
  ```
  javac -d out $(find src -name "*.java")
  java -cp "out:lib/mysql-connector-j-<version>.jar" com.vut.bank.Main
  ```

> Already on Ubuntu/WSL and don't want to download anything? `sudo apt
> install libmariadb-java` gives you `/usr/share/java/mariadb-java-client.jar`,
> which speaks the MySQL protocol and works with the exact same
> `jdbc:mysql://...` URL already in `DBConnection.java` - that is in
> fact what this project was tested with.

### 4. Run it
```
java -cp "out:lib/<your-driver>.jar" com.vut.bank.Main
```

## Try this (a walkthrough that's actually been run against this code)

1. `1` → open a Savings account `SAV001`, opening deposit `1000`,
   interest rate `0.05`, minimum balance `500`.
2. `2` → open a Current account `CUR001`, opening deposit `200`,
   overdraft limit `1000`.
3. `4` → withdraw `5000` from `SAV001` → correctly **declined**
   ("must keep a minimum balance of R500.00").
4. `4` → withdraw `500` from `CUR001` → **succeeds**, balance goes to
   `-R300.00` (inside the overdraft limit).
5. `7` → transfer `200` from `SAV001` to `CUR001`.
6. `9` → apply monthly interest to `SAV001`.
7. `6` → view `SAV001`'s transaction history - every step above is
   there with a timestamp and running balance.
8. `0` → exit, then run the program again and choose `8` - your
   accounts and balances are still there, loaded straight from MySQL.

## A few honest limitations (and what I'd fix next)

- I stored money as `double` rather than `BigDecimal`, which works fine
  here but isn't what I'd use for production banking code, where
  floating-point rounding actually costs money. It's a good "what would
  you improve" answer if a lecturer asks.
- There's no login/PIN layer - anyone can operate any account number if
  they know it. Adding a password check on `Account` would be the
  natural next step.
- `Bank.transfer()` isn't wrapped in a single database transaction, so
  a crash between the two halves of a transfer could in theory leave
  one leg applied and not the other. Wrapping it in
  `Connection.setAutoCommit(false)` with a commit/rollback is the
  next-level version of this same project.
- If I move this into the Spring Boot / REST API material later, `Bank`
  maps almost directly onto a `@Service`, and the DAOs map onto
  `@Repository` beans.
