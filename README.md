# Password Security Analyzer

A Java command-line tool that scores passwords from 0 to 100 and rates them
Weak, Moderate, or Strong based on how guessable they are, with specific feedback.

## Requirements
- Java JDK 8 or newer (no other dependencies)

## Build and run
    javac PasswordAnalyzer.java
    java PasswordAnalyzer

Type a password to analyze, `test` to run sample passwords, or `quit` to exit.
Save the file before recompiling, or you will run a stale build.

## Scoring
| Category | Points |
|---|---|
| Length 12+ (8-11 earns 15) | 30 |
| Character variety (10 each: upper, lower, digit, special) | 40 |
| Not a common password | 15 |
| No repeated characters (3+ in a row) | 10 |
| No sequences (3+ ascending) | 5 |
| Keyboard walk (4+ along a row, either direction) | -10 |

Ratings: Strong 70+, Moderate 40-69, Weak under 40.
Caps (applied last): common passwords max 39, any pattern max 69.

## Sample results
| Password | Score | Rating |
|---|---|---|
| password | 39 | Weak |
| password1 | 65 | Moderate |
| qwerty!Aa1xyz | 69 | Moderate |
| Xk9#mQ2$vL7! | 100 | Strong |

## Demo
See `screenshots/` and the demo video.

## Limitations
Small hardcoded common list (33 entries), no breach or reuse detection,
limited edge-case handling.