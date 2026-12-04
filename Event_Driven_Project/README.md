# Retail POS System

A Java Swing point-of-sale coursework project for the Event Driven Programming module.

## Requirements

- Java 8 or later
- XAMPP MariaDB server
- MariaDB Connector/J JDBC driver

## Database setup

1. Open the XAMPP Control Panel (usually C:\xampp\xampp-control.exe) and click Start beside MySQL. XAMPP provides MariaDB behind this control.
2. Start Apache too, then open http://localhost/phpmyadmin.
3. In phpMyAdmin, choose Import and select resources/database.sql. This creates the retail_pos_db database and the products, customers, sales, and sale items tables.
4. Download MariaDB Connector/J and place its JAR in a lib folder at the project root.
5. The default connection is jdbc:mariadb://localhost:3306/retail_pos_db with username root and an empty password. Set POS_DB_URL, POS_DB_USER, or POS_DB_PASSWORD if your settings differ.

## Compile and run

From the project root in PowerShell:

    javac -cp "lib/*" -d out src\Main.java src\components\*.java src\database\*.java src\events\*.java src\gui\*.java src\model\*.java src\utils\*.java
    java -cp "out;lib/*" Main

The Products and Customers screens read and write records in MariaDB. The New Sale screen records sale items in one database transaction, creates a receipt number, and reduces inventory only when the transaction succeeds.

## Project structure

- src/gui: Swing screens and layouts
- src/events: event listener classes
- src/components: reusable Swing components
- src/model: product, customer, and sales data models
- src/database: MySQL connection and data access
- resources/database.sql: database schema

## Accessibility and collaboration

Swing controls include accessible names and descriptions where users enter or review data. The repository uses the MIT License. For group work, track tasks with GitHub issues and use branches and commits so contributions can be reviewed.
