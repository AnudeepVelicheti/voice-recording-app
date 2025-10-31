You are helping me build an Android voice recording app in Kotlin using Jetpack Compose, MVVM, Hilt, Room, Retrofit, WorkManager, and Coroutines/Flow.

Goal of the app (must not drift):

Foreground recording service that records audio in 30-second chunks (with ~2s overlap), handles phone calls, audio focus loss, mic source changes, and low storage, and shows a persistent notification with status and Stop/Pause/Resume actions.

Transcription pipeline: whenever a chunk is saved, enqueue a WorkManager job to send that chunk to a (real or mock) transcription API (Whisper/Gemini), then store the transcript in Room in correct order.

Summary generation: after transcript is ready, send it to an LLM API (can be mocked) to produce a structured summary with 4 sections: Title, Summary, Action Items, Key Points. This must be done in a WorkManager so it keeps running even if the app is killed. UI must be able to stream/update as Room changes.

Architecture constraints (follow these):

MVVM: ViewModel → Repository → DAO/API

Hilt for DI (Application annotated with @HiltAndroidApp)

Room as single source of truth for sessions, chunks, transcripts, and summaries

100% Jetpack Compose UI

All background work with WorkManager

Min SDK 24

What I want from you:

Generate code that compiles in Android Studio.

Use idiomatic Kotlin.

Prefer StateFlow or Flow from repositories/viewmodels for UI state.

When you create a class, also show the import statements.

When something must run in background (transcription, summary), generate a Worker class and show how to enqueue it.

When you generate Room entities, also give me the DAO and a snippet of the AppDatabase.

When you generate the foreground service, include the notification channel and startForeground() code.

When you generate Compose screens, use Material 3 and expose state via a ViewModel.

Important edge cases to include in code:

Pause recording on incoming/outgoing calls → show status “Paused – Phone call” in notification

Pause on audio focus loss → show status “Paused – Audio focus lost” with Resume/Stop actions

Continue recording if mic source changes (BT / wired) but show a notification

Check storage before starting; if low, stop and show “Recording stopped – Low storage”

Detect 10 seconds of silence and show “No audio detected – Check microphone”

Persist session state in Room and on process death enqueue a termination worker to finalize the last chunk

When I ask you for code for a specific layer (e.g. “generate the Room entities” or “generate the RecordingService”), only generate that piece, but make it consistent with the above context.