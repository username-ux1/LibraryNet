# LibraryNet Eclipse Project

## Run
1. Eclipse: File > Import > General > Existing Projects into Workspace.
2. Select this `LibraryNet` folder.
3. Run `librarynet.app.LibraryNetApp` as Java Application.
4. The guided Main Menu opens automatically.

The catalog is never displayed automatically. Choose `1 View Catalog Sample` and enter how many books (1-20) to display.

## Example inputs
- Book ID: `12501` (valid 1-25000)
- Title keyword: `Harry Potter`, `The Hobbit`, `Machine Learning`, `Database Systems`
- Fuzzy title keyword: `Hary Poter` still finds `Harry Potter`
- Author: `J K Rowling`, `Thomas Cormen`, `Asha Rao`
- Category: `Algorithms`
- Member ID: `1` (generated 1-8000)
- Topic ID: `1` (valid 1-30)
- Resource ID: `1` (valid 1-2500)
- Year range: `2018` to `2024`
- Day range: `0` to `29`

## Updated features
- Title search now supports normal keywords and small spelling mistakes.
- Borrow issue, return, and renew actions are saved back to `data/borrow_records.csv`.
- Return book now shows days late and fine amount.
- Borrowing menu option `3` returns a book using Book ID + Member ID.
- Borrowing menu option `6` shows active issued records that can be returned or renewed.
- Borrowing menu option `7` shows overdue/due-soon reminders for a member.
- The system blocks issuing a book that is already currently issued.
- Main menu option `10` exports reports and selected data as PDF files.

## PDF export
1. Run `librarynet.app.LibraryNetApp`.
2. Choose `10 Export Data as PDF`.
3. Pick what you want to export:
   - `1` Usage Report
   - `2` Inventory Report
   - `3` Popular Books Report
   - `4` Catalog Sample
   - `5` Book Search Results
   - `6` Member Borrow History
   - `7` Active Borrow Records
   - `8` Due Reminders and Current Fines
   - `9` Digital Resources Sample
4. The PDF is saved in the `exports` folder.

No external PDF library is required. The project uses a small Java PDF writer built with standard Java file handling.

## Borrow/return example
1. Choose `4 Borrowing Records`.
2. Choose `6 View Active Borrow Records` if you need valid active record examples.
3. To issue a book, choose `1`, enter Book ID `3`, then Member ID `1`.
4. To return that issued book, choose `3`, enter Book ID `3`, then Member ID `1`.
5. To return an already active record directly, choose `2` and enter an active Record ID shown in option `6`.

## Packages
- `librarynet.app` guided console menu
- `librarynet.entity` entity classes
- `librarynet.service` library services
- `librarynet.dsa` data structures and algorithms
- `librarynet.generator` large CSV generator
- `librarynet.util` CSV data loading
