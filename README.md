# Gym Manager

JavaFX desktop application for a single gym administrator. It runs locally with
JDK 25 and Maven. Start it from the project root with the following command.

```sh
mvn javafx:run
```

On first launch, create an administrator account, then sign in. Use one running
instance per data directory. The app starts with an empty directory and does
not import records from the previous PostgreSQL application.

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

## Implementation and storage

- **Encapsulation and inheritance** — `Person` validates private contact fields.
  `Member` and `Trainer` inherit these fields and share stable UUIDs for assignments.
- **Polymorphism** — each `Plan` constant overrides `price()`.
- **Abstraction** — the UI uses `Directory` for saving, deleting and searching.
  `FileDirectory` reads and writes a versioned binary snapshot in `data/gym.dat`.
  Each change is written to a temporary file before an atomic replacement.
- The local account file `data/account.txt` stores the username, salt and
  PBKDF2 password hash. The gym records are unencrypted. Restrict access to
  the data folder and back it up with the application closed. Git ignores it.
