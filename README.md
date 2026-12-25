# GROUP D MISSION – Smart RRB Exam Preparation Tracker

A production-oriented, offline-first native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM**, **Room**, **Coroutines & Flow**, **DataStore**, **WorkManager**, and **Navigation Compose**.

## Core Modules Implemented
1. **Home Dashboard**: Real-time preparation percentage, subject-wise completion bar chart, daily/weekly study hours, unique MCQs solved, accuracy, mock average, study streak, upcoming revisions, weakest chapters, and quick action shortcuts (zero fabricated metrics).
2. **Complete Syllabus Management**: Mathematics (26 chapters), Reasoning (20 chapters), General Science (Physics/Chemistry/Biology), and General Awareness (13 categories) with English & Bengali names, custom chapter creation, personal notes, and strict completion validation (`ChapterCompletionValidator` prevents marking `COMPLETED` from concept study alone).
3. **Daily/Weekly/Monthly Study Planner & Work-Shift Generator**: Live study timer, interactive calendar day report, Morning (7 AM–3 PM), Evening (3 PM–11 PM), and Night (11 PM–7 AM) realistic schedule generator, and manual editing of all tasks.
4. **Mathematics & Reasoning Trackers**: Chapter-wise solved count, accuracy, average solving time, formula revision toggle, PYQ progress, and practice history.
5. **Science 9000 MCQ Bank & GK / Current Affairs**: CSV & JSON import with schema validation and duplicate detection, unique-question attempt tracking (repeats never inflate unique count), filters (`New`, `Incorrect`, `Bookmarked`, `Mastered`, `Revision-Pending`), and dated Current Affairs with source tracking.
6. **Smart Mistake Book & Smart Revision Engine**: Categorized mistakes (`C`, `F`, `S`, `Q`, `M`), repeated mistake detection, Mistake Revision Test, and spaced repetition (`D1`, `D3`, `D7`, `D15`, `D30`) adjusted by quiz accuracy without duplicate tasks.
7. **Mock Test Management**: Full CBT (100Q: 25M / 30R / 25S / 20GA, 90m, -1/3 negative marking), Subject, Chapter, PYQ, and Custom tests with live countdown, question palette, score improvement chart, and question-wise review.
8. **PET Fitness Tracker**: Official RRB Group D Male/Female physical standards, 1000m pace calculator, strength & rest logs.
9. **AI Study Mentor**: User-provided Gemini API key encrypted via `AndroidKeyStore` (AES-256-GCM) grounded in real Room database statistics, with a deterministic offline Mentor fallback.
10. **Backup, Restore & Notifications**: Versioned JSON backup & restore with validation & confirmation, CSV exports, and WorkManager reminders respecting Android 13+ notification permissions.

## Building & Testing
Open in Android Studio Ladybug+ (JDK 17, Android SDK 35) or run via GitHub Actions (`.github/workflows/android-ci.yml`):
```bash
gradle testDebugUnitTest lintDebug assembleDebug
```
