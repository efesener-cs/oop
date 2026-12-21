# Gym Manager

JavaFX desktop application for managing gym memberships. It runs locally with
JDK 25 and Maven. Start it from the project root with the following command.

```sh
mvn javafx:run
```

The app opens directly on the member list. Use one running instance per data
directory. Anyone who can open the application can edit the records.

## Daily use

1. Open **Trainers** and add a trainer's full name and phone number.
2. Open **Members → Add member**. Choose a trainer or leave the member
   unassigned. Select the package and start date, then enter the total paid.
3. Search by name or phone. Select a member and use **Edit / payment** to
   update their details, change trainers or replace the cumulative amount paid.
   For example, after two payments of 250 TRY each, enter 500.
4. Check **Last day**, **Status** and **Due** in the member table. The summary
   covers all members, including those hidden by a search. Reassign or unassign
   a trainer's members before deleting the trainer.

Each member has one current package. Changing the package or start date replaces
the current terms. Review the paid amount when renewing. The app keeps no
separate transaction or renewal history.

## Example pricing

| Package | Calculation | Fee (TRY) |
| --- | --- | ---: |
| 1 month | Monthly rate | 1,000 |
| 3 months | Three monthly rates with 10% off | 2,700 |
| 12 months | Ten monthly rates | 10,000 |

The start date is included. The last day is one day before the start date plus
the package duration in calendar months. For example, a one-month package
starting May 10 covers May 10 through June 9. Fees are calculated from
[Plan.java](src/main/java/dev/efesener/oop/Plan.java), so editing the pricing
rules also affects existing records.

## Follow a payment through the code

Suppose a member pays 250.50 TRY for a three-month plan.

1. `PersonForm.payment()` reads the text as a `BigDecimal`. It accepts both
   `250,50` and `250.50`.
2. `Plan.QUARTERLY.price()` calculates the full fee (3 × 1,000 TRY), then
   subtracts the 10% discount (300 TRY). The member owes 2,700 TRY before payment.
3. `Member` checks that the payment is between zero and the fee.
   `balance()` subtracts 250.50 from 2,700 and returns 2,449.50 TRY.
4. `FileDirectory` saves the plan and total paid. `Dashboard.refresh()` adds
   each member's balance to the outstanding total.

Why use `BigDecimal`? A Java `double` stores many decimal fractions approximately.
For example, `0.1 + 0.2` gives `0.30000000000000004`. Reading decimal text
directly into `BigDecimal` keeps payments exact down to the kuruş. The methods
`add` and `subtract` return new values, so the loop uses
`due = due.add(member.balance())` to keep the updated total.

## JavaFX screens

- [dashboard.fxml](src/main/resources/dashboard.fxml) defines the tabs, tables
  and buttons. `Main` loads it with `FXMLLoader` and passes the directory to
  `Dashboard`, which fills the tables and handles searches and button clicks.
- [person-form.fxml](src/main/resources/person-form.fxml) defines the shared
  dialog. `PersonForm` hides membership fields for trainers and validates the
  input before saving.

Each `fx:id` connects a control to an `@FXML` field in its controller. For
example, clicking **Add member** calls `Dashboard.addMember()` through
`onAction="#addMember"` and opens the form.

## Implementation and storage

- **Encapsulation and inheritance** — `Person` validates private contact fields.
  `Member` and `Trainer` inherit these fields and share stable UUIDs for assignments.
- **Polymorphism** — each `Plan` constant overrides `price()`.
- **Abstraction** — the UI uses `Directory` for saving, deleting and searching.
  `FileDirectory` stores members and trainers in `data/gym.txt` as UTF-8 text.
  Each save replaces the file atomically after writing the complete new version.
- The first line contains the column names. Each subsequent line contains eight
  tab-separated fields in order — type, ID, name, phone, plan, start date,
  total paid and assigned trainer ID. Keep empty fields and their tabs.
  Trainers leave the last four fields empty. Dates use YYYY-MM-DD.
- Git ignores the data folder. Restrict access to it and back it up with
  the application closed.
