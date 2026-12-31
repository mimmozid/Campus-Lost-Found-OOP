# Campus Lost and Found Management System

A Java Swing application for recording lost items, found items and ownership claims.

## Features
- Three forms (Students, Items, Claims), opened from the **Forms** menu (Ctrl+1, 2, 3)
- Add, update, delete and search records in a JTable
- Custom `Date` class with a calendar date picker
- Enums `ItemStatus` and `ClaimStatus`, shown as radio buttons
- Records saved by object serialization in `data/students.dat`, `data/items.dat`, `data/claims.dat`

## Run
Needs JDK 11 or newer. Run these from the project folder:

```
javac -d out -sourcepath src src/Main.java
java -cp out Main
```

In IntelliJ IDEA: open the folder, right-click `src` > Mark Directory as > Sources Root, then run `Main`.

## Structure
```
src/Main.java        starts the program
src/model/           Student, Item, Claim, Date, ItemStatus, ClaimStatus
src/data/DataStore   rules and serialization
src/gui/             MainFrame, BaseForm, three forms, DatePicker, EnumRadioGroup
data/                sample records
docs/                project report (description, ERD, class diagram)
```
