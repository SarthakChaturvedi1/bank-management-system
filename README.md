# Bank Management System

A Java console application that stores bank account records in MySQL using JDBC. It demonstrates the DAO pattern, prepared statements, and try-with-resources.

## Features

| Operation | Console action |
| --- | --- |
| Create | Register an account with a holder name, type, and opening balance |
| Read | List all accounts or find one by its generated ID |
| Update | Change the holder name and account type |
| Delete | Remove an account after typing `DELETE` to confirm |

The app supports savings and current accounts. Java uses `BigDecimal` for balances and MySQL stores them as `DECIMAL(12,2)`. This project is a CRUD demo using sample data.

## Setup

**Requirements** — JDK 17 or later, MySQL Server 8.0.16 or later, and Eclipse with Maven support or the Maven CLI. Maven downloads MySQL Connector/J on the first build.

1. Start MySQL Server. In MySQL Workbench, open [sql/schema.sql](sql/schema.sql) and run the entire script. It creates the `jdbc_bank_demo` database and the `accounts` table.
2. Use a MySQL user with `SELECT`, `INSERT`, `UPDATE`, and `DELETE` privileges on that table. Keep your credentials in the environment variables below.

| Variable | Value |
| --- | --- |
| `DB_USER` | Your MySQL username |
| `DB_PASSWORD` | Your MySQL password |
| `DB_URL` | Optional. Defaults to `jdbc:mysql://localhost:3306/jdbc_bank_demo` |

### Run in Eclipse

1. Extract the ZIP. In Eclipse, select **File → Import → Maven → Existing Maven Projects**.
2. Select the extracted folder containing `pom.xml` and click **Finish**.
3. Open **Run → Run Configurations**, create a **Java Application** configuration, and select `com.sarthak.bank.BankApp` as the main class.
4. In the **Environment** tab, add `DB_USER` and `DB_PASSWORD`. Add `DB_URL` if your host, port, or database name differs from the default. Click **Run** and enter menu choices in the Console.

### Run from Terminal on macOS

From the folder containing `pom.xml`, run these commands in the default macOS shell, zsh. The password prompt hides what you type.

```zsh
export DB_USER='your_mysql_username'
read -rs 'DB_PASSWORD?MySQL password: '
export DB_PASSWORD
mvn compile exec:java
unset DB_PASSWORD
```

## Try the complete CRUD flow

1. Choose **1** and create a `SAVINGS` account for `Aarav Sharma` with an opening balance of `1500.50`. Keep the displayed ID.
2. Choose **2** to see the account in the list, then **3** to look it up by ID.
3. Choose **4**, enter the ID, and change the name or type. Look it up again to confirm the new details and the original balance.
4. Choose **5**, enter the ID, and type `DELETE`. Look up the ID again and confirm that the app displays `Account not found.`

## Source files

| File | Responsibility |
| --- | --- |
| `BankApp.java` | Console menu and input validation |
| `Database.java` | Environment configuration and JDBC connections |
| `AccountDao.java` | CRUD queries and result mapping |
| `Account.java` | Account data and supported account types |

## Publish to GitHub

Create a repository named `bank-management-system`. Upload the **contents of the extracted folder**, including `pom.xml`, `README.md`, `src/`, `sql/`, and `.gitignore`, so the README appears on the repository home page. GitHub's ZIP upload stores the ZIP as one file, so extract it before uploading the project.
