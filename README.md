# Expense Tracker (MVP)

Expense Tracker app is used for tracking all the day-to-day expenses of an individual manually, search/filter and also sort the stored budget category wise.

## What's implemented and confirmed working

All 5 screens are built, wired into `nav_graph.xml`, and have been manually
tested end-to-end (verified via screenshots during development, including
several real bugs found and fixed along the way — see "Known-fixed issues"
below):0

- **Onboarding** (`ui/onboarding/`) — first-launch SMS/notification permission
  rationale screen. Skipped automatically on later launches once permission
  is already granted.
- **Dashboard** (`ui/dashboard/`) — monthly total, a pie chart (MPAndroidChart)
  + category legend, and a recent-transactions list. Reactive via `Flow`, no
  manual refresh needed.
- **Transactions** (`ui/transactions/`) — full list with a search box and
  category filter chips.
- **Budget** (`ui/budget/`) — per-category monthly limits with a live spent/limit
  progress bar; tapping an existing budget preloads the form for editing.
- **Add/Edit Transaction** (`ui/addtransaction/`) — shared screen for manual
  entry, editing, and deleting a transaction (reached by tapping any row, or
  the FAB on Dashboard/Transactions).

Underlying data layer:
- **SMS parsing** (`data/parser/SmsParser.kt`) — regex-based extraction of
  amount, debit/credit, merchant, and bank name. Filters out OTPs and
  promotional messages. Unit-tested (`app/src/test/`).
- **Real-time capture** (`SmsReceiver.kt` + `SmsProcessingWorker.kt`) — a
  manifest-registered `BroadcastReceiver` hands off to `WorkManager` so
  parsing/DB writes happen off the main thread and survive process death.
- **Categorization** (`Categorizer.kt`) — keyword-based, with user-defined
  `CategoryRule` overrides taking priority over defaults (data layer only —
  no UI yet to add custom rules).
- **Budget notifications** (`util/BudgetNotifier.kt`) — fires a notification
  via a custom `RemoteViews` layout when a category crosses 80%/100% of its
  monthly limit. Wired into `SmsProcessingWorker` after every debit insert.
- **Local persistence** (`data/local/`) — Room, no backend.
