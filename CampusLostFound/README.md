# Campus Lost and Found Management System

Ever lost your ID card or calculator on campus? This small desktop app keeps track of what's been lost, what's been found and who says it's theirs.

I first built this project in Python, and this is my Java (Swing) version.

## What you can do with it
- Add students, items and claims. Each has its own screen in the **Forms** menu (or press Ctrl+1, 2 or 3).
- Edit, delete and search records in a table.
- Pick dates from a little calendar instead of typing them.
- Choose a status (like Lost, Found or Returned) with one click.
- Approve a claim, and the item is marked as Returned automatically.

Your records are saved in three files inside the `data` folder, so they're still there when you reopen the app. I've included some sample records to try it out.

## How to run it
You'll need JDK 11 or newer. Open a terminal in the project folder and run:

```
javac -d out -sourcepath src src/Main.java
java -cp out Main
```

Using IntelliJ IDEA? Open the folder, right-click `src`, choose **Mark Directory as > Sources Root**, then run `Main`.

## What's inside
```
src/Main.java        where the app starts
src/model/           Student, Item, Claim, Date and the two status enums
src/data/DataStore   checks the rules and saves the records
src/gui/             the main window, the three forms and the date picker
data/                sample records
docs/                project report with the ERD and class diagram
```
